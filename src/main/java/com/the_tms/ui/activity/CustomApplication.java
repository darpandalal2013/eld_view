package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.os.Messenger;
import androidx.multidex.MultiDex;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.firebase.jobdispatcher.Constraint;
import com.firebase.jobdispatcher.Driver;
import com.firebase.jobdispatcher.FirebaseJobDispatcher;
import com.firebase.jobdispatcher.GooglePlayDriver;
import com.firebase.jobdispatcher.Job;
import com.firebase.jobdispatcher.Lifetime;
import com.firebase.jobdispatcher.Trigger;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.the_tms.models.BulkUploadRequestModel.Record;
import com.the_tms.models.BulkUploadRequestModel.UploadRecordModel;
import com.the_tms.models.RecordTableModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDataModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDbModel;
import com.the_tms.service.UploadService;
import com.the_tms.service.UploadService2;
import com.the_tms.service.UploadServiceWorkManager;
import com.the_tms.utils.AppLog;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.NetworkInfoClass;
import com.the_tms.utils.SaveSharedPreference;

import org.json.JSONObject;

import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import okhttp3.OkHttpClient;
import okhttp3.RequestBody;

import static com.the_tms.ui.activity.BluetoothDeviceListActivity.bluetoothConnected;
import static com.the_tms.ui.activity.DriverStatusActivity.SPN;
import static com.the_tms.ui.activity.DriverStatusActivity.city;
import static com.the_tms.ui.activity.DriverStatusActivity.driver_status_changed;
import static com.the_tms.ui.activity.DriverStatusActivity.end_trip;
import static com.the_tms.ui.activity.DriverStatusActivity.fuel_type;
import static com.the_tms.ui.activity.DriverStatusActivity.getCurrentStatus;
import static com.the_tms.ui.activity.DriverStatusActivity.getEngine_speed;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_distance_travelled;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_engine_hrs;
import static com.the_tms.ui.activity.DriverStatusActivity.hoursOfDriving;
import static com.the_tms.ui.activity.DriverStatusActivity.hoursOfNotDriving;
import static com.the_tms.ui.activity.DriverStatusActivity.miles_today;
import static com.the_tms.ui.activity.DriverStatusActivity.start_trip;
import static com.the_tms.ui.activity.DriverStatusActivity.state;
import static com.the_tms.ui.activity.DriverStatusActivity.trailer_unit_no;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_miles;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_status_changed;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_status_value;
import static com.the_tms.ui.base.BaseActivity.GetCurrentTimeStringFormatForDBDriverStatusActivity;
import static com.the_tms.ui.activity.DriverStatusActivity.bluetoothConnectedStatus;
import static com.the_tms.ui.base.BaseActivity.driverTimeZone;
import static com.the_tms.ui.base.BaseActivity.hosErrorId;
import static com.the_tms.ui.base.BaseActivity.loginFlag;
import static com.the_tms.ui.base.BaseActivity.number_of_indentified_record;
import static com.the_tms.ui.base.BaseActivity.versionName;
import static com.the_tms.utils.TMSConstant.BulkUploadAPI;

/**
 * Created by Amlan on 4/26/2017.
 */

public class CustomApplication extends Application
{
    private static final String TAG = "CustomApplication";
    public static CustomApplication customApplication;
    public static HashMap statusMap = new HashMap();
    public static boolean internetAlive = false;
    DBLogs db;
    NetworkInfoClass nic;
    public static boolean checkInternetFlag = false;
    List<RecordTableModel> recordList = null;
    private int bluetoothConnectionCounter=0;
    private static final int REMINDER_INTERVAL_SECONDS = 160;
    private static final int SYNC_FLEXTIME_SECONDS =20 ;
    public static CustomApplication getInstance() {
        return customApplication;
    }
    public static double enteredOdometerValue=0;
    public static double enteredEngineHours=0;
    //public static int logoutCounter = 0;
    public static String offlineDateTime;
    Intent gpsIntent;
    List<UnidentifiedDbModel> unidentifiedDbModelList = null;
    public double getSpeedByGps() {
        return speedByGps;
    }
    public static int numberOfSatellite=0;
    public void setSpeedByGps(double speedByGps) {
        this.speedByGps = speedByGps;
    }

    public double speedByGps =0.0;

    public double latitude;
    public double getLatitude()
    {
        return latitude;
    }
    public void setLatitude(double latitude)
    {
        this.latitude = latitude;
    }

    public double logitude;
    public double getLogitude()
    {
        return logitude;
    }
    public void setLogitude(double logitude)
    {
        this.logitude = logitude;
    }

