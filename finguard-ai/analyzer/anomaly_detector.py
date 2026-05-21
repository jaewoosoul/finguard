from __future__ import annotations

import logging
from typing import List, Tuple

import numpy as np
from sklearn.ensemble import IsolationForest

logger = logging.getLogger(__name__)


class AnomalyDetector:
    def analyze(self, stock_prices) -> Tuple[int, List[str]]:
        prices = sorted(stock_prices, key=lambda x: x.date)
        if len(prices) < 10:
            return 0, []

        features = self._build_features(prices)
        if len(features) < 5:
            return 0, []

        clf = IsolationForest(contamination=0.1, random_state=42)
        clf.fit(features)

        recent_scores = clf.score_samples(features[-5:])
        anomaly_count = int(np.sum(recent_scores < -0.1))

        if anomaly_count >= 3:
            return 30, [
                f"[AI-Anomaly] 주가 이상 패턴 감지: 최근 5일 중 {anomaly_count}일 이상 탐지 (Isolation Forest)"
            ]
        if anomaly_count >= 1:
            return 15, [
                f"[AI-Anomaly] 주가 이상 패턴 의심: 최근 5일 중 {anomaly_count}일 이상 징후"
            ]
        return 0, []

    @staticmethod
    def _build_features(prices) -> np.ndarray:
        returns, vol_changes = [], []
        for i in range(1, len(prices)):
            prev_close = prices[i - 1].close_price
            curr_close = prices[i].close_price
            prev_vol = prices[i - 1].volume

            daily_return = abs((curr_close - prev_close) / prev_close) if prev_close else 0.0
            vol_change = (prices[i].volume / prev_vol) if prev_vol else 1.0

            returns.append(daily_return)
            vol_changes.append(vol_change)

        return np.column_stack([returns, vol_changes])
