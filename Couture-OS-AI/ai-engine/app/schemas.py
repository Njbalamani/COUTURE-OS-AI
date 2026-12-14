from typing import List, Optional

from pydantic import BaseModel, Field


class ImagePayload(BaseModel):
    imageBase64: str = Field(min_length=16)
    filename: Optional[str] = None


class SimilarityPayload(BaseModel):
    imageBase64: str = Field(min_length=16)
    topK: int = Field(default=5, ge=1, le=20)


class TrendPayload(BaseModel):
    season: Optional[str] = "SS26"
    region: Optional[str] = "global"
    categories: Optional[List[str]] = None


class DesignPayload(BaseModel):
    season: Optional[str] = "SS26"
    category: Optional[str] = "Eveningwear"
    paletteHexes: Optional[List[str]] = None
    notes: Optional[str] = None


class PalettePayload(BaseModel):
    season: Optional[str] = "SS26"
    mood: Optional[str] = None
    baseHex: Optional[str] = None


class DemandPayload(BaseModel):
    sku: Optional[str] = None
    category: Optional[str] = "Tailoring"
    season: Optional[str] = "SS26"
    horizon: Optional[int] = Field(default=4, ge=1, le=12)
    history: Optional[List[dict]] = None


class MaterialPayload(BaseModel):
    category: Optional[str] = "Eveningwear"
    season: Optional[str] = "SS26"
    priorities: Optional[List[str]] = None
    maxPrice: Optional[float] = None
