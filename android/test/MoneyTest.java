package com.rang.keyboard;
/** Bank and payment apps are recognised by name, and everyday apps aren't. */
public class MoneyTest {
  public static void main(String[] a){
    String[][] yes={{"com.phonepe.app","PhonePe"},{"net.one97.paytm","Paytm"},{"com.google.android.apps.nbu.paisa.user","GPay"},{"in.org.npci.upiapp","BHIM"},{"com.sbi.lotusintouch","YONO SBI"},{"com.sbi.upi","BHIM SBI Pay"},{"com.csam.icici.bank.imobile","iMobile"},{"com.dreamplug.androidapp","CRED"},{"com.Version1","PNB ONE"},{"com.example.x","HDFC Bank"},{"com.example.x","IndSMART IndianBank"},{"com.google.android.apps.walletnfcrel","Google Wallet"}},
      no={{"com.whatsapp","WhatsApp"},{"com.cupid.app","OkCupid"},{"org.telegram.messenger","Telegram"},{"com.google.android.apps.messaging","Messages"},{"com.cityflo.customer","Cityflo"},{"com.instagram.android","Instagram"},{"com.example.play","Play Books"},{"com.android.chrome","Chrome"}};
    int bad=0;for(String[] s:yes)if(!Money.named(s[0],s[1])){bad++;System.out.println("missed "+s[0]);}for(String[] s:no)if(Money.named(s[0],s[1])){bad++;System.out.println("wrongly found "+s[0]);}
    if(!Money.search("com.google.android.googlequicksearchbox")||!Money.search("com.samsung.android.app.galaxyfinder")||Money.search("com.whatsapp")){bad++;System.out.println("phone search");}
    System.out.println("money apps: "+(yes.length+no.length-bad)+" of "+(yes.length+no.length));if(bad>0)System.exit(1);}
}
