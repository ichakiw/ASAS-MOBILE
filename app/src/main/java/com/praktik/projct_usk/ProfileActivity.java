package com.praktik.projct_usk;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileId, tvProfileUsername;
    private EditText etProfileNama, etProfileNomorTelepon, etProfileNewPassword;
    private Button btnSaveProfile, btnBackToHome;
    private DatabaseHelper dbHelper;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);
        currentUserId = getIntent().getIntExtra("EXTRA_USER_ID", -1);

        tvProfileId = findViewById(R.id.tvProfileId);
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        etProfileNama = findViewById(R.id.etProfileNama);
        etProfileNomorTelepon = findViewById(R.id.etProfileNomorTelepon);
        etProfileNewPassword = findViewById(R.id.etProfileNewPassword);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnBackToHome = findViewById(R.id.btnBackToHome);

        loadProfile();

        btnSaveProfile.setOnClickListener(v -> {
            String newNama = etProfileNama.getText().toString().trim();
            String newNomorTelepon = etProfileNomorTelepon.getText().toString().trim();
            String newPassword = etProfileNewPassword.getText().toString().trim();

            if (TextUtils.isEmpty(newNama) || TextUtils.isEmpty(newNomorTelepon)) {
                Toast.makeText(ProfileActivity.this, "Nama dan Nomor Telepon tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                return;
            }

            int rows = dbHelper.updateUser(currentUserId, newNama, newNomorTelepon, newPassword);
            if (rows > 0) {
                Toast.makeText(ProfileActivity.this, "Data profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                etProfileNewPassword.setText("");
                loadProfile();
            } else {
                Toast.makeText(ProfileActivity.this, "Gagal memperbarui profil!", Toast.LENGTH_SHORT).show();
            }
        });

        btnBackToHome.setOnClickListener(v -> finish());
    }

    private void loadProfile() {
        if (currentUserId != -1) {
            User user = dbHelper.getUserById(currentUserId);
            if (user != null) {
                tvProfileId.setText("ID User: " + user.getId());
                tvProfileUsername.setText("Username: " + user.getUsername());
                etProfileNama.setText(user.getNama());
                etProfileNomorTelepon.setText(user.getNomorTelepon());
            }
        }
    }
}
