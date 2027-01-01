package com.rang.keyboard;
import android.content.*;import android.content.pm.*;import android.net.Uri;
import java.util.*;import java.util.regex.Pattern;
/** Which apps are about money. When colour reading is only on when needed, it stays off in these. */
final class Money {
  private static final Pattern PKG=Pattern.compile("bank|paisa|wallet|paytm|phonepe|bharatpe|razorpay|(^|[._])upi|upi([._]|app|$)"),NAME=Pattern.compile("\\b(\\w*bank|banking|upi|bhim|gpay|\\w+ pay|paypal|wallet|yono|demat)\\b");
  /** Money apps whose names don't say so. */
  private static final Set<String> KNOWN=new HashSet<>(Arrays.asList("com.sbi.lotusintouch","com.axis.mobile","com.dreamplug.androidapp","com.naviapp","money.jupiter","money.super.payments","com.fampay.in","com.freecharge.android","com.Version1","com.boi.ua.android","com.infrasoft.uboi","com.rbl.rblmycard","org.altruist.BajajExperia","com.zerodha.kite3","com.nextbillion.groww","in.upstox.app","com.paypal.android.p2pmobile","com.samsung.android.spay"));
  /** Apps that take UPI payments but are mostly for something else. */
  private static final Set<String> MIXED=new HashSet<>(Arrays.asList("com.whatsapp","com.whatsapp.w4b","in.amazon.mShop.android.shopping","com.flipkart.android"));
  static boolean named(String pkg,String label){return KNOWN.contains(pkg)||PKG.matcher(pkg.toLowerCase(Locale.ENGLISH)).find()||NAME.matcher(label.toLowerCase(Locale.ENGLISH)).find();}

  private static final Pattern SEARCH=Pattern.compile("quicksearchbox|globalsearch|galaxyfinder");
  static boolean search(String pkg){return SEARCH.matcher(pkg).find();}
  private static final Map<String,Boolean> HOMES=new HashMap<>();
  /** Home screens and phone search, where people type an app's name and open it a moment later. A bank app looks for accessibility before its window shows, so before Rang hears that the keyboard closed. */
  static boolean opens(Context c,String pkg){return HOMES.computeIfAbsent(pkg,p->search(p)||!c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(p),0).isEmpty());}

  private static final Map<String,Boolean> SEEN=new HashMap<>();
  /** Also true for every app that opens UPI payment links. */
  static boolean is(Context c,String pkg){return SEEN.computeIfAbsent(pkg,p->{if(MIXED.contains(p))return false;PackageManager m=c.getPackageManager();String n="";try{n=m.getApplicationLabel(m.getApplicationInfo(p,0)).toString();}catch(PackageManager.NameNotFoundException e){}
    return named(p,n)||!m.queryIntentActivities(new Intent(Intent.ACTION_VIEW,Uri.parse("upi://pay")).setPackage(p),0).isEmpty();});}
}
