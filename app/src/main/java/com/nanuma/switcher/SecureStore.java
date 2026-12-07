package com.nanuma.switcher;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Encrypted local account vault. AES-256-GCM key is kept in Android Keystore. */
public final class SecureStore {
    private static final String ALIAS="NanUmaVaultKey";
    private static final String FILE="accounts.vault";
    private SecureStore() {}

    private static SecretKey getKey() throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore"); ks.load(null);
        if (ks.containsAlias(ALIAS)) return (SecretKey)ks.getKey(ALIAS,null);
        KeyGenerator kg=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256).build());
        return kg.generateKey();
    }
    public static synchronized List<Account> load(Context c) throws Exception {
        File f=new File(c.getFilesDir(),FILE); List<Account> out=new ArrayList<>();
        if(!f.exists()) return out;
        String[] parts=new String(java.nio.file.Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8).split("\\.",2);
        if(parts.length!=2) throw new IllegalStateException("加密資料格式錯誤");
        byte[] iv=Base64.decode(parts[0],Base64.NO_WRAP), encrypted=Base64.decode(parts[1],Base64.NO_WRAP);
        Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.DECRYPT_MODE,getKey(),new GCMParameterSpec(128,iv));
        JSONArray arr=new JSONArray(new String(cipher.doFinal(encrypted),StandardCharsets.UTF_8));
        for(int i=0;i<arr.length();i++) out.add(Account.fromJson(arr.getJSONObject(i)));
        return out;
    }
    public static synchronized void save(Context c,List<Account> accounts) throws Exception {
        JSONArray arr=new JSONArray(); for(Account a:accounts) arr.put(a.toJson());
        Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.ENCRYPT_MODE,getKey());
        byte[] encrypted=cipher.doFinal(arr.toString().getBytes(StandardCharsets.UTF_8));
        String packed=Base64.encodeToString(cipher.getIV(),Base64.NO_WRAP)+"."+Base64.encodeToString(encrypted,Base64.NO_WRAP);
        java.nio.file.Files.write(new File(c.getFilesDir(),FILE).toPath(),packed.getBytes(StandardCharsets.UTF_8));
    }
}
