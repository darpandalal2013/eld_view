//package com.the_tms.models;
//
//
//import com.google.gson.annotations.SerializedName;
//
///**
// * Created by Bhargav on 7/10/2017.
// */
//
//public class UploadRecordModel {
//
//    @SerializedName("m_tripid")
//    public String m_tripid;
//    @SerializedName("m_companyid")
//    public String m_companyid;
//    @SerializedName("m_truckid")
//    public String m_truckid;
//    @SerializedName("m_truckunitno")
//    public String m_truckunitno;
//    @SerializedName("m_trailerid")
//    public String m_trailerid;
//    @SerializedName("m_trailerunitno")
//    public String m_trailerunitno;
//
//    @SerializedName("m_fueltype")
//    public String m_fueltype;
//    @SerializedName("m_driverid")
//    public String m_driverid;
//    @SerializedName("m_driverno")
//    public String m_driverno;
//
//    @SerializedName("m_drivername")
//    public String m_drivername;
//    @SerializedName("m_hasErrorid")
//    public String m_hasErrorid;
//    @SerializedName("m_timezoneid")
//    public String m_timezoneid;
//    @SerializedName("m_coDriverid")
//    public String m_coDriverid;
//    @SerializedName("m_time")
//    public String m_time;
//    @SerializedName("m_lattitude")
//    public String m_lattitude;
//    @SerializedName("m_longitude")
//    public String m_longitude;
//    @SerializedName("m_getOdoMeterReading")
//    public String m_getOdoMeterReading;
//    @SerializedName("m_differenceToBeUploaded")
//    public String m_differenceToBeUploaded;
//    @SerializedName("m_trip_miles")
//    public String m_trip_miles;
//    @SerializedName("m_miles_today")
//    public String m_miles_today;
//    @SerializedName("m_cityname")
//    public String m_cityname;
//
//
//    @SerializedName("m_statename")
//    public String m_statename;
//    @SerializedName("m_start_trip")
//    public String m_start_trip;
//    @SerializedName("m_end_trip")
//    public String m_end_trip;
//    @SerializedName("m_driver_status")
//    public String m_driver_status;
//    @SerializedName("m_driver_status_changed")
//    public String m_driver_status_changed;
//
//    @SerializedName("m_trip_status")
//    public String m_trip_status;
//    @SerializedName("m_trip_status_changed")
//    public String m_trip_status_changed;
//    @SerializedName("m_spn")
//    public String m_spn;
//    @SerializedName("m_start_time_hr")
//    public String m_start_time_hr;
//    @SerializedName("m_unidentified_record")
//    public String m_unidentified_record;
//    @SerializedName("m_eld_malfunction")
//    public String m_eld_malfunction;
//    @SerializedName("m_exemptionSelected")
//    public String m_exemptionSelected;
//    @SerializedName("m_engine_hrs")
//    public String m_engine_hrs;
//    @SerializedName("m_speed")
//    public String m_speed;
//    @SerializedName("m_hos_d")
//    public String m_hos_d;
//    @SerializedName("m_hos_nd")
//    public String m_hos_nd;
//    @SerializedName("m_hos_remaining")
//    public String m_hos_remaining;
//
//
//
//    public String getM_tripid() {
//        return m_tripid;
//    }
//
//    public void setM_tripid(String m_tripid) {
//        this.m_tripid = m_tripid;
//    }
//
//    public String getM_companyid() {
//        return m_companyid;
//    }
//
//    public void setM_companyid(String m_companyid) {
//        this.m_companyid = m_companyid;
//    }
//
//    public String getM_truckid() {
//        return m_truckid;
//    }
//
//    public void setM_truckid(String m_truckid) {
//        this.m_truckid = m_truckid;
//    }
//
//    public String getM_truckunitno() {
//        return m_truckunitno;
//    }
//
//    public void setM_truckunitno(String m_truckunitno) {
//        this.m_truckunitno = m_truckunitno;
//    }
//
//    public String getM_trailerid() {
//        return m_trailerid;
//    }
//
//    public void setM_trailerid(String m_trailerid) {
//        this.m_trailerid = m_trailerid;
//    }
//
//    public String getM_trailerunitno() {
//        return m_trailerunitno;
//    }
//
//    public void setM_trailerunitno(String m_trailerunitno) {
//        this.m_trailerunitno = m_trailerunitno;
//    }
//
//    public String getM_fueltype() {
//        return m_fueltype;
//    }
//
//    public void setM_fueltype(String m_fueltype) {
//        this.m_fueltype = m_fueltype;
//    }
//
//    public String getM_driverid() {
//        return m_driverid;
//    }
//
//    public void setM_driverid(String m_driverid) {
//        this.m_driverid = m_driverid;
//    }
//
//    public String getM_driverno() {
//        return m_driverno;
//    }
//
//    public void setM_driverno(String m_driverno) {
//        this.m_driverno = m_driverno;
//    }
//
//    public String getM_drivername() {
//        return m_drivername;
//    }
//
//    public void setM_drivername(String m_drivername) {
//        this.m_drivername = m_drivername;
//    }
//
//    public String getM_hasErrorid() {
//        return m_hasErrorid;
//    }
//
//    public void setM_hasErrorid(String m_hasErrorid) {
//        this.m_hasErrorid = m_hasErrorid;
//    }
//
//    public String getM_timezoneid() {
//        return m_timezoneid;
//    }
//
//    public void setM_timezoneid(String m_timezoneid) {
//        this.m_timezoneid = m_timezoneid;
//    }
//
//    public String getM_coDriverid() {
//        return m_coDriverid;
//    }
//
//    public void setM_coDriverid(String m_coDriverid) {
//        this.m_coDriverid = m_coDriverid;
//    }
//
//    public String getM_time() {
//        return m_time;
//    }
//
//    public void setM_time(String m_time) {
//        this.m_time = m_time;
//    }
//
//    public String getM_lattitude() {
//        return m_lattitude;
//    }
//
//    public void setM_lattitude(String m_lattitude) {
//        this.m_lattitude = m_lattitude;
//    }
//
//    public String getM_longitude() {
//        return m_longitude;
//    }
//
//    public void setM_longitude(String m_longitude) {
//        this.m_longitude = m_longitude;
//    }
//
//    public String getM_getOdoMeterReading() {
//        return m_getOdoMeterReading;
//    }
//
//    public void setM_getOdoMeterReading(String m_getOdoMeterReading) {
//        this.m_getOdoMeterReading = m_getOdoMeterReading;
//    }
//
//    public String getM_differenceToBeUploaded() {
//        return m_differenceToBeUploaded;
//    }
//
//    public void setM_differenceToBeUploaded(String m_differenceToBeUploaded) {
//        this.m_differenceToBeUploaded = m_differenceToBeUploaded;
//    }
//
//    public String getM_trip_miles() {
//        return m_trip_miles;
//    }
//
//    public void setM_trip_miles(String m_trip_miles) {
//        this.m_trip_miles = m_trip_miles;
//    }
//
//    public String getM_miles_today() {
//        return m_miles_today;
//    }
//
//    public void setM_miles_today(String m_miles_today) {
//        this.m_miles_today = m_miles_today;
//    }
//
//    public String getM_cityname() {
//        return m_cityname;
//    }
//
//    public void setM_cityname(String m_cityname) {
//        this.m_cityname = m_cityname;
//    }
//
//    public String getM_statename() {
//        return m_statename;
//    }
//
//    public void setM_statename(String m_statename) {
//        this.m_statename = m_statename;
//    }
//
//    public String getM_start_trip() {
//        return m_start_trip;
//    }
//
//    public void setM_start_trip(String m_start_trip) {
//        this.m_start_trip = m_start_trip;
//    }
//
//    public String getM_end_trip() {
//        return m_end_trip;
//    }
//
//    public void setM_end_trip(String m_end_trip) {
//        this.m_end_trip = m_end_trip;
//    }
//
//    public String getM_driver_status() {
//        return m_driver_status;
//    }
//
//    public void setM_driver_status(String m_driver_status) {
//        this.m_driver_status = m_driver_status;
//    }
//
//    public String getM_driver_status_changed() {
//        return m_driver_status_changed;
//    }
//
//    public void setM_driver_status_changed(String m_driver_status_changed) {
//        this.m_driver_status_changed = m_driver_status_changed;
//    }
//
//    public String getM_trip_status() {
//        return m_trip_status;
//    }
//
//    public void setM_trip_status(String m_trip_status) {
//        this.m_trip_status = m_trip_status;
//    }
//
//    public String getM_trip_status_changed() {
//        return m_trip_status_changed;
//    }
//
//    public void setM_trip_status_changed(String m_trip_status_changed) {
//        this.m_trip_status_changed = m_trip_status_changed;
//    }
//
//    public String getM_spn() {
//        return m_spn;
//    }
//
//    public void setM_spn(String m_spn) {
//        this.m_spn = m_spn;
//    }
//
//    public String getM_start_time_hr() {
//        return m_start_time_hr;
//    }
//
//    public void setM_start_time_hr(String m_start_time_hr) {
//        this.m_start_time_hr = m_start_time_hr;
//    }
//
//    public String getM_unidentified_record() {
//        return m_unidentified_record;
//    }
//
//    public void setM_unidentified_record(String m_unidentified_record) {
//        this.m_unidentified_record = m_unidentified_record;
//    }
//
//    public String getM_eld_malfunction() {
//        return m_eld_malfunction;
//    }
//
//    public void setM_eld_malfunction(String m_eld_malfunction) {
//        this.m_eld_malfunction = m_eld_malfunction;
//    }
//
//    public String getM_exemptionSelected() {
//        return m_exemptionSelected;
//    }
//
//    public void setM_exemptionSelected(String m_exemptionSelected) {
//        this.m_exemptionSelected = m_exemptionSelected;
//    }
//
//    public String getM_engine_hrs() {
//        return m_engine_hrs;
//    }
//
//    public void setM_engine_hrs(String m_engine_hrs) {
//        this.m_engine_hrs = m_engine_hrs;
//    }
//
//    public String getM_speed() {
//        return m_speed;
//    }
//
//    public void setM_speed(String m_speed) {
//        this.m_speed = m_speed;
//    }
//
//    public String getM_hos_d() {
//        return m_hos_d;
//    }
//
//    public void setM_hos_d(String m_hos_d) {
//        this.m_hos_d = m_hos_d;
//    }
//
//    public String getM_hos_nd() {
//        return m_hos_nd;
//    }
//
//    public void setM_hos_nd(String m_hos_nd) {
//        this.m_hos_nd = m_hos_nd;
//    }
//
//    public String getM_hos_remaining() {
//        return m_hos_remaining;
//    }
//
//    public void setM_hos_remaining(String m_hos_remaining) {
//        this.m_hos_remaining = m_hos_remaining;
//    }
//
//}
