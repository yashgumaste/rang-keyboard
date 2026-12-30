"""Works out how often each key of the Devanagari layout is used, for the FD table in Engine.java.
Usage: python3 devanagari.py <folder of Marathi .mo files>   Needs: pip install wordfreq

Hindi counts come from wordfreq's word list. wordfreq has no Marathi, so those come from the Marathi translations
in Ubuntu's language-pack-mr-base and language-pack-gnome-mr-base. Each language counts for half.
"""
import gettext, pathlib, re, sys
from collections import Counter
from wordfreq import get_frequency_dict

BASE = "ौैाीूबहगदजडोे्िुपरकतचटृॉंमनवलसय"
# The letter you get with shift, and the full vowel typed where a vowel sign can't go
SHIFT = "औऐआईऊभङघधझढओएअइउफऱखथछठःॅँणञ़ळशष"
assert len(SHIFT) == len(BASE)
FULL = {"ृ": "ऋ", "ॉ": "ऑ", "ॅ": "ॲ"}
key = {c: c for c in BASE} | dict(zip(SHIFT, BASE)) | {f: key for key, f in FULL.items()} | {"ॲ": "ॉ", "ऍ": "ॉ"}


def share(count):
    t = Counter()
    for c, n in count.items():
        if c in key:
            t[key[c]] += n
    s = sum(t.values())
    return {k: 100 * t[k] / s for k in BASE}


hi, mr = Counter(), Counter()
for w, f in get_frequency_dict("hi").items():
    for c in w:
        hi[c] += f
for p in pathlib.Path(sys.argv[1]).rglob("*.mo"):
    try:
        cat = gettext.GNUTranslations(open(p, "rb"))
    except (OSError, UnicodeDecodeError):
        continue
    for s in cat._catalog.values():
        mr.update(re.sub(r"[^\u0900-\u097f]", "", str(s)))
print("Marathi letters counted:", sum(mr.values()), file=sys.stderr)
h, m = share(hi), share(mr)
print(",".join(f"{(h[k] + m[k]) / 2:.2f}f" for k in BASE))
