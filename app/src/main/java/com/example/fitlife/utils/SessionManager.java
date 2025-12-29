package com.example.fitlife.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "FitLifeSession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_IS_GUEST = "is_guest";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    // UPDATED: Added an overloaded method that accepts just ID and Username
    // This fixes the error in EditProfileActivity
    public void createLoginSession(int userId, String username) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putBoolean(KEY_IS_GUEST, false);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }

    // Original method for Login (keeping this so you don't break your Login screen)
    public void createLoginSession(int userId, String username, String email) {
        editor.putString(KEY_EMAIL, email);
        createLoginSession(userId, username); // Calls the method above to avoid code duplication
    }

    public void createGuestSession() {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putBoolean(KEY_IS_GUEST, true);
        editor.putInt(KEY_USER_ID, -1);
        editor.putString(KEY_USERNAME, "Guest");
        editor.putString(KEY_EMAIL, "guest@example.com");
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean isGuest() {
        return pref.getBoolean(KEY_IS_GUEST, false);
    }

    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    public String getUsername() {
        return pref.getString(KEY_USERNAME, "");
    }

    public String getEmail() {
        return pref.getString(KEY_EMAIL, "");
    }

    // FIXED: Renamed or added alias to match 'logoutUser()'
    public void logoutUser() {
        editor.clear();
        editor.apply();
    }

    // Keep this if you use it elsewhere
    public void logout() {
        logoutUser();
    }
}