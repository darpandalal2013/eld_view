package com.the_tms.models;

/**
 * Created by ${Bhargav} on 12/27/2017.
 */

public class Gps_pojo {

    public  double oldlat;
    public  double oldlon;
    public  double newlat;
public String mydist;

    public String getMydist() {
        return mydist;
    }

    public void setMydist(String mydist) {
        this.mydist = mydist;
    }

    public double getOldlat() {
        return oldlat;
    }

    public void setOldlat(double oldlat) {
        this.oldlat = oldlat;
    }

    public double getOldlon() {
        return oldlon;
    }

    public void setOldlon(double oldlon) {
        this.oldlon = oldlon;
    }

    public double getNewlat() {
        return newlat;
    }

    public void setNewlat(double newlat) {
        this.newlat = newlat;
    }

    public double getNewlon() {
        return newlon;
    }

    public void setNewlon(double newlon) {
        this.newlon = newlon;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public  double newlon;
    public double distance;
}
