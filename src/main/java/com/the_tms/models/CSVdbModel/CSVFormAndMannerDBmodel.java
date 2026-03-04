package com.the_tms.models.CSVdbModel;

/**
 * Created by Bhargav on 10/16/2017.
 */

public class CSVFormAndMannerDBmodel {


    public String MalfunctionDate="";

    public String getMalfunctionTime() {
        return MalfunctionTime;
    }

    public void setMalfunctionTime(String malfunctionTime) {
        MalfunctionTime = malfunctionTime;
    }

    public String MalfunctionTime="";
    public String EventCodeFormalfunction=""; //code  in table
    public String SignatureDate=""; //status in table
    public String SignatureTime="";//status codes in table

    public String getMalfunctionDate() {
        return MalfunctionDate;
    }

    public void setMalfunctionDate(String malfunctionDate) {
        MalfunctionDate = malfunctionDate;
    }

    public String getEventCodeFormalfunction() {
        return EventCodeFormalfunction;
    }

    public void setEventCodeFormalfunction(String eventCodeFormalfunction) {
        EventCodeFormalfunction = eventCodeFormalfunction;
    }

    public String getSignatureDate() {
        return SignatureDate;
    }

    public void setSignatureDate(String signatureDate) {
        SignatureDate = signatureDate;
    }

    public String getSignatureTime() {
        return SignatureTime;
    }

    public void setSignatureTime(String signatureTime) {
        SignatureTime = signatureTime;
    }
}
