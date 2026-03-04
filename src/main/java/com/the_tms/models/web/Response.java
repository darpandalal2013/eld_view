
package com.the_tms.models.web;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Response {

    @SerializedName("SubmitResult")
    @Expose
    private SubmitResult submitResult;

    public SubmitResult getSubmitResult() {
        return submitResult;
    }

    public void setSubmitResult(SubmitResult submitResult) {
        this.submitResult = submitResult;
    }

    @Override
    public String toString() {
        return "{" +
                "submitResult=" + submitResult +
                '}';
    }
}
