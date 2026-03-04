package com.the_tms.models.Unlogs;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/**
 * Created by Jimit on 8/14/2017.
 */

public class AssignedUnLogsModel {



    @SerializedName("_id")
    @Expose
    private Id id;

    public Id getId() {
        return id;
    }

    public void setId(Id id) {
        this.id = id;
    }


    public int getRecord_id() {
        return record_id;
    }

    public void setRecord_id(int record_id) {
        this.record_id = record_id;
    }

    @SerializedName("record_id")
    @Expose
    private int record_id;


    @Override
    public String toString() {
        return "AssignedUnLogsModel{" +
                "id=" + id +
                ", record_id=" + record_id +
                ", tripId='" + tripId + '\'' +
                ", driverId=" + driverId +
                ", driverName='" + driverName + '\'' +
                ", truckUnitNo='" + truckUnitNo + '\'' +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                ", startCity='" + startCity + '\'' +
                ", endCity='" + endCity + '\'' +
                ", startState='" + startState + '\'' +
                ", endState='" + endState + '\'' +
                ", startOdometer='" + startOdometer + '\'' +
                ", endOdometer='" + endOdometer + '\'' +
                '}';
    }

    @SerializedName("trip_id")
    @Expose
    private String tripId;
    @SerializedName("driver_id")
    @Expose
    private String driverId;
    @SerializedName("driver_name")
    @Expose
    private String driverName;
    @SerializedName("truck_unit_no")
    @Expose
    private String truckUnitNo;
    @SerializedName("start_time")
    @Expose
    private String startTime;
    @SerializedName("end_time")
    @Expose
    private String endTime;
    @SerializedName("start_city")
    @Expose
    private String startCity;
    @SerializedName("end_city")
    @Expose
    private String endCity;
    @SerializedName("start_state")
    @Expose
    private String startState;
    @SerializedName("end_state")
    @Expose
    private String endState;
    @SerializedName("start_odometer")
    @Expose
    private String startOdometer;
    @SerializedName("end_odometer")
    @Expose
    private String endOdometer;


    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
    }

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getTruckUnitNo() {
        return truckUnitNo;
    }

    public void setTruckUnitNo(String truckUnitNo) {
        this.truckUnitNo = truckUnitNo;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getStartCity() {
        return startCity;
    }

    public void setStartCity(String startCity) {
        this.startCity = startCity;
    }

    public String getEndCity() {
        return endCity;
    }

    public void setEndCity(String endCity) {
        this.endCity = endCity;
    }

    public String getStartState() {
        return startState;
    }

    public void setStartState(String startState) {
        this.startState = startState;
    }

    public String getEndState() {
        return endState;
    }

    public void setEndState(String endState) {
        this.endState = endState;
    }

    public String getStartOdometer() {
        return startOdometer;
    }

    public void setStartOdometer(String startOdometer) {
        this.startOdometer = startOdometer;
    }

    public String getEndOdometer() {
        return endOdometer;
    }

    public void setEndOdometer(String endOdometer) {
        this.endOdometer = endOdometer;
    }

}
