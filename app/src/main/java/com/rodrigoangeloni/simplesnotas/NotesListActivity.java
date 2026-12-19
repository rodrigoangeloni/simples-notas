package com.rodrigoangeloni.simplesnotas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class NotesListActivity extends BaseActivity implements NotesAdapter.OnNoteClickListener {

    private NotesViewModel viewModel;
    private RecyclerView recyclerView;
    private NotesAdapter adapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes_list);

        userId = SessionManager.getLoggedInUserId(this);

        if (userId == -1) {
            // Not logged in, redirect to welcome
            Intent intent = new Intent(this, WelcomeActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        recyclerView = findViewById(R.id.recycler_notes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter(new ArrayList<>(), this, this);
        recyclerView.setAdapter(adapter);

        viewModel.getNotasLiveData().observe(this, notes -> {
            adapter.setNotes(notes);
        });

        Button btnLogout = findViewById(R.id.btn_logout);
        FloatingActionButton fabAddNote = findViewById(R.id.fab_add_note);

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Clear session
                SessionManager.clearSession(NotesListActivity.this);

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
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadNotas(userId);
    }

    @Override
    public void onNoteClick(int noteId) {
        Intent intent = new Intent(this, NoteEditActivity.class);
        intent.putExtra("note_id", noteId);
        startActivity(intent);
    }
}
