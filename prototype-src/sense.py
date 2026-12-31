"""Builds android/keyboard/assets/sense.bin: how likely a word is after the word or two before it, for autocorrect.
Usage: python3 sense.py <spa.txt> <pairs> [out]

spa.txt is the English and Spanish Tatoeba list that pairs.py uses. pairs holds lines of "word word<TAB>count", added up
from the English Fiction 2-grams of Google Books Ngrams, version 20200217, for books since 1970 (see sense.c).

The file: the number of words, then the words, each with a byte for how common it is. Then, for each word, the words that
are clearly more or less likely after it than usual, with a byte for how likely. Then the same for two words before.
A byte is (log10 of the chance + 9) * 28.
"""
import collections, math, pathlib, re, struct, sys

A = pathlib.Path(__file__).parent.parent / "android/keyboard/assets"
SRC = (pathlib.Path(__file__).parent / "pairs.py").read_text(encoding="utf-8")
CHAT = eval(re.search(r"^CHAT = (\[.*?^\])", SRC, re.S | re.M).group(1))
z = {}
for l in open(A / "words.txt", encoding="utf-8"):
    w, n = l.split()
    z[w.lstrip("!").lower()] = int(n) / 10
NATIVE = {l.strip().lower() for l in open(A / "indian.txt", encoding="utf-8") if l.strip()} - set(z)
for w in NATIVE:
    z[w] = 3.7
z["^"], z[","] = 0, 0
u = {w: 10 ** (v - 9) for w, v in z.items()}

# The books, where "it's" is written as "it 's"
raw, part = collections.defaultdict(dict), {}
END = {"'s", "'m", "'re", "'ll", "'ve", "'d"}
for l in open(sys.argv[2], encoding="utf-8"):
    k, n = l.rstrip("\n").split("\t")
    a, b = k.split(" ")
    raw[a][b] = raw[a].get(b, 0) + int(n)
total = {a: sum(c.values()) for a, c in raw.items()}
SHORT = {}
for w in z:
    m = re.fullmatch(r"([a-z]+)('s|'m|'re|'ll|'ve|'d)", w)
    if m and raw.get(m[1], {}).get(m[2], 0) > 20000:
        SHORT[w] = (m[1], m[2], raw[m[1]][m[2]] / total[m[1]])
# Not is always written out in the books: "don't" is "do not"
for w in z:
    if w.endswith("n't"):
        stem = {"can't": "can", "won't": "will", "shan't": "shall"}.get(w, w[:-3])
        if raw.get(stem, {}).get("not", 0) > 20000:
            SHORT[w] = (stem, "n't", .7 * raw[stem]["not"] / total[stem])
AS = {"n't": "not", "'s": "is", "'m": "am", "'re": "are", "'ll": "will", "'ve": "have", "'d": "would"}


def books(a):
    """What follows a in the books, with short forms put together."""
    if a in SHORT:
        return {w: n for w, n in (raw.get(SHORT[a][1]) if SHORT[a][1] in ("'m", "'re", "'ll", "'ve") and raw.get(SHORT[a][1]) else raw.get(AS[SHORT[a][1]], {})).items()}
    c = {w: n for w, n in raw.get(a, {}).items() if w not in END}
    for w, (stem, end, share) in SHORT.items():
        if stem in c and w not in c:
            c[w] = c[stem] * share
    return c


def toks(text):
    return [t.lower().strip("'") or t for t in re.findall(r"[a-zA-Z']+|,|[^\sa-zA-Z',]+", text.replace("’", "'"))]


bi, tri = collections.defaultdict(collections.Counter), collections.defaultdict(collections.Counter)


def add(text, n):
    a, b = None, "^"
    for w in toks(text):
        if w not in z:
            a, b = None, "^" if w[0] in ".!?" else None
            continue
        if b and w != ",":
            bi[b][w] += n
            if a:
                tri[a, b][w] += n
        a, b = b, w


for s in sorted({l.split("\t")[0] for l in open(sys.argv[1], encoding="utf-8")}):
    add(s, 1)
for n, l in CHAT:
    for s in l.split("|"):
        add(s, 6)


def q(p):
    return max(1, min(255, round((math.log10(p) + 9) * 28)))


NEAR = 60  # how many sentences the books are worth
often = {w for w in sorted(u, key=u.get, reverse=True)[:400]}
two, low = {}, {}
for a in z:
    c = books(a)
    n = sum(c.values())
    if n < 3000 and not bi[a]:
        continue
    rest = min(.9, .04 + 3000 * len(c) / (n + 3000 * len(c))) if n else 1
    t = sum(bi[a].values())

    def chance(w):
        p = (1 - rest) * c.get(w, 0) / n + rest * u[w] if n else u[w]
        return (bi[a][w] + NEAR * p) / (t + NEAR)

    # Unseen words are taken to be a little less likely than usual
    keep = {}
    for w in set(c) | set(bi[a]) | (often if n > 3e6 else set()):
        if w not in u or w in "^,":
            continue
        p = chance(w)
        r = math.log10(p / u[w])
        # worth: how much is lost by leaving it out
        if r > .3 and p > 2e-6 or r < -.6 and w in often:
            keep[w] = (p, abs(r) * max(p, u[w]) * (u[a] or .05))
    two[a] = (chance, keep)
rows = sorted(((v[1], a, w) for a, (_, k) in two.items() for w, v in k.items()), reverse=True)
MOST = int(sys.argv[4]) if len(sys.argv) > 4 else 800000
good = collections.defaultdict(dict)
for _, a, w in rows[:MOST]:
    good[a][w] = q(two[a][1][w][0])
three = {}
for (a, b), c in tri.items():
    n = sum(c.values())
    if n < 3 or a not in z:
        continue
    k = len(c) + 2
    base = two[b][0]
    d = {}
    for w, m in c.items():
        if m < 2:
            continue
        p = (m + k * base(w)) / (n + k)
        if math.log10(p / base(w)) > .3:
            d[w] = q(p)
    if d:
        three[a, b] = d
words = sorted(z, key=lambda w: (-z[w], w))
at = {w: i for i, w in enumerate(words)}
o = bytearray(struct.pack(">i", len(words)))
o += ("\n".join(words) + "\n").encode()
o += bytes(max(1, min(255, round(z[w] * 28))) for w in words)


def put(d):
    global o
    o += struct.pack(">H", len(d))
    ids = sorted((at[w], v) for w, v in d.items())
    o += b"".join(struct.pack(">H", i) for i, _ in ids) + bytes(v for _, v in ids)


full = [a for a in words if a in good]
o += struct.pack(">i", len(full))
for a in full:
    o += struct.pack(">H", at[a])
    put(good[a])
o += struct.pack(">i", len(three))
for a, b in sorted(three, key=lambda k: (at[k[0]], at[k[1]])):
    o += struct.pack(">HH", at[a], at[b])
    put(three[a, b])
out = pathlib.Path(sys.argv[3]) if len(sys.argv) > 3 else A / "sense.bin"
out.write_bytes(o)
print(len(words), "words", len(rows), "pairs, kept", min(MOST, len(rows)), "| threes", sum(map(len, three.values())), "|", len(o), "bytes")
