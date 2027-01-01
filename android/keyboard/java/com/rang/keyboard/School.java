package com.rang.keyboard;
import java.util.*;import java.util.regex.*;
/** Textbook rules, lesson by lesson, in the order that grammar classes teach them. They are written like the ones in Gram, which runs them. */
final class School {
  private static final String G="Grammar",M="Missing word",X="Extra word",C="Word choice",S=Proof.CLEARER;
  private static void r(String kind,String find,String put,String checks,String why){Gram.r(kind,find,put,checks,why);}
  private static final String MODAL="can|could|will|would|shall|should|may|might|must|can't|cannot|couldn't|won't|wouldn't|shouldn't|mustn't",
    /** Forms with an s that are verbs first of all. */GOES="goes|comes|does|makes|takes|gives|eats|gets|sees|knows|speaks|writes|reads|tells|says|thinks|buys|has|sits|brings|finds|leaves|needs|wants|likes|keeps|meets|sends",
    WENT="went|came|took|gave|ate|got|did|told|bought|made|wrote|spoke|knew|found|left|met|sent|brought",
    KIN="brother|sister|mother|father|friend|wife|husband|uncle|aunt|boss|teacher|son|daughter|cousin|neighbour|neighbor|dad|mom|mum|grandfather|grandmother|girlfriend|boyfriend",
    WHO="man|woman|boy|girl|person|people|guy|lady|student|child|children|someone|anyone|everyone|driver|doctor|"+KIN,
    NICE="nice|good|beautiful|bad|big|great|boring|lovely|interesting|funny|sweet|difficult|amazing|cute|small|strange|stupid|smart|long|hard|easy|pretty|old|kind",
    MORE="taller|bigger|better|older|younger|faster|smaller|smarter|stronger|worse|cheaper|nicer|easier|longer|shorter|richer|higher|lower|earlier|hotter|colder|happier|harder|slower|heavier|thinner";
  /** Past forms made the easy way. */
  private static final Map<String,String> SLIPS=new HashMap<>();
  static{for(String x:"buyed=bought goed=went eated=ate comed=came runned=ran teached=taught catched=caught bringed=brought thinked=thought taked=took gived=gave maked=made sended=sent sleeped=slept keeped=kept feeled=felt falled=fell breaked=broke speaked=spoke writed=wrote drived=drove choosed=chose spended=spent selled=sold telled=told knowed=knew growed=grew throwed=threw finded=found losed=lost meeted=met leaved=left payed=paid cutted=cut hurted=hurt readed=read heared=heard getted=got forgetted=forgot swimmed=swam singed=sang drinked=drank weared=wore standed=stood sitted=sat holded=held winned=won beginned=began understanded=understood stealed=stole flied=flew builded=built sayed=said".split(" ")){int i=x.indexOf('=');if(!x.startsWith("singed"))SLIPS.put(x.substring(0,i),x.substring(i+1));}}
  /** Words that have a rule here, so they aren't a typing mistake. */
  static boolean slip(String k){return SLIPS.containsKey(k)||k.matches("inspite|mens|womens|theirself|theirselves|hisself|ourself");}

