package com.the_tms.models.CSVdataModel;

/**
 * Created by ${Bhargav} on 8/17/2018.
 */
public class UnidentifiedRecordModelCsv {

    public String sequenceNo;
    public String record_status;
    public String record_origin; //code  in table
    public String eventType; //status in table

    @Override
    public String toString() {
        return "UnidentifiedRecordModelCsv{" +
                "sequenceNo='" + sequenceNo + '\'' +
                ", record_status='" + record_status + '\'' +
                ", record_origin='" + record_origin + '\'' +
                ", eventType='" + eventType + '\'' +
                ", eventCode='" + eventCode + '\'' +
                ", record_date='" + record_date + '\'' +
                ", record_time='" + record_time + '\'' +
                ", vehicle_miles='" + vehicle_miles + '\'' +
                ", engine_hours_un='" + engine_hours_un + '\'' +
                ", r_latitude='" + r_latitude + '\'' +
                ", r_longitude='" + r_longitude + '\'' +
                ", distance_un='" + distance_un + '\'' +
                ", orderNo_forCMV='" + orderNo_forCMV + '\'' +
                ", malfunction_indicator_status='" + malfunction_indicator_status + '\'' +
                ", event_data_check_value='" + event_data_check_value + '\'' +
                ", lineDataCheckValue='" + lineDataCheckValue + '\'' +
                '}';
    }

    public String getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(String sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public String getRecord_status() {
        return record_status;
    }

    public void setRecord_status(String record_status) {
        this.record_status = record_status;
    }

    public String getRecord_origin() {
        return record_origin;
    }

    public void setRecord_origin(String record_origin) {
        this.record_origin = record_origin;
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

    public String getRecord_date() {
        return record_date;
    }

    public void setRecord_date(String record_date) {
        this.record_date = record_date;
    }

    public String getRecord_time() {
        return record_time;
    }

    public void setRecord_time(String record_time) {
        this.record_time = record_time;
    }

    public String getVehicle_miles() {
        return vehicle_miles;
    }

    public void setVehicle_miles(String vehicle_miles) {
        this.vehicle_miles = vehicle_miles;
    }

    public String getEngine_hours_un() {
        return engine_hours_un;
    }

    public void setEngine_hours_un(String engine_hours_un) {
        this.engine_hours_un = engine_hours_un;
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

    public String getDistance_un() {
        return distance_un;
    }

    public void setDistance_un(String distance_un) {
        this.distance_un = distance_un;
    }

    public String getOrderNo_forCMV() {
        return orderNo_forCMV;
    }

    public void setOrderNo_forCMV(String orderNo_forCMV) {
        this.orderNo_forCMV = orderNo_forCMV;
    }

    public String getMalfunction_indicator_status() {
        return malfunction_indicator_status;
    }

    public void setMalfunction_indicator_status(String malfunction_indicator_status) {
        this.malfunction_indicator_status = malfunction_indicator_status;
    }

    public String getEvent_data_check_value() {
        return event_data_check_value;
    }

    public void setEvent_data_check_value(String event_data_check_value) {
        this.event_data_check_value = event_data_check_value;
    }

    public String getLineDataCheckValue() {
        return lineDataCheckValue;
    }

    public void setLineDataCheckValue(String lineDataCheckValue) {
        this.lineDataCheckValue = lineDataCheckValue;
    }

    public String eventCode;//status codes in table
    public String record_date;
    public String record_time;
    public String vehicle_miles;
    public String engine_hours_un;
    public String r_latitude;
    public String r_longitude;
    public String distance_un;
    public String orderNo_forCMV;//check pdf ...assigned order num for each user
    public String malfunction_indicator_status;
    public String event_data_check_value;
    public String lineDataCheckValue;
}
