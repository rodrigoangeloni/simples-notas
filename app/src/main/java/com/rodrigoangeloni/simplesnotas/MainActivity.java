package com.rodrigoangeloni.simplesnotas;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState == null) {
            SessionManager.clearSession(this);
        }

        int userId = SessionManager.getLoggedInUserId(this);

        Intent intent;
        if (userId != -1) {
            intent = new Intent(this, NotesListActivity.class);
        } else {
            intent = new Intent(this, WelcomeActivity.class);
        }
        startActivity(intent);
        finish();
    }
}
