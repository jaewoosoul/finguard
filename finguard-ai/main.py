from contextlib import asynccontextmanager
from datetime import date
from typing import List

import logging
from fastapi import FastAPI
from pydantic import BaseModel, ConfigDict
from pydantic.alias_generators import to_camel

from analyzer.nlp_analyzer import NlpAnalyzer
from analyzer.anomaly_detector import AnomalyDetector

logging.basicConfig(level=logging.INFO, format="%(asctime)s - %(levelname)s - %(message)s")

nlp_analyzer: NlpAnalyzer
anomaly_detector: AnomalyDetector


@asynccontextmanager
async def lifespan(app: FastAPI):
    global nlp_analyzer, anomaly_detector
    nlp_analyzer = NlpAnalyzer()
    anomaly_detector = AnomalyDetector()
    yield


app = FastAPI(title="FinGuard AI Server", lifespan=lifespan)


class CamelModel(BaseModel):
    model_config = ConfigDict(
        alias_generator=to_camel,
        populate_by_name=True,
        serialize_by_alias=True,
    )


class StockPriceItem(CamelModel):
    date: date
    close_price: int
    volume: int


class DisclosureItem(CamelModel):
    title: str
    disclosure_date: date


class AnalyzeRequest(CamelModel):
    stock_code: str
    stock_prices: List[StockPriceItem]
    disclosures: List[DisclosureItem]


class AnalyzeResponse(CamelModel):
    ai_score: int
    reasons: List[str]


@app.post("/analyze", response_model=AnalyzeResponse)
def analyze(request: AnalyzeRequest) -> AnalyzeResponse:
    nlp_score, nlp_reasons = nlp_analyzer.analyze(request.disclosures)
    anomaly_score, anomaly_reasons = anomaly_detector.analyze(request.stock_prices)

    total_score = min(100, max(0, nlp_score + anomaly_score))
    reasons = nlp_reasons + anomaly_reasons

    return AnalyzeResponse(ai_score=total_score, reasons=reasons)


@app.get("/health")
def health():
    return {"status": "ok"}
