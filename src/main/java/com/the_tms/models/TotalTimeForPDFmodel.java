package com.the_tms.models;

/**
 * Created by Amlan on 7/7/2017.
 */

public class TotalTimeForPDFmodel {
    String t_off_duty="00.00";
    String t_on_duty="00.00";
    String t_driving="00.00";
    String t_sleeperbirth="00.00";

    @Override
    public String toString() {
        return "TotalTimeForPDFmodel{" +
                "t_off_duty='" + t_off_duty + '\'' +
                ", t_on_duty='" + t_on_duty + '\'' +
                ", t_driving='" + t_driving + '\'' +
                ", t_sleeperbirth='" + t_sleeperbirth + '\'' +
                '}';
    }

    public String getT_off_duty() {
        return t_off_duty;
    }

    public void setT_off_duty(String t_off_duty) {
        this.t_off_duty = t_off_duty;
    }

    public String getT_on_duty() {
        return t_on_duty;
    }

    public void setT_on_duty(String t_on_duty) {
        this.t_on_duty = t_on_duty;
    }

    public String getT_driving() {
        return t_driving;
    }

    public void setT_driving(String t_driving) {
        this.t_driving = t_driving;
    }

    public String getT_sleeperbirth() {
        return t_sleeperbirth;
    }

    public void setT_sleeperbirth(String t_sleeperbirth) {
        this.t_sleeperbirth = t_sleeperbirth;
    }


}
