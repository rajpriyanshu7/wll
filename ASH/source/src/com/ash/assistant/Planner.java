package com.ash.assistant;
import java.util.*;
/** Finite, local command vocabulary. Unknown input never executes. */
public final class Planner {
 public static class Step {
  public final String action,arg;
  Step(String a,String b){action=a;arg=b;}
  public boolean review(){return action.equals("tap")||action.equals("type")||action.equals("fill");}
  public String toString(){return action.toUpperCase(Locale.ROOT)+(arg.isEmpty()?"":"  "+arg.replace("\n"," ← "));}
 }
 static String normalize(String x){return x.trim().replaceAll("[.!?]+$","").trim();}
 static Step s(String a,String b){return new Step(a,b.trim());}
 public static List<Step> parse(String input){
  ArrayList<Step> steps=new ArrayList<>();
  String text=normalize(input).replaceFirst("(?iu)^(hey|hello|ok)\\s+ash[, ]*","");
  if(text.isEmpty()||text.length()>1000)throw new IllegalArgumentException("Say or enter a command.");
  for(String raw:text.split("(?iu)\\s+(?:and then|then|aur phir|phir|फिर)\\s+")){
   String p=normalize(raw),l=p.toLowerCase(Locale.ROOT);
   if(l.matches("(go )?home|close (this )?app|घर जाओ|home jao|app band karo"))steps.add(s("home",""));
   else if(l.matches("(go )?back|wapas|peeche|वापस"))steps.add(s("back",""));
   else if(l.matches("recent(s| apps)?|recent apps kholo"))steps.add(s("recents",""));
   else if(l.matches("notifications|open notifications|notification kholo"))steps.add(s("notifications",""));
   else if(l.matches("scroll down|neeche (scroll karo|jao)|नीचे (जाओ|स्क्रॉल करो)"))steps.add(s("scroll","down"));
   else if(l.matches("scroll up|upar (scroll karo|jao)|ऊपर (जाओ|स्क्रॉल करो)"))steps.add(s("scroll","up"));
   else if(l.matches("read (the )?screen|what('s| is) on (my|the) screen|screen padho|स्क्रीन पढ़ो"))steps.add(s("read",""));
   else if(l.matches("(open )?(bluetooth|wi-fi|wifi|settings|accessibility)( settings)?"))steps.add(s("settings",l.replaceFirst("^open ","").replaceFirst(" settings$","")));
   else if(l.startsWith("search youtube for "))steps.add(s("youtube",p.substring(19)));
   else if(l.startsWith("search for "))steps.add(s("search",p.substring(11)));
   else if(l.startsWith("search "))steps.add(s("search",p.substring(7)));
   else if(l.startsWith("open ")||l.startsWith("launch "))steps.add(s("open",p.substring(p.indexOf(' ')+1)));
   else if(l.endsWith(" kholo")||l.endsWith(" khol do")||l.endsWith(" खोलो"))steps.add(s("open",p.replaceFirst("(?iu) (kholo|khol do|खोलो)$","")));
   else if(l.startsWith("tap ")||l.startsWith("click "))steps.add(s("tap",p.substring(p.indexOf(' ')+1)));
   else if(l.endsWith(" pe tap karo"))steps.add(s("tap",p.substring(0,p.length()-12)));
   else if(l.startsWith("fill ")&&l.contains(" with ")){int at=l.indexOf(" with ");if(at<=5||at+6>=p.length())throw new IllegalArgumentException("Use fill FIELD with VALUE");steps.add(s("fill",p.substring(5,at)+"\n"+p.substring(at+6)));}
   else if(l.startsWith("type ")||l.startsWith("write "))steps.add(s("type",p.substring(p.indexOf(' ')+1)));
   else if(l.startsWith("likho ")||l.startsWith("लिखो "))steps.add(s("type",p.substring(p.indexOf(' ')+1)));
   else throw new IllegalArgumentException("Command not supported: "+p);
  }
  if(steps.size()>6)throw new IllegalArgumentException("Maximum 6 steps per plan.");
  for(Step step:steps)if(Arrays.asList("open","tap","type","search","youtube").contains(step.action)&&step.arg.isEmpty())throw new IllegalArgumentException("Missing command target.");
  return steps;
 }
}