  /** Before the other rules, as they say it better. */
  static void first(){
    for(Map.Entry<String,String> e:SLIPS.entrySet())r(G,e.getKey(),e.getValue(),"","This word has a past form of its own.");
    r(C,"inspite( of)?","in spite$1","","It is two words: “in spite”.");
    /* to be */
    r(G,"(is|was|are|were|be|been) (did|went|ate|wrote|broke|stole|took|gave|spoke|chose|forgot|knew|threw|drove)(?={after}| by\\b)","$1 $2{done}","","After “$1”, use “$2{done}”.");
    r(G,"(help|helped|call|called|tell|told|ask|asked|see|saw|love|meet|met|give|gave|with|to|for|from|about|at) (he|she|they|we|i)(?=\\s*[.!?]|$)","@him","","After “$1”, use “him”, “her”, “them”, “us” or “me”.");
    r(G,"(he|she|it) are(?! {pron}\\b)","$1 is","@first","“$1” goes with “is”.");r(G,"(we|they|you) (is|was)","$1 $2{many}","@first","“$1” goes with “$2{many}”.");
    r(G,"({pron}) (will|would|should|might|must|may) (?!being)(\\w+ing)","$1 $2 be $3","@first 3:g 3!b","With an -ing word, “be” is needed.");
    /* present simple */
    r(G,"(he|she) like (?=(?:{det}|{obj}|to|it|tea|coffee|cricket|music|movies|sweets|food|reading|playing|cooking|dancing|singing|\\w+ing)\\b)","$1 likes ","@first","After “$1”, the verb takes an “s”.");
    r(G,"do (?=(?:(?:he|she) \\w+|it (?:work|look|have|need|matter|come|take|cost|make|rain|hurt|sound|feel)\\b)[^.!]*\\?)","does ","@top","With “he”, “she” or “it”, use “does”.");
    r(G,"how much (it|this|that) costs?(?=[^.!]*\\?)","how much does $1 cost","","Questions need “does”.");
    r(G,"there are (?=(?:a|an|one) (?!(?:few|lot|couple|crowd|number|bunch|hundred|thousand|million|dozen|handful|variety|ton|total|group|series|range|whole|huge|large|great|good|growing|small|half|pair|set|or|of|lots)\\b))","there is ","","There is only one.");
    r(G,"there were (?=(?:a|an|one) (?!(?:few|lot|couple|crowd|number|bunch|hundred|thousand|million|dozen|handful|variety|ton|total|group|series|range|whole|huge|large|great|good|growing|small|half|pair|set|or|of|lots)\\b))","there was ","","There was only one.");
    /* counting */
    r(G,"(a few|few|fewer) (money|water|information|milk|sugar|rice|food|advice|traffic|homework|luggage|furniture|knowledge|petrol)","@little","","You can't count “$2”.");
    r(G,"a little (people|friends|books|things|days|minutes|hours|students|questions|children|months|weeks|words|problems)","a few $1","","Use “a few” for what you can count.");
    r(G,"(give (?:me|us|him|her|them)|in|after|for|within|only|just|wait) few (minutes|days|hours|weeks|months|years|seconds|more|things|people)","$1 a few $2","","“A few” means some. “Few” means hardly any.");
    r(G,"less (people|students|friends|cars|books|days|things|children|hours|places|mistakes|problems|questions|calories|words|men|women|marks)","fewer $1","","Use “fewer” for what you can count.");
    r(G,"a lots of","a lot of","","It is “a lot of” or “lots of”.");
    r(X,"(don't|doesn't|didn't) need no ","$1 need any ","","Two words that say no cancel each other.");
    /* who owns it */
    for(String k:"childrens mens womens".split(" "))r("Punctuation",k+" (?=(?:room|clothes|day|toys|books?|park|school|hospital|names|health|team|wear|rights|shoes|section|hostel|games|cricket|college|safety|education)\\b)",k.substring(0,k.length()-1)+"'s ","","It belongs to them, so add an apostrophe.");
    r("Punctuation","({poss}) ("+KIN+") (car|house|phone|name|room|bike|wedding|marriage|birthday|dress|job|book|number|bag|shop|school|laptop|family|voice|age|photo|hair|money|friends|clothes|shoes|food|hand|engagement|computer|exam)(?={after}| (?:is|was|are|were|has))","$1 $2's $3","","It belongs to someone, so add “'s”.");
    /* describing words */
    r(S,"very (delicious|freezing|excellent|perfect|fantastic|huge|enormous|terrible|horrible|starving|furious|unique|awesome)","$1","","“$1” is strong enough without “very”.");
    r(G,"very ("+MORE+")(?! (?:half|off))","much $1","","Before “$1”, use “much”.");
    r(X,"can(?: be)? able to (\\w+)","can $1","1:b","“Can” already means “be able to”.");r(X,"could(?: be)? able to (\\w+)","could $1","1:b","“Could” already means “be able to”.");
    r(M,"(will|would|should|might|may|must|won't|wouldn't)( not)? able to","$1$2 be able to","","“Be” is missing.");
    r(C,"(despite|in spite of) (?=(?:i|he|she|we|they) (?:was|is|am|are|were|had|has|have|did|didn't|knew|worked|wasn't|went|got|tried)\\b)","although ","","Before a full clause, use “although”.");
    r(X,"don't think so (?=(?:i|he|she|we|they|you|it|this|that|the|there|my|his|her|anyone|anything)\\b)","don't think ","","Leave out “so” when you say what you think.");
    r(G,"may be (?=(?:i|he|she|we|they|you|it's|he's|she's|they're|you're|i'm)\\b)","maybe ","@top","“Maybe” is one word when it means “perhaps”.");
    r(G,"(say|says|said) (me|him|us|them)(?! (?:and|too|first)\\b)(?= \\w)","@told","","You “tell” a person something.");r(G,"(say|says|said) (her)(?= (?:that|to|the|about|everything|i|he|we)\\b)","@told","","You “tell” a person something.");
  }

