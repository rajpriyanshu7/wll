package com.ash.assistant;
import android.content.*;import android.security.keystore.*;import android.util.Base64;import java.security.*;import javax.crypto.*;import javax.crypto.spec.*;
class Vault{
 SharedPreferences prefs; SecretKey key;
 Vault(Context c)throws Exception{
 prefs=c.getSharedPreferences("private2",0);
 KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
 if(!ks.containsAlias("ash2")){KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder("ash2",3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());g.generateKey();}
 key=(SecretKey)ks.getKey("ash2",null);
 }
 String get(String name)throws Exception{
 String data=prefs.getString(name,"");if(data.isEmpty())return "";
 String[] p=data.split(":");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(2,key,new GCMParameterSpec(128,Base64.decode(p[0],2)));c.updateAAD(name.getBytes());return new String(c.doFinal(Base64.decode(p[1],2)),"UTF-8");
 }
 void save(String name,String value)throws Exception{
 Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(1,key);c.updateAAD(name.getBytes());prefs.edit().putString(name,Base64.encodeToString(c.getIV(),2)+":"+Base64.encodeToString(c.doFinal(value.getBytes("UTF-8")),2)).apply();
 }
}
