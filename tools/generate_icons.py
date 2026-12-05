#!/usr/bin/env python3
"""Generate Android launcher mipmaps from the official LinkGuard artwork.

The master artwork is used unmodified (no cropping, no retouching). It is only
*scaled* and centred on larger canvases so the system never clips its edges.

Outputs
-------
mipmap-<density>/ic_launcher.png            legacy icon, artwork fills the bitmap
mipmap-<density>/ic_launcher_round.png      round variant, artwork inside a 70% circle bound
mipmap-<density>/ic_launcher_foreground.png adaptive foreground, artwork on a 108dp
                                            canvas occupying the 66dp safe zone
Any extra source images are also copied to assets/ for in-app display.
"""
from __future__ import annotations

import os
import sys

from PIL import Image

DENSITIES = {
    "mdpi": 1.0,
    "hdpi": 1.5,
    "xhdpi": 2.0,
    "xxhdpi": 3.0,
    "xxxhdpi": 4.0,
}

# Adaptive icon geometry (dp): canvas 108dp, guaranteed-safe visible zone 66dp.
ADAPTIVE_CANVAS_DP = 108
ADAPTIVE_SAFE_DP = 66
# Round legacy icons are masked to a circle -> keep the square inside the circle.
ROUND_INSET = 0.70


def load_master(path: str) -> Image.Image:
    img = Image.open(path).convert("RGBA")
    return img


def centred(img: Image.Image, canvas: int, fill_ratio: float) -> Image.Image:
    """Scale ``img`` so its longest side is ``fill_ratio * canvas`` and centre it."""
    out = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    target = max(1, int(round(canvas * fill_ratio)))
    scale = target / max(img.size)
    size = (max(1, int(round(img.size[0] * scale))), max(1, int(round(img.size[1] * scale))))
    resized = img.resize(size, Image.LANCZOS)
    offset = ((canvas - size[0]) // 2, (canvas - size[1]) // 2)
    out.alpha_composite(resized, offset)
    return out


def main() -> int:
    if len(sys.argv) < 3:
        print("usage: generate_icons.py <master.png> <res-dir> [extra.png ...]")
        return 2
    master_path, res_dir = sys.argv[1], sys.argv[2]
    master = load_master(master_path)

    for density, scale in DENSITIES.items():
        out_dir = os.path.join(res_dir, f"mipmap-{density}")
        os.makedirs(out_dir, exist_ok=True)

        legacy_px = int(round(48 * scale))
        foreground_px = int(round(ADAPTIVE_CANVAS_DP * scale))

        # Legacy: bitmap edge-to-edge, exactly the artwork.
        master.resize((legacy_px, legacy_px), Image.LANCZOS).save(
            os.path.join(out_dir, "ic_launcher.png")
        )
        # Round: system applies a circular mask, so inset the artwork.
        centred(master, legacy_px, ROUND_INSET).save(
            os.path.join(out_dir, "ic_launcher_round.png")
        )
        # Adaptive foreground: artwork inside the 66/108 safe zone.
        centred(
            master, foreground_px, ADAPTIVE_SAFE_DP / ADAPTIVE_CANVAS_DP
        ).save(os.path.join(out_dir, "ic_launcher_foreground.png"))

    # Keep the pristine artwork available for in-app branding.
    assets_dir = os.path.join(os.path.dirname(res_dir), "assets")
    os.makedirs(assets_dir, exist_ok=True)
    master.save(os.path.join(assets_dir, "linkguard_icon.png"))
    print("mipmaps written to", res_dir)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
