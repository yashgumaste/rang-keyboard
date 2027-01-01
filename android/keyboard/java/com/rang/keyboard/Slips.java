package com.rang.keyboard;
import java.util.*;import java.util.regex.*;
/** Words that you put right yourself. After the second time Rang asks about them. No Android classes, so it can be tested on a desktop. */
final class Slips {
  /** One line each: how often, the word, what it became, and the words before and after it. */
  private static final int MOST=150;
  private static final Pattern WORD=Pattern.compile("[\\p{L}\\p{M}]+(?:['’][\\p{L}]+)*");
  private static String plain(String w){return w.replace('’','\'').toLowerCase(Locale.ENGLISH);}
  /** The one word that differs between two texts: what it was, what it is, and its neighbours. Null when more than that changed, or when it is another word rather than a better one. */
  static String[] change(Lang l,String was,String now){int a=0,x=was.length(),y=now.length();while(a<x&&a<y&&was.charAt(a)==now.charAt(a))a++;while(x>a&&y>a&&was.charAt(x-1)==now.charAt(y-1)){x--;y--;}if(x==a&&y==a)return null;
    // At the end of the text you rub out more than the one word, and its next word is still to come
    int e=now.length();if(y==e||now.substring(y).trim().isEmpty()){while(e>0&&now.charAt(e-1)==' ')e--;int z=e;while(z>0&&in(now.charAt(z-1)))z--;if(z<=a&&e<now.length()){while(a>0&&in(was.charAt(a-1)))a--;if(a==z){x=a;while(x<was.length()&&in(was.charAt(x)))x++;y=e;}}}
    while(a>0&&in(was.charAt(a-1)))a--;while(x<was.length()&&in(was.charAt(x))){x++;y++;}if(x>=was.length()||y>=now.length())return null;String o=was.substring(a,x),n=now.substring(a,y);if(!WORD.matcher(o).matches()||!WORD.matcher(n).matches())return null;o=plain(o);n=plain(n);if(o.equals(n)||o.length()<2||!l.knows(o)||!l.knows(n)||!alike(l,o,n))return null;
    String[] b=was.substring(0,a).split("\\s+"),c=was.substring(x).trim().split("\\s+");return new String[]{o,n,a>0&&was.charAt(a-1)==' '?word(b.length==0?"":b[b.length-1]):"",was.charAt(x)==' '?word(c[0]):""};}
  private static boolean in(char c){return Character.isLetter(c)||c=='\''||c=='’'||Character.getType(c)==Character.NON_SPACING_MARK;}
  private static String word(String w){return WORD.matcher(w).matches()?plain(w):"";}
  /** "go" and "went", "boring" and "bored", "form" and "from", but not "red" and "blue". */
  private static boolean alike(Lang l,String a,String b){if(Sense.mix(a).contains(b))return true;String x=Gram.base(l,a),y=Gram.base(l,b);if(x!=null&&x.equals(y))return true;if(a.charAt(0)!=b.charAt(0)||Math.min(a.length(),b.length())<3)return false;int[] p=new int[b.length()+1];for(int j=0;j<p.length;j++)p[j]=j;for(int i=1;i<=a.length();i++){int d=p[0];p[0]=i;for(int j=1;j<p.length;j++){int u=p[j];p[j]=Math.min(Math.min(p[j],p[j-1])+1,d+(a.charAt(i-1)==b.charAt(j-1)?0:1));d=u;}}return p[b.length()]<=(Math.min(a.length(),b.length())>4?2:1);}
  /** Adds one change to the list. */
  static String add(String all,String[] c){List<String> o=new ArrayList<>();int n=1;String p=c[2],q=c[3];for(String s:all.split("\n")){String[] v=s.split(" ",-1);if(v.length!=5)continue;
      // Changed back: it wasn't a mistake
      if(v[1].equals(c[1])&&v[2].equals(c[0]))continue;if(v[1].equals(c[0])&&v[2].equals(c[1])&&(!p.isEmpty()&&p.equals(v[3])||!q.isEmpty()&&q.equals(v[4]))){n=Integer.parseInt(v[0])+1;if(!p.equals(v[3]))p="";if(!q.equals(v[4]))q="";continue;}o.add(s);}
    o.add(n+" "+c[0]+" "+c[1]+" "+p+" "+q);while(o.size()>MOST)o.remove(0);return String.join("\n",o);}
  /** Where a word stands that you changed twice or more next to the same word. */
  static List<Proof.Issue> find(String all,String t){List<Proof.Issue> o=new ArrayList<>();if(all.isEmpty())return o;List<String[]> l=new ArrayList<>();for(String s:all.split("\n")){String[] v=s.split(" ",-1);if(v.length==5&&Integer.parseInt(v[0])>=2)l.add(v);}if(l.isEmpty())return o;
    List<int[]> at=new ArrayList<>();for(Matcher m=WORD.matcher(t);m.find();)at.add(new int[]{m.start(),m.end()});for(int i=0;i<at.size();i++){int a=at.get(i)[0],b=at.get(i)[1];String w=t.substring(a,b),k=plain(w);for(String[] v:l){if(!v[1].equals(k))continue;String p=i>0&&at.get(i-1)[1]==a-1?plain(t.substring(at.get(i-1)[0],at.get(i-1)[1])):"",q=i+1<at.size()&&at.get(i+1)[0]==b+1?plain(t.substring(at.get(i+1)[0],at.get(i+1)[1])):"";if(!v[3].isEmpty()&&v[3].equals(p)||!v[4].isEmpty()&&v[4].equals(q))o.add(new Proof.Issue(a,b,w,Proof.ASK,"You changed “"+k+"” to “"+v[2]+"” here before.","slip:"+k,Collections.singletonList(Lang.cased(w,v[2]))));}}return o;}
}
