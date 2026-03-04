package com.the_tms.models.CSVdbModel;

/**
 * Created by Jimit on 10/17/2017.
 */

public class CSVLoginLogoutDBmodel {

    public String sequenceNO="";
    public String eventCode=""; //status in table
    public String eventDate=""; //status in table
    public String eventTime=""; //status in table
    public String eld_user_name="";//status codes in table
    public String total_vehicle_miles="";
    public String total_engine_hours="";
    public String loginCityName;
    public String loginStateName;


    public String getLoginStateName() {
        return loginStateName;
    }
    public void setLoginStateName(String loginStateName) {
        this.loginStateName = loginStateName;
    }

    public String getLoginCityName() {
        return loginCityName;
    }
    public void setLoginCityName(String loginCityName) {
        this.loginCityName = loginCityName;
    }

    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    public String getSequenceNO() {
        return sequenceNO;
    }

    public void setSequenceNO(String sequenceNO) {
        this.sequenceNO = sequenceNO;
    }

    public String getEventDate() {
        return eventDate;
    }

    public void setEventDate(String eventDate) {
        this.eventDate = eventDate;
    }

    public String getEventTime() {
        return eventTime;
    }

    public void setEventTime(String eventTime) {
        this.eventTime = eventTime;
    }

    public String getEld_user_name() {
        return eld_user_name;
    }

    public void setEld_user_name(String eld_user_name) {
        this.eld_user_name = eld_user_name;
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
}
