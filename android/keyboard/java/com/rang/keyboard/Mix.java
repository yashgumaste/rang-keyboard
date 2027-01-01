package com.rang.keyboard;
import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;
/** Words that are mixed up, such as "me" and "my", and how often each stands between two others in books. The file is described in prototype-src/mix.py. */
final class Mix {
  private static final class Side{char[] w;byte[] q;/** The score of a neighbour, or 0 when it is rare there. */float of(Integer i){if(i==null)return 0;int k=Arrays.binarySearch(w,(char)(int)i);return k<0?0:(q[k]&255)/25f;}}
  private static final class Word{String s;float all;Side before,after;}
  private static final class Pair{Word to;float ask,offer;}
  private static final float NONE=62/25f;
  private final Map<String,Word> words=new HashMap<>();private final Map<String,List<Pair>> pairs=new HashMap<>();
  void load(InputStream in)throws IOException{try(DataInputStream d=new DataInputStream(new BufferedInputStream(in,1<<16))){Word[] w=new Word[d.readInt()];ByteArrayOutputStream b=new ByteArrayOutputStream(16);for(int i=0;i<w.length;i++){b.reset();int c;while((c=d.readUnsignedByte())!='\n')b.write(c);Word x=w[i]=new Word();x.s=new String(b.toByteArray(),StandardCharsets.UTF_8);x.all=d.readFloat();x.before=side(d);x.after=side(d);words.put(x.s,x);}
      for(int n=d.readInt();n>0;n--){Word a=w[d.readUnsignedShort()];Pair p=new Pair();p.to=w[d.readUnsignedShort()];p.ask=d.readUnsignedShort()/100f;p.offer=d.readUnsignedShort()/100f;pairs.computeIfAbsent(a.s,k->new ArrayList<>(2)).add(p);}}}
  private static Side side(DataInputStream d)throws IOException{Side s=new Side();int n=d.readUnsignedShort();byte[] b=new byte[n*2];d.readFully(b);s.w=new char[n];for(int i=0;i<n;i++)s.w[i]=(char)((b[2*i]&255)<<8|b[2*i+1]&255);s.q=new byte[n];d.readFully(s.q);return s;}
  /** NaN when the word is hardly ever there. */
  private static float score(Word w,boolean a,Integer l,boolean b,Integer r,boolean must){float t=0;if(a){float v=w.before.of(l);if(v==0&&must)return Float.NaN;t+=v==0?NONE:v;}if(b){float v=w.after.of(r);if(v==0&&must)return Float.NaN;t+=v==0?NONE:v;}return a&&b?t-w.all:t;}
  /** What was meant instead of w, between before and after, which are null at the edge of a sentence. sure[0] says whether to offer it, or only to ask. */
  String meant(Sense s,String before,String w,String after,boolean[] sure){List<Pair> l=pairs.get(w);if(l==null||before==null&&after==null)return null;Integer a=before==null?null:s.number(before),b=after==null?null:s.number(after);float me=score(words.get(w),before!=null,a,after!=null,b,false),top=0;String o=null;for(Pair p:l){float v=score(p.to,before!=null,a,after!=null,b,true)-me;if(v>p.ask&&v>top){top=v;o=p.to.s;sure[0]=v>p.offer;}}return o;}
}
