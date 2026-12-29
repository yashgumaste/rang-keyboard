package com.rang.reader;
import java.util.*;
/** Pure colour logic, no Android classes, so it can be tested on a desktop. */
public final class Sampler {
  static int q(int c){return (c>>19&31)<<10|(c>>11&31)<<5|(c>>3&31);}
  static float[] hsv(int c){float r=(c>>16&255)/255f,g=(c>>8&255)/255f,b=(c&255)/255f,M=Math.max(r,Math.max(g,b)),m=Math.min(r,Math.min(g,b)),d=M-m,h=d==0?0:M==r?((g-b)/d+6)%6:M==g?(b-r)/d+2:(r-g)/d+4;return new float[]{h*60,M==0?0:d/M,M};}
  static final class Bin{double n;double r,g,b;void add(int c,double w){n+=w;r+=w*(c>>16&255);g+=w*(c>>8&255);b+=w*(c&255);}int rgb(){return 0xff000000|(int)Math.round(r/n)<<16|(int)Math.round(g/n)<<8|(int)Math.round(b/n);}}
  static List<Bin> sorted(Map<Integer,Bin> m){List<Bin> l=new ArrayList<>(m.values());l.sort((a,b)->Double.compare(b.n,a.n));return l;}
  /** px: the screen, w wide; top: y where the keyboard starts; d: pixels per dp. Returns {background, accent or 0, more accents...}. */
  public static int[] read(int[] px,int w,int top,float d){
    // Background: the thin strip just above the keyboard plus the screen edges beside the text box.
    Map<Integer,Bin> bg=new HashMap<>();int y1=Math.max(0,top-Math.round(4*d)),yb=Math.max(0,top-Math.round(52*d)),e=Math.max(1,Math.round(5*d));
    for(int y=y1;y<top-Math.round(d);y++)for(int x=0;x<w;x+=2)add(bg,px[y*w+x],1);
    for(int y=yb;y<y1;y++)for(int x=0;x<e;x++){add(bg,px[y*w+x],1);add(bg,px[y*w+w-1-x],1);}
    int back=bg.isEmpty()?0xffffffff:sorted(bg).get(0).rgb();
    // Accent: flat, saturated colour. Photos fail the "same as neighbours" test. Near the text box counts six times.
    Map<Integer,Bin> ac=new HashMap<>();int near=top-Math.round(72*d),s=Math.max(1,Math.round(d)),t0=Math.round(28*d);float[] hb=hsv(back);
    for(int y=t0;y<top-s*2;y+=s)for(int x=0;x<w-s*2;x+=s){int c=px[y*w+x];float[] h=hsv(c);if(h[1]<.38f||h[2]<.3f)continue;
      if(q(c)!=q(px[y*w+x+s])||q(c)!=q(px[(y+s)*w+x]))continue;
      int far=dist(c,back);if(far<90)continue;double k=Math.min(1,far/280.0);add(ac,c,(y>near?6:1)*h[1]*h[2]*h[2]*k*k);}
    List<Bin> l=sorted(ac);int[] o=new int[6];o[0]=back;int n=1;for(Bin b:l){if(n==6||b.n<60)break;int c=b.rgb();boolean dup=false;for(int i=1;i<n;i++)if(dist(o[i],c)<70)dup=true;if(!dup)o[n++]=c;}
    return Arrays.copyOf(o,Math.max(2,n));
  }
  static int dist(int a,int b){return Math.abs((a>>16&255)-(b>>16&255))+Math.abs((a>>8&255)-(b>>8&255))+Math.abs((a&255)-(b&255));}
  static void add(Map<Integer,Bin> m,int c,double w){Bin b=m.get(q(c));if(b==null)m.put(q(c),b=new Bin());b.add(c,w);}
}
