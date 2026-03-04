
package com.the_tms.models.Unlogs;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class UnLogsList {

    @SerializedName("unidentified_lists")
    @Expose
    private List<UnidentifiedList> unidentifiedLists =new ArrayList<>();

    @Override
    public String toString() {
        return "UnLogsList{" +
                "unidentifiedLists=" + unidentifiedLists +
                '}';
    }

    public List<UnidentifiedList> getUnidentifiedLists() {
        return unidentifiedLists;
    }

    public void setUnidentifiedLists(List<UnidentifiedList> unidentifiedLists) {
        this.unidentifiedLists = unidentifiedLists;
    }

}
