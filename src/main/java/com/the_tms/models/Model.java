package com.the_tms.models;

import java.util.Comparator;
import java.util.Date;

/**
 * Created by Amlan on 3/6/2017.
 */

public class Model
{
    Date dateTime;
    public Date getDateTime()
    {
        return dateTime;
    }
    public void setDateTime(Date datetime)
    {
        this.dateTime = datetime;
    }


    String date;
    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }


    String hours;
    public String getHours() {
        return hours;
    }
    public void setHours(String hours) {
        this.hours = hours;
    }


    int resId;
    public int getResId() {
        return resId;
    }
    public void setResId(int resId) {
        this.resId = resId;
    }

    String time;
    public String getTime() {
        return time;
    }
    public void setTime(String time) {
        this.time = time;
    }


    String city;
    public String getCity() {
        return city;
    }
    public void setCity(String city) {
        this.city = city;
    }


    String state;
    public String getState() {
        return state;
    }
    public void setState(String state) {
        this.state = state;
    }

    String odometer_reading;
    public String getOdometer_reading() {
        return odometer_reading;
    }
    public void setOdometer_reading(String odometer_reading) {
        this.odometer_reading = odometer_reading;
    }


    String engine_hrs;
    public String getEngine_hrs() {
        return engine_hrs;
    }
    public void setEngine_hrs(String engine_hrs) {
        this.engine_hrs = engine_hrs;
    }


    String driver_status;
    public String getDriver_status() {
        return driver_status;
    }
    public void setDriver_status(String driver_status) {
        this.driver_status = driver_status;
    }


    String trip_status;
    public String getTrip_status() {
        return trip_status;
    }
    public void setTrip_status(String trip_status) {
        this.trip_status = trip_status;
    }


    String hourTime;
    public String getHourTime() {
        return hourTime;
    }
    public void setHourTime(String hourTime) {
        this.hourTime = hourTime;
    }


    String driverStatus;
    public String getDriverStatus() {
        return driverStatus;
    }
    public void setDriverStatus(String driverStatus) {
        this.driverStatus = driverStatus;
    }


    String tripStatus;
    public String getTripStatus() {
        return tripStatus;
    }
    public void setTripStatus(String tripStatus) {
        this.tripStatus = tripStatus;
    }


    String exemptions;
    public String getExemptions() {
        return exemptions;
    }
    public void setExemptions(String exemptions) {
        this.exemptions = exemptions;
    }


    String status;
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }


    String startTime;
    public String getStartTime() {
        return startTime;
    }
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    String engineHours;
    public String getEngineHours() {
        return engineHours;
    }
    public void setEngineHours(String engineHours) {
        this.engineHours = engineHours;
    }

    String odoReading;
    public String getOdoReading()
    {
        return odoReading;
    }
    public void setOdoReading(String odoReading)
    {
        this.odoReading = odoReading;
    }




    String totalTime;
    public String getTotalTime() {
        return totalTime;
    }
    public void setTotalTime(String totalTime) {
        this.totalTime = totalTime;
    }


    String endTime;
    public String getEndTime() {
        return endTime;
    }
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    long differenceInMinutes;
    public long getDifferenceInMinutes() {
        return differenceInMinutes;
    }
    public void setDifferenceInMinutes(long differenceInMinutes) {
        this.differenceInMinutes = differenceInMinutes;
    }


    String hosErrors;
    public String getHosErrors() {
        return hosErrors;
    }
    public void setHosErrors(String hosErrors) {
        this.hosErrors = hosErrors;
    }


    String checkBoxName;
    public String getCheckBoxName()
    {
        return checkBoxName;
    }
    public void setCheckBoxName(String checkBoxName)
    {
        this.checkBoxName = checkBoxName;
    }


    String checkBoxTextContent;
    public String getCheckBoxTextContent() {
        return checkBoxTextContent;
    }
    public void setCheckBoxTextContent(String checkBoxTextContent) {
        this.checkBoxTextContent = checkBoxTextContent;
    }


    boolean selected;
    public boolean isSelected()
    {
        return selected;
    }
    public void setSelected(boolean selected)
    {
        this.selected = selected;
    }


    String partName;
    public String getPartName() {
        return partName;
    }
    public void setPartName(String partName) {
        this.partName = partName;
    }


    String defectDescription;
    public String getDefectDescription() {
        return defectDescription;
    }
    public void setDefectDescription(String defectDescription) {
        this.defectDescription = defectDescription;
    }

    public Date getErrorDateTime() {
        return errorDateTime;
    }

    public void setErrorDateTime(Date errorDateTime) {
        this.errorDateTime = errorDateTime;
    }

   public Date errorDateTime;

    public String tripId;
    public String getTripId() {
        return tripId;
    }
    public void setTripId(String tripId) {
        this.tripId = tripId;
    }

    public String displayTripId;
    public String getDisplayTripId() {
        return displayTripId;
    }
    public void setDisplayTripId(String displayTripId) {
        this.displayTripId = displayTripId;
    }

    public String endTripId;
    public String getEndTripId() {
        return endTripId;
    }
    public void setEndTripId(String endTripId) {
        this.endTripId = endTripId;
    }

    public String totalMiles;
    public String getTotalMiles() {
        return totalMiles;
    }
    public void setTotalMiles(String totalMiles) {
        this.totalMiles = totalMiles;
    }

    public static Comparator<Model> timeComparator = new Comparator<Model>() {
        @Override
        public int compare(Model model, Model model2) {
            return (model.getErrorDateTime()).compareTo(model2.getErrorDateTime());

        }
    };

    public String docType;
    public String getDocType() {
        return docType;
    }
    public void setDocType(String docType) {
        this.docType = docType;
    }

    public String reference_number;
    public String getReference_number() {
        return reference_number;
    }
    public void setReference_number(String reference_number) {
        this.reference_number = reference_number;
    }

    public String description;
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public String image_name;
    public String getImage_name()
    {
        return image_name;
    }
    public void setImage_name(String image_name)
    {
        this.image_name = image_name;
    }
}
