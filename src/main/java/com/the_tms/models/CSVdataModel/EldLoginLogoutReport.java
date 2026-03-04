package com.the_tms.models.CSVdataModel;

/**
 * Created by Jimit on 8/23/2017.
 */

public class EldLoginLogoutReport {
 //   <Event Sequence ID Number>	<Event Code>	<ELD username>	<{Event}Date>
    // <{Event} Time>	<{Total} Vehicle Miles>	<{Total} Engine Hours>	<Line DataCheck Value>

    public String sequenceNo;
    public String eventType; //status in table
    public String eventCode;//status codes in table
    public String record_date;
    public String record_time;
    public String vehicle_miles;
    public String engine_hours;
    public String lineDataCheckValue;
    public String username;
    //below variabls are used for power engine strat up and shut down with above fields
    public String latt;
    public String lonn;
    public String trailerNo;
    public String Shipping_id;

    public String getLatt() {
        return latt;
    }

    public void setLatt(String latt) {
        this.latt = latt;
    }

    public String getLonn() {
        return lonn;
    }

    public void setLonn(String lonn) {
        this.lonn = lonn;
    }

    public String getTrailerNo() {
        return trailerNo;
    }

    public void setTrailerNo(String trailerNo) {
        this.trailerNo = trailerNo;
    }

    public String getShipping_id() {
        return Shipping_id;
    }

    public void setShipping_id(String shipping_id) {
        Shipping_id = shipping_id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(String sequenceNo) {
        this.sequenceNo = sequenceNo;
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

    public String getEngine_hours() {
        return engine_hours;
    }

    public void setEngine_hours(String engine_hours) {
        this.engine_hours = engine_hours;
    }

    public String getLineDataCheckValue() {
        return lineDataCheckValue;
    }

    public void setLineDataCheckValue(String lineDataCheckValue) {
        this.lineDataCheckValue = lineDataCheckValue;
    }


}
