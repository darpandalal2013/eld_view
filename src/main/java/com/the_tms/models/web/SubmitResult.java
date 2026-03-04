
package com.the_tms.models.web;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SubmitResult {

    @SerializedName("Broadcast")
    @Expose
    private String broadcast;
    @SerializedName("ErrorCount")
    @Expose
    private Integer errorCount;

    @Override
    public String toString() {
        return "SubmitResult{" +
                "broadcast='" + broadcast + '\'' +
                ", errorCount=" + errorCount +
                ", errors=" + errors +
                ", status='" + status + '\'' +
                ", submissionId='" + submissionId + '\'' +
                '}';
    }

    @SerializedName("Errors")
    @Expose
    private Errors errors;
    @SerializedName("Status")
    @Expose
    private String status;
    @SerializedName("SubmissionId")
    @Expose
    private String submissionId;

    public String getBroadcast() {
        return broadcast;
    }

    public void setBroadcast(String broadcast) {
        this.broadcast = broadcast;
    }

    public Integer getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(Integer errorCount) {
        this.errorCount = errorCount;
    }

    public Errors getErrors() {
        return errors;
    }

    public void setErrors(Errors errors) {
        this.errors = errors;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(String submissionId) {
        this.submissionId = submissionId;
    }

}
