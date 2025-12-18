package com.rodrigoangeloni.simplesnotas;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SimplesNotasPrefs";
    private static final String KEY_USER_ID = "logged_in_user_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is logged in
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int userId = prefs.getInt(KEY_USER_ID, -1);

        Intent intent;
        if (userId != -1) {
            // User is logged in, go to notes list
            intent = new Intent(this, NotesListActivity.class);
        } else {
            // No user logged in, go to welcome
            intent = new Intent(this, WelcomeActivity.class);
        }
        startActivity(intent);
        finish(); // Close MainActivity so user can't go back to it
    }
}