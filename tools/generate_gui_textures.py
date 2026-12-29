#!/usr/bin/env python3
"""Generates the GUI mask textures for the AlayaGenesis widgets.

Every asset is a white/grey mask whose shape lives in the alpha channel, so the
Java side tints it with a palette colour. The panel textures shipped with the mod
use the same trick, which is why the new pieces drop into the existing style
without a second colour ramp.

Run from the project root:

    python3 tools/generate_gui_textures.py
"""

from __future__ import annotations

import math
import os
from typing import Callable

from PIL import Image

OUT_DIR = os.path.join(
    "src", "main", "resources", "assets", "alaya_core", "textures", "gui"
)

# The existing panel masks ramp from almost white at the top to a light grey at the
# bottom, and the renderer multiplies that with a palette colour.
TOP_LEVEL = 252
BOTTOM_LEVEL = 207

SUPERSAMPLE = 8


def rounded_mask(
    width: int,
    height: int,
    radius: float,
    top_level: int = TOP_LEVEL,
    bottom_level: int = BOTTOM_LEVEL,
) -> Image.Image:
    """Builds a rounded rectangle mask with an anti-aliased edge and vertical ramp."""
    image = Image.new("RGBA", (width, height), (255, 255, 255, 0))
    pixels = image.load()
    steps = SUPERSAMPLE

    for y in range(height):
        # Vertical ramp measured over the whole file, matching panel_body.png.
        t = 0.0 if height <= 1 else y / (height - 1)
        level = round(top_level + (bottom_level - top_level) * t)
        level = max(0, min(255, level))

        for x in range(width):
            covered = 0
            for sub_y in range(steps):
                for sub_x in range(steps):
                    px = x + (sub_x + 0.5) / steps
                    py = y + (sub_y + 0.5) / steps
                    if _inside_rounded(px, py, width, height, radius):
                        covered += 1

            if covered == 0:
                continue

            alpha = round(255 * covered / (steps * steps))
            pixels[x, y] = (level, level, level, alpha)

    return image


def _inside_rounded(px: float, py: float, width: int, height: int, radius: float) -> bool:
    if px < 0.0 or py < 0.0 or px > width or py > height:
        return False

    r = min(radius, width / 2.0, height / 2.0)
    if r <= 0.0:
        return True

    # Distance to the nearest corner centre, only relevant inside the corner squares.
    cx = min(max(px, r), width - r)
    cy = min(max(py, r), height - r)
    dx = px - cx
    dy = py - cy
    return dx * dx + dy * dy <= r * r


def draw_shape(
    width: int,
    height: int,
    inside: Callable[[float, float], bool],
    level: int = 255,
) -> Image.Image:
    """Rasterises an arbitrary shape into an anti-aliased white mask."""
    image = Image.new("RGBA", (width, height), (255, 255, 255, 0))
    pixels = image.load()
    steps = SUPERSAMPLE

    for y in range(height):
        for x in range(width):
            covered = 0
            for sub_y in range(steps):
                for sub_x in range(steps):
                    px = x + (sub_x + 0.5) / steps
                    py = y + (sub_y + 0.5) / steps
                    if inside(px, py):
                        covered += 1

            if covered == 0:
                continue

            alpha = round(255 * covered / (steps * steps))
            pixels[x, y] = (level, level, level, alpha)

    return image


def _distance_to_segment(px: float, py: float, ax: float, ay: float, bx: float, by: float) -> float:
    vx = bx - ax
    vy = by - ay
    length_sq = vx * vx + vy * vy
    if length_sq <= 1e-9:
        return math.hypot(px - ax, py - ay)
    t = ((px - ax) * vx + (py - ay) * vy) / length_sq
    t = max(0.0, min(1.0, t))
    return math.hypot(px - (ax + t * vx), py - (ay + t * vy))


def save(image: Image.Image, name: str) -> None:
    path = os.path.join(OUT_DIR, name)
    image.save(path, optimize=True)
    print(f"wrote {path} ({image.width}x{image.height})")


def build() -> None:
    os.makedirs(OUT_DIR, exist_ok=True)

    # Text field and select closed field: 32x32 with an 8px corner, so a 18px tall
    # widget keeps its rounded ends after nine-slicing.
    save(rounded_mask(32, 32, 7.0, 250, 210), "input_field.png")

    # Dropdown popup: slightly lighter than the sunken surface it opens over.
    save(rounded_mask(32, 32, 7.0, 250, 228), "popup.png")

    # Hover fill for a single option row; nearly flat so the tint reads cleanly.
    save(rounded_mask(16, 16, 3.0, 255, 255), "option_hover.png")

    # Checkbox plate, unchecked and checked. The check mark itself is a separate
    # asset so the caller can tint the mark independently of the plate.
    save(rounded_mask(20, 20, 4.0, 250, 214), "checkbox_unchecked.png")
    save(rounded_mask(20, 20, 4.0, 252, 224), "checkbox_checked.png")

    # A check mark drawn as two strokes, thick enough to survive at 1x GUI scale.
    def check_inside(px: float, py: float) -> bool:
        first = _distance_to_segment(px, py, 4.2, 9.6, 7.8, 13.2)
        second = _distance_to_segment(px, py, 7.8, 13.2, 15.4, 5.6)
        return first <= 1.35 or second <= 1.35

    save(draw_shape(20, 20, check_inside), "check_mark.png")

    # Chevron pointing down, used by the select field and by the popup indicators.
    def chevron_inside(px: float, py: float) -> bool:
        first = _distance_to_segment(px, py, 1.6, 3.4, 5.5, 7.2)
        second = _distance_to_segment(px, py, 5.5, 7.2, 9.4, 3.4)
        return first <= 1.25 or second <= 1.25

    save(draw_shape(11, 11, chevron_inside), "chevron_down.png")


if __name__ == "__main__":
    build()
