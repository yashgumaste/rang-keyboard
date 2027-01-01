package com.rang.keyboard;
import android.content.*;import android.os.*;
import com.rang.keyboard.Conf.Sw;
import java.util.*;import java.util.concurrent.*;
/** Checks text away from the screen's thread, for the keyboard and for the underlines. It remembers the sentences it has seen, so only new ones take time. */
final class Proofs {
  interface Out{void found(List<Proof.Issue> l);}
  /** Longer texts are checked around the end. */
  static final int MOST=4000;
  /** The checker is let go after this long without work, in milliseconds. */
  private static final long REST=60000;
  private static Proofs one;static synchronized Proofs get(Context c){if(one==null)one=new Proofs(c.getApplicationContext());return one;}
  private final Context c;private final Handler main=new Handler(Looper.getMainLooper()),work;
  /** The keyboard's word lists once it has read them, or a copy of their own. */static volatile Lang words;
  private final Map<String,List<Proof.Issue>> seen=new LinkedHashMap<String,List<Proof.Issue>>(64,.75f,true){@Override protected boolean removeEldestEntry(Map.Entry<String,List<Proof.Issue>> e){return size()>300;}};private int mark;
  private Proofs(Context c){this.c=c;HandlerThread t=new HandlerThread("proofs",android.os.Process.THREAD_PRIORITY_LESS_FAVORABLE);t.start();work=new Handler(t.getLooper());}

  /** out gets its answer on the main thread. Call from there too. */
  void check(String text,Out out){SharedPreferences sp=Conf.sp(c);Set<String> mine=Sw.OWN.on(sp)?new HashSet<>(Learn.get(c).mine()):new HashSet<>();Set<String> skip=ignored(sp);boolean style=Sw.STYLE.on(sp),indian=Sw.INDIAN.on(sp);Set<String> no=Sw.BLOCK.on(sp)?RangIME.blocked(sp):Collections.emptySet();
    work.post(()->{List<Proof.Issue> l=new ArrayList<>();try{l=find(text,mine,indian,no);}catch(RuntimeException|java.io.IOException e){}l.removeIf(i->skip.contains(name(i.key))||!style&&i.kind.equals(Proof.CLEARER));List<Proof.Issue> r=l;main.post(()->out.found(r));});}
  /** For a thread that can wait. Empty when it takes too long. */
  List<Proof.Issue> wait(String text,long ms){CountDownLatch done=new CountDownLatch(1);List<Proof.Issue> o=Collections.synchronizedList(new ArrayList<>());main.post(()->check(text,l->{o.addAll(l);done.countDown();}));try{if(!done.await(ms,TimeUnit.MILLISECONDS))return new ArrayList<>();}catch(InterruptedException e){return new ArrayList<>();}return new ArrayList<>(o);}

  private List<Proof.Issue> find(String text,Set<String> mine,boolean indian,Set<String> no)throws java.io.IOException{Lang w=words;if(w==null){w=new Lang();w.load(c.getAssets().open("words.txt"),c.getAssets().open("indian.txt"),c.getAssets().open("next.txt"));w.sense.load(c.getAssets().open("sense.bin"));if(words==null)words=w;}
    int now=Objects.hash(mine,indian,no);if(now!=mark){seen.clear();mark=now;}Lang l=w.calm(mine,indian,no);
    List<int[]> at=Proof.sentences(text);List<String> fresh=new ArrayList<>();for(int[] s:at){String t=text.substring(s[0],s[1]);if(!seen.containsKey(t)&&!fresh.contains(t))fresh.add(t);}
    if(!fresh.isEmpty()){String[] r=ask(fresh.toArray(new String[0]));for(int i=0;i<fresh.size();i++){List<Proof.Issue> f=Proof.sentence(l,fresh.get(i),r==null||i>=r.length?null:r[i]);seen.put(fresh.get(i),f);}if(r==null&&!none)for(String f:fresh)later.add(f);}
    List<Proof.Issue> o=new ArrayList<>();for(int[] s:at){String t=text.substring(s[0],s[1]);List<Proof.Issue> f=seen.get(t);if(f!=null)for(Proof.Issue i:f)o.add(i.by(s[0]));}for(String f:later)seen.remove(f);later.clear();return o;}
  /** Sentences that the checker didn't get to. They are asked about again next time. */private final List<String> later=new ArrayList<>();

  /* ---- the checker's process ---- */
  private volatile IBinder door;private volatile CountDownLatch open;private boolean held;private int fails;/** Not before this time again, after it failed three times in a row. */private long again;/** This phone can't run it. */private boolean none;
  private final ServiceConnection link=new ServiceConnection(){@Override public void onServiceConnected(ComponentName n,IBinder b){door=b;CountDownLatch o=open;if(o!=null)o.countDown();}@Override public void onServiceDisconnected(ComponentName n){door=null;}};
  private final Runnable rest=this::drop;
  private void drop(){if(held){held=false;door=null;try{c.unbindService(link);}catch(IllegalArgumentException e){}}}
  private boolean tired(){if(none||SystemClock.elapsedRealtime()<again)return true;if(fails>=3){fails=0;again=SystemClock.elapsedRealtime()+600000;return true;}return false;}
  private String[] ask(String[] s){if(tired())return null;work.removeCallbacks(rest);try{
      if(door==null){drop();open=new CountDownLatch(1);held=c.bindService(new Intent(c,Checker.class),link,Context.BIND_AUTO_CREATE);if(!held){c.unbindService(link);none=true;return null;}if(!open.await(12,TimeUnit.SECONDS)){fails++;drop();return null;}}
      IBinder d=door;if(d==null)return null;Parcel in=Parcel.obtain(),out=Parcel.obtain();try{in.writeStringArray(s);d.transact(Checker.CHECK,in,out,0);String[] r=out.createStringArray();if(r==null){none=true;drop();}else fails=0;return r;}finally{in.recycle();out.recycle();}
    }catch(RemoteException|InterruptedException|RuntimeException e){fails++;drop();return null;}finally{if(held)work.postDelayed(rest,REST);}}

  /* ---- suggestions you don't want ---- */
  /** Only a number for the words, as what you write isn't kept. */
  private static String name(String key){int i=key.indexOf(':');return key.substring(0,i+1)+Integer.toHexString(key.hashCode());}
  static Set<String> ignored(SharedPreferences sp){Set<String> l=new LinkedHashSet<>(Arrays.asList(sp.getString("ignored","").split("\n")));l.remove("");return l;}
  static void ignore(SharedPreferences sp,String key){Set<String> l=ignored(sp);l.add(name(key));while(l.size()>300)l.remove(l.iterator().next());sp.edit().putString("ignored",String.join("\n",l)).apply();}
}
