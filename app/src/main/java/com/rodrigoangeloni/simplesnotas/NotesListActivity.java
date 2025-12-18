package com.rodrigoangeloni.simplesnotas;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class NotesListActivity extends AppCompatActivity implements NotesAdapter.OnNoteClickListener {

    private static final String PREFS_NAME = "SimplesNotasPrefs";
    private static final String KEY_USER_ID = "logged_in_user_id";

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private NotesAdapter adapter;
    private List<DatabaseHelper.Nota> notes;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes_list);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        if (userId == -1) {
            // Not logged in, redirect to welcome
            Intent intent = new Intent(this, WelcomeActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recycler_notes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button btnLogout = findViewById(R.id.btn_logout);
        FloatingActionButton fabAddNote = findViewById(R.id.fab_add_note);

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear session
                SharedPreferences.Editor editor = prefs.edit();
                editor.remove(KEY_USER_ID);
                editor.apply();

                // Go to welcome
                Intent intent = new Intent(NotesListActivity.this, WelcomeActivity.class);
                startActivity(intent);
                finish();
            }
        });

        fabAddNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NotesListActivity.this, NoteEditActivity.class);
                intent.putExtra("note_id", -1); // -1 for new note
                startActivity(intent);
            }
        });

        loadNotes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes(); // Reload notes after editing
    }

    private void loadNotes() {
        notes = dbHelper.getNotasByUsuario(userId);
        adapter = new NotesAdapter(notes, this, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    public void onNoteClick(int noteId) {
        Intent intent = new Intent(this, NoteEditActivity.class);
        intent.putExtra("note_id", noteId);
        startActivity(intent);
    }
}
