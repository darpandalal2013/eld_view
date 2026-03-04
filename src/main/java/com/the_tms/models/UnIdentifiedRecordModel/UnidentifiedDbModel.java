package com.the_tms.models.UnIdentifiedRecordModel;

import com.google.gson.annotations.SerializedName;
import com.the_tms.models.BulkUploadRequestModel.Record;

import java.util.List;

/**
 * Created by Bhargav on 7/27/2017.
 */

public class UnidentifiedDbModel {

    int u_record_id;
    String u_record_obj;
    String u_time;

    @Override
    public String toString() {
        return "UnidentifiedDbModel{" +
                "u_record_id=" + u_record_id +
                ", u_record_obj='" + u_record_obj + '\'' +
                ", u_time='" + u_time + '\'' +
                '}';
    }

    public int getU_record_id() {
        return u_record_id;
    }

    public void setU_record_id(int u_record_id) {
        this.u_record_id = u_record_id;
    }

    public String getU_record_obj() {
        return u_record_obj;
    }

    public void setU_record_obj(String u_record_obj) {
        this.u_record_obj = u_record_obj;
    }

    public String getU_time() {
        return u_time;
    }

    public void setU_time(String u_time) {
        this.u_time = u_time;
    }
}
