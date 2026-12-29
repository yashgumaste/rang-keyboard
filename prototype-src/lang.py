from wordfreq import top_n_list, word_frequency
import re, json, math, collections
ws=[w for w in top_n_list('en',60000) if re.fullmatch(r"[a-z]+",w)]
uni=collections.Counter(); bi=collections.defaultdict(collections.Counter)
for w in ws:
    f=word_frequency(w,'en'); p='^'
    for c in w: uni[c]+=f; bi[p][c]+=f; p=c
t=sum(uni.values()); L='abcdefghijklmnopqrstuvwxyz'
print({c:round(100*uni[c]/t,2) for c in L})
rows=''
for p in '^'+L:
    s=sum(bi[p].values()) or 1; 
    rows+=''.join(str(min(9,round(9*math.sqrt(bi[p][c]/s)*1.35))) for c in L)
bad=set("fuck fucking shit fucked bitch cunt nigga nigger dick pussy cock porn sex sexy nude rape slut whore fag faggot ass asshole tits boobs cum anal xxx bullshit motherfucker penis vagina nazi".split())
ok1={'a','i'}
words=[w for w in top_n_list('en',14000) if re.fullmatch(r"[a-z]+('[a-z]+)?",w) and w not in bad and (len(w)>1 or w in ok1)]
two=set("am an as at be by do go he hi if in is it me my no of oh ok on or so to tv up us we".split())
words=[w for w in words if len(w)!=2 or w in two][:9000]
json.dump({'freq':{c:round(100*uni[c]/t,2) for c in L},'bi':rows,'words':words},open('lang.json','w'))
print(len(rows),len(words),words[:30],words[-10:]); print(rows[26*20:26*21], len(' '.join(words)))
