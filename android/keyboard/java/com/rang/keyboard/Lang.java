package com.rang.keyboard;
import android.content.Context;
import java.io.*;import java.util.*;
final class Lang {
  final List<String> words=new ArrayList<>();private final Set<String> set=new HashSet<>();private String bi="";
  Lang(Context c){try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getAssets().open("words.txt")));BufferedReader n=new BufferedReader(new InputStreamReader(c.getAssets().open("next.txt")))){String s;while((s=r.readLine())!=null){words.add(s);set.add(s);}bi=n.readLine();}catch(IOException e){}}
  int[] next(char prev){prev=Character.toLowerCase(prev);int p=prev>='a'&&prev<='z'?prev-'a'+1:0;int[] o=new int[26];if(bi.length()==702)for(int i=0;i<26;i++)o[i]=bi.charAt(26*p+i)-'0';return o;}
  /** First what was typed, then completions, then the nearest known word when the typed one looks wrong. */
  List<String> suggest(String w){String l=w.toLowerCase(Locale.ENGLISH);LinkedHashSet<String> o=new LinkedHashSet<>();o.add(l);
    if(l.length()>2&&!set.contains(l)){String any=null,slip=null;for(String x:words)if(near(l,x)){if(any==null)any=x;if(slip(l,x)){slip=x;break;}}if(slip!=null)o.add(slip);if(any!=null)o.add(any);}
    for(String x:words){if(o.size()>=3)break;if(x.startsWith(l))o.add(x);}
    List<String> r=new ArrayList<>();for(String x:o)r.add(x.equals(l)?w:cased(w,x));return r;}
  static String cased(String w,String x){boolean caps=w.length()>1&&w.equals(w.toUpperCase(Locale.ENGLISH));if(caps)return x.toUpperCase(Locale.ENGLISH);
    if(x.equals("i")||x.startsWith("i'")||Character.isUpperCase(w.charAt(0)))return Character.toUpperCase(x.charAt(0))+x.substring(1);return x;}
  /** One letter replaced by its neighbour on the pad, the commonest real typo. */
  static boolean slip(String a,String b){if(a.length()!=b.length())return false;int n=0;boolean ok=false;for(int i=0;i<a.length();i++)if(a.charAt(i)!=b.charAt(i)){n++;float[] p=at(a.charAt(i)),q=at(b.charAt(i));ok=p!=null&&q!=null&&Math.hypot(p[0]-q[0],p[1]-q[1])<1.2;}return n==1&&ok;}
  private static float[] at(char c){String[] r=Engine.PAGES[0];for(int i=0;i<3;i++){int k=r[i].indexOf(c);if(k>=0)return new float[]{k+(i==0?0:i==1?.5f:1.5f),i};}return null;}
  static boolean near(String a,String b){int n=a.length(),m=b.length();if(Math.abs(n-m)>1||a.equals(b))return false;int i=0;while(i<n&&i<m&&a.charAt(i)==b.charAt(i))i++;
    if(n==m){if(a.substring(i+1).equals(b.substring(i+1)))return true;return i+1<n&&a.charAt(i)==b.charAt(i+1)&&a.charAt(i+1)==b.charAt(i)&&a.substring(i+2).equals(b.substring(i+2));}
    return n<m?a.substring(i).equals(b.substring(i+1)):a.substring(i+1).equals(b.substring(i));}
}
