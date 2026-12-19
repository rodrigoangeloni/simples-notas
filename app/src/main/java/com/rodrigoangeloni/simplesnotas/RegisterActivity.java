package com.rodrigoangeloni.simplesnotas;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.content.DialogInterface;

import androidx.biometric.BiometricManager;
import androidx.lifecycle.ViewModelProvider;

public class RegisterActivity extends BaseActivity {

    private UserViewModel viewModel;
    private String pendingUsername;
    private String pendingPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        EditText etUsername = findViewById(R.id.et_username);
        EditText etPassword = findViewById(R.id.et_password);
        Button btnCreateAccount = findViewById(R.id.btn_create_account);
        TextView tvLoginLink = findViewById(R.id.tv_login_link);

        viewModel.getUserExistsLiveData().observe(this, exists -> {
            if (exists) {
                Toast.makeText(RegisterActivity.this, "El nombre de usuario ya está en uso", Toast.LENGTH_SHORT).show();
            } else {
                viewModel.register(pendingUsername, pendingPassword);
            }
        });

        viewModel.getRegisterResultLiveData().observe(this, success -> {
            if (success) {
                viewModel.login(pendingUsername, pendingPassword);
            } else {
                Toast.makeText(RegisterActivity.this, "Error al crear la cuenta", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getLoginResultLiveData().observe(this, userId -> {
            if (userId != -1) {
                SessionManager.setLoggedInUserId(this, userId);

                askForBiometrics(userId);
            } else {
                Toast.makeText(RegisterActivity.this, "Error al iniciar sesión", Toast.LENGTH_SHORT).show();
            }
        });

        btnCreateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(RegisterActivity.this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                    return;
                }

                pendingUsername = username;
                pendingPassword = password;
                viewModel.checkUserExists(username);
            }
        });

        tvLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });
    }

    private void askForBiometrics(int userId) {
        SharedPreferences prefs = getSharedPreferences(SessionManager.PREFS_NAME, MODE_PRIVATE);
        boolean biometricEnabled = prefs.getBoolean(SessionManager.KEY_BIOMETRIC_ENABLED, false);

        if (biometricEnabled) {
            proceedToMain();
            return;
        }

        BiometricManager biometricManager = BiometricManager.from(this);
        if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS) {
            new AlertDialog.Builder(this)
                    .setTitle("Habilitar biometría")
                    .setMessage("¿Quieres habilitar el inicio de sesión con huella o rostro para la próxima vez?")
                    .setPositiveButton("Sí", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putBoolean(SessionManager.KEY_BIOMETRIC_ENABLED, true);
                            editor.putInt(SessionManager.KEY_BIOMETRIC_USER_ID, userId);
                            editor.apply();
                            proceedToMain();
                        }
                    })
                    .setNegativeButton("No", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            proceedToMain();
                        }
                    })
                    .setCancelable(false)
                    .show();
        } else {
            proceedToMain();
        }
    }

    private void proceedToMain() {
        Intent intent = new Intent(RegisterActivity.this, NotesListActivity.class);
        startActivity(intent);
        finish();
    }
}
