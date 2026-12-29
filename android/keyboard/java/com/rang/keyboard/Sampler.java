package com.rang.keyboard;
import java.util.*;
/** Pure colour logic, no Android classes, so it can be tested on a desktop. */
public final class Sampler {
  static int q(int c){return (c>>19&31)<<10|(c>>11&31)<<5|(c>>3&31);}
  static float[] hsv(int c){float r=(c>>16&255)/255f,g=(c>>8&255)/255f,b=(c&255)/255f,M=Math.max(r,Math.max(g,b)),m=Math.min(r,Math.min(g,b)),d=M-m,h=d==0?0:M==r?((g-b)/d+6)%6:M==g?(b-r)/d+2:(r-g)/d+4;return new float[]{h*60,M==0?0:d/M,M};}
  static final class Bin{double n;double r,g,b;void add(int c,double w){n+=w;r+=w*(c>>16&255);g+=w*(c>>8&255);b+=w*(c&255);}int rgb(){return 0xff000000|(int)Math.round(r/n)<<16|(int)Math.round(g/n)<<8|(int)Math.round(b/n);}}
  static List<Bin> sorted(Map<Integer,Bin> m){List<Bin> l=new ArrayList<>(m.values());l.sort((a,b)->Double.compare(b.n,a.n));return l;}
  /** Apps that forbid screenshots come out solid black below the status bar. A real black screen still has text on it. */
  static boolean blank(int[] px,int w,float d){for(int i=Math.min(px.length/2,Math.round(64*d)*w);i<px.length;i++)if((px[i]&0xffffff)!=0)return false;return true;}

  /** px: the screen, w wide; top: y where the keyboard starts; d: pixels per dp. Returns {background, accent or 0, send button or 0, more accents...}. */
  public static int[] read(int[] px,int w,int top,float d){
    // Background: the thin strip just above the keyboard plus the screen edges beside the text box.
    Map<Integer,Bin> bg=new HashMap<>();int y1=Math.max(0,top-Math.round(4*d)),yb=Math.max(0,top-Math.round(52*d)),e=Math.max(1,Math.round(5*d));
    for(int y=y1;y<top-Math.round(d);y++)for(int x=0;x<w;x+=2)add(bg,px[y*w+x],1);
    for(int y=yb;y<y1;y++)for(int x=0;x<e;x++){add(bg,px[y*w+x],1);add(bg,px[y*w+w-1-x],1);}
    int back=bg.isEmpty()?0xffffffff:sorted(bg).get(0).rgb();
    // Accent: flat, saturated colour. Photos fail the "same as neighbours" test. Near the text box counts six times.
    // Send button: the same kind of colour, in a solid patch at the right end of the text box.
    Map<Integer,Bin> ac=new HashMap<>(),send=new HashMap<>();int near=top-Math.round(72*d),s=Math.max(1,Math.round(d)),t0=Math.round(28*d);
    for(int y=t0;y<top-s*2;y+=s)for(int x=0;x<w-s*2;x+=s){int c=px[y*w+x];if(!vivid(c,back))continue;
      if(q(c)!=q(px[y*w+x+s])||q(c)!=q(px[(y+s)*w+x]))continue;
      double k=weight(c,back);add(ac,c,(y>near?6:1)*k);if(y>near&&x>w*.78f)add(send,c,1);}
    List<Integer> found=new ArrayList<>();for(Bin b:sorted(ac)){if(found.size()==5||b.n<60)break;fresh(found,b.rgb());}
    // Nothing solid on the screen: take the colour of thin text and line icons, if one colour clearly leads.
    if(found.isEmpty()){int c=thin(px,w,t0,top-s,back);if(c!=0)found.add(c);}
    int sb=0;List<Bin> sl=sorted(send);if(!sl.isEmpty()&&sl.get(0).n*s*s>=110*d*d)sb=sl.get(0).rgb(); // about 10 by 11 dp of one colour
    int[] o=new int[Math.max(3,found.size()+2)];o[0]=back;if(!found.isEmpty())o[1]=found.get(0);o[2]=sb;for(int i=1;i<found.size();i++)o[i+2]=found.get(i);return o;}

  private static void fresh(List<Integer> l,int c){for(int o:l)if(dist(o,c)<70)return;l.add(c);}
  private static boolean vivid(int c,int back){int M=Math.max(c>>16&255,Math.max(c>>8&255,c&255)),m=Math.min(c>>16&255,Math.min(c>>8&255,c&255));return M>=77&&(M-m)>=.38f*M&&dist(c,back)>=90;}
  private static double weight(int c,int back){float[] h=hsv(c);double k=Math.min(1,dist(c,back)/280.0);return h[1]*h[2]*h[2]*k*k;}
  /** Every pixel counts, grouped by hue. The answer is the strongest common shade of the leading hue, because edges of letters are washed out. */
  static int thin(int[] px,int w,int from,int to,int back){double[] hue=new double[24];double all=0;
    for(int y=Math.max(0,from);y<to;y++)for(int x=0;x<w;x++){int c=px[y*w+x];if(vivid(c,back)){double k=weight(c,back);hue[(int)(hsv(c)[0]/15)%24]+=k;all+=k;}}
    int b=0;double best=0;for(int i=0;i<24;i++){double v=hue[i]+hue[(i+1)%24];if(v>best){best=v;b=i;}}if(best<40||best<all*.4)return 0;
    Map<Integer,Bin> m=new HashMap<>();for(int y=Math.max(0,from);y<to;y++)for(int x=0;x<w;x++){int c=px[y*w+x];if(!vivid(c,back))continue;int i=(int)(hsv(c)[0]/15)%24;if(i==b||i==(b+1)%24)add(m,c,weight(c,back));}
    return m.isEmpty()?0:sorted(m).get(0).rgb();}
  static int dist(int a,int b){return Math.abs((a>>16&255)-(b>>16&255))+Math.abs((a>>8&255)-(b>>8&255))+Math.abs((a&255)-(b&255));}
  static void add(Map<Integer,Bin> m,int c,double w){Bin b=m.get(q(c));if(b==null)m.put(q(c),b=new Bin());b.add(c,w);}
}
