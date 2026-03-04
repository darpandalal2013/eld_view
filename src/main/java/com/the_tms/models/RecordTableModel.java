package com.the_tms.models;

/**
 * Created by Amlan on 7/11/2017.
 */

public class RecordTableModel {

    int record_id;
    String record_obj;
    String time;

    @Override
    public String toString() {
        return "RecordTableModel{" +
                "record_id=" + record_id +
                ", record_obj='" + record_obj + '\'' +
                ", time='" + time + '\'' +
                '}';
    }

    public int getRecord_id() {
        return record_id;
    }

    public void setRecord_id(int record_id) {
        this.record_id = record_id;
    }

    public String getRecord_obj() {
        return record_obj;
    }

    public void setRecord_obj(String record_obj) {
        this.record_obj = record_obj;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
