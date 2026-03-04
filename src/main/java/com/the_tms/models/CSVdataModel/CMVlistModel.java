package com.the_tms.models.CSVdataModel;

/**
 * Created by Jimit on 8/22/2017.
 */

public class CMVlistModel {

    public String orderNumber;
    public String unitNumber;
    public String vinNum;

    public String getStartDateforCompare() {
        return startDateforCompare;
    }

    public void setStartDateforCompare(String startDateforCompare) {
        this.startDateforCompare = startDateforCompare;
    }

    public String startDateforCompare;

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getUnitNumber() {
        return unitNumber;
    }

    public void setUnitNumber(String unitNumber) {
        this.unitNumber = unitNumber;
    }

    public String getVinNum() {
        return vinNum;
    }

    public void setVinNum(String vinNum) {
        this.vinNum = vinNum;
    }

    public String getLineDataCheckValue() {
        return LineDataCheckValue;
    }

    public void setLineDataCheckValue(String lineDataCheckValue) {
        LineDataCheckValue = lineDataCheckValue;
    }

    public String LineDataCheckValue;
}
