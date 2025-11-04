package com.example.entrepreneurinvestor.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.entrepreneurinvestor.R;
import com.example.entrepreneurinvestor.utils.FirebaseHelper;
import com.example.entrepreneurinvestor.utils.PreferenceManager;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            checkUserAndNavigate();
        }, SPLASH_DURATION);
    }

    private void checkUserAndNavigate() {
        if (FirebaseHelper.isUserLoggedIn()) {
            PreferenceManager preferenceManager = new PreferenceManager(this);
            String userType = preferenceManager.getUserType();

            Intent intent;
            if ("entrepreneur".equals(userType)) {
                intent = new Intent(SplashActivity.this, EntrepreneurDashboardActivity.class);
            } else if ("investor".equals(userType)) {
                intent = new Intent(SplashActivity.this, InvestorDashboardActivity.class);
            } else {
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        } else {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
}