/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.siswagigs.model;

/**
 *
 * @author akmal
 */
public class GigApplication {
    private int applicationId; // student - worker information
    private int gigID;
    private int applicantId;
    
    private String applicationMessage;
    private String applicationStatus;
    private String jobStatus;

    public GigApplication(){
        this.applicationStatus = "PENDING";
        this.jobStatus = null;
    }
    
    //getter 
    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public int getGigID() {
        return gigID;
    }

    public void setGigID(int gigID) {
        this.gigID = gigID;
    }

    public int getApplicantId() {
        return applicantId;
    }
    
    //and setter
    public void setApplicantId(int applicantId) {
        this.applicantId = applicantId;
    }

    public String getApplicationMessage() {
        return applicationMessage;
    }

    public void setApplicationMessage(String applicationMessage) {
        this.applicationMessage = applicationMessage;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public String getJobStatus() {
        return jobStatus;
    }

    public void setJobStatus(String jobStatus) {
        this.jobStatus = jobStatus;
    }

    
}
