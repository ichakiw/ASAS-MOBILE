package com.praktik.projct_usk;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private EditText etRegUsername, etRegPassword, etRegNama, etRegNomorTelepon;
    private Button btnSubmitRegister, btnBackToLogin;
    private DatabaseHelper dbHelper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = DatabaseHelper.getInstance(this);

        etRegUsername = findViewById(R.id.etRegUsername);
        etRegPassword = findViewById(R.id.etRegPassword);
        etRegNama = findViewById(R.id.etRegNama);
        etRegNomorTelepon = findViewById(R.id.etRegNomorTelepon);
        btnSubmitRegister = findViewById(R.id.btnSubmitRegister);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        btnSubmitRegister.setOnClickListener(v -> {
            String username = etRegUsername.getText().toString().trim();
            String password = etRegPassword.getText().toString().trim();
            String nama = etRegNama.getText().toString().trim();
            String nomorTelepon = etRegNomorTelepon.getText().toString().trim();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password) ||
                    TextUtils.isEmpty(nama) || TextUtils.isEmpty(nomorTelepon)) {
                Toast.makeText(RegisterActivity.this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSubmitRegister.setEnabled(false);
            executor.execute(() -> {
                boolean exists = dbHelper.checkUsernameExists(username);
                if (exists) {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        btnSubmitRegister.setEnabled(true);
                        Toast.makeText(RegisterActivity.this, "Username sudah digunakan, pilih username lain!", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                long id = dbHelper.registerUser(username, nama, password, nomorTelepon);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    btnSubmitRegister.setEnabled(true);
                    if (id > 0) {
                        Toast.makeText(RegisterActivity.this, "Registrasi Berhasil! Silakan Login", Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        intent.putExtra("EXTRA_USERNAME", username);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "Registrasi Gagal, silakan coba lagi!", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        btnBackToLogin.setOnClickListener(v -> finish());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
