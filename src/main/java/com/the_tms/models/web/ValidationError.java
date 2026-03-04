
package com.the_tms.models.web;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ValidationError {

    @SerializedName("Detail")
    @Expose
    private String detail;
    @SerializedName("End")
    @Expose
    private Integer end;
    @SerializedName("ErrorType")
    @Expose
    private String errorType;
    @SerializedName("Line")
    @Expose
    private Integer line;
    @SerializedName("Message")
    @Expose
    private String message;
    @SerializedName("Start")
    @Expose
    private Integer start;

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public Integer getEnd() {
        return end;
    }

    @Override
    public String toString() {
        return "ValidationError{" +
                "detail='" + detail + '\'' +
                ", end=" + end +
                ", errorType='" + errorType + '\'' +
                ", line=" + line +
                ", message='" + message + '\'' +
                ", start=" + start +
                '}';
    }

    public void setEnd(Integer end) {
        this.end = end;
    }

    public String getErrorType() {
        return errorType;
    }

    public void setErrorType(String errorType) {
        this.errorType = errorType;
    }

    public Integer getLine() {
        return line;
    }

    public void setLine(Integer line) {
        this.line = line;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getStart() {
        return start;
    }

    public void setStart(Integer start) {
        this.start = start;
    }

}
