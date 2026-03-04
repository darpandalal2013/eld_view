package com.the_tms.utils;

import android.app.Activity;
import android.app.Dialog;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;

import com.the_tms.ui.activity.CustomApplication;
import com.the_tms.ui.activity.DriverStatusActivity;
import com.tms.R;

import java.util.HashMap;
import java.util.Hashtable;

import static com.the_tms.ui.activity.DriverStatusActivity.endTripValueInFloat;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_engine_hrs;
import static com.the_tms.ui.activity.DriverStatusActivity.odometerFinalReading;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_miles;
import static com.the_tms.ui.base.BaseActivity.miConst;

/**
 * Created by Creative Mantra
 */

public class TMSConstant {



    public static final String INTENT_VIEW_PAGER_TYPE = "view_pager_type";
    public static final String FMCSA_SERVER_EMAIL_ID = "darpan@t-tms.com";
    public static final String FMCSA_SERVER_EMAIL_ID_New = "amlan.mohapatra444@gmail.com";

    public static final String STATUS = "view_pager_type";


    public static final String THIRTY_MIN_BREAK = "30 Minute Break";
    public static final String THIRTY_FOUR_HOUR_BREAK = "34 HR Restart";
    public static final String OFF_SLEEP_BERTH_TIME = "Off Duty Time";
    public static final String TRIP_CONSTANT = "|FIRSTTRIP";

    public interface NOTIFICATION_ID {
        public static int FOREGROUND_SERVICE = 101;
    }
    public interface ACTION {
        public static String MAIN_ACTION = "com.tms.foregroundservice.action.main";
        public static String STARTFOREGROUND_ACTION = "com.tms.foregroundservice.action.startforeground";
        public static String STOPFOREGROUND_ACTION = "com.tms.foregroundservice.action.stopforeground";
    }

    public interface TimeSlots
    {
        long EightHoursToMillis = 28920000;
        long TenHoursToMillis = 36120000;
    }

    public interface DriversStatus{
        public static final String DRIVING = "Driving";
        public static final String ON_DUTY = "On Duty";
        public static final String SLEEPER_BIRTH = "Sleep Berth";
        public static final String YARD_MOVES = "Yards Moved";
        public static final String PERSONAL_CONVENCE = "Personal Conveyance";
        public static final String OFF_DUTY = "Off Duty";
        public static final String HR34_RESTART = "34 HR Restart";
        public static final String LOADING = "Loading";
        public static final String UNLOADING = "Unloading";
        public static final String FUELING = "Fueling";
        public static final String PreTripDVIR = "Pre-Trip DVIR";
        public static final String PostTripDVIR = "Post-Trip DVIR";
        public static final String CargoInspection = "Cargo Inspection";
        public static final String RoadSideInspection = "Roadside Inspection";
        public static final String OTHER = "Other";

    }
    public static final int REQUEST_BASE = 100;
    public static final int REQUEST_BT_ENABLE = REQUEST_BASE + 1;

    //public static final String TmsConstantUrl = "http://52.201.78.219/api";
    public static final String TmsConstantUrl = "http://backend.t-tms.com/api";
    public static final String GEO_CODE_REVERSE_API = "https://reverse.geocoder.api.here.com/6.2/reversegeocode.json?app_id=bmydLdqLE3bFlEasv3CA&app_code=Dbl8xqPyQHAXx2AmXBPKhQ&gen=5&prox=";


    public static final String CallErrorUploadingAPI = TMSConstant.TmsConstantUrl+"/trip-log/update-hos-errors?token="; //CheckForEditedStatusByAdminActivity
    public static final String FetchDriverDetailsAPI = TMSConstant.TmsConstantUrl+"/get?token=";//DriverDetailsActivity
    public static final String CheckForEditedStatusFromAdminSideAPI = TMSConstant.TmsConstantUrl+"/edited-driver-status?token=";//DriverDetailsActivity
    public static final String GetTrailerMakeAPI = TMSConstant.TmsConstantUrl+"/make/lists/truck?token=";//DriverDetailsActivity
    public static final String AddNewTruckAPI = TMSConstant.TmsConstantUrl+"/truck/add?token=";//DriverDetailsActivity
    public static final String AddNewTrailerAPI = TMSConstant.TmsConstantUrl+"/trailer/add?token=";//DriverDetailsActivity
    public static final String LoginAPI = TMSConstant.TmsConstantUrl+"/login";//LoginActivity
    public static final String UpdateTripLogAfterAfterEditAPI = TMSConstant.TmsConstantUrl+"/trip-log/update-statuses?token=";//EditStatusPageActivity
    public static final String UploadErrorsIfPresentAPI = TMSConstant.TmsConstantUrl+"/trip-log/update-hos-errors?token=";//EditStatusPageActivity
    public static final String UploadFormAndMannerAPI = TMSConstant.TmsConstantUrl+"/form-manner-error?token=";//FormAndMannerActivity
    public static final String UploadPdfAPI = TMSConstant.TmsConstantUrl+"/email-pdf-log?token=";//PdfViewActivity
    public static final String UploadPdfDocumentAPI = TMSConstant.TmsConstantUrl+"/email-doc?token=";//PdfViewActivity
    public static final String GetActiveTripsAPI = TMSConstant.TmsConstantUrl+"/trip-log/active?token=";//ViewActiveTripsActivity
    public static final String UploadDvirDataAPI = TMSConstant.TmsConstantUrl+"/repair-request?token=";//ViewActiveTripsActivity
    public static final String UploadLogsAPI = TMSConstant.TmsConstantUrl+"/trip-log?token=";//BaseActivity
    public static final String CheckLicenseAPI = TMSConstant.TmsConstantUrl+"/license-check?token=";//BaseActivity
    public static final String BulkUploadAPI = TMSConstant.TmsConstantUrl+"/trip-log/add-bulk?token=";//BaseActivity
    public static final String SignatureAPI = TMSConstant.TmsConstantUrl+"/signature/encoded?token=";//BaseActivity
    public static final String DataBaseAndSharedPrefBackupApi = TMSConstant.TmsConstantUrl+"/driver/device/backup?token=";//BaseActivity
    public static final String UnidentifiedLogsAssignedByAdmin = TMSConstant.TmsConstantUrl+"/unidentified-list?token=";//BaseActivity
    public static final String UntripApproveURL=TMSConstant.TmsConstantUrl+"/unidentified-approve?token=";
    public static final String WebServiceApitoFMCSA=TMSConstant.TmsConstantUrl+"/transfer-eld-data/submit";
    public static final String UploadDocumentsAPI = TMSConstant.TmsConstantUrl+"/driver/document?token=";
    public static final String rejectEditRecordAPI = TMSConstant.TmsConstantUrl+"/trip-log/reject-new-status?token=";//EditStatusPageActivity
    public static final String checkForLatestUpdateAPI = TMSConstant.TmsConstantUrl+"/latest/version";//LoginActivity
    //  public static final String UntripApproveURL="http://52.201.78.219/api/unidentified-approve?token=";
    // public static final String TestEmailUploadCsv = TMSConstant.TmsConstantUrl+"/transfer-eld-data/email/test?token=";

}
