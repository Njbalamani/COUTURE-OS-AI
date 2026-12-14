import io
import math

import numpy as np
from PIL import Image

try:
    import cv2
    HAS_OPENCV = True
except Exception:
    cv2 = None
    HAS_OPENCV = False

MAX_IMAGE_BYTES = 12 * 1024 * 1024


class ImageError(ValueError):
    pass


def decode_image(payload: bytes) -> Image.Image:
    if not payload:
        raise ImageError("Empty image payload")
    if len(payload) > MAX_IMAGE_BYTES:
        raise ImageError("Image exceeds 12MB limit")
    try:
        image = Image.open(io.BytesIO(payload))
        image = image.convert("RGB")
    except Exception as exc:
        raise ImageError("Invalid or unsupported image") from exc
    if image.width < 16 or image.height < 16:
        raise ImageError("Image is too small for analysis")
    return image


def hex_to_rgb(value: str):
    value = value.lstrip("#")
    return tuple(int(value[i:i + 2], 16) / 255.0 for i in (0, 2, 4))


def rgb_to_hex(rgb):
    return "#" + "".join(f"{max(0, min(255, int(round(c * 255)))):02X}" for c in rgb[:3])


def _dominant_colors(image: Image.Image, count: int = 5):
    small = image.resize((96, 96))
    quantized = small.quantize(colors=12, method=Image.MEDIANCUT)
    palette = quantized.getpalette() or []
    counts = sorted(quantized.getcolors() or [], key=lambda c: c[0], reverse=True)
    colors = []
    for _, index in counts:
        base = index * 3
        if base + 2 >= len(palette):
            continue
        rgb = tuple(palette[base:base + 3])
        hex_value = "#{:02X}{:02X}{:02X}".format(*rgb)
        if hex_value not in colors:
            colors.append(hex_value)
        if len(colors) >= count:
            break
    return colors or ["#808080"]


def _edge_density(image: Image.Image) -> float:
    arr = np.asarray(image.resize((128, 128)).convert("L"), dtype=np.float32)
    if HAS_OPENCV:
        edges = cv2.Canny(arr.astype(np.uint8), 80, 160)
        return float((edges > 0).mean())
    gy, gx = np.gradient(arr / 255.0)
    magnitude = np.sqrt(gx ** 2 + gy ** 2)
    return float((magnitude > 0.08).mean())


def image_features(payload: bytes):
    image = decode_image(payload)
    small = np.asarray(image.resize((128, 128)), dtype=np.float32) / 255.0
    mean = small.reshape(-1, 3).mean(axis=0)
    std = small.reshape(-1, 3).std(axis=0)
    hsv = np.asarray(image.resize((128, 128)).convert("HSV"), dtype=np.float32) / 255.0
    saturation = float(hsv[:, :, 1].mean())
    brightness = float(hsv[:, :, 2].mean())
    edge = _edge_density(image)
    features = np.array([mean[0], mean[1], mean[2], std[0], std[1], std[2],
                         brightness, saturation, edge], dtype=np.float32)
    return features, _dominant_colors(image), image.size


def palette_features(hexes):
    rgbs = np.array([hex_to_rgb(h) for h in hexes if isinstance(h, str) and len(h) in (6, 7)], dtype=np.float32)
    if len(rgbs) == 0:
        rgbs = np.array([[0.5, 0.5, 0.5]], dtype=np.float32)
    mean = rgbs.mean(axis=0)
    std = rgbs.std(axis=0)
    brightness = float(mean.max())
    saturation = float((mean.max() - mean.min()) / max(mean.max(), 1e-6))
    spread = float(np.clip(std.mean() * 2.0, 0.0, 0.6))
    return np.array([mean[0], mean[1], mean[2], std[0], std[1], std[2],
                     brightness, saturation, spread], dtype=np.float32)


def describe_features(features, category: str) -> list:
    tags = []
    brightness, saturation, edge = float(features[6]), float(features[7]), float(features[8])
    if brightness < 0.35:
        tags.append("dark palette")
    elif brightness > 0.68:
        tags.append("light palette")
    if saturation > 0.45:
        tags.append("saturated color story")
    elif saturation < 0.2:
        tags.append("muted color story")
    if edge > 0.22:
        tags.append("structured edge detail")
    else:
        tags.append("soft edge detail")
    tags.append(f"{category.lower()} form language")
    return tags


def hsl_to_rgb(h, s, l):
    def hue(p, q, t):
        if t < 0:
            t += 1
        if t > 1:
            t -= 1
        if t < 1 / 6:
            return p + (q - p) * 6 * t
        if t < 1 / 2:
            return q
        if t < 2 / 3:
            return p + (q - p) * (2 / 3 - t) * 6
        return p

    if s == 0:
        return (l, l, l)
    q = l * (1 + s) if l < 0.5 else l + s - l * s
    p = 2 * l - q
    return (hue(p, q, h + 1 / 3), hue(p, q, h), hue(p, q, h - 1 / 3))


def rgb_to_hsl(rgb):
    r, g, b = rgb
    mx, mn = max(rgb), min(rgb)
    l = (mx + mn) / 2
    if mx == mn:
        return 0.0, 0.0, l
    d = mx - mn
    s = d / (2 - mx - mn) if l > 0.5 else d / (mx + mn)
    if mx == r:
        h = ((g - b) / d) % 6
    elif mx == g:
        h = (b - r) / d + 2
    else:
        h = (r - g) / d + 4
    return h / 6, s, l


def harmonic_palette(base_hex: str):
    h, s, l = rgb_to_hsl(hex_to_rgb(base_hex))
    shifts = [(0.0, s, l), (0.083, s * 0.9, min(l + 0.18, 0.94)),
              (0.5, s * 0.65, max(l - 0.12, 0.08)),
              (0.0, s * 0.35, min(l + 0.32, 0.96)),
              (0.5, s * 0.8, max(l - 0.28, 0.06))]
    colors = []
    for dh, ns, nl in shifts:
        rgb = hsl_to_rgb((h + dh) % 1.0, max(0.0, min(ns, 1.0)), max(0.02, min(nl, 0.98)))
        colors.append(rgb_to_hex(rgb))
    seen = []
    for color in colors:
        if color not in seen:
            seen.append(color)
    return seen


def safe_round(value, digits=3):
    return round(float(value), digits)
