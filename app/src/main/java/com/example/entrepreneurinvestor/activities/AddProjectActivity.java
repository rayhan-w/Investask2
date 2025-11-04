package com.example.entrepreneurinvestor.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.entrepreneurinvestor.R;
import com.example.entrepreneurinvestor.models.Project;
import com.example.entrepreneurinvestor.utils.FirebaseHelper;
import com.example.entrepreneurinvestor.utils.PreferenceManager;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddProjectActivity extends AppCompatActivity {

    private EditText etProjectTitle, etProjectDescription, etRequiredInvestment;
    private Spinner spinnerProjectType;
    private Button btnSubmit;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;
    private String mode = "add"; // "add" or "edit"
    private String projectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_project);

        db = FirebaseHelper.getFirestore();
        preferenceManager = new PreferenceManager(this);

        setupToolbar();
        initViews();
        setupSpinner();

        // Check if editing existing project
        if (getIntent().hasExtra("mode")) {
            mode = getIntent().getStringExtra("mode");
            projectId = getIntent().getStringExtra("projectId");
            loadProjectData();
        }

        btnSubmit.setOnClickListener(v -> saveProject());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Add Project");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void initViews() {
        etProjectTitle = findViewById(R.id.etProjectTitle);
        etProjectDescription = findViewById(R.id.etProjectDescription);
        etRequiredInvestment = findViewById(R.id.etRequiredInvestment);
        spinnerProjectType = findViewById(R.id.spinnerProjectType);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupSpinner() {
        String[] projectTypes = {
                "Technology",
                "Healthcare",
                "Finance",
                "Education",
                "E-commerce",
                "Food & Beverage",
                "Real Estate",
                "Manufacturing",
                "Services",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                projectTypes
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProjectType.setAdapter(adapter);
    }

    private void loadProjectData() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("projects").document(projectId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    progressBar.setVisibility(View.GONE);
                    if (documentSnapshot.exists()) {
                        Project project = documentSnapshot.toObject(Project.class);
                        etProjectTitle.setText(project.getProjectTitle());
                        etProjectDescription.setText(project.getProjectDescription());
                        etRequiredInvestment.setText(String.valueOf(project.getRequiredInvestment()));

                        // Set spinner selection
                        ArrayAdapter adapter = (ArrayAdapter) spinnerProjectType.getAdapter();
                        int position = adapter.getPosition(project.getProjectType());
                        spinnerProjectType.setSelection(position);

                        btnSubmit.setText("Update Project");
                        getSupportActionBar().setTitle("Edit Project");
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading project: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveProject() {
        String title = etProjectTitle.getText().toString().trim();
        String description = etProjectDescription.getText().toString().trim();
        String investmentStr = etRequiredInvestment.getText().toString().trim();
        String projectType = spinnerProjectType.getSelectedItem().toString();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) || TextUtils.isEmpty(investmentStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double investment;
        try {
            investment = Double.parseDouble(investmentStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid investment amount", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        String userId = FirebaseHelper.getCurrentUserId();
        String userName = preferenceManager.getUserName();

        if (mode.equals("add")) {
            String newProjectId = db.collection("projects").document().getId();

            Project project = new Project(
                    newProjectId,
                    userId,
                    userName,
                    title,
                    description,
                    projectType,
                    investment
            );

            Map<String, Object> projectMap = new HashMap<>();
            projectMap.put("projectId", project.getProjectId());
            projectMap.put("entrepreneurId", project.getEntrepreneurId());
            projectMap.put("entrepreneurName", project.getEntrepreneurName());
            projectMap.put("projectTitle", project.getProjectTitle());
            projectMap.put("projectDescription", project.getProjectDescription());
            projectMap.put("projectType", project.getProjectType());
            projectMap.put("requiredInvestment", project.getRequiredInvestment());
            projectMap.put("createdAt", project.getCreatedAt());
            projectMap.put("status", project.getStatus());

            db.collection("projects").document(newProjectId)
                    .set(projectMap)
                    .addOnSuccessListener(aVoid -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Project added successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            Map<String, Object> updates = new HashMap<>();
            updates.put("projectTitle", title);
            updates.put("projectDescription", description);
            updates.put("projectType", projectType);
            updates.put("requiredInvestment", investment);

            db.collection("projects").document(projectId)
                    .update(updates)
                    .addOnSuccessListener(aVoid -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Project updated successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}