package com.rang.keyboard;
import java.util.*;import java.util.regex.*;
/** Finds what could be better in a text: its own look at every word, and the checker's rules without the ones that don't suit chats. No Android classes, so it can be tested on a desktop. */
final class Proof {
  static final String SPELLING="Spelling",CLEARER="Clearer writing";
  static final class Issue{final int start,end;final String old,kind,why,key;/** What could stand there instead, best first. An empty one takes the words out. */final List<String> fixes;
    Issue(int start,int end,String old,String kind,String why,String key,List<String> fixes){this.start=start;this.end=end;this.old=old;this.kind=kind;this.why=why;this.key=key;this.fixes=fixes;}
    Issue by(int n){return new Issue(start+n,end+n,old,kind,why,key,fixes);}}
  /** Rules that are wrong too often in everyday messages, or are about taste. */
  private static final Set<String> DROP=new HashSet<>(Arrays.asList("SplitWords WrongNegative ThereToTheir ItsPossessive PossessiveYour OkToOkay CompoundNouns MissingPreposition MissingTo OxfordComma ClicheAccent CallThem Excellent Freezing FillerWords Gonna DiscourseMarkers Everyone Overall TheyToThem QuantifierNeedsOf FindOut TheirToThere Regionalisms SentenceCapitalization".split(" ")));
  private static final Set<String> GRAMMAR=new HashSet<>(Arrays.asList("AdjectiveDoubleDegree","MoreBetter","BeAgree","ModalOf","Discuss","LookingForwardTo"));
  private static final Set<String> KINDS=new HashSet<>(Arrays.asList("Formatting","Spelling","Typo","Regionalism","Nonstandard"));
  private static final Pattern WORD=Pattern.compile("[\\p{L}\\p{M}]+(?:['’][\\p{L}]+)*");

  /** Said twice, or said the way only Indian English does, so others may not follow. */
  private static final Map<Pattern,String[]> SAY=new LinkedHashMap<>();
  private static void say(String find,String put,String kind,String why){SAY.put(Pattern.compile("(?i)\\b"+find+"\\b"),new String[]{put,kind,why});}
  static{say("(revert|return|repl)(s|ed|ing|y|ies|ied|ying|) back(?= (?:to|with|at|by|soon|asap)\\b|[.!?,]|$)","$1$2",CLEARER,"“Back” is already part of the meaning.");say("(rep(?:eat|eated|eating)) again","$1",CLEARER,"“Again” is already part of the meaning.");say("(cop(?:e|es|ed|ing)) up with","$1 with","Word choice","It is “cope with”, without “up”.");
    for(String v:"go=went come=came eat=ate see=saw meet=met buy=bought take=took give=gave get=got know=knew speak=spoke write=wrote call=called ask=asked".split(" ")){int i=v.indexOf('=');say("(?<=\\byesterday (?:i|we|they|you) )"+v.substring(0,i),v.substring(i+1),"Grammar","Yesterday is over, so use the past.");}}

