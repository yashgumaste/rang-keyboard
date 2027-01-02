"""Builds android/keyboard/assets/emoji-find.txt, the words that the emoji search looks through.
Needs the npm packages emojilib, cldr-annotations-full and cldr-annotations-derived-full, each unpacked in a folder of that name. Run emoji.py and
emojiwords.py first. Usage: python3 emojifind.py <folder with the three>

One line for each emoji, in the order of emoji.txt: the emoji, a tab, the words it is the best match for, a tab, the words it is the next best
match for, a tab, the words of its name, a tab, all other words. _ joins two words. The first line lists popular emojis, which come first among equals. Words are in English, Hinglish, Hindi and Marathi.
"""
import json, pathlib, re, sys, unicodedata

src, assets = pathlib.Path(sys.argv[1]), pathlib.Path(__file__).parent.parent / "android/keyboard/assets"
# Written by hand, the most used ones first.
POPULAR = """😂 ❤️ 🤣 👍 😭 🙏 😘 🥰 😍 😊 🎉 😁 💕 🥺 😅 🔥 ☺️ 🤦 🤷 🙄 😆 🤗 😉 🎂 🤔 👏 🙂 😳 🥳 😎 👌 💜 😔 💪 ✨ 💖 👀 😋 😏 😢 💗 😩 💯 🌹 💞 🎈 💙 😃 😡 💐 😜 🙈 🤞 😄 🤤 🙌 🤪
❣️ 😀 💋 💀 💔 😌 💓 🤩 🙃 😬 😱 😴 🤭 😐 🌞 😒 😇 🌸 😈 🎶 ✌️ 🎊 🥵 😞 💚 ☀️ 🖤 💰 😚 👑 🎁 💥 🙋 😑 🥴 💩 ✅ 👋 🤮 😤 🤢 🌟 ❗ 😥 🌈 💛 😝 😫 😲 🔴 🌻 🤯 💃 👊 🤬 🏃 😕 👁️ ⚡ ☕ 🍀 💦 ⭐ 🦋 🤨 🌺 🤘 🌷 💝 💤 🤝 🐰
😓 💘 🍻 😟 😣 🧐 😠 🤠 😻 🌙 😛 🤙 🐶 🐱 🐈 🐕 🚗 🍕 🍔 🍺 🍎 🏠 🎵 📷 📱 💻 ⏰ 🏏 ⚽ 🇮🇳 🪔 🌧️ 🌊 ✈️ 🚀 🏆 💡 ❌ ❓ 🟢 🔵""".split()
# Short words that people do look for. Other words of one or two letters are mostly country codes, which would get in the way while typing.
SHORT = set("ok tv up hi no go ai pc us uk in ac id vs sd cd om ox x o a b m 5".split())


# What people call a country when it isn't the name of its flag.
CALLED = {"🇺🇸": "usa us america", "🇬🇧": "uk britain", "🇦🇪": "uae dubai"}


def plain(s):
    """Lower case without accents and marks that are often left out. Emojis.plain does the same to what is typed."""
    s = unicodedata.normalize("NFD", s.lower()).replace("\u0901", "\u0902")
    return "".join(c for c in s if not "\u0300" <= c <= "\u036f" and c not in "\u093c\u200c\u200d'’.")


def words(s):
    return [w for w in re.split(r"[\s_\-–/,:;!?()“”\"&|]+", plain(s)) if w and (len(w) > 2 or w in SHORT or not w.isalpha())]


def cldr(lang):
    out = {}
    for p, k in (("cldr-annotations-full", "annotations"), ("cldr-annotations-derived-full", "annotationsDerived")):
        for e, x in json.load(open(src / p / "package" / k / lang / "annotations.json", encoding="utf-8"))[k]["annotations"].items():
            out[e.replace("\ufe0f", "")] = (x.get("tts", []), x.get("default", []))
    return out


lib = json.load(open(src / "emojilib/package/dist/emoji-en-US.json", encoding="utf-8"))
tongues = [cldr(l) for l in ("en", "hi-Latn", "hi", "mr")]
best, second = {}, {}
for l in (assets / "emoji-words.txt").read_text(encoding="utf-8").splitlines():
    es, ws = l.split("\t")
    for i, e in enumerate(es.split(" ")):
        # Phrases stay together, so that "good" does not find the emojis for "good morning" before the ones for "good".
        (second if i else best).setdefault(e, []).extend(plain(w).replace("-", "_") for w in ws.split(" "))
emojis = [e.rstrip("~") for l in (assets / "emoji.txt").read_text(encoding="utf-8").splitlines() for e in l.split(" ")]
flags = {e for e in emojis if "\U0001f1e6" <= e[0] <= "\U0001f1ff" or e[1:].endswith("\U000e007f")}
lines = [" ".join(e for e in POPULAR if e in emojis)]
missing = [e for e in POPULAR + list(best) if e not in emojis]
for e in emojis:
    bare = e.replace("\ufe0f", "")
    name, rest = [], []
    if e in lib:
        name += words(lib[e][0])
        rest += [w for k in lib[e][1:] for w in (words(k) if any(c.isalnum() for c in k) else [k] if " " not in k else [])]
    for t in tongues:
        tts, more = t.get(bare, ([], []))
        name += [w for k in tts for w in words(k)]
        rest += [w for k in more for w in words(k)]
    top = best.get(e, []) + CALLED.get(e, "").split()
    if e in flags and e in lib:
        top += ["_".join(words(lib[e][0])[1:])]
    top = list(dict.fromkeys(w for w in top if w))
    also = [w for w in dict.fromkeys(second.get(e, [])) if w not in top]
    name = [w for w in dict.fromkeys(name) if w not in top]
    rest = [w for w in dict.fromkeys(rest) if w not in top + also + name]
    lines.append("\t".join((e, " ".join(top), " ".join(also), " ".join(name), " ".join(rest))))
p = assets / "emoji-find.txt"
p.write_text("\n".join(lines) + "\n", encoding="utf-8")
print(len(emojis), "emojis", p.stat().st_size, "bytes; not in emoji.txt:", missing)
