package com.rang.keyboard;
import java.util.*;
/** Food words, so that "paneer sabji" isn't taken for "planner sabhi". No Android classes, so it can be tested on a desktop. */
final class Food {
  private static Set<String> set(String s){return new HashSet<>(Arrays.asList(s.split(" ")));}
  /** What people in India write down when they eat. Each one is also in indian.txt or words.txt. */
  private static final Set<String> DISH=set("paneer sabji sabzi bhaji chapati chapatis chapathi roti rotis phulka phulkas paratha parathas bhakri poli naan naans kulcha puri puris poori bhatura bhature thepla theplas dal daal dalia sambar sambhar rasam kadhi curry rice biryani pulao khichdi dosa dosas idli idlis vada vadas uttapam upma poha pohe sheera halwa rajma chole chana chhole matar mutter palak methi aloo gobi bhindi baingan lauki karela dudhi tinda turai moong mung urad toor masoor matki usal misal pav samosa samosas pakoda pakora kachori bhel chaat panipuri dahi curd raita lassi chaas buttermilk ghee chutney pickle papad achar salad korma tikka kebab keema makhani bhurji kofta sprouts besan atta maida jeera haldi sabudana kheer gulab jalebi barfi ladoo laddu laddoo modak chikki shrikhand rabdi kulfi thali tadka jowar bajra ragi nachni chicken mutton egg eggs omelette fish bread butter toast oats milk tea chai coffee banana soup noodles pasta pizza burger sandwich masala pani rava tandoori chawal kanda shahi kadai");
  /** Words that say that this is about food. */
  private static final Set<String> ABOUT=set("eat eats ate eaten eating lunch dinner breakfast snack snacks tiffin bowl bowls plate plates katori cup cups glass spoon spoons tbsp tsp fried boiled grilled roasted spicy cooked cook serving servings");
  private static final Set<String> LINK=set("and with or of some plus one two three four half");
  static boolean dish(String w){return DISH.contains(w);}
  private static boolean food(String w){return w!=null&&(DISH.contains(w)||ABOUT.contains(w));}
  /** The next word is likely to be food, after "chapati" or "chapati and". */
  static boolean near(Follow.Spot at){return at!=null&&(food(at.one)||at.one!=null&&(LINK.contains(at.one)||at.one.matches("\\d+"))&&food(at.two));}
  /** One slip that is a real word: the word, what stands before it and after it, as patterns or "", and the food. One of the two has to fit. */
  private static final Map<String,String[][]> SLIPS=new HashMap<>();
  private static void slip(String words,String before,String after,String f){for(String w:words.split(" ")){String[][] o=SLIPS.get(w),n=Arrays.copyOf(o==null?new String[0][]:o,o==null?1:o.length+1);n[n.length-1]=new String[]{before,after,f};SLIPS.put(w,n);}}
  static{
    slip("sabhi","@dish|@dish (?:and|with)|veg|mix|mixed|green|dry","","sabji");
    slip("planner planar planer pander panel","palak|matar|mutter|shahi|kadai|kadhai|chilli|chili|@dish (?:and|with|or)|@dish (?:and|with) \\d+","sabhi|sabji|sabzi|tikka|masala|bhurji|makhani|paratha|parathas|curry|pakoda|pakora|biryani|bhaji","paneer");
    slip("does dose dosage","plain|masala|rava|onion|paper|set|ghee|mysore|neer","","dosa");
    slip("hole whole chore","","bhature|bhatura|kulche|kulcha","chole");slip("china chan","kala|kabuli|roasted","masala|chaat","chana");
    slip("card curb curt","","rice","curd");slip("bhai","pav|pao|aloo|kanda|palak|methi|bhindi","","bhaji");slip("pure","pani|bhel|sev|poha and","bhaji","puri");
    slip("dull doll deal dial","rice and|roti and|rotis and|chapati and|chapatis and|moong|toor|urad|masoor|chana","rice|khichdi|chawal|makhani|tadka|fry|roti","dal");
    slip("rise","jeera|fried|curd|lemon|boiled|brown|steamed|dal|dal and|sambar|rajma|bowl of|plate of|bowl|plate","","rice");
    slip("rote riot","\\d+|one|two|three|four|@dish and|tandoori|jowar|bajra","","roti");slip("goby","aloo|.* and","","gobi");slip("lassie","sweet|mango|glass of|glass|@dish and","","lassi");
    slip("tee","cup of|cups of|green|ginger|black|masala|cup","","tea");slip("chess","","sandwich|pizza|omelette|toast|burger|dosa","cheese");slip("breed","brown|white|wheat|slices of|slice of","and butter|butter|omelette|toast","bread");slip("serial","bowl of","","cereal");slip("backed","","potato|potatoes|beans|chicken","baked");}
  private static boolean fits(String p,String s){if(p.isEmpty()||s.isEmpty())return false;String one=s.substring(s.lastIndexOf(' ')+1);for(String x:p.split("\\|(?![^(]*\\))")){if(x.equals("@dish")){if(dish(one)||SLIPS.containsKey(one)&&one.startsWith("plan"))return true;}else if(x.startsWith("@dish")){int i=s.indexOf(' ');if(i>0&&dish(s.substring(0,i))&&s.substring(i+1).matches(x.substring(6)))return true;}else if(s.matches("(?:.* )?(?:"+x+")"))return true;}return false;}
  static boolean slips(String w){return SLIPS.containsKey(w);}
  /** What was meant instead of w, or null. before holds up to three words, after up to two, in small letters, "" at the edge. */
  static String meant(String before,String w,String after){String[][] l=SLIPS.get(w);if(l==null)return null;
    // "Aloo sabhi ko pasand hai" is Hinglish, and a meal planner is a planner
    if(w.equals("sabhi")&&after.matches("(?:ko|ne|log|se|ka|ki|ke|mein|me|hi|khate|khao)(?: .*)?"))return null;String one=after.isEmpty()?"":after.split(" ")[0];
    for(String[] s:l)if(fits(s[0],before)||!s[1].isEmpty()&&!one.isEmpty()&&(one.matches(s[1])||after.matches(s[1])))return s[2];return null;}
}