  /* ---- words that were left out ---- */
  private static Set<String> set(String s){return new HashSet<>(Arrays.asList(s.split(" ")));}
  private static final Set<String> WHO=set("i he she we they you"),BE=set("am is are was were be been being ain't isn't aren't wasn't weren't"),MID=set("not also just still now always really never only already currently actually"),ASK=set("what where why how who when"),
    /** Words that a new clause can follow. After others, "he going" can be right. */BEGIN=set("ok okay yes yeah yep no nope hey hi hello oh well so but because cause since if when while although though that then now today tomorrow yesterday tonight maybe perhaps sorry please sure think thinks thought know knows knew guess hope said says believe what where why how who and or until unless after before"),
    /** They end in -ing, and nobody is doing anything. */NOT=set("being having evening morning bring string spring during ceiling king ring sing thing wing nothing something anything everything swing sting sling cling fling sibling pudding building wedding"),SHORT=set("going doing using tying dying lying"),
    FEEL=set("happy sad tired ready busy hungry sick sorry angry afraid thirsty sleepy excited worried nervous glad proud confused upset"),
    WISH=set("want wants wanted need needs needed going planning trying decided able"),DO=set("go come eat buy tell meet know learn speak send give take get make see find become");
  private static boolean doing(Lang l,String k){if(SHORT.contains(k))return true;if(!k.endsWith("ing")||k.length()<6||NOT.contains(k)||!l.knows(k))return false;String b=k.substring(0,k.length()-3);int n=b.length();return l.knows(b)||l.knows(b+"e")||n>3&&b.charAt(n-1)==b.charAt(n-2)&&l.knows(b.substring(0,n-1));}
  /** "I going", "she very tired", "they been waiting", "I want go": a small word is missing. */
  static List<Issue> missing(Lang l,String s){List<Issue> o=new ArrayList<>();List<int[]> at=new ArrayList<>();for(Matcher m=WORD.matcher(s);m.find();)at.add(new int[]{m.start(),m.end()});int n=at.size();String[] w=new String[n];boolean past=false;for(int i=0;i<n;i++){w[i]=plain(s.substring(at.get(i)[0],at.get(i)[1]));if(w[i].equals("yesterday"))past=true;}
    for(int i=0;i+1<n;i++){int a=at.get(i)[0];
      if(WISH.contains(w[i])&&DO.contains(w[i+1])&&next(s,at,i)&&!(w[i].startsWith("need")&&i>0&&(w[i-1].equals("you")||w[i-1].equals("i"))&&i>1&&!BEGIN.contains(w[i-2]))&&(!w[i].equals("going")||i>0&&(BE.contains(w[i-1])||w[i-1].endsWith("'m")||w[i-1].endsWith("'re")||w[i-1].endsWith("'s")||w[i-1].equals("not")))&&(!w[i].equals("able")||i>0&&!w[i-1].equals("the"))){add(o,s,a,at.get(i+1)[1],s.substring(a,at.get(i)[1])+" to "+s.substring(at.get(i+1)[0],at.get(i+1)[1]),"The word “to” is missing.");continue;}
      if(!WHO.contains(w[i]))continue;boolean first=i==0||!next(s,at,i-1),you=w[i].equals("you");String p=first?"":w[i-1];
      // "My brother and I", "she was cooking and he cleaning"
      if(!first&&(!BEGIN.contains(p)||p.equals("and")&&(w[i].equals("i")||some(w,i,BE))))continue;boolean ask=!first&&ASK.contains(p)&&(i==1||!next(s,at,i-2)||i==2&&BEGIN.contains(w[0]));if(you&&!(first&&!s.trim().endsWith("?")||ask&&!p.equals("when")))continue;
      int v=i+1;boolean very=false;while(v+1<n&&next(s,at,v-1)&&(MID.contains(w[v])||w[v].equals("very")||w[v].equals("so"))){very|=w[v].equals("very")||w[v].equals("so");v++;}if(!next(s,at,v-1))continue;
      String be=w[i].equals("i")?past?"was":"am":w[i].equals("he")||w[i].equals("she")?past?"was":"is":past?"were":"are",add;
      if(!very&&doing(l,w[v]))add=be;else if(FEEL.contains(w[v])&&!w[v].equals("upset"))add=be;else if(w[v].equals("been")&&!very)add=w[i].equals("he")||w[i].equals("she")?"has":"have";else continue;
      String who=w[i].equals("i")?"I":s.substring(a,at.get(i)[1]),rest=s.substring(at.get(i)[1],at.get(v)[1]);boolean turn=ask&&!add.startsWith("ha")&&!(p.equals("when")&&!s.trim().endsWith("?"));add(o,s,a,at.get(v)[1],turn?add+" "+who+rest:who+" "+add+rest,"The word “"+add+"” is missing.");}
    return o;}
  private static boolean some(String[] w,int to,Set<String> in){for(int i=0;i<to;i++)if(in.contains(w[i]))return true;return false;}
  /** Only a space is between this word and the one after it. */
  private static boolean next(String s,List<int[]> at,int i){return at.get(i+1)[0]==at.get(i)[1]+1&&s.charAt(at.get(i)[1])==' ';}
  private static void add(List<Issue> o,String s,int a,int b,String fix,String why){o.add(new Issue(a,b,s.substring(a,b),"Missing word",why,"gap:"+plain(s.substring(a,b)),Collections.singletonList(fix)));}

  /** Where each sentence starts and ends. */
  static List<int[]> sentences(String t){List<int[]> o=new ArrayList<>();int s=0,n=t.length();for(int i=0;i<=n;i++){boolean cut=i==n||t.charAt(i)=='\n'||i>0&&Character.isWhitespace(t.charAt(i))&&".!?।…".indexOf(t.charAt(i-1))>=0;if(!cut)continue;int a=s,b=i;while(a<b&&Character.isWhitespace(t.charAt(a)))a++;while(b>a&&Character.isWhitespace(t.charAt(b-1)))b--;if(b>a)o.add(new int[]{a,b});s=i+1;}return o;}

