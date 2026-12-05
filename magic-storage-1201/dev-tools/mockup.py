"""Renders a 1:1 layout mockup of the Magic Storage terminal screens (no game needed).

Run: python3 dev-tools/mockup.py  ->  docs/gui-mockups.png
"""
from PIL import Image, ImageDraw, ImageFont

S = 3
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
f_body = ImageFont.truetype(FONT, 7 * S)
f_title = ImageFont.truetype(BOLD, 7 * S)
f_cap = ImageFont.truetype(BOLD, 10 * S)
f_head = ImageFont.truetype(BOLD, 13 * S)

THEMES = {
    "amethyst": dict(panel=(0x12, 0x0A, 0x1E), edge=(0x8A, 0x5C, 0xF6), slot_b=(0x3B, 0x2A, 0x5C),
                     slot_f=(0x0E, 0x08, 0x18), field_b=(0x4B, 0x36, 0x70), field_f=(0x24, 0x16, 0x36),
                     text=(0xE8, 0xE0, 0xF5), dim=(0x9E, 0x86, 0xC8), btn=(0x2A, 0x1B, 0x44),
                     btn_h=(0x3A, 0x27, 0x60), tab=(0x4B, 0x2E, 0x80)),
    "emerald": dict(panel=(0x0A, 0x1E, 0x14), edge=(0x4F, 0xD0, 0x8A), slot_b=(0x2A, 0x5C, 0x3B),
                    slot_f=(0x08, 0x18, 0x0E), field_b=(0x36, 0x70, 0x4B), field_f=(0x16, 0x36, 0x2A),
                    text=(0xE0, 0xF5, 0xE8), dim=(0x86, 0xC8, 0xA6), btn=(0x1B, 0x44, 0x2E),
                    btn_h=(0x27, 0x60, 0x40), tab=(0x2E, 0x80, 0x50)),
}
# 1:1 copy of AbstractStorageMenu geometry so the mockup never drifts from the code
TAB_ROW_Y = 21
SEARCH_Y = 39
CATEGORY_TOP = 55
CATEGORY_ROW_STEP = 14
CATEGORY_GAP = 3
BAR_Y = 98
VIEW_TOP = 102
CRAFT_LEFT = 8
CRAFT_TOP = 60
CRAFT_ARROW_X = 84
CRAFT_ARROW_WIDTH = 44
CRAFT_RESULT_X = 150
CRAFT_RESULT_Y = 78
CRAFT_SOURCE_Y = 100
SMELT_INPUT_X = 8
SMELT_INPUT_Y = 62
SMELT_INPUT_STEP = 18
SMELT_BAR_Y = 82
SMELT_FUEL_X = 8
SMELT_FUEL_Y = 90
SMELT_RESULT_X = 150
SMELT_RESULT_Y = 64
SMELT_ARROW_X = 86
SMELT_ARROW_Y = 69
SMELT_ARROW_WIDTH = 56
SMELT_ARROW_HEIGHT = 8

BAR_BACK = (0x24, 0x16, 0x36)
BAR_LOW = (0x4F, 0xC3, 0xA1)
BAR_MID = (0xE0, 0xB4, 0x4A)
BAR_FULL = (0xE0, 0x57, 0x4A)

ITEMS = [
    ((0x8A, 0x8A, 0x8A), "I"), ((0xC8, 0x7B, 0x3C), "C"), ((0xF0, 0xE0, 0x50), "G"),
    ((0x6E, 0xA0, 0xE0), "D"), ((0x4F, 0xC3, 0xA1), "E"), ((0xB0, 0x50, 0xD0), "A"),
    ((0xE0, 0x57, 0x4A), "R"), ((0xE8, 0xE0, 0xF5), "Q"), ((0x5B, 0x8C, 0x3C), "L"),
    ((0x30, 0x30, 0x38), "K"),
]


def px(v):
    return int(round(v * S))


