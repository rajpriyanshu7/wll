package com.ash.assistant;
import android.app.*;import android.os.*;import android.content.*;
public class Assist extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);if(!getSystemService(KeyguardManager.class).isDeviceLocked())startActivity(new Intent(this,VoiceActivity.class).putExtra("floating",true));finish();}
}
