package com.java.kalkulatorkeuangan.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ProfileRepository {
    private static final String FALLBACK_PREFS = "ArtosProfileFallback";
    private final Context appContext;
    private final String dbPath;
    private final AuthRepository authRepository;

    public ProfileRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.dbPath = ArtosCoreBridge.getDatabasePath(appContext);
        this.authRepository = new AuthRepository(appContext);
        ArtosCoreBridge.nativeInitDb(dbPath);
    }

    public ArtosModels.UserProfile getProfile() {
        String activeUsername = authRepository.getSession().username;
        SharedPreferences prefs = appContext.getSharedPreferences(FALLBACK_PREFS, Context.MODE_PRIVATE);

        try {
            String raw = ArtosCoreBridge.nativeGetUserProfile(dbPath);
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONObject d = root.getJSONObject("data");
                if (prefs.getBoolean("pending_sync", false)) {
                    ArtosModels.UserProfile synced = saveToRust(
                            prefs.getString("full_name", activeUsername),
                            prefs.getString("email", ""),
                            prefs.getString("phone", ""),
                            prefs.getString("occupation", ""),
                            prefs.getString("bio", ""),
                            prefs.getString("avatar_path", ""),
                            activeUsername
                    );
                    if (synced != null) {
                        prefs.edit().putBoolean("pending_sync", false).apply();
                        return synced;
                    }
                }
                String uname = d.optString("username", activeUsername);
                String fullName = d.optString("full_name", uname);
                return new ArtosModels.UserProfile(
                        uname,
                        fullName.isEmpty() ? uname : fullName,
                        d.optString("email", ""),
                        d.optString("phone", ""),
                        d.optString("occupation", ""),
                        d.optString("bio", ""),
                        d.optString("avatar_path", "")
                );
            }
        } catch (UnsatisfiedLinkError | JSONException ignored) {
        }

        String fallbackName = prefs.getString("full_name", activeUsername);
        return new ArtosModels.UserProfile(
                activeUsername,
                (fallbackName == null || fallbackName.isEmpty()) ? activeUsername : fallbackName,
                prefs.getString("email", ""),
                prefs.getString("phone", ""),
                prefs.getString("occupation", ""),
                prefs.getString("bio", ""),
                prefs.getString("avatar_path", "")
        );
    }

    public ArtosModels.UserProfile updateProfile(
            String fullName,
            String email,
            String phone,
            String occupation,
            String bio,
            String avatarPath
    ) {
        String activeUsername = authRepository.getSession().username;
        String safeName = safe(fullName);
        String safeEmail = safe(email);
        String safePhone = safe(phone);
        String safeOccupation = safe(occupation);
        String safeBio = safe(bio);
        String safeAvatar = safe(avatarPath);

        SharedPreferences prefs = appContext.getSharedPreferences(FALLBACK_PREFS, Context.MODE_PRIVATE);
        prefs.edit()
                .putString("full_name", safeName)
                .putString("email", safeEmail)
                .putString("phone", safePhone)
                .putString("occupation", safeOccupation)
                .putString("bio", safeBio)
                .putString("avatar_path", safeAvatar)
                .apply();

        ArtosModels.UserProfile rustSaved = saveToRust(
                safeName, safeEmail, safePhone, safeOccupation, safeBio, safeAvatar, activeUsername
        );
        if (rustSaved != null) {
            prefs.edit().putBoolean("pending_sync", false).apply();
            return rustSaved;
        }

        prefs.edit().putBoolean("pending_sync", true).apply();
        return new ArtosModels.UserProfile(
                activeUsername,
                safeName.isEmpty() ? activeUsername : safeName,
                safeEmail,
                safePhone,
                safeOccupation,
                safeBio,
                safeAvatar
        );
    }

    private ArtosModels.UserProfile saveToRust(
            String fullName,
            String email,
            String phone,
            String occupation,
            String bio,
            String avatarPath,
            String fallbackUsername
    ) {
        try {
            String raw = ArtosCoreBridge.nativeUpdateUserProfile(
                    dbPath, fullName, email, phone, occupation, bio, avatarPath
            );
            JSONObject root = new JSONObject(raw);
            if (root.optBoolean("ok", false) && !root.isNull("data")) {
                JSONObject d = root.getJSONObject("data");
                String uname = d.optString("username", fallbackUsername);
                String fn = d.optString("full_name", uname);
                return new ArtosModels.UserProfile(
                        uname,
                        fn.isEmpty() ? uname : fn,
                        d.optString("email", ""),
                        d.optString("phone", ""),
                        d.optString("occupation", ""),
                        d.optString("bio", ""),
                        d.optString("avatar_path", "")
                );
            }
        } catch (UnsatisfiedLinkError | JSONException ignored) {
        }
        return null;
    }

    /**
     * Copies and downscales a gallery image URI to internal app storage (`512px` max side)
     * so profile avatars load instantaneously without OOM risk.
     */
    public String saveAvatarFromUri(Uri sourceUri, String previousAvatarPath) {
        if (sourceUri == null) {
            return previousAvatarPath == null ? "" : previousAvatarPath;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream boundsStream = appContext.getContentResolver().openInputStream(sourceUri)) {
                if (boundsStream == null) {
                    return previousAvatarPath == null ? "" : previousAvatarPath;
                }
                BitmapFactory.decodeStream(boundsStream, null, bounds);
            }

            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            int sampleSize = 1;
            while (maxDim / sampleSize > 1024) {
                sampleSize *= 2;
            }

            BitmapFactory.Options decodeOpts = new BitmapFactory.Options();
            decodeOpts.inSampleSize = sampleSize;
            Bitmap decoded;
            try (InputStream imgStream = appContext.getContentResolver().openInputStream(sourceUri)) {
                if (imgStream == null) {
                    return previousAvatarPath == null ? "" : previousAvatarPath;
                }
                decoded = BitmapFactory.decodeStream(imgStream, null, decodeOpts);
            }
            if (decoded == null) {
                return previousAvatarPath == null ? "" : previousAvatarPath;
            }

            Bitmap scaled = scaleDownBitmap(decoded, 512);
            File avatarDir = new File(appContext.getFilesDir(), "avatars");
            if (!avatarDir.exists()) {
                avatarDir.mkdirs();
            }
            File outFile = new File(avatarDir, "avatar_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos);
            }

            if (previousAvatarPath != null && !previousAvatarPath.isEmpty()) {
                File oldFile = new File(previousAvatarPath);
                if (oldFile.exists() && oldFile.getAbsolutePath().startsWith(avatarDir.getAbsolutePath())) {
                    oldFile.delete();
                }
            }
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            return previousAvatarPath == null ? "" : previousAvatarPath;
        }
    }

    private Bitmap scaleDownBitmap(Bitmap src, int maxSide) {
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= maxSide && h <= maxSide) {
            return src;
        }
        float ratio = Math.min((float) maxSide / w, (float) maxSide / h);
        int targetW = Math.max(1, Math.round(w * ratio));
        int targetH = Math.max(1, Math.round(h * ratio));
        return Bitmap.createScaledBitmap(src, targetW, targetH, true);
    }

    private String safe(String v) {
        return v == null ? "" : v.trim();
    }
}
