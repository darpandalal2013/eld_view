
package com.the_tms.models.BulkUploadRequestModel;

import com.google.gson.annotations.SerializedName;

public class Record {

    @SerializedName("trip_id")
    private String tripId;
    @SerializedName("company_id")
    private String companyId;


    public String getBt_connected() {
        return bt_connected;
    }

    public void setBt_connected(String bt_connected) {
        this.bt_connected = bt_connected;
    }

    @Override
    public String toString() {
        return "Record{" +
                "tripId='" + tripId + '\'' +
                ", companyId='" + companyId + '\'' +
                ", bt_connected='" + bt_connected + '\'' +
                ", truckId='" + truckId + '\'' +
                ", truckUnitNo='" + truckUnitNo + '\'' +
                ", driverId='" + driverId + '\'' +
                ", driverNo='" + driverNo + '\'' +
                ", driverName='" + driverName + '\'' +
                ", time='" + time + '\'' +
                ", latitude='" + latitude + '\'' +
                ", longitude='" + longitude + '\'' +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", distance='" + distance + '\'' +
                ", odometerReading='" + odometerReading + '\'' +
                ", startTrip='" + startTrip + '\'' +
                ", endTrip='" + endTrip + '\'' +
                ", driverStatus='" + driverStatus + '\'' +
                ", tripStatus='" + tripStatus + '\'' +
                ", timezoneId='" + timezoneId + '\'' +
                ", startTimeHr='" + startTimeHr + '\'' +
                ", exemptDriverStatus='" + exemptDriverStatus + '\'' +
                ", engineHrs='" + engineHrs + '\'' +
                ", tripMiles='" + tripMiles + '\'' +
                ", milesToday='" + milesToday + '\'' +
                ", trailer_id='" + trailer_id + '\'' +
                ", fuel_type='" + fuel_type + '\'' +
                ", hos_errors_id='" + hos_errors_id + '\'' +
                ", trailer_unit_no='" + trailer_unit_no + '\'' +
                ", co_driver_id='" + co_driver_id + '\'' +
                ", driver_status_changed='" + driver_status_changed + '\'' +
                ", trip_status_changed='" + trip_status_changed + '\'' +
                ", malfunction_diagnostics_code_id='" + malfunction_diagnostics_code_id + '\'' +
                ", unidentified_record='" + unidentified_record + '\'' +
                ", eld_malfunction='" + eld_malfunction + '\'' +
                ", speed='" + speed + '\'' +
                ", hos_d='" + hos_d + '\'' +
                ", hos_nd='" + hos_nd + '\'' +
                ", hos_remaining='" + hos_remaining + '\'' +
                ", prev_distance='" + prev_distance + '\'' +
                ", hos_w='" + hos_w + '\'' +
                ", eld_device_number='" + eld_device_number + '\'' +
                ", mobile_device_name='" + mobile_device_name + '\'' +
                ", mobile_device_version='" + mobile_device_version + '\'' +
                '}';
    }

    @SerializedName("bt_connected")
    private String bt_connected;
    @SerializedName("truck_id")
    private String truckId;
    @SerializedName("truck_unit_no")
    private String truckUnitNo;
    @SerializedName("driver_id")
    private String driverId;
    @SerializedName("driver_no")
    private String driverNo;
    @SerializedName("driver_name")
    private String driverName;
    @SerializedName("time")
    private String time;
    @SerializedName("latitude")
    private String latitude;
    @SerializedName("longitude")
    private String longitude;
    @SerializedName("city")
    private String city;
    @SerializedName("state")
    private String state;
    @SerializedName("distance")
    private String distance;
    @SerializedName("odometer_reading")
    private String odometerReading;
    @SerializedName("start_trip")
    private String startTrip;
    @SerializedName("end_trip")
    private String endTrip;
    @SerializedName("driver_status")
    private String driverStatus;
    @SerializedName("trip_status")
    private String tripStatus;
    @SerializedName("timezone_id")
    private String timezoneId;
    @SerializedName("start_time_hr")
    private String startTimeHr;
    @SerializedName("exempt_driver_status")
    private String exemptDriverStatus;
    @SerializedName("engine_hrs")
    private String engineHrs;
    @SerializedName("trip_miles")
    private String tripMiles;
    @SerializedName("miles_today")
    private String milesToday;


    @SerializedName("trailer_id")
    private String trailer_id;

    @SerializedName("fuel_type")
    private String fuel_type;

    @SerializedName("hos_errors_id")
    private String hos_errors_id;


    @SerializedName("trailer_unit_no")
    private String trailer_unit_no;

    @SerializedName("co_driver_id")
    private String co_driver_id;


    @SerializedName("driver_status_changed")
    private String driver_status_changed;

    @SerializedName("trip_status_changed")
    private String trip_status_changed;

    @SerializedName("malfunction_diagnostics_code_id")
    private String malfunction_diagnostics_code_id;

    @SerializedName("unidentified_record")
    private String unidentified_record;

    @SerializedName("eld_malfunction")
    private String eld_malfunction;

    @SerializedName("speed")
    private String speed;

    @SerializedName("hos_d")
    private String hos_d;

    @SerializedName("hos_nd")
    private String hos_nd;

    @SerializedName("hos_remaining")
    private String hos_remaining;

    @SerializedName("prev_distance")
    private String prev_distance;

    public String getEngine_power_up() {
        return engine_power_up;
    }

    public void setEngine_power_up(String engine_power_up) {
        this.engine_power_up = engine_power_up;
    }

    @SerializedName("engine_power_up")
    private String engine_power_up;


    public String getHos_w() {
        return hos_w;
    }

    public void setHos_w(String hos_w) {
        this.hos_w = hos_w;
    }

