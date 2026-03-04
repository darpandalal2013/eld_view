package com.the_tms.ui.viewmodel;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by Jimit on 6/7/2017.
 */

public class DriverStatusModel implements Parcelable{

   public String driverId;
   public String startTime;
   public String endTime;
   public String PrevStatus;

    protected DriverStatusModel(Parcel in) {
        driverId = in.readString();
        startTime = in.readString();
        endTime = in.readString();
        PrevStatus = in.readString();
        NewStaus = in.readString();
    }

    public DriverStatusModel()
    {

    }

    public static final Creator<DriverStatusModel> CREATOR = new Creator<DriverStatusModel>() {
        @Override
        public DriverStatusModel createFromParcel(Parcel in) {
            return new DriverStatusModel(in);
        }

        @Override
        public DriverStatusModel[] newArray(int size) {
            return new DriverStatusModel[size];
        }
    };

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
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

    public String getPrevStatus() {
        return PrevStatus;
    }

    public void setPrevStatus(String prevStatus) {
        PrevStatus = prevStatus;
    }

    public String getNewStaus() {
        return NewStaus;
    }

    public void setNewStaus(String newStaus) {
        NewStaus = newStaus;
    }

    String NewStaus;

    @Override
    public String toString() {
        return "DriverStatusModel{" +
                "driverId='" + driverId + '\'' +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                ", PrevStatus='" + PrevStatus + '\'' +
                ", NewStaus='" + NewStaus + '\'' +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(driverId);
        dest.writeString(startTime);
        dest.writeString(endTime);
        dest.writeString(PrevStatus);
        dest.writeString(NewStaus);
    }
}