    /** Also supply a global standard file name for everyone to use */
    public static final String DATA_FILE_NAME = "saved_data";
    public static int selectedDeviceType=0;
    public static  String[] trailerID=null;
    public static  String[] trailerNames=null;
    String req = null;
    String request=null;
    public static boolean showVinDiloueFlag=false;
    public static Hashtable<String ,String> truckAndVinTable=new Hashtable<>();

    Intent requestIntent;
    OkHttpClient client = new OkHttpClient();

    //  public static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private RequestBody body1 = null;
    public static final String BulkUploadURL = BulkUploadAPI;
    private Gson gson = new Gson();
    private JSONObject json;
    private String respString="";
    private String msg;

    public static boolean isActivityVisible() {
        return activityVisible;
    }

    public static void activityResumed()
    {
        activityVisible = true;
        System.out.println("activityResumed --> ");
    }

    public static void activityPaused()
    {
        activityVisible = false;
        System.out.println("activityPaused --> ");
    }

    private static boolean activityVisible;



    @Override
    public void onCreate()
    {
        super.onCreate();
        customApplication = this;

        MultiDex.install(this);
        db = new DBLogs(getApplicationContext());
        statusMap.put("1", "Off Duty");
        statusMap.put("2", "On Duty Driving");
        statusMap.put("3", "On duty Not Driving");
        statusMap.put("4", "Sleep Berth");
        statusMap.put("5", "Break");
        nic = new NetworkInfoClass(this);



        try {
            ScheduledExecutorService scheduler = Executors
                    .newSingleThreadScheduledExecutor();
            scheduler.scheduleAtFixedRate(new Runnable() {
                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    checkInternetFlag = nic.isNetworkAvailable();
//                    if (!BluetoothDeviceListActivity.bluetoothConnected)
//                    {
//                        if (bluetoothConnectionCounter == 0)
//                        {
//                            //ShowDialogue();
//                            //banner.setVisibility(View.VISIBLE);
//                            //showCustomToast("Bluetooth Connection lost");
//                            //ShowBluetoothDisconnectionDialogue();
//                            //ViewBluetoothConnectionDialog dialog = new ViewBluetoothConnectionDialog();
//                            //dialog.showDialog(DriverStatusActivity.this,"Bluetooth Connection lost" );
//                            //ViewBluetoothConnectionDialog("Bluetooth Connection lost");
//                            //bannerButton.setText("Disconnected");
//                            //bannerButton.setTextColor(Color.RED);
//                            //bannerButton.setVisibility(View.VISIBLE);
//
//                            BaseActivity.CallSnackBar();
//
//                            bluetoothConnectionCounter++;
//                        }
//
//                    }
//                    else
//                    {
//                        bluetoothConnectionCounter = 0;
//                    }
                    // checkInternetFlag=NetworkInfoClass.isOnline();
                   // System.out.println("bh Check Internet flag ==" + checkInternetFlag);

                }
            }, 0, 5, TimeUnit.SECONDS);

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();

        }

        //callJobSchedular();
        callWorkManager();
        updateTimeAfter15min();

