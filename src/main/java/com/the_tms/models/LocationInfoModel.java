package com.the_tms.models;

/**
 * Created by Amlan on 7/5/2017.
 */

public class LocationInfoModel {
  public  String city_name;
  public  String state_name;
  public  double lat;
  public  double lon;

    @Override
    public String toString() {
        return "LocationInfoModel{" +
                "city_name='" + city_name + '\'' +
                ", state_name='" + state_name + '\'' +
                ", lat=" + lat +
                ", lon=" + lon +
                '}';
    }

    public String getCity_name() {
        return city_name;
    }

    public void setCity_name(String city_name) {
        this.city_name = city_name;
    }

    public String getState_name() {
        return state_name;
    }

    public void setState_name(String state_name) {
        this.state_name = state_name;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLon() {
        return lon;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }
}
