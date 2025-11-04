package com.example.entrepreneurinvestor.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.entrepreneurinvestor.R;
import com.example.entrepreneurinvestor.activities.ProjectDetailActivity;
import com.example.entrepreneurinvestor.models.Project;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    private Context context;
    private List<Project> projectList;
    private List<Project> projectListFull;
    private OnProjectClickListener listener;

    public interface OnProjectClickListener {
        void onProjectClick(Project project);
        void onEditClick(Project project);
        void onDeleteClick(Project project);
    }

    public ProjectAdapter(Context context, List<Project> projectList) {
        this.context = context;
        this.projectList = projectList;
        this.projectListFull = new ArrayList<>(projectList);
    }

    public void setOnProjectClickListener(OnProjectClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Project project = projectList.get(position);

        holder.tvProjectTitle.setText(project.getProjectTitle());
        holder.tvProjectType.setText(project.getProjectType());
        holder.tvEntrepreneurName.setText("By: " + project.getEntrepreneurName());

        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        holder.tvRequiredInvestment.setText(formatter.format(project.getRequiredInvestment()));

        String description = project.getProjectDescription();
        if (description.length() > 100) {
            description = description.substring(0, 100) + "...";
        }
        holder.tvProjectDescription.setText(description);

        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProjectClick(project);
            }
        });
    }

    @Override
    public int getItemCount() {
        return projectList.size();
    }

    public void updateList(List<Project> newList) {
        projectList.clear();
        projectList.addAll(newList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        projectList.clear();
        if (query.isEmpty()) {
            projectList.addAll(projectListFull);
        } else {
            String filterPattern = query.toLowerCase().trim();
            for (Project project : projectListFull) {
                if (project.getProjectTitle().toLowerCase().contains(filterPattern) ||
                        project.getProjectType().toLowerCase().contains(filterPattern) ||
                        project.getEntrepreneurName().toLowerCase().contains(filterPattern)) {
                    projectList.add(project);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class ProjectViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvProjectTitle;
        TextView tvProjectType;
        TextView tvEntrepreneurName;
        TextView tvRequiredInvestment;
        TextView tvProjectDescription;

        public ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvProjectTitle = itemView.findViewById(R.id.tvProjectTitle);
            tvProjectType = itemView.findViewById(R.id.tvProjectType);
            tvEntrepreneurName = itemView.findViewById(R.id.tvEntrepreneurName);
            tvRequiredInvestment = itemView.findViewById(R.id.tvRequiredInvestment);
            tvProjectDescription = itemView.findViewById(R.id.tvProjectDescription);
        }
    }
}