        AddUnidentifiedToBulk();

//        Intent i = new Intent(this, GpsService.class);
//        startService(i);
    }

    public void updateTimeAfter15min()
    {

        try
        {
            AppLog.d(TAG, "Service started to upload data");
            ScheduledExecutorService scheduler = Executors
                    .newSingleThreadScheduledExecutor();
            scheduler.scheduleAtFixedRate(new Runnable()
            {
                @Override
                public void run()
                {
                    offlineDateTime = GetCurrentTimeStringFormatForDBDriverStatusActivity();

                    if (CustomApplication.checkInternetFlag == true) {

                        request = BulkUpload();
                        System.out.println("bh77  inside uploadData request== " + request);
                        StartUploadService(request);
                    }
                }
            }, 0, 15, TimeUnit.MINUTES);

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            AppLog.d("TMS App", " Exception in uploadData() " + e);
        }


    }
    private void StartUploadService(String req)
    {
        //add entry to menifest
        if (req != null) {
            AppLog.d(TAG, "Service StartUploadService to upload data");
            Intent serviceIntent = new Intent(this, UploadService.class);
            serviceIntent.putExtra("myrequest", req);
            Messenger messenger = new Messenger(handler3);
            serviceIntent.putExtra("MESSENGER", messenger);
            startService(serviceIntent);
        } else {

            AppLog.d(TAG, "No data found");
        }


    }

    public void callWorkManager()
    {
        /*final WorkManager mWorkManager = WorkManager.getInstance();
        final OneTimeWorkRequest mRequest = new OneTimeWorkRequest.Builder(UploadServiceWorkManager.class).build();
        mWorkManager.enqueue(mRequest);*/

        PeriodicWorkRequest.Builder periodicWorkRequest =
                new PeriodicWorkRequest.Builder(UploadServiceWorkManager.class, 15, TimeUnit.MINUTES);
        PeriodicWorkRequest request = periodicWorkRequest.build();
        WorkManager.getInstance().enqueueUniquePeriodicWork("BulkUploadLogs", ExistingPeriodicWorkPolicy.KEEP , request);

    }

    public void callJobSchedular(){
        Driver driver = new GooglePlayDriver(this);
        FirebaseJobDispatcher firebaseJobDispatcher = new FirebaseJobDispatcher(driver);
        Job constraintReminderJob = firebaseJobDispatcher.newJobBuilder()
                .setService(UploadService2.class)
                .setTag("Upload job")
                .setLifetime(Lifetime.FOREVER)
                .setRecurring(true)
                .setConstraints(Constraint.ON_ANY_NETWORK)
                .setTrigger(Trigger.executionWindow(
                        REMINDER_INTERVAL_SECONDS,
                        REMINDER_INTERVAL_SECONDS + SYNC_FLEXTIME_SECONDS
                ))
                .setReplaceCurrent(true)
                .build();

        firebaseJobDispatcher.schedule(constraintReminderJob);
    }

    public void AddUnidentifiedToBulk()
    {
        try
        {
            AppLog.d(TAG, "Service started to upload data");
            ScheduledExecutorService scheduler = Executors
                    .newSingleThreadScheduledExecutor();
            scheduler.scheduleAtFixedRate(new Runnable() {
                @Override
                public void run() {
                    // TODO Auto-generated method stub
                    if(number_of_indentified_record==0) {
                        AddUnidentifiedToBulkTable(getApplicationContext());
                    }
                }
            }, 0, 7, TimeUnit.HOURS);

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            AppLog.d("TMS App", " Exception in uploadData() " + e);
        }
    }

    public String BulkUpload()
    {
        Gson gson = new Gson();
        recordList = db.getAllrecordsToUpload();
        System.out.println("bh77  in customApp bulkupload recordList"+recordList.toString());
        UploadRecordModel uploadRecordModel = new UploadRecordModel();
        List<Record> recordlistToUpload =new ArrayList<>();
        if (!recordList.isEmpty()) {
            for (int i = 0; i < recordList.size(); i++) {
                RecordTableModel rdm2 = recordList.get(i);
                // Gson gson2 = new Gson();
                Type type = new TypeToken<Record>() {}.getType();
                Record upm2 = gson.fromJson(rdm2.getRecord_obj(), type);
                recordlistToUpload.add(upm2);
            }
            uploadRecordModel.setRecords(recordlistToUpload);
            System.out.println("bh77  Upload JSON == " + uploadRecordModel.toString());
            req = gson.toJson(uploadRecordModel);
            System.out.println("bh77  Upload JSON request == " + req);
            // call service is request is not null

        }
        return req;

    }

    public static void setlength(int length)
    {
       trailerID=new String[length];
        trailerNames=new String[length];
    }

    private final Handler handler3 = new Handler()
    {
        public void handleMessage(Message msg)
        {
            int result = msg.arg1;
            System.out.println("bh7 Result is -" + result);
            String responce1 = (String) msg.obj;
            AppLog.d(TAG, "response ==" + responce1);
            System.out.println("bh7 Result is -" + responce1);
            //parse resposne here and delete database entries
            if(result== Activity.RESULT_OK) {
                try {
                    System.out.println("bh7 Result recordList ==" + recordList.size());
                    System.out.println("bh7 Result recordList ==" + recordList.toString());

                    if (!recordList.isEmpty()) {

                        for (int i = 0; i < recordList.size(); i++) {
                            System.out.println("bh7 for loop start ==");
                            RecordTableModel rdm2 = recordList.get(i);
                            System.out.println("bh7 for loop rdm2 ==" + rdm2.toString());
                            db.deleteBulkRecord(rdm2.getRecord_id());
                            System.out.println("bh7 for loop recordList ==" + rdm2.getRecord_id());
                        }

                    }
                    recordList.clear();
                    req=null;
                    request=null;

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


        }
    };


    public String generateTripIdforUNlogs(){


        SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmssSS");
        df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));

        Date today = Calendar.getInstance().getTime();
        String reportDate = df.format(today);

// Print what date is today!
        System.out.println("Report Date: " + reportDate);
       return reportDate +"|"+ reportDate;

    }

    public  void uploadAllUnlogsToserver(Context context){

            Gson gson = new Gson();
            unidentifiedDbModelList=db.getAllUnidentifiedrecordsToUpload();
            if (!unidentifiedDbModelList.isEmpty()) {

                for (int i = 0; i <unidentifiedDbModelList.size() ; i++) {
                    UnidentifiedDbModel udbm=unidentifiedDbModelList.get(i);
                    // new code change below :
                    Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                    String u_tripid = generateTripIdforUNlogs();
                    UnidentifiedDataModel uDataModel = gson.fromJson(udbm.getU_record_obj(), type);
                    prepareBulkRequestForUnidentifiedLogsForStartDate(getApplicationContext(),uDataModel,u_tripid);
                    prepareBulkRequestForUnidentifiedLogsForEndDate(getApplicationContext(),uDataModel,u_tripid);
                    db.deleteUnidentifiedRecord(udbm.getU_record_id());
                }

            }else{
                System.out.println("unidetified table is empty ");
            }





    }

    public void AddUnidentifiedToBulkTable(Context context){
        Gson gson = new Gson();
        unidentifiedDbModelList=db.getcompleted10daysOlderRecordsFromUndenfiedLogs(context);
        if (!unidentifiedDbModelList.isEmpty()) {

            for (int i = 0; i <unidentifiedDbModelList.size() ; i++) {
                UnidentifiedDbModel udbm=unidentifiedDbModelList.get(i);

                // new code change below :
                Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                String u_tripid =  generateTripIdforUNlogs();;
                UnidentifiedDataModel uDataModel = gson.fromJson(udbm.getU_record_obj(), type);
                prepareBulkRequestForUnidentifiedLogsForStartDate(getApplicationContext(),uDataModel,u_tripid);
                prepareBulkRequestForUnidentifiedLogsForEndDate(getApplicationContext(),uDataModel,u_tripid);
                db.deleteUnidentifiedRecord(udbm.getU_record_id());



            }

        }else{
            System.out.println("unidetified table is empty ");
        }
    }

    public void addUnidentifiedRecordToBulk(int objId){
        Gson gson = new Gson();
        if (objId !=0) {

            UnidentifiedDbModel udbm=  db.getSpecificUnidentifiedRecord(objId);
            Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
            String u_tripid =  generateTripIdforUNlogs();;
            UnidentifiedDataModel uDataModel = gson.fromJson(udbm.getU_record_obj(), type);
            prepareBulkRequestForUnidentifiedLogsForStartDate(getApplicationContext(),uDataModel,u_tripid);
            prepareBulkRequestForUnidentifiedLogsForEndDate(getApplicationContext(),uDataModel,u_tripid);
            db.deleteUnidentifiedRecord(udbm.getU_record_id());
            // String u_tripid =  SaveSharedPreference.getCompanyID(context)+SaveSharedPreference.getDriverID(context)+df.format(resultdate)+ TMSConstant.TRIP_CONSTANT;

        }else{
            System.out.println("unidetified table is empty ");
        }
    }

    public   void prepareBulkRequestForUnidentifiedLogsForStartDate(Context context,UnidentifiedDataModel uDataModel,String fixedtripid) {

        // latlon
        //odo
        //start trip
        //endtrip
        //date
        // time
        //tripid generated
        //previous and currentmiles
        String lattitude=uDataModel.getU_lattmin();
        String longitude=uDataModel.getU_lonnmin();
        String odometer=uDataModel.getU_odometer();
        String DateFromdevice=uDataModel.getU_start_date_time();
        String d_u_date="";
        String d_u_time="";
        if(DateFromdevice!=null) {
            String datearray[] = DateFromdevice.split(Pattern.quote(" "));
             d_u_date = datearray[0];
            String timearr[] = datearray[1].split(Pattern.quote(":"));
             d_u_time = timearr[0] + ":" + timearr[1];
        }else{
            d_u_date="0000-0-0";
                    d_u_time="00:00";
        }
        String fixtripid=fixedtripid;
        //String u_engineHours=uDataModel.ge
        String engineSpeed=uDataModel.getU_enginespeed();
        String roadSpeed=uDataModel.getU_road_speed();
        String dr=uDataModel.getU_driver_id();
        String enginHours="";
        enginHours=uDataModel.getU_engineHours();

        String driverIdString="";
        if(!dr.equals("")) {
            try {
                int drid = Integer.parseInt(dr);
                byte[] did = {(byte) drid};
                driverIdString = new String(did, "UTF-8");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        //odometrer=
        if (fixtripid == null || fixtripid.isEmpty()) {
            fixtripid = "0";
        }

        //hoursOfDrivenTime = DriverStatusActivity.txtDriving.getText().toString();
        //hoursOfNotDrivenTime = DriverStatusActivity.txtDriverShift.getText().toString();
        //weeklyDrivenHours = DriverStatusActivity.txtCycleStatus.getText().toString();

        String company_id = SaveSharedPreference.getCompanyID(context);
        if (company_id == null || company_id.isEmpty()) {
            company_id = "0";
        }

        String truck_id = SaveSharedPreference.getTractorID(context);
        if (truck_id == null || truck_id.isEmpty()) {
            truck_id = "0";
        }

        String trailer_id = SaveSharedPreference.getSelectedTrailer(context);
        if (trailer_id == null || trailer_id.isEmpty()) {
            trailer_id = "0";
        }

        String co_driver_id = SaveSharedPreference.getCoDriverId(context);
        if (co_driver_id == null || co_driver_id.isEmpty()) {
            co_driver_id = "0";
        }

        if (trailer_unit_no == null || trailer_unit_no.isEmpty()) {
            trailer_unit_no = "0";
        }

        if (fuel_type == null || fuel_type.isEmpty()) {
            fuel_type = "0";
        }

        // String driver_id = SaveSharedPreference.getDriverID(context);
        String driver_id = uDataModel.getU_driver_id();
        if (driver_id == null || driver_id.isEmpty()) {
            driver_id = "0";
        }

        String driver_no = SaveSharedPreference.getDriverNo(context);
        if (driver_no == null || driver_no.isEmpty()) {
            driver_no = "0";
        }

        String driver_name = SaveSharedPreference.getDriverName(context);
        if (driver_name == null || driver_name.isEmpty()) {
            driver_name = "0";
        }

        String timezone_id = SaveSharedPreference.getTimeZobeID(context);
        if (timezone_id == null || timezone_id.isEmpty()) {
            timezone_id = "0";
        }

        if (getTotal_distance_travelled == null || getTotal_distance_travelled.isEmpty()) {
            getTotal_distance_travelled = "0";
        }

        if (start_trip == null || start_trip.isEmpty()) {
            start_trip = "0";
        }

        if (end_trip == null || end_trip.isEmpty()) {
            end_trip = "0";
        }

        if (getCurrentStatus == null || getCurrentStatus.isEmpty()) {
            getCurrentStatus = "1";
        }

        if (driver_status_changed == null || driver_status_changed.isEmpty()) {
            driver_status_changed = "0";
        }

        if (trip_status_value == null || trip_status_value.isEmpty()) {
            trip_status_value = "0";
        }

        if (trip_status_changed == null || trip_status_changed.isEmpty()) {
            trip_status_changed = "0";
        }

        if (getTotal_engine_hrs == null || getTotal_engine_hrs.isEmpty()) {
            getTotal_engine_hrs = "0";
        }

        if (getEngine_speed == null || getEngine_speed.isEmpty() ) {
            getEngine_speed = "0";
        }

        if (city == null || city.isEmpty() || city.equals("-")) {
            city = "-";
        }

        if (state == null || state.isEmpty() || state.equals("-")) {
            state = "-";
        }


        if (hosErrorId == null || hosErrorId.isEmpty()) {
            hosErrorId = "0";
        }

        if (loginFlag == 2)
        {
            bluetoothConnectedStatus = "4";
        }

        if (bluetoothConnected)
        {
            bluetoothConnectedStatus = "0";
        }
        DriverStatusActivity.hoursOfDrivingInHours = hoursOfDriving / 60;
        DriverStatusActivity.hoursOfDrivingInMinutes = hoursOfDriving % 60;
        DriverStatusActivity.hoursOfNotDrivingInHours = hoursOfNotDriving / 60;
        DriverStatusActivity.hoursOfNotDrivingInMinutes = hoursOfNotDriving % 60;

        //for -negative time makes it zero
        if (DriverStatusActivity.hoursOfDrivingInHours < 0) {
            DriverStatusActivity.hoursOfDrivingInHours = 0;
        }
        if (DriverStatusActivity.hoursOfDrivingInMinutes < 0) {
            DriverStatusActivity.hoursOfDrivingInMinutes = 0;
        }
        if (DriverStatusActivity.hoursOfNotDrivingInHours < 0) {
            DriverStatusActivity.hoursOfNotDrivingInHours = 0;
        }
        if (DriverStatusActivity.hoursOfNotDrivingInMinutes < 0) {
            DriverStatusActivity.hoursOfNotDrivingInMinutes = 0;
        }


        //curretMileFixedVar = currentmiles;
        //SaveSharedPreference.SavecurretMileFixedVariable(context, curretMileFixedVar);

        Record upm = new Record();
        upm.setTripId(fixtripid);
        upm.setCompanyId(company_id);
        upm.setTruckId(truck_id);
        upm.setTruckUnitNo(SaveSharedPreference.getTruckUnitNo(this));
        upm.setTrailer_id(trailer_id);
        upm.setTrailer_unit_no(trailer_unit_no);
        upm.setFuel_type(fuel_type);
        upm.setDriverId(driver_id);
        upm.setDriverNo(driver_no);
        upm.setDriverName(driver_name);
        upm.setHos_errors_id(hosErrorId);
        upm.setTimezoneId(timezone_id);
        upm.setCo_driver_id(co_driver_id);
        upm.setTime(d_u_date + " " + d_u_time + ":00");
        upm.setLatitude("" + lattitude);
        upm.setLongitude("" + longitude);
        upm.setOdometerReading(odometer);
        upm.setDistance("-");
        upm.setTripMiles(String.format("%.2f", trip_miles));
        upm.setMilesToday(String.format("%.2f", miles_today));
        upm.setCity(city);
        upm.setState(state);
        upm.setStartTrip("0");
        upm.setEndTrip("0");
        upm.setDriverStatus("2");
        upm.setDriver_status_changed(driver_status_changed);
        upm.setTripStatus(trip_status_value);
        upm.setTrip_status_changed(trip_status_changed);
        upm.setMalfunction_diagnostics_code_id(SPN);
        upm.setStartTimeHr("17.21");//started trip
        upm.setUnidentified_record("1");
        upm.setEld_malfunction("0");
        upm.setExemptDriverStatus("0");// by default zero if any malfunction in eld it will be 1
        upm.setEngineHrs(""+enginHours);
        upm.setSpeed(roadSpeed);
        upm.setHos_d("00");
        upm.setHos_nd("00");
        upm.setHos_remaining("0");
        upm.setPrev_distance(""+uDataModel.getU_previousMiles()+","+uDataModel.getU_currentMiles());
        upm.setHos_w("00");
        upm.setEld_device_number(SaveSharedPreference.getEldID(context));
        upm.setMobile_device_name("Android");
        upm.setMobile_device_version(""+versionName);
        upm.setBt_connected(""+bluetoothConnectedStatus);
// .add("prev_distance[]", ""+String.valueOf(previousMiles)+","+String.valueOf(currentmiles))

        // add to BD js

        Gson gson = new Gson();
        String recoredJson = gson.toJson(upm);

        long yourmilliseconds = System.currentTimeMillis();
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date resultdate = new Date(yourmilliseconds);
        String recordtime = dateFormat.format(resultdate);
        RecordTableModel rdm = new RecordTableModel();
        rdm.setTime(recordtime);
        rdm.setRecord_obj(recoredJson);
        db.addUploadModel(rdm);

        // retrive all record from db


    }

    public   void prepareBulkRequestForUnidentifiedLogsForEndDate(Context context,UnidentifiedDataModel uDataModel,String fixedtripid) {

        // latlon
        //odo
        //start trip
        //endtrip
        //date
        // time
        //tripid generated
        //previous and currentmiles
        //old code
//        String lattitude=uDataModel.getU_lattmin();
//        String longitude=uDataModel.getU_lonnmin();
//        String odometer=uDataModel.getU_odometer();
//        String d_u_date=uDataModel.getU_year()+"-"+uDataModel.getU_month()+"-"+uDataModel.getU_day();
//        String d_u_time=uDataModel.getU_hour()+":"+uDataModel.getU_min();
//        String fixtripid=fixedtripid;
        //String u_engineHours=uDataModel.ge

        String lattitude=uDataModel.getU_end_lattmin();
        String longitude=uDataModel.getU_end_lonnmin();
        String odometer=uDataModel.getU_end_ododmeter();
        String DateFromdevice=uDataModel.getU_end_date_time();
        String d_u_date="";
        String d_u_time="";
        if(DateFromdevice != null) {
            String datearray[] = DateFromdevice.split(Pattern.quote(" "));
             d_u_date = datearray[0];
            String timearr[] = datearray[1].split(Pattern.quote(":"));
             d_u_time = timearr[0] + ":" + timearr[1];

        }else{
            d_u_date="0000-0-0";
            d_u_time="00:00";
        }
        String fixtripid=fixedtripid;


        String engineSpeed=uDataModel.getU_enginespeed();
        String roadSpeed=uDataModel.getU_road_speed();
        String dr=uDataModel.getU_driver_id();
        String enginHours="";
        enginHours=uDataModel.getU_engineHours();

        String driverIdString="";
        if(!dr.equals("")) {
            try {
                int drid = Integer.parseInt(dr);
                byte[] did = {(byte) drid};
                driverIdString = new String(did, "UTF-8");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        //odometrer=
        if (fixtripid == null || fixtripid.isEmpty()) {
            fixtripid = "0";
        }

        //hoursOfDrivenTime = DriverStatusActivity.txtDriving.getText().toString();
        //hoursOfNotDrivenTime = DriverStatusActivity.txtDriverShift.getText().toString();
        //weeklyDrivenHours = DriverStatusActivity.txtCycleStatus.getText().toString();

        String company_id = SaveSharedPreference.getCompanyID(context);
        if (company_id == null || company_id.isEmpty()) {
            company_id = "0";
        }

        String truck_id = SaveSharedPreference.getTractorID(context);
        if (truck_id == null || truck_id.isEmpty()) {
            truck_id = "0";
        }

        String trailer_id = SaveSharedPreference.getSelectedTrailer(context);
        if (trailer_id == null || trailer_id.isEmpty()) {
            trailer_id = "0";
        }

        String co_driver_id = SaveSharedPreference.getCoDriverId(context);
        if (co_driver_id == null || co_driver_id.isEmpty()) {
            co_driver_id = "0";
        }

        if (trailer_unit_no == null || trailer_unit_no.isEmpty()) {
            trailer_unit_no = "0";
        }

        if (fuel_type == null || fuel_type.isEmpty()) {
            fuel_type = "0";
        }

        // String driver_id = SaveSharedPreference.getDriverID(context);
        String driver_id = uDataModel.getU_driver_id();
        if (driver_id == null || driver_id.isEmpty()) {
            driver_id = "0";
        }

        String driver_no = SaveSharedPreference.getDriverNo(context);
        if (driver_no == null || driver_no.isEmpty()) {
            driver_no = "0";
        }

        String driver_name = SaveSharedPreference.getDriverName(context);
        if (driver_name == null || driver_name.isEmpty()) {
            driver_name = "0";
        }

        String timezone_id = SaveSharedPreference.getTimeZobeID(context);
        if (timezone_id == null || timezone_id.isEmpty()) {
            timezone_id = "0";
        }

        if (getTotal_distance_travelled == null || getTotal_distance_travelled.isEmpty()) {
            getTotal_distance_travelled = "0";
        }

        if (start_trip == null || start_trip.isEmpty()) {
            start_trip = "0";
        }

        if (end_trip == null || end_trip.isEmpty()) {
            end_trip = "0";
        }

        if (getCurrentStatus == null || getCurrentStatus.isEmpty()) {
            getCurrentStatus = "1";
        }

        if (driver_status_changed == null || driver_status_changed.isEmpty()) {
            driver_status_changed = "0";
        }

        if (trip_status_value == null || trip_status_value.isEmpty()) {
            trip_status_value = "0";
        }

        if (trip_status_changed == null || trip_status_changed.isEmpty()) {
            trip_status_changed = "0";
        }

        if (getTotal_engine_hrs == null || getTotal_engine_hrs.isEmpty()) {
            getTotal_engine_hrs = "0";
        }

        if (getEngine_speed == null || getEngine_speed.isEmpty() ) {
            getEngine_speed = "0";
        }

        if (city == null || city.isEmpty() || city.equals("-")) {
            city = "-";
        }

        if (state == null || state.isEmpty() || state.equals("-")) {
            state = "-";
        }


        if (hosErrorId == null || hosErrorId.isEmpty()) {
            hosErrorId = "0";
        }

        if (loginFlag == 2)
        {
            bluetoothConnectedStatus = "4";
        }

        if (bluetoothConnected)
        {
            bluetoothConnectedStatus = "0";
        }
        DriverStatusActivity.hoursOfDrivingInHours = hoursOfDriving / 60;
        DriverStatusActivity.hoursOfDrivingInMinutes = hoursOfDriving % 60;
        DriverStatusActivity.hoursOfNotDrivingInHours = hoursOfNotDriving / 60;
        DriverStatusActivity.hoursOfNotDrivingInMinutes = hoursOfNotDriving % 60;

        //for -negative time makes it zero
        if (DriverStatusActivity.hoursOfDrivingInHours < 0) {
            DriverStatusActivity.hoursOfDrivingInHours = 0;
        }
        if (DriverStatusActivity.hoursOfDrivingInMinutes < 0) {
            DriverStatusActivity.hoursOfDrivingInMinutes = 0;
        }
        if (DriverStatusActivity.hoursOfNotDrivingInHours < 0) {
            DriverStatusActivity.hoursOfNotDrivingInHours = 0;
        }
        if (DriverStatusActivity.hoursOfNotDrivingInMinutes < 0) {
            DriverStatusActivity.hoursOfNotDrivingInMinutes = 0;
        }


        //curretMileFixedVar = currentmiles;
        //SaveSharedPreference.SavecurretMileFixedVariable(context, curretMileFixedVar);

        Record upm = new Record();
        upm.setTripId(fixtripid);
        upm.setCompanyId(company_id);
        upm.setTruckId(truck_id);
        upm.setTruckUnitNo(SaveSharedPreference.getTruckUnitNo(this));
        upm.setTrailer_id(trailer_id);
        upm.setTrailer_unit_no(trailer_unit_no);
        upm.setFuel_type(fuel_type);
        upm.setDriverId(driver_id);
        upm.setDriverNo(driver_no);
        upm.setDriverName(driver_name);
        upm.setHos_errors_id(hosErrorId);
        upm.setTimezoneId(timezone_id);
        upm.setCo_driver_id(co_driver_id);
        upm.setTime(d_u_date + " " + d_u_time + ":00");
        upm.setLatitude("" + lattitude);
        upm.setLongitude("" + longitude);
        upm.setOdometerReading(odometer);
        upm.setDistance("-");
        upm.setTripMiles(String.format("%.2f", trip_miles));
        upm.setMilesToday(String.format("%.2f", miles_today));
        upm.setCity(city);
        upm.setState(state);
        upm.setStartTrip("0");
        upm.setEndTrip("0");
        upm.setDriverStatus("2");
        upm.setDriver_status_changed(driver_status_changed);
        upm.setTripStatus(trip_status_value);
        upm.setTrip_status_changed(trip_status_changed);
        upm.setMalfunction_diagnostics_code_id(SPN);
        upm.setStartTimeHr("17.21");//started trip
        upm.setUnidentified_record("1");
        upm.setEld_malfunction("0");
        upm.setExemptDriverStatus("0");// by default zero if any malfunction in eld it will be 1
        upm.setEngineHrs(""+enginHours);
        upm.setSpeed(roadSpeed);
        upm.setHos_d("00");
        upm.setHos_nd("00");
        upm.setHos_remaining("0");
        upm.setPrev_distance(""+uDataModel.getU_previousMiles()+","+uDataModel.getU_currentMiles());
        upm.setHos_w("00");
        upm.setEld_device_number(SaveSharedPreference.getEldID(context));
        upm.setMobile_device_name("Android");
        upm.setMobile_device_version(""+versionName);
        upm.setBt_connected(""+bluetoothConnectedStatus);
// .add("prev_distance[]", ""+String.valueOf(previousMiles)+","+String.valueOf(currentmiles))

        // add to BD js

        Gson gson = new Gson();
        String recoredJson = gson.toJson(upm);

        long yourmilliseconds = System.currentTimeMillis();
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date resultdate = new Date(yourmilliseconds);
        String recordtime = dateFormat.format(resultdate);
        RecordTableModel rdm = new RecordTableModel();
        rdm.setTime(recordtime);
        rdm.setRecord_obj(recoredJson);
        db.addUploadModel(rdm);

        // retrive all record from db


    }

//    @Override
//    public SQLiteOpenHelper getDataBase()
//    {
//        return new DBLogs(getApplicationContext());
//    }


//    public void TakeBackupOfDatabaseFile(){
//        final String inFileName = "/data/data/<your.app.package>/databases/foo.db";
//
//        File dbFile = new File(inFileName);
//        FileInputStream fis = new FileInputStream(dbFile);
//
//        String outFileName = Environment.getExternalStorageDirectory()+"/database_copy.db";
//
//        // Open the empty db as the output stream
//        OutputStream output = new FileOutputStream(outFileName);
//
//        // Transfer bytes from the inputfile to the outputfile
//        byte[] buffer = new byte[1024];
//        int length;
//        while ((length = fis.read(buffer))>0){
//            output.write(buffer, 0, length);
//        }
//
//        // Close the streams
//        output.flush();
//        output.close();
//        fis.close();
//    }

    /*public void DeleteOldRecords()
    {
        final Cursor cursor = db.getRecordToUpdatePerMinute();
        if( cursor != null && cursor.moveToFirst() )
        {
            String week_count = cursor.getString(cursor.getColumnIndex("week_count"));
            cursor.close();
            db.deleteOldRecords(Integer.valueOf(week_count));
        }

    }*/
}