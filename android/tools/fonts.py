#!/usr/bin/env python3
"""Makes the small fonts in keyboard/assets/fonts from the full ones by Google.

  pip install fonttools
  python3 android/tools/fonts.py RobotoFlex.ttf MaterialSymbolsRounded.ttf MaterialSymbolsRounded.codepoints [folder]

The folder is only needed to make the fonts for the keys again. It holds these, from https://github.com/google/fonts, as
cond.ttf (Roboto Condensed), serif.ttf (Noto Serif), type.ttf (Courier Prime Bold), casual.ttf (Comic Neue Bold) and cursive.ttf (Dancing Script).

Every icon named in changelog.json has to be in ICONS or in the changelog, which is read here too.
"""
import json, sys, pathlib
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont
from fontTools import subset

ICONS = """home settings palette keyboard close check arrow_back chevron_right keyboard_arrow_down keyboard_arrow_up
delete add edit search refresh download system_update install_mobile rocket_launch celebration history mobile_check wand_stars
spellcheck keyboard_alt text_fields format_size content_paste content_copy image screenshot photo_library colorize
format_color_fill touch_app swipe gesture mic translate language dialpad pin emoji_emotions open_in_full aspect_ratio
vibration water_drop bubble_chart hexagon category tune toggle_on lock shield shield_lock wifi wifi_off cloud_off
notifications new_releases auto_awesome bolt speed bug_report build star favorite thumb_up light_mode dark_mode
contrast smartphone tablet battery_saver memory storage folder link call mail payments calculate functions
local_fire_department insights bar_chart grid_view view_compact space_bar backspace keyboard_return
keyboard_capslock shortcut short_text dictionary menu_book school info help warning error visibility
visibility_off accessibility_new person group public code share open_in_new send undo redo schedule
timer event today map location_on sell style brush draw layers widgets apps extension sync
published_with_changes update verified security key fingerprint block cancel remove more_vert drag_indicator
graphic_eq record_voice_over hearing abc 123 looks_one looks_two looks_3 format_list_numbered checklist task_alt
invert_colors gradient opacity blur_on animation motion_photos_on stars domino_mask content_cut select_all splitscreen_left""".split()

flex, sym, points = sys.argv[1:4]; faces = pathlib.Path(sys.argv[4]) if len(sys.argv) > 4 else None
assets = pathlib.Path(__file__).parent.parent / "keyboard/assets"
out = assets / "fonts"; out.mkdir(exist_ok=True)

def cut(font, codes, path, layout):
    o = subset.Options(); o.layout_features = layout; o.name_IDs = [0, 1, 2, 13, 14]; o.notdef_outline = True; o.hinting = False; o.glyph_names = False
    s = subset.Subsetter(o); s.populate(unicodes=codes); s.subset(font); font.save(path); print(path.name, path.stat().st_size)

latin = [*range(0x20, 0x7f), *range(0xa0, 0x180), 0x2013, 0x2014, 0x2018, 0x2019, 0x201c, 0x201d, 0x2022, 0x2026, 0x20b9, 0x2192, 0xd7]
for name, axes in {"title": dict(wdth=125, wght=850, opsz=28), "bold": dict(wdth=108, wght=720, opsz=16), "text": dict(wdth=100, wght=430, opsz=14)}.items():
    f = TTFont(flex); pin = {a.axisTag: a.defaultValue for a in f["fvar"].axes}; pin.update(axes)
    cut(instantiateVariableFont(f, pin), latin, out / f"{name}.ttf", ["kern", "liga", "mark", "ccmp"])

# The fonts for the keys. They come with the app, because phones with a font of their own use it in place of Android's serif, cursive and so on.
# The number makes small letters bigger. Renamed, because a changed font may not keep a reserved name.
signs = sorted({ord(c) for c in "~`|•√π÷×§∆£¢€¥^°={}\\%©®™✓[]¶¿¡«»…–₹₹"})
for name, (axes, big) in ({"cond": (dict(wght=500), 1.04), "serif": (dict(wght=500, wdth=100), 1), "type": ({}, 1.08), "casual": ({}, 1.08), "cursive": (dict(wght=700), 1.22)} if faces else {}).items():
    f = TTFont(faces / f"{name}.ttf")
    if axes: f = instantiateVariableFont(f, axes)
    f["head"].unitsPerEm = round(f["head"].unitsPerEm / big)
    for n in f["name"].names:
        if n.nameID in (1, 3, 4, 6, 16): n.string = f"Rang-{name}"
    cut(f, latin + signs, out / f"key-{name}.ttf", ["mark", "ccmp"])

names = dict(l.split() for l in open(points))
want = set(ICONS)
log = assets / "changelog.json"
if log.exists(): want |= {i["icon"] for r in json.loads(log.read_text())["releases"] for i in r["items"] if i.get("icon")}
missing = want - names.keys()
if missing: sys.exit(f"Not a Material Symbol: {sorted(missing)}")
f, part = TTFont(sym), out / "part.ttf"
cut(f, [int(names[n], 16) for n in want], part, [])
instantiateVariableFont(TTFont(part), dict(GRAD=0, opsz=24, wght=500)).save(out / "icons.ttf"); part.unlink()   # FILL stays variable
(out / "icons.txt").write_text("".join(f"{n} {names[n]}\n" for n in sorted(want)))
