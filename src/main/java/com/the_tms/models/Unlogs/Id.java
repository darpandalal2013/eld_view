
package com.the_tms.models.Unlogs;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Id {

    @SerializedName("trip_id")
    @Expose
    private String tripId;

    @Override
    public String toString() {
        return "Id{" +
                "tripId='" + tripId + '\'' +
                '}';
    }

    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
    }

}
