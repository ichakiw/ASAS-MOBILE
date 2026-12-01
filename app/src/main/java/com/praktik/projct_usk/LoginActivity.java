package com.praktik.projct_usk;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilLoginUsername, tilLoginPassword;
    private TextInputEditText etLoginUsername, etLoginPassword;
    private MaterialButton btnLogin, btnGoToRegister;
    private DatabaseHelper dbHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = DatabaseHelper.getInstance(this);

        tilLoginUsername = findViewById(R.id.tilLoginUsername);
        tilLoginPassword = findViewById(R.id.tilLoginPassword);
        etLoginUsername = findViewById(R.id.etLoginUsername);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);

        applyIntentUsername(getIntent());

        etLoginPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> attemptLogin());

        btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        applyIntentUsername(intent);
    }

    private void applyIntentUsername(Intent intent) {
        if (intent != null) {
            String registeredUsername = intent.getStringExtra("EXTRA_USERNAME");
            if (!TextUtils.isEmpty(registeredUsername)) {
                etLoginUsername.setText(registeredUsername);
                etLoginPassword.setText("");
                etLoginPassword.requestFocus();
            }
        }
    }

    private void attemptLogin() {
        tilLoginUsername.setError(null);
        tilLoginPassword.setError(null);

        String username = etLoginUsername.getText() != null ? etLoginUsername.getText().toString().trim() : "";
        String password = etLoginPassword.getText() != null ? etLoginPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(username)) {
            tilLoginUsername.setError("Username wajib diisi");
            etLoginUsername.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            tilLoginPassword.setError("Password wajib diisi");
            etLoginPassword.requestFocus();
            return;
        }

        btnLogin.setEnabled(false);
        executor.execute(() -> {
            User user = null;
            Exception error = null;
            try {
                user = dbHelper.loginUser(username, password);
            } catch (Exception e) {
                error = e;
            }

            User finalUser = user;
            Exception finalError = error;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                btnLogin.setEnabled(true);
                if (finalError != null) {
                    Toast.makeText(LoginActivity.this, "Terjadi kesalahan database", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (finalUser != null) {
                    Toast.makeText(LoginActivity.this, "Login Berhasil! Selamat Datang " + finalUser.getNama(), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                    intent.putExtra("EXTRA_USER_ID", finalUser.getId());
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Username atau Password salah! Pastikan sudah registrasi.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