  /** After the other rules. */
  static void rules(){
    /* articles */
    r(M,"in (?=(?:north|south|east|west|middle|morning|evening|afternoon)(?={end}))","in the ","","“The” is missing.");
    r(X,"(go|goes|going|went|come|comes|came|travel|travels|travelled|reach|reached)((?: (?!by\\b)\\w+){0,4}) by the (bus|train|car|bike|taxi|metro|plane|cab|flight)(?={after})","$1$2 by $3","","For how you travel, leave out “the”.");
    r(X,"the life (?=is (?:hard|short|beautiful|good|tough|full|difficult|unfair)\\b)","life ","@top","For life in general, leave out “the”.");
    r(X,"(go|goes|going|went|gone|come|came|reach|reached|return|returned) to(?: the)? home(?={end}| (?:now|today|yesterday|early|late|after|at|by)\\b)","$1 home","","“Home” needs no “to”.");
    /* -ed and -ing */
    r(C,"(movie|film|class|lecture|book|show|match|meeting|game|speech|story|party|journey|trip|lesson) (was|is) (very |so |really |too )?(bored|interested|excited|tired|confused|disappointed|exhausted)(?={end}| (?:and|but|because|so)\\b)","$1 $2 $3$4{ing}","","The -ing word is for what causes the feeling.");
    r(C,"a (very |really |so )?(tired|bored|interested|confused|disappointed|exhausted) (day|movie|film|book|class|game|match|trip|journey|job|story|lecture|week|meeting)","a $1$2{ing} $3","","The -ing word is for what causes the feeling.");
    /* comparing */
    r(C,"("+MORE+"|more \\w+) that (me|him|her|us|them|mine|yours|before)(?={after})","$1 than $2","","Compare with “than”.");
    r(M,"(taller|bigger|better|older|younger|faster|smaller|smarter|stronger|cheaper|richer) then (?={pron}\\b|{obj}\\b|{poss}\\b)","$1 than ","","Compare with “than”.");
    /* to or for, why you do it */
    r(G,"(\\w+) for (buy|meet|ask|eat|learn|get|take|give|tell|make|do|pay|attend|join|find|collect|bring|send|write|speak)(?= (?:{det}|some|{obj}|milk|food|lunch|dinner|money|tickets?|vegetables|english|cricket|with)\\b)","$1 to $2","","To say why, use “to”.");
    r(X,"for to (\\w+)","to $1","1:b","Leave out “for” here.");
    /* places and times */
    r(C,"(am|is|are|was|were|live|lives|lived|living|stay|stays|stayed|staying|work|works|worked|working|born) at (india|mumbai|pune|delhi|bangalore|bengaluru|chennai|kolkata|hyderabad|goa|maharashtra|gujarat|kerala|nagpur|nashik|thane|london|dubai|america|usa|canada|australia|england|germany|singapore|paris|japan|china)(?={after})","$1 in $2","","Use “in” for cities and countries.");
    r(C,"(picture|photo|clock|painting|poster|calendar|mirror|map)( is| was| are| were|) in the wall","$1$2 on the wall","","It is “on the wall”.");r(C,"(am|is|are|was|were|'m|'re|standing|wait|waiting) in the (bus stop|door|traffic light|signal|counter|gate)","$1 at the $2","","Use “at” for a point.");
    r(X,"on (next|last|this|every) (?=(?:{day}|week|month|year|morning|evening)\\b(?!'))","$1 ","","Before “$1”, leave out “on”.");
    r(C,"(between \\d[\\d:.]*(?: ?[ap]\\.?m\\.?)?) (?:to|till) (?=\\d)","$1 and ","","It is “between … and …”.");r(C,"(between {day}) (?:to|till) (?={day}\\b)","$1 and ","","It is “between … and …”.");
    /* verbs after verbs */
    r(G,"(want|wants|wanted|decide|decides|decided|hope|hopes|hoped|agree|agreed|promise|promised|refuse|refused|manage|managed|offered|wish|wished) (going|helping|buying|coming|seeing|eating|doing|making|learning|joining|leaving|taking|getting|giving|playing|speaking|sleeping|watching|telling|asking|becoming)","$1 to $2{base}","","After “$1”, use “to”.");
    r(G,"(insist|insists|insisted) to (\\w+)","$1 on $2{ing}","2:b","It is “insist on” with the -ing form.");r(G,"(deny|denies|denied|consider|imagine|suggest|suggested) to (\\w+)","$1 $2{ing}","2:b","After “$1”, use the -ing form.");
    r(C,"(apologi[sz]e|apologi[sz]ed|apologi[sz]es|apologi[sz]ing) (?:about|of) ","$1 for ","","You apologise “for” something.");r(C,"(accuse|accused|accuses|accusing) (me|him|her|us|them|you|\\w+) (?:for|with|about) (?=\\w+ing\\b)","$1 $2 of ","","You accuse someone “of” something.");
    r(G,"(remember|forget) (calling|bringing|buying|taking|telling|sending|asking|doing|paying|closing|locking|going|coming|meeting|giving|eating|drinking|checking|writing)(?=[^.?!]* (?:tomorrow|tonight|later|next|when you|before you)\\b)","$1 to $2{base}","@top","For something still to do, use “to”.");r(G,"(don't forget) (calling|bringing|buying|taking|telling|sending|asking|doing|paying|closing|locking|going|coming|giving|eating|drinking|checking|writing)","$1 to $2{base}","","For something still to do, use “to”.");
    r(G,"stop to (make|shout|fight|cry|disturb|complain|worry|waste|tease|argue|lie|trouble|irritate)","stop $1{ing}","@top","After “stop”, use the -ing form for what should end.");
    r(G,"(suggest|suggests|suggested|recommend|recommended) (me|him|her|us|them) to (\\w+)","@that","3:b","You suggest “that” someone does something.");
    r(G,"(i|we|they|he|she|you)( am| is| are| was| were|'m|'s|'re)( not)? used to (wake|work|live|eat|drive|sleep|go|walk|travel|drink|play|hear|stay|sit|study|wait)","$1$2$3 used to $4{ing}","","“Be used to” takes the -ing form.");
    r(G,"(after|before|without|while) (finish|complete|take|eat|do|go|come|see|make|buy|get|give|write|hear)(?= (?:{det}|it|lunch|dinner|breakfast|home|school|work|there|food)\\b)","$1 $2{ing}","","After “$1”, use the -ing form.");
    /* helping verbs */
    r(G,"(?<!\\b(?:what|all|whatever|everything|best|as|thing) )(i|we|they|he|she|you|it|there) ("+MODAL+") to (\\w+)","$1 $2 $3","2=AUX 3:b @first","After “$2”, leave out “to”.");r(X,"(can|could|should|will|may|shall) (i|we|you|he|she|they) to (\\w+)","$1 $2 $3","3:b @top","After “$1”, leave out “to”.");
    r(G,"(i|we|they|he|she|you|it|there) ("+MODAL+")( not)? (?:is|are|am|was|were|being)(?= \\w)","$1 $2$3 be","@first","After “$2”, use “be”.");
    r(G,"(?<!^)("+MODAL+")( not| also| never| probably)? has (\\w+)","$1$2 have $3","1=AUX","After “$1”, use “have”.");
    r(G,"("+MODAL+") (not|probably|definitely|surely|also|never|always|really|just|even|still|only) ("+GOES+")","$1 $2 $3{base}","1=AUX","After “$1”, use the plain form.");
    r(G,"(have|has|had|want|wants|wanted|need|needs|needed|going|like|likes|able|try|trying|tried|used|decided|forgot|love|loves|started) to ("+GOES+"|"+WENT+")","$1 to $2{base}","","After “to”, use the plain form.");
    r(M,"(i|we|they|you) have (go|leave|eat|study|finish|buy|wake|submit|attend|reach|pay)(?= (?:now|there|home|early|tomorrow|today|{det}|to|for)\\b)","$1 have to $2","@first","“To” is missing.");
    r(G,"(will|would|should|could|must|might|may|won't|wouldn't|couldn't)( not)? have (finish|complete|go|eat|see|do|take|reach|learn|buy|forget|write|speak|give|make|know|tell|meet|arrive|call)(?={after}| {det}| {obj}| it| them| to| by)","$1$2 have $3{done}","","After “have”, use “$3{done}”.");
    r(G,"(will|would|can|should|must|may|might|won't) be (wait|go|leave|watch|meet|travel|stay|think|eat|do|wear|bring|send|learn|speak)(?={after}| {det}| {obj}| to)","$1 be $2{ing}","1=AUX","After “be”, use the -ing form.");
    r(G,"(had|have|has) (i|he|she|we|they|you|it) (knew|saw|went|came|did|took|gave|ate|wrote|spoke|drank|began|ran|forgot|broke)","$1 $2 $3{done}","","After “$1”, use “$3{done}”.");
    r(G,"(train|bus|flight|class|movie|match|show|shop|everyone) (had|has) (already )?(leave|go|start|finish|arrive|reach|begin|close)(?={after}| {det})","$1 $2 $3$4{done}","","After “$2”, use “$4{done}”.");
    r(G,"(i|we|they|you|he|she|it)( am| is| are| was| were|'m|'re) (watch|do|make|read|run|work|walk|drive|study|cook|wait|say|think|use|help|sing|leave|clean|prepare|talk|look|read|drink)(?= (?:tv|football|cricket|music|songs|lunch|dinner|breakfast|{det}|him|them|us|for|to|about)\\b)","$1$2 $3{ing}","3:b @first","After “$2”, use the -ing form.");
    r(C,"can not(?! (?:only|just|but)\\b)","cannot","","“Cannot” is one word.");
    /* long tenses */
    r(G,"(have|has|had|'ve)( \\w+)? been (knowing|understanding|believing|owning|liking)","$1$2 $3{done}","","“$3” describes a state, so it isn't used with “been”.");
    r(G,"(i|we|they|he|she|you|it)( have| has| had|'ve) been (work|wait|live|study|play|try|watch|learn|do|use|stay|look|think|talk|teach|eat|sleep|suffer)(?={after}| {det}| {obj}| as| of| like)","$1$2 been $3{ing}","","After “been”, use the -ing form.");
    r(G,"(i|he|she|we|they|you) (am|is|are)( not)? (living|working|staying|waiting|studying|learning|playing|teaching|using|trying|doing)(?= (?:\\w+ ){0,3}for (?:the (?:last|past) |(?:{num}|many|several|a few|\\d+) years))","@since","","It started earlier and still goes on, so use “have been”.");
    r(G,"did (you|he|she|they|we|it) (ever |never )?been","@been","","“Been” needs “have” or “has”.");r(G,"(has|have|had) yet not (\\w+)(?={end})","$1 not $2 yet","","“Yet” comes at the end.");
    r(G,"(are|is) (you|he|she|they|we|it) (already |all )?finish(?={after})","$1 $2 $3finished","","It is “finished” here.");r(G,"({pron}) (am|is|are|was|were) finish(?={after})","$1 $2 finished","","It is “finished” here.");
    r(G,"(is|are|was|were) belonging to","@belong","","“Belong” describes a state, so use the plain form.");r(G,"(are|is|am) (you|he|she|they|we|i) (knowing|understanding|wanting|needing|liking|believing)","@doyou","","“$3” describes a state, so ask with “do”.");
    r(G,"(born and) (?:bring|bought|bringed|raise|grown|brung) up","$1 brought up","","It is “born and brought up”.");r(G,"(is|was|are|were|been|being) build(?= (?:in|by|on|with|for|from|at|of)\\b|{end})","$1 built","","After “$1”, use “built”.");
    r(G,"(?<!\\b(?:i|he|she|we|they|you|who) )(is|was|are|were) (speak|write|make|take|give|break|steal|sell|send|know|see|do|wear|eat|drive)(?= (?:by|here)\\b| in (?:19|20)\\d\\d| in (?:english|hindi|india)\\b)","$1 $2{done}","","It happens to the subject, so use “$2{done}”.");
    /* if, unless, wish */
    r(G,"if ({pron}) would have (\\w+)(?=[^.?!]*\\bwould)","if $1 had $2{done}","2:e","After “if”, use “had” for what didn't happen.");r(G,"if ({pron}) would have (?=(?:money|time|enough|more|a|an|the|my|wings|known)\\b[^.?!]*\\bwould)","if $1 had ","","After “if”, leave out “would”.");
    r(G,"unless ({pron}) (?:don't|doesn't) (?!(?:want|like|care|mind|have|need|know)\\b)(\\w+)","@unless","2:b","“Unless” already means “if not”.");
    r(G,"(wish|wishes|if only) ({pron}) (am|is|are|can|will|have|has|know|live)(?= \\w|{end})","@wish","","For what isn't so, use the past.");
    r(G,"(it's|it is) (high |about )?time (we|you|he|she|they|i) (leave|go|start|stop|learn|tell|get|take|make|change|sleep|eat|leaves|goes|starts|stops)","$1 $2time $3 $4{past}","","After “it's time”, use the past.");
    /* so and such */
    r(G,"so ("+NICE+") (day|movie|person|place|man|girl|boy|house|idea|film|game|match|trip|city|dress|song|story|phone|car|time|thing|baby|family|view|surprise|gift)(?! (?:is|was)\\b)","@such","","Use “such” when a noun follows.");r(G,"so ("+NICE+") (people|friends|things|days|movies|songs|places|memories|books|clothes|weather|food|news|music)(?! (?:is|was|are|were)\\b)","such $1 $2","","Use “such” when a noun follows.");
    r(G,"(am|is|are|was|were|'s|'m|'re) such (a |an )?(tall|good|nice|big|beautiful|happy|smart|funny|lovely|hot|cold|expensive|difficult|easy|boring|sad|cute|lucky|angry|tired)(?={end})","$1 so $3","","Use “so” when no noun follows.");
    /* enough */
    r(G,"enough (old|good|big|tall|strong|smart|rich|fast|hot|long|warm|brave|clever|close|early|lucky)(?= (?:to|for)\\b|{end})","$1 enough","","“Enough” comes after a describing word.");r(G,"(have|has|had|don't have|doesn't have|didn't have) (money|time|food|water|space|energy|information|sleep|marks) enough(?={end}| (?:to|for)\\b)","$1 enough $2","","“Enough” comes before a noun.");
    /* verbs in two parts */
    r(G,"((?:switch|turn)(?:ed|es|s|ing)?) (on|off|down) (it)(?={after})","$1 $3 $2","","“$3” goes between the two words.");r(G,"(pick|picked|picks|wake|woke|drop|dropped|call|called|bring|brought|send|sent) (up|off|back) (me|him|her|us|them)(?={after})","$1 $3 $2","","“$3” goes between the two words.");r(G,"(throw away|threw away|fill in|filled in|fill out|write down|wrote down|give back|gave back|put off|shut down|try on|tried on|cut off|put on|take off|took off|clean up|finish off) (it|them)(?={end})","@apart","","“$2” goes between the two words.");
    r(C,"(look|looks|looked|looking) after (?:for|of|to) ","$1 after ","","“Look after” needs no other small word.");r(C,"(run|runs|ran|running) out from (?=(?:milk|money|petrol|time|battery|food|gas|water|balance|ideas|sugar|data)\\b)","$1 out of ","","You run out “of” something.");r(X,"(get|gets|got|getting) off from (?=(?:the|a|my|this) (?:bus|train|car|bike|plane|taxi|metro)\\b)","$1 off ","","Leave out “from”.");
    r(C,"(laugh|laughs|laughed|laughing) on (?=(?:{obj}|it|{poss}|this|that)\\b)","$1 at ","","You laugh “at” someone.");r(C,"(agree|agrees|agreed) to (?=(?:you|him|her|me|them|us|{poss} (?:opinion|point|view))(?={after}|'))","$1 with ","","You agree “with” a person.");r(C,"famous (?:of|about|with|in) (?=(?:its|his|her|their|the|being)\\b)","famous for ","","It is “famous for”.");
    r(C,"(he|she|i|we|they|it|you) told that (?=(?:i|he|she|we|they|you|it|there)\\b)","$1 said that ","","“Tell” needs a person: “told me that”.");r(C,"(he|she|i|we|they) told (?=(?:he|she|they|we|i|it) )","$1 said ","","“Tell” needs a person: “told me”.");
    r(C,"(sing|sings|sang|run|runs|ran|swim|swims|swam|eat|eats|sleep|sleeps|slept|behave|behaves|act|cry|cries|fight|fights|look|looks|dance|dances) as (?=(?:a|an) (?:bird|angel|pig|fish|baby|child|kid|lion|dog|king|queen|star|horse|fool|monkey|elephant|hero|robot)\\b)","$1 like ","","To compare, use “like”.");
    r(C,"borrow (?=(?:me|us|him) (?:your|the|a|some|his|her|my|their|one|\\d+)\\b)","lend ","","The one who gives it “lends” it.");r(C,"rise (?=(?:your|my|his|her|the|their|our) (?:hands?|voice|head|volume|price|issue|question|flag|arm)\\b)","raise ","","You “raise” something. It “rises” by itself.");r(C,"(eat|ate|eating|ordered|order) (a |the |some |my )?desert(?={end}| (?:after|for|and)\\b)","$1 $2dessert","","The sweet dish has two s's.");r(C,"(feel|feels|felt|feeling) (very |so |too )shame(?={after})","$1 $2ashamed","","It is “feel ashamed”.");
    /* who, which, that */
    r(G,"((?:"+WHO+")|(?:"+KIN+"),) which (?=(?:is|was|are|were|has|have|had|can|will|called|came|lives|works|lived|told|gave|helped|likes|said|met|went|sits|wants)\\b)","$1 who ","","Use “who” for people.");r(G,"(phone|car|book|house|bike|laptop|movie|bus|train|dress|bag|thing|place|company|room|food|song|shop|gift|app|game) who (?=(?:i|we|you|he|she|they|is|was|has)\\b)","$1 that ","","“Who” is only for people.");r(X,"(the (?:girl|woman|lady|sister|boy|man|guy) who) (?:she|he) (?=(?:came|went|works|lives|called|helped)\\b)","$1 ","","“Who” already stands for the person.");
    /* questions inside sentences */
    r(G,"(asked|ask|asks|know|knows|knew|tell|tells|told|wonder|wondering|remember|understand|explain|forgot|see)( me| him| her| us| them| you)? (where|what|why|when|how|who) (is|was|are|were) (he|she|it|they|we|i|you)(?={end}| \\w+ing\\b)","$1$2 $3 $5 $4","","Inside a sentence, “$5” comes before “$4”.");r(G,"(asked|ask|asks|know|knows|knew|tell|tells|told|wonder|wondering|remember|understand)( me| him| her| us| them| you)? (where|what|when) (is|was|are|were) ({poss} \\w+|the (?:time|station|office|problem|price|exam|meeting|party|hotel|bank|hospital|toilet|washroom|address|reason|plan|answer|matter|date|score))(?={end})","$1$2 $3 $5 $4","","Inside a sentence, the verb comes last.");
    r(G,"where (are|is|were|was) (you|he|she|they|we|i) going to(?=\\?)","where $1 $2 going","","“Where” needs no “to”.");
    /* turned round */
    r(G,"(never|rarely|seldom|hardly|no sooner) (i|he|she|we|they|you) (have|had|has|am|is|was|were|can|could|will|would)(?= \\w)","$1 $3 $2","@top","After “$1” at the start, the verb comes first.");r(G,"no sooner (i|he|she|we|they|you) (\\w+)","no sooner had $1 $2{done}","2:d @top","It is “no sooner had … than”.");
    /* one or many */
    r(G,"(neither|each|one) of (them|us|you) (are|were|have)","$1 of $2 $3{s}","@top","“$1” counts as one.");r(G,"(each|every) (?!other|one|day|time|week|year|month)(\\w+) (have|are|were|don't|go|like|want|need|know|get)","$1 $2 $3{s}","@top 2:n 2!p 2=NOUN","“$1” is for one at a time.");r(G,"every (\\w+)","every $1{one}","1:p 1!nbm 1=NOUN","After “every”, name only one.");
    r(G,"({num}) (kilomet(?:re|er)s|miles|years|rupees|dollars|hours|minutes|months|weeks|met(?:re|er)s|lit(?:re|er)s) are (?=(?:a|an|enough|not enough|too much)\\b)","$1 $2 is ","","An amount counts as one.");r(G,"(mathematics|maths|physics|economics|civics|the news|news|gymnastics|athletics) (are|were|have)","$1 $2{s}","@top","“$1” counts as one.");
    r(G,"either (?!you|i|we|they)(\\w+) or (?!you|i|we|they)(\\w+) (are|were|have)","either $1 or $2 $3{s}","2!pg","“Either … or” is about one of them.");r(G,"(my|your|his|our|their) all (\\w+)","@all","2:p 2=NOUN","“All” comes first.");
    /* the same tense */
    r(G,"(i|he|she|we|they) (went|came|ate|met|reached|woke|got|finished|took|sat|stood|opened|called)((?: (?!and\\b|to (?!the\\b|a\\b|my\\b|school|home|work|bed|market|college|office)|let\\b|make\\b|help\\b|who\\b|that\\b|which\\b|will\\b|can\\b|when\\b|if\\b)\\w+){0,5}) and (eat|go|come|buy|sit|see|meet|take|give|make|goes|comes|sits|eats|takes|gives|sleeps|starts|play(?= (?:football|cricket|games|chess|with)\\b))(?={after}| {det}| {obj}| \\w+)","$1 $2$3 and $4{past}","@first","Both things are over, so use the past for both.");
    r(G,"(?:i )?myself and (?!my\\b|i\\b)(\\w+)(?= (?:will|went|are|were|have|is|was|am|can|came|going)\\b)","$1 and I","@top","Name the other person first, then “I”.");
  }

