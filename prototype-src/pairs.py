"""Builds android/keyboard/assets/follow.txt, the words likely to come next.
Needs the English half of the Tatoeba sentence pairs, https://storage.googleapis.com/download.tensorflow.org/data/spa-eng.zip
Usage: python3 pairs.py <folder>/spa.txt

Each line is one or two words, a tab, and up to four words that often follow, best first. ^ is the start of a sentence and a
comma stands for itself. The first line, after a "!", holds words that are never suggested. Chat phrases, Hinglish and Marathi are written by hand below, because
the sentences have none.
"""
import collections, pathlib, re, sys

A = pathlib.Path(__file__).parent.parent / "android/keyboard/assets"
# Weight, then phrases. | separates them.
CHAT = [
    (300, "how are you|how is|how was|i am|what are you doing|what is|thanks for|thanks a lot"),
    (60, "how are you|thank you so much|thank you for|good morning|good night|good afternoon|good evening|happy birthday|happy birthday to you|happy new year|happy anniversary|happy diwali|see you soon|see you tomorrow|see you later|take care|on my way|"
         "i am on my way|let me know|let me check|no problem|no worries|sounds good|call me when you are free|call you later|talk to you later|what are you doing|where are you|have a great day|have a nice day|have a safe journey|good luck|well done|congratulations on|"
         "i will call you|i will be there|i will let you know|miss you|love you|i love you|i miss you|sorry for the late reply|sorry for the delay|of course|by the way|as soon as possible|looking forward to|please let me know|please find attached|please find the attached|thanks for|thanks a lot|thanks for your help|"
         "i am at|i am in|i am not|i am good|i am fine|will do|will be there|just a minute|give me a minute|give me a call|send me the|can you please|can you send me|could you please|are you free|are you there|are you coming|did you|do you want to|do you have|do you know|"
         "i don't know|i don't think|i think|i hope|i hope you are doing well|hope you are doing well|get well soon|all the best|best of luck|what's up|what about|how about|how was|how is|how's it going|it's okay|that's great|that's fine|not yet|not sure|at home|at the office|in the morning|in the evening|"
         "good to see you|nice to meet you|many many happy returns of the day|same to you|ok thanks|okay thanks|okay sure|yes please|yes i|no i|not now|the same|the best|the first|the other|a good|a great|a few|reached home|reaching in|running late|i am running late|stuck in traffic|wish you|wish you a|hi how are you|hello how are you|hey how are you"),
    (60, "kya kar raha hai|kya kar rahe ho|kya kar rahi ho|kya hua|kya hai|kya baat hai|kaise ho|kaise ho aap|kaisa hai|kaisi ho|kaha hai|kaha ho|kahan ho|kab aa raha hai|kab aaoge|kab tak|nahi hai|nahi pata|nahi yaar|haan yaar|haan bhai|theek hai|thik hai|accha hai|acha hai|accha theek hai|"
         "bahut accha|bahut acha|bahut badhiya|koi baat nahi|main aa raha hu|main ghar pe|mai aa raha hu|mujhe nahi pata|mujhe pata hai|mera naam|mere paas|tum kaha ho|tum kya kar rahe ho|aap kaise ho|aap kaise hain|aap kaha ho|ghar pe|ghar aa|abhi nahi|abhi aa raha|kal milte hai|kal milte hain|phir milte hai|"
         "ho gaya|ho jayega|ho raha hai|chalo theek hai|chal theek hai|bhai kya|bhai kaha hai|arre yaar|kuch nahi|kuch bhi|sab theek|sab badhiya|bata dena|bol na|kar raha hu|kar rahe ho|kar diya|kar lena|aa raha hu|aa rahe ho|ja raha hu|khana khaya|khana kha liya|subah call|raat ko|shaam ko|ek minute|ek baar"),
    (60, "kay kartoy|kay kartes|kay zala|kay chalu aahe|kay mhantos|kasa aahes|kashi aahes|kase aahat|kasa ahe|kuthe aahes|kuthe ahes|mi yeto|mi yetoy|mi yete|mi yetey|mi ghari|mi aalo|mala mahit nahi|mala nahi|mala vatta|mala pan|tula kay|tu kuthe aahes|tu kay kartoy|tu kay kartes|"
         "nahi ahe|nahi mahit|ho ka|ho na|chan aahe|chan ahe|khup chan|khup divas|khup chhan|barobar aahe|barobar ahe|thik aahe|thik ahe|jevan zala ka|jevla ka|jevlis ka|udya bhetu|udya yeto|ghari ye|ghari aahe|aaj nahi|aaj kay|kadhi yenar|nantar bolto|nantar bolte|aata nahi|bara aahe|bagh na|sang na|chal bhetu|shubh sakal|shubh ratri"),
]
BAD = re.search(r'BAD = set\((.*?)\.split', (pathlib.Path(__file__).parent / "words.py").read_text(), re.S).group(1).replace('"', "").split()
known = {}
for f in ("words.txt", "indian.txt"):
    for l in open(A / f, encoding="utf-8"):
        w = l.split()[0].lstrip("!") if l.strip() else ""
        known[w.lower()] = w
for l in CHAT:
    for w in l[1].replace("|", " ").split():
        known.setdefault(w, w)
# Tatoeba's stock people, and words that are fine but make an odd or upsetting guess
SKIP = set(BAD) | set("tom mary john bill alice jack jane ken mike bob boston tatoeba kill killed killing die died dead suicide murder murdered murderer gun shot shoot drunk drugs naked stupid idiot fat ugly hate damn hell dies dying corpse bomb".split())

bi, tri, who = collections.defaultdict(collections.Counter), collections.defaultdict(collections.Counter), {}


def add(text, n):
    a, b = None, "^"
    for t in re.findall(r"[a-zA-Z']+|,|[^\sa-zA-Z',]+", text.replace("’", "'")):
        w = t.lower().strip("'")
        if w and w not in known and w != ",":
            a, b = None, "^" if t[0] in ".!?" else None
            continue
        if not w:
            continue
        if b and w != ",":
            bi[b][w] += n
            if a:
                tri[a + " " + b][w] += n
        a, b = b, w


for s in sorted({l.split("\t")[0] for l in open(sys.argv[1], encoding="utf-8")}):
    add(s, 1)
for n, l in CHAT:
    for s in l.split("|"):
        add(s, n)


def best(c, least):
    return [w for w, n in sorted(c.items(), key=lambda x: (-x[1], x[0])) if n >= least and w not in SKIP][:4]


out = ["!" + " ".join(sorted(BAD))]
two = {k: best(c, 2) for k, c in bi.items() if k not in SKIP}
two["^"] = ["i", "how", "what", "thanks"]  # the sentences are mostly stories, which start with "he" and "the"
for k in sorted(two):
    if two[k]:
        out.append(k + "\t" + " ".join(two[k]))
for k in sorted(tri):
    a, b = k.split(" ")
    l = best(tri[k], 3)
    # Only where the longer context says something the last word alone does not
    if l and k != "^ the" and a not in SKIP and b not in SKIP and l != two.get(b, [])[:len(l)]:
        out.append(k + "\t" + " ".join(l))
(A / "follow.txt").write_text("\n".join(out) + "\n", encoding="utf-8")
print(len(out), "lines", (A / "follow.txt").stat().st_size, "bytes")
