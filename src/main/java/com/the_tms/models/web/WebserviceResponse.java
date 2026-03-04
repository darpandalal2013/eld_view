
package com.the_tms.models.web;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class WebserviceResponse {

    @SerializedName("response")
    @Expose
    private Response response;

    public Response getResponse() {
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }

    @Override
    public String toString() {
        return "{" +
                "response=" + response +
                '}';
    }
}