  /** Words that go together. English has no reason for these, so a class learns them by heart. */
  static void together(){
    String do1="(do|does|did|done|doing)",make="(make|makes|made|making)",its="((?: (?:a|an|the|my|your|his|her|our|their|some|any|no|this|that|such|so|many|same|big|small|silly|lot|lots|of|few|good|new|great))*)",say="“$3” goes with “$1{=}”.";
    r(C,do1+its+" (mistakes?|decisions?|noise|money|friends|plans?|progress|effort|tea|coffee|promises?|complaints?|appointments?|phone calls?|excuses|jokes?)(?={after})(?! (?:sum|test|work|paper|thing))","@make","",say.replace("$1{=}","make"));
    r(C,make+its+" (homework|favou?rs?|exercises?|yoga|research|shopping|dishes|laundry|housework|duty|business)(?! (?:easy|easier|plan|list|harder|more|a|interesting|fun))","@do","",say.replace("$1{=}","do"));
    r(C,"(see|sees|saw|seeing|seen)( the| some| a lot of)? (tv|television|cricket match|football match)(?={after}| (?:all|whole|till|until))","@watch","","You “watch” $3.");
    r(C,"(say|says|said|saying)( a| the| some| me a)? (lies|lie|truth|jokes?|story|stories)(?={after})","@tellit","","You “tell” a $3.".replace("a $3","this"));
    r(C,"(eat|eats|ate|eating|drink|drinks|drank|drinking)( the| my| your| his| her| some| a)? (medicines?|tablets?|pills?)(?={after}| (?:before|after|twice|daily|three))","@takeit","","You “take” medicine.");
    r(C,"(make|makes|made|making|click|clicks|clicked|clicking)( a| some| the| my| our)? (photos?|pictures?|selfies?|pics?)(?={after}| (?:of|together))","@takeit","","You “take” a photo.");
    r(C,"(do|does|did|doing|keep|keeps|kept|keeping|make|makes|made|making) (a )(party)(?={after})","@have","","You “have” a party.");
    r(C,"(make|makes|made|do|does|did|tell|tells|told) (me |him |her |us |them )?(a |some |one |many )questions?(?={after}| (?:about|to))","@ask","","You “ask” a question.");
    r(C,"(by|on|with) (foots?|walk|walking|leg)(?={end}| (?:to|from|every|because|and|today|daily)\\b)(?<=\\b(?:go|goes|went|come|comes|came|home|there|here|school|office|work|college|travel|going) (?:by|on|with) \\w{3,7})","on foot","","It is “on foot”.");
    r(C,"(fall|falls|fell|fallen|falling) (?:in |into )?(sick|ill) ?(?:ness)?(?<=(?:in|into) \\w{3,7})","$1 $2","","It is “fall $2”.");
    r(C,"(big|large|hard|strong) (rain|rains|traffic|snow)(?={end}| (?:today|yesterday|in|on|last|and|here)\\b)","heavy $2","","“$2” is “heavy”.");r(C,"(big|large|strong|heavy) (fever|temperature)(?={after})","high $2","","A “$2” is “high”.");
    r(C,"(in) (the (?=internet|phone))?(internet|phone|tv|facebook|instagram|whatsapp|youtube)(?={end})","@on","","It is “on”.");
    r(C,"(pay|pays|paid|give|gives|gave) (more |full |proper |your |some )?(?:concentration|focus)(?= (?:to|on|in)\\b|{end})","pay $2attention","1:bd","It is “pay attention”.");
    r(C,"(won|win|wins|beat|defeated) (from|against) (us|them|him|her|australia|pakistan|england|india)(?={after})(?<=\\bwon from \\w{2,9})","beat $3","","You “beat” a person or a team.");
  }
  /** Both can be right. Rang shows what else it could mean. */
  static void asks(){String A=Proof.ASK;
    r(A,"(stopped) to (smoke|drink|talk|eat|work|play|cry|laugh|speak|read|write|watch)","stopped $2{ing}","","“Stopped to $2” means stopping something else first. For giving it up, say “stopped $2{ing}”.");
    r(A,"(i|we)( am|'m| are|'re| was| were| feel| felt)( very| so| really| too)? (boring|interesting|confusing|tiring|disappointing|annoying)(?={end}| (?:in|at|with|today|now|of|because|and)\\b)","$1$2$3 $4{ed}","","“$4” is how you seem to others. “$4{ed}” is how you feel.");
    r(A,"in (the|a) (bus|train|metro|plane|flight)(?={end}| (?:now|to|and|from)\\b)","on $1 $2","","Most people say “on the $2”.");
    r(A,"could care less","couldn't care less","","Without “not”, it means that you do care.");
    r(A,"(today|tomorrow|now|yesterday|here|there|morning|monday|tuesday|wednesday|thursday|friday|saturday|sunday) itself","$1","","Outside India, people leave out “itself” here.");
    r(A,"(is|was|are|were|looks|looked|tastes|tasted) too (good|nice|beautiful|delicious|happy|pretty|cute|amazing|tasty|lovely)(?={end})","$1 very $2","","“Too” means more than you want. “Very” is praise.");
    r(A,"(?<!\\b(?:so|that|if|and|or|but|because|when|until|before|think|know|hope) )(you|he|she|we|they|i) (can|could|will|would|should) (?=[^,]*\\?$)","@turn","@top","In writing, a question starts with “$2”.");
    r(A,"(hope|hoping) (you are|you're|he is|she is|they are|all are) doing good","$1 $2 doing well","","“Doing good” means helping others. “Doing well” is about health.");
    r(A,"what is your good name","what is your name","","“Good name” is only used in India.");
    r(A,"(was|were|is|are|am) (?:very |so )?(shamed)(?={end})","$1 ashamed","","“Ashamed” is how you feel.");
    r(A,"(since|from) (childhood|morning|yesterday) onwards?","since $2","","“Onwards” isn't needed.");
    r(A,"(less|lesser) (?:number of )(people|students|cars|days)","fewer $2","","Use “fewer” for what you can count.");
  }

