package com.rang.keyboard;
import java.math.*;
/** Finds a sum at the end of what was typed, such as 450*3, and works it out. No Android classes. */
final class Sums {
  /** The sum as typed, its answer, and whether an equals sign already follows it. */
  static final class Sum{String text,answer;boolean equals;}
  private static final String SIGNS="+-*/×÷xX^%−";
  private final String s;private int i;
  private Sums(String s){this.s=s;}

  static Sum find(String before){int e=before.length();while(e>0&&before.charAt(e-1)==' ')e--;boolean eq=e>0&&before.charAt(e-1)=='=';if(eq){e--;while(e>0&&before.charAt(e-1)==' ')e--;}else if(before.length()-e>1)return null;
    int a=e;while(a>0&&("0123456789., ()".indexOf(before.charAt(a-1))>=0||SIGNS.indexOf(before.charAt(a-1))>=0))a--;
    // Part of a name, a link or a longer number is not a sum: abc-12, @5+5, 3:30-4
    boolean glued=a>0&&(Character.isLetterOrDigit(before.charAt(a-1))||"@#_&:=\\".indexOf(before.charAt(a-1))>=0);
    if(glued){int k=before.indexOf(' ',a);if(k<0||k>=e)return null;a=k+1;}
    // "I paid 200+50": the sum starts after a word, or after another number and a space.
    while(a<e){while(a<e&&" .,)*/×÷xX^%+".indexOf(before.charAt(a))>=0)a++;if(a>=e)return null;String t=before.substring(a,e);String r=work(t);if(r!=null){Sum o=new Sum();o.text=t;o.answer=r;o.equals=eq;return o;}
      int k=t.indexOf(' ');if(k<0)return null;a+=k+1;}
    return null;}

  /** The answer, or null if this isn't a sum. */
  private static String work(String t){if(!Character.isDigit(t.charAt(t.length()-1))&&")%".indexOf(t.charAt(t.length()-1))<0)return null;boolean sign=false;for(int k=1;k<t.length();k++)if(SIGNS.indexOf(t.charAt(k))>=0)sign=true;if(!sign)return null;
    if(t.matches(".*[\\d.,)%] +[\\d.(].*"))return null;String q=t.replace(" ","");
    // Dates, phone numbers and 24/7
    if(q.matches("\\d{1,4}([-/.])\\d{1,2}\\1\\d{1,4}")||q.matches("[+-]?\\d+(-\\d+){2,}")||q.matches("\\+\\d[\\d-]*")||q.matches("0\\d+-\\d+")||q.matches("\\d{4,}-\\d{5,}")||q.matches("\\d+-\\d{7,}")||q.equals("24/7")||q.matches("-?[\\d.,]+%?"))return null;
    try{Sums p=new Sums(q);BigDecimal v=p.add();if(p.i<q.length())return null;v=v.round(new MathContext(12)).setScale(Math.min(6,Math.max(0,v.scale())),RoundingMode.HALF_UP);if(v.signum()==0)return"0";v=v.stripTrailingZeros();String o=v.toPlainString();return o.length()>18?null:o;}catch(ArithmeticException|IllegalArgumentException e){return null;}}
  private char at(){return i<s.length()?s.charAt(i):0;}
  private BigDecimal add(){BigDecimal v=times();for(;;){char c=at();if(c!='+'&&c!='-'&&c!='−')return v;i++;int from=i;BigDecimal w=times();
      // 200+10% adds a tenth of the 200, as on a calculator
      if(s.substring(from,i).matches("[\\d.,]+%"))w=w.multiply(v);v=c=='+'?v.add(w):v.subtract(w);}}
  private BigDecimal times(){BigDecimal v=power();for(;;){char c=at();if("*×xX".indexOf(c)>=0&&c!=0){i++;v=v.multiply(power());}else if(c=='/'||c=='÷'){i++;v=v.divide(power(),MathContext.DECIMAL64);}else return v;}}
  private BigDecimal power(){BigDecimal v=one();if(at()!='^')return v;i++;int n=one().intValueExact();if(n<0||n>64)throw new ArithmeticException();return v.pow(n);}
  private BigDecimal one(){char c=at();if(c=='-'||c=='−'){i++;return one().negate();}BigDecimal v;if(c=='('){i++;v=add();if(at()!=')')throw new IllegalArgumentException();i++;}
    else{int a=i;while(Character.isDigit(at())||at()=='.'||at()==',')i++;String n=s.substring(a,i);if(!n.matches("\\d*\\.?\\d+|\\d{1,3}(,\\d{2,3})*,\\d{3}(\\.\\d+)?"))throw new IllegalArgumentException();v=new BigDecimal(n.replace(",",""));}
    if(at()=='%'){i++;v=v.movePointLeft(2);}return v;}
}
