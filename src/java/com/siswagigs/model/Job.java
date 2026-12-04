package com.siswagigs.model;

public class Job {
    private int jobId;
    private String title;
    private String status;

    public Job(int jobId, String title, String status) {
        this.jobId = jobId;
        this.title = title;
        this.status = status;
    }

    public int getJobId() { return jobId; }
    public String getTitle() { return title; }
    public String getStatus() { return status; }
}