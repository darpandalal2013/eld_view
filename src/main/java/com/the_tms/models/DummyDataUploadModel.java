package com.the_tms.models;

/**
 * Created by Amlan on 7/4/2017.
 */

public class DummyDataUploadModel {
    public String d_end_date;
    public String d_end_time;

    public String getD_end_date() {
        return d_end_date;
    }

    @Override
    public String toString() {
        return "DummyDataUploadModel{" +
                "d_end_date='" + d_end_date + '\'' +
                ", d_end_time='" + d_end_time + '\'' +
                '}';
    }

    public void setD_end_date(String d_end_date) {
        this.d_end_date = d_end_date;
    }

    public String getD_end_time() {
        return d_end_time;
    }

    public void setD_end_time(String d_end_time) {
        this.d_end_time = d_end_time;
    }



}
