"""Explicitly labeled development data for COUTURE OS AI.

None of this data is scraped production fashion data. It is a curated,
synthetic development set used to exercise the ML pipeline deterministically.
Every API response that uses it marks `isDevelopmentData: true`.
"""

DATASET_NAME = "Couture OS Development Style Set"
DATASET_VERSION = "2026.1-dev"
DATASET_NOTES = (
    "Synthetic, hand-authored development data for pipeline validation. "
    "Not a production fashion dataset. Replace with licensed trend/runway data before launch."
)

CATEGORY_PROFILES = {
    "Eveningwear": {
        "palettes": ["#0B0B0D", "#C9A227", "#E8E2D4", "#7A2E2E", "#1A1D1F"],
        "brightness": (0.22, 0.55),
        "saturation": (0.25, 0.75),
        "edge": (0.05, 0.22),
        "silhouettes": ["Column", "Bias", "Mermaid", "A-line"],
        "tags": ["liquid drape", "occasion", "metallic accent", "floor length"],
    },
    "Tailoring": {
        "palettes": ["#101418", "#3D4A54", "#B9A47C", "#2F2F33", "#6E7B85"],
        "brightness": (0.18, 0.45),
        "saturation": (0.08, 0.35),
        "edge": (0.18, 0.38),
        "silhouettes": ["Sharp Shoulder", "Double Breasted", "Relaxed Suit", "Cropped Jacket"],
        "tags": ["structured", "wool twill", "sharp lapel", "architectural"],
    },
    "Outerwear": {
        "palettes": ["#1A1D1F", "#4E6E5D", "#D8D2C4", "#5B4636", "#2C3539"],
        "brightness": (0.15, 0.42),
        "saturation": (0.10, 0.40),
        "edge": (0.12, 0.34),
        "silhouettes": ["Utility Shell", "Cape", "Parka", "Trench"],
        "tags": ["technical", "modular", "weatherproof", "cargo"],
    },
    "Knitwear": {
        "palettes": ["#D8C3A5", "#8E7C68", "#E8E2D4", "#7D8C7C", "#B5654A"],
        "brightness": (0.45, 0.78),
        "saturation": (0.12, 0.42),
        "edge": (0.08, 0.26),
        "silhouettes": ["Oversized Knit", "Ribbed Column", "Cropped Cardigan", "Tunic"],
        "tags": ["soft hand-feel", "textured", "layered", "natural fibre"],
    },
    "Casual": {
        "palettes": ["#F3EFE6", "#A8B5A2", "#7A8B99", "#C97C5D", "#3F4A3C"],
        "brightness": (0.40, 0.80),
        "saturation": (0.18, 0.55),
        "edge": (0.06, 0.24),
        "silhouettes": ["Relaxed Tee", "Wide Trouser", "Shirt Dress", "Boxy Jacket"],
        "tags": ["everyday", "organic cotton", "clean line", "versatile"],
    },
    "Activewear": {
        "palettes": ["#15181C", "#00A6A6", "#E4572E", "#F2F2F2", "#3D5A80"],
        "brightness": (0.20, 0.62),
        "saturation": (0.35, 0.90),
        "edge": (0.10, 0.30),
        "silhouettes": ["Compression Set", "Track Shell", "Sports Bra", "Legging"],
        "tags": ["performance stretch", "recycled fibre", "athletic", "modular"],
    },
}

SEASON_PALETTES = {
    "SS26": {
        "name": "Dawn over Obsidian",
        "colors": ["#0B0B0D", "#C9A227", "#E8E2D4", "#7A2E2E", "#F3EFE6"],
        "mood": "cinematic quiet luxury",
    },
    "FW26": {
        "name": "Blue Hour Tailoring",
        "colors": ["#101418", "#3D4A54", "#B9A47C", "#2F2F33", "#6E7B85"],
        "mood": "nocturnal architecture",
    },
    "SS27": {
        "name": "Salt & Signal",
        "colors": ["#E8E2D4", "#A8B5A2", "#C97C5D", "#3F4A3C", "#F7F3EA"],
        "mood": "sun-bleached utility",
    },
}

