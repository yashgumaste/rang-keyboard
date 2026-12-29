package com.rang.keyboard;
import android.content.Context;import android.graphics.*;import android.os.*;import android.view.*;
import java.util.*;
final class KeyView extends View {
  interface Out{void key(String k);void repeatBack();void digit(String d);void cursor(int n);void pick();void emoji();int[] next();}
  static final class K{String k;Path p;float x,y,f;}
  static final class T{String k;float x0,x;boolean done;}
  final Out out;final float d;Conf cf;Palette pal;int page,shift;String enter=Icon.ENTER;
  private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),line=new Paint(Paint.ANTI_ALIAS_FLAG),tx=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final List<K> keys=new ArrayList<>();Engine.Pad live;float pw,ox,rh;private final Map<Integer,T> ts=new LinkedHashMap<>();private final Handler h=new Handler(Looper.getMainLooper());
  static final String[] BK={"page","emoji",",","space",".","enter"};static final float[] BW={1.4f,1,1,4.1f,1,1.5f};
  KeyView(Context c,Conf cf,Palette p,Out o){super(c);this.cf=cf;pal=p;out=o;d=getResources().getDisplayMetrics().density;line.setStyle(Paint.Style.STROKE);tx.setTextAlign(Paint.Align.CENTER);tx.setTypeface(Typeface.create("sans-serif-medium",0));}
  float rowPx(){float r=cf.row*d,max=getResources().getDisplayMetrics().heightPixels*.52f/4;return Math.min(r,max);}
  @Override protected void onMeasure(int w,int hh){setMeasuredDimension(MeasureSpec.getSize(w),Math.round(rowPx()*4+8*d));}
  @Override protected void onSizeChanged(int w,int hh,int a,int b){build();}
  void build(){int W=getWidth();if(W==0)return;rh=rowPx();pw=W*cf.width/100f;ox=cf.dock==0?0:cf.dock==2?W-pw:(W-pw)/2;keys.clear();boolean vary=cf.shape==0||cf.shape==2;float H=rh*3;
    Engine.Pad z=Engine.pad(pw,H,page,cf.z,vary,null),ev=cf.shape==1?Engine.pad(pw,H,page,0,false,null):null;
    for(int i=0;i<z.s.size();i++){Engine.Site s=z.s.get(i);boolean fn=s.k.equals("shift")||s.k.equals("back");K k=new K();k.k=s.k;k.x=s.x;k.y=s.y;k.f=Engine.li(s.k)<0?.3f:Engine.norm(s.k);
      if(cf.shape==0)k.p=Engine.soft(Engine.cell(z,s,2.6f*d,1.32f),13*d);else if(cf.shape==1)k.p=Engine.soft(Engine.cell(ev,ev.s.get(i),2.4f*d,1.16f),4*d);
      else if(cf.shape==2){float r=fn?Math.min(s.hw*.82f,rh*.4f):Math.min(s.hw*1.1f,rh*.47f)*(Engine.li(s.k)<0?.9f:.8f+.2f*k.f)-d;k.p=new Path();k.p.addCircle(s.x,s.y,r,Path.Direction.CW);}
      else{k.p=new Path();float w=s.hw-2.6f*d,t=rh/2-4*d;k.p.addRoundRect(s.x-w,s.y-t,s.x+w,s.y+t,9*d,9*d,Path.Direction.CW);}
      keys.add(k);}
    float x=0,u=pw/10,top=H+4*d,bh=rh-8*d;for(int i=0;i<6;i++){float w=BW[i]*u;K k=new K();k.k=BK[i];k.x=x+w/2;k.y=top+bh/2;k.f=.35f;float r=Math.min(cf.shape==3?9*d:cf.shape==1?7*d:bh/2,w/2);k.p=new Path();k.p.addRoundRect(x+2.6f*d,top,x+w-2.6f*d,top+bh,r,r,Path.Direction.CW);keys.add(k);x+=w;}
    relive();}
  void relive(){if(getWidth()==0)return;live=Engine.pad(pw,rh*3,page,cf.z,cf.shape==0||cf.shape==2,page==0?out.next():null);invalidate();}
  private boolean fn(String k){return k.equals("shift")||k.equals("back")||k.equals("page")||k.equals("emoji")||k.equals(",")&&page==0||k.equals(".")&&page==0;}
  String label(String k){return shift>0&&page==0&&k.length()==1?k.toUpperCase(Locale.ENGLISH):k;}
  private void text(Canvas c,String s,float x,float y,float size,int col){tx.setTextSize(size);tx.setColor(col);c.drawText(s,x,y-(tx.ascent()+tx.descent())/2,tx);}
  @Override protected void onDraw(Canvas c){if(live==null)return;c.save();c.translate(ox,0);float fs=Math.min(25*d,Math.min(pw/10*.6f,rh*.46f));
    for(K k:keys){boolean up=k.k.equals("shift")&&shift>0&&page==0,ac=up||k.k.equals("enter");int col=ac?pal.ac:fn(k.k)?pal.fn:pal.key(k.f);boolean dn=false;for(T t:ts.values())if(t.k.equals(k.k))dn=true;if(dn)col=Palette.mix(col,pal.ink,.22f);
      fill.setColor(col);c.drawPath(k.p,fill);if(pal.st==Palette.LINE&&!ac){line.setColor(pal.edge);line.setStrokeWidth((1.2f+1.1f*k.f)*d);line.setPathEffect(null);c.drawPath(k.p,line);}
      int t=Palette.read(col,pal.ac);float is=24*d;
      switch(k.k){case"shift":if(page==0){Icon.draw(c,Icon.SHIFT,k.x,k.y,is*.92f,t,shift>0);if(shift==2){fill.setColor(t);c.drawRoundRect(k.x-6*d,k.y+12*d,k.x+6*d,k.y+14*d,d,d,fill);}}else text(c,page==1?"=\\<":"?123",k.x,k.y,14*d,t);break;
        case"back":Icon.draw(c,Icon.BACK,k.x,k.y,is*.92f,t,false);break;case"enter":Icon.draw(c,enter,k.x,k.y,is,t,false);break;case"emoji":Icon.draw(c,Icon.SMILE,k.x,k.y,is*.95f,t,false);break;
        case"page":text(c,page==0?"?123":"ABC",k.x,k.y,14.5f*d,t);break;case"space":text(c,"rang",k.x,k.y,14*d,Palette.mix(t,col,.3f));break;
        default:boolean v=(cf.shape==0||cf.shape==2)&&Engine.li(k.k)>=0;text(c,label(k.k),k.x,k.y,fs*(v?.86f+.2f*k.f:1),t);}}
    if(cf.zones){line.setColor(pal.ink);line.setStrokeWidth(1.2f*d);line.setPathEffect(new DashPathEffect(new float[]{4*d,3*d},0));int[] n=page==0?out.next():null;for(Engine.Site s:live.s){Path p=Engine.soft(Engine.cell(live,s,.4f*d,9),d);int l=Engine.li(s.k);if(n!=null&&l>=0){fill.setColor(pal.ac);fill.setAlpha(10+n[l]*14);c.drawPath(p,fill);fill.setAlpha(255);}c.drawPath(p,line);}}
    if(cf.pops)for(T t:ts.values()){if(t.k.length()!=1||t.done)continue;for(K k:keys)if(k.k.equals(t.k)){float x=Math.max(26*d,Math.min(pw-26*d,k.x)),b=Math.max(k.y-22*d,12*d),tp=Math.max(b-64*d,-40*d);fill.setColor(pal.ac);
        c.drawPath(Engine.soft(Arrays.asList(new float[]{x-24*d,tp},new float[]{x+24*d,tp},new float[]{x+24*d,b-12*d},new float[]{x,b},new float[]{x-24*d,b-12*d}),14*d),fill);text(c,label(t.k),x,(tp+b-10*d)/2,29*d,pal.on);}}
    c.restore();}
  String find(float x,float y){x-=ox;if(y<rh*3){return Engine.hit(live,Math.max(0,Math.min(pw,x)),Math.max(0,y)).k;}float a=0;for(int i=0;i<6;i++){a+=BW[i]*pw/10;if(x<a)return BK[i];}return"enter";}
  private final Runnable rep=new Runnable(){public void run(){out.repeatBack();h.postDelayed(this,52);}};private Runnable hold;
  private void stop(){h.removeCallbacks(rep);if(hold!=null)h.removeCallbacks(hold);hold=null;}
  private void end(int id){T t=ts.remove(id);if(t==null)return;stop();if(!t.done)out.key(t.k);invalidate();}
  void cancel(){stop();ts.clear();invalidate();}
  @Override public boolean onTouchEvent(MotionEvent e){int i=e.getActionIndex(),id=e.getPointerId(i);if(live==null)return true;
    switch(e.getActionMasked()){
      case MotionEvent.ACTION_DOWN:case MotionEvent.ACTION_POINTER_DOWN:{for(Integer o:new ArrayList<>(ts.keySet()))end(o);final T t=new T();t.k=find(e.getX(i),e.getY(i));t.x0=t.x=e.getX(i);ts.put(id,t);
        if(cf.buzz)performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        if(t.k.equals("back")){t.done=true;out.key("back");h.postDelayed(rep,380);}
        else if(t.k.equals("space")){hold=()->{if(!t.done){t.done=true;out.pick();}};h.postDelayed(hold,650);}
        else{final int q="qwertyuiop".indexOf(t.k);if(page==0&&t.k.length()==1&&q>=0){hold=()->{if(!t.done){t.done=true;out.digit(""+"1234567890".charAt(q));performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);invalidate();}};h.postDelayed(hold,420);}}
        invalidate();break;}
      case MotionEvent.ACTION_MOVE:for(int j=0;j<e.getPointerCount();j++){T t=ts.get(e.getPointerId(j));if(t==null)continue;float x=e.getX(j),y=e.getY(j);
          if(t.k.equals("space")){int n=(int)((x-t.x)/(11*d));if(n!=0){stop();t.x+=n*11*d;t.done=true;out.cursor(n);}}
          else if(!t.done&&t.k.length()==1&&y<rh*3&&Math.abs(x-t.x)>14*d){String k=find(x,y);if(k.length()==1&&!k.equals(t.k)){stop();t.k=k;t.x=x;invalidate();}}}break;
      case MotionEvent.ACTION_UP:case MotionEvent.ACTION_POINTER_UP:end(id);break;
      case MotionEvent.ACTION_CANCEL:cancel();}
    return true;}
}
