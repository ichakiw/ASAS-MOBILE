package com.praktik.projct_usk;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcomeMessage, tvHomeUserInfo;
    private Button btnViewProfile, btnLogout;
    private MaterialCardView cardProfileMenu;
    private DatabaseHelper dbHelper;
    private int currentUserId;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = DatabaseHelper.getInstance(this);
        currentUserId = getIntent().getIntExtra("EXTRA_USER_ID", -1);

        tvWelcomeMessage = findViewById(R.id.tvWelcomeMessage);
        tvHomeUserInfo = findViewById(R.id.tvHomeUserInfo);
        btnViewProfile = findViewById(R.id.btnViewProfile);
        btnLogout = findViewById(R.id.btnLogout);
        cardProfileMenu = findViewById(R.id.cardProfileMenu);

        loadUserData();

        // Navigasi ke Halaman Profile
        Runnable openProfile = () -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("EXTRA_USER_ID", currentUserId);
            startActivity(intent);
        };
        btnViewProfile.setOnClickListener(v -> openProfile.run());
        if (cardProfileMenu != null) {
            cardProfileMenu.setOnClickListener(v -> openProfile.run());
        }

        // Logout
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
    }

    private void loadUserData() {
        if (currentUserId != -1) {
            executor.execute(() -> {
                User user = dbHelper.getUserById(currentUserId);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (user != null) {
                        tvWelcomeMessage.setText("Selamat Datang, " + user.getNama() + "!");
                        tvHomeUserInfo.setText("Username: " + user.getUsername() + "  •  No. HP: " + user.getNomorTelepon());
                    }
                });
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