MATERIAL_CATALOG = [
    {"name": "Mulberry Silk Charmeuse", "composition": "100% Mulberry Silk", "drape": 0.92, "durability": 0.45,
     "sustainability": 0.74, "cost": 0.85, "categories": ["Eveningwear", "Tailoring"], "colors": ["#E8E2D4", "#C9A227"]},
    {"name": "Recycled Wool Twill", "composition": "78% Recycled Wool, 22% Polyamide", "drape": 0.48, "durability": 0.85,
     "sustainability": 0.88, "cost": 0.55, "categories": ["Tailoring", "Outerwear"], "colors": ["#3D4A54", "#2F2F33"]},
    {"name": "Organic Cotton Poplin", "composition": "100% GOTS Organic Cotton", "drape": 0.55, "durability": 0.72,
     "sustainability": 0.93, "cost": 0.30, "categories": ["Casual", "Knitwear"], "colors": ["#F3EFE6", "#A8B5A2"]},
    {"name": "Seaqual Recycled Satin", "composition": "62% Recycled Polyester, 38% Seaqual Marine Fibre", "drape": 0.88,
     "durability": 0.66, "sustainability": 0.86, "cost": 0.40, "categories": ["Eveningwear", "Outerwear"],
     "colors": ["#1A1D1F", "#0B0B0D"]},
    {"name": "Merino Rib Knit", "composition": "100% RWS Merino Wool", "drape": 0.62, "durability": 0.74,
     "sustainability": 0.80, "cost": 0.60, "categories": ["Knitwear", "Casual"], "colors": ["#D8C3A5", "#8E7C68"]},
    {"name": "Recycled Nylon Ripstop", "composition": "100% GRS Recycled Nylon", "drape": 0.30, "durability": 0.94,
     "sustainability": 0.78, "cost": 0.35, "categories": ["Outerwear", "Activewear"], "colors": ["#1A1D1F", "#4E6E5D"]},
    {"name": "Cupro Lining", "composition": "100% Bemberg Cupro", "drape": 0.85, "durability": 0.52,
     "sustainability": 0.70, "cost": 0.45, "categories": ["Tailoring", "Eveningwear"], "colors": ["#E8E2D4", "#B9A47C"]},
    {"name": "Recycled Elastane Jersey", "composition": "88% Recycled Polyamide, 12% Elastane", "drape": 0.78,
     "durability": 0.80, "sustainability": 0.72, "cost": 0.38, "categories": ["Activewear", "Casual"],
     "colors": ["#15181C", "#3D5A80"]},
]

TREND_LIBRARY = [
    {"category": "Color", "title": "Molten Gold", "direction": "RISING", "baseConfidence": 0.86,
     "summary": "Warm metallic golds accelerate across eveningwear, jewellery and occasion accessories.",
     "colorHexes": ["#C9A227", "#E8D9A0"], "seasons": ["SS26", "FW26"]},
    {"category": "Silhouette", "title": "Soft Column", "direction": "RISING", "baseConfidence": 0.79,
     "summary": "Floor-length softened columns replace exaggerated volume in eveningwear.",
     "colorHexes": [], "seasons": ["SS26"]},
    {"category": "Material", "title": "Recycled Wool Twill", "direction": "RISING", "baseConfidence": 0.82,
     "summary": "Recycled wool demand rises in tailoring; certified supply tightens in Q3.",
     "colorHexes": ["#3D4A54"], "seasons": ["FW26"]},
    {"category": "Color", "title": "Blue Hour", "direction": "STABLE", "baseConfidence": 0.64,
     "summary": "Deep slate blues hold steady for tailoring and outerwear.",
     "colorHexes": ["#101418", "#3D4A54"], "seasons": ["FW26"]},
    {"category": "Texture", "title": "Liquid Satin", "direction": "RISING", "baseConfidence": 0.75,
     "summary": "High-sheen satin sustains momentum in occasionwear and editorial styling.",
     "colorHexes": ["#1A1D1F"], "seasons": ["SS26", "SS27"]},
    {"category": "Detail", "title": "Detachable Utility", "direction": "DECLINING", "baseConfidence": 0.58,
     "summary": "Detachable utility detailing softens after two strong seasons.",
     "colorHexes": [], "seasons": ["SS26", "FW26"]},
    {"category": "Color", "title": "Salt White", "direction": "RISING", "baseConfidence": 0.71,
     "summary": "Chalky off-whites expand from tailoring into knitwear and denim.",
     "colorHexes": ["#F3EFE6", "#E8E2D4"], "seasons": ["SS27"]},
    {"category": "Silhouette", "title": "Modular Layering", "direction": "STABLE", "baseConfidence": 0.61,
     "summary": "Removable layers persist in technical outerwear and transeasonal dressing.",
     "colorHexes": [], "seasons": ["FW26", "SS27"]},
]

SIMILARITY_CATALOG = [
    {"label": "Aurora Gown", "category": "Eveningwear", "colors": ["#E8E2D4", "#C9A227"]},
    {"label": "Lumiere Bias Dress", "category": "Eveningwear", "colors": ["#0B0B0D", "#7A2E2E"]},
    {"label": "Nocturne Blazer", "category": "Tailoring", "colors": ["#101418", "#B9A47C"]},
    {"label": "Slate Column Suit", "category": "Tailoring", "colors": ["#3D4A54", "#2F2F33"]},
    {"label": "Kaze Cargo Shell", "category": "Outerwear", "colors": ["#1A1D1F", "#4E6E5D"]},
    {"label": "Monsoon Trench", "category": "Outerwear", "colors": ["#2C3539", "#D8D2C4"]},
    {"label": "Merino Rib Column", "category": "Knitwear", "colors": ["#D8C3A5", "#8E7C68"]},
    {"label": "Sage Cropped Cardigan", "category": "Knitwear", "colors": ["#7D8C7C", "#E8E2D4"]},
    {"label": "Poplin Shirt Dress", "category": "Casual", "colors": ["#F3EFE6", "#A8B5A2"]},
    {"label": "Clay Wide Trouser", "category": "Casual", "colors": ["#C97C5D", "#3F4A3C"]},
    {"label": "Performance Track Shell", "category": "Activewear", "colors": ["#15181C", "#00A6A6"]},
    {"label": "Signal Compression Set", "category": "Activewear", "colors": ["#E4572E", "#F2F2F2"]},
]
