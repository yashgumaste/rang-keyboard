package com.rang.keyboard;
import java.io.*;import java.util.*;
/** Swipes words with a shaky, corner-cutting pretend finger on the real key layout and counts how many come back right. */
public class GlideTest {
  static final float TALL=1.5f;
  /** loose: how far each letter is missed, in key widths. round: how much corners are cut. */
  static float[][] swipe(float[][] mid,String w,Random r,float loose,int round){List<float[]> k=new ArrayList<>();int last=-1;float ox=(float)r.nextGaussian()*.1f,oy=(float)r.nextGaussian()*.1f;
    for(char c:w.toCharArray()){int l=c-'a';if(l<0||l>25||l==last)continue;last=l;k.add(new float[]{mid[l][0]+ox+loose*(float)r.nextGaussian(),mid[l][1]*TALL+oy+loose*(float)r.nextGaussian()});}
    List<float[]> p=new ArrayList<>();for(int i=1;i<k.size();i++){float[] a=k.get(i-1),b=k.get(i);double d=Math.hypot(a[0]-b[0],a[1]-b[1]);int n=Math.max(2,(int)(d/.22));for(int j=0;j<n;j++){double t=(double)j/n;t=t*t*(3-2*t);p.add(new float[]{(float)(a[0]+t*(b[0]-a[0])),(float)(a[1]+t*(b[1]-a[1]))});}}p.add(k.get(k.size()-1));
    for(int q=0;q<round;q++){List<float[]> o=new ArrayList<>();for(int i=0;i<p.size();i++){float[] a=p.get(Math.max(0,i-1)),b=p.get(i),c=p.get(Math.min(p.size()-1,i+1));o.add(i==0||i==p.size()-1?b:new float[]{(a[0]+2*b[0]+c[0])/4,(a[1]+2*b[1]+c[1])/4});}p=o;}
    float[][] o=new float[2][p.size()];for(int i=0;i<p.size();i++){o[0][i]=p.get(i)[0]+.02f*(float)r.nextGaussian();o[1][i]=(p.get(i)[1]+.02f*(float)r.nextGaussian())/TALL;}return o;}
  /** {right first time, right within the first three} */
  static float[] run(Lang L,List<String> ws,int seed,float loose,int round,boolean say){Random r=new Random(seed);int one=0,three=0;for(String w:ws){float[][] g=swipe(L.mid,w.toLowerCase(),r,loose,round);List<String> o=L.glide(g[0],g[1],g[0].length,TALL);int i=o.indexOf(w);if(i==0)one++;else if(say)System.out.println("  "+w+" -> "+o);if(i>=0&&i<3)three++;}return new float[]{100f*one/ws.size(),100f*three/ws.size()};}
  /** Words picked as often as people use them, leaving out those of one letter. */
  static List<String> sample(String file,int n,int seed)throws IOException{List<String> w=new ArrayList<>();List<Double> up=new ArrayList<>();double t=0;try(BufferedReader b=new BufferedReader(new FileReader(file))){String s;while((s=b.readLine())!=null){String[] x=s.split(" ");if(x[0].startsWith("!")||x[0].replaceAll("(.)\\1+","$1").length()<2)continue;t+=Math.pow(10,Integer.parseInt(x[1])/10.);w.add(x[0]);up.add(t);}}
    Random r=new Random(seed);List<String> o=new ArrayList<>();for(int i=0;i<n;i++){int k=Collections.binarySearch(up,r.nextDouble()*t);o.add(w.get(Math.min(w.size()-1,k<0?-k-1:k)));}return o;}
  static Lang lang(String a)throws IOException{Lang L=new Lang();L.load(new FileInputStream(a+"/words.txt"),new FileInputStream(a+"/indian.txt"),new FileInputStream(a+"/next.txt"));Engine.Pad p=Engine.pad(10,3,Engine.PAGES[0],.7f,true,null,null);for(Engine.Site s:p.s){int l=Engine.li(s.k);if(l>=0)L.mid[l]=new float[]{s.x,s.y};}return L;}
  public static void main(String[] a)throws Exception{Lang L=lang(a[0]);
    if(a.length>1){tune(L,a[0]);return;}
    boolean bad=false;for(String w:"hello thanks tomorrow message where because good morning please office meeting nahi kaise mumbai".split(" ")){float[][] g=swipe(L.mid,w,new Random(1),0.08f,2);String o=L.glide(g[0],g[1],g[0].length,TALL).get(0);if(!o.equalsIgnoreCase(w)){bad=true;System.out.println("FAIL careful swipe of "+w+" gave "+o);}}
    float[][] tap={{3,3.1f},{.5f,.5f}};if(!L.glide(tap[0],tap[1],2,TALL).isEmpty()){bad=true;System.out.println("FAIL a tap became a word");}
    List<String> ws=sample(a[0]+"/words.txt",2000,77);long t=System.nanoTime();float[] x=run(L,ws,3,.22f,3,false);double ms=(System.nanoTime()-t)/1e6/ws.size();float[] y=run(L,ws,4,.32f,5,false);
    System.out.printf("simulated swipes: %.1f%% right, %.1f%% in the first three; sloppy: %.1f%%, %.1f%%; %.1f ms each%n",x[0],x[1],y[0],y[1],ms);if(x[0]<88||y[0]<75){bad=true;System.out.println("FAIL swipes");}
    System.out.println(bad?"swipe checks failed":"swipe checks passed");System.exit(bad?1:0);}
  static void tune(Lang L,String a)throws IOException{List<String> ws=sample(a+"/words.txt",700,5);float[] v={Glide.LETTER,Glide.ENDS,Glide.PATH,Glide.LENGTH,Glide.COMMON};float best=score(L,ws,v);Random r=new Random(9);long end=System.currentTimeMillis()+50000;
    System.out.println("start "+best);while(System.currentTimeMillis()<end){float[] q=v.clone();for(int i=0;i<5;i++)if(r.nextInt(3)==0)q[i]*=(float)Math.exp(r.nextGaussian()*.4);float s=score(L,ws,q);if(s>best){best=s;v=q;System.out.println(s+" "+Arrays.toString(v));}}}
  static float score(Lang L,List<String> ws,float[] v){Glide.LETTER=v[0];Glide.ENDS=v[1];Glide.PATH=v[2];Glide.LENGTH=v[3];Glide.COMMON=v[4];float[] x=run(L,ws,1,.22f,3,false),y=run(L,ws,2,.32f,5,false);return x[0]+y[0]+.3f*(x[1]+y[1]);}
}
