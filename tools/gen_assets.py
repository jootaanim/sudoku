#!/usr/bin/env python3
"""초간단 스도쿠 런처 아이콘·스토어 에셋 생성 (PIL).

아이콘 원본: downloads/sudoku-icons/01-blue-sudoku-grid.png
(파란 3D 1·5·9 그리드 — 사용자가 고른 1번 시안)
배경색은 원본 모서리에서 실측한 흰색(#FFFFFF)이며, 적응형 아이콘
전경은 원본 전체를 108dp 캔버스 가운데 92dp 로 배치해 경계가 이어지도록 한다.
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
OUT_STORE = "/workspace/downloads/sudoku-store-v1.0.0"
SRC = "/workspace/downloads/sudoku-icons/01-blue-sudoku-grid.png"
PREVIEW_DIR = "/workspace/tmp/sudoku-icon-preview"

BG_TOP = "#FFFFFF"
BG_BOTTOM = "#F4F7FC"
BG_RGB = (255, 255, 255)

ADAPTIVE_ART_DP = 92.0
ADAPTIVE_CANVAS_DP = 108.0


def load_src():
    return Image.open(SRC).convert("RGB")


def rounded_mask(size, radius_frac=0.223, kind="rounded"):
    s4 = size * 4
    m = Image.new("L", (s4, s4), 0)
    d = ImageDraw.Draw(m)
    if kind == "circle":
        d.ellipse([0, 0, s4 - 1, s4 - 1], fill=255)
    else:
        d.rounded_rectangle([0, 0, s4 - 1, s4 - 1], radius=int(s4 * radius_frac), fill=255)
    return m.resize((size, size), Image.LANCZOS)


def make_full_icon(src, size, kind="rounded"):
    """원본 전체를 라운드/원형 마스크로 잘라 낸 레거시 런처 아이콘."""
    img = src.resize((size, size), Image.LANCZOS).convert("RGBA")
    mask = rounded_mask(size, kind=kind)
    img.putalpha(mask)
    return img


def make_foreground(src, canvas_px):
    """108dp 캔버스 가운데에 원본을 92dp 로 배치 — 배경색과 원본 모서리 색이 같아 이어져 보인다."""
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    art = src.resize((art_px, art_px), Image.LANCZOS).convert("RGBA")
    art.putalpha(rounded_mask(art_px, radius_frac=0.22, kind="rounded"))
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(art, (off, off))
    return out


def artwork_alpha(src, size):
    """테마(모노크롬) 아이콘용 — 흰 배경과 확실히 다른 부분(파란 타일)만 글리프로."""
    im = src.resize((size, size), Image.LANCZOS).convert("RGB")
    a = np.asarray(im).astype(np.float32)
    bg = np.array(BG_RGB, dtype=np.float32)
    d = np.sqrt(((a - bg) ** 2).sum(axis=2))
    mask = (d > 45).astype(np.uint8) * 255
    al = Image.fromarray(mask, "L").filter(ImageFilter.GaussianBlur(max(0.7, size / 430.0)))
    return al


def make_monochrome(src, canvas_px):
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    alpha = artwork_alpha(src, art_px)
    glyph = Image.new("RGBA", (art_px, art_px), (255, 255, 255, 255))
    glyph.putalpha(alpha)
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(glyph, (off, off))
    return out


def bg_gradient(size):
    c0 = np.array([255.0, 255.0, 255.0], dtype=np.float32)
    c1 = np.array([244.0, 247.0, 252.0], dtype=np.float32)
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    t = (yy / (size - 1))[..., None]
    arr = c0 + (c1 - c0) * t
    return Image.fromarray(arr.clip(0, 255).astype(np.uint8), "RGB").convert("RGBA")


def write_adaptive_xml():
    xml = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
"""
    d = os.path.join(RES, "mipmap-anydpi-v26")
    os.makedirs(d, exist_ok=True)
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        with open(os.path.join(d, name), "w", encoding="utf-8") as f:
            f.write(xml)

    bg = f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- 밝은 흰색 그라디언트 (아이콘 원본 배경 실측: 상단 {BG_TOP} → 하단 {BG_BOTTOM}) -->
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="54"
                android:startY="0"
                android:endX="54"
                android:endY="108"
                android:startColor="{BG_TOP}"
                android:endColor="{BG_BOTTOM}" />
        </aapt:attr>
    </path>
</vector>
"""
    dd = os.path.join(RES, "drawable")
    os.makedirs(dd, exist_ok=True)
    with open(os.path.join(dd, "ic_launcher_background.xml"), "w", encoding="utf-8") as f:
        f.write(bg)


def main():
    src = load_src()
    densities = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
    for name, scale in densities.items():
        folder = os.path.join(RES, f"mipmap-{name}")
        os.makedirs(folder, exist_ok=True)
        legacy_size = int(round(48 * scale))
        fg_size = int(round(ADAPTIVE_CANVAS_DP * scale))
        make_full_icon(src, legacy_size, "rounded").save(os.path.join(folder, "ic_launcher.png"), optimize=True)
        make_full_icon(src, legacy_size, "circle").save(os.path.join(folder, "ic_launcher_round.png"), optimize=True)
        make_foreground(src, fg_size).save(os.path.join(folder, "ic_launcher_foreground.png"), optimize=True)
        make_monochrome(src, fg_size).save(os.path.join(folder, "ic_launcher_monochrome.png"), optimize=True)

    write_adaptive_xml()

    # Play 스토어 512 아이콘 — 원본 정사각(불투명) 그대로 512 로 축소
    os.makedirs(OUT_STORE, exist_ok=True)
    icon512 = src.resize((512, 512), Image.LANCZOS)
    icon512.save(os.path.join(OUT_STORE, "icon-512.png"), optimize=True)
    docs_icon = os.path.join(ROOT, "docs", "icon-512.png")
    if os.path.isdir(os.path.dirname(docs_icon)):
        icon512.save(docs_icon, optimize=True)

    # 미리보기(원형·라운드·모노크롬)
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    fg432 = make_foreground(src, 432)
    mono432 = make_monochrome(src, 432)
    bg432 = bg_gradient(432)
    comp = Image.alpha_composite(bg432, fg432)
    for kind in ("circle", "rounded"):
        m = rounded_mask(432, kind=kind)
        out = Image.new("RGBA", (432, 432), (242, 244, 246, 255))
        out.paste(comp, (0, 0), m)
        out.save(os.path.join(PREVIEW_DIR, f"preview_{kind}.png"))
    out = Image.new("RGBA", (432, 432), (24, 24, 28, 255))
    tint = Image.new("RGBA", (432, 432), (214, 232, 255, 255))
    tint.putalpha(mono432.split()[3])
    Image.alpha_composite(out, tint).save(os.path.join(PREVIEW_DIR, "preview_monochrome.png"))
    print("icons done")


if __name__ == "__main__":
    main()
