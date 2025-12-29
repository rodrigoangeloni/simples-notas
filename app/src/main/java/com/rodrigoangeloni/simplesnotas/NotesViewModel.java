package com.rodrigoangeloni.simplesnotas;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;

public class NotesViewModel extends AndroidViewModel {

    private final NotesRepository repository;
    private final MutableLiveData<List<Nota>> notasLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> operationResultLiveData = new MutableLiveData<>();
    private final MutableLiveData<Nota> singleNotaLiveData = new MutableLiveData<>();

    public NotesViewModel(@NonNull Application application) {
        super(application);
        repository = new NotesRepository(application);
    }

    public LiveData<List<Nota>> getNotasLiveData() {
        return notasLiveData;
    }

    public LiveData<Boolean> getOperationResultLiveData() {
        return operationResultLiveData;
    }

    public LiveData<Nota> getSingleNotaLiveData() {
        return singleNotaLiveData;
    }

    public void loadNotas(int userId) {
        repository.getNotasByUsuario(userId, notasLiveData::setValue);
    }

    public void addNota(int userId, String titulo, String contenido) {
        repository.insertNota(userId, titulo, contenido, success -> {
            operationResultLiveData.setValue(success);
            if (success) {
                loadNotas(userId);
            }
        });
    }

    public void updateNota(int idNota, String titulo, String contenido, int userId) {
        repository.updateNota(idNota, titulo, contenido, success -> {
            operationResultLiveData.setValue(success);
            if (success) {
                loadNotas(userId);
            }
        });
    }

    public void deleteNota(int idNota, int userId) {
        repository.deleteNota(idNota, success -> {
            operationResultLiveData.setValue(success);
            if (success) {
                loadNotas(userId);
            }
        });
    }

    public void loadNotaById(int idNota) {
        repository.getNotaById(idNota, singleNotaLiveData::setValue);
    }
}

