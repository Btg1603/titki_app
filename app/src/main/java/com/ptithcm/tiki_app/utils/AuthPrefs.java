// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/utils/AuthPrefs.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * AuthPrefs - PHIÊN BẢN CẬP NHẬT
 *
 * ĐÃ THÊM SO VỚI BẢN CŨ:
 * - saveUserInfo(name, email, phone)  — lưu cả số điện thoại
 * - getUserPhone()                    — đọc số điện thoại
 *
 * HƯỚNG DẪN: Thay thế toàn bộ file
 *   app/src/main/java/com/ptithcm/tiki_app/utils/AuthPrefs.java
 */
public class AuthPrefs {
    private static final String PREF_NAME = "tiki_auth";
    private static final String KEY_TOKEN    = "token";
    private static final String KEY_USER_ID  = "user_id";
    private static final String KEY_NAME     = "user_name";
    private static final String KEY_EMAIL    = "user_email";
    private static final String KEY_PHONE    = "user_phone";
    private static final String KEY_ROLE     = "user_role";

    private final SharedPreferences prefs;

    public AuthPrefs(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /** Lưu token sau khi đăng nhập / đăng ký */
    public void saveToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    /** Lưu thông tin user (gọi sau login/register và sau updateProfile) */
    public void saveUserInfo(String name, String email, String phone) {
        prefs.edit()
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .putString(KEY_PHONE, phone)
            .apply();
    }

    /** Backwards compatible save used by older code (save token + user) */
    public void save(String token, com.ptithcm.tiki_app.data.model.User user) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, user != null ? user.id : null)
            .putString(KEY_NAME, user != null ? (user.fullName != null ? user.fullName : user.name) : null)
            .putString(KEY_EMAIL, user != null ? user.email : null)
            .putString(KEY_PHONE, user != null ? user.phone : null)
            .apply();
        // set token in ApiClient so subsequent requests include Authorization header
        com.ptithcm.tiki_app.data.network.ApiClient.setToken(token);
    }

    /** Tương thích ngược nếu chỗ cũ chỉ lưu name + email */
    public void saveUserInfo(String name, String email) {
        saveUserInfo(name, email, null);
    }

    public void saveRole(String role) {
        prefs.edit().putString(KEY_ROLE, role).apply();
    }

    public void saveUserId(String id) {
        prefs.edit().putString(KEY_USER_ID, id).apply();
    }

    // ── Getters ──────────────────────────────────────
    public String getToken()     { return prefs.getString(KEY_TOKEN, null); }
    public String getUserId()    { return prefs.getString(KEY_USER_ID, null); }
    public String getUserName()  { return prefs.getString(KEY_NAME, null); }
    public String getUserEmail() { return prefs.getString(KEY_EMAIL, null); }
    public String getUserPhone() { return prefs.getString(KEY_PHONE, null); }
    public String getRole()      { return prefs.getString(KEY_ROLE, null); }

    public boolean isLoggedIn()  { return getToken() != null; }

    /** Xóa tất cả khi đăng xuất */
    public void clear() {
        prefs.edit().clear().apply();
    }
}
