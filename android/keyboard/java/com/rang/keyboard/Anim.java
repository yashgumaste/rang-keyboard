package com.rang.keyboard;
import android.animation.*;import android.content.Context;import android.graphics.*;import android.util.Property;import android.view.*;import java.util.*;
/** How things move in Rang: springs, lists that close up, and views that come in. Nothing moves when the phone's animations are off, or the Animations switch in Rang is.
 *  What a tap does always happens at once. What moves afterwards is only the picture of it, so no animation can hold up typing. */
final class Anim {
  static boolean on(Context c){return ValueAnimator.areAnimatorsEnabled()&&Conf.Sw.MOVE.on(Conf.sp(c));}
  static float in01(float x){return Math.max(0,Math.min(1,x));}
  static float mix(float a,float b,float t){return a+(b-a)*t;}
  static float smooth(float x){x=in01(x);return x*x*(3-2*x);}
  /** Where a spring from 0 to 1 is after t seconds. turn: how long one swing takes. damp: under 1 it first goes a little too far. */
  static float spring(float t,float turn,float damp){if(t<=0)return 0;double w=2*Math.PI/turn,d=w*Math.sqrt(1-damp*damp);return(float)(1-Math.exp(-damp*w*t)*(Math.cos(d*t)+damp*w/d*Math.sin(d*t)));}
  static TimeInterpolator spring(int ms,float turn,float damp){return x->x>=1?1:spring(x*ms/1000f,turn,damp);}
  /** For things that pop in, and for things that change place. */
  static final TimeInterpolator POP=spring(460,.3f,.55f),MOVE=spring(380,.32f,.82f);
  static float dp(View v,float x){return x*v.getResources().getDisplayMetrics().density;}

  /** Grows into place. */
  static void pop(View v,int wait){v.setScaleX(.4f);v.setScaleY(.4f);v.setAlpha(0);v.animate().scaleX(1).scaleY(1).alpha(1).setStartDelay(wait).setDuration(460).setInterpolator(POP).start();}
  /** Comes up into place, the i-th of a few. */
  static void rise(View v,int i){rise(v,i,0);}
  static void rise(View v,int i,int wait){v.setAlpha(0);v.setTranslationY(dp(v,18));v.animate().alpha(1).translationY(0).setStartDelay(wait+i*26L).setDuration(300).setInterpolator(Ui.SMOOTH).start();}
  /** A short hop, for something that was just tapped or has just changed. */
  static void hop(View v){v.animate().cancel();v.setScaleX(1.28f);v.setScaleY(1.28f);v.animate().scaleX(1).scaleY(1).setStartDelay(0).setDuration(460).setInterpolator(POP).start();}
  /** Takes v through a few values of p and leaves it at the last one. */
  static void through(View v,Property<View,Float> p,int ms,float...x){ObjectAnimator.ofFloat(v,p,x).setDuration(ms).start();}
  /** Runs r once, just before the next frame, when everything has its new place. */
  static void next(View v,Runnable r){v.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){@Override public boolean onPreDraw(){ViewTreeObserver o=v.getViewTreeObserver();if(o.isAlive())o.removeOnPreDrawListener(this);r.run();return true;}});v.invalidate();}
  static int[] place(View v){int[] p=new int[2];v.getLocationInWindow(p);return p;}
  /** A picture of a view that has been laid out, or null. */
  static Bitmap shot(View v){if(v.getWidth()<=0||v.getHeight()<=0||v.getHeight()>4096)return null;try{Bitmap b=Bitmap.createBitmap(v.getWidth(),v.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.translate(-v.getScrollX(),-v.getScrollY());v.draw(c);return b;}catch(RuntimeException|OutOfMemoryError e){return null;}}

  /** Makes a change to some lists, then lets what is left in them slide to its new place. */
  static void close(Runnable change,int wait,ViewGroup...lists){Map<View,Integer> was=new LinkedHashMap<>();for(ViewGroup l:lists)for(int i=0;i<l.getChildCount();i++)was.put(l.getChildAt(i),l.getChildAt(i).getTop());change.run();if(lists.length==0)return;
    next(lists[0],()->{for(Map.Entry<View,Integer> e:was.entrySet()){View v=e.getKey();int by=e.getValue()-v.getTop();if(by!=0&&v.getParent()!=null)slide(v,by,wait);}});}
  private static void slide(View v,float by,int wait){v.animate().cancel();v.setAlpha(1);v.setTranslationY(by);v.animate().translationY(0).setStartDelay(wait).setDuration(380).setInterpolator(MOVE).start();}

  /** A list that is made again from nothing at every change. This remembers where its tagged views were, and afterwards moves the new ones there from where the old ones with the same tag stood. */
  static final class Was{private final Map<Object,View> old=new LinkedHashMap<>();private final Map<Object,int[]> at=new HashMap<>();
    /** before: the one made for the change just before this one. It still knows the places when that change hasn't been drawn yet. */
    Was(ViewGroup list,Was before){if(before!=null&&list.getWidth()==0){old.putAll(before.old);at.putAll(before.at);return;}for(int i=0;i<list.getChildCount();i++){View v=list.getChildAt(i);if(v.getTag()!=null&&v.getWidth()>0){old.put(v.getTag(),v);at.put(v.getTag(),place(v));}}}
    /** Shows each view that isn't there any more once again, with its place and how many went before it. False if there is nothing to show for any of them. */
    boolean gone(ViewGroup list,Gone g){Set<Object> still=new HashSet<>();for(int i=0;i<list.getChildCount();i++)still.add(list.getChildAt(i).getTag());int n=0;for(Iterator<Map.Entry<Object,View>> i=old.entrySet().iterator();i.hasNext();){Map.Entry<Object,View> e=i.next();if(!still.contains(e.getKey())&&g.of(e.getValue(),at.get(e.getKey()),n)){n++;i.remove();}}return n>0;}
    /** wait: how long what stays keeps its place before it closes up. */
    void now(ViewGroup list,int wait){next(list,()->{int k=0;for(int i=0;i<list.getChildCount();i++){View v=list.getChildAt(i);if(v.getTag()==null)continue;int[] p=at.get(v.getTag());if(p==null)rise(v,Math.min(k++,9),wait);else{int by=p[1]-place(v)[1];if(by!=0)slide(v,by,wait);}}});}}
  interface Gone{boolean of(View v,int[] at,int n);}
}
