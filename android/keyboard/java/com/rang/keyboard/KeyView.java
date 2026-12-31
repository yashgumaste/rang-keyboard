package com.rang.keyboard;
import android.content.Context;import android.graphics.*;import android.os.*;import android.view.*;
import com.rang.keyboard.Conf.Sw;
import java.util.*;
final class KeyView extends View {
  /** x and y say where a letter was touched, in key widths and row heights from the top left letter's corner. */
  interface Out{void key(String k,float x,float y);void repeatBack();void digit(String d);/** by: characters to the right. select: take the text on the way with it. */void cursor(int by,boolean select);/** Backspace was swiped: up for everything, left for a word. */void wipe(boolean all);/** The space bar was flicked, -1 left or 1 right. */void flick(int way);void pick();void settings();int[] next();float[][] touch();/** The letter keys have new places. */void laid();boolean swipes();/** Caps was held while typing, and has been let go. */void lowered();/** A swipe across letters, in key widths and row heights. tall is a row in key widths. */void glide(float[] x,float[] y,int n,float tall);}
  static final int LETTERS=0,SYMBOLS=1,MORE=2,PAD=3;
  private static final class K{String k;Path p;float x,y,f;RectF hit;/** Where the sign for holding goes, and what that was worked out for. */float hx,hy,/** The size of that sign, and the middle and size of the letter below it. */hz,ty,tz;String hs;}
  private static final class T{String k;float x0,y0,x,y,/** Where the finger is now. */nx,ny;/** When it came down, and was last seen. */long at,seen;int words;boolean done,glide,may,/** A swipe on backspace has begun. */gest,/** Lifting the finger now deletes everything. */arm,slide,/** The space bar selects text. */sel;/** What holding the key typed. */String held;}
  private static final class Wave{K k;float x,y;long at;}
  final Out out;final float d;Conf cf;Palette pal;int page,shift;/** What shift was before caps was held for typing, or -1. */private int was=-1;String enter=Icon.ENTER;
  /** Incognito, which the space bar says. */boolean priv;
  /** Only the bottom row, with ABC where the emoji key was, while a panel covers the rest. */
  boolean bar;boolean phone;/** The letters are Devanagari. joins: the letter before the cursor can take a vowel sign. */boolean deva,joins;
  private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),line=new Paint(Paint.ANTI_ALIAS_FLAG),tx=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final List<K> keys=new ArrayList<>();private final List<Wave> waves=new ArrayList<>();private Engine.Pad live,base;
  /** Width of the keys and left edge of the keyboard, the gap between the halves when it is split, height of a letter row, and where the letters and the bottom row start. */
  float pw,ox,gap,rh,ly,by;/** The width of a honeycomb cell and how far its points reach past the row, or 0 for other shapes. */private float cw,tip;/** The rows of a honeycomb that touch: where they do, and where the middles of the upper cells are. */private final List<float[]> seams=new ArrayList<>();private final Map<Integer,T> ts=new LinkedHashMap<>();private final Handler h=new Handler(Looper.getMainLooper());
  private static final float NUM=.8f;

  KeyView(Context c,Conf cf,Palette p,Out o){super(c);this.cf=cf;pal=p;out=o;d=getResources().getDisplayMetrics().density;line.setStyle(Paint.Style.STROKE);tx.setTextAlign(Paint.Align.CENTER);font();}
  void font(){tx.setTypeface(Conf.font(getContext()));for(K k:keys)k.hs=null;invalidate();}
  /** The whole width, with the gap. */
  float wide(){return pw+gap;}
  /** The row of most used emojis. */String[] emos=new String[0];
  float rows(){return 4+(cf.on(Sw.NUM)?NUM:0)+(cf.on(Sw.EMOROW)?NUM:0)+(cf.on(Sw.EDITS)?NUM:0);}
  float rowPx(){return Math.min(cf.row*d,getResources().getDisplayMetrics().heightPixels*.52f/rows());}
  int barPx(){return Math.round(rowPx()+4*d);}
  @Override protected void onMeasure(int w,int hh){setMeasuredDimension(MeasureSpec.getSize(w),Math.round(rowPx()*rows()+8*d));}
  @Override protected void onSizeChanged(int w,int hh,int a,int b){build();}

  private String[] letters(){return deva&&(page==LETTERS||page==PAD)?Engine.DEVA:(cf.on(Sw.NUM)?Engine.WITH_ROW:Engine.PAGES)[page==PAD?0:page];}
  void build(){int W=getWidth();if(W==0)return;rh=rowPx();float all=W*cf.width/100f;gap=cf.on(Sw.SPLIT)&&(page!=PAD||bar)?Edits.gap(all/d)*d:0;pw=all-gap;ox=cf.dock==0?0:cf.dock==2?W-all:(W-all)/2;keys.clear();waves.clear();seams.clear();cw=tip=0;float u=pw/10;if(cf.shape==1&&page!=PAD&&!bar){comb();relive();if(page==LETTERS&&!deva)out.laid();return;}
    float nh=rh*NUM+2*d,th=cf.on(Sw.EDITS)?nh:0,eh=th+(cf.on(Sw.EMOROW)?nh:0);ly=eh+(cf.on(Sw.NUM)?nh:0);by=ly+rh*3+2*d;
    if(page==PAD&&!bar)pad();else{if(!bar){if(th>0)for(int i=0;i<6;i++)rect(Edits.ROW[i],i*pw/6,0,(i+1)*pw/6,th,.3f);if(eh>th)for(int i=0;i<emos.length;i++)rect("emo"+i,i*u,th,(i+1)*u,eh,0);if(ly>eh)for(int i=0;i<10;i++)rect(""+"1234567890".charAt(i),i*u,eh,(i+1)*u,ly,.15f);letterKeys();}bottom();}
    relive();if(page==LETTERS&&!deva&&base!=null)out.laid();}
  /** Every key is a hexagon, or a few joined together, and all the rows lock into each other. */
  private void comb(){String[] l=letters();int n=l[0].length();boolean num=cf.on(Sw.NUM),emo=cf.on(Sw.EMOROW),ed=cf.on(Sw.EDITS);cw=pw/(n+.5f);rh=(rowPx()*rows()+6*d)/(rows()+Engine.POINT);tip=rh*Engine.POINT/2;float nh=rh*NUM,y=d;
    if(ed){for(int i=0;i<6;i++)rect(Edits.ROW[i],i*pw/6,0,(i+1)*pw/6,nh,.3f);y=nh;}y+=tip;
    if(emo){float c=num?.5f:0;for(int i=0;i<emos.length;i++)cells("emo"+i,c+i,c+i+1,y,y+nh,0);y+=nh;seams.add(new float[]{y,c+.5f});}
    if(num){float c=(n-10+1)/2;for(int i=0;i<10;i++)cells(""+"1234567890".charAt(i),c+i,c+i+1,y,y+nh,.15f);y+=nh;seams.add(new float[]{y,.5f});}
    ly=y;by=y+rh*3;seams.add(new float[]{by,0});base=Engine.comb(pw,rh*3,l,cf.z,null,null);
    for(Engine.Site s:base.s)if(!s.more){int r=(int)(s.y/rh);K k=cell(s.k,s.c0,s.c1,r==1?.5f:0,ly+r*rh,ly+(r+1)*rh,s.right?0:99,s.k.equals("shift")&&l[1].length()<n&&s.c1<2,false);k.f=!Engine.sized(s.k)?.3f:Engine.norm(s.k);}
    String[] b=bottomKeys();float x=0;for(int i=0;i<b.length;i++){float w=b[i].equals("page")?2:b[i].equals("space")?n-b.length:b[i].equals("enter")?1.5f:1;cells(b[i],x,x+w,by,by+rh,.35f);x+=w;}}
  private void cells(String n,float c0,float c1,float t,float b,float f){float mid=c0>Math.floor(c0)?0:.5f;K k=cell(n,c0,c1,mid,t,b,(int)(pw/cw/2)+.5f-mid,false,t==by);k.f=f;RectF r=new RectF();k.p.computeBounds(r,true);k.hit=new RectF(r.left,seams.isEmpty()?t-tip:t,r.right,b);}
  private K cell(String n,float c0,float c1,float mid,float t,float b,float seam,boolean evenT,boolean evenB){K k=new K();k.k=n;List<float[]> q=Engine.hexes(c0,c1,mid,cw,t,b,tip,seam,gap,evenT,evenB);k.p=Engine.soft(Engine.inset(q,1.4f*d),5*d);RectF r=new RectF();k.p.computeBounds(r,true);k.x=r.centerX();k.y=(t+b)/2;keys.add(k);return k;}
  private void letterKeys(){boolean vary=cf.vary();float H=rh*3;Engine.Pad z=Engine.pad(pw,H,letters(),cf.z,vary,null,null);base=z;
    for(int i=0;i<z.s.size();i++){Engine.Site s=z.s.get(i);boolean fn=s.k.equals("shift")||s.k.equals("back");K k=new K();k.k=s.k;k.x=s.x;k.y=s.y+ly;k.f=!Engine.sized(s.k)?.3f:Engine.norm(s.k);
      if(cf.shape==0)k.p=Engine.soft(Engine.cell(z,s,2.6f*d,1.32f),13*d);
      else if(cf.shape==2){float r=fn?Math.min(s.hw*.82f,rh*.4f):Math.min(s.hw*1.1f,rh*.47f)*(!Engine.sized(s.k)?.9f:.8f+.2f*k.f)-d;k.p=new Path();k.p.addCircle(s.x,s.y,r,Path.Direction.CW);}
      else{k.p=new Path();float w=s.hw-2.6f*d,t=rh/2-4*d;k.p.addRoundRect(s.x-w,s.y-t,s.x+w,s.y+t,9*d,9*d,Path.Direction.CW);}
      float g=s.right?gap:0;k.p.offset(g,ly);k.x+=g;keys.add(k);}}
  /** On a split keyboard, a key across the middle, such as space, covers the gap too. */
  private void rect(String n,float l,float t,float r,float b,float f){if(l>=pw/2-1)l+=gap;if(r>pw/2+1)r+=gap;K k=new K();k.k=n;k.hit=new RectF(l,t,r,b);k.x=(l+r)/2;k.y=(t+b)/2;k.f=f;float gx=2.6f*d,gy=Math.min(4*d,(b-t)*.09f),h=(b-t)/2-gy,w=(r-l)/2-gx;
    float c=cf.shape==3?9*d:cf.shape==1?7*d:cf.shape==2?h:Math.min(h,18*d);c=Math.min(c,Math.min(w,h));k.p=new Path();k.p.addRoundRect(l+gx,t+gy,r-gx,b-gy,c,c,Path.Direction.CW);keys.add(k);}
  private String[] bottomKeys(){if(page!=LETTERS)return new String[]{"page","pad",",","space",".","enter"};List<String> l=new ArrayList<>();l.add("page");if(cf.on(Sw.EMOJI))l.add("emoji");if(cf.on(Sw.DEVA))l.add("lang");Collections.addAll(l,",","space",".","enter");return l.toArray(new String[0]);}
  private void bottom(){String[] n;float[] w;
    if(bar){n=new String[]{"page","abc","space","back"};w=new float[]{1.4f,1,6.1f,1.5f};}
    else if(page!=LETTERS){n=bottomKeys();w=new float[]{1.4f,1,1,4.1f,1,1.5f};}
    else{n=bottomKeys();w=new float[n.length];for(int i=0;i<w.length;i++)w[i]=n[i].equals("page")?1.4f:n[i].equals("enter")?1.5f:n[i].equals("space")?10.1f-w.length:1;}
    float x=0,u=pw/10,b=by+rh;for(int i=0;i<n.length;i++){rect(n[i],x,by,x+w[i]*u,b,.35f);K k=keys.get(keys.size()-1);if(cf.shape==0||cf.shape==2){RectF q=new RectF(k.hit.left+2.6f*d,by+4*d,k.hit.right-2.6f*d,b-4*d);float r=Math.min(q.width(),q.height())/2;k.p=new Path();k.p.addRoundRect(q,r,r,Path.Direction.CW);}x+=w[i]*u;}}
  /** The number pad: signs on the left, digits in the middle, like the one people know from Gboard. */
  private void pad(){float u=pw/10,a=1.7f*u,c=2.2f*u,r=by/3,x=a+3*c;String s=phone?"+*#-":"+-*/";
    for(int i=0;i<4;i++)rect(""+s.charAt(i),0,by*i/4,a,by*(i+1)/4,0);
    for(int i=0;i<9;i++)rect(""+(i+1),a+i%3*c,i/3*r,a+(i%3+1)*c,(i/3+1)*r,.8f);
    rect("%",x,0,pw,r,0);rect("space",x,r,pw,2*r,0);rect("back",x,2*r,pw,3*r,.3f);
    float b=by+rh;rect("page",0,by,a,b,.3f);rect(",",a,by,a+c/2,b,0);rect("sym",a+c/2,by,a+c,b,0);rect("0",a+c,by,a+2*c,b,.8f);rect(phone?"(":"=",a+2*c,by,a+2.5f*c,b,0);rect(phone?")":".",a+2.5f*c,by,x,b,0);rect("enter",x,by,pw,b,.3f);}
  /** Rebuilds the touch zones, which shift with the letters likely to come next and with where you usually touch. */
  void relive(){if(getWidth()==0)return;int[] nx=page==LETTERS?out.next():null;float[][] to=page==LETTERS?out.touch():null;live=tip>0?Engine.comb(pw,rh*3,letters(),cf.z,nx,to):Engine.pad(pw,rh*3,letters(),cf.z,cf.vary(),nx,to);invalidate();}
  /** The middle of every letter, in key widths and row heights. */
  float[][] middles(){float[][] o=new float[26][];if(base!=null&&page==LETTERS)for(Engine.Site s:base.s){int l=Engine.li(s.k);if(l>=0)o[l]=new float[]{s.x/(pw/10),s.y/rh};}return o;}

  private boolean fn(String k){switch(k){case"shift":case"back":case"page":case"emoji":case"abc":case"pad":case"sym":case"lang":case"edUndo":case"edRedo":case"edAll":case"edCut":case"edCopy":case"edPaste":return true;case",":case".":return page==LETTERS;}return false;}
  /** The finger that is holding caps, so that letters tapped with another finger come out as capitals. */
  private Integer holder(){if(page==LETTERS&&!bar&&cf.on(Sw.HOLDCAPS))for(Map.Entry<Integer,T> e:ts.entrySet())if(e.getValue().k.equals("shift"))return e.getKey();return null;}
  private boolean up(){return shift>0||holder()!=null;}
  /** Once every finger is off, caps goes back: on if it was locked, otherwise off. A letter that is still down when caps is let go stays a capital. */
  private void lower(){if(was<0||!ts.isEmpty())return;shift=was==2?2:0;was=-1;out.lowered();}
  String label(String k){if(k.startsWith("emo")&&k.length()==4)return emos[k.charAt(3)-'0'];if(deva&&page==LETTERS&&!bar){if(up()){int n="1234567890".indexOf(k);return n>=0&&k.length()==1?""+"१२३४५६७८९०".charAt(n):k.equals(".")?"।":Engine.up(k);}return joins?k:Engine.full(k);}return up()&&page==LETTERS&&k.length()==1?k.toUpperCase(Locale.ENGLISH):k;}
  /** What holding a key types, or null. */
  private String second(String k){if(page!=LETTERS||bar||k.length()!=1)return null;if(deva)return !up()&&(Engine.di(k)>=0||k.equals("."))?k.equals(".")?"।":Engine.up(k):null;
    int q="qwertyuiop".indexOf(k);return q>=0&&!cf.on(Sw.NUM)&&cf.on(Sw.HOLD)?""+"1234567890".charAt(q):cf.on(Sw.SYMS)?Engine.sign(k):null;}
  private void text(Canvas c,String s,float x,float y,float size,int col){tx.setTextSize(size);tx.setColor(col);c.drawText(s,x,y-(tx.ascent()+tx.descent())/2,tx);}

  @Override protected void onDraw(Canvas c){if(live==null)return;c.save();c.translate(ox,0);float fs=Math.min(25*d,Math.min(pw/10*.6f,rh*.46f));long now=SystemClock.uptimeMillis();
    for(K k:keys){boolean up=k.k.equals("shift")&&up()&&page==LETTERS,en=k.k.equals("enter");int col=en?pal.send:up?pal.ac:fn(k.k)?pal.fn:pal.key(k.f);boolean dn=false;for(T t:ts.values())if(t.k.equals(k.k))dn=true;int ink=en||up?pal.over(col):pal.text;if(dn)col=Palette.mix(col,pal.ink,cf.on(Sw.RIPPLE)?.1f:.22f);
      fill.setColor(col);c.drawPath(k.p,fill);boolean soft=pal.st==Palette.EDGED;if(soft||pal.st==Palette.LINE&&!up&&!en){line.setColor(pal.edge);line.setStrokeWidth(soft?1.2f*d:(1.2f+1.1f*k.f)*d);line.setPathEffect(null);c.drawPath(k.p,line);}
      wave(c,k,now);face(c,k,ink,col,fs);}
    if(cf.on(Sw.ZONES)&&!bar&&page!=PAD)zones(c);
    if(cf.on(Sw.POPS))for(T t:ts.values())if(t.k.length()==1&&(!t.done||t.held!=null)&&page!=PAD)for(K k:keys)if(k.k.equals(t.k)){pop(c,k,t.held!=null?t.held:label(k.k));break;}
    for(T t:ts.values())if(t.arm)sure(c,key("back"));
    for(T t:ts.values())if(t.glide&&cf.on(Sw.TRAIL)){trail(c,now);postInvalidateOnAnimation();}
    c.restore();if(!waves.isEmpty())postInvalidateOnAnimation();}
  private void face(Canvas c,K k,int t,int col,float fs){float is=24*d;switch(k.k){
      case"shift":if(page==LETTERS){Icon.draw(c,Icon.SHIFT,k.x,k.y,is*.92f,t,up());if(shift==2&&(was<0||was==2)){fill.setColor(t);c.drawRoundRect(k.x-6*d,k.y+12*d,k.x+6*d,k.y+14*d,d,d,fill);}}else text(c,page==SYMBOLS?"=\\<":"?123",k.x,k.y,14*d,t);break;
      case"back":Icon.draw(c,Icon.BACK,k.x,k.y,is*.92f,t,false);break;case"enter":Icon.draw(c,enter,k.x,k.y,is,t,false);break;case"emoji":Icon.draw(c,Icon.SMILE,k.x,k.y,is*.95f,t,false);break;
      case"edUndo":Icon.draw(c,Icon.UNDO,k.x,k.y,is*.85f,t,false);break;case"edRedo":Icon.draw(c,Icon.REDO,k.x,k.y,is*.85f,t,false);break;case"edAll":Icon.draw(c,Icon.ALL,k.x,k.y,is*.85f,t,false);break;
      case"edCut":Icon.draw(c,Icon.CUT,k.x,k.y,is*.85f,t,false);break;case"edCopy":Icon.draw(c,Icon.COPY,k.x,k.y,is*.85f,t,false);break;case"edPaste":Icon.draw(c,Icon.PASTE,k.x,k.y,is*.85f,t,false);break;
      case"lang":text(c,deva?"abc":"अ",k.x,k.y,deva?14*d:18*d,t);break;
      case"abc":text(c,"ABC",k.x,k.y,13*d,t);break;case"sym":text(c,"!?#",k.x,k.y,14*d,t);break;case"pad":text(c,"12",k.x,k.y-6.5f*d,12*d,t);text(c,"34",k.x,k.y+6.5f*d,12*d,t);break;
      case"page":text(c,page==LETTERS||bar?"?123":deva?"कखग":"ABC",k.x,k.y,14.5f*d,t);break;
      case"space":if(page==PAD&&!bar)Icon.draw(c,Icon.SPACE,k.x,k.y,is,t,false);else text(c,priv?"incognito":"rang",k.x,k.y,14*d,Palette.mix(t,col,.3f));break;
      case",":if(page==LETTERS){Icon.gear(c,k.x,k.y-11*d,11*d,Palette.mix(t,col,.25f),col);text(c,",",k.x,k.y+4*d,fs,t);break;}
      default:boolean v=cf.vary()&&Engine.sized(k.k),small=page!=PAD&&k.hit!=null&&k.hit.bottom<=ly;if(k.k.startsWith("emo")&&k.k.length()==4){text(c,emos[k.k.charAt(3)-'0'],k.x,k.y,Math.min(21*d,rh*NUM*.5f),0xff000000);break;}boolean dv=deva&&page==LETTERS&&v;float y=k.y+(dv?3.5f*d:0),ls=dv?fs*(.76f+.14f*k.f):page==PAD&&Character.isDigit(k.k.charAt(0))?fs*1.05f:small?fs*.82f:page==PAD?fs*.85f:fs*(v?.86f+.2f*k.f:1);
        String s=small?null:second(k.k);if(s!=null&&s.equals(label(k.k)))s=null;if(s!=null){float hs=(deva?12:10.5f)*d*Math.max(.75f,Math.min(1,rh/(50*d)));place(k,s,hs,ls,y);y=k.ty;ls=k.tz;text(c,s,k.hx,k.hy,k.hz,Palette.mix(t,col,.3f));}
        text(c,label(k.k),k.x,y,ls,t);}}
  /** The box the ink of s fills when text() draws it at 0, 0. */
  private RectF ink(String s,float size){Rect r=new Rect();tx.setTextSize(size);tx.getTextBounds(s,0,s.length(),r);RectF b=new RectF(r);float m=(tx.ascent()+tx.descent())/2,w=tx.measureText(s)/2;b.offset(-w,-m);return b;}
  /** Finds the spot for the sign s that is nearest the top right, inside the outline the key really has and clear of its letter. A bubble has no corner to spare, so there the sign sits above its letter and both are sized to the bubble. */
  private void place(K k,String s,float size,float ls,float y){String l=deva?label(k.k):k.k.toUpperCase(Locale.ENGLISH);if((s+l).equals(k.hs))return;k.hs=s+l;k.hz=size;k.ty=y;k.tz=ls;RectF o=new RectF();k.p.computeBounds(o,true);
    if(cf.shape==2&&k.hit==null){float r=o.height()/2;k.hx=k.x;k.hz=Math.min(size,r*.62f);k.hy=k.y-r*.56f;k.ty=k.y+r*(deva?.3f:.24f);k.tz=Math.min(ls,r*(deva?1:1.15f));return;}
    float[] q=k.p.approximate(.3f*d);int n=q.length/3,m=0;
    // Keys bulge outwards everywhere, so a box is inside when it is on the inner side of every edge. Each edge is a direction pointing in, and where it lies.
    float[] ex=new float[n],ey=new float[n],ec=new float[n];float mx=o.centerX(),my=o.centerY();
    for(int i=0;i<n;i++){int j=(i+1)%n;float x0=q[i*3+1],y0=q[i*3+2],nx=y0-q[j*3+2],ny=q[j*3+1]-x0,g=(float)Math.hypot(nx,ny);if(g<.01f)continue;nx/=g;ny/=g;if(nx*(mx-x0)+ny*(my-y0)<0){nx=-nx;ny=-ny;}ex[m]=nx;ey[m]=ny;ec[m++]=nx*x0+ny*y0;}
    // Short rows can lack the height for both. Then the letter goes down and both shrink, step by step, until they fit.
    float most=Float.MAX_VALUE;for(int t=0;t<=6&&most>1.5f*d;t++){float fit=1-.04f*t;RectF a=ink(l,ls*fit),b=ink(s,size*fit);a.offset(k.x,y+t*d);
      float[] eb=new float[m];float low=2*d;for(int i=0;i<m;i++){eb[i]=ec[i]-reach(b,ex[i],ey[i]);low=Math.min(low,reach(a,ex[i],ey[i])-ec[i]);}
      float sc=size/((deva?12:10.5f)*d),px=Math.min(k.x+rh*.18f,o.right-8*d*sc),py=o.top+12*d*sc,best=Float.MAX_VALUE,bu=px,bv=py,miss=0;
      for(float v=o.top;v<o.bottom;v+=d)for(float u=o.left;u<o.right;u+=d){float in=Float.MAX_VALUE;for(int i=0;i<m;i++)in=Math.min(in,ex[i]*u+ey[i]*v-eb[i]);
        float dx=Math.max(0,Math.max(a.left-u-b.right,u+b.left-a.right)),dy=Math.max(0,Math.max(a.top-v-b.bottom,v+b.top-a.bottom)),off=Math.max(0,4*d-in)+Math.max(0,2*d-(float)Math.hypot(dx,dy));
        // Up and down counts double, to keep the signs of a row level.
        float cost=(float)Math.hypot(u-px,2*(v-py))+12*off;if(cost<best){best=cost;bu=u;bv=v;miss=off;}}
      if(t>0)miss+=2*d-low;if(miss<most){most=miss;k.hx=bu;k.hy=bv;k.hz=size*fit;k.ty=y+t*d;k.tz=ls*fit;}}}
  /** How far the box reaches towards an edge, measured along the direction that points away from it. */
  private static float reach(RectF b,float x,float y){return Math.min(x*b.left,x*b.right)+Math.min(y*b.top,y*b.bottom);}
  /** A press spreads out from the finger and fades. */
  private void wave(Canvas c,K k,long now){for(Iterator<Wave> i=waves.iterator();i.hasNext();){Wave w=i.next();if(w.k!=k)continue;float t=(now-w.at)/380f;if(t>=1){i.remove();continue;}RectF b=new RectF();k.p.computeBounds(b,true);float far=(float)Math.hypot(Math.max(w.x-b.left,b.right-w.x),Math.max(w.y-b.top,b.bottom-w.y)),g=1-(1-t)*(1-t);
      c.save();c.clipPath(k.p);fill.setColor(pal.ink);fill.setAlpha(Math.round(70*(1-t)));c.drawCircle(w.x,w.y,far*(.2f+.8f*g),fill);fill.setAlpha(255);c.restore();}}
  /* ---- swiping ---- */
  private float[] gx=new float[256],gy=new float[256];private long[] gt=new long[256];private int gn;
  private void trace(float x,float y,long at){if(gn>0&&Math.hypot(x-gx[gn-1],y-gy[gn-1])<2*d)return;if(gn==gx.length){if(gn>=8192)return;gx=Arrays.copyOf(gx,gn*2);gy=Arrays.copyOf(gy,gn*2);gt=Arrays.copyOf(gt,gn*2);}gx[gn]=x;gy[gn]=y;gt[gn++]=at;}
  /** The line behind the finger, thinner and fainter where it is older. */
  private void trail(Canvas c,long now){line.setPathEffect(null);line.setStrokeCap(Paint.Cap.ROUND);line.setColor(pal.st==Palette.FULL?pal.ink:pal.ac);for(int i=1;i<gn;i++){float f=Math.max(.12f,1-(now-gt[i])/900f);line.setStrokeWidth((2+5*f)*d);line.setAlpha(Math.round(215*f));c.drawLine(gx[i-1]-ox,gy[i-1],gx[i]-ox,gy[i],line);}line.setAlpha(255);line.setStrokeCap(Paint.Cap.BUTT);}
  private void glided(){float[] x=new float[gn],y=new float[gn];for(int i=0;i<gn;i++){x[i]=Engine.shut(base,gx[i]-ox,gy[i]-ly,gap)/(pw/10);y[i]=(gy[i]-ly)/rh;}out.glide(x,y,gn,rh/(pw/10));}
  private void zones(Canvas c){c.save();c.translate(0,ly);line.setColor(pal.ink);line.setStrokeWidth(1.2f*d);line.setPathEffect(new DashPathEffect(new float[]{4*d,3*d},0));int[] n=page==LETTERS?out.next():null;
    for(Engine.Site s:live.s){List<float[]> q=Engine.cell(live,s,.4f*d,9);if(q.size()<3)continue;Path p=Engine.soft(q,d);if(s.right)p.offset(gap,0);int l=Engine.li(s.k);if(n!=null&&l>=0){fill.setColor(pal.ac);fill.setAlpha(10+n[l]*14);c.drawPath(p,fill);fill.setAlpha(255);}c.drawPath(p,line);}c.restore();}
  private void pop(Canvas c,K k,String s){float x=Math.max(26*d,Math.min(wide()-26*d,k.x)),b=Math.max(k.y-22*d,12*d),tp=Math.max(b-64*d,-40*d);fill.setColor(pal.ac);
    c.drawPath(Engine.soft(Arrays.asList(new float[]{x-24*d,tp},new float[]{x+24*d,tp},new float[]{x+24*d,b-12*d},new float[]{x,b},new float[]{x-24*d,b-12*d}),14*d),fill);text(c,s,x,(tp+b-10*d)/2,29*d,pal.on);}

  /** Says above backspace what lifting the finger will do. */
  private void sure(Canvas c,K k){if(k==null)return;String s="Delete all";tx.setTextSize(15*d);float w=tx.measureText(s)/2+16*d,x=Math.min(wide()-w-4*d,k.x),y=Math.max(k.y-rh*1.3f,20*d);fill.setColor(pal.ac);c.drawRoundRect(x-w,y-20*d,x+w,y+20*d,20*d,20*d,fill);text(c,s,x,y,15*d,pal.on);}

  private String find(float x,float y){x=Math.max(0,Math.min(wide()-1,x-ox));y=Math.max(0,Math.min(getHeight()-1,y));for(float[] s:seams)if(Math.abs(y-s[0])<=tip){float q=(x>wide()/2?x-gap:x)/cw-s[1],at=s[0]+tip*(1-4*Math.abs(q-Math.round(q)));y=y<at?Math.min(y,s[0]-1):Math.max(y,s[0]+1);break;}
    if(!bar&&page!=PAD&&y>=ly&&y<by)return Engine.hit(live,x,Math.min(rh*3-1,y-ly),gap).k;
    K b=null;float m=Float.MAX_VALUE;for(K k:keys){if(k.hit==null)continue;float dx=Math.max(0,Math.max(k.hit.left-x,x-k.hit.right)),dy=Math.max(0,Math.max(k.hit.top-y,y-k.hit.bottom)),q=dx*dx+dy*dy;if(q<m){m=q;b=k;}}return b==null?"space":b.k;}
  private K key(String n){for(K k:keys)if(k.k.equals(n))return k;return null;}
  private final Runnable rep=new Runnable(){public void run(){out.repeatBack();h.postDelayed(this,52);}};private Runnable hold;
  private void stop(){h.removeCallbacks(rep);if(hold!=null)h.removeCallbacks(hold);hold=null;}
  private void end(int id){T t=ts.remove(id);if(t==null)return;if(!t.k.equals("shift"))stop();if(t.glide)glided();else if(t.arm)out.wipe(true);
    else if(!t.done&&t.k.equals("space")&&flicks()&&t.seen-t.at<FLICK&&Math.abs(t.nx-t.x0)>56*d&&Math.abs(t.ny-t.y0)<Math.abs(t.nx-t.x0)*.6f)out.flick(t.nx<t.x0?-1:1);
    else if(!t.done)out.key(t.k,Engine.shut(base==null?live:base,t.x-ox,t.y-ly,gap)/(pw/10),(t.y-ly)/rh);lower();invalidate();}
  /** A quick swipe on the space bar is a flick for this long, in milliseconds. After that it moves the cursor. */
  private static final int FLICK=200;
  private boolean flicks(){return cf.on(Sw.FLICK)&&(page!=PAD||bar);}
  /** Backspace with swipes: the first one deletes when the finger is lifted or stays, because it may still become a swipe. */
  private void back(T t,float x,float y){if(!cf.on(Sw.WIPE)&&!cf.on(Sw.DELWORD)||t.done&&!t.gest)return;float left=t.x0-x,up=t.y0-y;if(!t.gest&&Math.hypot(left,up)>14*d)stop();
    boolean arm=cf.on(Sw.WIPE)&&t.words==0&&up>50*d&&up>Math.abs(left)*1.2f;if(arm!=t.arm){t.arm=arm;if(arm){t.gest=t.done=true;stop();performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);}invalidate();}
    if(!arm&&cf.on(Sw.DELWORD)&&left>Math.abs(up))for(int n=(int)((left-4*d)/(36*d));t.words<n;t.words++){t.gest=t.done=true;stop();out.wipe(false);performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);}}
  /** The space bar moves the cursor, or selects once the finger has gone up. */
  private void space(T t,float x,float y,long now){if(page==PAD&&!bar)return;if(flicks()&&!t.slide){if(now-t.at<FLICK)return;t.x=x;}t.slide=true;
    if(cf.on(Sw.SELECT)&&t.done&&!t.sel&&t.words>0&&t.y0-y>rh*.8f){t.sel=true;t.x=x;performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);}
    int n=(int)((x-t.x)/(11*d));if(n!=0){stop();t.x+=n*11*d;t.done=true;t.words++;out.cursor(n,t.sel);}}
  private void later(T t,int ms,Runnable r){hold=()->{if(!t.done){t.done=true;r.run();invalidate();}};h.postDelayed(hold,ms);}
  void cancel(){stop();ts.clear();if(was>=0){shift=was==2?2:0;was=-1;}waves.clear();invalidate();}
  @Override public boolean onTouchEvent(MotionEvent e){int i=e.getActionIndex(),id=e.getPointerId(i);if(live==null)return true;
    switch(e.getActionMasked()){
      case MotionEvent.ACTION_DOWN:case MotionEvent.ACTION_POINTER_DOWN:{if(bar&&e.getY(i)<by)break;Integer caps=holder();for(Integer o:new ArrayList<>(ts.keySet()))if(!o.equals(caps))end(o);final T t=new T();t.x0=t.x=t.nx=e.getX(i);t.y0=t.y=t.ny=e.getY(i);t.at=t.seen=e.getEventTime();t.k=find(t.x,t.y);
        // Caps held so far types capitals from the first letter on. Until then letting it go is still a tap, and a key that leads elsewhere ends it.
        if(caps!=null&&ts.containsKey(caps)){if(t.k.length()==1&&(deva||Engine.li(t.k)>=0)){if(was<0){was=shift;shift=2;}ts.get(caps).done=true;}else if(t.k.length()>1&&!t.k.equals("space")&&!t.k.equals("back")&&!t.k.equals("enter"))end(caps);}
        t.may=page==LETTERS&&!deva&&!bar&&Engine.li(t.k)>=0&&out.swipes();if(t.may){gn=0;trace(t.x,t.y,e.getEventTime());}ts.put(id,t);
        if(cf.on(Sw.BUZZ))performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        if(cf.on(Sw.RIPPLE)){Wave w=new Wave();w.k=key(t.k);w.x=t.x-ox;w.y=t.y;w.at=SystemClock.uptimeMillis();if(w.k!=null)waves.add(w);}
        if(t.k.equals("back")&&(cf.on(Sw.WIPE)||cf.on(Sw.DELWORD)))later(t,380,()->{out.key("back",0,0);h.postDelayed(rep,52);});
        else if(t.k.equals("back")){t.done=true;out.key("back",0,0);h.postDelayed(rep,380);}
        else if(t.k.equals("space"))later(t,cf.press+250,out::pick);
        else if(t.k.equals(",")&&page==LETTERS)later(t,cf.press+50,()->{performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);out.settings();});
        else{final String s=second(t.k);if(s!=null)later(t,cf.press,()->{t.held=s;if(deva)out.digit(s);else out.key(s,0,0);performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);});}
        invalidate();break;}
      case MotionEvent.ACTION_MOVE:for(int j=0;j<e.getPointerCount();j++){T t=ts.get(e.getPointerId(j));if(t==null)continue;float x=t.nx=e.getX(j),y=t.ny=e.getY(j);
          if(t.k.equals("space"))space(t,x,y,e.getEventTime());
          else if(t.k.equals("back"))back(t,x,y);
          else if(t.may){
            for(int q=0;q<e.getHistorySize();q++)trace(e.getHistoricalX(j,q),e.getHistoricalY(j,q),e.getHistoricalEventTime(q));trace(x,y,e.getEventTime());
            // Far enough to be on another letter, so this is a swipe and not a tap that slipped.
            if(!t.done&&hold!=null&&Math.hypot(x-t.x0,y-t.y0)>pw/10*.3f)stop();
            if(!t.glide&&!t.done&&Math.hypot(x-t.x0,y-t.y0)>pw/10*.75f){stop();t.glide=t.done=true;}if(t.glide)invalidate();}
          else if(!t.done&&page!=PAD&&t.k.length()==1&&y>=ly&&y<by&&Math.abs(x-t.x)>14*d){String k=find(x,y);if(k.length()==1&&!k.equals(t.k)){stop();t.k=k;t.x=x;t.y=y;invalidate();}}}break;
      case MotionEvent.ACTION_UP:case MotionEvent.ACTION_POINTER_UP:{T t=ts.get(id);if(t!=null){t.nx=e.getX(i);t.ny=e.getY(i);t.seen=e.getEventTime();}end(id);break;}
      case MotionEvent.ACTION_CANCEL:cancel();}
    return true;}
}
