package com.ash.assistant;
import android.app.*;import android.os.*;import android.view.*;import android.widget.*;import android.speech.tts.*;import org.json.*;import java.io.*;import java.net.*;
public class Chat extends Activity{
 Vault vault;JSONArray log;LinearLayout feed;ScrollView scroll;EditText input;Spinner mode;Button send;TextView state;TextToSpeech speech;boolean ready;
 public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(8192);
 try{vault=new Vault(this);String saved=vault.get("history");log=new JSONArray(saved.isEmpty()?"[]":saved);}catch(Exception e){Toast.makeText(this,"Private storage unavailable",1).show();finish();return;}
 speech=new TextToSpeech(this,s->ready=s==0);
 LinearLayout page=Ui.column(this);page.setPadding(40,115,40,95);setContentView(page);
 LinearLayout top=new LinearLayout(this);top.addView(Ui.text(this,"ASH   /   Chat",23,Ui.INK),new LinearLayout.LayoutParams(0,-2,1));Button settings=Ui.button(this,"Keys",false);top.addView(settings);settings.setOnClickListener(v->keys());Button clear=Ui.button(this,"Clear",false);top.addView(clear);clear.setOnClickListener(v->{if(send.isEnabled())new AlertDialog.Builder(this).setMessage("Erase local conversation?").setNegativeButton("Keep",null).setPositiveButton("Erase",(d,i)->{log=new JSONArray();vault.prefs.edit().remove("history").apply();render();}).show();});Ui.add(page,top,0);
 mode=new Spinner(this);mode.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Auto • Groq → NVIDIA","Groq","NVIDIA","Web • Groq search"}));Ui.add(page,mode,10);
 Ui.add(page,Ui.text(this,"Send shares your message and up to 10 recent messages with the selected service. Auto can use both.",13,Ui.MUTED),6);
 scroll=new ScrollView(this);feed=Ui.column(this);scroll.addView(feed);page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 state=Ui.text(this,"",14,Ui.ACCENT);Ui.add(page,state,5);input=new EditText(this);input.setHint("Ask Ash…");input.setMaxLines(4);input.setText(getIntent().getStringExtra("draft"));Ui.add(page,input,5);
 send=Ui.button(this,"Send",true);Ui.add(page,send,6);send.setOnClickListener(v->submit());render();}
 void render(){feed.removeAllViews();if(log.length()==0)Ui.add(feed,Ui.text(this,"What's on your mind?",24,Ui.INK),36);
 for(int i=0;i<log.length();i++){JSONObject o=log.optJSONObject(i);boolean me=o.optString("role").equals("user");TextView t=Ui.text(this,(me?"YOU":"ASH")+"\n"+o.optString("content"),16,Ui.INK);t.setTextIsSelectable(true);t.setAutoLinkMask(1);t.setBackground(Ui.bg(me?0xff332e57:Ui.PANEL,38));Ui.pad(t,15);Ui.add(feed,t,10);}scroll.post(()->scroll.fullScroll(130));}
 void keys(){LinearLayout l=Ui.column(this);Ui.pad(l,16);EditText[] a=new EditText[4];String[] names={"Groq","NVIDIA","Groq model","NVIDIA model"};
 for(int j=0;j<4;j++){a[j]=new EditText(this);a[j].setHint(names[j]);if(j<2)a[j].setInputType(129);try{a[j].setText(vault.get(names[j]));}catch(Exception ignored){}Ui.add(l,a[j],6);}
 AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Provider settings").setView(l).setMessage("Leave models blank for defaults. Clear a key to remove it. Provider usage may incur charges.").setNegativeButton("Cancel",null).setPositiveButton("Save",(d,i)->{try{for(int j=0;j<4;j++)vault.save(names[j],a[j].getText().toString().trim());state.setText("Settings saved");}catch(Exception e){state.setText("Storage error");}}).create();dialog.getWindow().addFlags(8192);dialog.show();}
 JSONObject msg(String role,String content)throws Exception{return new JSONObject().put("role",role).put("content",content);}
 String ask(String provider,String q,boolean web)throws Exception{
 String key=vault.get(provider);if(key.isEmpty())throw new IOException("Missing "+provider+" key");
 boolean g=provider.equals("Groq");String model=vault.get(provider+" model");if(model.isEmpty()||web)model=g?(web?"openai/gpt-oss-120b":"openai/gpt-oss-20b"):"nvidia/nemotron-3.5-super-vl-120b-a12b";
 JSONArray messages=new JSONArray().put(msg("system","You are Ash, Priyanshu’s friendly, concise assistant. Reply naturally in English or Hinglish. You cannot operate the phone from chat. "+(web?"Search the live web and include source URLs.":"")));
 for(int i=Math.max(0,log.length()-10);i<log.length();i++)messages.put(log.get(i));messages.put(msg("user",q));
 JSONObject body=new JSONObject().put("model",model).put("messages",messages).put("stream",!web);
 if(web)body.put("tools",new JSONArray().put(new JSONObject().put("type","browser_search")));
 HttpURLConnection c=(HttpURLConnection)new URL(g?"https://api.groq.com/openai/v1/chat/completions":"https://integrate.api.nvidia.com/v1/chat/completions").openConnection();
 try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(9000);c.setReadTimeout(60000);c.setRequestMethod("POST");c.setRequestProperty("Authorization","Bearer "+key);c.setRequestProperty("Content-Type","application/json");c.setDoOutput(true);try(OutputStream out=c.getOutputStream()){out.write(body.toString().getBytes("UTF-8"));}
 if(c.getResponseCode()!=200)throw new IOException(provider+" HTTP "+c.getResponseCode());
 StringBuilder text=new StringBuilder();try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){String s;while((s=r.readLine())!=null){if(web){text.append(s);continue;}if(!s.startsWith("data:"))continue;s=s.substring(5).trim();if(s.equals("[DONE]"))break;JSONArray choices=new JSONObject(s).optJSONArray("choices");if(choices==null||choices.length()==0)continue;JSONObject delta=choices.getJSONObject(0).optJSONObject("delta");if(delta!=null&&!delta.isNull("content")){text.append(delta.optString("content"));String draft=text.toString();runOnUiThread(()->state.setText(draft.substring(Math.max(0,draft.length()-160))));}}}
 if(web)return new JSONObject(text.toString()).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
 if(text.length()==0)throw new IOException("Empty reply");return text.toString();
 }finally{c.disconnect();}}
 void submit(){String q=input.getText().toString().trim();if(q.isEmpty())return;int i=mode.getSelectedItemPosition();send.setEnabled(false);input.setEnabled(false);state.setText("Thinking…");
 new Thread(()->{try{String provider=i==2?"NVIDIA":"Groq";String result;try{result=ask(provider,q,i==3);}catch(Exception e){if(i!=0||vault.get("NVIDIA").isEmpty())throw e;provider="NVIDIA";result=ask(provider,q,false);}
 log.put(msg("user",q)).put(msg("assistant",result));while(log.length()>200)log.remove(0);vault.save("history",log.toString());String answer=result,label=provider;runOnUiThread(()->{input.setText("");render();state.setText(label);if(ready&&hasWindowFocus()&&getSharedPreferences("ash",0).getBoolean("speak",false))speech.speak(answer.substring(0,Math.min(3500,answer.length())),0,null,"chat");});
 }catch(Exception e){runOnUiThread(()->state.setText(e instanceof IOException?e.getMessage():"Check provider settings"));}finally{runOnUiThread(()->{send.setEnabled(true);input.setEnabled(true);});}}).start();}
 protected void onDestroy(){if(speech!=null)speech.shutdown();super.onDestroy();}
}
