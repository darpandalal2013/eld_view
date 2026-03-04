package com.the_tms.models;

/**
 * Created by Amlan on 6/29/2017.
 */

public class LoginInfo {
    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    @Override
    public String toString() {
        return "LoginInfo{" +
                "companyName='" + companyName + '\'' +
                ", driverName='" + driverName + '\'' +
                ", password='" + password + '\'' +
                '}';
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public  String companyName;
    public  String driverName;
    public  String password;
}