    public String getEld_device_number() {
        return eld_device_number;
    }

    public void setEld_device_number(String eld_device_number) {
        this.eld_device_number = eld_device_number;
    }

    public String getMobile_device_name() {
        return mobile_device_name;
    }

    public void setMobile_device_name(String mobile_device_name) {
        this.mobile_device_name = mobile_device_name;
    }

    public String getMobile_device_version() {
        return mobile_device_version;
    }

    public void setMobile_device_version(String mobile_device_version) {
        this.mobile_device_version = mobile_device_version;
    }

    @SerializedName("hos_w")
    private String hos_w;
    @SerializedName("eld_device_number")
    private String eld_device_number;
    @SerializedName("mobile_device_name")
    private String mobile_device_name;
    @SerializedName("mobile_device_version")
    private String mobile_device_version;


    public String getPrev_distance() {
        return prev_distance;
    }

    public void setPrev_distance(String prev_distance) {
        this.prev_distance = prev_distance;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public String getOdometerReading() {
        return odometerReading;
    }

    public void setOdometerReading(String odometerReading) {
        this.odometerReading = odometerReading;
    }

    public String getStartTrip() {
        return startTrip;
    }

    public void setStartTrip(String startTrip) {
        this.startTrip = startTrip;
    }

    public String getEndTrip() {
        return endTrip;
    }

    public void setEndTrip(String endTrip) {
        this.endTrip = endTrip;
    }

    public String getDriverStatus() {
        return driverStatus;
    }

    public void setDriverStatus(String driverStatus) {
        this.driverStatus = driverStatus;
    }

    public String getTripStatus() {
        return tripStatus;
    }

    public void setTripStatus(String tripStatus) {
        this.tripStatus = tripStatus;
    }

    public String getTimezoneId() {
        return timezoneId;
    }

    public void setTimezoneId(String timezoneId) {
        this.timezoneId = timezoneId;
    }

    public String getStartTimeHr() {
        return startTimeHr;
    }

    public void setStartTimeHr(String startTimeHr) {
        this.startTimeHr = startTimeHr;
    }

    public String getExemptDriverStatus() {
        return exemptDriverStatus;
    }

    public void setExemptDriverStatus(String exemptDriverStatus) {
        this.exemptDriverStatus = exemptDriverStatus;
    }

    public String getEngineHrs() {
        return engineHrs;
    }

    public void setEngineHrs(String engineHrs) {
        this.engineHrs = engineHrs;
    }

    public String getTripMiles() {
        return tripMiles;
    }

    public void setTripMiles(String tripMiles) {
        this.tripMiles = tripMiles;
    }

    public String getMilesToday() {
        return milesToday;
    }

    public void setMilesToday(String milesToday) {
        this.milesToday = milesToday;
    }

    public String getTrailer_id() {
        return trailer_id;
    }

    public void setTrailer_id(String trailer_id) {
        this.trailer_id = trailer_id;
    }

    public String getFuel_type() {
        return fuel_type;
    }

    public void setFuel_type(String fuel_type) {
        this.fuel_type = fuel_type;
    }

    public String getHos_errors_id() {
        return hos_errors_id;
    }

    public void setHos_errors_id(String hos_errors_id) {
        this.hos_errors_id = hos_errors_id;
    }

    public String getTrailer_unit_no() {
        return trailer_unit_no;
    }

    public void setTrailer_unit_no(String trailer_unit_no) {
        this.trailer_unit_no = trailer_unit_no;
    }

    public String getCo_driver_id() {
        return co_driver_id;
    }

    public void setCo_driver_id(String co_driver_id) {
        this.co_driver_id = co_driver_id;
    }

    public String getDriver_status_changed() {
        return driver_status_changed;
    }

    public void setDriver_status_changed(String driver_status_changed) {
        this.driver_status_changed = driver_status_changed;
    }

    public String getTrip_status_changed() {
        return trip_status_changed;
    }

    public void setTrip_status_changed(String trip_status_changed) {
        this.trip_status_changed = trip_status_changed;
    }

    public String getMalfunction_diagnostics_code_id() {
        return malfunction_diagnostics_code_id;
    }

    public void setMalfunction_diagnostics_code_id(String malfunction_diagnostics_code_id) {
        this.malfunction_diagnostics_code_id = malfunction_diagnostics_code_id;
    }

    public String getUnidentified_record() {
        return unidentified_record;
    }

    public void setUnidentified_record(String unidentified_record) {
        this.unidentified_record = unidentified_record;
    }

    public String getEld_malfunction() {
        return eld_malfunction;
    }

    public void setEld_malfunction(String eld_malfunction) {
        this.eld_malfunction = eld_malfunction;
    }

    public String getSpeed() {
        return speed;
    }

    public void setSpeed(String speed) {
        this.speed = speed;
    }

    public String getHos_d() {
        return hos_d;
    }

    public void setHos_d(String hos_d) {
        this.hos_d = hos_d;
    }

    public String getHos_nd() {
        return hos_nd;
    }

    public void setHos_nd(String hos_nd) {
        this.hos_nd = hos_nd;
    }

    public String getHos_remaining() {
        return hos_remaining;
    }

    public void setHos_remaining(String hos_remaining) {
        this.hos_remaining = hos_remaining;
    }


    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getTruckId() {
        return truckId;
    }

    public void setTruckId(String truckId) {
        this.truckId = truckId;
    }

    public String getTruckUnitNo() {
        return truckUnitNo;
    }

    public void setTruckUnitNo(String truckUnitNo) {
        this.truckUnitNo = truckUnitNo;
    }

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }

    public String getDriverNo() {
        return driverNo;
    }

    public void setDriverNo(String driverNo) {
        this.driverNo = driverNo;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

}
