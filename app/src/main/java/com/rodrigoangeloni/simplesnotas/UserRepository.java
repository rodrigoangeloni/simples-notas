package com.rodrigoangeloni.simplesnotas;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {

    private final DatabaseHelper dbHelper;
    private final ExecutorService executorService;
    private final Handler mainThreadHandler;

    public UserRepository(Context context) {
        this.dbHelper = new DatabaseHelper(context);
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainThreadHandler = new Handler(Looper.getMainLooper());
    }

    public interface UserCallback<T> {
        void onResult(T result);
    }

    public void loginUser(String username, String password, UserCallback<Integer> callback) {
        executorService.execute(() -> {
            int userId = dbHelper.loginUser(username, password);
            mainThreadHandler.post(() -> callback.onResult(userId));
        });
    }

    public void registerUser(String username, String password, UserCallback<Boolean> callback) {
        executorService.execute(() -> {
            boolean success = dbHelper.registerUser(username, password);
            mainThreadHandler.post(() -> callback.onResult(success));
        });
    }

    public void userExists(String username, UserCallback<Boolean> callback) {
        executorService.execute(() -> {
            boolean exists = dbHelper.userExists(username);
            mainThreadHandler.post(() -> callback.onResult(exists));
        });
    }
}

