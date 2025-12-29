package com.rodrigoangeloni.simplesnotas;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class NoteEditActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SimplesNotasPrefs";
    private static final String KEY_USER_ID = "logged_in_user_id";

    private NotesViewModel viewModel;
    private int userId;
    private int noteId = -1;
    private boolean isDeleteOperation = false;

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

        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        Button btnSave = findViewById(R.id.btn_save);
        Button btnBack = findViewById(R.id.btn_back);
        Button btnDelete = findViewById(R.id.btn_delete);

        noteId = getIntent().getIntExtra("note_id", -1);

        if (noteId != -1) {
            // Load existing note
            viewModel.loadNotaById(noteId);
            btnDelete.setVisibility(View.VISIBLE);
        }

        viewModel.getSingleNotaLiveData().observe(this, nota -> {
            if (nota != null) {
                etTitle.setText(nota.getTitulo());
                etContent.setText(nota.getContenido());
            }
        });

        viewModel.getOperationResultLiveData().observe(this, success -> {
            if (success) {
                String message = isDeleteOperation ? "Nota eliminada" : "Nota guardada";
                Toast.makeText(NoteEditActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                String message = isDeleteOperation ? "Error al eliminar la nota" : "Error al guardar la nota";
                Toast.makeText(NoteEditActivity.this, message, Toast.LENGTH_SHORT).show();
                isDeleteOperation = false;
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isDeleteOperation = false;
                String title = etTitle.getText().toString().trim();
                String content = etContent.getText().toString().trim();

                if (title.isEmpty()) {
                    Toast.makeText(NoteEditActivity.this, "El título no puede estar vacío", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (noteId == -1) {
                    // New note
                    viewModel.addNota(userId, title, content);
                } else {
                    // Update note
                    viewModel.updateNota(noteId, title, content, userId);
                }
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new androidx.appcompat.app.AlertDialog.Builder(NoteEditActivity.this)
                        .setTitle("Eliminar nota")
                        .setMessage("¿Estás seguro de que quieres eliminar esta nota?")
                        .setPositiveButton("Sí", (dialog, which) -> {
                            isDeleteOperation = true;
                            viewModel.deleteNota(noteId, userId);
                        })
                        .setNegativeButton("No", null)
                        .show();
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
