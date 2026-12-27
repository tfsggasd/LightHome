import os, struct, zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SIZES = {
    'mdpi': 48,
    'hdpi': 72,
    'xhdpi': 96,
    'xxhdpi': 144,
    'xxxhdpi': 192,
}

DESIGN = 192.0
BG_RADIUS = 42.0
CELL = 58.0
GAP = 16.0
CLUSTER = CELL * 2 + GAP
CELL_START = (DESIGN - CLUSTER) / 2.0
CELL_RADIUS = 14.0
BG_A = (76, 136, 255)
BG_B = (45, 95, 232)


def inside_round_rect(px, py, x, y, w, h, r):
    if px < x or px > x + w or py < y or py > y + h:
        return False
    cx = min(max(px, x + r), x + w - r)
    cy = min(max(py, y + r), y + h - r)
    dx = px - cx
    dy = py - cy
    return dx * dx + dy * dy <= r * r


def cell_at(px, py):
    for ix in range(2):
        for iy in range(2):
            x = CELL_START + ix * (CELL + GAP)
            y = CELL_START + iy * (CELL + GAP)
            if inside_round_rect(px, py, x, y, CELL, CELL, CELL_RADIUS):
                return True
    return False


def render(size):
    ss = 4
    rows = []
    for y in range(size):
        row = bytearray([0])
        for x in range(size):
            ar = ag = ab = aa = 0.0
            for sy in range(ss):
                py = (y + (sy + 0.5) / ss) * DESIGN / size
                for sx in range(ss):
                    px = (x + (sx + 0.5) / ss) * DESIGN / size
                    if not inside_round_rect(px, py, 0, 0, DESIGN, DESIGN, BG_RADIUS):
                        continue
                    t = min(1.0, max(0.0, (px + py) / (DESIGN * 2.0)))
                    r = BG_A[0] + (BG_B[0] - BG_A[0]) * t
                    g = BG_A[1] + (BG_B[1] - BG_A[1]) * t
                    b = BG_A[2] + (BG_B[2] - BG_A[2]) * t
                    if cell_at(px, py):
                        r, g, b = 255.0, 255.0, 255.0
                    ar += r
                    ag += g
                    ab += b
                    aa += 255.0
            n = ss * ss
            alpha = aa / n
            if aa > 0:
                row += bytes((int(round(ar / (aa / 255.0))),
                              int(round(ag / (aa / 255.0))),
                              int(round(ab / (aa / 255.0))),
                              int(round(alpha))))
            else:
                row += b'\x00\x00\x00\x00'
        rows.append(bytes(row))
    return b''.join(rows)


def png_bytes(width, height, raw):
    def chunk(kind, data):
        return (struct.pack('>I', len(data)) + kind + data
                + struct.pack('>I', zlib.crc32(kind + data) & 0xffffffff))
    return (b'\x89PNG\r\n\x1a\n'
            + chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
            + chunk(b'IDAT', zlib.compress(raw, 9))
            + chunk(b'IEND', b''))


for density, size in SIZES.items():
    folder = os.path.join(ROOT, 'res', 'mipmap-' + density)
    os.makedirs(folder, exist_ok=True)
    path = os.path.join(folder, 'ic_launcher.png')
    with open(path, 'wb') as f:
        f.write(png_bytes(size, size, render(size)))
    print(path, os.path.getsize(path))
