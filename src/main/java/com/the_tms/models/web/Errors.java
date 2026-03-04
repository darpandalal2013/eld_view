
package com.the_tms.models.web;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Errors {

    @SerializedName("ValidationError")
    @Expose
    private List<ValidationError> validationError = null;

    @Override
    public String toString() {
        return "Errors{" +
                "validationError=" + validationError +
                '}';
    }

    public List<ValidationError> getValidationError() {
        return validationError;
    }

    public void setValidationError(List<ValidationError> validationError) {
        this.validationError = validationError;
    }

}
