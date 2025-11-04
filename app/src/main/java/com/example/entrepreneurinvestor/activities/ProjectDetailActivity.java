package com.example.entrepreneurinvestor.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.entrepreneurinvestor.R;
import com.example.entrepreneurinvestor.models.Project;
import com.example.entrepreneurinvestor.utils.FirebaseHelper;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.Locale;

public class ProjectDetailActivity extends AppCompatActivity {

    private TextView tvProjectTitle, tvProjectType, tvEntrepreneurName,
            tvRequiredInvestment, tvProjectDescription, tvStatus;
    private Button btnInvest;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private String projectId;
    private boolean isOwner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        db = FirebaseHelper.getFirestore();

        projectId = getIntent().getStringExtra("projectId");
        isOwner = getIntent().getBooleanExtra("isOwner", false);

        setupToolbar();
        initViews();
        loadProjectDetails();

        if (isOwner) {
            btnInvest.setVisibility(View.GONE);
        } else {
            btnInvest.setOnClickListener(v -> showInvestDialog());
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Project Details");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void initViews() {
        tvProjectTitle = findViewById(R.id.tvProjectTitle);
        tvProjectType = findViewById(R.id.tvProjectType);
        tvEntrepreneurName = findViewById(R.id.tvEntrepreneurName);
        tvRequiredInvestment = findViewById(R.id.tvRequiredInvestment);
        tvProjectDescription = findViewById(R.id.tvProjectDescription);
        tvStatus = findViewById(R.id.tvStatus);
        btnInvest = findViewById(R.id.btnInvest);
        progressBar = findViewById(R.id.progressBar);
    }

    private void loadProjectDetails() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("projects").document(projectId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    progressBar.setVisibility(View.GONE);

                    if (documentSnapshot.exists()) {
                        Project project = documentSnapshot.toObject(Project.class);
                        displayProjectDetails(project);
                    } else {
                        Toast.makeText(this, "Project not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void displayProjectDetails(Project project) {
        tvProjectTitle.setText(project.getProjectTitle());
        tvProjectType.setText("Type: " + project.getProjectType());
        tvEntrepreneurName.setText("Entrepreneur: " + project.getEntrepreneurName());

        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        tvRequiredInvestment.setText("Required Investment: " +
                formatter.format(project.getRequiredInvestment()));

        tvProjectDescription.setText(project.getProjectDescription());
        tvStatus.setText("Status: " + project.getStatus().toUpperCase());
    }

    private void showInvestDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Invest in Project")
                .setMessage("Are you interested in investing in this project?\n\n" +
                        "This is a demo version. In a real app, you would proceed to payment.")
                .setPositiveButton("Invest", (dialog, which) -> {
                    Toast.makeText(this, "Investment Done! 🎉\n\nThank you for your interest!",
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}