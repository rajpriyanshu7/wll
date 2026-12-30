package com.ash.assistant;
import android.app.*;import android.content.*;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
public class MainActivity extends Activity{
 TextView status;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Ui.BG);getWindow().setNavigationBarColor(Ui.BG);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout page=Ui.column(this);page.setBackgroundColor(Ui.BG);Ui.pad(page,20);page.setPadding(Ui.dp(this,20),Ui.dp(this,48),Ui.dp(this,20),Ui.dp(this,48));scroll.addView(page);setContentView(scroll);
  TextView brand=Ui.text(this,"A S H",30,Ui.INK);brand.setTypeface(null,1);Ui.add(page,brand,0);
  Ui.add(page,Ui.text(this,"Your phone, by voice.",17,Ui.MUTED),4);
  Ui.Orb orb=new Ui.Orb(this);LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(Ui.dp(this,172),Ui.dp(this,172));op.gravity=Gravity.CENTER;op.topMargin=Ui.dp(this,16);page.addView(orb,op);orb.setOnClickListener(v->voice());
  Button speak=Ui.button(this,"Speak or type a command",true);Ui.add(page,speak,8);speak.setOnClickListener(v->voice());
  Button chat=Ui.button(this,"Chat   /   Web   /   API keys",false);Ui.add(page,chat,9);chat.setOnClickListener(v->startActivity(new Intent(this,Chat.class)));
  Switch hi=new Switch(this);hi.setText("Hindi • TinyASR");hi.setTextColor(Ui.INK);hi.setChecked(getSharedPreferences("ash",0).getBoolean("hindi",false));Ui.add(page,hi,16);hi.setOnCheckedChangeListener((a,c)->getSharedPreferences("ash",0).edit().putBoolean("hindi",c).apply());
  Button assist=Ui.button(this,"Choose default assistant",false);Ui.add(page,assist,10);assist.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_VOICE_INPUT_SETTINGS));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}});
  Button wake=Ui.button(this,"Hey Ash   ·   Listen for 15 min",false);Ui.add(page,wake,8);wake.setOnClickListener(v->{if(!android.speech.SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){status.setText("Install Android offline speech for wake sessions");return;}if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0||(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)){requestPermissions(Build.VERSION.SDK_INT>=33?new String[]{"android.permission.RECORD_AUDIO","android.permission.POST_NOTIFICATIONS"}:new String[]{"android.permission.RECORD_AUDIO"},77);status.setText("After allowing, tap Listen again");return;}startForegroundService(new Intent(this,Wake.class));status.setText("Say Hey Ash, then tap the notification. Stop from notifications.");});
  status=Ui.text(this,"",14,Ui.ACCENT);Ui.add(page,status,18);
  Button access=Ui.button(this,"Enable screen controls",false);Ui.add(page,access,10);access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
  Switch floating=new Switch(this);floating.setText("Floating voice orb");floating.setTextColor(Ui.INK);floating.setChecked(getSharedPreferences("ash",0).getBoolean("orb",true));Ui.add(page,floating,14);floating.setOnCheckedChangeListener((a,c)->{getSharedPreferences("ash",0).edit().putBoolean("orb",c).apply();if(ControlService.live!=null)ControlService.live.refreshOrb();});
  Switch voice=new Switch(this);voice.setText("Speak action feedback");voice.setTextColor(Ui.INK);voice.setChecked(getSharedPreferences("ash",0).getBoolean("speak",false));Ui.add(page,voice,12);voice.setOnCheckedChangeListener((a,c)->getSharedPreferences("ash",0).edit().putBoolean("speak",c).apply());
  Ui.add(page,Ui.text(this,"VOICE ENGINE",12,Ui.ACCENT),25);
  RadioGroup engines=new RadioGroup(this);String[] names={"TinyASR • English or Hindi","Android • on-device speech"};for(int i=0;i<2;i++){RadioButton r=new RadioButton(this);r.setId(100+i);r.setText(names[i]);r.setTextColor(Ui.INK);engines.addView(r);}engines.check(getSharedPreferences("ash",0).getBoolean("androidSpeech",false)?101:100);engines.setOnCheckedChangeListener((g,id)->getSharedPreferences("ash",0).edit().putBoolean("androidSpeech",id==101).apply());Ui.add(page,engines,4);
  Ui.add(page,Ui.text(this,"TRY SAYING",12,Ui.ACCENT),25);
  for(String example:new String[]{"Open YouTube","Instagram kholo","Open Chrome then scroll down","Type hello there","Fill Name with Priyanshu","Go home","Search YouTube for JEE physics","Read screen"}){TextView t=Ui.text(this,example,15,Ui.INK);Ui.pad(t,13);t.setBackground(Ui.bg(Ui.PANEL,Ui.dp(this,12)));Ui.add(page,t,7);t.setOnClickListener(v->startActivity(new Intent(this,VoiceActivity.class).putExtra("example",example)));}
  Ui.add(page,Ui.text(this,"Speech stays local. Chat sends text and recent turns to your chosen provider. Screen controls require explicit enablement; each command is reviewed before execution. Use the orb from your target app for typing, scrolling or reading.",13,Ui.MUTED),22);
  Button stop=Ui.button(this,"Stop current plan",false);Ui.add(page,stop,14);stop.setOnClickListener(v->{if(ControlService.live!=null)ControlService.live.cancel();Toast.makeText(this,"Stopped",0).show();});
 }
 void voice(){startActivity(new Intent(this,VoiceActivity.class));}
 @Override public void onResume(){super.onResume();if(status!=null)status.setText((ControlService.live!=null?"● Screen controls connected":"○ Screen controls off")+"   •   "+ControlService.last);}
}
