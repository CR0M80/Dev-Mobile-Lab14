package com.example.securestoragelabjava.prefs;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import java.io.IOException;
import java.security.GeneralSecurityException;

public final class SecurePrefs {
    private static final String SECURE_PREFS_NAME = "ultra_secure_vault";
    private static final String KEY_SECRET_TOKEN = "secret_auth_token";

    private final SharedPreferences encryptedPrefs;

    public SecurePrefs(Context context) throws GeneralSecurityException, IOException {
        MasterKey masterKey = new MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        this.encryptedPrefs = EncryptedSharedPreferences.create(
                context,
                SECURE_PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
    }

    public void saveToken(String token) {
        encryptedPrefs.edit().putString(KEY_SECRET_TOKEN, token).apply();
    }

    public String getToken() {
        return encryptedPrefs.getString(KEY_SECRET_TOKEN, "");
    }

    public void clear() {
        encryptedPrefs.edit().clear().apply();
    }
    
    public boolean hasToken() {
        return encryptedPrefs.contains(KEY_SECRET_TOKEN) && !getToken().isEmpty();
    }
}
