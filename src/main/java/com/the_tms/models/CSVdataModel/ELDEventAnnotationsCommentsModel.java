package com.the_tms.models.CSVdataModel;

/**
 * Created by Jimit on 10/9/2017.
 */

public class ELDEventAnnotationsCommentsModel {

    // Use this when driver edit any logs and gives any comments for that perticular log
    public String sequenceNo;
    public String eldUserNameOFRecordOriginator;//status codes in table
    public String commentOrAnnotationText;//status codes in table
    public String event_date;
    public String event_time;
    public String DriversLocationDescription;
    public String lineDataCheckValue;

    public String getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(String sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public String getEldUserNameOFRecordOriginator() {
        return eldUserNameOFRecordOriginator;
    }

    public void setEldUserNameOFRecordOriginator(String eldUserNameOFRecordOriginator) {
        this.eldUserNameOFRecordOriginator = eldUserNameOFRecordOriginator;
    }

    public String getCommentOrAnnotationText() {
        return commentOrAnnotationText;
    }

    public void setCommentOrAnnotationText(String commentOrAnnotationText) {
        this.commentOrAnnotationText = commentOrAnnotationText;
    }

    public String getEvent_date() {
        return event_date;
    }

    public void setEvent_date(String event_date) {
        this.event_date = event_date;
    }

    public String getEvent_time() {
        return event_time;
    }

    public void setEvent_time(String event_time) {
        this.event_time = event_time;
    }

    public String getDriversLocationDescription() {
        return DriversLocationDescription;
    }

    public void setDriversLocationDescription(String driversLocationDescription) {
        DriversLocationDescription = driversLocationDescription;
    }

    public String getLineDataCheckValue() {
        return lineDataCheckValue;
    }

    public void setLineDataCheckValue(String lineDataCheckValue) {
        this.lineDataCheckValue = lineDataCheckValue;
    }
}
