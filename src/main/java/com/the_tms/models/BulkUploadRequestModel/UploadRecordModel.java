
package com.the_tms.models.BulkUploadRequestModel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class UploadRecordModel {

    @SerializedName("records")
    private List<Record> records ;

    @Override
    public String toString() {
        return "UploadRecordModel{" +
                "records=" + records +
                '}';
    }

    public List<Record> getRecords() {
        return records;
    }

    public void setRecords(List<Record> records) {
        this.records = records;
    }

}
