package com.rang.keyboard;
import java.util.*;
/** Works out which word a swipe across the letters meant. No Android classes, so it can be tested on a desktop. */
final class Glide {
  /** Points the swipe and each word's ideal path are cut into. */
  private static final int N=36;
  /** Costs, tuned with GlideTest: how far each letter may be missed, how far the whole path may stray, and how much common words are favoured. */
  static float LETTER=2f,ENDS=4.2f,PATH=9f,LENGTH=.9f,COMMON=.1f;
  private static final class Hit{String s;float c;}
  private final float[][] mid;private final float tall;private final float[] gx=new float[N],gy=new float[N],wx=new float[N],wy=new float[N];private final float len;private final boolean ok;
  private final List<Hit> best=new ArrayList<>();private final int keep;private float cut=Float.MAX_VALUE;
  private final float[] kx=new float[32],ky=new float[32],a=new float[N],b=new float[N];

  /** xs and ys are in key widths and row heights, like mid. tall is a row's height divided by a key's width. */
  Glide(float[] xs,float[] ys,int n,float[][] mid,float tall,int keep){this.mid=mid;this.tall=tall;this.keep=keep;float[] y=new float[Math.max(1,n)];for(int i=0;i<n;i++)y[i]=ys[i]*tall;len=n<2?0:even(xs,y,n,gx,gy);ok=len>.3f;}
  /** Cuts a line into N points the same distance apart, and returns its length. */
  private static float even(float[] x,float[] y,int n,float[] ox,float[] oy){float all=0;for(int i=1;i<n;i++)all+=(float)Math.hypot(x[i]-x[i-1],y[i]-y[i-1]);float step=all/(N-1),done=0;int k=1;
    for(int i=0;i<N;i++){float want=i*step;while(k<n-1){float s=(float)Math.hypot(x[k]-x[k-1],y[k]-y[k-1]);if(done+s>=want)break;done+=s;k++;}float s=(float)Math.hypot(x[k]-x[k-1],y[k]-y[k-1]),t=s==0?0:Math.min(1,(want-done)/s);ox[i]=x[k-1]+t*(x[k]-x[k-1]);oy[i]=y[k-1]+t*(y[k]-y[k-1]);}return all;}
  private float sq(int i,int k){float dx=gx[i]-kx[k],dy=gy[i]-ky[k];return dx*dx+dy*dy;}

  /** s is in small letters. z is how common it is, as in words.txt. show is what gets typed. */
  void add(String s,String show,int z){if(!ok||s.length()<2||s.length()>30)return;int n=0,last=-1;
    for(int i=0;i<s.length();i++){int l=s.charAt(i)-'a';if(l<0||l>25){if(s.charAt(i)=='\'')continue;return;}if(l==last)continue;if(mid[l]==null)return;kx[n]=mid[l][0];ky[n]=mid[l][1]*tall;n++;last=l;if(n==1&&sq(0,0)>2.6f)return;}
    if(n<2)return;float e0=sq(0,0),e1=sq(N-1,n-1);if(e1>2.6f)return;float c=(80-z)*COMMON+ENDS*(e0+e1);if(c>=cut)return;
    float w=even(kx,ky,n,wx,wy),d=(float)Math.log(w/len);c+=LENGTH*d*d*10;if(c>=cut)return;
    float p=0;for(int i=0;i<N;i++){float dx=gx[i]-wx[i],dy=gy[i]-wy[i];p+=dx*dx+dy*dy;}c+=PATH*p/N;if(c>=cut)return;
    // Every letter in between has to be passed, in order.
    if(n>2){Arrays.fill(a,0);for(int k=1;k<n-1;k++){float low=Float.MAX_VALUE;for(int i=0;i<N;i++){low=Math.min(low,a[i]+Math.min(6,sq(i,k)));b[i]=low;}System.arraycopy(b,0,a,0,N);}c+=LETTER*a[N-1];if(c>=cut)return;}
    for(Iterator<Hit> i=best.iterator();i.hasNext();){Hit h=i.next();if(h.s.equals(show)){if(h.c<=c)return;i.remove();}}
    Hit h=new Hit();h.s=show;h.c=c;int i=0;while(i<best.size()&&best.get(i).c<=c)i++;best.add(i,h);if(best.size()>keep)best.remove(keep);if(best.size()==keep)cut=best.get(keep-1).c;}
  List<String> words(){List<String> o=new ArrayList<>();for(Hit h:best)o.add(h.s);return o;}
}
