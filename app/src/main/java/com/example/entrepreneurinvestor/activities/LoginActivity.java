package com.example.entrepreneurinvestor.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.entrepreneurinvestor.R;
import com.example.entrepreneurinvestor.models.User;
import com.example.entrepreneurinvestor.utils.FirebaseHelper;
import com.example.entrepreneurinvestor.utils.PreferenceManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private RadioGroup rgUserType;
    private RadioButton rbEntrepreneur, rbInvestor;
    private Button btnAction;
    private TextView tvToggle;
    private ProgressBar progressBar;

    private boolean isLoginMode = true;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseHelper.getAuth();
        db = FirebaseHelper.getFirestore();
        preferenceManager = new PreferenceManager(this);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgUserType = findViewById(R.id.rgUserType);
        rbEntrepreneur = findViewById(R.id.rbEntrepreneur);
        rbInvestor = findViewById(R.id.rbInvestor);
        btnAction = findViewById(R.id.btnAction);
        tvToggle = findViewById(R.id.tvToggle);
        progressBar = findViewById(R.id.progressBar);

        etName.setVisibility(View.GONE);
        rgUserType.setVisibility(View.GONE);
    }

    private void setupListeners() {
        btnAction.setOnClickListener(v -> {
            if (isLoginMode) {
                loginUser();
            } else {
                registerUser();
            }
        });

        tvToggle.setOnClickListener(v -> toggleMode());
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            btnAction.setText("Login");
            tvToggle.setText("Don't have an account? Register");
            etName.setVisibility(View.GONE);
            rgUserType.setVisibility(View.GONE);
        } else {
            btnAction.setText("Register");
            tvToggle.setText("Already have an account? Login");
            etName.setVisibility(View.VISIBLE);
            rgUserType.setVisibility(View.VISIBLE);
        }
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        String userId = FirebaseHelper.getCurrentUserId();
                        loadUserDataAndNavigate(userId);
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Login failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedId = rgUserType.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select user type", Toast.LENGTH_SHORT).show();
            return;
        }

        String userType = selectedId == R.id.rbEntrepreneur ? "entrepreneur" : "investor";

        progressBar.setVisibility(View.VISIBLE);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String userId = FirebaseHelper.getCurrentUserId();
                        saveUserToFirestore(userId, name, email, userType);
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(LoginActivity.this,
                                "Registration failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserToFirestore(String userId, String name, String email, String userType) {
        Map<String, Object> user = new HashMap<>();
        user.put("userId", userId);
        user.put("name", name);
        user.put("email", email);
        user.put("userType", userType);

        db.collection("users").document(userId)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    preferenceManager.saveUserType(userType);
                    preferenceManager.saveUserName(name);
                    preferenceManager.saveUserEmail(email);

                    Toast.makeText(LoginActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                    navigateToApp(userType);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadUserDataAndNavigate(String userId) {
        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String userType = documentSnapshot.getString("userType");
                        String name = documentSnapshot.getString("name");
                        String email = documentSnapshot.getString("email");

                        preferenceManager.saveUserType(userType);
                        preferenceManager.saveUserName(name);
                        preferenceManager.saveUserEmail(email);

                        navigateToApp(userType);
                    } else {
                        Toast.makeText(LoginActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void navigateToApp(String userType) {
        Intent intent;
        if ("entrepreneur".equals(userType)) {
            intent = new Intent(LoginActivity.this, EntrepreneurDashboardActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, InvestorDashboardActivity.class);
        }
        startActivity(intent);
        finish();
    }
}