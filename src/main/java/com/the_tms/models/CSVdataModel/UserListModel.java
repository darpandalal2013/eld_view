package com.the_tms.models.CSVdataModel;

/**
 * Created by Jimit on 8/22/2017.
 */

public class UserListModel {

    public String OrderNumber;
    public String eldAccountType;
    public String lastName;
    public String firstName;
    public String lineDataCheckValue;

    public String getOrderNumber() {
        return OrderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        OrderNumber = orderNumber;
    }

    public String getEldAccountType() {
        return eldAccountType;
    }

    public void setEldAccountType(String eldAccountType) {
        this.eldAccountType = eldAccountType;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLineDataCheckValue() {
        return lineDataCheckValue;
    }

    public void setLineDataCheckValue(String lineDataCheckValue) {
        this.lineDataCheckValue = lineDataCheckValue;
    }
}
