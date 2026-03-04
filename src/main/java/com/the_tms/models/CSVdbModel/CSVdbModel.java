package com.the_tms.models.CSVdbModel;

/**
 * Created by Jimit on 10/13/2017.
 */

public class CSVdbModel {


    public String getEvent_record_status() {
        return event_record_status;
    }

    public void setEvent_record_status(String event_record_status) {
        this.event_record_status = event_record_status;
    }

    public String getEvent_record_origin() {
        return event_record_origin;
    }

    public void setEvent_record_origin(String event_record_origin) {
        this.event_record_origin = event_record_origin;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public String getR_latitude() {
        return r_latitude;
    }

    public void setR_latitude(String r_latitude) {
        this.r_latitude = r_latitude;
    }

    public String getR_longitude() {
        return r_longitude;
    }

    public void setR_longitude(String r_longitude) {
        this.r_longitude = r_longitude;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getMalfunction_indicator_status() {
        return malfunction_indicator_status;
    }

    public void setMalfunction_indicator_status(String malfunction_indicator_status) {
        this.malfunction_indicator_status = malfunction_indicator_status;
    }

    public String getData_dignostics_event_indicator_status() {
        return data_dignostics_event_indicator_status;
    }

    public void setData_dignostics_event_indicator_status(String data_dignostics_event_indicator_status) {
        this.data_dignostics_event_indicator_status = data_dignostics_event_indicator_status;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getLocation_of_driver() {
        return location_of_driver;
    }

    public void setLocation_of_driver(String location_of_driver) {
        this.location_of_driver = location_of_driver;
    }

    public String event_record_status="";
    public String event_record_origin=""; //code  in table
    public String eventType=""; //status in table
    public String eventCode="";//status codes in table
    public String r_latitude="";
    public String r_longitude="";
    public String distance="";
    public String malfunction_indicator_status="";
    public String data_dignostics_event_indicator_status="";
    public String comments="";
    public String location_of_driver="";

    public String getSub_status() {
        return sub_status;
    }

    public void setSub_status(String sub_status) {
        this.sub_status = sub_status;
    }
    public String sub_status="";

}