  /** What the puts that begin with @ stand for, or null. */
  static String put(Lang l,String how,Matcher m){String a=g(m,1),b=g(m,2),c=g(m,3),k=a.toLowerCase(Locale.ENGLISH),p=b.toLowerCase(Locale.ENGLISH),v=c.toLowerCase(Locale.ENGLISH);switch(how){
      case"@little":return(k.equals("few")?"little":k.equals("fewer")?"less":"a little")+" "+b;
      case"@told":return(k.equals("said")?"told":k.equals("says")?"tells":"tell")+" "+b;
      case"@that":{String s=who(p),x=Gram.base(l,v);return x==null?null:a+" that "+s+" "+(x);}
      case"@been":return(k.matches("he|she|it")?"has ":"have ")+a+" "+b+"been";
      case"@belong":return k.equals("is")?"belongs to":k.equals("are")?"belong to":"belonged to";
      case"@doyou":{String x=Gram.base(l,v);return x==null?null:(p.matches("he|she|it")?"does ":"do ")+b+" "+x;}
      case"@unless":{boolean he=k.matches("he|she|it");return"unless "+a+" "+(he?Gram.s(p):b);}
      case"@wish":{String x;switch(v){case"can":x="could";break;case"will":x="would";break;case"have":case"has":x="had";break;case"know":x="knew";break;case"live":x="lived";break;default:x="were";}return a+" "+b+" "+x;}
      case"@make":return verb(k,"make")+b+" "+c;
      case"@do":return verb(k,"do")+b+" "+c;
      case"@watch":return verb(k,"watch")+b+" "+c;
      case"@tellit":return verb(k,"tell")+b+" "+c;
      case"@takeit":return verb(k,"take")+b+" "+c;
      case"@have":return verb(k,"have")+" "+b+c;
      case"@ask":return verb(k,"ask")+" "+b+c+m.group().substring(m.group().toLowerCase(Locale.ENGLISH).lastIndexOf("question"));
      case"@on":return"on "+(v.matches("internet|phone|radio")?"the ":"")+c;
      case"@turn":return b+" "+(k.equals("i")?"I":k)+" ";
      case"@him":return a+" "+(p.equals("he")?"him":p.equals("she")?"her":p.equals("they")?"them":p.equals("we")?"us":"me");
      case"@all":return"all "+k+" "+b;
      case"@such":return"such "+Gram.an(a)+a+" "+b;
      case"@apart":{int i=a.lastIndexOf(' ');return a.substring(0,i)+" "+b+a.substring(i);}}
    return null;}
  /** Another verb in the form of this one. */
  private static String verb(String like,String to){if(like.endsWith("ing"))return Gram.ing(to);if(like.matches("does|makes|sees|says|eats|drinks|clicks|gives|keeps|tells"))return Gram.s(to);if(like.matches("did|made|saw|said|ate|drank|clicked|gave|kept|told"))return Gram.past(to);return like.matches("done|seen")?Gram.done(to):to;}
  private static String who(String p){switch(p){case"me":return"I";case"him":return"he";case"her":return"she";case"us":return"we";case"them":return"they";}return p;}
  private static String g(Matcher m,int i){return i>m.groupCount()||m.group(i)==null?"":m.group(i);}

