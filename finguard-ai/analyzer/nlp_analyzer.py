from __future__ import annotations

import logging
from typing import List, Tuple

logger = logging.getLogger(__name__)

RISK_THRESHOLD = 0.65
MAX_NLP_SCORE = 40
SCORE_PER_DISCLOSURE = 10


class NlpAnalyzer:
    def __init__(self):
        self._pipeline = None
        self._load()

    def _load(self):
        try:
            from transformers import pipeline
            self._pipeline = pipeline(
                "text-classification",
                model="snunlp/KR-FinBert-SC",
                truncation=True,
                max_length=128,
            )
            logger.info("KR-FinBert-SC 모델 로딩 완료")
        except Exception as e:
            logger.warning("KR-FinBert-SC 로딩 실패, NLP 분석 비활성화: %s", e)

    def analyze(self, disclosures) -> Tuple[int, List[str]]:
        if not disclosures or self._pipeline is None:
            return 0, []

        score = 0
        reasons = []

        for d in disclosures:
            if score >= MAX_NLP_SCORE:
                break
            risk_prob, label = self._classify(d.title)
            if self._is_negative(label) and risk_prob >= RISK_THRESHOLD:
                score = min(score + SCORE_PER_DISCLOSURE, MAX_NLP_SCORE)
                reasons.append(
                    f"[AI-NLP] 위험 공시 감지: '{d.title}' (위험도: {risk_prob:.2f})"
                )

        return score, reasons

    def _classify(self, text: str) -> Tuple[float, str]:
        try:
            result = self._pipeline(text)[0]
            return result["score"], result["label"]
        except Exception as e:
            logger.error("공시 분류 실패: %s", e)
            return 0.0, ""

    @staticmethod
    def _is_negative(label: str) -> bool:
        label = label.lower()
        # KR-FinBert-SC label: "negative" or "label_0" depending on version
        return "neg" in label or label == "label_0"
