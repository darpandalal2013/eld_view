package com.the_tms.models.CSVdataModel;

/**
 * Created by Jimit on 10/9/2017.
 */

public class MalfunctionEventRecordModel {

    public String sequenceNo;
    public String eventCode;//status codes in table
    public String malfunctionOR_DignosticCode;//status codes in table
    public String event_date;
    public String event_time;

    public String getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(String sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public String getMalfunctionOR_DignosticCode() {
        return malfunctionOR_DignosticCode;
    }

    public void setMalfunctionOR_DignosticCode(String malfunctionOR_DignosticCode) {
        this.malfunctionOR_DignosticCode = malfunctionOR_DignosticCode;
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

    public String getVehicle_miles() {
        return vehicle_miles;
    }

    public void setVehicle_miles(String vehicle_miles) {
        this.vehicle_miles = vehicle_miles;
    }

    public String getTotalVehicleMiles() {
        return totalVehicleMiles;
    }

    public void setTotalVehicleMiles(String totalVehicleMiles) {
        this.totalVehicleMiles = totalVehicleMiles;
    }

    public String getTotalEngineHours() {
        return totalEngineHours;
    }

    public void setTotalEngineHours(String totalEngineHours) {
        this.totalEngineHours = totalEngineHours;
    }

    public String getCMVorderNumber() {
        return CMVorderNumber;
    }

    public void setCMVorderNumber(String CMVorderNumber) {
        this.CMVorderNumber = CMVorderNumber;
    }

    public String getLineDataCheckValue() {
        return lineDataCheckValue;
    }

    public void setLineDataCheckValue(String lineDataCheckValue) {
        this.lineDataCheckValue = lineDataCheckValue;
    }

    public String vehicle_miles;
    public String totalVehicleMiles;
    public String totalEngineHours;
    public String CMVorderNumber;
    public String lineDataCheckValue;
}
