package com.rodrigoangeloni.simplesnotas;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotesRepository {

    private final DatabaseHelper dbHelper;
    private final ExecutorService executorService;
    private final Handler mainThreadHandler;

    public NotesRepository(Context context) {
        this.dbHelper = new DatabaseHelper(context);
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainThreadHandler = new Handler(Looper.getMainLooper());
    }

    public interface NotesCallback<T> {
        void onResult(T result);
    }

    public void getNotasByUsuario(int userId, NotesCallback<List<Nota>> callback) {
        executorService.execute(() -> {
            List<Nota> notas = dbHelper.getNotasByUsuario(userId);
            mainThreadHandler.post(() -> callback.onResult(notas));
        });
    }

    public void insertNota(int userId, String titulo, String contenido, NotesCallback<Boolean> callback) {
        executorService.execute(() -> {
            boolean success = dbHelper.insertNota(userId, titulo, contenido);
            mainThreadHandler.post(() -> callback.onResult(success));
        });
    }

    public void updateNota(int idNota, String titulo, String contenido, NotesCallback<Boolean> callback) {
        executorService.execute(() -> {
            boolean success = dbHelper.updateNota(idNota, titulo, contenido);
            mainThreadHandler.post(() -> callback.onResult(success));
        });
    }

    public void deleteNota(int idNota, NotesCallback<Boolean> callback) {
        executorService.execute(() -> {
            boolean success = dbHelper.deleteNota(idNota);
            mainThreadHandler.post(() -> callback.onResult(success));
        });
    }

    public void getNotaById(int idNota, NotesCallback<Nota> callback) {
        executorService.execute(() -> {
            Nota nota = dbHelper.getNotaById(idNota);
            mainThreadHandler.post(() -> callback.onResult(nota));
        });
    }
}