  /* ---- question tags ---- */
  private static final Pattern TAG=Pattern.compile("(?i)^(?:(?:so|but|and|ok|okay|yes|no|oh),? )?(i|you|he|she|it|we|they|this|that|there)(?:( am| is| are| was| were| can| could| will| would| should| must| has| have| had|'m|'re|'s|'ll)( not|n't)?|( don't| doesn't| didn't| can't| won't| isn't| aren't| wasn't| weren't| couldn't| wouldn't| shouldn't))? (\\w+)[^,?]*, (isn't it|is it|didn't it|doesn't it|don't it|no)\\?$");
  /** "You are coming, isn't it?" Returns where the tag starts and ends and what it should be, or null. */
  static Object[] tag(Lang l,String s,boolean verb){String t=s.replace('’','\'');Matcher m=TAG.matcher(t);if(!m.find())return null;String w=g(m,1).toLowerCase(Locale.ENGLISH),be=g(m,2).trim().toLowerCase(Locale.ENGLISH),no=g(m,4).trim().toLowerCase(Locale.ENGLISH),v=g(m,5).toLowerCase(Locale.ENGLISH),old=g(m,6).toLowerCase(Locale.ENGLISH);if(old.equals("no"))return null;
    boolean not=!g(m,3).isEmpty()||!no.isEmpty();String who=w.equals("this")||w.equals("that")?"it":w,x;if(v.matches("never|hardly|nothing"))return null;
    if(!no.isEmpty())x=no.substring(0,no.length()-3).replace("ca","can").replace("wo","will");else switch(be){case"'m":x="am";break;case"'re":x="are";break;case"'ll":x="will";break;case"'s":x="is";break;default:x=be;}if(x.equals("cann"))x="can";
    // "She has a car" and "they have lunch" ask with "do"
    String base=Gram.base(l,v);if(x.matches("has|have|had")&&!v.matches("been|got|\\w+ed|gone|done|seen|come|left|eaten|taken|made|told|bought|not|already|just"))x=x.equals("had")?"did":x.equals("has")?"does":"do";
    if(x.isEmpty()){if(!verb&&!v.matches("like|likes|liked|want|wants|know|knows|went|came|go|goes|come|comes|live|lives|work|works|said|told|play|plays|need|needs|love|loves|called|ate|saw|got|bought|took|did"))return null;if(base==null)return null;if(w.matches("he|she|it|this|that")&&v.equals(Gram.s(base)))x="does";else if(!v.equals(base))x="did";else x="do";}
    String q;if(not)q=x+" "+who;else q=x.equals("am")?"aren't "+who:(x.equals("can")?"can't":x.equals("will")?"won't":x+"n't")+" "+who;if(who.equals("i"))q=q.substring(0,q.length()-1)+"I";return q.equals(old)?null:new Object[]{m.start(6),m.end(6),q};}
}
