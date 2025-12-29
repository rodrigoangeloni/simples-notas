package com.rodrigoangeloni.simplesnotas;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class UserViewModel extends AndroidViewModel {

    private final UserRepository repository;
    private final MutableLiveData<Integer> loginResultLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> registerResultLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> userExistsLiveData = new MutableLiveData<>();

    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
    }

    public LiveData<Integer> getLoginResultLiveData() {
        return loginResultLiveData;
    }

    public LiveData<Boolean> getRegisterResultLiveData() {
        return registerResultLiveData;
    }

    public LiveData<Boolean> getUserExistsLiveData() {
        return userExistsLiveData;
    }

    public void login(String username, String password) {
        repository.loginUser(username, password, loginResultLiveData::setValue);
    }

    public void register(String username, String password) {
        repository.registerUser(username, password, registerResultLiveData::setValue);
    }

    public void checkUserExists(String username) {
        repository.userExists(username, userExistsLiveData::setValue);
    }
}

