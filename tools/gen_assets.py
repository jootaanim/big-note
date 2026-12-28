#!/usr/bin/env python3
"""초간단 큰글씨메모장 런처 아이콘·스토어 에셋 생성 (PIL).

아이콘 원본: downloads/big-note-icons/01-blue-big-note.png
(파란 3D 메모지 + 노란 연필 — 사용자가 고른 1번 시안)
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
OUT_STORE = "/workspace/downloads/big-note-store-v1.0.0"
SRC = "/workspace/downloads/big-note-icons/01-blue-big-note.png"
PREVIEW_DIR = "/workspace/tmp/big-note-icon-preview"

# 적응형 아이콘(108dp 캔버스)에서 메모지 타일 아트워크를 86dp 로 배치.
ADAPTIVE_ART_DP = 86.0
ADAPTIVE_CANVAS_DP = 108.0

# 배경 파랑 (원본 파란 타일 실측: 좌상단 하이라이트 → 중앙 → 우하단)
BG_START = "#5E9EF4"
BG_MID = "#3D88EE"
BG_END = "#2F76E3"
BG_START_RGB = (94, 158, 244)
BG_MID_RGB = (61, 136, 238)
BG_END_RGB = (47, 118, 227)


def load_src():
    return Image.open(SRC).convert("RGB")


def blueness(arr):
    """파란 타일 정도 (0..1). 파랑은 B-R 이 크고, 흰 종이·노란 연필은 작다."""
    R = arr[..., 0].astype(np.float32)
    G = arr[..., 1].astype(np.float32)
    B = arr[..., 2].astype(np.float32)
    return np.clip(((B - R) - 40.0) / 90.0, 0.0, 1.0)


def tile_bbox(src):
    """파란 타일의 경계 상자 (x0, y0, x1, y1)."""
    a = np.asarray(src).astype(np.float32)
    mask = blueness(a) > 0.5
    ys, xs = np.where(mask)
    x0, x1 = int(xs.min()), int(xs.max()) + 1
    y0, y1 = int(ys.min()), int(ys.max()) + 1
    side = max(x1 - x0, y1 - y0)
    cx, cy = (x0 + x1) // 2, (y0 + y1) // 2
    half = side // 2
    return max(0, cx - half), max(0, cy - half), min(src.width, cx + half), min(src.height, cy + half)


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
    """원본의 파란 라운드 타일만 잘라 모서리는 투명(또는 원형)으로."""
    box = tile_bbox(src)
    tile = src.crop(box).resize((size, size), Image.LANCZOS).convert("RGBA")
    tile.putalpha(rounded_mask(size, kind=kind))
    return tile


def artwork_alpha(src, size):
    """타일 안에서 파란 배경을 뺀 ‘메모지·연필’ 실루엣 알파(0..255)."""
    box = tile_bbox(src)
    im = src.crop(box).resize((size, size), Image.LANCZOS).convert("RGB")
    a = np.asarray(im).astype(np.float32)
    R, G, B = a[..., 0], a[..., 1], a[..., 2]
    # 파란 타일(B-R 큼)은 0, 흰 종이·노란 연필(B-R 작음)은 1
    alpha = np.clip((90.0 - (B - R)) / 60.0, 0.0, 1.0)
    # 타일 안쪽만 (모서리 바깥 배경 제거)
    rmask = np.asarray(rounded_mask(size, radius_frac=0.223)).astype(np.float32) / 255.0
    alpha *= rmask
    al = Image.fromarray((alpha * 255.0 + 0.5).astype(np.uint8), "L")
    al = al.filter(ImageFilter.GaussianBlur(max(0.6, size / 600.0)))
    return al


def make_foreground(src, canvas_px):
    """108dp 캔버스 가운데에 메모지 타일을 86dp 로 배치."""
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    art = make_full_icon(src, art_px, "rounded")
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(art, (off, off))
    return out


def make_monochrome(src, canvas_px):
    """테마 아이콘용 모노크롬 글리프(흰색·투명)."""
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    alpha = artwork_alpha(src, art_px)
    glyph = Image.new("RGBA", (art_px, art_px), (255, 255, 255, 255))
    glyph.putalpha(alpha)
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(glyph, (off, off))
    return out


def bg_gradient(size):
    """ic_launcher_background.xml 과 같은 대각선 그라디언트."""
    c0 = np.array(BG_START_RGB, dtype=np.float32)
    c1 = np.array(BG_MID_RGB, dtype=np.float32)
    c2 = np.array(BG_END_RGB, dtype=np.float32)
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    t = (xx + yy) / (2.0 * (size - 1))
    arr = np.where((t < 0.5)[..., None], c0 + (c1 - c0) * (t / 0.5)[..., None],
                   c1 + (c2 - c1) * ((t - 0.5) / 0.5)[..., None])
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


def write_bg_vector():
    bg = f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- 파란 그라디언트 (아이콘 원본 배경 실측: 좌상단 {BG_START} → 중앙 {BG_MID} → 우하단 {BG_END}) -->
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="0"
                android:startY="0"
                android:endX="108"
                android:endY="108"
                android:startColor="{BG_START}"
                android:centerColor="{BG_MID}"
                android:endColor="{BG_END}" />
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
    print("tile bbox:", tile_bbox(src))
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
    write_bg_vector()

    # Play 스토어 512 아이콘 — 모서리는 같은 파랑 그라디언트로 채운 정사각(RGB, 투명 없음)
    os.makedirs(OUT_STORE, exist_ok=True)
    bg512 = bg_gradient(512)
    icon = make_full_icon(src, 512, "rounded")
    icon512 = Image.alpha_composite(bg512, icon).convert("RGB")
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