  /** The problems in one sentence. raw is what the checker said about it, one line each, see checker/src/lib.rs, or null. */
  static List<Issue> sentence(Lang l,String s,String raw){List<Issue> own=new ArrayList<>(),out=new ArrayList<>();List<int[]> at=new ArrayList<>();Set<Integer> odds=new HashSet<>();if(raw!=null)for(String x:raw.split("\n"))if(x.startsWith("Odd\t"))odds.add(Integer.parseInt(x.split("\t")[2]));int mixed=0,odd=0,all=0;
    for(Matcher m=WORD.matcher(s);m.find();){at.add(new int[]{m.start(),m.end()});String w=m.group(),k=plain(w);all++;if(w.charAt(0)>=0x900&&w.charAt(0)<=0x97f)return out;if(l.mixed(k))mixed++;else if(w.equals(k)&&k.length()>1&&!l.knows(k)&&l.look(k,null,true).fix==null)odd++;}
    // Hinglish and Marathi have their own grammar
    if(mixed*5>all||odd>2)return out;
    for(int i=0;i<at.size();i++){int a=at.get(i)[0],b=at.get(i)[1];String w=s.substring(a,b),k=plain(w);if(k.matches("childs|childrens|advices|informations|furnitures|luggages|equipments|homeworks")||stuck(s,a,b)||i>0&&Character.isUpperCase(w.charAt(0))&&!k.equals("i")||!w.substring(1).equals(w.substring(1).toLowerCase(Locale.ENGLISH)))continue;
      Follow.Spot spot=Follow.spot(s.substring(0,a).replace('’','\''),true);boolean known=l.knows(k);if(!known&&raw!=null&&!odds.contains(a))continue;String f=l.look(w.replace('’','\''),null,true,spot).fix;
      if(f!=null&&k.endsWith("'s")&&l.knows(k.substring(0,k.length()-2))&&!k.equals("it's"))f=null;if(f!=null&&!f.equalsIgnoreCase(k)){own.add(new Issue(a,b,w,known?"Word choice":SPELLING,known?"“"+f+"” fits this sentence better.":"This looks like a typing mistake.","own:"+k,Collections.singletonList(f)));continue;}
      if(i+1<at.size()&&at.get(i+1)[0]==b+1&&s.charAt(b)==' '&&known){String n=plain(s.substring(at.get(i+1)[0],at.get(i+1)[1]));if(s.substring(at.get(i+1)[0],at.get(i+1)[1]).equals(n)){String r=l.back(spot,k,n);if(r!=null)own.add(new Issue(a,b,w,"Word choice","“"+r+"” fits before “"+n+"”.","own:"+k,Collections.singletonList(Lang.cased(w,r))));}}}
    for(Issue i:own)if(i.kind.equals(SPELLING))out.add(i);
    for(Issue i:missing(l,s))if(free(out,i))out.add(i);
    for(Issue i:Gram.find(l,s,raw))if(free(out,i))out.add(i);
    if(raw!=null&&!raw.isEmpty())for(String line:raw.split("\n")){Issue i=read(s,line);if(i!=null&&!doubtful(s,i)&&free(out,i)&&!named(l,s,i))out.add(i);}
    for(Map.Entry<Pattern,String[]> r:SAY.entrySet())for(Matcher m=r.getKey().matcher(s);m.find();){String[] v=r.getValue();String old=m.group(),f=r.getKey().matcher(s).region(m.start(),m.end()).useTransparentBounds(true).replaceFirst(v[0]);f=f.substring(m.start(),f.length()-(s.length()-m.end()));Issue i=new Issue(m.start(),m.end(),old,v[1],v[2],"say:"+plain(old),Collections.singletonList(f));if(free(out,i))out.add(i);}
    for(Issue i:own)if(free(out,i))out.add(i);
    out.sort((x,y)->x.start-y.start);return out;}
  private static String plain(String w){return w.replace('’','\'').toLowerCase(Locale.ENGLISH);}
  /** Part of a link, an address, a handle or a code. */
  private static boolean stuck(String s,int a,int b){return a>0&&"@#/\\_.-&=".indexOf(s.charAt(a-1))>=0||a>0&&Character.isDigit(s.charAt(a-1))||b<s.length()&&("@/\\_&=-".indexOf(s.charAt(b))>=0||Character.isDigit(s.charAt(b)))||b+1<s.length()&&s.charAt(b)=='.'&&Character.isLetter(s.charAt(b+1));}
  private static String before(String s,int at){String t=s.substring(0,at);int i=t.length();while(i>0&&t.charAt(i-1)==' ')i--;int e=i;while(i>0&&(Character.isLetter(t.charAt(i-1))||t.charAt(i-1)=='\''||t.charAt(i-1)=='’'))i--;return plain(t.substring(i,e));}
  private static final Set<String> SPLITS=new HashSet<>(Arrays.asList("and but so if when that because what where how why who then than while since think know thinks knows say says said hope guess sure now yesterday today tomorrow always as after before until though although or yes no ok okay".split(" ")));
  private static final Set<String> UNCOUNTED=new HashSet<>(Arrays.asList("information advice furniture luggage equipment homework news traffic feedback software".split(" "))),TWICE=new HashSet<>(Arrays.asList("the a an to of in is are was and for with at on my i we you it will have be this from your he she they our their but if as by can has do".split(" ")));
  /** Rules that are right often, but not everywhere. */
  private static boolean doubtful(String s,Issue i){String rule=i.key.substring(0,i.key.indexOf(':')),old=plain(i.old);if(rule.equals("RepeatedWords"))return!TWICE.contains(old.split("\\s")[0]);if(rule.equals("MassNouns")){i.fixes.removeIf(f->f.contains("piece of")&&!old.contains("advice"));return i.fixes.isEmpty()||!UNCOUNTED.contains(old.substring(old.lastIndexOf(' ')+1));}
    if(!rule.equals("PronounVerbAgreement"))return false;if(old.endsWith("ed"))return true;
    // "Has he come", "what kills you makes": the word before the verb isn't who does it
    String p=before(s,i.start);int at=i.start;while(at>0&&s.charAt(at-1)==' ')at--;at-=p.length();if(at<=0)return p.isEmpty();String q=before(s,at);return!q.isEmpty()&&!SPLITS.contains(q);}
  private static boolean free(List<Issue> l,Issue i){for(Issue o:l)if(i.start<o.end&&o.start<i.end)return false;return true;}
  /** The rule is about a word that Rang knows better: Hinglish, or one of yours. */
  private static boolean named(Lang l,String s,Issue i){if(i.old.indexOf(' ')>=0)return false;String k=plain(i.old);return l.mixed(k)||l.mine.contains(k)||stuck(s,i.start,i.end);}
  private static Issue read(String s,String line){String[] q=line.split("\t",-1);if(q.length<6||q[0].equals("Tag")||DROP.contains(q[0])||KINDS.contains(q[1])||q[4].startsWith("Try expanding"))return null;int a=Integer.parseInt(q[2]),b=Integer.parseInt(q[3]);if(a<0||b>s.length()||a>=b)return null;String old=s.substring(a,b);
    // "pe" is not PE, but "english" is English
    if(q[0].equals("OrthographicConsistency")&&old.length()<4)return null;
    List<String> f=new ArrayList<>();if(!q[5].equals("\2"))for(String x:q[5].split("\1",-1))if(!x.equals(old)&&f.size()<3)f.add(x);String kind=GRAMMAR.contains(q[0])?"Grammar":kind(q[1]);if(f.isEmpty()&&!kind.equals(CLEARER))return null;
    return new Issue(a,b,old,kind,say(q[0],q[4],f),q[0]+":"+plain(old),f);}
  private static String kind(String k){switch(k){case"Agreement":case"Grammar":case"WordOrder":return"Grammar";case"Capitalization":return"Capital letter";case"Punctuation":return"Punctuation";case"Repetition":return"Repeated word";case"Redundancy":case"Readability":case"Style":case"Enhancement":return CLEARER;default:return"Word choice";}}
  /** The checker marks words with backticks, and some of its reasons are heavy reading. */
  private static String say(String rule,String m,List<String> f){switch(rule){case"PronounVerbAgreement":return"The verb has to match who does it.";case"SimplePastToPastParticiple":return"After “have”, “has” or “had”, use “"+f.get(0)+"”.";case"CapitalizePersonalPronouns":return"“I” is always a capital.";case"OrthographicConsistency":return"This is usually written “"+f.get(0)+"”.";case"RepeatedWords":return"This word is there twice.";case"LookingForwardTo":return"After “looking forward to”, use the -ing form.";case"MassNouns":return"This can't be counted.";case"AnA":return f.get(0).equalsIgnoreCase("an")?"Use “an” before a vowel sound.":"Use “a” before a consonant sound.";case"DidPast":return"After “did”, use the plain form.";case"LongSentences":return"This sentence is long. Two shorter ones are easier to read.";case"AdjectiveDoubleDegree":return"“More” is already part of the word.";}
    m=m.replaceAll("`([^`]*)`","“$1”").trim();if(m.isEmpty())return m;m=Character.toUpperCase(m.charAt(0))+m.substring(1);return".!?".indexOf(m.charAt(m.length()-1))<0?m+".":m;}

  /** The text with one problem put right. */
  static String fixed(String t,Issue i,String fix){return t.substring(0,i.start)+fix+t.substring(i.end);}
}
