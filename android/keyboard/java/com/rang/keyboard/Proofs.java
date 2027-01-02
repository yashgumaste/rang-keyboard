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
  void check(String text,Out out){SharedPreferences sp=Conf.sp(c);Set<String> mine=Sw.OWN.on(sp)?new HashSet<>(Learn.get(c).mine()):new HashSet<>();Set<String> skip=ignored(sp);boolean ask=Sw.ASKS.on(sp),style=Sw.STYLE.on(sp),indian=Sw.INDIAN.on(sp);Set<String> shy=shy(sp);String slips=Sw.SLIPS.on(sp)?sp.getString("changed",""):"";Set<String> no=Sw.BLOCK.on(sp)?RangIME.blocked(sp):Collections.emptySet();
    work.post(()->{List<Proof.Issue> l=new ArrayList<>();try{l=find(text,mine,indian,no);}catch(RuntimeException|java.io.IOException e){}List<Proof.Issue> known=l;for(Proof.Issue i:Slips.find(slips,text))if(known.stream().noneMatch(o->i.start<o.end&&o.start<i.end))known.add(i);l.sort((a,b)->a.start-b.start);l.removeIf(i->!ask&&i.asks()||shy.contains(i.rule())||skip.contains(name(i.key))||!style&&i.kind.equals(Proof.CLEARER));List<Proof.Issue> r=l;main.post(()->out.found(r));});}
  /** For a thread that can wait. Empty when it takes too long. */
  List<Proof.Issue> wait(String text,long ms){CountDownLatch done=new CountDownLatch(1);List<Proof.Issue> o=Collections.synchronizedList(new ArrayList<>());main.post(()->check(text,l->{o.addAll(l);done.countDown();}));try{if(!done.await(ms,TimeUnit.MILLISECONDS))return new ArrayList<>();}catch(InterruptedException e){return new ArrayList<>();}return new ArrayList<>(o);}

  private List<Proof.Issue> find(String text,Set<String> mine,boolean indian,Set<String> no)throws java.io.IOException{Lang w=words;if(w==null){w=new Lang();w.load(c.getAssets().open("words.txt"),c.getAssets().open("indian.txt"),c.getAssets().open("next.txt"));w.sense.load(c.getAssets().open("sense.bin"));if(words==null)words=w;}if(Proof.book==null){Book b=new Book();b.load(c.getAssets().open("languagetool/rules.txt"));Proof.book=b;Mix m=new Mix();m.load(c.getAssets().open("mix.bin"));Proof.mix=m;Topic t=new Topic();t.load(c.getAssets().open("topic.bin"));Proof.topic=t;}
    int now=Objects.hash(mine,indian,no);if(now!=mark){seen.clear();Proof.forget();mark=now;}Lang l=w.calm(mine,indian,no);
    List<int[]> at=Proof.sentences(text);List<String> fresh=new ArrayList<>();for(int[] s:at){String t=text.substring(s[0],s[1]);if(!seen.containsKey(t)&&!fresh.contains(t))fresh.add(t);}
    if(!fresh.isEmpty()){String[] r=ask(fresh.toArray(new String[0]));for(int i=0;i<fresh.size();i++){List<Proof.Issue> f=Proof.sentence(l,fresh.get(i),r==null||i>=r.length?null:r[i]);seen.put(fresh.get(i),f);}if(r==null&&!none)for(String f:fresh)later.add(f);}
    List<Proof.Issue> o=new ArrayList<>();for(int[] s:at){String t=text.substring(s[0],s[1]);List<Proof.Issue> f=seen.get(t);if(f!=null)for(Proof.Issue i:f)o.add(i.by(s[0]));}for(Proof.Issue i:Proof.across(l,text,at)){boolean free=true;for(Proof.Issue q:o)free&=i.end<=q.start||q.end<=i.start;if(free)o.add(i);}o.sort((a,b)->a.start-b.start);for(String f:later)seen.remove(f);later.clear();return o;}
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
  static boolean quiet(SharedPreferences sp,Proof.Issue i){return ignored(sp).contains(name(i.key))||shy(sp).contains(i.rule());}
  static Set<String> ignored(SharedPreferences sp){Set<String> l=new LinkedHashSet<>(Arrays.asList(sp.getString("ignored","").split("\n")));l.remove("");return l;}
  /** Rules that were ignored this often stay quiet. */private static final int TIRED=3;
  static Set<String> shy(SharedPreferences sp){Set<String> o=new HashSet<>();if(Sw.SLIPS.on(sp))for(String s:sp.getString("shy","").split("\n")){int i=s.indexOf(' ');if(i>0&&Integer.parseInt(s.substring(0,i))>=TIRED)o.add(s.substring(i+1));}return o;}
  /** Counts a rule that was ignored. True when it is quiet from now on. Spelling and single words don't count, as they say nothing about the rule. */
  static boolean tire(SharedPreferences sp,String rule){if(!Sw.SLIPS.on(sp)||rule.matches("own|slip|gram|gap|say|time|who|Odd"))return false;List<String> o=new ArrayList<>();int n=1;for(String s:sp.getString("shy","").split("\n")){int i=s.indexOf(' ');if(i<=0)continue;if(s.substring(i+1).equals(rule))n=Integer.parseInt(s.substring(0,i))+1;else o.add(s);}o.add(n+" "+rule);while(o.size()>200)o.remove(0);sp.edit().putString("shy",String.join("\n",o)).apply();return n==TIRED;}
  /** Sentences that you marked because Rang found nothing wrong, newest first. */
  static List<String> missed(SharedPreferences sp){List<String> l=new ArrayList<>(Arrays.asList(sp.getString("missed","").split("\n")));l.remove("");return l;}
  static void missed(SharedPreferences sp,List<String> l){while(l.size()>50)l.remove(l.size()-1);sp.edit().putString("missed",String.join("\n",l)).apply();}
  static void ignore(SharedPreferences sp,String key){Set<String> l=ignored(sp);l.add(name(key));while(l.size()>300)l.remove(l.iterator().next());sp.edit().putString("ignored",String.join("\n",l)).apply();}
}
