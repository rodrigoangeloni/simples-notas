package com.rodrigoangeloni.simplesnotas;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class NoteEditActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SimplesNotasPrefs";
    private static final String KEY_USER_ID = "logged_in_user_id";

    private DatabaseHelper dbHelper;
    private int userId;
    private int noteId = -1;

    private EditText etTitle, etContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_edit);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(KEY_USER_ID, -1);

        if (userId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        Button btnSave = findViewById(R.id.btn_save);
        Button btnBack = findViewById(R.id.btn_back);

        noteId = getIntent().getIntExtra("note_id", -1);

        if (noteId != -1) {
            // Load existing note
            DatabaseHelper.Nota nota = dbHelper.getNotaById(noteId);
            if (nota != null) {
                etTitle.setText(nota.getTitulo());
                etContent.setText(nota.getContenido());
            }
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etTitle.getText().toString().trim();
                String content = etContent.getText().toString().trim();

                if (title.isEmpty()) {
                    Toast.makeText(NoteEditActivity.this, "El título no puede estar vacío", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean success;
                if (noteId == -1) {
                    // New note
                    success = dbHelper.insertNota(userId, title, content);
                } else {
                    // Update note
                    success = dbHelper.updateNota(noteId, title, content);
                }

                if (success) {
                    Toast.makeText(NoteEditActivity.this, "Nota guardada", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(NoteEditActivity.this, "Error al guardar la nota", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
