package com.ash.assistant;
import android.app.*;import android.os.*;import android.content.*;import android.speech.*;import java.util.*;
public class Wake extends Service implements RecognitionListener{
 Handler h=new Handler(Looper.getMainLooper());SpeechRecognizer sr;NotificationManager nm;boolean ended;int errors;
 public IBinder onBind(Intent i){return null;}
 Notification note(boolean hit){
 PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,VoiceActivity.class).putExtra("floating",true).putExtra("listen",true),PendingIntent.FLAG_IMMUTABLE);
 PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,Wake.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
 Notification.Builder b=new Notification.Builder(this,"ashWake").setSmallIcon(getApplicationInfo().icon).setContentTitle(hit?"ASH heard you":"Listening for Hey Ash").setContentText(hit?"Tap to speak your command":"On-device • 15 minute session").setContentIntent(open).setAutoCancel(hit).setOngoing(!hit);
 if(!hit)b.addAction(new Notification.Action.Builder(null,"Stop",stop).build());return b.build();}
 public int onStartCommand(Intent i,int f,int id){
 if("stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
 if(sr!=null)return START_NOT_STICKY;
 nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("ashWake","Voice activation",4));startForeground(71,note(false));
 try{sr=SpeechRecognizer.createOnDeviceSpeechRecognizer(this);sr.setRecognitionListener(this);listen();h.postDelayed(()->stopSelf(),900000);}catch(Exception e){stopSelf();}return START_NOT_STICKY;}
 void listen(){if(!ended)try{sr.startListening(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,"free_form").putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-IN").putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true));}catch(Exception e){stopSelf();}}
 public void onResults(Bundle b){if(ended)return;errors=0;ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
 if(a!=null&&!a.isEmpty()&&a.get(0).matches("(?i)^((hey|hello) )?ash[.!?, ]*$")){ended=true;nm.notify(72,note(true));stopSelf();}else h.postDelayed(this::listen,800);}
 public void onError(int e){if(e!=6&&e!=7&&++errors>=3)stopSelf();else h.postDelayed(this::listen,1400);}
 public void onDestroy(){ended=true;h.removeCallbacksAndMessages(null);if(sr!=null)sr.destroy();super.onDestroy();}
 public void onReadyForSpeech(Bundle b){}public void onBeginningOfSpeech(){}public void onRmsChanged(float f){}public void onBufferReceived(byte[] a){}public void onEndOfSpeech(){}public void onPartialResults(Bundle b){}public void onEvent(int e,Bundle b){}
}
