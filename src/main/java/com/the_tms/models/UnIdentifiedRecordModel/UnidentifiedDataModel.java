package com.the_tms.models.UnIdentifiedRecordModel;

import com.google.gson.annotations.SerializedName;

/**
 * Created by bhargav on 7/27/2017.
 */

public class UnidentifiedDataModel {


    @SerializedName("u_odometer")
    private String u_odometer;
    @SerializedName("u_enginespeed")
    private String u_enginespeed;



    @SerializedName("u_endEngineHours")
    private String u_endEngineHours ;

    @SerializedName("u_month")
    private String u_month;
    @SerializedName("u_day")
    private String u_day;
    @SerializedName("u_year")
    private String u_year;
    @SerializedName("u_hour")
    private String u_hour;
    @SerializedName("u_min")
    private String u_min;
    @SerializedName("u_second")
    private String u_second;
    @SerializedName("u_road_speed")
    private String u_road_speed;
    @SerializedName("u_lattmin")
    private String u_lattmin;
    @SerializedName("u_lonnmin")
    private String u_lonnmin;



    public String getU_endEngineHours() {
        return u_endEngineHours;
    }

    public void setU_endEngineHours(String u_endEngineHours) {
        this.u_endEngineHours = u_endEngineHours;
    }

    public String getU_end_lattmin() {
        return u_end_lattmin;
    }

    public void setU_end_lattmin(String u_end_lattmin) {
        this.u_end_lattmin = u_end_lattmin;
    }

    public String getU_end_lonnmin() {
        return u_end_lonnmin;
    }

    public void setU_end_lonnmin(String u_end_lonnmin) {
        this.u_end_lonnmin = u_end_lonnmin;
    }

    @SerializedName("u_end_lattmin")
    private String u_end_lattmin;
    @SerializedName("u_end_lonnmin")
    private String u_end_lonnmin;

    public String getU_engineHours() {
        return u_engineHours;
    }

    public void setU_engineHours(String u_engineHours) {
        this.u_engineHours = u_engineHours;
    }

    public String getU_previousMiles() {
        return u_previousMiles;
    }

    public void setU_previousMiles(String u_previousMiles) {
        this.u_previousMiles = u_previousMiles;
    }

    public String getU_currentMiles() {
        return u_currentMiles;
    }

    public void setU_currentMiles(String u_currentMiles) {
        this.u_currentMiles = u_currentMiles;
    }

    @SerializedName("u_engineHours")

    private String u_engineHours;
    @SerializedName("u_previousMiles")
    private String u_previousMiles;

    public String getU_driver_id() {
        return u_driver_id;
    }

    public void setU_driver_id(String u_driver_id) {
        this.u_driver_id = u_driver_id;
    }

    @SerializedName("u_currentMiles")

    private String u_currentMiles;

    @SerializedName("u_driver_id")
    private String u_driver_id;

    @SerializedName("u_start_date_time")
    private String u_start_date_time;


    @SerializedName("u_end_date_time")
    private String u_end_date_time;

    @SerializedName("u_ble_address")

    private String u_ble_address;
    @SerializedName("u_flag_status")
    private String u_flag_status;
    @SerializedName("u_end_ododmeter")
    private String u_end_ododmeter;

    @SerializedName("u_start_city")
    private String u_start_city;
    @SerializedName("u_start_state")
    private String u_start_state;
    @SerializedName("u_end_city")
    private String u_end_city;

    public String getU_start_city() {
        return u_start_city;
    }

    public void setU_start_city(String u_start_city) {
        this.u_start_city = u_start_city;
    }

    public String getU_start_state() {
        return u_start_state;
    }

    public void setU_start_state(String u_start_state) {
        this.u_start_state = u_start_state;
    }

    public String getU_end_city() {
        return u_end_city;
    }

    public void setU_end_city(String u_end_city) {
        this.u_end_city = u_end_city;
    }

    public String getU_end_state() {
        return u_end_state;
    }

    public void setU_end_state(String u_end_state) {
        this.u_end_state = u_end_state;
    }

    @SerializedName("u_end_state")
    private String u_end_state;



    public String getU_end_ododmeter() {
        return u_end_ododmeter;
    }

    public void setU_end_ododmeter(String u_end_ododmeter) {
        this.u_end_ododmeter = u_end_ododmeter;
    }


    public String getU_flag_status() {
        return u_flag_status;
    }

    public void setU_flag_status(String u_flag_status) {
        this.u_flag_status = u_flag_status;
    }

    public String getU_start_date_time() {
        return u_start_date_time;
    }

    public void setU_start_date_time(String u_start_date_time) {
        this.u_start_date_time = u_start_date_time;
    }

    public String getU_end_date_time() {
        return u_end_date_time;
    }

    public void setU_end_date_time(String u_end_date_time) {
        this.u_end_date_time = u_end_date_time;
    }

    public String getU_ble_address() {
        return u_ble_address;
    }

    public void setU_ble_address(String u_ble_address) {
        this.u_ble_address = u_ble_address;
    }


    public String getU_odometer() {
        return u_odometer;
    }

    public void setU_odometer(String u_odometer) {
        this.u_odometer = u_odometer;
    }

    public String getU_enginespeed() {
        return u_enginespeed;
    }

    public void setU_enginespeed(String u_enginespeed) {
        this.u_enginespeed = u_enginespeed;
    }

    public String getU_month() {
        return u_month;
    }

    public void setU_month(String u_month) {
        this.u_month = u_month;
    }

    public String getU_day() {
        return u_day;
    }

    public void setU_day(String u_day) {
        this.u_day = u_day;
    }

    public String getU_year() {
        return u_year;
    }

    public void setU_year(String u_year) {
        this.u_year = u_year;
    }

    public String getU_hour() {
        return u_hour;
    }

    public void setU_hour(String u_hour) {
        this.u_hour = u_hour;
    }

    public String getU_min() {
        return u_min;
    }

    public void setU_min(String u_min) {
        this.u_min = u_min;
    }

    public String getU_second() {
        return u_second;
    }

    public void setU_second(String u_second) {
        this.u_second = u_second;
    }

    public String getU_road_speed() {
        return u_road_speed;
    }

    public void setU_road_speed(String u_road_speed) {
        this.u_road_speed = u_road_speed;
    }

    public String getU_lattmin() {
        return u_lattmin;
    }

    public void setU_lattmin(String u_lattmin) {
        this.u_lattmin = u_lattmin;
    }

    public String getU_lonnmin() {
        return u_lonnmin;
    }

    public void setU_lonnmin(String u_lonnmin) {
        this.u_lonnmin = u_lonnmin;
    }
}
