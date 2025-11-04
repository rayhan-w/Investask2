package com.example.entrepreneurinvestor.models;

public class Project {
    private String projectId;
    private String entrepreneurId;
    private String entrepreneurName;
    private String projectTitle;
    private String projectDescription;
    private String projectType;
    private double requiredInvestment;
    private long createdAt;
    private String status; // "active", "funded", "closed"

    public Project() {
        // Required empty constructor for Firestore
    }

    public Project(String projectId, String entrepreneurId, String entrepreneurName,
                   String projectTitle, String projectDescription, String projectType,
                   double requiredInvestment) {
        this.projectId = projectId;
        this.entrepreneurId = entrepreneurId;
        this.entrepreneurName = entrepreneurName;
        this.projectTitle = projectTitle;
        this.projectDescription = projectDescription;
        this.projectType = projectType;
        this.requiredInvestment = requiredInvestment;
        this.createdAt = System.currentTimeMillis();
        this.status = "active";
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getEntrepreneurId() {
        return entrepreneurId;
    }

    public void setEntrepreneurId(String entrepreneurId) {
        this.entrepreneurId = entrepreneurId;
    }

    public String getEntrepreneurName() {
        return entrepreneurName;
    }

    public void setEntrepreneurName(String entrepreneurName) {
        this.entrepreneurName = entrepreneurName;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public String getProjectType() {
        return projectType;
    }

    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public double getRequiredInvestment() {
        return requiredInvestment;
    }

    public void setRequiredInvestment(double requiredInvestment) {
        this.requiredInvestment = requiredInvestment;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}