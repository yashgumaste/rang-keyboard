"""Builds android/keyboard/assets/mix.bin: words that are mixed up, and what usually stands before and after them.
Usage: python3 mix.py <pairs.gz> <right sentences> [check]

pairs is what sense.py reads: lines of "word word<TAB>count" from Google Books Ngrams. right sentences is any text without
mistakes, one sentence a line: it sets how sure Rang must be for each pair of words, so that right ones are left alone.
With "check", half of the sentences sets that and the other half measures it, and nothing is written.

The file: the number of words, then each word, how common it is (log10, float), and two lists of neighbours, before and
after: their count, their numbers in sense.bin, in order, and a byte each, log10(count + 300) * 25. Then the number of
pairs, and for each the word, the other word, and when to offer and when to ask, in hundredths.
"""
import collections, gzip, math, pathlib, random, re, struct, sys

A = pathlib.Path(__file__).parent.parent / "android/keyboard/assets"
LEAST = 4000
GROUPS = [x.split() for x in """boring bored|interesting interested|exciting excited|confusing confused|tiring tired|surprising surprised|annoying annoyed|disappointing disappointed|embarrassing embarrassed|amazing amazed|relaxing relaxed|satisfying satisfied|shocking shocked
in on at|for since|to for|of from|by with|me my|he him|she her|they them|us our|much many|few little|good well|is are|was were|has have|do does|this these|that those|who which|then than|to too two|say tell|said told|says tells|see watch|look see|hear listen|make do|made did|making doing|bring take|borrow lend|come go|lose loose|its it's|your you're|there their they're|some any|ago before|until by|during while|beside besides|all every|another other|other others|already yet|open opened|safe save|advice advise|affect effect|accept except|quiet quite|weather whether|where were|whose who's|passed past|form from|of off|live life|live leave|sit set|rise raise|beat win|learn teach|principal principle|stationary stationery|complement compliment|desert dessert|breath breathe|cloth clothes|choose chose|lead led|peace piece|plain plane|price prize|threw through|thorough through|wander wonder|week weak|wear where|break brake|buy by bye|hole whole|know now no|new knew|one won|right write|road rode|sale sell|sea see|son sun|steal steel|tail tale|wait weight|waist waste|fell felt|fall feel|men man|women woman|think thing|thought though|though through|an and|as has|his is|had has|heard hard|her here|it is|if of|sad said|were we're|went want|wont want|been being|cost coast|dairy diary|angel angle|bath bathe|bare bear|cell sell|collage college|envelop envelope|fair fare|flour flower|heal heel|hear here|hair hare|meat meet|mail male|moral morale|personal personnel|pray prey|scene seen|sole soul|stake steak|there three|tree three|tired tried|used use|walk work|wake walk|which witch|would wood|form farm|full fill|filling feeling|living leaving|hardly hard|lately late|most almost|sometime sometimes|everyday every|success succeed|successful successfully|easy easily|careful carefully|quick quickly|real really|slow slowly|safe safely|beautiful beautifully|serious seriously|sudden suddenly|usual usually|angry angrily|happy happily|recent recently|complete completely|different difference|important importance|difficult difficulty|able ability|angry anger|hungry hunger|strong strength|long length|dead died|dead death|historic historical|effective efficient|job work|travel trip|lonely alone|remember remind|find found|invent discover|speak speech|believe belief|marry marriage|decide decision|arrive arrival|choose choice|advertise advertisement|possible possibility|true truth|high height|weigh weight|deep depth|healthy health|lucky luck|noisy noise|rainy rain|sunny sun|danger dangerous|fame famous|beauty beautiful|care careful|help helpful|use useful""".replace("\n", "|").split("|")]
# Common both ways, so the numbers can't tell
NEVER = {("think", "thing"), ("open", "opened"), ("come", "go"), ("go", "come"), ("take", "bring"), ("bring", "take"), ("find", "found"), ("found", "find"), ("win", "beat"), ("beat", "win"), ("invent", "discover"), ("discover", "invent"), ("is", "his"), ("good", "well"), ("is", "it"), ("it", "is"), ("has", "as"), ("as", "has")}

