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

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.concurrent.Executor;

public class LoginActivity extends BaseActivity {

    private UserViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        EditText etUsername = findViewById(R.id.et_username);
        EditText etPassword = findViewById(R.id.et_password);
        Button btnLogin = findViewById(R.id.btn_login);
        TextView tvRegisterLink = findViewById(R.id.tv_register_link);

        checkBiometricLogin();

        viewModel.getLoginResultLiveData().observe(this, userId -> {
            if (userId != -1) {
                SessionManager.setLoggedInUserId(this, userId);

                askForBiometrics(userId);
            } else {
                Toast.makeText(LoginActivity.this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                    return;
                }

                viewModel.login(username, password);
            }
        });

        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    private void checkBiometricLogin() {
        SharedPreferences prefs = getSharedPreferences(SessionManager.PREFS_NAME, MODE_PRIVATE);
        boolean biometricEnabled = prefs.getBoolean(SessionManager.KEY_BIOMETRIC_ENABLED, false);
        int biometricUserId = prefs.getInt(SessionManager.KEY_BIOMETRIC_USER_ID, -1);

        if (biometricEnabled && biometricUserId != -1) {
            Executor executor = ContextCompat.getMainExecutor(this);
            BiometricPrompt biometricPrompt = new BiometricPrompt(LoginActivity.this,
                    executor, new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationError(int errorCode,
                                                  @NonNull CharSequence errString) {
                    super.onAuthenticationError(errorCode, errString);
                    // Optional: Show error or just let user login manually
                }

                @Override
                public void onAuthenticationSucceeded(
                        @NonNull BiometricPrompt.AuthenticationResult result) {
                    super.onAuthenticationSucceeded(result);
                    // Login successful
                    SessionManager.setLoggedInUserId(LoginActivity.this, biometricUserId);
                    proceedToMain();
                }

                @Override
                public void onAuthenticationFailed() {
                    super.onAuthenticationFailed();
                    Toast.makeText(getApplicationContext(), "Autenticación fallida",
                            Toast.LENGTH_SHORT).show();
                }
            });

            BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Inicio de sesión biométrico")
                    .setSubtitle("Inicia sesión con tu huella o rostro")
                    .setNegativeButtonText("Usar contraseña")
                    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.BIOMETRIC_WEAK)
                    .build();

            biometricPrompt.authenticate(promptInfo);
        }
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
        Intent intent = new Intent(LoginActivity.this, NotesListActivity.class);
        startActivity(intent);
        finish();
    }
}
