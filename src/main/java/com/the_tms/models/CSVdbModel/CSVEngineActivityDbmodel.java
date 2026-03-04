package com.the_tms.models.CSVdbModel;

/**
 * Created by Jimit on 10/17/2017.
 */

public class CSVEngineActivityDbmodel {


    public String sequenceNO="";
    public String eventCode=""; //status in table
    public String evenstDate=""; //status in table
    public String eventTime=""; //status in table
    public String e_lattitude=""; //status in table
    public String e_longitude=""; //status in table

    public String engineCityName;
    public String getEngineCityName() {
        return engineCityName;
    }
    public void setEngineCityName(String engineCityName) {
        this.engineCityName = engineCityName;
    }

    public String engineStateName;
    public String getEngineStateName() {
        return engineStateName;
    }
    public void setEngineStateName(String engineStateName) {
        this.engineStateName = engineStateName;
    }

    public String getSequenceNO() {
        return sequenceNO;
    }

    public void setSequenceNO(String sequenceNO) {
        this.sequenceNO = sequenceNO;
    }

    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public String getEvenstDate() {
        return evenstDate;
    }

    public void setEvenstDate(String evenstDate) {
        this.evenstDate = evenstDate;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public String getE_lattitude() {
        return e_lattitude;
    }

    public void setE_lattitude(String e_lattitude) {
        this.e_lattitude = e_lattitude;
    }

    public String getE_longitude() {
        return e_longitude;
    }

    public void setE_longitude(String e_longitude) {
        this.e_longitude = e_longitude;
    }

    public String getCMVpowerUnitNo() {
        return CMVpowerUnitNo;
    }

    public void setCMVpowerUnitNo(String CMVpowerUnitNo) {
        this.CMVpowerUnitNo = CMVpowerUnitNo;
    }

    public String getCMVvin() {
        return CMVvin;
    }

    public void setCMVvin(String CMVvin) {
        this.CMVvin = CMVvin;
    }

    public String getTrailerNo() {
        return trailerNo;
    }

    public void setTrailerNo(String trailerNo) {
        this.trailerNo = trailerNo;
    }


    public String getTotal_vehicle_miles() {
        return total_vehicle_miles;
    }

    public void setTotal_vehicle_miles(String total_vehicle_miles) {
        this.total_vehicle_miles = total_vehicle_miles;
    }

    public String getTotal_engine_hours() {
        return total_engine_hours;
    }

    public void setTotal_engine_hours(String total_engine_hours) {
        this.total_engine_hours = total_engine_hours;
    }

    public String getShipping_doc_number() {
        return shipping_doc_number;
    }

    public void setShipping_doc_number(String shipping_doc_number) {
        this.shipping_doc_number = shipping_doc_number;
    }

    public String CMVpowerUnitNo=""; //status in table
    public String CMVvin=""; //status in table
    public String trailerNo=""; //status in table
    public String total_vehicle_miles="";
    public String total_engine_hours="";
    public String shipping_doc_number="";
}