def main():
    C, U = {}, collections.Counter()
    for l in gzip.open(sys.argv[1], "rt", encoding="utf-8"):
        p, c = l.rstrip("\n").split("\t"); a, b = p.split(" "); C[a, b] = int(c); U[a] += int(c)
    d = (A / "sense.bin").read_bytes(); n = struct.unpack(">i", d[:4])[0]
    at = {w: i for i, w in enumerate(d[4:].split(b"\n", n)[:n])}; at = {w.decode(): i for w, i in at.items()}
    P = sorted({(x, y) for g in GROUPS for x in g for y in g if x != y} - NEVER); W = sorted({w for p in P for w in p})
    before, after = {w: {} for w in W}, {w: {} for w in W}
    for (a, b), c in C.items():
        if c < LEAST: continue
        v = min(255, round(math.log10(c + 300) * 25))
        if b in before and a in at: before[b][at[a]] = v
        if a in after and b in at: after[a][at[b]] = v
    none = round(math.log10(300) * 25)
    def score(l, w, r):
        t, ok = 0, True
        if l is not None: v = before[w].get(at.get(l, -1)); t += (v or none) / 25; ok &= v is not None
        if r is not None: v = after[w].get(at.get(r, -1)); t += (v or none) / 25; ok &= v is not None
        if l is not None and r is not None: t -= math.log10(U[w] + 1)
        return t, ok
    def more(l, x, y, r):
        b, ok = score(l, y, r)
        return b - score(l, x, r)[0] if ok else None
    T = [re.findall(r"[a-z']+|[^\sa-z']", x.lower().replace("’", "'")) for x in open(sys.argv[2], encoding="utf-8")]
    check = len(sys.argv) > 3
    def uses(T):
        o = collections.defaultdict(list)
        for w in T:
            for i, x in enumerate(w):
                if x in before:
                    l = w[i - 1] if i and w[i - 1][0].isalpha() else None; r = w[i + 1] if i + 1 < len(w) and w[i + 1][0].isalpha() else None
                    if l or r: o[x].append((l, r))
        return o
    O = uses(T[::2] if check else T); random.seed(1); R = []
    for x, y in P:
        m = sorted((v for v in (more(l, x, y, r) for l, r in O[x]) if v is not None), reverse=True); k = len(O[x])
        hard = max(2.0, m[min(len(m) - 1, k // 8000)] + .2 if m else 2.0); soft = max(1.5, m[min(len(m) - 1, k // 2500)] + .1 if m else 1.5)
        o = O[y] if len(O[y]) < 1500 else random.sample(O[y], 1500)
        h = [more(l, x, y, r) for l, r in o]; b = sum(v is not None and v > soft for v in h) / max(1, len(o))
        if b >= .12 and len(o) >= 8: R.append((x, y, hard, min(soft, hard), b, sum(v is not None and v > hard for v in h) / len(o)))
    print(len(R), "pairs of words,", len({w for r in R for w in r[:2]}), "words")
    if check:
        by = collections.defaultdict(list)
        for r in R: by[r[0]].append(r)
        H = T[1::2]; h = s = 0; ex = []
        for w in H:
            best = 0
            for i, x in enumerate(w):
                for r in by.get(x, []):
                    l = w[i - 1] if i and w[i - 1][0].isalpha() else None; q = w[i + 1] if i + 1 < len(w) and w[i + 1][0].isalpha() else None
                    if not (l or q): continue
                    v = more(l, x, r[1], q)
                    if v is not None and v > r[3]: best = max(best, 2 if v > r[2] else 1); ex.append((best, x, r[1], " ".join(w)[:90]))
            h += best == 2; s += best == 1
        print("other half:", len(H), "sentences,", h, "offered wrongly,", s, "asked about")
        for e in random.sample(ex, min(25, len(ex))): print(*e)
        O = uses(H); print("caught: %.0f%% offered, %.0f%% with questions, on average" % (100 * sum(r[5] for r in R) / len(R), 100 * sum(r[4] for r in R) / len(R)))
        return
    W = sorted({w for r in R for w in r[:2]}); o = [struct.pack(">i", len(W))]
    for w in W:
        o.append(w.encode() + b"\n" + struct.pack(">f", math.log10(U[w] + 1)))
        for t in (before[w], after[w]):
            k = sorted(t); o.append(struct.pack(">H", len(k)) + struct.pack(">%dH" % len(k), *k) + bytes(t[i] for i in k))
    o.append(struct.pack(">i", len(R)))
    for x, y, hard, soft, *_ in R: o.append(struct.pack(">HHHH", W.index(x), W.index(y), round(soft * 100), round(hard * 100)))
    (A / "mix.bin").write_bytes(b"".join(o))

main()