class Panel:
    def __init__(self, draw, ox, oy, w, h, theme):
        self.d, self.ox, self.oy, self.w, self.h = draw, ox, oy, w, h
        self.t = THEMES[theme]

    def rect(self, x0, y0, x1, y1, color):
        self.d.rectangle([px(self.ox + x0), px(self.oy + y0),
                          px(self.ox + x1) - 1, px(self.oy + y1) - 1], fill=color)

    def text(self, s, x, y, color=None, font=None):
        self.d.text((px(self.ox + x), px(self.oy + y)), s, font=font or f_body, fill=color or self.t["dim"])

    def text_right(self, s, x_right, y, color=None, font=None):
        w = self.d.textlength(s, font=font or f_body) / S
        self.text(s, x_right - w, y, color, font)

    def text_center(self, s, x_center, y, color=None, font=None):
        w = self.d.textlength(s, font=font or f_body) / S
        self.text(s, x_center - w / 2, y, color, font)

    def button(self, x, y, w, h, label, selected=False):
        fill = self.t["tab"] if selected else self.t["btn"]
        edge = self.t["edge"] if selected else self.t["slot_b"]
        self.rect(x, y, x + w, y + h, edge)
        self.rect(x + 1, y + 1, x + w - 1, y + h - 1, fill)
        self.text_center(label, x + w / 2, y + (h - 7) / 2, self.t["text"])

    def slot(self, x, y, item=None, count=None, favorite=False):
        self.rect(x - 1, y - 1, x + 17, y + 17, self.t["slot_b"])
        self.rect(x, y, x + 16, y + 16, self.t["slot_f"])
        if item:
            color, label = item
            self.rect(x + 2, y + 2, x + 14, y + 14, color)
            self.text(label, x + 4, y + 4, (20, 12, 26), f_title)
        if count and count != 1:
            # vanilla font, full size, at most three characters: never spills into the next slot
            text = count_label(count)
            font = ImageFont.truetype(FONT, max(6, int(7 * S * 0.75)))
            tw = self.d.textlength(text, font=font) / S
            self.d.text((px(self.ox + x + 17 - tw), px(self.oy + y + 17 - 8 * 0.75)), text,
                        font=font, fill=self.t["text"])
        if favorite:
            gold = (0xFF, 0xD2, 0x4A)
            for (a, b, c, dd) in ((2, 0, 3, 2), (1, 1, 4, 3), (0, 2, 5, 4), (1, 4, 4, 5), (2, 5, 3, 6)):
                self.rect(x + a, y + b, x + c, y + dd, gold)

    def frame(self, title, settings=True):
        self.rect(0, 0, self.w, self.h, self.t["panel"])
        self.rect(0, 0, self.w, 2, self.t["edge"])
        self.rect(0, self.h - 1, self.w, self.h, self.t["slot_b"])
        self.text(title, 8, 7, self.t["text"], f_title)
        if settings:
            self.button(112, 5, 56, 12, "Настройки")

    def tabs(self, labels, active):
        self.rect(6, TAB_ROW_Y + 16, self.w - 6, TAB_ROW_Y + 17, self.t["field_b"])
        x = 8
        for i, label in enumerate(labels):
            self.button(x, TAB_ROW_Y, 50, 12, label, selected=(i == active))
            x += 55

    def search_row(self, ratio):
        self.rect(7, SEARCH_Y - 1, 103, SEARCH_Y + 13, self.t["field_b"])
        self.rect(8, SEARCH_Y, 102, SEARCH_Y + 12, self.t["field_f"])
        self.text("Поиск...", 10, SEARCH_Y + 3, (0x6A, 0x57, 0x8C))
        self.button(108, SEARCH_Y, 32, 12, "А-Я")
        self.button(146, SEARCH_Y, 12, 12, "<")
        self.button(160, SEARCH_Y, 12, 12, ">")
        self.rect(8, BAR_Y, 168, BAR_Y + 2, BAR_BACK)
        fill = int(160 * ratio)
        color = BAR_FULL if ratio > 0.9 else BAR_MID if ratio > 0.7 else BAR_LOW
        if fill:
            self.rect(8, BAR_Y, 8 + fill, BAR_Y + 2, color)

    def categories(self, active=0):
        labels = ["Все", "Оружие", "Броня", "Еда", "Зелья", "Инструменты", "Блоки", "Материалы", "Прочее"]
        x, y = 8, CATEGORY_TOP
        for i, label in enumerate(labels):
            w = len(label) * 6 + 6
            if x + w > self.w - 8 and x > 8:
                x = 8
                y += CATEGORY_ROW_STEP
            self.button(x, y, w, 12, label, selected=(i == active))
            x += w + CATEGORY_GAP

    def footer(self, y, page=None, usage=None, merged=False):
        self.button(8, y, 56, 12, "Сложить")
        if page is None:
            return
        self.button(68, y, 26, 12, "Всё" if merged else "1x", selected=merged)
        self.text(page, 104, y + 2, self.t["dim"])
        self.text_right(usage, 168, y + 2, self.t["dim"])

    def player(self, top, favorites=()):
        self.text("Инвентарь", 8, top - 14, self.t["dim"])
        for r in range(3):
            for c in range(9):
                self.slot(8 + c * 18, top + r * 18, None, None, (r * 9 + c) in favorites)
        for c in range(9):
            self.slot(8 + c * 18, top + 58, None, None, (27 + c) in favorites)

    def storage_grid(self, rows, fill_ratio, merged=False):
        n = rows * 9
        for i in range(n):
            x = 8 + (i % 9) * 18
            y = VIEW_TOP + (i // 9) * 18
            if i < int(n * fill_ratio):
                item = ITEMS[i % len(ITEMS)]
                counts = [192, 64, 3313, 7, 16256, 33, 512, 8, 1]
                count = counts[i % len(counts)] if merged else (i * 7 % 60) + 1
                self.slot(x, y, item, count)
            else:
                self.slot(x, y)

    def craft_area(self, from_network=True):
        self.rect(CRAFT_ARROW_X, CRAFT_TOP + 23, CRAFT_ARROW_X + CRAFT_ARROW_WIDTH, CRAFT_TOP + 31, self.t["field_f"])
        self.rect(CRAFT_ARROW_X, CRAFT_TOP + 24, CRAFT_ARROW_X + 26, CRAFT_TOP + 30, self.t["edge"])
        for r in range(3):
            for c in range(3):
                self.slot(CRAFT_LEFT + c * 18, CRAFT_TOP + r * 18, ITEMS[(r * 3 + c) % len(ITEMS)])
        self.slot(CRAFT_RESULT_X, CRAFT_RESULT_Y, ((0xE8, 0xB0, 0x50), "T"), 4)
        # checkbox: where ingredients come from
        bx, by = CRAFT_ARROW_X, CRAFT_SOURCE_Y
        self.rect(bx - 1, by - 1, bx + 9, by + 9, self.t["field_b"])
        self.rect(bx, by, bx + 8, by + 8, self.t["field_f"])
        if from_network:
            self.rect(bx + 1, by + 1, bx + 7, by + 7, self.t["text"])
            self.rect(bx + 2, by + 2, bx + 6, by + 6, self.t["field_f"])
        self.text("Из хранилища" if from_network else "Из имеющегося", bx + 13, by + 1, self.t["text"])
        # craft amount the network can still pay for + the two things worth knowing
        self.text("Можно скрафтить: 12", CRAFT_LEFT, CRAFT_TOP + 62, self.t["text"])
        self.text("Shift+клик — крафт всего", CRAFT_LEFT, CRAFT_TOP + 74, self.t["dim"])
        self.text("Ctrl+клик — рецепт", CRAFT_LEFT, CRAFT_TOP + 85, self.t["dim"])

    def smelt_area(self, types=1, lanes=1, speed=100):
        # input slot per item type, each with its own progress bar
        demo = [((0xC8, 0xC8, 0xCE), "I"), ((0xF0, 0xD8, 0x60), "G"), ((0xE0, 0x7C, 0x3C), "C"), ((0xA8, 0x78, 0x60), "N")]
        for i in range(types):
            self.slot(SMELT_INPUT_X + i * SMELT_INPUT_STEP, SMELT_INPUT_Y, demo[i % len(demo)], 32 if i == 0 else None)
            bx = SMELT_INPUT_X + i * SMELT_INPUT_STEP + 1
            self.rect(bx, SMELT_BAR_Y, bx + 16, SMELT_BAR_Y + 3, self.t["field_f"])
            self.rect(bx, SMELT_BAR_Y, bx + int(16 * (0.7 - 0.15 * i)), SMELT_BAR_Y + 3, BAR_FULL)
        self.slot(SMELT_RESULT_X, SMELT_RESULT_Y, ((0xE8, 0xB0, 0x50), "T"), 5)
        self.rect(SMELT_ARROW_X, SMELT_ARROW_Y, SMELT_ARROW_X + SMELT_ARROW_WIDTH, SMELT_ARROW_Y + SMELT_ARROW_HEIGHT, self.t["field_f"])
        self.rect(SMELT_ARROW_X, SMELT_ARROW_Y + 3, SMELT_ARROW_X + SMELT_ARROW_WIDTH - 6, SMELT_ARROW_Y + 5, self.t["edge"])
        self.slot(SMELT_FUEL_X, SMELT_FUEL_Y, ITEMS[9], 12)
        fx, fy = SMELT_FUEL_X + 22, SMELT_FUEL_Y + 2
        self.rect(fx - 1, fy - 1, fx + 11, fy + 11, self.t["field_b"])
        self.rect(fx, fy, fx + 10, fy + 10, self.t["field_f"])
        self.rect(fx + 1, fy + 2, fx + 9, fy + 9, BAR_FULL)
        badge = []
        if lanes > 1:
            badge.append(f"x{lanes}")
        if speed > 100:
            badge.append(f"+{speed - 100}%")
        if badge:
            self.text("  ".join(badge), SMELT_ARROW_X, SMELT_BAR_Y + 6, self.t["dim"])


def count_label(count):
    if count < 1000:
        return str(count)
    if count < 999_500:
        return f"{round(count / 1000)}k"
    return f"{round(count / 1_000_000)}M"


def caption(draw, x, y, title, subtitle):
    draw.text((x, y), title, font=f_cap, fill=(0xD8, 0xC6, 0xFF))
    draw.text((x, y + px(11)), subtitle, font=f_body, fill=(0x9E, 0x86, 0xC8))


CAP = 26
GAP = 30

panels = []


def add_panel(w, h, kind, theme="amethyst"):
    panels.append((w, h, kind, theme))


add_panel(176, 308, "storage5")
add_panel(176, 272, "craft")
add_panel(176, 272, "smelt")
add_panel(176, 308, "emerald_storage")
add_panel(248, 132, "settings")

row1 = panels[:3]
row2 = panels[3:]
widths = [sum(p[0] for p in row1) * S + px(GAP) * 4,
          sum(p[0] for p in row2) * S + px(GAP) * 3]
W = int(max(widths))
H = px(CAP) * 4 + max(p[1] for p in row1) * S + max(p[1] for p in row2) * S
img = Image.new("RGB", (W, H), (0x07, 0x05, 0x0C))
d = ImageDraw.Draw(img)

TERMINAL_TITLES = {"storage5": "Терминал доступа", "craft": "Терминал крафта",
                   "smelt": "Терминал плавки", "emerald_storage": "Терминал доступа"}

y_cursor = px(6)
for row in (row1, row2):
    x_cursor = px(GAP)
    for (w, h, kind, theme) in row:
        theme_name = "emerald" if kind.startswith("emerald") else "amethyst"
        if kind == "settings":
            caption(d, x_cursor, y_cursor, "Настройки терминала", f"{w}x{h}  ·  масштаб / тема / шрифт")
        else:
            caption(d, x_cursor, y_cursor, TERMINAL_TITLES[kind],
                    f"{w}x{h}  ·  тема {theme_name}" + ("  ·  вкладка «Плавка»" if kind == "smelt"
                     else "  ·  вкладка «Крафт»" if kind == "craft" else "  ·  вкладки всей сети"))
		# panel
        p = Panel(d, x_cursor / S, (y_cursor + px(CAP)) / S, w, h, theme_name)
        if kind == "settings":
            t = THEMES[theme_name]
            p.rect(0, 0, w, h, t["panel"])
            p.rect(0, 0, w, 2, t["edge"])
            p.rect(0, h - 1, w, h, t["slot_b"])
            p.text("Настройки терминала", 12, 10, t["text"], f_title)
            p.rect(12, 23, w - 12, 24, t["field_b"])
            rows = [("Масштаб окна мода", "100%"), ("Цветовая тема", "Аметист"),
                    ("Начертание шрифта", "Обычный")]
            y = 28
            for label, value in rows:
                p.text(label, 12, y + 3, t["dim"])
                p.button(148, y, 16, 12, "<")
                p.text_center(value, 190, y + 3, t["text"])
                p.button(216, y, 16, 12, ">")
                y += 24
            p.button((248 - 80) / 2, 106, 80, 14, "Назад")
        else:
            p.frame(TERMINAL_TITLES[kind])
            if kind == "storage5":
                p.tabs(["Сеть", "Крафт", "Плавка"], 0)
                p.search_row(0.42)
                p.categories(0)
                p.storage_grid(5, 0.75, merged=True)
                p.footer(198, "1/1", "96/256", True)
                p.player(226, favorites=(0, 2, 31))
            elif kind in ("craft", "emerald_storage"):
                p.tabs(["Сеть", "Крафт", "Плавка"], 1 if kind == "craft" else 0)
                if kind == "craft":
                    p.craft_area()
                    p.footer(162)
                else:
                    p.search_row(0.42)
                    p.categories(0)
                    p.storage_grid(5, 0.75, merged=True)
                    p.footer(198, "1/1", "96/256", False)
                p.player(190 if kind == "craft" else 226, favorites=(0, 2, 31))
            elif kind == "smelt":
                p.tabs(["Сеть", "Крафт", "Плавка"], 2)
                p.smelt_area(types=4, lanes=2, speed=125)
                p.footer(162, "1/1", "172/288")
                p.player(190, favorites=(0, 2, 31))
        x_cursor += w * S + px(GAP)
    y_cursor += px(CAP) + max(p[1] for p in row) * S + px(18)

img.save("/home/user/magic-storage/docs/gui-mockups.png")
print("saved", img.size)
