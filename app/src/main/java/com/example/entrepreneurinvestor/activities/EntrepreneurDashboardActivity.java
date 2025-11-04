package com.example.entrepreneurinvestor.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.entrepreneurinvestor.R;
import com.example.entrepreneurinvestor.adapters.ProjectAdapter;
import com.example.entrepreneurinvestor.models.Project;
import com.example.entrepreneurinvestor.utils.FirebaseHelper;
import com.example.entrepreneurinvestor.utils.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class EntrepreneurDashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProjectAdapter adapter;
    private List<Project> projectList;
    private FloatingActionButton fabAddProject;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entrepreneur_dashboard);

        db = FirebaseHelper.getFirestore();
        preferenceManager = new PreferenceManager(this);

        setupToolbar();
        initViews();
        setupRecyclerView();
        loadProjects();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("My Projects");
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewProjects);
        fabAddProject = findViewById(R.id.fabAddProject);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        fabAddProject.setOnClickListener(v -> {
            Intent intent = new Intent(EntrepreneurDashboardActivity.this, AddProjectActivity.class);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        projectList = new ArrayList<>();
        adapter = new ProjectAdapter(this, projectList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        adapter.setOnProjectClickListener(new ProjectAdapter.OnProjectClickListener() {
            @Override
            public void onProjectClick(Project project) {
                Intent intent = new Intent(EntrepreneurDashboardActivity.this, ProjectDetailActivity.class);
                intent.putExtra("projectId", project.getProjectId());
                intent.putExtra("isOwner", true);
                startActivity(intent);
            }

            @Override
            public void onEditClick(Project project) {
                // Edit functionality
                Intent intent = new Intent(EntrepreneurDashboardActivity.this, AddProjectActivity.class);
                intent.putExtra("projectId", project.getProjectId());
                intent.putExtra("mode", "edit");
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Project project) {
                showDeleteConfirmation(project);
            }
        });
    }

    private void loadProjects() {
        progressBar.setVisibility(View.VISIBLE);
        String userId = FirebaseHelper.getCurrentUserId();

        db.collection("projects")
                .whereEqualTo("entrepreneurId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    projectList.clear();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Project project = document.toObject(Project.class);
                        projectList.add(project);
                    }

                    adapter.notifyDataSetChanged();

                    if (projectList.isEmpty()) {
                        tvEmptyState.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvEmptyState.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading projects: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmation(Project project) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Project")
                .setMessage("Are you sure you want to delete this project?")
                .setPositiveButton("Delete", (dialog, which) -> deleteProject(project))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteProject(Project project) {
        db.collection("projects").document(project.getProjectId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Project deleted", Toast.LENGTH_SHORT).show();
                    loadProjects();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProjects();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        FirebaseHelper.getAuth().signOut();
        preferenceManager.clearPreferences();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}