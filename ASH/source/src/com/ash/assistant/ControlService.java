package com.ash.assistant;
import android.accessibilityservice.*;import android.content.*;import android.content.pm.*;import android.graphics.PixelFormat;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.speech.tts.TextToSpeech;import android.view.*;import android.view.accessibility.*;import android.widget.*;import java.util.*;

public class ControlService extends AccessibilityService {
 static ControlService live; static String last="Ready"; private WindowManager wm; private Ui.Orb orb; private final Handler handler=new Handler(Looper.getMainLooper()); private TextToSpeech tts; private boolean speaking=false; private int generation=0;
 @Override protected void onServiceConnected(){super.onServiceConnected();live=this;tts=new TextToSpeech(this,status->{speaking=status==TextToSpeech.SUCCESS;});refreshOrb();}
 void refreshOrb(){
  if(wm==null)wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  boolean show=getSharedPreferences("ash",0).getBoolean("orb",true);
  if(!show&&orb!=null){wm.removeView(orb);orb=null;}
  if(!show||orb!=null)return;
  orb=new Ui.Orb(this); int size=Ui.dp(this,64);
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
  p.gravity=Gravity.TOP|Gravity.LEFT;p.x=getResources().getDisplayMetrics().widthPixels-size;p.y=Ui.dp(this,250);
  orb.setOnTouchListener(new View.OnTouchListener(){float x,y;int ox,oy;boolean drag;
   public boolean onTouch(View v,android.view.MotionEvent e){switch(e.getAction()){
    case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();ox=p.x;oy=p.y;drag=false;return true;
    case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-x,dy=e.getRawY()-y;if(Math.abs(dx)+Math.abs(dy)>12)drag=true;if(drag){p.x=Math.max(0,Math.min(getResources().getDisplayMetrics().widthPixels-size,ox+(int)dx));p.y=Math.max(0,oy+(int)dy);wm.updateViewLayout(orb,p);}return true;
    case MotionEvent.ACTION_UP:if(!drag){v.performClick();}return true;}return true;}});
  orb.setOnClickListener(v->{cancel();Intent i=new Intent(this,VoiceActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_MULTIPLE_TASK).putExtra("floating",true);startActivity(i);});
  try{wm.addView(orb,p);}catch(Exception e){orb=null;}
 }
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){cancel();}
 @Override public void onDestroy(){cancel();if(orb!=null){try{wm.removeView(orb);}catch(Exception ignored){}}if(tts!=null)tts.shutdown();if(live==this)live=null;super.onDestroy();}
 void cancel(){generation++;handler.removeCallbacksAndMessages(null);}
 void report(String s){last=s;Toast.makeText(this,s,Toast.LENGTH_LONG).show();if(speaking&&getSharedPreferences("ash",0).getBoolean("speak",false))tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"ash");}
 void run(List<Planner.Step> steps){cancel();int token=generation;handler.postDelayed(()->next(steps,0,token),550);}
 void next(List<Planner.Step> plan,int i,int token){if(token!=generation)return;if(i>=plan.size()){report("ASH • Plan complete");return;}Planner.Step st=plan.get(i);
  try{String result=perform(st);if(result!=null){report(result);if(st.action.equals("read")&&i==plan.size()-1)return;}handler.postDelayed(()->next(plan,i+1,token),st.action.equals("open")?2200:1000);}
  catch(Exception e){report("Stopped at step "+(i+1)+": "+e.getMessage());}
 }
 static boolean accessAction(String a){return Arrays.asList("home","back","recents","notifications","scroll","read","tap","type","fill").contains(a);}
 static void launch(Context c, Planner.Step st){
  Intent intent=null;
  switch(st.action){
   case "open": {
    PackageManager pm=c.getPackageManager();List<ResolveInfo> apps=pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
    ArrayList<ResolveInfo> matches=new ArrayList<>();
    for(ResolveInfo a:apps)if(a.loadLabel(pm).toString().equalsIgnoreCase(st.arg)||a.activityInfo.packageName.equalsIgnoreCase(st.arg))matches.add(a);
    if(matches.size()!=1)throw new IllegalArgumentException(matches.isEmpty()?"App not found. Use its exact launcher name.":"More than one matching app.");
    ResolveInfo info=matches.get(0);intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(new ComponentName(info.activityInfo.packageName,info.activityInfo.name));break;}
   case "settings":String key=st.arg.toLowerCase(Locale.ROOT);intent=new Intent(key.contains("bluetooth")?Settings.ACTION_BLUETOOTH_SETTINGS:key.contains("wifi")||key.contains("wi-fi")?Settings.ACTION_WIFI_SETTINGS:key.contains("accessibility")?Settings.ACTION_ACCESSIBILITY_SETTINGS:Settings.ACTION_SETTINGS);break;
   case "youtube":intent=new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.youtube.com/results?search_query="+Uri.encode(st.arg)));break;
   case "search":intent=new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com/search?q="+Uri.encode(st.arg)));break;
   default:throw new IllegalArgumentException("Enable ASH screen controls first.");
  }
  c.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 }
 private String perform(Planner.Step st){
  switch(st.action){
   case "home":if(!performGlobalAction(GLOBAL_ACTION_HOME))throw new IllegalStateException("Home unavailable");return null;
   case "back":if(!performGlobalAction(GLOBAL_ACTION_BACK))throw new IllegalStateException("Back unavailable");return null;
   case "recents":if(!performGlobalAction(GLOBAL_ACTION_RECENTS))throw new IllegalStateException("Recents unavailable");return null;
   case "notifications":if(!performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS))throw new IllegalStateException("Notifications unavailable");return null;
   case "scroll":case "read":case "tap":case "type":case "fill":return screen(st);
   default:launch(this,st);return null;
  }
 }
 private String screen(Planner.Step st){
  if(((android.app.KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked())throw new IllegalStateException("Unlock the phone yourself");
  AccessibilityNodeInfo root=getRootInActiveWindow();
  if(root==null)throw new IllegalStateException("No accessible screen");
  String pkg=String.valueOf(root.getPackageName()).toLowerCase(Locale.ROOT);
  if(pkg.equals(getPackageName())||pkg.contains("systemui")||pkg.contains("permissioncontroller")||pkg.contains("settings")||pkg.contains("bank")||pkg.contains("payment")||pkg.contains("wallet")||pkg.contains("authenticator")||pkg.contains("paytm")||pkg.contains("phonepe")||pkg.contains("gpay")||pkg.contains("google.android.apps.nbu.paisa"))throw new IllegalStateException("Protected or assistant screen: operate manually");
  ArrayList<AccessibilityNodeInfo> nodes=new ArrayList<>();ArrayDeque<AccessibilityNodeInfo> q=new ArrayDeque<>();q.add(root);boolean password=false;
  while(!q.isEmpty()&&nodes.size()<700){AccessibilityNodeInfo n=q.remove();nodes.add(n);if(n.isPassword())password=true;for(int j=0;j<n.getChildCount();j++){AccessibilityNodeInfo child=n.getChild(j);if(child!=null)q.add(child);}}
  if(password||!q.isEmpty())throw new IllegalStateException("Protected or too complex screen");
  if(st.action.equals("read")){
   LinkedHashSet<String> words=new LinkedHashSet<>();for(AccessibilityNodeInfo n:nodes){if(!n.isVisibleToUser()||n.isEditable())continue;CharSequence a=n.getText();if(a!=null&&!a.toString().trim().isEmpty())words.add(a.toString());}
   String out=String.join(" • ",words);return out.isEmpty()?"No accessible text":out.substring(0,Math.min(out.length(),350));
  }
  if(st.action.equals("type")||st.action.equals("fill")){
   AccessibilityNodeInfo n=null;String value=st.arg;
   if(st.action.equals("fill")){String[] parts=st.arg.split("\n",2);value=parts[1];for(AccessibilityNodeInfo item:nodes){if(!item.isVisibleToUser()||!item.isEditable())continue;if(parts[0].equalsIgnoreCase(String.valueOf(item.getHintText()))||parts[0].equalsIgnoreCase(String.valueOf(item.getContentDescription()))){if(n!=null)throw new IllegalStateException("Multiple matching fields");n=item;}}}
   else n=root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
   if(n==null||!n.isEditable()||n.isPassword())throw new IllegalStateException("Focus an ordinary text field first");
   String field=(String.valueOf(n.getHintText())+" "+String.valueOf(n.getContentDescription())+" "+String.valueOf(n.getViewIdResourceName())).toLowerCase(Locale.ROOT);
   if(field.matches(".*(password|passcode|otp|cvv|card number|security code|pin code|one.time).*"))throw new IllegalStateException("Sensitive field: enter manually");
   Bundle b=new Bundle();b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value);
   if(!n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b))throw new IllegalStateException("Field rejected text");
   return null;
  }
  if(st.action.equals("scroll")){int action=st.arg.equals("down")?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD;for(AccessibilityNodeInfo n:nodes)if(n.isVisibleToUser()&&n.isScrollable()&&n.performAction(action))return null;throw new IllegalStateException("No scrollable control");}
  ArrayList<AccessibilityNodeInfo> found=new ArrayList<>();
  for(AccessibilityNodeInfo n:nodes){if(!n.isVisibleToUser())continue;String t=String.valueOf(n.getText()),d=String.valueOf(n.getContentDescription());if(t.equalsIgnoreCase(st.arg)||d.equalsIgnoreCase(st.arg)){AccessibilityNodeInfo target=n;while(target!=null&&!target.isClickable())target=target.getParent();if(target!=null&&!found.contains(target))found.add(target);}}
  if(found.size()!=1)throw new IllegalStateException(found.isEmpty()?"No exact tappable label":"Multiple matches; tap manually");
  if(!found.get(0).performAction(AccessibilityNodeInfo.ACTION_CLICK))throw new IllegalStateException("Tap rejected");
  return null;
 }
}
