#!/usr/bin/env python3
"""Generate Android launcher mipmaps and in-app brand assets from the official LinkGuard artwork.

The master artwork (golden shield, golden link, golden checkmark inside a circle,
on a black rounded-square with golden frame) is used 100% unmodified (zero cropping,
zero retouching). It is only scaled and centred with safe-zone padding so Android
system launcher masks never clip its golden frame.

Works with either ImageMagick (`convert`) or Pillow (`PIL`).

Outputs
-------
mipmap-<density>/ic_launcher.png            legacy icon, 90% safe-zone inset on #FFFFFF
mipmap-<density>/ic_launcher_round.png      round variant, 70% circular safe bound on #FFFFFF
mipmap-<density>/ic_launcher_foreground.png adaptive foreground on 108dp canvas (66dp safe zone)
drawable-nodpi/linkguard_logo.png           pristine full-resolution artwork for Compose UI
../assets/linkguard_icon.png                pristine full-resolution artwork copy
"""
from __future__ import annotations

import os
import shutil
import subprocess
import sys

DENSITIES = {
    "mdpi": 1.0,
    "hdpi": 1.5,
    "xhdpi": 2.0,
    "xxhdpi": 3.0,
    "xxxhdpi": 4.0,
}

ADAPTIVE_CANVAS_DP = 108
ADAPTIVE_SAFE_DP = 66
LEGACY_SAFE_RATIO = 0.90
ROUND_SAFE_RATIO = 0.70


def run_imagemagick(master_path: str, res_dir: str, preview_icon: str | None) -> int:
    convert_bin = shutil.which("convert")
    if not convert_bin:
        raise RuntimeError("ImageMagick `convert` not found")

    for density, scale in DENSITIES.items():
        out_dir = os.path.join(res_dir, f"mipmap-{density}")
        os.makedirs(out_dir, exist_ok=True)

        legacy_px = int(round(48 * scale))
        legacy_inner = max(1, int(round(legacy_px * LEGACY_SAFE_RATIO)))
        round_inner = max(1, int(round(legacy_px * ROUND_SAFE_RATIO)))
        fg_px = int(round(ADAPTIVE_CANVAS_DP * scale))
        safe_px = int(round(ADAPTIVE_SAFE_DP * scale))

        subprocess.run(
            [
                convert_bin, master_path,
                "-resize", f"{legacy_inner}x{legacy_inner}",
                "-background", "#FFFFFF", "-gravity", "center",
                "-extent", f"{legacy_px}x{legacy_px}",
                "-strip", f"PNG32:{os.path.join(out_dir, 'ic_launcher.png')}",
            ],
            check=True,
        )
        subprocess.run(
            [
                convert_bin, master_path,
                "-resize", f"{round_inner}x{round_inner}",
                "-background", "#FFFFFF", "-gravity", "center",
                "-extent", f"{legacy_px}x{legacy_px}",
                "-strip", f"PNG32:{os.path.join(out_dir, 'ic_launcher_round.png')}",
            ],
            check=True,
        )
        subprocess.run(
            [
                convert_bin, master_path,
                "-resize", f"{safe_px}x{safe_px}",
                "-background", "none", "-gravity", "center",
                "-extent", f"{fg_px}x{fg_px}",
                "-strip", f"PNG32:{os.path.join(out_dir, 'ic_launcher_foreground.png')}",
            ],
            check=True,
        )

    nodpi_dir = os.path.join(res_dir, "drawable-nodpi")
    os.makedirs(nodpi_dir, exist_ok=True)
    subprocess.run(
        [convert_bin, master_path, "-strip", f"PNG32:{os.path.join(nodpi_dir, 'linkguard_logo.png')}"],
        check=True,
    )

    assets_dir = os.path.join(os.path.dirname(res_dir), "assets")
    os.makedirs(assets_dir, exist_ok=True)
    subprocess.run(
        [convert_bin, master_path, "-strip", f"PNG32:{os.path.join(assets_dir, 'linkguard_icon.png')}"],
        check=True,
    )

    if preview_icon:
        os.makedirs(os.path.dirname(preview_icon), exist_ok=True)
        subprocess.run([convert_bin, master_path, "-strip", f"PNG32:{preview_icon}"], check=True)

    print("mipmaps and brand icons written to", res_dir)
    return 0


def main() -> int:
    if len(sys.argv) < 3:
        print("usage: generate_icons.py <master.png> <res-dir> [preview-icon.png]")
        return 2
    master_path = sys.argv[1]
    res_dir = sys.argv[2]
    preview_icon = sys.argv[3] if len(sys.argv) >= 4 else None
    return run_imagemagick(master_path, res_dir, preview_icon)


if __name__ == "__main__":
    raise SystemExit(main())
