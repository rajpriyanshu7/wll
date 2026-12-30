package com.ash.assistant;
import android.Manifest;import android.app.*;import android.content.*;import android.content.pm.PackageManager;import android.media.*;import android.os.*;import android.speech.*;import android.view.*;import android.widget.*;import java.io.*;import java.util.*;import org.json.*;import android.webkit.*;

public class VoiceActivity extends Activity{
 private EditText command; private Button mic,review; private TextView status; private Ui.Orb orb;
 private volatile boolean recording=false,closed=false,busy=false;private AudioRecord recorder;private SpeechRecognizer recognizer;private final Handler handler=new Handler(Looper.getMainLooper());
 private boolean androidSpeech;private boolean floating;
 @Override public void onCreate(Bundle b){super.onCreate(b);floating=getIntent().getBooleanExtra("floating",false);androidSpeech=getSharedPreferences("ash",0).getBoolean("androidSpeech",false);
  getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
  LinearLayout base=Ui.column(this);base.setGravity(Gravity.BOTTOM);base.setPadding(Ui.dp(this,10),Ui.dp(this,42),Ui.dp(this,10),Ui.dp(this,38));
  ScrollView scroll=new ScrollView(this);LinearLayout card=Ui.column(this);Ui.pad(card,22);card.setBackground(Ui.bg(Ui.BG,Ui.dp(this,26)));scroll.addView(card);base.addView(scroll,new LinearLayout.LayoutParams(-1,-2));setContentView(base);
  Ui.add(card,Ui.text(this,"ASH   /   VOICE COMMAND",13,Ui.ACCENT),0);orb=new Ui.Orb(this);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(Ui.dp(this,110),Ui.dp(this,110));p.gravity=Gravity.CENTER;card.addView(orb,p);
  status=Ui.text(this,androidSpeech?"Android on-device recognition":"TinyASR · offline • tap to record",14,Ui.MUTED);status.setGravity(Gravity.CENTER);Ui.add(card,status,4);
  mic=Ui.button(this,"Start microphone",true);Ui.add(card,mic,10);mic.setOnClickListener(v->micAction());orb.setOnClickListener(v->micAction());
  command=new EditText(this);command.setTextColor(Ui.INK);command.setHintTextColor(Ui.MUTED);command.setHint("e.g. Instagram kholo");command.setTextSize(16);command.setMinLines(2);command.setMaxLines(5);command.setBackground(Ui.bg(Ui.PANEL,Ui.dp(this,12)));Ui.pad(command,14);Ui.add(card,command,14);String example=getIntent().getStringExtra("example");if(example!=null)command.setText(example);
  review=Ui.button(this,"Review action plan",false);Ui.add(card,review,12);review.setOnClickListener(v->preview());
  Button ask=Ui.button(this,"Continue in chat",false);Ui.add(card,ask,8);ask.setOnClickListener(v->{if(!busy){startActivity(new Intent(this,Chat.class).putExtra("draft",command.getText().toString()));finish();}});
  Button cancel=Ui.button(this,"Cancel",false);Ui.add(card,cancel,8);cancel.setOnClickListener(v->finish());card.setFocusableInTouchMode(true);card.requestFocus();
  if(getIntent().getBooleanExtra("listen",false))mic.post(()->micAction());
 }
 void micAction(){stopService(new Intent(this,Wake.class));if(recording){recording=false;mic.setEnabled(false);status.setText("Transcribing locally…");return;}if(busy)return;if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},12);return;}if(androidSpeech)androidRecognize();else tinyRecord();}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==12&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)micAction();else status.setText("Microphone unavailable; type instead.");}
 void setBusy(boolean b,String message){busy=b;mic.setText(b?"Recording — tap to stop":"Start microphone");orb.active=b;orb.invalidate();status.setText(message);review.setEnabled(!b);mic.setEnabled(true);}
 void tinyRecord(){
  setBusy(true,"Listening… tap again or wait 10 seconds");recording=true;
  new Thread(()->{AudioRecord ar=null;
   try{
    int size=AudioRecord.getMinBufferSize(16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
    if(size<0)throw new IOException("Microphone format unavailable");
    ar=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(size,4096));recorder=ar;
    if(ar.getState()!=AudioRecord.STATE_INITIALIZED)throw new IOException("Microphone unavailable");
    ar.startRecording();ByteArrayOutputStream pcm=new ByteArrayOutputStream();byte[] buf=new byte[2048];long until=SystemClock.elapsedRealtime()+10000;
    while(recording&&!closed&&SystemClock.elapsedRealtime()<until){int n=ar.read(buf,0,buf.length);if(n>0)pcm.write(buf,0,n);else if(n<0)throw new IOException("Microphone read failed");}
    recording=false;ar.stop();ar.release();ar=null;recorder=null;if(closed)return;
    runOnUiThread(()->{status.setText("Transcribing on your device…");mic.setEnabled(false);});
    byte[] data=pcm.toByteArray();if(data.length<8000)throw new IOException("Recording too short");
    runOnUiThread(()->recognize(data));
   }catch(Exception e){fail(e.toString());}finally{recording=false;if(ar!=null)ar.release();}
  }).start();
 }
 WebView engine;
 void recognize(byte[] data){
  if(closed)return;
  engine=new WebView(this);engine.getSettings().setJavaScriptEnabled(true);engine.getSettings().setAllowFileAccess(false);engine.getSettings().setAllowContentAccess(false);
  engine.addJavascriptInterface(this,"Android");
  engine.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest req){return true;}
   public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest req){
    String n=req.getUrl().getLastPathSegment();
    if("ash.invalid".equals(req.getUrl().getHost())&&Arrays.asList("audio","asr.js","asr.html","tinyasr.wasm","en-ru-uk.tzf","hi-mr-ur.tzf","silero_vad.onnx").contains(n))try{
     return new WebResourceResponse(n.endsWith("html")?"text/html":n.endsWith("js")?"application/javascript":"application/octet-stream",null,n.equals("audio")?new ByteArrayInputStream(data):getAssets().open(n));}catch(Exception ignored){}
    return new WebResourceResponse("text/plain",null,null);
   }
  });
  engine.loadUrl("https://ash.invalid/asr.html#"+(getSharedPreferences("ash",0).getBoolean("hindi",false)?"hi":"en"));
  handler.postDelayed(()->fail("Timed out"),45000);
 }
 @JavascriptInterface public void done(String t){finishAudio(t,t.isEmpty()?"No speech detected":"Check the transcript");}
 @JavascriptInterface public void fail(String t){finishAudio("","TinyASR • "+t);}
 void finishAudio(String t,String m){runOnUiThread(()->{if(!closed){handler.removeCallbacksAndMessages(null);if(engine!=null){engine.destroy();engine=null;}command.setText(t);setBusy(false,m);}});}
  void androidRecognize(){
  if(!SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){status.setText("Offline Android speech isn't installed. Use TinyASR or typing.");return;}
  setBusy(true,"Listening with Android offline recognition");mic.setEnabled(false);
  try{recognizer=SpeechRecognizer.createOnDeviceSpeechRecognizer(this);recognizer.setRecognitionListener(new RecognitionListener(){
    public void onReadyForSpeech(Bundle b){}public void onBeginningOfSpeech(){}public void onRmsChanged(float v){}public void onBufferReceived(byte[] b){}public void onEndOfSpeech(){status.setText("Recognizing…");}public void onError(int error){setBusy(false,"Offline recognition error "+error+". Try TinyASR or type.");destroyRecognizer();}
    public void onResults(Bundle b){ArrayList<String> r=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(r!=null&&!r.isEmpty())command.setText(r.get(0));setBusy(false,"Review the transcript before executing.");destroyRecognizer();}
    public void onPartialResults(Bundle b){}public void onEvent(int n,Bundle b){}
   });Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-IN").putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);recognizer.startListening(i);
  }catch(Exception e){setBusy(false,"Offline speech unavailable.");destroyRecognizer();}
 }
 void destroyRecognizer(){if(recognizer!=null){recognizer.destroy();recognizer=null;}}
 void preview(){
  final List<Planner.Step> steps;try{steps=Planner.parse(command.getText().toString());}catch(Exception e){status.setText(e.getMessage());return;}
  boolean requires=false;StringBuilder msg=new StringBuilder();for(int i=0;i<steps.size();i++){Planner.Step s=steps.get(i);requires|=ControlService.accessAction(s.action);msg.append(i+1).append(". ").append(s.toString()).append("\n");}
  if((requires||steps.size()>1)&&ControlService.live==null){status.setText("Enable ASH screen controls for this plan first.");return;}
  if(requires&&!floating&&!steps.get(0).action.equals("open")&&!steps.get(0).action.equals("home")&&!steps.get(0).action.equals("recents")&&!steps.get(0).action.equals("notifications")){status.setText("For screen commands, open the target app and tap its floating ASH orb.");return;}
  msg.append("\nScreen taps and typing may change the target app. Check every step. Search commands send the query to your browser. ASH never bypasses locks.");
  new AlertDialog.Builder(this).setTitle("Confirm action plan").setMessage(msg.toString()).setNegativeButton("Cancel",null).setPositiveButton("Execute",(d,w)->{
   ControlService service=ControlService.live;if(service!=null){finish();service.run(steps);}else{try{ControlService.launch(this,steps.get(0));finish();}catch(Exception e){status.setText(e.getMessage());}}
  }).show();
 }
 @Override protected void onStop(){recording=false;super.onStop();}
 @Override protected void onDestroy(){closed=true;if(engine!=null)engine.destroy();recording=false;destroyRecognizer();handler.removeCallbacksAndMessages(null);super.onDestroy();}
}
