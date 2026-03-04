package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.tms.R;
import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.the_tms.models.CSVdbModel.CSVFormAndMannerDBmodel;
import com.the_tms.models.DummyDataUploadModel;
import com.the_tms.models.LocationInfoModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDataModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDbModel;
import com.the_tms.models.iosixModels.DeviceDataModel;
import com.the_tms.service.OneMinForeGroundService;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.TMSConstant;
import com.the_tms.camera.InvokeCameraDialogue;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.viewmodel.DriverStatusViewModel;
import com.the_tms.utils.SaveSharedPreference;

import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;


import static com.the_tms.ui.activity.BluetoothDeviceListActivity.bluetoothConnected;
import static com.the_tms.ui.activity.CustomApplication.offlineDateTime;
import static com.the_tms.utils.TMSConstant.TimeSlots.EightHoursToMillis;
import static com.the_tms.utils.TMSConstant.TimeSlots.TenHoursToMillis;


public class DriverStatusActivity extends BaseActivity implements BaseView, View.OnClickListener

{
    private static final String TAG = DriverStatusActivity.class.getSimpleName();
    //    private TextView mTxtDriverName, mTxtTruckNumber, mTxtTrailerNumber;
    public static CustomTextView txtLabelCurrentStatus;
    public static CustomTextView txtDriverShift, txtCycleStatus, txtDriving, txtBreakStatus;
    private DriverStatusViewModel mViewModel;
    TextView startShift, stopShift;
    String lastStatus, noOfHours, shiftTotalHours, drivingTotalHours, noOfDaysAssigned;
    int hoursAssigned, shiftHoursAssigned, shiftDrivingHoursAssigned, shiftDrivingHoursAssignedTmp, noOfDaysAssinged;

    public static boolean driverStatusActivityRunningStatus = false;
    public static boolean driverStatusActivityInstanceStatus = false;
    public static DriverStatusActivity driverStatusActivity;
    long onPauseTime, onResumeTime, hoursInMilli, currentTime;
    public String timeValue, dateValue, dateValueDB, currentStatus, startTime, endDate, endTime;
    float selectedTime = 0.0f;
    int personID = 0;
    private DBLogs dbLogs;
    int tableId = 0, tableIdFormAndManner = 0 ;
    String endTimeValueLatestInDbFormat = "";
    int statusTableId = 0;
    long shiftTimeRemaining;
    int totalShiftTime;
    String errorValue = "", getExemptionInCurrentRecord = "";
    DecimalFormat formatter = new DecimalFormat("00.00");
    public static String PreviousTripId ="0";
    Date startingTime = null, endingTime = null;
    long drivingHourDiff, drivingHourDiffHos, totalDrivingHours = 0 ,longestDrivingHours = 0,
            totalOnDutyHours = 0, totalOffDutyHours = 0, totalSleeperBerth = 0,
            getBreakRemainingTime = 0, longestDrivingHoursForBreak = 0, drivingHourDiffBreak = 0;

    public static long longestSleeperBerthHour = 0, breakHours = 0, longestOffDutyHour = 0,
            longestOffDutyHourForSingleShift = 0, longestSleeperBerthHourForSingleShift = 0, longestDrivingHoursHos = 0;
    long offDutyPlusSleeperBerth = 0, longestOffDutyPlusSleeperBerth = 0, longestOffDutyPlusSleeperBerthForSingleShift = 0;

    long sleeperBerthDiff, offSleeperDiff,
            longestOffDutyHoursForConsecutiveRecords = 0, longestDrivingHoursForConsecutiveRecords = 0,
            longestDrivingHoursForConsecutiveRecordsHos = 0, longest34HrRestartForConsecutiveRecords = 0,
            longest30MinuteBreakForConsecutiveRecords = 0,
            getLongestSleeperBerthHourForConsecutiveRecords = 0, thirtyFourHourRestart = 0, LongestOffSleeperBerthHourForConsecutiveRecords = 0,
            totalDutyHoursForLastSevenDaysGlobal = 0;
    long  totalShiftHours = 0,
            totalShiftHoursForWholeWeek = 0, longestSleeperBerthHourForPrevRecords = 0;
    long assignedWeeklyCycleMinutes = 0;
    boolean showDialogue = true;
    public static boolean ViewLogCreated = false;
    boolean weeklyHourReset = false;
    String[] errorValuearr;
    static int count = 0;
    static int count2 = 0;
    static int count3 = 0;
    static int count4 = 0;
    static int breakCounter = 0;
    int counter = 0;
    Context context;
    public static String getCurrentStatus = "1";
    public static String trip_id = "0",  state = "-", city = "-";
    public static String getEngine_speed, getTotal_engine_hrs = "0", getTotal_distance_travelled, getTrip, getOdoMeterReading = "0" ,odometerFinalReading="0";
    public static String engine_speed, total_engine_hrs="0.0", total_distance_travelled;
    public static float tripValueInfloat = 0, endTripValueInFloat = 0, difference = 0, differenceToBeUploaded = 0;
    public static float currentmiles=0,previousMiles=0;
    public static String vin = "", getLastStatus = "1", lastStatusStartTime = "0", lastStatusEndTime = "1", lastStatusId = "0";
    public static String start_trip = "0", end_trip = "0", driver_status_changed = "0", trip_status_changed = "0", trip_status_value = "8",
            truck_unit_no = "0", trailer_unit_no = "0", fuel_type = "0";
    public static long hoursOfDriving, hoursOfNotDriving;
    public static long hoursOfDrivingInHours = 0, hoursOfNotDrivingInHours = 0, hoursOfDrivingInMinutes = 0, hoursOfNotDrivingInMinutes;
    public static double diffInDistance = 0;
    boolean pressedOk = false, speedWasGreaterThanFive = false, isShowingDialogue = false, speedWasEqualToZero = false;
    public static Button dialogButton, cancelButton;
    public static Dialog dialog;
    public static boolean viewInitialized = false;
    MenuItem connect_button = null;
    private Menu menu;
    public static float startEngineHours = 0.0f, endEngineHours = 0.0f;
    public static int firstTimeOdoAssignCounter = 0;
    int sleeperEligibleCounter = 0;
    public static double trip_miles = 0,  miles_today = 0;
    public static String SPN = "";

    int innerposition=-1;
    int positionFirstList=-1;
    public static double RPMfromELD = 0.00;
    public static double EnginePowerUp = 0;
    public static ArrayList errorList=new ArrayList();
    private ListView errorListView;
    private ScrollView mScrollView;
    private TextView textview_dash_error;
    private Drawable warningIcon;
    RelativeLayout errorRelativeLayout;
    public static ProgressDialog pDialog;
    //for break or reset timer
    public TextView txtResetBreakStatus;
    public RelativeLayout breakTimerRelative;
    public TextView txtBreakResetLable;
    private MyTimer thirtyMinCountDown;
    public static long  remainingBreakTimeCountDown =0;
    public static long  remainingSleepBerthCountDown =0;
    int continousDrivingCounter = 0;
    int continousDrivingCounterHos = 0;
    int continusOffDutyCounter = 0;
    int continusSleeperBerthCounter = 0;
    int continuous34HourRestartCounter = 0;
    int continuous30MinuteBreakCounter = 0;
    int continuousOffSleeperBerthCounter = 0;
    public  static ArrayList<DummyDataUploadModel> dummyList=new ArrayList<>();
    public static double dist=0.0;
    double oldlat=0.0;
    double oldlon=0.0;

    public static boolean FIRST_TIME_LATLONG_FLAG=false;
    private TimerForSpeedCheck mTimerForSpeedCheck;
    public long offsleepforbreak = 0,xdBreakCounter=0;
    int bluetoothConnectionCounter = 0;
    //public static TextView banner;
    String startDateOfTheFirstConsecutiveRecord = "";
    String startTimeOfTheFirstConsecutiveRecord = "";
    Runnable r=null;
    final AskForOnDuty askForOnDuty = new AskForOnDuty();
    public static boolean flagThreadForDilog=false;
    public static String cargo_type = "";

    final int Sixty_SECOND = 60000; // one second
    Handler askForOnDutyDialogueHandler = new Handler();
    final Handler insertOnDutyRecordAfterOneMinuteHandler = new Handler();

    Timer askForOnDutyDialogueTimer = new Timer();
    Timer insertOnDutyRecordAfterOneMinuteTimer = new Timer();
    public Gson gson = new Gson();
    String strName;
    public static boolean offDutyStatusSelectedCounterForUpload = false;
    List<UnidentifiedDbModel> unidentifiedDbModelList = null;
    public  int timetick=0;
    public static int LogoutCounter=0;
    private boolean isInFront;
    String notes = "";
    public TextView location_textview;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_driver_status, null);
        addLayoutToContainer(v);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        dbLogs = new DBLogs(this);
        context = this;
        cargo_type = getIntent().getStringExtra("cargo_type");
        //System.out.println("cargo_type --> "+cargo_type);
        fetchLocation(context, "status_change");
        mViewModel = new DriverStatusViewModel(this);
        driverStatusActivityInstanceStatus=true;

        sendLastRecordToDummy();
        startIntent = new Intent(this, OneMinForeGroundService.class);

        //SaveSharedPreference.StatusChanged(DriverStatusActivity.this, false);

        if (!OneMinForeGroundService.IS_SERVICE_RUNNING)
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            {
                startIntent.setAction(TMSConstant.ACTION.STARTFOREGROUND_ACTION);
                startForegroundService(startIntent);
            }
            else
            {
                startIntent.setAction(TMSConstant.ACTION.STARTFOREGROUND_ACTION);
                startService(startIntent);
            }

            OneMinForeGroundService.IS_SERVICE_RUNNING = true;
        }


// bhargav commented after timetick added today 12 feb
//        if(CurrentStatusActivityGreen.getInstance()!=null)
//        {
//            if (loginFlag == 1)
//            {
//                System.out.println("bh RPMfromELD on create minute =="+RPMfromELD);
//                System.out.println("bh DeviceDataModel.engine_state oncreate minute =="+DeviceDataModel.engine_state);
//
//                //System.out.println("bh current speed =="+speed);
//                if (speed > 5 && count == 0 && !"Yards Moved".equals(SaveSharedPreference.getDriversSelectedStatus(context))
//                        && !"Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))  && (RPMfromELD>0 || (DeviceDataModel.engine_state.equals("ENGINE_ON"))))
//                {
//                    System.out.println("bh speed 1 ==" + speed);
//                    pressedOk = true;
//                    speedWasGreaterThanFive = true;
//
//                    if (CurrentStatusActivityGreen.getInstance() != null)
//                    {
//                        CurrentStatusActivityGreen.getInstance().finish();
//                    }
//
//                    Intent intent = new Intent(context, CurrentStatusActivityGreen.class);
//                    startActivity(intent);
//                }
//            }
//        }


//        else{
//            startIntent.setAction(TMSConstant.ACTION.STOPFOREGROUND_ACTION);
//            OneMinForeGroundService.IS_SERVICE_RUNNING = false;
//        }
//        startService(startIntent);


        //SaveSharedPreference.DriverStatusViewStarted(this, true);
        trip_miles = (double)SaveSharedPreference.getTripMiles(context);

        miles_today =(double) SaveSharedPreference.getMilestoday(context);
        driverStatusActivity = this;
        // callLocationLibrary();
        //System.out.println("BaseActivity On Create Called");
        dateCounter = 0;
        //System.out.println("BaseActivity On Create Called ---> "+dateCounter);
        // TxnSyncAdapter.CreateOrGetSyncAccount(getApplicationContext());


        if (dbLogs.getProfilesCount() == 0)
        {
            System.out.println("Its a fresh start with a new shift");
            SaveSharedPreference.DayCounter(DriverStatusActivity.this, 1);
        }

        if(SaveSharedPreference.getHundredMileRadiusStatus(this)){
            exemptionSelected="100 Mile Radius"; //onCreate
        }

        if (SaveSharedPreference.getAgriculturalExemptionStatus(context))
        {
            exemptionSelected = "Agricultural Exemption";
        }

        if (dbLogs.getProfilesCount() == 0)
        {
            System.out.println("Its a fresh Week with a new weekCount");
            SaveSharedPreference.WeekCounter(DriverStatusActivity.this, 1);
        }

        offlineDateTime = GetCurrentTimeStringFormatForDBDriverStatusActivity();

        noOfHours = SaveSharedPreference.getNoOfHours(this);
        hoursAssigned = Integer.parseInt(noOfHours);

        shiftTotalHours = SaveSharedPreference.getTotalShiftHours(this);
        shiftHoursAssigned = Integer.parseInt(shiftTotalHours);

        noOfDaysAssigned = SaveSharedPreference.getNoOfDays(this);
        noOfDaysAssinged = Integer.parseInt(noOfDaysAssigned);


        dbLogs.UpdateVinInFormAndMannerTable();
        //showUnidenfiedLogsToDriverIfPresent();
        UpdateCityAndStateOFunidentifedLogs();
        //  showUnidenfiedLogsToDriverIfPresent();
        System.out.println("Daily Shift Hours Assigned ---> "+shiftHoursAssigned);
        System.out.println("Weekly Shift Hours Assigned ---> "+hoursAssigned);

        if (SaveSharedPreference.getAssignedWeeklyCycle(this) == 0)
        {
            assignedWeeklyCycleMinutes = noOfDaysAssinged*24*60;
        }
        else
        {
            String startDate = "", startTime = "";
            final Cursor getTheFirstRecordOfTheCurrentWeeklyShiftCursor = dbLogs.getTheFirstRecordOfTheCurrentWeeklyShift(SaveSharedPreference.getWeekCounter(DriverStatusActivity.this));
            if (getTheFirstRecordOfTheCurrentWeeklyShiftCursor != null)
            {
                while (getTheFirstRecordOfTheCurrentWeeklyShiftCursor.moveToNext())
                {
                    startDate = getTheFirstRecordOfTheCurrentWeeklyShiftCursor.getString(getTheFirstRecordOfTheCurrentWeeklyShiftCursor.getColumnIndex("start_date"));
                    startTime = getTheFirstRecordOfTheCurrentWeeklyShiftCursor.getString(getTheFirstRecordOfTheCurrentWeeklyShiftCursor.getColumnIndex("start_time"));
                }
                getTheFirstRecordOfTheCurrentWeeklyShiftCursor.close();
            }

            assignedWeeklyCycleMinutes = ((noOfDaysAssinged*24*60) - CalculateTimeDifference(startDate, startTime, GetCurrentDate(), GetCurrentTimeStringFormat())+1);
        }

        drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
        shiftDrivingHoursAssignedTmp = shiftDrivingHoursAssigned;

        mTimerForSpeedCheck= new TimerForSpeedCheck(1000000000,1000,this, shiftDrivingHoursAssigned * 3600000);
        mTimerForSpeedCheck.start();




        if (dbLogs.getProfilesCount() > 0)
        {
            showDialogue = false;
                //week count in in string cannot operate in query(< ,operators) and it will delete all records so use NOT IN clause
            //delete records in table present before 2 weeks
            int currentWeek = Integer.valueOf(GetCurrentWeekCountFromDatabase(DriverStatusActivity.this));
            Log.e("del","current week count"+currentWeek);
            String CurrentSec=String.valueOf(currentWeek-1);
            String  CurrentThird=String.valueOf(currentWeek-2);
           // Log.e("del","current week count"+oldWeekCount);
            if (currentWeek > 3)
            {
                dbLogs.deleteOldRecords(String.valueOf(currentWeek),CurrentSec,CurrentThird);
              //  Log.e("del","current in if count"+oldWeekCount);
            }

            /*pDialog = new ProgressDialog(context);
            pDialog.setIndeterminate(true);
            pDialog.setCancelable(false);
            pDialog.setMessage("Calculating Hos, Please Wait...");
            pDialog.show();*/
        }


        initView(v);

        //final Cursor cursor = dbLogs.getTheFirstDrivingRecordOfTheCurrentShift(3);

        if (SaveSharedPreference.getTripId(context).equals("0"))
        {
            start_trip = "1";
            end_trip = "0";
            // Calendar c = Calendar.getInstance();
            long yourmilliseconds = System.currentTimeMillis();
            SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            Date resultdate = new Date(yourmilliseconds);
            System.out.println("Current time => "+resultdate);
            trip_id =  SaveSharedPreference.getCompanyID(context)+SaveSharedPreference.getDriverID(context)+df.format(resultdate)+TMSConstant.TRIP_CONSTANT;
            SaveSharedPreference.SaveTripId(context, trip_id);
            //System.out.println("Trip Id --> "+trip_id);
            //GenerateTripId();
        }
        else
        {
            trip_id = SaveSharedPreference.getTripId(context);
        }

        if (!"0".equals(SaveSharedPreference.getDriverStatusValue(this)))
        {
            getCurrentStatus = SaveSharedPreference.getDriverStatusValue(this);
        }
        if (!"0".equals(SaveSharedPreference.getTripStatusValue(this)))
        {
            trip_status_value = SaveSharedPreference.getTripStatusValue(this);
        }

        if (!"Passenger".equals(cargo_type))
        {
            CalculateHosForRemainingBreakTime(context);
        }

        CalculateHos22(context);
    }

    public void UpdateCityAndStateOFunidentifedLogs()
    {
        //   List<UnidentifiedList> unidentifiedLists =new ArrayList<>();
        Gson gson = new Gson();
        unidentifiedDbModelList=dbLogs.getcompletedRecordsFromUndenfiedLogs();
        if (!unidentifiedDbModelList.isEmpty()) {
            for (int i = 0; i < unidentifiedDbModelList.size(); i++) {
                UnidentifiedDbModel udbm = unidentifiedDbModelList.get(i);
                Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                UnidentifiedDataModel uDataModel = gson.fromJson(udbm.getU_record_obj(), type);
                //  if(uDataModel.getU_start_city().equals("")||uDataModel.getU_start_state().equals(""))
                {
                    fetchCityStateForUnidentifiedLogs(uDataModel.getU_lattmin(), uDataModel.getU_lonnmin(), udbm.getU_record_id());
                    fetchCityStateForUnidentifiedLogs2(uDataModel.getU_end_lattmin(), uDataModel.getU_end_lonnmin(), udbm.getU_record_id());
                }
                //  fetchCityStateForUnidentifiedLogs(uDataModel.getU_end_lattmin(), uDataModel.getU_end_lonnmin(),udbm.getU_record_id());

            }
        }
//        if (!unidentifiedDbModelList.isEmpty()) {
//            for (int i = 0; i < unidentifiedDbModelList.size(); i++) {
//                UnidentifiedDbModel udbm = unidentifiedDbModelList.get(i);
//                Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
//                UnidentifiedDataModel uDataModel = gson.fromJson(udbm.getU_record_obj(), type);
//                //fetchCityStateForUnidentifiedLogs2(uDataModel.getU_lattmin(), uDataModel.getU_lonnmin(),udbm.getU_record_id());
//                // if(uDataModel.getU_end_city().equals("")||uDataModel.getU_end_state().equals(""))
//                {
//                    fetchCityStateForUnidentifiedLogs2(uDataModel.getU_end_lattmin(), uDataModel.getU_end_lonnmin(), udbm.getU_record_id());
//                }
//            }
//        }
    }

    public  void CalculateHos22(Context context)
    {

     LocationInfoModel   lm = SaveSharedPreference.getLocationInfoModel(context);
     if(lm !=null)
     {
         if(lm.getCity_name().equals("-") || lm.getState_name().equals("-"))
         {
             location_textview.setVisibility(View.VISIBLE);
             location_textview.setText("Couldn't retrieve your location");
         }
         else
         {
             location_textview.setVisibility(View.GONE);
             //location_textview.setText(lm.getCity_name() + "," + lm.getState_name());
         }

     }
        if (isTimeAutomatic(context))
        {
            final Cursor cursor = dbLogs.getRecordToUpdatePerMinuteFromSequence();
            if (cursor != null)
            {
                while (cursor.moveToNext())
                {
                    tableId = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
                    String currentStateFromDB = cursor.getString(cursor.getColumnIndex("state"));
                    if ("-".equals(currentStateFromDB))
                    {
                        dbLogs.updateCityState(tableId, city, state);
                    }
                    System.out.println("Table id ---> " + tableId + " Data --> " + cursor.getString(cursor.getColumnIndex("_id")));
                }
                cursor.close();
            }


            final Cursor exemptionValueCursor = dbLogs.getExemptionStatusForCurrentRecord(tableId);
            if (exemptionValueCursor != null)
            {
                while (exemptionValueCursor.moveToNext())
                {
                    getExemptionInCurrentRecord = exemptionValueCursor.getString(exemptionValueCursor.getColumnIndex("exemption_name"));
                }
                if (getExemptionInCurrentRecord.equals("16 Hour Short Haul Exception"))//16 Hour Short Haul Exception
                {
                    //if (!SaveSharedPreference.getSixteenHourHaulStatus(DriverStatusActivity.this))
                    {

                    }

                }
                exemptionValueCursor.close();
            }
            //System.out.println("Per Minute Resp "+cursorToString(cursor));
            //tableId = dbLogs.getProfilesCount();
            if (tableId != 0)
            {

                if (dateCounter == 0)
                {
                    offlineDateTime = GetCurrentTimeStringFormatForDBDriverStatusActivity();
                    System.out.println("bm cnt =0 offlineDateTime= " + offlineDateTime);
                    dateCounter++;
                }
                else
                {
                    String dateTime = addMinute(offlineDateTime, 1);
                    System.out.println("bm cnt++ offlineDateTime= " + offlineDateTime);
                    offlineDateTime = dateTime;
                }



                //  callLocationLibrary();
                //if (!SaveSharedPreference.getAgriculturalExemptionStatus(context))
                {
                    UpdateDbWithLatestStatusAndTime();
                }

                UpdateAllVariablesFromDB();
                CalculateHos(DriverStatusActivity.this);
                GetUpdatesEveryMinute();
                assignTotalShiftHoursToGlobalVariable();
                SaveSharedPreference.StatusChanged(DriverStatusActivity.this, false);

                assignedWeeklyCycleMinutes--;

                System.out.println("assignedWeeklyCycleMinutes --> " + assignedWeeklyCycleMinutes);
                SaveSharedPreference.AssignedWeeklyCycleInMinutes(DriverStatusActivity.this, assignedWeeklyCycleMinutes);

                if (!isGPSEnabled(DriverStatusActivity.this))
                {
                    Intent intent = new Intent(DriverStatusActivity.this, EnableGPSPrompt.class);
                    startActivity(intent);
                }
                System.out.println("bh RPMfromELD 1 minute =="+RPMfromELD);
                System.out.println("bh DeviceDataModel.engine_state 1 minute =="+DeviceDataModel.engine_state);
                // bhargav commented for timetick code below
   /*             if (speed > 5  && count == 0 && !"Yards Moved".equals(SaveSharedPreference.getDriversSelectedStatus(context))
                        && !"Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context)) && (RPMfromELD>0 || (DeviceDataModel.engine_state.equals("ENGINE_ON"))))
                {
                    System.out.println("bh speed 1 minute =="+speed);
                    pressedOk = true;
                    speedWasGreaterThanFive = true;
                    Intent intent = new Intent(context, CurrentStatusActivityGreen.class);
                    startActivity(intent);
                    count2 = 0;
                    count3 = 0;
                    count++;
                    txtLabelCurrentStatus.setText("Driving");
                    strName="Driving";
                    SaveSharedPreference.SaveDriversSelectedStatus(DriverStatusActivity.this, strName.trim());
                    //if (CurrentStatusActivityGreen.getInstance() != null)
                    //{
                    //CurrentStatusActivityGreen.mTxtTime.setText("Test");
                    //}

                    if (askForOnDutyDialogueTimer != null)
                    {
                        askForOnDutyDialogueTimer.cancel();
                        insertOnDutyRecordAfterOneMinuteTimer.cancel();
                    }

                    //System.out.println("current status "+txtLabelCurrentStatus.getText().toString());
                    if (!"Driving".equals(GetCurrentStatusFromDatabase(context)))
                    {
                        SaveSharedPreference.SaveCurrentStatus(context, "Driving");
                        InsertDrivingStatusOnSpeedAboveFive();
                    }

                    if (cancelButton != null)
                        cancelButton.performClick();
                }*/
                if (CurrentStatusActivityGreen.getInstance() != null)
                {
                    CurrentStatusActivityGreen.mTxtTime.setText(""+txtDriving.getText());
                }

                // added below code to update engine hours in form table at start.


                if (startEngineHours == 0) {
                    startEngineHours = Float.valueOf( total_engine_hrs);
                }
                if(bluetoothConnected) {
                    if (Double.parseDouble(total_engine_hrs) > 0) {
                        getTotal_engine_hrs = total_engine_hrs;
                        endEngineHours=Float.valueOf(getTotal_engine_hrs);
                    } else {
                        getTotal_engine_hrs = String.valueOf(Double.parseDouble(getTotal_engine_hrs) + 0.0167);
                        endEngineHours=Float.valueOf(getTotal_engine_hrs);
                        total_engine_hrs=getTotal_engine_hrs;
                    }
                }else{
                    getTotal_engine_hrs = String.valueOf(Double.parseDouble(getTotal_engine_hrs) + 0.0167);
                    endEngineHours=Float.valueOf(getTotal_engine_hrs);
                    total_engine_hrs=getTotal_engine_hrs;
                }



                if (dbLogs.checkForEmptyRecordForASelectedDate(GetCurrentDateForDB()) == 0)
                {


                    String csvFormdata=getCSVforFormAndMannerDataInsert();

                    tripValueInfloat = endTripValueInFloat;
                    miles_today = 0;
                    SaveSharedPreference.SaveMilesForToday(context, 0);

                    dbLogs.insertNewFormAndMannerRecord(GetCurrentDateForDB(), "0",
                            SaveSharedPreference.getTruckUnitNo(DriverStatusActivity.this),
                            SaveSharedPreference.getTrailer_unit_no(DriverStatusActivity.this), SaveSharedPreference.getTripId(context),
                            SaveSharedPreference.getCompanyDetils(DriverStatusActivity.this), GetCurrentTimeStringFormatForDB() + ":00",
                            SaveSharedPreference.getDeviceEldId(context),
                            SaveSharedPreference.getCoDriver(DriverStatusActivity.this),
                            String.valueOf(SaveSharedPreference.currentSumOfDifferenceOfDistanceValue(DriverStatusActivity.this)),
                            SaveSharedPreference.getCompanyAddress(DriverStatusActivity.this), "" + tripValueInfloat, "" + tripValueInfloat, "false"
                            , SaveSharedPreference.getSelectedTrailer(context), SaveSharedPreference.getTractorID(context),
                            SaveSharedPreference.getDriverName(context), SaveSharedPreference.getVInNumber(context), "0",
                            "" + startEngineHours, "" + startEngineHours, state + ", " + city, SaveSharedPreference.getUsDot(context), SaveSharedPreference.getDriverLoginId(context),
                            SaveSharedPreference.getLicenseState(context), SaveSharedPreference.getTimeZoneFromSharedPref(context),
                            SaveSharedPreference.getLicense_no(context), SaveSharedPreference.getCoDriverId(context), state + ", " + city, "0",csvFormdata);

                    SaveSharedPreference.OldTripDistance(DriverStatusActivity.this, tripValueInfloat);



                }

                if (ViewLogCreated)
                {
                    ViewLogActivity logActivity;
                    logActivity = new ViewLogActivity();
                    logActivity.RetrieveAllStatusesForGraph(DriverStatusActivity.this);
                    ViewLogActivity.mChart.invalidate();
                }



                InitializeAndUploadLogData(context, 1);
            }

        }
    }

    public String cursorToString(Cursor cursor)
    {
        //Printing the whole data base
        String cursorString = "";
        if (cursor.moveToFirst() )
        {
            String[] columnNames = cursor.getColumnNames();
            for (String name: columnNames)
                cursorString += String.format("%s ][ ", name);
            cursorString += "\n";
            do
            {
                for (String name: columnNames)
                {
                    cursorString += String.format("%s ][ ", cursor.getString(cursor.getColumnIndex(name)));
                }
                cursorString += "\n";
            }
            while (cursor.moveToNext());
        }
        return cursorString;
    }

    @Override
    public String getActionTitle() {
        return null;
    }

    @Override
    public boolean isDisplayHomeAsUpEnabled() {
        return true;
    }

    @Override
    public boolean hasDrawer() {
        return true;
    }

    public void assignTotalShiftHoursToGlobalVariable()
    {


        if (CheckForCurrentExemptionForCurrentShift("16 Hour Short Haul Exception"))
        {
            totalShiftTime = (shiftHoursAssigned*60)+120;
        }
        else
        {
            if(SaveSharedPreference.getSleeperberthExtensionStatus(context))
            {
                totalShiftTime=(int)SaveSharedPreference.getshiftHrAssignedAfterExtension(context); //culprit
            }
            else
            {
                totalShiftTime = shiftHoursAssigned*60;
            }

        }

        if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions")) //Covid19 new condition added
        {
            totalShiftTime = (shiftHoursAssigned*60)+60; //Covid19 new condition added
        }
    }

    @Override
    public void initView(View view)
    {
//        mTxtDriverName = (TextView) view.findViewById(R.id.txtDriverStatusName);
//        mTxtTruckNumber = (TextView) view.findViewById(R.id.txtDriverStatusTruck);
//        mTxtTrailerNumber = (TextView) view.findViewById(R.id.txtDriverStatusTrailer);
        //if (!SaveSharedPreference.getAgriculturalExemptionStatus(context))
        {
            UpdateDbWithLatestStatusAndTime();// tells the compiler which record will be updated with the completion of a minute
        }

        if (dbLogs.getStatusTableCount() == 0)
        {
            dbLogs.insertNewTmsStatusRecord("false", odometerFinalReading);
        }

        if (SaveSharedPreference.getAdverseExemptionsTakenStatus(context))
        {
            shiftDrivingHoursAssigned = SaveSharedPreference.getAdverseExemptionsTakenValue(context);
            //SaveSharedPreference.AdverseExemptionsTaken(context, true, shiftDrivingHoursAssigned);
        }

        assignTotalShiftHoursToGlobalVariable();


        txtDriverShift = (CustomTextView) view.findViewById(R.id.txtDriverShift);
        txtDriving = (CustomTextView) view.findViewById(R.id.txtDriving);
        txtCycleStatus = (CustomTextView) view.findViewById(R.id.txtCycleStatus);
        txtBreakStatus = (CustomTextView)view.findViewById(R.id.txtBreakStatus);
        //banner = (TextView)view.findViewById(R.id.banner);

        txtCycleStatus.setText(noOfHours+":00");
        txtDriverShift.setText(shiftTotalHours+":00");
        txtDriving.setText(drivingTotalHours+":00");
        txtBreakStatus.setText("N/A");
        txtLabelCurrentStatus = (CustomTextView) view.findViewById(R.id.txtLabelCurrentStatus);

        mScrollView= (ScrollView) findViewById(R.id.mScrollview);
        errorListView=(ListView) findViewById(R.id.rvDashBoardErrorList);
        errorRelativeLayout= (RelativeLayout) findViewById(R.id.errorRelativeLayout);
        System.out.println("error list size ="+errorList.size());
        errorRelativeLayout.setVisibility(View.GONE);
        getErrorforList();
        location_textview= findViewById(R.id.locationtextview);


        txtResetBreakStatus= (TextView) findViewById(R.id.txtResetBreakStatus);
        breakTimerRelative= (RelativeLayout) findViewById(R.id.breakTimerRelative);
        txtBreakResetLable= (TextView) findViewById(R.id.txtBreakResetLable);

//        mTxtDriving = (CustomTextView) view.findViewById(R.id.txtDriving);
//        mTxtCycle = (CustomTextView) view.findViewById(R.id.txtCycleStatus);
        if (tableId != 0)
        {
            txtLabelCurrentStatus.setText(GetCurrentStatusFromDatabase(context));
            //  strName=(GetCurrentStatusFromDatabase(context));
            // SaveSharedPreference.SaveDriversSelectedStatus(DriverStatusActivity.this, strName.trim());
        }

        startShift = (TextView)view.findViewById(R.id.startShift);
        startShift.setOnClickListener(this);
        stopShift = (TextView)view.findViewById(R.id.stopShift);
        stopShift.setOnClickListener(this);


        view.findViewById(R.id.txtChangeStatus).setOnClickListener(this);
        view.findViewById(R.id.txtEnterException).setOnClickListener(this);
        view.findViewById(R.id.txtViewLogs).setOnClickListener(this);
        view.findViewById(R.id.txtLabelCurrentStatus).setOnClickListener(this);
        view.findViewById(R.id.txtVehicleInspection).setOnClickListener(this);
        view.findViewById(R.id.txtDotInspection).setOnClickListener(this);
        // view.findViewById(R.id.banner).setOnClickListener(this);

        if (SaveSharedPreference.getShiftCycleStatus(DriverStatusActivity.this))
        {
            long diff = 0;
            onResumeTime = System.currentTimeMillis();
            long sharedPrefTime = SaveSharedPreference.getCycleTime(DriverStatusActivity.this);
            long sharedPrefCycleTime = CalculateRemainingWeeklyCycle(context);
            long sharedPrefShiftTime = CalculateRemainingShiftHours(context);
            long sharedPrefShiftDrivingTime = CalculateRemainingDrivingHoursOnClick(context);


            SaveSharedPreference.SetCycleRestartTime(DriverStatusActivity.this, sharedPrefTime, true); // not needed any more
            SaveSharedPreference.SetCycleRestartTime(DriverStatusActivity.this, sharedPrefCycleTime, true);// not needed any more
            SaveSharedPreference.SaveShiftTime(DriverStatusActivity.this, sharedPrefShiftTime, true);// not needed any more

            if (SaveSharedPreference.getThirtyFourHourRestartStatus(this))// not needed any more
            {
                /*timer = new CounterClass(sharedPrefTime, 1000);// not needed any more
                timer.start();// not needed any more*/
            }
            else
            {
                if (SaveSharedPreference.getWeeklyCycleInterruptedStatus(DriverStatusActivity.this))
                {
                    //hoursInMilli = SaveSharedPreference.getShiftCycleTime(DriverStatusActivity.this);
                    hoursInMilli = CalculateRemainingWeeklyCycle(context);
                    String hms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                            TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                    txtCycleStatus.setText(hms);
                }
                else
                {
                    SaveSharedPreference.WeeklyCycleInterupted(DriverStatusActivity.this, false,
                            SaveSharedPreference.getShiftCycleTime(DriverStatusActivity.this));
                }



                //System.out.println("Data base Value --> "+dbLogs.getStatusFromDB());

                String tmp = "";
                if (SaveSharedPreference.getDrivingInteruptedStatus(DriverStatusActivity.this))
                {
                    hoursInMilli = CalculateRemainingDrivingHoursOnClick(context);
                    String hms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                            TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                    txtDriving.setText(hms);

                    //txtDriving.setText(SaveSharedPreference.getDrivingTimerStatusInString(DriverStatusActivity.this));
                    System.out.println("Interrupted ---> ");

                    final Cursor cursor = dbLogs.getStatusFromDB();
                    if (cursor != null)
                    {
                        while (cursor.moveToNext())
                        {
                            tmp = cursor.getString(cursor.getColumnIndex("shift_completed"));
                        }
                        cursor.close();
                    }


                    if (tmp.equals("true"))
                    {
                        SaveSharedPreference.DrivingStatusInterrupted(DriverStatusActivity.this, false);
                        System.out.println("Removed Interruption -->  ");
                    }
                }
                else
                {
                    if (!SaveSharedPreference.getShiftDrivingTimerStatus(DriverStatusActivity.this))
                    {
                        txtDriving.setText("11:00");
                        System.out.println("Not Interrupted a fresh start---> ");
                    }
                    else
                    {
                        System.out.println("Resuming ---> ");

                    }
                }

            }
        }

        if (showDialogue)
        {
            new MaterialDialog.Builder(this)
                    .title("TMS")
                    .content("Please choose your current status from the list")
                    .positiveText("Ok")
                    .onPositive(new MaterialDialog.SingleButtonCallback()
                    {
                        @Override
                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                        {
                            txtLabelCurrentStatus.performClick();
                        }
                    })
                    .show();
        }
        viewInitialized = true;
        //initMapEngine(context);
        //check for break timer count down
        int breakchoice=SaveSharedPreference.getBreakOrResetCountDownTimerChoice(context);
        System.out.println("breakchoice"+breakchoice);
        if(SaveSharedPreference.getBreakOrResetCountDownTimerStatus(context)) {
            System.out.println("break getBreakOrResetCountDownTimerStatus==" + SaveSharedPreference.getBreakOrResetCountDownTimerStatus(context));

            if (breakchoice == 1)
            {
                remainingBreakTimeCountDown = calculateBreaktimeWhenAppClosed();

                ShowCountDownForBreakOrReset(breakchoice, TMSConstant.THIRTY_MIN_BREAK);
            }
            if (breakchoice == 2)
            {
                remainingBreakTimeCountDown = calculateBreaktimeWhenAppClosed();
                System.out.println("break remaining for 34 HR after calculation==" + remainingBreakTimeCountDown);
                ShowCountDownForBreakOrReset(breakchoice, TMSConstant.THIRTY_FOUR_HOUR_BREAK);
            }
            if (breakchoice == 4)
            {
                remainingBreakTimeCountDown = calculateBreaktimeWhenAppClosed();
                System.out.println("break remaining for 34 HR after calculation==" + remainingBreakTimeCountDown);
                ShowCountDownForBreakOrReset(breakchoice, TMSConstant.OFF_SLEEP_BERTH_TIME);
            }
        }
        if (breakchoice == 3)
        {
            ShowCountDownForBreakOrReset(3, "");
        }

//        Calendar calendar = Calendar.getInstance();
//        SimpleDateFormat sdfTmepNew = new SimpleDateFormat("dd-MMM-yyyy hh:mm:ss z");
//        sdfTmepNew.setTimeZone(TimeZone.getTimeZone("GMT-06:00"));
//        System.out.println("Time Zone Test "+sdfTmepNew.format(calendar.getTime()));

        if (!BluetoothDeviceListActivity.bluetoothConnected)
        {
            lowerBanner.setVisibility(View.VISIBLE);
        }
        else
        {
            lowerBanner.setVisibility(View.GONE);
        }

        /*if (SaveSharedPreference.getOldTripDistance(context) != 0) //testing
        {
            tripValueInfloat = SaveSharedPreference.getOldTripDistance(context); //testing
        }*/
        final Cursor getTripStartDateAndEndDate = dbLogs.getTripStartTimeAndEndTimeFromDB(GetCurrentDateForDB());
        if (getTripStartDateAndEndDate != null)
        {
            while (getTripStartDateAndEndDate.moveToNext())
            {
                tripValueInfloat = Float.valueOf(getTripStartDateAndEndDate.getString(getTripStartDateAndEndDate.getColumnIndex("start_vehicle_distance")));
                startVehilcleDistance = Float.valueOf(getTripStartDateAndEndDate.getString(getTripStartDateAndEndDate.getColumnIndex("start_vehicle_distance")));

                endTripValueInFloat = Float.valueOf(getTripStartDateAndEndDate.getString(getTripStartDateAndEndDate.getColumnIndex("end_vehicle_distance")));
                getTripStartDateAndEndDate.close();
            }
        }
    }

    public long calculateBreaktimeWhenAppClosed()
    {
        long calculatedTime=0;
        long caltime=System.currentTimeMillis()-SaveSharedPreference.getbreakOrResetStartedUPtime(context);
        System.out.println("break caltime="+calculatedTime);
        //long totalremainingtime=SaveSharedPreference.getBreakOrResetCountDownTimeValue(context);
        System.out.println("break totalremainingtime="+calculatedTime);
        //calculatedTime=totalremainingtime-caltime;
        if(SaveSharedPreference.getBreakOrResetCountDownTimerChoice(context) == 1)
        {
            calculatedTime = 1920000 - caltime;
        }
        else if (SaveSharedPreference.getBreakOrResetCountDownTimerChoice(context) == 2)
        {
            calculatedTime = 122520000 - caltime;
        }
        else if (SaveSharedPreference.getBreakOrResetCountDownTimerChoice(context) == 4)
        {
            if ("Passenger".equals(cargo_type))
            {
                calculatedTime = EightHoursToMillis - caltime;
            }
            else
            {
                calculatedTime = TenHoursToMillis - caltime;
            }

        }
        else
        {
            calculatedTime = 0;
        }

        System.out.println("break calculatedTime="+calculatedTime);
        return calculatedTime;

    }

    public void ShowCountDownForBreakOrReset(int ch,String msgtext)
    {

        switch (ch) {
            case 1:
                //for 30 min break

                if (remainingBreakTimeCountDown == 0)
                {
                    // start countdown
                    if (thirtyMinCountDown != null)
                        thirtyMinCountDown.cancel();
                    remainingBreakTimeCountDown = 1920000 - remainingBreakTimeCountDown;
                    System.out.println("break inside case1 if part");
                    SaveSharedPreference.SaveBreakOrResetCountDownTime(context,remainingBreakTimeCountDown,true,ch);
                    setLayoutForBreakorReset(msgtext);
                    thirtyMinCountDown = new MyTimer(remainingBreakTimeCountDown, 1000, context,ch);
                    thirtyMinCountDown.start();
                } else {
                    if (thirtyMinCountDown != null)
                        thirtyMinCountDown.cancel();
                    System.out.println("break inside case1 else part");
                    //remainingBreakTimeCountDown = SaveSharedPreference.getBreakOrResetCountDownTimeValue(context);
                    setLayoutForBreakorReset(msgtext);
                    thirtyMinCountDown = new MyTimer(remainingBreakTimeCountDown, 1000, context,ch);
                    thirtyMinCountDown.start();
                }
                break;

            case 2:
                //for 34 Hr

                if (remainingBreakTimeCountDown == 0)
                {
                    // start countdown
                    if (thirtyMinCountDown != null)
                        thirtyMinCountDown.cancel();
                    remainingBreakTimeCountDown = 122520000  - remainingBreakTimeCountDown;
                    System.out.println("break inside case 2 if part");
                    SaveSharedPreference.SaveBreakOrResetCountDownTime(context,remainingBreakTimeCountDown,true,ch);
                    setLayoutForBreakorReset(msgtext);
                    thirtyMinCountDown = new MyTimer(remainingBreakTimeCountDown, 1000, context,ch);
                    thirtyMinCountDown.start();
                }
                else
                {
                    if (thirtyMinCountDown != null)
                        thirtyMinCountDown.cancel();
                    // remainingBreakTimeCountDown =SaveSharedPreference.getBreakOrResetCountDownTimeValue(context);
                    System.out.println("break inside case 2 else part");
                    setLayoutForBreakorReset(msgtext);
                    thirtyMinCountDown = new MyTimer(remainingBreakTimeCountDown, 1000, context,ch);
                    thirtyMinCountDown.start();
                }
                break;
            case 3:
                if(breakTimerRelative.getVisibility() == View.VISIBLE)
                {
                    breakTimerRelative.setVisibility(View.GONE);
                }

                if (thirtyMinCountDown != null)
                    thirtyMinCountDown.cancel();
                remainingBreakTimeCountDown=0;
                System.out.println("break inside case 3 else part");
                SaveSharedPreference.SaveBreakOrResetCountDownTime(context, remainingBreakTimeCountDown, false,3);
                SaveSharedPreference.SavebreakOrResetStartedUPtime(context, remainingBreakTimeCountDown);
                //Other options
                break;

            case 4:
                //for off duty or sleepBerthTimer

                if (remainingBreakTimeCountDown == 0)
                {

                    // start countdown
                    if (thirtyMinCountDown != null)
                        thirtyMinCountDown.cancel();

                    if ("Passenger".equals(cargo_type))
                    {
                        remainingBreakTimeCountDown = EightHoursToMillis - remainingBreakTimeCountDown;
                    }
                    else
                    {
                        remainingBreakTimeCountDown = TenHoursToMillis - remainingBreakTimeCountDown;
                    }

                    System.out.println("break inside off duty or sleepBerthTimer if part");
                    SaveSharedPreference.SaveBreakOrResetCountDownTime(context,remainingBreakTimeCountDown,true,ch);
                    setLayoutForBreakorReset(msgtext);
                    thirtyMinCountDown = new MyTimer(remainingBreakTimeCountDown, 1000, context,ch);
                    thirtyMinCountDown.start();
                } else {
                    if (thirtyMinCountDown != null)
                        thirtyMinCountDown.cancel();
                    System.out.println("break inside case1 else part");
                    //remainingBreakTimeCountDown = SaveSharedPreference.getBreakOrResetCountDownTimeValue(context);
                    setLayoutForBreakorReset(msgtext);
                    thirtyMinCountDown = new MyTimer(remainingBreakTimeCountDown, 1000, context,ch);
                    thirtyMinCountDown.start();
                }
                break;

        }

    }

    public void setLayoutForBreakorReset(String msg)
    {
        breakTimerRelative.setVisibility(View.VISIBLE);
        txtBreakResetLable.setText(msg);
    }

    @Override
    public <T> void setDataOnView(T data)
    {

    }

    @Override
    public void onClick(View view)
    {
        switch (view.getId())
        {
            case R.id.txtChangeStatus:
                mViewModel.onChangeStatusClickEvent();
                break;

            case R.id.txtEnterException:
                RefreshTableIdInfo();
                if (tableId > 0)
                {
                    Intent intent = new Intent(DriverStatusActivity.this, ExemptionActivity.class).putExtra("tableId", tableId);
                    startActivity(intent);
                }
                else
                {
                    Toast.makeText(this, "No status information found, please choose an appropriate status and continue", Toast.LENGTH_LONG).show();
                }

                //mViewModel.onEnterExceptionClickEvent();
                break;
            case R.id.txtViewLogs:

                mViewModel.onViewLogsClickEvent();
                break;
            case R.id.txtVehicleInspection:
                mViewModel.onVehicleInspectionClickEvent(GetCurrentDateForDB());
                break;
            case R.id.txtDotInspection:
                mViewModel.onDotInspectionClickEvent();
                break;

            case R.id.banner:
                Intent intent1 = new Intent(DriverStatusActivity.this, BluetoothDeviceListActivityPopup.class);
                startActivity(intent1);
                break;

            case R.id.txtLabelCurrentStatus:

                // if (!CheckForCurrentExemptionForCurrentShift("Emergency"))
                if (!SaveSharedPreference.getEmergencyExceptionStatus(context))
                {
                    if (!SaveSharedPreference.getAgriculturalExemptionStatus(context))
                    {
                        GetCurrentStatusFromDatabase(DriverStatusActivity.this);
                        AlertDialog.Builder builderSingle = new AlertDialog.Builder(DriverStatusActivity.this);
                        builderSingle.setTitle("Current Status");
                        final ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(DriverStatusActivity.this, android.R.layout.select_dialog_singlechoice);
                        arrayAdapter.add("Yards Moved");
                        arrayAdapter.add("Personal Conveyance");
                        arrayAdapter.add("On Duty");
                        arrayAdapter.add("Driving");
                        arrayAdapter.add("Off Duty");
                        arrayAdapter.add("Sleep Berth");

                        if (!"Passenger".equals(cargo_type))
                        {
                            arrayAdapter.add("30 Minute Break");
                            arrayAdapter.add("34 HR Restart");
                        }


                        builderSingle.setSingleChoiceItems(arrayAdapter, positionFirstList, new DialogInterface.OnClickListener()
                        {

                            String strName;
                            String  innerString;
                            @Override
                            public void onClick(DialogInterface dialog, int which)
                            {
                                positionFirstList=which;
                                strName = arrayAdapter.getItem(which);

                                if(TMSConstant.DriversStatus.YARD_MOVES.equals(strName) || TMSConstant.DriversStatus.PERSONAL_CONVENCE.equals(strName) )
                                {
                                    //30thAug
                                    if (isInFront)
                                    {
                                        new MaterialDialog.Builder(DriverStatusActivity.this)
                                                .title(strName)
                                                .cancelable(false)
                                                .autoDismiss(false)
                                                .inputRange(0,60)
                                                .input("Add Notes", "", new MaterialDialog.InputCallback()
                                                {
                                                    @Override
                                                    public void onInput(MaterialDialog dialog, CharSequence input)
                                                    {
                                                        notes = input.toString().trim();
                                                        if(notes.matches("[a-zA-Z0-9 ]*"))
                                                        {
                                                            dialog.dismiss();
                                                        }
                                                        else
                                                        {
                                                            Toast.makeText(DriverStatusActivity.this, "Symbols & special characters are not allowed", Toast.LENGTH_SHORT).show();
                                                        }
                                                    }
                                                })
                                                .negativeText("Cancel")
                                                /*.onPositive(new MaterialDialog.SingleButtonCallback()
                                                {
                                                    @Override
                                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                                    {}
                                                })*/
                                                .onNegative(new MaterialDialog.SingleButtonCallback() {
                                                    @Override
                                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                                    {
                                                        dialog.dismiss();
                                                    }
                                                })
                                                .show();
                                    }
                                    //30thAug
                                }

                                if(TMSConstant.DriversStatus.ON_DUTY.equals(strName))
                                {
                                    dialog.dismiss();
                                    AlertDialog.Builder builderInner = new AlertDialog.Builder(context);
                                    builderInner.setTitle("Current Activity ?");
                                    final ArrayAdapter<String> innerArrayAdapter = new ArrayAdapter<String>(context, android.R.layout.select_dialog_singlechoice);
                                    innerArrayAdapter.add("Loading");
                                    innerArrayAdapter.add("Unloading");
                                    innerArrayAdapter.add("Fueling");
                                    innerArrayAdapter.add("Pre-Trip DVIR");
                                    innerArrayAdapter.add("Post-Trip DVIR");
                                    innerArrayAdapter.add("Cargo Inspection");
                                    innerArrayAdapter.add("Roadside Inspection");
                                    innerArrayAdapter.add("Other");

                                    builderInner.setSingleChoiceItems(innerArrayAdapter,innerposition, new DialogInterface.OnClickListener()
                                    {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            innerposition=which;
                                            //strName = arrayAdapter.getItem(which); //10th April 2018

                                        }
                                    }).setNegativeButton("cancel", new DialogInterface.OnClickListener()
                                    {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which)
                                        {
                                            dialog.dismiss();
                                        }
                                    }).setPositiveButton("Save", new DialogInterface.OnClickListener()
                                    {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which)
                                        {
                                            // trial for onduty

                                            if (innerposition == -1)
                                            {
                                                Toast.makeText(DriverStatusActivity.this, "Please select a status from the list", Toast.LENGTH_SHORT).show();
                                                dialog.dismiss();
                                            }
                                            else
                                            {



                                                if (lastStatusStartTime.equals(lastStatusEndTime))
                                                {
                                                    ShowAlert();
                                                }
                                                else
                                                {
                                                    innerString = innerArrayAdapter.getItem(innerposition);


                                                    ///common code used  below if sttus changed
                                                    fetchLocation(context, "status_change");

                                                    SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, strName);
                                                    SaveSharedPreference.SaveDriversSelectedStatus(DriverStatusActivity.this, innerString); //14thNov

//                                             if ("34 HR Restart".equals(strName))
//                                             {
//                                                 SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, "Off Duty");
//                                             }
//                                             else if ("Yards Moved".equals(strName))
//                                             {
//                                                 SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, "On Duty");
//                                             }
//                                             else if ("Personal Conveyance".equals(strName))
//                                             {
//                                                 SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, "Off Duty");
//                                             }
//                                             else
//                                             {
//                                                 SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, strName);
//                                             }

                                                    SaveSharedPreference.StatusChanged(DriverStatusActivity.this, true);
                                                    driver_status_changed = "1";
                                                    System.out.println("Get last status --> " + getLastStatus);


                                                    ShowCountDownForBreakOrReset(3, "");
                                                    if (getLastStatus.equals("34 HR Restart"))
                                                    {
                                                        if (totalShiftHoursForWholeWeek != 0)
                                                        {
                                                            System.out.println("34 hours hos Error");
                                                        }
                                                    }

                                                    if (!"On Duty".equals(getLastStatus))
                                                    {
                                                        getCurrentStatus = "3";
                                                        if (!"Passenger".equals(cargo_type))
                                                        {
                                                            if (SaveSharedPreference.getSleeperBerthStatus(DriverStatusActivity.this) &&
                                                                    longestSleeperBerthHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift <= 600) // tomorrow
                                                            {
                                                                if (longestSleeperBerthHourForPrevRecords < 120)
                                                                {
                                                                    long remainingDayShiftHours = SaveSharedPreference.getRemainingDayShiftHours(DriverStatusActivity.this);
                                                                    SleeperBerthExtension(remainingDayShiftHours);
                                                                    longestSleeperBerthHourForSingleShift = 0;
                                                                    longestSleeperBerthHour = 0;
                                                                    sleeperEligibleCounter = 0;
                                                                }
                                                            }
                                                        }

                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

//                                                 if (lastStatusStartTime.equals(lastStatusEndTime)) {
//                                                     dbLogs.updateStatusOnlyForLastStatus(Integer.valueOf(lastStatusId), "On Duty");
//                                                     Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show();
//
//                                                 } else
//                                                 {
//
//                                                     selectedTime = GetCurrentTime();
//                                                     InsertNewRecord();
//                                                 }
                                                    }

                                                    SaveSharedPreference.SaveCurrentStatus(context, "On Duty");
                                                    txtLabelCurrentStatus.setText(innerString);
                                                    if (innerArrayAdapter.getItem(innerposition).equals("Loading"))
                                                    {
                                                        trip_status_value = "1";
                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                                        LoadingUnloadinggDialog dialog1 = new LoadingUnloadinggDialog();
                                                        dialog1.showDialog(DriverStatusActivity.this, "Loading");
                                                    }

                                                    if (innerArrayAdapter.getItem(innerposition).equals("Unloading"))
                                                    {
                                                        trip_status_value = "3";
                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                                        // LoadingUnloadinggDialog dialog1 = new LoadingUnloadinggDialog();
                                                        //dialog1.showDialog(DriverStatusActivity.this, "Unloading");
                                                    }

                                                    else if (innerArrayAdapter.getItem(innerposition).equals("Fueling"))
                                                    {
                                                        trip_status_value = "5";
                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                            /*FuelingDialog dialog1 = new FuelingDialog();
                                            dialog1.showDialog(context);*/
                                                        Intent intent = new Intent(context, InvokeCameraDialogue.class);
                                                        startActivity(intent);
                                                    }

                                                    else if (innerArrayAdapter.getItem(innerposition).equals("Pre-Trip DVIR"))
                                                    {
                                                        trip_status_value = "11";
                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                                        Toast.makeText(DriverStatusActivity.this, "Activity Status set to " + innerArrayAdapter.getItem(innerposition), Toast.LENGTH_SHORT).show();
                                                    }

                                                    else if (innerArrayAdapter.getItem(innerposition).equals("Post-Trip DVIR"))
                                                    {
                                                        trip_status_value = "12";
                                                        Toast.makeText(DriverStatusActivity.this, "Activity Status set to " + innerArrayAdapter.getItem(innerposition), Toast.LENGTH_SHORT).show();
                                                    }

                                                    else if (innerArrayAdapter.getItem(innerposition).equals("Cargo Inspection"))
                                                    {
                                                        trip_status_value = "13";
                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                                        Toast.makeText(DriverStatusActivity.this, "Activity Status set to " + innerArrayAdapter.getItem(innerposition), Toast.LENGTH_SHORT).show();
                                                    }

                                                    else if (innerArrayAdapter.getItem(innerposition).equals("Roadside Inspection"))
                                                    {
                                                        trip_status_value = "14";
                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                                        Toast.makeText(DriverStatusActivity.this, "Activity Status set to " + innerArrayAdapter.getItem(innerposition), Toast.LENGTH_SHORT).show();
                                                    }

                                                    else
                                                    {
                                                        trip_status_value = "8";
                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                                        Toast.makeText(DriverStatusActivity.this, "Activity Status set to " + innerArrayAdapter.getItem(innerposition), Toast.LENGTH_SHORT).show();
                                                    }
                                                    // dialog.dismiss();


//                                             if (lastStatusStartTime.equals(lastStatusEndTime)) {
//
//                                                 Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show();
//                                                 dbLogs.UpdateUploadLogsStatusForSameTime(getCurrentStatus, trip_status_value);
//                                             } else
                                                    {
                                                        selectedTime = GetCurrentTime();
                                                        InsertNewRecord("","");
                                                        prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                        AfterResponseConditionCheckForDriverStatus(context);

                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

                                                        if(innerArrayAdapter.getItem(innerposition).equals("Pre-Trip DVIR") || innerArrayAdapter.getItem(innerposition).equals("Post-Trip DVIR") )
                                                        {
                                                            mViewModel.onVehicleInspectionClickEvent(GetCurrentDateForDB());
                                                        }


                                                    }
                                                    dialog.dismiss();

                                                }
                                            }
                                        }
                                    });
                                    builderInner.show();

                                }//if onduty ends



                            }
                        }).setNegativeButton("cancel", new DialogInterface.OnClickListener()
                        {
                            @Override
                            public void onClick(DialogInterface dialog, int which)
                            {
                                dialog.dismiss();
                            }
                        }).setPositiveButton("Save", new DialogInterface.OnClickListener()
                        {

                            @Override
                            public void onClick(DialogInterface dialog, int which)
                            {


                                if (positionFirstList == -1)
                                {
                                    Toast.makeText(DriverStatusActivity.this, "Please select a status from the list", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                }
                                else {
                                    strName = arrayAdapter.getItem(positionFirstList);
                                    if (TMSConstant.DriversStatus.ON_DUTY.equals(strName)) {
                                        positionFirstList=-1;

                                        dialog.dismiss();
                                    }
                                    else{


                                        if (lastStatusStartTime.equals(lastStatusEndTime)) {
                                            ShowAlert();

                                        } else {

                                            txtLabelCurrentStatus.setText(strName);


                                            fetchLocation(context, "status_change");
                                            //currentStatus = strName;

                                            SaveSharedPreference.SaveDriversSelectedStatus(DriverStatusActivity.this, strName); //14thNov

                                            if ("34 HR Restart".equals(strName)) {
                                                SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, "Off Duty");
                                            } else if ("Yards Moved".equals(strName)) {
                                                SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, "On Duty");
                                            } else if ("Personal Conveyance".equals(strName)) {
                                                SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, "Off Duty");
                                            } else {
                                                SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, strName);
                                            }


                                            SaveSharedPreference.StatusChanged(DriverStatusActivity.this, true);
                                            driver_status_changed = "1";
                                            System.out.println("Get last status --> " + getLastStatus);



                                            if (strName.equals("Yards Moved")) {
                                                ShowCountDownForBreakOrReset(3, "");
                                                if (getLastStatus.equals("34 HR Restart")) {
                                                    if (totalShiftHoursForWholeWeek != 0) {
                                                        System.out.println("34 hours hos Error");
                                                    }
                                                }

                                                if (!"Yards Moved".equals(getLastStatus))
                                                {
                                                    if ("0".equals(SaveSharedPreference.getYards_moved_status(context))) //25th June 2019
                                                    {
                                                        getCurrentStatus = "3";
                                                        trip_status_value = "6";

                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

                                                        if (!"Passenger".equals(cargo_type))
                                                        {
                                                            if (SaveSharedPreference.getSleeperBerthStatus(DriverStatusActivity.this) &&
                                                                    longestSleeperBerthHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift <= 600) // tomorrow
                                                            {
                                                                if (longestSleeperBerthHourForPrevRecords < 120) {
                                                                    long remainingDayShiftHours = SaveSharedPreference.getRemainingDayShiftHours(DriverStatusActivity.this);
                                                                    SleeperBerthExtension(remainingDayShiftHours);
                                                                    longestSleeperBerthHourForSingleShift = 0;
                                                                    longestSleeperBerthHour = 0;
                                                                    sleeperEligibleCounter = 0;
                                                                }
                                                            }
                                                        }

                                                        new MaterialDialog.Builder(DriverStatusActivity.this)
                                                                .content("Time will be logged as On Duty not Driving for all Yard Moves")
                                                                .positiveText("OK")
                                                                .show();


//                                        if (lastStatusStartTime.equals(lastStatusEndTime))
//                                        {
//                                            dbLogs.updateStatusOnlyForLastStatus(Integer.valueOf(lastStatusId), "On Duty");
//                                            Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show();
//                                            dbLogs.UpdateUploadLogsStatusForSameTime(getCurrentStatus,trip_status_value);
//                                        }
//                                        else
                                                        {
                                                            selectedTime = GetCurrentTime();
                                                            InsertNewRecord(notes, "not mentioned");
                                                            notes = "";
                                                            prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                            AfterResponseConditionCheckForDriverStatus(context);
                                                        }
                                                    }
                                                    else
                                                    {
                                                        new MaterialDialog.Builder(DriverStatusActivity.this)
                                                                .content("You are not allowed to take Yards Moved, please contact your admin to get this feature")
                                                                .positiveText("OK")
                                                                .show();

                                                        txtLabelCurrentStatus.setText(GetCurrentStatusFromDatabase(context));
                                                        SaveSharedPreference.SaveDriversSelectedStatus(context, GetCurrentStatusFromDatabase(context));
                                                        SaveSharedPreference.SaveCurrentStatus(context, GetCurrentStatusFromDatabase(context));
                                                    }
                                                }
                                            } else if (strName.equals("Personal Conveyance")) {
                                                ShowCountDownForBreakOrReset(3, "");
                                                if (getLastStatus.equals("34 HR Restart")) {
                                                    if (totalShiftHoursForWholeWeek != 0) {
                                                        System.out.println("34 hours hos Error");
                                                    }
                                                }

                                                if (!"Personal Conveyance".equals(getLastStatus))
                                                {
                                                    if ("0".equals(SaveSharedPreference.getPersonal_conveyance_status(context)))//25th June 2019
                                                    {
                                                        if (dbLogs.getProfilesCount() > 0) //15thDec
                                                        {
                                                            getCurrentStatus = "1";
                                                            trip_status_value = "7";

                                                            SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

                                                            new MaterialDialog.Builder(DriverStatusActivity.this)
                                                                    .content("All miles driven are recorded, regardless of the status the driver has selected. However, when the personal conveyance status is selected (as allowed and configured by the motor carrier), the CMV’s location is recorded with a lower level of precision (i.e., an approximate 10-mile radius). Personal conveyance will be reflected on the ELD using a different style line (such as dashed or dotted line).")
                                                                    .positiveText("OK")
                                                                    .show();

//                                            if (lastStatusStartTime.equals(lastStatusEndTime))
//                                            {
//                                                dbLogs.updateStatusOnlyForLastStatus(Integer.valueOf(lastStatusId), "Off Duty");
//                                                Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show();
//                                                dbLogs.UpdateUploadLogsStatusForSameTime(getCurrentStatus,trip_status_value);
//                                            }
//                                            else
                                                            {
                                                                selectedTime = GetCurrentTime();
                                                                InsertNewRecord(notes, "not mentioned");
                                                                notes = "";
                                                                prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                                AfterResponseConditionCheckForDriverStatus(context);
                                                            }
                                                        }
                                                    }
                                                    else
                                                    {
                                                        new MaterialDialog.Builder(DriverStatusActivity.this)
                                                                .content("You are not allowed to take Personal Conveyance, please contact your admin to get this feature")
                                                                .positiveText("OK")
                                                                .show();
                                                        txtLabelCurrentStatus.setText(GetCurrentStatusFromDatabase(context));
                                                        SaveSharedPreference.SaveDriversSelectedStatus(context, GetCurrentStatusFromDatabase(context));
                                                        SaveSharedPreference.SaveCurrentStatus(context, GetCurrentStatusFromDatabase(context));
                                                    }
                                                }
                                            } else if (strName.equals("Off Duty")) {
                                                ShowCountDownForBreakOrReset(3, "");
                                                if (getLastStatus.equals("34 HR Restart")) {
                                                    if (totalShiftHoursForWholeWeek != 0) {
                                                        System.out.println("34 hours hos Error");
                                                    }
                                                }

                                                if (!"Off Duty".equals(getLastStatus)) {
                                                    if (dbLogs.getProfilesCount() > 0) {
                                                        getCurrentStatus = "1";
                                                        trip_status_value = "8";

                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

                                                        remainingBreakTimeCountDown = 0;
                                                        ShowCountDownForBreakOrReset(4, TMSConstant.OFF_SLEEP_BERTH_TIME);
                                                        SaveSharedPreference.SavebreakOrResetStartedUPtime(context, System.currentTimeMillis());

//                                            if (lastStatusStartTime.equals(lastStatusEndTime))
//                                            {
//                                                dbLogs.updateStatusOnlyForLastStatus(Integer.valueOf(lastStatusId), "Off Duty");
//                                                Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show();
//                                                dbLogs.UpdateUploadLogsStatusForSameTime(getCurrentStatus,trip_status_value);
//                                            }
//                                            else
                                                        {
                                                            selectedTime = GetCurrentTime();
                                                            InsertNewRecord("","");
                                                            prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                            AfterResponseConditionCheckForDriverStatus(context);

                                                        }
                                                    }

                                                }
                                            } else if (strName.equals("Sleep Berth")) {
                                                ShowCountDownForBreakOrReset(3, "");
                                                if (totalShiftHoursForWholeWeek != 0) {
                                                    System.out.println("34 hours hos Error");
                                                }

                                                if (!"Sleep Berth".equals(getLastStatus)) {
                                                    getCurrentStatus = "4";
                                                    trip_status_value = "8";

                                                    SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

                                                    //askForOnDutyDialogueTimer.cancel();
                                                    //askForOnDutyDialogueTimer.purge();

                                                    //insertOnDutyRecordAfterOneMinuteTimer.cancel();
                                                    //insertOnDutyRecordAfterOneMinuteTimer.purge();

                                                    //shiftTimeRemaining = SaveSharedPreference.getShiftTimerValue(DriverStatusActivity.this);

                                                    if(!"Passenger".equals(cargo_type))
                                                    {
                                                        shiftTimeRemaining = CalculateRemainingShiftHours(context);
                                                        if (shiftTimeRemaining >= 28800000)
                                                        {
                                                            if (sleeperEligibleCounter == 0)
                                                            {
                                                                SaveSharedPreference.SleeperBerthStatus(DriverStatusActivity.this, true);

                                                                SaveSharedPreference.SleeperBerthEnabledData(DriverStatusActivity.this,
                                                                        CalculateRemainingDrivingHoursOnClick(context),
                                                                        CalculateRemainingShiftHours(context));
                                                                sleeperEligibleCounter++;
                                                            }
                                        /*SaveSharedPreference.SleeperBerthEnabledData(DriverStatusActivity.this,
                                                SaveSharedPreference.getShiftDrivingTimerValue(DriverStatusActivity.this),
                                                SaveSharedPreference.getShiftTimerValue(DriverStatusActivity.this));*/
                                                        }
                                                    }



                                                    if (dbLogs.getProfilesCount() > 0) {
                                                        remainingBreakTimeCountDown = 0;
                                                        ShowCountDownForBreakOrReset(4, TMSConstant.OFF_SLEEP_BERTH_TIME);
                                                        SaveSharedPreference.SavebreakOrResetStartedUPtime(context, System.currentTimeMillis());

//                                            if (lastStatusStartTime.equals(lastStatusEndTime))
//                                            {
//                                                dbLogs.updateStatusOnlyForLastStatus(Integer.valueOf(lastStatusId), "Sleep Berth");
//                                                Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show();
//                                                dbLogs.UpdateUploadLogsStatusForSameTime(getCurrentStatus,trip_status_value);
//                                            }
//                                            else
                                                        {
                                                            selectedTime = GetCurrentTime();
                                                            InsertNewRecord("","");
                                                            prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                            AfterResponseConditionCheckForDriverStatus(context);

                                                        }
                                                    }

                                                }
                                            } else if (strName.equals("Driving")) {
                                                ShowCountDownForBreakOrReset(3, "");
                                                System.out.println("Inside Driving Case --> ");
                                                if (getLastStatus.equals("34 HR Restart")) {
                                                    if (totalShiftHoursForWholeWeek != 0) {
                                                        System.out.println("34 hours hos Error");
                                                    }
                                                }
                                                if (!"Driving".equals(getLastStatus)) {
                                                    getCurrentStatus = "2";
                                                    trip_status_value = "2";

                                                    SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

                                                    if (!"Passenger".equals(cargo_type))
                                                    {
                                                        if (SaveSharedPreference.getSleeperBerthStatus(DriverStatusActivity.this) &&
                                                                longestSleeperBerthHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift <= 600) // tomorrow
                                                        {
                                                            if (longestSleeperBerthHourForPrevRecords < 120) {
                                                                long remainingDayShiftHours = SaveSharedPreference.getRemainingDayShiftHours(DriverStatusActivity.this);
                                                                SleeperBerthExtension(remainingDayShiftHours);
                                                                longestSleeperBerthHourForSingleShift = 0;
                                                                longestSleeperBerthHour = 0;
                                                                sleeperEligibleCounter = 0;
                                                            }

                                                        }
                                                    }

                                                    System.out.println("bh inside driving : totalShiftHours==" + totalShiftHours);
                                                    System.out.println("bh inside driving : totalShiftTime==" + totalShiftTime);

//                                        if (lastStatusStartTime.equals(lastStatusEndTime))
//                                        {
//                                            dbLogs.updateStatusOnlyForLastStatus(Integer.valueOf(lastStatusId), "Driving");
//                                            Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show();
//                                            dbLogs.UpdateUploadLogsStatusForSameTime(getCurrentStatus,trip_status_value);
//                                        }
//                                        else
                                                    {
                                                        selectedTime = GetCurrentTime();
                                                        System.out.println("Inserting New Driving Record from else");
                                                        InsertNewRecord("","");

                                                        prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                        AfterResponseConditionCheckForDriverStatus(context);
                                                    }
                                                }
                                            } else if (strName.equals("30 Minute Break")) {
                                                if (getLastStatus.equals("34 HR Restart")) {
                                                    if (totalShiftHoursForWholeWeek != 0) {
                                                        System.out.println("34 hours hos Error");
                                                    }
                                                }
                                                if (!"30 Minute Break".equals(getLastStatus)) {
                                                    if (dbLogs.getProfilesCount() > 0) {
                                                        if (!CheckForCurrentExemptionForCurrentShift("100 mile radius")) {
                                                            txtBreakStatus.setText("N/A");
                                                            getCurrentStatus = "5";
                                                            trip_status_value = "9";

                                                            SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

                                                            remainingBreakTimeCountDown = 0;
                                                            ShowCountDownForBreakOrReset(1, TMSConstant.THIRTY_MIN_BREAK);
                                                            SaveSharedPreference.SavebreakOrResetStartedUPtime(context, System.currentTimeMillis());

//                                                if (lastStatusStartTime.equals(lastStatusEndTime))
//                                                {
//                                                    dbLogs.updateStatusOnlyForLastStatus(Integer.valueOf(lastStatusId), "30 Minute Break");
//                                                    Toast.makeText(context, "Status Updated", Toast.LENGTH_SHORT).show();
//                                                    dbLogs.UpdateUploadLogsStatusForSameTime(getCurrentStatus,trip_status_value);
//                                                }
//                                                else
                                                            {
                                                                selectedTime = GetCurrentTime();
                                                                InsertNewRecord("","");

                                                                prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                                AfterResponseConditionCheckForDriverStatus(context);
                                                            }
                                                        }
                                                        else
                                                        {
                                                            txtLabelCurrentStatus.setText(getLastStatus);
                                                            Toast.makeText(DriverStatusActivity.this, "You cannot opt for 30 Minute Break with Hundred Mile Radius Selected as Exemption", Toast.LENGTH_LONG).show();
                                                        }

                                                    }

                                                }
                                            } else if (strName.equals("34 HR Restart")) {
                                                if (!"34 HR Restart".equals(getLastStatus)) {
                                                    if (dbLogs.getProfilesCount() > 0) {
                                                        getCurrentStatus = "1";
                                                        trip_status_value = "8";

                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);

                                                        remainingBreakTimeCountDown = 0;
                                                        ShowCountDownForBreakOrReset(2, TMSConstant.THIRTY_FOUR_HOUR_BREAK);
                                                        SaveSharedPreference.SavebreakOrResetStartedUPtime(context, System.currentTimeMillis());

                                                        {
                                                            selectedTime = GetCurrentTime();
                                                            InsertNewRecord("","");

                                                            prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                            AfterResponseConditionCheckForDriverStatus(context);
                                                        }
                                                    }
                                                }
                                            }
                                            //SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value); //1stFeb changed because value of these variables weren't updating at times
                                        }
                                    } //ondutyelse here
                                }
                            }
                        });
                        builderSingle.show();
                    }
                    else
                    {
                        /*if (isInFront)
                        {
                            new MaterialDialog.Builder(context)
                                    .content("You cannot change your status with Agricultural Exemption enabled, please disable it from the Enter Exemptions option")
                                    .positiveText("Ok")
                                    .onPositive(new MaterialDialog.SingleButtonCallback() {
                                        @Override
                                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                        {
                                            dialog.dismiss();
                                        }
                                    })
                                    .show();
                        }*/


                        GetCurrentStatusFromDatabase(DriverStatusActivity.this);
                        AlertDialog.Builder builderSingle = new AlertDialog.Builder(DriverStatusActivity.this);
                        builderSingle.setTitle("Agricultural Exemption");
                        final ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(DriverStatusActivity.this, android.R.layout.select_dialog_singlechoice);
                        arrayAdapter.add("AGEx-Loading");
                        arrayAdapter.add("AGEx-Unloading");
                        arrayAdapter.add("AGEx-Fueling");
                        arrayAdapter.add("AGEx-Cargo Inspection");
                        arrayAdapter.add("AGEx-Roadside Inspection");

                        builderSingle.setSingleChoiceItems(arrayAdapter, positionFirstList, new DialogInterface.OnClickListener()
                        {
                            String strName;
                            String  innerString;
                            @Override
                            public void onClick(DialogInterface dialog, int which)
                            {
                                positionFirstList=which;
                                strName = arrayAdapter.getItem(which);

                                //if(TMSConstant.DriversStatus.ON_DUTY.equals(strName))
                                //if onduty ends
                            }
                        }).setNegativeButton("cancel", new DialogInterface.OnClickListener()
                        {
                            @Override
                            public void onClick(DialogInterface dialog, int which)
                            {
                                dialog.dismiss();
                            }
                        }).setPositiveButton("Save", new DialogInterface.OnClickListener()
                        {
                            @Override
                            public void onClick(DialogInterface dialog, int which)
                            {
                                if (positionFirstList == -1)
                                {
                                    Toast.makeText(DriverStatusActivity.this, "Please select a status from the list", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                }
                                else
                                {
                                    strName = arrayAdapter.getItem(positionFirstList);
                                    if (TMSConstant.DriversStatus.ON_DUTY.equals(strName))
                                    {
                                        positionFirstList=-1;

                                        dialog.dismiss();
                                    }
                                    else
                                    {
                                        if (lastStatusStartTime.equals(lastStatusEndTime))
                                        {
                                            ShowAlert();
                                        }
                                        else
                                        {
                                            txtLabelCurrentStatus.setText(strName);
                                            fetchLocation(context, "status_change");

                                            SaveSharedPreference.SaveDriversSelectedStatus(DriverStatusActivity.this, strName); //14thNov
                                            SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, strName);
                                            SaveSharedPreference.StatusChanged(DriverStatusActivity.this, true);
                                            driver_status_changed = "1";

                                            if (strName.equals("AGEx-Loading"))
                                            {
                                                ShowCountDownForBreakOrReset(3, "");

                                                if (!"AGEx-Loading".equals(getLastStatus))
                                                {
                                                    getCurrentStatus = "3";
                                                    trip_status_value = "1";

                                                    SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);
                                                    selectedTime = GetCurrentTime();
                                                    InsertNewRecord("","");
                                                    prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                    AfterResponseConditionCheckForDriverStatus(context);

                                                    SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                                    LoadingUnloadinggDialog dialog1 = new LoadingUnloadinggDialog();
                                                    dialog1.showDialog(DriverStatusActivity.this, "Loading");

                                                }
                                            }
                                            else if (strName.equals("AGEx-Unloading"))
                                            {
                                                ShowCountDownForBreakOrReset(3, "");

                                                if (!"AGEx-Unloading".equals(getLastStatus))
                                                {
                                                    getCurrentStatus = "3";
                                                    trip_status_value = "3";

                                                    SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);
                                                    selectedTime = GetCurrentTime();
                                                    InsertNewRecord("","");
                                                    prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                    AfterResponseConditionCheckForDriverStatus(context);
                                                }
                                            }
                                            else if (strName.equals("AGEx-Fueling"))
                                            {
                                                ShowCountDownForBreakOrReset(3, "");

                                                if (!"AGEx-Fueling".equals(getLastStatus))
                                                {
                                                    getCurrentStatus = "3";
                                                    trip_status_value = "5";

                                                    SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);
                                                    selectedTime = GetCurrentTime();
                                                    InsertNewRecord("","");
                                                    prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                    AfterResponseConditionCheckForDriverStatus(context);

                                                    SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, "3", trip_status_value);
                                                    Intent intent = new Intent(context, InvokeCameraDialogue.class);
                                                    startActivity(intent);
                                                }
                                            }
                                            else if (strName.equals("AGEx-Cargo Inspection"))
                                            {
                                                ShowCountDownForBreakOrReset(3, "");

                                                if (!"AGEx-Cargo Inspection".equals(getLastStatus))
                                                {
                                                    getCurrentStatus = "3";
                                                    trip_status_value = "13";

                                                    SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);
                                                    selectedTime = GetCurrentTime();
                                                    InsertNewRecord("","");
                                                    prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                    AfterResponseConditionCheckForDriverStatus(context);
                                                }
                                            }
                                            else if (strName.equals("AGEx-Roadside Inspection"))
                                            {
                                                ShowCountDownForBreakOrReset(3, "");

                                                if (!"AGEx-Roadside Inspection".equals(getLastStatus))
                                                {
                                                    if (dbLogs.getProfilesCount() > 0) //15thDec
                                                    {
                                                        getCurrentStatus = "3";
                                                        trip_status_value = "14";

                                                        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);
                                                        selectedTime = GetCurrentTime();
                                                        InsertNewRecord("","");
                                                        prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                                                        AfterResponseConditionCheckForDriverStatus(context);
                                                    }
                                                }
                                            }
                                        }
                                    } //ondutyelse here
                                }
                            }
                        });
                        builderSingle.show();
                    }
                }
                else
                {
                    txtLabelCurrentStatus.setText("Emergency");
                    if (isInFront)
                    {
                        new MaterialDialog.Builder(context)
                                .content("You cannot change your status with Emergency Exemption enabled, please disable it from the Enter Exemptions option")
                                .positiveText("Ok")
                                .onPositive(new MaterialDialog.SingleButtonCallback()
                                {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                    {
                                        dialog.dismiss();
                                    }
                                })
                                .show();
                    }
                }
                break;
        }

        if (view == startShift)
        {

        }

        String currentShift = dbLogs.GetMaxShiftCount();
        System.out.println("Data --> "+currentShift);

    }

    public void InsertNewRecord(String comments, String locationComment)
    {
        timeValue = GetCurrentTimeStringFormat();
        dateValue = GetCurrentDate();
        dateValueDB = GetCurrentDateForDB();
        String end_time = GetCurrentDate();

        driver_status_changed = "1";

        String endDateForDB = GetCurrentDateForDB();
        String timeForDB = GetCurrentTimeStringFormatForDB()+":00";

        String startTimeForDB = formatter.format(selectedTime).replace(".",":");
        startTimeForDB = startTimeForDB+":00";

        final Cursor weekCursor = dbLogs.getOnlySelectedWeekRecords(String.valueOf(SaveSharedPreference.getWeekCounter(context)));
        if (weekCursor.getCount() == 0)
        {
            SaveSharedPreference.SaveStartTimeForNoOfDaysPassedCalculation(context, dateValue, formatter.format(selectedTime));
        }
        weekCursor.close();

        //if (Float.valueOf(getOdoMeterReading) <= 0.0)
        //{
//        final Cursor cursor = dbLogs.getOdometerValuaFromDB();
//        if (cursor != null)
//        {
//            while (cursor.moveToNext())
//            {
//                getOdoMeterReading = cursor.getString(cursor.getColumnIndex("current_odometer_reading"));
//            }
//            cursor.close();
//        }
        //}
/////////////////////////////////////////////////////////////////////for csv belwo data needed///////////////

        String selectedStatus=SaveSharedPreference.getDriversSelectedStatus(context);
        String csvDbData=getCSVdbModelForInsert(selectedStatus, comments, "InsertNewRecord",locationComment); //InsertNewRcord

        if(dbLogs.insertNewTmsRecord333(SaveSharedPreference.retrieveCurrentStatus(context),dateValue,
                formatter.format(selectedTime), end_time, GetCurrentTimeStringFormat(),""+SaveSharedPreference.getDayCount(DriverStatusActivity.this),
                ""+SaveSharedPreference.getWeekCounter(context),
                "", "", endDateForDB +" "+timeForDB, dateValueDB+" "+startTimeForDB, total_engine_hrs, odometerFinalReading, state, city,csvDbData))
        {
            //update sequence value from squence table whiich is auto increamented value ;
            dbLogs.updateSequenceValue();
            DriverStatusActivity.this.runOnUiThread(new Runnable()
            {
                public void run()
                {
                    Toast.makeText(getApplicationContext(), SaveSharedPreference.retrieveCurrentStatus(context)+" Record Inserted", Toast.LENGTH_SHORT).show();
                }
            });

            dbLogs.insertIntoTmsRecordCopy333(SaveSharedPreference.retrieveCurrentStatus(context),dateValue,
                    formatter.format(selectedTime), end_time, GetCurrentTimeStringFormat(),""+SaveSharedPreference.getDayCount(DriverStatusActivity.this),
                    ""+SaveSharedPreference.getWeekCounter(context),
                    "", "", endDateForDB +" "+timeForDB, dateValueDB+" "+startTimeForDB, total_engine_hrs, odometerFinalReading, state, city,csvDbData);
        }
        else
        {
            Toast.makeText(getApplicationContext(), "Could not Insert Record", Toast.LENGTH_SHORT).show();
        }

        DriverStatusActivity.this.runOnUiThread(new Runnable()
        {
            public void run()
            {
                Toast.makeText(getApplicationContext(), "Tms New Record Added Successfully", Toast.LENGTH_SHORT).show();
            }
        });

        if (ViewLogCreated)
        {
            ViewLogActivity logActivity;
            logActivity = new ViewLogActivity();
            logActivity.RetrieveAllStatusesForGraph(DriverStatusActivity.this);
            ViewLogActivity.mChart.invalidate();
        }
        //}
    }

    public void CalculateHos(Context context)
    {
        String startDate = "";
        String status = "";
        String endDate = "";
        String startTime = "";
        String endTime = "";
        String startDateTimeForDB = "";
        String endDateTimeForDB = "";
        String exemptionName = "";
        String errorHos = "";
        String engineHours = "";
        String odoReading = "";
        String stateFromDb = "";
        String cityFromDb = "";
        //timeValue = "";
        xdBreakCounter = 0;
        offsleepforbreak = 0;
        offDutyPlusSleeperBerth=0;
        continusOffDutyCounter = 0;
        continousDrivingCounterHos = 0;
        continusSleeperBerthCounter = 0;
        continuous34HourRestartCounter = 0;
        continuous30MinuteBreakCounter = 0;
        longestDrivingHoursForConsecutiveRecordsHos = 0;
        totalDutyHoursForLastSevenDaysGlobal = 0;
        String idValue="";
        long TotalOnDuty = 0, TotalSleepBerth = 0, TotalThirtyMinuteBreak = 0, TotalDriving = 0, TotalOffDuty = 0
                , TotalShiftHours = 0, Total34HourRestart = 0, totalDutyHoursForLastSevenDays = 0;
        DBLogs dblogs = new DBLogs(context);
        int currentShiftNumber = SaveSharedPreference.getDayCount(DriverStatusActivity.this);
        System.out.println("currentShiftNumber --> "+currentShiftNumber);
        final Cursor cursor = dblogs.getOnlySelectedShiftRecords(String.valueOf(currentShiftNumber));
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                idValue = cursor.getString(cursor.getColumnIndex("_id"));
                status = cursor.getString(cursor.getColumnIndex("status"));
                startDate = cursor.getString(cursor.getColumnIndex("start_date"));
                endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                endTime = cursor.getString(cursor.getColumnIndex("end_time"));
                startDateTimeForDB = cursor.getString(cursor.getColumnIndex("start_date_time"));
                endDateTimeForDB = cursor.getString(cursor.getColumnIndex("date_time"));
                endTimeValueLatestInDbFormat = endDateTimeForDB;
                exemptionName = cursor.getString(cursor.getColumnIndex("exemption_name"));
                errorHos = cursor.getString(cursor.getColumnIndex("error_hos"));
                engineHours = cursor.getString(cursor.getColumnIndex("engine_hours"));
                odoReading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                stateFromDb = cursor.getString(cursor.getColumnIndex("state"));
                cityFromDb = cursor.getString(cursor.getColumnIndex("city"));


                if (status.equals("On Duty") || status.equals("Yards Moved"))
                {
                    continusOffDutyCounter = 0;
                    continousDrivingCounterHos = 0;
                    continusSleeperBerthCounter = 0;
                    continuous34HourRestartCounter = 0;
                    continuous30MinuteBreakCounter = 0;
                    continuousOffSleeperBerthCounter = 0;
                    longestDrivingHoursForConsecutiveRecordsHos = 0;
                    long onDutyDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalOnDuty += onDutyDiff;

                    longestOffDutyPlusSleeperBerth = 0;
                    continuousOffSleeperBerthCounter = 0;
                    LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
                    offDutyPlusSleeperBerth = 0;
                }

                else if (status.equals("Sleep Berth"))
                {
                    continusOffDutyCounter = 0;
                    continousDrivingCounterHos = 0;
                    continuous34HourRestartCounter = 0;
                    continuous30MinuteBreakCounter = 0;
                    longestDrivingHoursForConsecutiveRecordsHos = 0;

                    sleeperBerthDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalSleepBerth += sleeperBerthDiff;

                    if (continusSleeperBerthCounter == 0)
                    {
                        //first time assigns hrs
                        getLongestSleeperBerthHourForConsecutiveRecords = sleeperBerthDiff;
                    }

                    if(Integer.valueOf(idValue) > 1)
                    {
                        final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
                        if (previousRecordCursor != null)
                        {
                            while (previousRecordCursor.moveToNext())
                            {
                                String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                                if ("Sleep Berth".equals(status1))
                                {
                                    String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                                    String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                                    if (continusSleeperBerthCounter == 1)
                                    {
                                        startDateOfTheFirstConsecutiveRecord = startDate1;
                                        startTimeOfTheFirstConsecutiveRecord = startTime1;
                                    }

                                    getLongestSleeperBerthHourForConsecutiveRecords = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                                    System.out.print("getLongestSleeperBerthHourForConsecutiveRecords --> "+getLongestSleeperBerthHourForConsecutiveRecords);
                                }
                            }
                            previousRecordCursor.close();
                        }
                    }

                    if (sleeperBerthDiff > longestSleeperBerthHour)
                    {
                        longestSleeperBerthHour = sleeperBerthDiff;
                        longestSleeperBerthHourForSingleShift = sleeperBerthDiff;
                    }
                    if (continusSleeperBerthCounter > 0)
                    {
                        if (getLongestSleeperBerthHourForConsecutiveRecords > longestSleeperBerthHourForSingleShift)
                        {
                            longestSleeperBerthHourForSingleShift = getLongestSleeperBerthHourForConsecutiveRecords;
                        }
                    }
                    //if (longestSleeperBerthHour > 120) //Pre Covid19
                    if (longestSleeperBerthHour > 180)// post covid 19
                    {
                        SaveSharedPreference.MinTwoHourSleeperBerth(DriverStatusActivity.this, true);
                    }

                    continusSleeperBerthCounter++;
                    CalculateOffSleeperBerth(status, idValue, endDateTimeForDB, startDate, startTime, endDate, endTime);
                }

                else if(status.equals("30 Minute Break"))
                {
                    continusOffDutyCounter = 0;
                    continousDrivingCounterHos = 0;
                    continusSleeperBerthCounter = 0;
                    continuous34HourRestartCounter = 0;
                    continuousOffSleeperBerthCounter = 0;
                    longestDrivingHoursForConsecutiveRecordsHos = 0;

                    long timeDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalThirtyMinuteBreak += timeDiff;

                    /////////////////////

                    if (continuous30MinuteBreakCounter == 0)
                    {
                        //first time assigns hrs
                        longest30MinuteBreakForConsecutiveRecords = timeDiff;
                    }

                    if(Integer.valueOf(idValue) > 1)
                    {
                        final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
                        if (previousRecordCursor != null)
                        {
                            while (previousRecordCursor.moveToNext())
                            {
                                String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                                if ("30 Minute Break".equals(status1))
                                {
                                    String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                                    String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));


                                    if (continuous30MinuteBreakCounter == 1)
                                    {
                                        startDateOfTheFirstConsecutiveRecord = startDate1;
                                        startTimeOfTheFirstConsecutiveRecord = startTime1;
                                    }
                                    longest30MinuteBreakForConsecutiveRecords = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                                    System.out.print("longest30MinuteBreakForConsecutiveRecords --> "+longest30MinuteBreakForConsecutiveRecords);
                                }
                            }
                            previousRecordCursor.close();
                        }
                    }

                    ///////////////////

                    if (timeDiff > breakHours)
                    {
                        breakHours = timeDiff;
                        if (breakHours >= 30)
                        {
                            TotalThirtyMinuteBreak = breakHours;
                        }
                    }

                    if (continuous30MinuteBreakCounter > 0)
                    {
                        // if this counter is true then only assigns longest consecutive hrs
                        breakHours = longest30MinuteBreakForConsecutiveRecords;
                    }

                    continuous30MinuteBreakCounter++;

                    longestOffDutyPlusSleeperBerth = 0;
                    continuousOffSleeperBerthCounter = 0;
                    LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
                    offDutyPlusSleeperBerth = 0;
                }

                else if (status.equals("Driving"))
                {
                    continusOffDutyCounter = 0;
                    continusSleeperBerthCounter = 0;
                    continuous34HourRestartCounter = 0;
                    continuous30MinuteBreakCounter = 0;
                    continuousOffSleeperBerthCounter = 0;

                    long drivingHourDiffHos = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    System.out.println("Driving drivingHourDiff --> "+drivingHourDiffHos);
                    TotalDriving += drivingHourDiffHos;

                    /////////////////////

                    System.out.println("continousDrivingCounterHos --> "+continousDrivingCounterHos);
                    if (continousDrivingCounterHos == 0)
                    {
                        //first time assigns hrs
                        longestDrivingHoursForConsecutiveRecordsHos = drivingHourDiffHos;
                    }

                    if(Integer.valueOf(idValue) > 1)
                    {
                        final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
                        if (previousRecordCursor != null)
                        {
                            while (previousRecordCursor.moveToNext())
                            {
                                String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                                if ("Driving".equals(status1))
                                {
                                    String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                                    String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));


                                    if (continousDrivingCounterHos == 1)
                                    {
                                        startDateOfTheFirstConsecutiveRecord = startDate1;
                                        startTimeOfTheFirstConsecutiveRecord = startTime1;
                                    }

                                    longestDrivingHoursForConsecutiveRecordsHos = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);

                                    System.out.print("longestDrivingHoursForConsecutiveRecordsHos --> "+longestDrivingHoursForConsecutiveRecordsHos);
                                }
                            }
                            previousRecordCursor.close();
                        }
                    }

                    if (drivingHourDiffHos > longestDrivingHoursHos)
                    {
                        longestDrivingHoursHos = drivingHourDiffHos;
                    }

                    if (continousDrivingCounterHos > 0)
                    {
                        if (longestDrivingHoursForConsecutiveRecordsHos > longestDrivingHoursHos)
                        {
                            longestDrivingHoursHos = longestDrivingHoursForConsecutiveRecordsHos;
                        }
                    }
                    continousDrivingCounterHos++;

                    longestOffDutyPlusSleeperBerth = 0;
                    continuousOffSleeperBerthCounter = 0;
                    LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
                    offDutyPlusSleeperBerth = 0;
                }

                else if ("Off Duty".equals(status))
                {
                    continousDrivingCounterHos = 0;
                    continusSleeperBerthCounter = 0;
                    continuous34HourRestartCounter = 0;
                    continuous30MinuteBreakCounter = 0;
                    longestDrivingHoursForConsecutiveRecordsHos = 0;
                    //TotalOffDuty += CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    long timeDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalOffDuty += timeDiff;

                    if (continusOffDutyCounter == 0)
                    {
                        //first time assigns hrs
                        longestOffDutyHoursForConsecutiveRecords = timeDiff;
                    }

                    if(Integer.valueOf(idValue) > 1)
                    {
                        final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
                        if (previousRecordCursor != null)
                        {
                            while (previousRecordCursor.moveToNext())
                            {
                                String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                                if ("Off Duty".equals(status1))
                                {
                                    String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                                    String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));


                                    if (continusOffDutyCounter == 1)
                                    {
                                        startDateOfTheFirstConsecutiveRecord = startDate1;
                                        startTimeOfTheFirstConsecutiveRecord = startTime1;
                                    }
                                    longestOffDutyHoursForConsecutiveRecords = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                                    System.out.print("longestOffDutyHoursForConsecutiveRecords --> "+longestOffDutyHoursForConsecutiveRecords);
                                }
                            }
                            previousRecordCursor.close();
                        }
                    }

                    if (timeDiff > longestOffDutyHour)
                    {
                        longestOffDutyHour = timeDiff;
                        longestOffDutyHourForSingleShift = timeDiff;

                        //if (longestOffDutyHour > 120) //Pre Covid19
                        if (longestOffDutyHour > 180) //Post Covid19
                        {
                            SaveSharedPreference.MinTwoHoursOffDuty(DriverStatusActivity.this, true);
                        }
                    }
                    if (continusOffDutyCounter > 0)
                    {
                        // if this counter is true then only assigns longest consecutive hrs
                        if (longestOffDutyHoursForConsecutiveRecords > longestOffDutyHourForSingleShift)
                        {
                            longestOffDutyHourForSingleShift = longestOffDutyHoursForConsecutiveRecords;
                            longestOffDutyHour = longestOffDutyHoursForConsecutiveRecords;
                        }
                    }

                    continusOffDutyCounter++;
                    CalculateOffSleeperBerth(status, idValue, endDateTimeForDB, startDate, startTime, endDate, endTime);
                }
                else if (status.equals("34 HR Restart"))
                {
                    //continusOffDutyCounter = 0;
                    continousDrivingCounterHos = 0;
                    continusSleeperBerthCounter=0;
                    continuous30MinuteBreakCounter = 0;
                    longestDrivingHoursForConsecutiveRecordsHos = 0;

                    long timeDiff34Hour = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    Total34HourRestart += timeDiff34Hour;

                    /////////////////////

                    if (continuous34HourRestartCounter == 0)
                    {
                        //first time assigns hrs
                        longest34HrRestartForConsecutiveRecords = timeDiff34Hour;
                    }

                    if(Integer.valueOf(idValue) > 1)
                    {
                        final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
                        if (previousRecordCursor != null)
                        {
                            while (previousRecordCursor.moveToNext())
                            {
                                String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                                if ("34 HR Restart".equals(status1))
                                {
                                    String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                                    String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));


                                    if (continuous34HourRestartCounter == 1)
                                    {
                                        startDateOfTheFirstConsecutiveRecord = startDate1;
                                        startTimeOfTheFirstConsecutiveRecord = startTime1;
                                    }
                                    longest34HrRestartForConsecutiveRecords = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                                    System.out.print("longest34HrRestartForConsecutiveRecords --> "+longest34HrRestartForConsecutiveRecords);
                                }
                            }
                            previousRecordCursor.close();
                        }
                    }

                    ///////////////////

                    if (timeDiff34Hour > thirtyFourHourRestart)
                    {
                        thirtyFourHourRestart = timeDiff34Hour;
                    }

                    if (continuous34HourRestartCounter > 0)
                    {
                        // if this counter is true then only assigns longest consecutive hrs
                        if (longest34HrRestartForConsecutiveRecords > thirtyFourHourRestart)
                        {
                            thirtyFourHourRestart = longest34HrRestartForConsecutiveRecords;
                        }
                    }

                    continuous34HourRestartCounter++;
                }

                ////////////////////////////

                if (status.equals("34 HR Restart") || status.equals("Off Duty") || status.equals("30 Minute Break") || status.equals("Sleep Berth"))
                {

                    long timediff = CalculateTimeDifference(startDate, startTime, endDate,endTime);

                    offsleepforbreak+=timediff;

                    System.out.println("bh8 offsleepforbreak" + offsleepforbreak);
                    if (offsleepforbreak >= 30)
                    {
                        xdBreakCounter = 0;
                        offsleepforbreak = 0;
                        System.out.println("bh8 offsleepforbreak>=30" + offsleepforbreak);
                    }

                }
                else if (status.equals("Driving")) //(Covid19 Changes) this condition was else if (status.equals("Driving") || status.equals("On Duty"))
                {
                    System.out.println("bh8 xdbreak TotalOnDuty" + xdBreakCounter);
                    System.out.println("bh8 xdbreak longestDrivingHoursForConsecutiveRecordsHos" + longestDrivingHoursForConsecutiveRecordsHos);
                    System.out.println("bh8 xdbreak prevoius " + xdBreakCounter);

                    long timediff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    xdBreakCounter+=timediff;
                    System.out.println("bh8 xdbreak after addition" + xdBreakCounter);
                    offsleepforbreak = 0;
                }



//                if (status.equals("Off Duty")  || status.equals("Sleep Berth")) //new block
//                {
//                    continusOffDutyCounter = 0;
//                    continousDrivingCounterHos = 0;
//                    continuous34HourRestartCounter = 0;
//                    continuous30MinuteBreakCounter = 0;
//                    longestDrivingHoursForConsecutiveRecordsHos = 0;
//
//                    offSleeperDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
//                    //TotalSleepBerth += offSleeperDiff;
//
//                    if (continuousOffSleeperBerthCounter == 0)
//                    {
//                        //first time assigns hrs
//                        LongestOffSleeperBerthHourForConsecutiveRecords = offSleeperDiff;
//                    }
//
//                    if(Integer.valueOf(idValue) > 1)
//                    {
//                        final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
//                        if (previousRecordCursor != null)
//                        {
//                            while (previousRecordCursor.moveToNext())
//                            {
//                                String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
//                                if ("Sleep Berth".equals(status1) || "Off Duty".equals(status1))
//                                {
//                                    String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
//                                    String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));
//
//                                    if (continuousOffSleeperBerthCounter == 1)
//                                    {
//                                        startDateOfTheFirstConsecutiveRecord = startDate1;
//                                        startTimeOfTheFirstConsecutiveRecord = startTime1;
//                                    }
//
//                                    LongestOffSleeperBerthHourForConsecutiveRecords = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
//                                    System.out.print("getLongestSleeperBerthHourForConsecutiveRecords --> "+LongestOffSleeperBerthHourForConsecutiveRecords);
//                                }
//                            }
//                            previousRecordCursor.close();
//                        }
//                    }
//
//                    if (offSleeperDiff > longestOffDutyPlusSleeperBerth)
//                    {
//                        longestOffDutyPlusSleeperBerth = offSleeperDiff;
//                        longestOffDutyPlusSleeperBerthForSingleShift = offSleeperDiff;
//                    }
//                    if (continuousOffSleeperBerthCounter > 0)
//                    {
//                        if (LongestOffSleeperBerthHourForConsecutiveRecords > longestOffDutyPlusSleeperBerthForSingleShift)
//                        {
//                            longestOffDutyPlusSleeperBerthForSingleShift = LongestOffSleeperBerthHourForConsecutiveRecords;
//                        }
//                    }
//                    continuousOffSleeperBerthCounter++;
//                }
//                else
//                {
//                    longestOffDutyPlusSleeperBerth = 0;
//                    continuousOffSleeperBerthCounter = 0;
//                    LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
//                    offDutyPlusSleeperBerth = 0;
//                }
            }


            // 31 jan : chnaged query for update 23.59 endtime


            final Cursor singleLatestRecord = dbLogs.getRecordToUpdatePerMinuteFromSequence();//13thOct
            if (singleLatestRecord != null)
            {
                while(singleLatestRecord.moveToNext())
                {
                    String idValue1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("_id"));
                    String status1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("status"));
                    String startDate1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("start_date"));
                    String endDate1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("end_date"));
                    String startTime1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("start_time"));
                    String endTime1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("end_time"));
                    String startDateTimeForDB1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("start_date_time"));
                    String endDateTimeForDB1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("date_time"));
                    String exemptionName1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("exemption_name"));
                    String errorHos1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("error_hos"));
                    String engineHours1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("engine_hours"));
                    String odoReading1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("odometer_reading"));
                    String stateFromDb1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("state"));
                    String cityFromDb1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("city"));

                    long remainingDays = CalculateElapsedDays(startDate1, startTime1, endDate1,endTime1);
                    if (remainingDays > 0)
                    {
                        CreateAndUploadInBetweenLogs(Integer.valueOf(idValue1), remainingDays, status1, errorHos1, exemptionName1,
                                engineHours1, odoReading1, stateFromDb1, cityFromDb1, endTime1, endDateTimeForDB1, GetCurrentDate());
                    }
                }
                singleLatestRecord.close();
            }//31 jan added



//
//            long remainingDays = CalculateElapsedDays(startDate, startTime, endDate,endTime);
//            if (remainingDays > 0)
//            {
//                CreateAndUploadInBetweenLogs(Integer.valueOf(idValue), remainingDays, status, errorHos, exemptionName,
//                        engineHours, odoReading, stateFromDb, cityFromDb, endTime, endDateTimeForDB, GetCurrentDate());
//            }
//            int oneflag=1;
//            while(remainingDays>=0)
//            {
//                // enddate - day then pass this date to below fn
//
//                String untildate = endDate;//can take any date in current format
//                SimpleDateFormat dateFormat = new SimpleDateFormat( "dd-MM-yyyy" );
//                // dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//                Calendar calNew = Calendar.getInstance();
//                // calNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//                try
//                {
//                    calNew.setTime( dateFormat.parse(untildate));
//                }
//                catch (ParseException e)
//                {
//                    e.printStackTrace();
//                }
//                calNew.add(Calendar.DATE, - (int)remainingDays);
//                String convertedDate = dateFormat.format(calNew.getTime());
//
//                String inputPattern = "dd-MM-yyyy";
//                String outputPattern = "yyyy-MM-dd";
//                SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
//                SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
//                // outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//                // inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//                Date date = null;
//                String dbFormattedDate = null;
//
//                try {
//                    date = inputFormat.parse(convertedDate);
//                    dbFormattedDate = outputFormat.format(date);
//                } catch (ParseException e) {
//                    e.printStackTrace();
//                }
//                if(remainingDays>0)
//                {
//                    if (oneflag == 1)
//                    {
//                        dblogs.updateTmsRecordForDummyRecords(tableId, convertedDate, "23.59", dbFormattedDate + " 23:59:00");
//                        dblogs.updateTmsRecordForDummyRecordsCopy(tableId, convertedDate, "23.59", dbFormattedDate + " 23:59:00");
//                        oneflag = 2;
//
//                    }
//                }
//                if (dblogs.checkForEmptyRecordForASelectedDateForLogsTable(convertedDate) == 0)
//                {
//                    System.out.println("bha  converted date ="+convertedDate);
//                    if(!GetCurrentDate().equals(convertedDate))
//                    {
//                        System.out.println("bha   inside if ....==current date "+GetCurrentDate() +"+ ....converted date ="+convertedDate);
//                        String selectedStatus=SaveSharedPreference.getDriversSelectedStatus(context);
//                        String csvDbData=getCSVdbModelForInsert(selectedStatus);
//                        dbLogs.insertNewTmsRecord333(status, convertedDate,
//                                "00.00", convertedDate, "23.59",
//                                "" + SaveSharedPreference.getDayCount(DriverStatusActivity.this),
//                                "" + SaveSharedPreference.getWeekCounter(context),
//                                errorHos, exemptionName, dbFormattedDate+" 23:59:00",
//                                dbFormattedDate+" 00:00:00", engineHours, odoReading, stateFromDb, cityFromDb,csvDbData);
//
//                        dbLogs.insertIntoTmsRecordCopy333(status, convertedDate,
//                                "00.00", convertedDate, "23.59",
//                                "" + SaveSharedPreference.getDayCount(DriverStatusActivity.this),
//                                "" + SaveSharedPreference.getWeekCounter(context),
//                                errorHos, exemptionName, dbFormattedDate+" 23:59:00",
//                                dbFormattedDate+" 00:00:00", engineHours, odoReading, stateFromDb, cityFromDb,csvDbData);
//
//                        DummyDataUploadModel dummyRecordModel = new DummyDataUploadModel();
//                        dummyRecordModel.setD_end_date(dbFormattedDate);
//                        dummyRecordModel.setD_end_time("23:59");
//                        dummyList.add(dummyRecordModel);
//                    }
//                    else
//                    {
//                        System.out.println("bha   inside else  "+"converted date ="+convertedDate);
//                        String selectedStatus=SaveSharedPreference.getDriversSelectedStatus(context);
//                        String csvDbData=getCSVdbModelForInsert(selectedStatus);
//                        dbLogs.insertNewTmsRecord333(status, convertedDate,
//                                "00.00", convertedDate, endTime,
//                                "" + SaveSharedPreference.getDayCount(DriverStatusActivity.this),
//                                "" + SaveSharedPreference.getWeekCounter(context),
//                                errorHos, exemptionName, endDateTimeForDB,
//                                dbFormattedDate+" 00:00:00", engineHours, odoReading, stateFromDb, cityFromDb,csvDbData);
//
//                        dbLogs.insertIntoTmsRecordCopy333(status, convertedDate,
//                                "00.00", convertedDate, endTime,
//                                "" + SaveSharedPreference.getDayCount(DriverStatusActivity.this),
//                                "" + SaveSharedPreference.getWeekCounter(context),
//                                errorHos, exemptionName, endDateTimeForDB,
//                                dbFormattedDate+" 00:00:00", engineHours, odoReading, stateFromDb, cityFromDb,csvDbData);
//
//
//                        String arr[]=endTime.split(Pattern.quote("."));
//                        String timeFormatForUpload=arr[0]+":"+arr[1];
//
//                        DummyDataUploadModel dummyRecordModel = new DummyDataUploadModel();
//                        dummyRecordModel.setD_end_date(dbFormattedDate);
//                        dummyRecordModel.setD_end_time(timeFormatForUpload);
//                        dummyList.add(dummyRecordModel);
//                    }
//
//                }
//                System.out.println("bha  remaining days  ="+remainingDays);
//                remainingDays--;
//            }
//            //call for upload remaining records
//            // fetchLocation(context,"remaining_days");
//            if(dummyList.size()!=0)
//            {
//                System.out.println("bha  dvr activity remaining days dummyList.size ="+dummyList.size());
//                InitializeAndUploadLogData(context,2);
//            }
        }

        //dbLogs.getAllPreviousRecordsForCurrentShift(endTimeValueLatestInDbFormat, SaveSharedPreference.getDayCount(DriverStatusActivity.this));





//        if (status.equals("34 HR Restart") || status.equals("Off Duty")  || status.equals("Sleep Berth"))
//        {
//            long timediff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
//            offDutyPlusSleeperBerth += timediff;
//            System.out.println("offDutyPlusSleeperBerth status --> "+status +" timediff --> "+timediff);
//        }
//        else if (status.equals("Driving") || status.equals("On Duty") || status.equals("30 Minute Break"))
//        {
//            offDutyPlusSleeperBerth = 0;
//        }

        System.out.println("longestOffDutyPlusSleeperBerth --> "+longestOffDutyPlusSleeperBerth);
        System.out.println("continuousOffSleeperBerthCounter --> "+continuousOffSleeperBerthCounter);
        System.out.println("LongestOffSleeperBerthHourForConsecutiveRecords --> "+LongestOffSleeperBerthHourForConsecutiveRecords);
        System.out.println("longestOffDutyPlusSleeperBerthForSingleShift --> "+longestOffDutyPlusSleeperBerthForSingleShift);
        System.out.println("offDutyPlusSleeperBerth --> "+offDutyPlusSleeperBerth);


        totalOffDutyHours = TotalSleepBerth + TotalThirtyMinuteBreak + TotalOffDuty + thirtyFourHourRestart;
        totalOnDutyHours = TotalOnDuty + TotalDriving;

        if ("Passenger".equals(cargo_type))
        {
            totalShiftHours = TotalOnDuty + TotalDriving + TotalShiftHours + Total34HourRestart; // for passenger drivers
        }
        else
        {
            totalShiftHours = TotalOnDuty + TotalSleepBerth + TotalThirtyMinuteBreak + TotalDriving + TotalOffDuty + TotalShiftHours + Total34HourRestart;
        }

        //totalShiftHoursForWholeWeek = TotalOnDuty + TotalSleepBerth + TotalThirtyMinuteBreak + TotalDriving + TotalOffDuty + TotalShiftHours;
        //totalShiftHoursForWholeWeek = TotalOnDuty + TotalDriving  + TotalShiftHours;
        totalDrivingHours = TotalDriving;
        totalSleeperBerth = TotalSleepBerth;

        long assignedDrivingHoursInMinutes = shiftDrivingHoursAssigned*60;
        hoursOfDriving = assignedDrivingHoursInMinutes - totalDrivingHours; // remaining driving hours for upload

        hoursOfNotDriving = totalShiftTime - totalShiftHours; // remaining shift hours for upload

        System.out.println("assignedDrivingHoursInMinutes, totalDrivingHours --> "+assignedDrivingHoursInMinutes+", "+totalDrivingHours);
        System.out.println("hoursOfDriving --> "+hoursOfDriving);

        System.out.println("totalShiftTime,totalShiftHours  --> "+totalShiftTime+", "+totalShiftHours);
        System.out.println("hoursOfNotDriving --> "+hoursOfNotDriving);

        float totashiftHours = totalShiftHours;

        //New Change is commented on 21 june as miles todat is totaly depend on GPS
//        final Cursor findDifference = dblogs.getStartVehicleDistAndEndVehicleDistFromDB(GetCurrentDateForDB());
//        float startVehicleDistanceFromDB = 0.0f;
//        float endVehicleDistanceFromDB = 0.0f;
//        float diff = 0.0f;
//
//        if (findDifference != null)
//        {
//            while (findDifference.moveToNext())
//            {
//                startVehicleDistanceFromDB = Float.valueOf(findDifference.getString(findDifference.getColumnIndex("start_vehicle_distance")));
//                endVehicleDistanceFromDB = Float.valueOf(findDifference.getString(findDifference.getColumnIndex("end_vehicle_distance")));
//            }
//        }
//        findDifference.close();
//        diff = endVehicleDistanceFromDB - startVehicleDistanceFromDB;
//        if (diff < 0)
//        {
//            diff = startVehicleDistanceFromDB;
//        }
//        dblogs.updateTotalMilesOnly(GetCurrentDateForDB(),String.format("%.1f", diff));
        ////////////////////////

        /*if (difference <= 0 )
        {

        }
        else*/
       // {
            //miles_today = difference;



            CSVFormAndMannerDBmodel csvFormData = new CSVFormAndMannerDBmodel();
            csvFormData.setMalfunctionTime("" + getHHmmssFormat());
            csvFormData.setMalfunctionDate("" + getYYMMDDFormatDate());
            csvFormData.setEventCodeFormalfunction("1");
            Gson gson = new Gson();
            String csVFormModelJson = gson.toJson(csvFormData);

            //difference =

            if (SaveSharedPreference.getOldTripDistance(context) == 0)
            {
                SaveSharedPreference.OldTripDistance(DriverStatusActivity.this, tripValueInfloat);
            }
///////////////////////bb/////////////////////////////
            if ("".equals(SPN) || ("0").equals(SPN))
            {
                dblogs.updateTotalMilesAndTotalHours(GetCurrentDateForDB(),String.format("%.1f", SaveSharedPreference.getMilestoday(context)),"" + totashiftHours, "" + tripValueInfloat, "" + endTripValueInFloat, SPN);
            }else{

                dblogs.updateTotalMilesAndTotalHoursWithCSVdata(GetCurrentDateForDB(), String.format("%.1f", SaveSharedPreference.getMilestoday(context)), "" + totashiftHours, "" + tripValueInfloat, "" + endTripValueInFloat, SPN,csVFormModelJson);
            }
       // }

        dblogs.updateEndEngineHrsTime(GetCurrentDateForDB(), ""+endEngineHours, state+","+city,SaveSharedPreference.getCoDriver(context));

            System.out.println("miles_today --> " + miles_today);

        SaveSharedPreference.SaveMilesForToday(context, (float)miles_today);

        //trip_miles = difference;
        System.out.println("trip_miles --> " + trip_miles);
        SaveSharedPreference.SaveTripMiles(context, (float)trip_miles);



        String storedDifference = "";
        final Cursor differenceCursor = dblogs.getStoredDifference(GetCurrentDateForDB());
        if (differenceCursor != null)
        {
            while (differenceCursor.moveToNext())
            {
                storedDifference = differenceCursor.getString(differenceCursor.getColumnIndex("total_miles"));
            }
        }
        differenceCursor.close();

        if (!"".equals(storedDifference))
        {
            float storedDiff = Float.valueOf(storedDifference);
            if (storedDiff >= 0)
            {
                differenceToBeUploaded = difference ;
                // System.out.println("bh1 differenceToBeUploaded --> "+String.format("%.2f", differenceToBeUploaded));
                System.out.println("bh1 differenceToBeUploaded --> "+differenceToBeUploaded);
            }
        }



        if (viewInitialized)
        {
            if (!"Passenger".equals(cargo_type))
            {
                CalculateHosForRemainingBreakTime(context);
            }
            else
            {
                txtBreakStatus.setText("N/A");
            }
        }

        cursor.close();

        final Cursor lastSevenDaysOnDutyAndDrivingRecordsCursor = dblogs.getLastSevenDaysOnDutyAndDrivingRecords(GetCurrentDateForDB() + " 23:59:00",
                Integer.valueOf(GetCurrentWeekCountFromDatabase(context)), noOfDaysAssinged - 1);

        /*if (lastSevenDaysOnDutyAndDrivingRecordsCursor.moveToFirst()) {
            do {
                StringBuilder sb = new StringBuilder();
                int columnsQty = lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnCount();
                for (int idx=0; idx<columnsQty; ++idx) {
                    sb.append(lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(idx));
                    if (idx < columnsQty - 1)
                        sb.append("; ");
                }
                Log.e(TAG, String.format("Row: %d, Values: %s", lastSevenDaysOnDutyAndDrivingRecordsCursor.getPosition(),
                        sb.toString()));
            } while (lastSevenDaysOnDutyAndDrivingRecordsCursor.moveToNext());
        }*/

        if (lastSevenDaysOnDutyAndDrivingRecordsCursor != null)
        {
            while (lastSevenDaysOnDutyAndDrivingRecordsCursor.moveToNext())
            {
                status = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("status"));
                System.out.println("Status --> "+status);
                startDate = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("start_date"));
                endDate = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("end_date"));
                startTime = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("start_time"));
                endTime = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("end_time"));

                long timeDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                totalDutyHoursForLastSevenDays += timeDiff;
            }
        }

        totalDutyHoursForLastSevenDaysGlobal = (hoursAssigned*60) - totalDutyHoursForLastSevenDays;
        if (totalDutyHoursForLastSevenDaysGlobal < 0)
        {
            totalDutyHoursForLastSevenDaysGlobal = 0;
        }
        lastSevenDaysOnDutyAndDrivingRecordsCursor.close();
        dblogs.close();
    }

    public void CalculateOffSleeperBerth(String status, String idValue, String endDateTimeForDB,
                                         String startDate,String  startTime, String  endDate, String endTime)
    {
        DBLogs dblogs = new DBLogs(context);
        continusOffDutyCounter = 0;
        continousDrivingCounterHos = 0;
        continuous34HourRestartCounter = 0;
        continuous30MinuteBreakCounter = 0;
        longestDrivingHoursForConsecutiveRecordsHos = 0;

        offSleeperDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
        //TotalSleepBerth += offSleeperDiff;

        if (continuousOffSleeperBerthCounter == 0)
        {
            //first time assigns hrs
            LongestOffSleeperBerthHourForConsecutiveRecords = offSleeperDiff;
        }

        if(Integer.valueOf(idValue) > 1)
        {
            final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null)
            {
                while (previousRecordCursor.moveToNext())
                {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Sleep Berth".equals(status1) || "Off Duty".equals(status1))
                    {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continuousOffSleeperBerthCounter == 1)
                        {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        LongestOffSleeperBerthHourForConsecutiveRecords = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                        System.out.print("getLongestSleeperBerthHourForConsecutiveRecords --> "+LongestOffSleeperBerthHourForConsecutiveRecords);
                    }
                }
                previousRecordCursor.close();
            }
        }

        longestOffDutyPlusSleeperBerth = longestOffDutyPlusSleeperBerth+offSleeperDiff;
        longestOffDutyPlusSleeperBerthForSingleShift = longestOffDutyPlusSleeperBerth;

       /* if (offSleeperDiff > longestOffDutyPlusSleeperBerth)
        {
            longestOffDutyPlusSleeperBerth = offSleeperDiff;
            longestOffDutyPlusSleeperBerthForSingleShift = offSleeperDiff;
        }*/
        if (continuousOffSleeperBerthCounter > 0)
        {
            if (LongestOffSleeperBerthHourForConsecutiveRecords > longestOffDutyPlusSleeperBerthForSingleShift)
            {
                longestOffDutyPlusSleeperBerthForSingleShift = LongestOffSleeperBerthHourForConsecutiveRecords;
            }
        }
        continuousOffSleeperBerthCounter++;
        dblogs.close();
    }

    public void CreateAndUploadInBetweenLogs(int tableId, long remainingDays, String status, String errorHos, String exemptionName,
                                             String engineHours, String odoReading, String stateFromDb, String cityFromDb,
                                             String endTime, String endDateTimeForDB, String endDate)
    {
        int oneflag=1;
        while(remainingDays>=0)
        {
            // enddate - day then pass this date to below fn

            String untildate = endDate;//can take any date in current format
            SimpleDateFormat dateFormat = new SimpleDateFormat( "dd-MM-yyyy" );
            // dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            Calendar calNew = Calendar.getInstance();
            // calNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            try
            {
                calNew.setTime( dateFormat.parse(untildate));
            }
            catch (ParseException e)
            {
                e.printStackTrace();
            }
            calNew.add(Calendar.DATE, - (int)remainingDays);
            String convertedDate = dateFormat.format(calNew.getTime());

            String inputPattern = "dd-MM-yyyy";
            String outputPattern = "yyyy-MM-dd";
            SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
            SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
            // outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            // inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            Date date = null;
            String dbFormattedDate = null;

            try {
                date = inputFormat.parse(convertedDate);
                dbFormattedDate = outputFormat.format(date);
            } catch (ParseException e) {
                e.printStackTrace();
            }
            if(remainingDays>0)
            {
                if (oneflag == 1)
                {

                    dbLogs.updateTmsRecordForDummyRecords(tableId, convertedDate, "23.59", dbFormattedDate + " 23:59:00");
                  //  dbLogs.updateTmsRecordForDummyRecordsCopy(tableId, convertedDate, "23.59", dbFormattedDate + " 23:59:00");

                    DummyDataUploadModel dummyRecordModel2 = new DummyDataUploadModel();
                    dummyRecordModel2.setD_end_date(dbFormattedDate);
                    dummyRecordModel2.setD_end_time("23:59");
                    dummyList.add(dummyRecordModel2);
                    oneflag = 2;


                }
            }
            if (dbLogs.checkForEmptyRecordForASelectedDateForLogsTable(convertedDate) == 0)
            {
                System.out.println("bha  converted date ="+convertedDate);
                if(!GetCurrentDate().equals(convertedDate))
                {

                    System.out.println("bha   inside if ....==current date "+GetCurrentDate() +"+ ....converted date ="+convertedDate);
                        String selectedStatus=SaveSharedPreference.getDriversSelectedStatus(context);
                        String csvDbData=getCSVdbModelForInsert(selectedStatus,"","InBetweenLogs",""); //In between logs
                        dbLogs.insertNewTmsRecord333(status, convertedDate,
                                "00.00", convertedDate, "23.59",
                                "" + SaveSharedPreference.getDayCount(DriverStatusActivity.this),
                                "" + SaveSharedPreference.getWeekCounter(context),
                                errorHos, exemptionName, dbFormattedDate+" 23:59:00",
                                dbFormattedDate+" 00:00:00", engineHours, odoReading, stateFromDb, cityFromDb,csvDbData);
                    dbLogs.updateSequenceValue();
                        dbLogs.insertIntoTmsRecordCopy333(status, convertedDate,
                                "00.00", convertedDate, "23.59",
                                "" + SaveSharedPreference.getDayCount(DriverStatusActivity.this),
                                "" + SaveSharedPreference.getWeekCounter(context),
                                errorHos, exemptionName, dbFormattedDate+" 23:59:00",
                                dbFormattedDate+" 00:00:00", engineHours, odoReading, stateFromDb, cityFromDb,csvDbData);

                        DummyDataUploadModel dummyRecordModel = new DummyDataUploadModel();
                        dummyRecordModel.setD_end_date(dbFormattedDate);
                        dummyRecordModel.setD_end_time("23:59");
                        dummyList.add(dummyRecordModel);
                }
                else
                {
                    System.out.println("bha   inside else  "+"converted date ="+convertedDate);
                        String selectedStatus=SaveSharedPreference.getDriversSelectedStatus(context);
                        String csvDbData=getCSVdbModelForInsert(selectedStatus,"","InBetweenLogs",""); //In between logs
                        dbLogs.insertNewTmsRecord333(status, convertedDate,
                                "00.00", convertedDate, endTime,
                                "" + SaveSharedPreference.getDayCount(DriverStatusActivity.this),
                                "" + SaveSharedPreference.getWeekCounter(context),
                                errorHos, exemptionName, endDateTimeForDB,
                                dbFormattedDate+" 00:00:00", engineHours, odoReading, stateFromDb, cityFromDb,csvDbData);
                            dbLogs.updateSequenceValue();
                        dbLogs.insertIntoTmsRecordCopy333(status, convertedDate,
                                "00.00", convertedDate, endTime,
                                "" + SaveSharedPreference.getDayCount(DriverStatusActivity.this),
                                "" + SaveSharedPreference.getWeekCounter(context),
                                errorHos, exemptionName, endDateTimeForDB,
                                dbFormattedDate+" 00:00:00", engineHours, odoReading, stateFromDb, cityFromDb,csvDbData);


                        String arr[]=endTime.split(Pattern.quote("."));
                        String timeFormatForUpload=arr[0]+":"+arr[1];

                        DummyDataUploadModel dummyRecordModel = new DummyDataUploadModel();
                        dummyRecordModel.setD_end_date(dbFormattedDate);
                        dummyRecordModel.setD_end_time(timeFormatForUpload);
                        dummyList.add(dummyRecordModel);
                }

            }
            System.out.println("bha  remaining days  ="+remainingDays);
            remainingDays--;
        }
        //call for upload remaining records
        // fetchLocation(context,"remaining_days");
        if(dummyList.size()!=0)
        {
            System.out.println("bha  dvr activity remaining days dummyList.size ="+dummyList.size());
            InitializeAndUploadLogData(context,2);
        }
    }

    public long CalculateRemainingWeeklyCycle(Context context)
    {
        long TotalOnDuty = 0, TotalDriving = 0, TotalOnDutyHours =0 ,RemainingShiftHours = 0;
        DBLogs dblogs = new DBLogs(context);
        final Cursor cursor = dblogs.getOnlySelectedWeekRecords(String.valueOf(SaveSharedPreference.getWeekCounter(context)));
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                String idValue = cursor.getString(cursor.getColumnIndex("_id"));
                String status = cursor.getString(cursor.getColumnIndex("status"));
                String startDate = cursor.getString(cursor.getColumnIndex("start_date"));
                String endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                String endTime = cursor.getString(cursor.getColumnIndex("end_time"));

                if (status.equals("On Duty") || status.equals("Yards Moved"))
                {
                    continusOffDutyCounter = 0;
                    continousDrivingCounter = 0;
                    continusSleeperBerthCounter = 0;
                    TotalOnDuty += CalculateTimeDifference(startDate, startTime, endDate,endTime);
                }

                else if (status.equals("Driving"))
                {
                    continusOffDutyCounter = 0;
                    continusSleeperBerthCounter = 0;
                    drivingHourDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalDriving += drivingHourDiff;

                    /////////////////////

                    if (continousDrivingCounter == 0)
                    {
                        //first time assigns hrs
                        longestDrivingHoursForConsecutiveRecords = drivingHourDiff;
                    }
                    if (continousDrivingCounter > 0)
                    {
                        //for continous hrs addtion for this status
                        longestDrivingHoursForConsecutiveRecords = longestDrivingHours + drivingHourDiff;
                        System.out.println("longestDrivingHoursForConsecutiveRecords Diff for each record --> "+longestDrivingHoursForConsecutiveRecords);
                    }

                    System.out.println("No of records --> "+cursor.getCount());
                    if (cursor.getCount() > 1)
                    {
                        continousDrivingCounter++;
                    }
                    ///////////////////

                    if (drivingHourDiff > longestDrivingHours)
                    {
                        longestDrivingHours = drivingHourDiff;
                    }
                    if (continousDrivingCounter > 0)
                    {
                        longestDrivingHours = longestDrivingHoursForConsecutiveRecords;
                    }
                }
            }
            cursor.close();
        }
        dblogs.close();

        TotalOnDutyHours = TotalOnDuty + TotalDriving;
        RemainingShiftHours = (hoursAssigned*60) - TotalOnDutyHours;
        //System.out.println("noOfDaysAssinged --> "+ hoursAssigned*60 + ", TotalOnDutyHours "+TotalOnDutyHours+", RemainingShiftHours "+ RemainingShiftHours);
        if (RemainingShiftHours < 0)
        {
            RemainingShiftHours = 0;
        }
        return RemainingShiftHours*60000;
    }

    public long CalculateRemainingShiftHours(Context context)
    {
        long TotalOnDuty = 0, TotalSleepBerth = 0, TotalThirtyMinuteBreak = 0, TotalDriving = 0, TotalOffDuty = 0, TotalShiftHours = 0, TotalThirtyFourRestart = 0;
        DBLogs dblogs = new DBLogs(context);
        final Cursor cursor = dblogs.getOnlySelectedShiftRecords(String.valueOf(SaveSharedPreference.getDayCount(DriverStatusActivity.this)));
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                String idValue = cursor.getString(cursor.getColumnIndex("_id"));
                String status = cursor.getString(cursor.getColumnIndex("status"));
                String startDate = cursor.getString(cursor.getColumnIndex("start_date"));
                String endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                String endTime = cursor.getString(cursor.getColumnIndex("end_time"));

                if (status.equals("On Duty") || status.equals("Yards Moved"))
                {
                    continusOffDutyCounter = 0;
                    continousDrivingCounter = 0;
                    continusSleeperBerthCounter = 0;

                    TotalOnDuty += CalculateTimeDifference(startDate, startTime, endDate,endTime);
                }
                else if (status.equals("Sleep Berth"))
                {
                    continusOffDutyCounter = 0;
                    continousDrivingCounter = 0;
                    sleeperBerthDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalSleepBerth += sleeperBerthDiff;
                    if (continusSleeperBerthCounter == 0)
                    {
                        //first time assigns hrs
                        getLongestSleeperBerthHourForConsecutiveRecords = sleeperBerthDiff;
                    }
                    if (continusSleeperBerthCounter > 0)
                    {
                        //for continous hrs addtion for this status
                        getLongestSleeperBerthHourForConsecutiveRecords = longestSleeperBerthHourForSingleShift + sleeperBerthDiff;
                        System.out.println("longestSleeperBerthHoursForConsecutiveRecords Diff for each record --> "+getLongestSleeperBerthHourForConsecutiveRecords);
                    }

                    System.out.println("No of records --> "+cursor.getCount());
                    if (cursor.getCount() > 1)
                    {
                        continusSleeperBerthCounter++;
                    }

                    if (sleeperBerthDiff > longestSleeperBerthHour)
                    {
                        longestSleeperBerthHour = sleeperBerthDiff;
                        longestSleeperBerthHourForSingleShift = sleeperBerthDiff;

                        //if (longestSleeperBerthHour > 120) // Pre Covid19
                        if (longestSleeperBerthHour > 180)// Post Covid19
                        {
                            SaveSharedPreference.MinTwoHourSleeperBerth(DriverStatusActivity.this, true);
                        }
                    }

                    if (continusSleeperBerthCounter > 0)
                    {
                        longestSleeperBerthHourForSingleShift = getLongestSleeperBerthHourForConsecutiveRecords;
                    }

                }

                else if(status.equals("30 Minute Break"))
                {
                    continusOffDutyCounter = 0;
                    continousDrivingCounter = 0;
                    continusSleeperBerthCounter = 0;
                    long timeDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalThirtyMinuteBreak += timeDiff;
                    if (timeDiff > breakHours)
                    {
                        breakHours = timeDiff;
                        if (breakHours >= 30)
                        {
                            TotalThirtyMinuteBreak = breakHours;
                        }
                    }

                }

                else if (status.equals("Driving"))
                {

                    continusOffDutyCounter = 0;
                    continusSleeperBerthCounter = 0;
                    drivingHourDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalDriving += drivingHourDiff;

                    /////////////////////

                    if (continousDrivingCounter == 0)
                    {
                        //first time assigns hrs
                        longestDrivingHoursForConsecutiveRecords = drivingHourDiff;
                    }
                    if (continousDrivingCounter > 0)
                    {
                        //for continous hrs addtion for this status
                        longestDrivingHoursForConsecutiveRecords = longestDrivingHours + drivingHourDiff;
                        System.out.println("longestDrivingHoursForConsecutiveRecords Diff for each record --> "+longestDrivingHoursForConsecutiveRecords);
                    }

                    System.out.println("No of records --> "+cursor.getCount());
                    if (cursor.getCount() > 1)
                    {
                        continousDrivingCounter++;
                    }
                    ///////////////////

                    if (drivingHourDiff > longestDrivingHours)
                    {
                        longestDrivingHours = drivingHourDiff;
                    }
                    if (continousDrivingCounter > 0)
                    {
                        longestDrivingHours = longestDrivingHoursForConsecutiveRecords;
                    }

                }

                else if (status.equals("Off Duty"))
                {
                    continousDrivingCounter = 0;
                    continusSleeperBerthCounter = 0;
                    TotalOffDuty += CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    long timeDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    /////////////////////

                    if (continusOffDutyCounter == 0)
                    {
                        //first time assigns hrs
                        longestOffDutyHoursForConsecutiveRecords = timeDiff;
                    }
                    if (continusOffDutyCounter > 0)
                    {
                        //for continous hrs addtion for this status
                        longestOffDutyHoursForConsecutiveRecords = longestOffDutyHourForSingleShift + timeDiff;
                        System.out.println("longestOffDutyHoursForConsecutiveRecords Diff for each record --> "+longestOffDutyHoursForConsecutiveRecords);
                    }

                    System.out.println("No of records --> "+cursor.getCount());
                    if (cursor.getCount() > 1)
                    {
                        continusOffDutyCounter++;
                    }

                    ///////////////////
                    if (timeDiff > longestOffDutyHour)
                    {
                        longestOffDutyHour = timeDiff;
                        longestOffDutyHourForSingleShift = timeDiff;

                        //if (longestOffDutyHour > 120) //Pre Covid19
                        if (longestOffDutyHour > 180) // Post Covid19
                        {
                            SaveSharedPreference.MinTwoHoursOffDuty(DriverStatusActivity.this, true);
                        }
                    }
                    if (continusOffDutyCounter > 0)
                    {
                        // if this counter is true then only assigns longest consecutive hrs
                        longestOffDutyHourForSingleShift = longestOffDutyHoursForConsecutiveRecords;
                    }

                }
                else if (status.equals("34 HR Restart"))
                {
                    continusOffDutyCounter = 0;
                    continousDrivingCounter = 0;
                    continusSleeperBerthCounter=0;
                    long timeDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    if (timeDiff > thirtyFourHourRestart)
                    {
                        thirtyFourHourRestart = timeDiff;
                    }
                }
            }
            cursor.close();
        }

        dblogs.close();


        TotalShiftHours = TotalOnDuty + TotalSleepBerth + TotalThirtyMinuteBreak + TotalDriving + TotalOffDuty + TotalShiftHours + TotalThirtyFourRestart;

        long remainingShiftHours = (shiftHoursAssigned*60) - TotalShiftHours;
        if (remainingShiftHours < 0)
        {
            remainingShiftHours = 0;
        }

        return remainingShiftHours*60000;
    }

    public long CalculateRemainingDrivingHoursOnClick(Context context)
    {
        int TotalDriving = 0, remainingDrivingHours = shiftDrivingHoursAssigned*60;
        DBLogs dblogs = new DBLogs(context);
        final Cursor cursor = dblogs.getOnlySelectedShiftRecords(String.valueOf(SaveSharedPreference.getDayCount(DriverStatusActivity.this)));
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                String status = cursor.getString(cursor.getColumnIndex("status"));
                String startDate = cursor.getString(cursor.getColumnIndex("start_date"));
                String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                String endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                String endTime = cursor.getString(cursor.getColumnIndex("end_time"));

                if (status.equals("Driving"))
                {


                    continusOffDutyCounter = 0;
                    continusSleeperBerthCounter = 0;
                    drivingHourDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalDriving += drivingHourDiff;

                    /////////////////////

                    if (continousDrivingCounter == 0)
                    {
                        //first time assigns hrs
                        longestDrivingHoursForConsecutiveRecords = drivingHourDiff;
                    }
                    if (continousDrivingCounter > 0)
                    {
                        //for continous hrs addtion for this status
                        longestDrivingHoursForConsecutiveRecords = longestDrivingHours + drivingHourDiff;
                        System.out.println("longestDrivingHoursForConsecutiveRecords Diff for each record --> "+longestDrivingHoursForConsecutiveRecords);
                    }

                    System.out.println("No of records --> "+cursor.getCount());
                    if (cursor.getCount() > 1)
                    {
                        continousDrivingCounter++;
                    }
                    ///////////////////

                    if (drivingHourDiff > longestDrivingHours)
                    {
                        longestDrivingHours = drivingHourDiff;
                    }
                    if (continousDrivingCounter > 0)
                    {
                        longestDrivingHours = longestDrivingHoursForConsecutiveRecords;
                    }

                }

                int assignedDrivingHoursInMinutes = shiftDrivingHoursAssigned*60;
                remainingDrivingHours = assignedDrivingHoursInMinutes - TotalDriving;

                if (remainingDrivingHours < 0)
                {
                    remainingDrivingHours = 0;
                }
                System.out.println("TotalDriving --> "+ TotalDriving);
                System.out.println("remainingDrivingHours --> "+ remainingDrivingHours);
            }
            cursor.close();
        }
        dblogs.close();

        return remainingDrivingHours*60000;
    }

    public void CalculateHosForRemainingBreakTime(Context context)
    {
        long TotalOnDuty = 0, TotalSleepBerth = 0, TotalThirtyMinuteBreak = 0, TotalDriving = 0, TotalOffDuty = 0, TotalShiftHours = 0;

//        String startDate = "";
//        String status = "";
//        String endDate = "";
//        String startTime = "";
//        String endTime = "";
        DBLogs dblogs = new DBLogs(context);
        final Cursor cursor = dblogs.getRecordToUpdatePerMinuteFromSequence();

        if (cursor != null)
        {
            if (cursor.getCount() == 0)
            {
                txtBreakStatus.setText("08:00");
                if (CurrentStatusActivityGreen.getInstance() != null)
                {
                    CurrentStatusActivityGreen.txtBreakTimeRemaining.setText("08:00");
                }
            }
            else if ((!"Driving".equals(GetCurrentStatusFromDatabase(context) ) && (!TMSConstant.DriversStatus.ON_DUTY.equals(GetCurrentStatusFromDatabase(context)))))
            {
                txtBreakStatus.setText("08:00");
                longestDrivingHoursForBreak = 0;
                drivingHourDiffBreak = 0;
            }
//            else if (breakHours >= 30 || totalOffDutyHours >= 30)
//            {
//                txtBreakStatus.setText("N/A");
//                if (SaveSharedPreference.getViewStartedStatus(DriverStatusActivity.this))
//                {
//                    CurrentStatusActivityGreen.txtBreakTimeRemaining.setText("N/A");
//                }
//            }
            else if ("100 Mile Radius".equals(exemptionSelected))
            {
                txtBreakStatus.setText("N/A");
                if (CurrentStatusActivityGreen.getInstance() != null)
                {
                    CurrentStatusActivityGreen.txtBreakTimeRemaining.setText("N/A");
                }
            }
            else if ("Emergency".equals(exemptionSelected))
            {
                txtBreakStatus.setText("N/A");
                if (CurrentStatusActivityGreen.getInstance() != null)
                {
                    CurrentStatusActivityGreen.txtBreakTimeRemaining.setText("N/A");
                }
            }
            /*else if (longestSleeperBerthHour > 1)
            {
                txtBreakTimeRemaining.setText("08:00");
            }
            else if (longestOffDutyHour > 1)
            {
                txtBreakTimeRemaining.setText("08:00");
            }*/
            else
            {

                while (cursor.moveToNext())
                {
                    String idValue = cursor.getString(cursor.getColumnIndex("_id"));
                    String status = cursor.getString(cursor.getColumnIndex("status"));
                    String startDate = cursor.getString(cursor.getColumnIndex("start_date"));
                    String endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                    String startTime = cursor.getString(cursor.getColumnIndex("start_time"));

                    String myendTime = cursor.getString(cursor.getColumnIndex("end_time"));
                    //String checkendtime=cursor.getString(cursor.getColumnIndex("end_time"));// this line is problematic .shows time 23.59

                    System.out.println("bh Table  row myendTime---> "+myendTime );
                    System.out.println("bh Table  row endTime ---> "+endTime );
                    String checkendtime;

                    if (status.equals(TMSConstant.DriversStatus.DRIVING) || status.equals(TMSConstant.DriversStatus.ON_DUTY))
                    {
                        System.out.println("bh remaining break time....");
           /*             if(endTime==null)
                        {
                            checkendtime=myendTime;
                        }else{
                            checkendtime=endTime;
                        }
                        drivingHourDiffBreak = CalculateTimeDifference(startDate, startTime, endDate,checkendtime);
                        System.out.println("bh drivingHourDiffBreak = "+drivingHourDiffBreak);
                        TotalDriving += drivingHourDiffBreak;
                        if (drivingHourDiffBreak > longestDrivingHoursForBreak)
                        {
                            longestDrivingHoursForBreak = drivingHourDiffBreak;

                            getBreakRemainingTime = (480 - longestDrivingHoursForBreak);
                            System.out.println("bh getBreakRemainingTime = "+getBreakRemainingTime);
                            long totalSeconds = getBreakRemainingTime*60;
                            long hours = totalSeconds/3600;
                            long minutes = (totalSeconds % 3600)/60;
                            System.out.println("bh hours = "+hours);
                            System.out.println("bh minutes = "+minutes);
                            if (getBreakRemainingTime <= 480 && getBreakRemainingTime > 0)
                            {

                                txtBreakStatus.setText(String.format("%02d:%02d", hours, minutes));
                                if (SaveSharedPreference.getViewStartedStatus(DriverStatusActivity.this))
                                {

                                    CurrentStatusActivityGreen.txtBreakTimeRemaining.setText(String.format("%02d:%02d", hours, minutes));
                                }
                            }
                            else
                            {
                                txtBreakStatus.setText("00:00");
                            }


                        }*/
                        // new breakremaining time set to text views:

                        getBreakRemainingTime = (480 - xdBreakCounter);
                        System.out.println("bh getBreakRemainingTime = "+getBreakRemainingTime);
                        long totalSeconds = getBreakRemainingTime*60;
                        long hours = totalSeconds/3600;
                        long minutes = (totalSeconds % 3600)/60;
                        System.out.println("bh hours = "+hours);
                        System.out.println("bh minutes = "+minutes);
                        if(xdBreakCounter<=480 )
                        {
                            txtBreakStatus.setText(String.format("%02d:%02d", hours, minutes));
                            if (CurrentStatusActivityGreen.getInstance() != null)
                            {
                                CurrentStatusActivityGreen.txtBreakTimeRemaining.setText(String.format("%02d:%02d", hours, minutes));
                            }

                        }else{
                            txtBreakStatus.setText("00:00");
                        }



                    }
                }
                cursor.close();
                dblogs.close();
            }

        }




    }

    public void UpdatesHosValuesToTimer()
    {
        if (counter == 0)
        {
            //assignedWeeklyCycleMinutes -= totalShiftHours;
            SaveSharedPreference.AssignedWeeklyCycleInMinutes(DriverStatusActivity.this, assignedWeeklyCycleMinutes);
            counter++;
        }



        long totalDrivenMinutesInMilliseconds = totalDrivingHours * 60000;
        long remaingDrivingMinutesInMilliseconds = (shiftDrivingHoursAssigned * 3600000) - totalDrivenMinutesInMilliseconds;
        String hmsDrivingMinutes = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remaingDrivingMinutesInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remaingDrivingMinutesInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remaingDrivingMinutesInMilliseconds)));
        if (totalDrivenMinutesInMilliseconds > shiftDrivingHoursAssigned * 3600000)
        {
            txtDriving.setText("00:00");
        }
        else
        {
            txtDriving.setText(hmsDrivingMinutes);
        }


        long totalDailyShiftConsumedInMilliseconds = totalShiftHours * 60000;
        long remainingDailyShiftInMilliseconds = (totalShiftTime * 60000) - totalDailyShiftConsumedInMilliseconds;
        String hmsDailyShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remainingDailyShiftInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remainingDailyShiftInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remainingDailyShiftInMilliseconds)));

        if (totalDailyShiftConsumedInMilliseconds > totalShiftTime * 60000)
        {
            txtDriverShift.setText("00:00");
        }
        else
        {
            txtDriverShift.setText(hmsDailyShift);
        }

        if (remainingDailyShiftInMilliseconds  <= remaingDrivingMinutesInMilliseconds)
        {
            if (totalDailyShiftConsumedInMilliseconds > totalShiftTime * 60000)
            {
                txtDriving.setText("00:00");
            }
            else
            {
                txtDriving.setText(hmsDailyShift);
            }
        }


        //long totalWeeklyShiftConsumedInMilliseconds = totalShiftHoursForWholeWeek * 60000;
        long remainingWeeklyShiftInMilliseconds = totalDutyHoursForLastSevenDaysGlobal*60000;
        totalShiftHoursForWholeWeek = CalculateRemainingWeeklyCycle(context)/60000;
        String hmsWeeklyShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remainingWeeklyShiftInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remainingWeeklyShiftInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remainingWeeklyShiftInMilliseconds)));
        txtCycleStatus.setText(hmsWeeklyShift);
    }

    public void UpdatesHosValuesToTimerAtTheEndOfDailyShift()
    {
        long totalDrivenMinutesInMilliseconds = totalDrivingHours * 60000;
        long remaingDrivingMinutesInMilliseconds = (shiftDrivingHoursAssigned * 3600000) - totalDrivenMinutesInMilliseconds;

        if (!("On Duty".equals(getLastStatus)) && !("Yards Moved".equals(SaveSharedPreference.getDriversSelectedStatus(context))))
        {
            remaingDrivingMinutesInMilliseconds -= 60000;
        }
        String hmsDrivingMinutes = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remaingDrivingMinutesInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remaingDrivingMinutesInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remaingDrivingMinutesInMilliseconds)));
        if (totalDrivenMinutesInMilliseconds > shiftDrivingHoursAssigned * 3600000)
        {
            txtDriving.setText("00:00");
        }
        else
        {
            txtDriving.setText(hmsDrivingMinutes);
        }

        long totalDailyShiftConsumedInMilliseconds = totalShiftHours * 60000;
        long remainingDailyShiftInMilliseconds = (totalShiftTime * 60000) - totalDailyShiftConsumedInMilliseconds;
        remainingDailyShiftInMilliseconds -= 60000;
        String hmsDailyShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remainingDailyShiftInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remainingDailyShiftInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remainingDailyShiftInMilliseconds)));
        if (totalDailyShiftConsumedInMilliseconds > totalShiftTime * 60000)
        {
            txtDriverShift.setText("00:00");
        }
        else
        {
            txtDriverShift.setText(hmsDailyShift);
        }

        //long totalWeeklyShiftConsumedInMilliseconds = totalShiftHoursForWholeWeek * 60000;
        totalShiftHoursForWholeWeek = CalculateRemainingWeeklyCycle(context)/60000;
        long remainingWeeklyShiftInMilliseconds = totalDutyHoursForLastSevenDaysGlobal*60000;
        String hmsWeeklyShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remainingWeeklyShiftInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remainingWeeklyShiftInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remainingWeeklyShiftInMilliseconds)));
        txtCycleStatus.setText(hmsWeeklyShift);
    }

    public void UpdatesHosValuesToTimerAtTheEndOfWeeklyShift()
    {
        long totalDrivenMinutesInMilliseconds = totalDrivingHours * 60000;
        long remaingDrivingMinutesInMilliseconds = (shiftDrivingHoursAssigned * 3600000) - totalDrivenMinutesInMilliseconds;
        if (!("On Duty".equals(getLastStatus)) && !("Yards Moved".equals(SaveSharedPreference.getDriversSelectedStatus(context))))
        {
            remaingDrivingMinutesInMilliseconds -= 60000;
        }
        String hmsDrivingMinutes = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remaingDrivingMinutesInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remaingDrivingMinutesInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remaingDrivingMinutesInMilliseconds)));
        if (totalDrivenMinutesInMilliseconds > shiftDrivingHoursAssigned * 3600000)
        {
            txtDriving.setText("00:00");
        }
        else
        {
            txtDriving.setText(hmsDrivingMinutes);
        }

        long totalDailyShiftConsumedInMilliseconds = totalShiftHours * 60000;
        long remainingDailyShiftInMilliseconds = (totalShiftTime * 60000) - totalDailyShiftConsumedInMilliseconds;
        remainingDailyShiftInMilliseconds -= 60000;
        String hmsDailyShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remainingDailyShiftInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remainingDailyShiftInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remainingDailyShiftInMilliseconds)));
        if (totalDailyShiftConsumedInMilliseconds > totalShiftTime * 60000)
        {
            txtDriverShift.setText("00:00");
        }
        else
        {
            txtDriverShift.setText(hmsDailyShift);
        }

        //long totalWeeklyShiftConsumedInMilliseconds = totalShiftHoursForWholeWeek * 60000;
        totalShiftHoursForWholeWeek = CalculateRemainingWeeklyCycle(context)/60000;
        long remainingWeeklyShiftInMilliseconds = CalculateRemainingWeeklyCycle(context);
        //
        // remainingWeeklyShiftInMilliseconds -= 60000;
        String hmsWeeklyShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remainingWeeklyShiftInMilliseconds),
                TimeUnit.MILLISECONDS.toMinutes(remainingWeeklyShiftInMilliseconds) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remainingWeeklyShiftInMilliseconds)));

        txtCycleStatus.setText(hmsWeeklyShift);
    }

    public void GetUpdatesEveryMinute()
    {
        final Cursor cursorNumbers = dbLogs.getRecordToUpdatePerMinuteFromSequence();
        if (cursorNumbers.getCount() > 0)
        {
            //new implementation
            UpdatesHosValuesToTimer();

            if ("Passenger".equals(cargo_type)) // For Passenger carrying vehicle
            {
                if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                {
                    exemptionSelected = "Adverse Conditions";
                    //Toast.makeText(this, "Adverse Condition exemption Added", Toast.LENGTH_SHORT).show();
                    if (!SaveSharedPreference.getAdverseExemptionsTakenStatus(context))
                    {
                        shiftDrivingHoursAssigned = shiftDrivingHoursAssignedTmp + 2;
                        SaveSharedPreference.AdverseExemptionsTaken(context, true, shiftDrivingHoursAssigned);
                    }
                    //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivityPassenger.this, true);
                }
                else
                {
                    shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                }

                GetCurrentStatusFromDatabase(DriverStatusActivity.this);

                final Cursor cursor = dbLogs.getErrorColumnRecordById(tableId);
                if (cursor != null)
                {
                    while (cursor.moveToNext())
                    {
                        errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                        errorValuearr = errorValue.split(",");
                        //System.out.println("Error Value --> "+errorValuearr);
                    }
                    cursor.close();
                }

                if (assignedWeeklyCycleMinutes <= 0)
                {
                    weeklyHourReset = true;
                }


                final Cursor cursorNew = dbLogs.getOnlySelectedShiftRecordsFromActivityTable(String.valueOf(SaveSharedPreference.getDayCount(DriverStatusActivity.this)));
                {
                    if (cursorNew != null)
                    {
                        while (cursorNew.moveToNext())
                        {
                            String errorValue = cursorNew.getString(cursorNew.getColumnIndex("error_hos"));
                        }
                        cursorNew.close();
                    }
                    else
                    {
                        System.out.println("No Errors");
                    }
                }

                if(totalShiftHours > totalShiftTime )
                {
                    System.out.println("totalShiftHours > totalShiftTime ---> ");
                    System.out.println("Reset Daily Cycle,");
                    if (SaveSharedPreference.getStatusChanged(DriverStatusActivity.this))
                    {
                        if (!("Sleep Berth".equals(getLastStatus)) && !("Off Duty".equals(getLastStatus))
                                && !("34 HR Restart".equals(SaveSharedPreference.getDriversSelectedStatus(context))) && !("30 Minute Break".equals(getLastStatus))
                                && !("Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))))
                        {
                            if (longestOffDutyHourForSingleShift >= 480 || (longestOffDutyPlusSleeperBerthForSingleShift >= 480))
                            {
                                //if (longestOffDutyHourForSingleShift > 600)
                                //{
                                longestOffDutyHourForSingleShift = 0;
                                //}
                                //if (longestSleeperBerthHourForSingleShift > 480 || longestSleeperBerthHourForSingleShift > 600)
                                //{
                                longestSleeperBerthHourForSingleShift = 0;
                                //}

                                longestDrivingHours = 0;
                                longestDrivingHoursForConsecutiveRecords = 0;
                                longestDrivingHoursForConsecutiveRecordsHos = 0;
                                longestSleeperBerthHour = 0;
                                longestOffDutyHour = 0;
                                totalOnDutyHours = 0;
                                longestDrivingHoursHos = 0;
                                offsleepforbreak = 0;
                                xdBreakCounter=0;

                                ////////////////////////////
                                longestOffDutyPlusSleeperBerth = 0;
                                continuousOffSleeperBerthCounter = 0;
                                LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                                longestOffDutyPlusSleeperBerthForSingleShift = 0;
                                offDutyPlusSleeperBerth = 0;
                                ////////////////////////////////////////

                                continousDrivingCounter = 0;
                                continousDrivingCounterHos = 0;
                                continusOffDutyCounter = 0;
                                continusSleeperBerthCounter = 0;
                                continuous34HourRestartCounter = 0;
                                continuous30MinuteBreakCounter = 0;
                                longestSleeperBerthHourForPrevRecords = 0;
                                SaveSharedPreference.DrivingStatusInterrupted(DriverStatusActivity.this, false);
                                SaveSharedPreference.SaveShiftDrivingTime(DriverStatusActivity.this, 0, false);
                                SaveSharedPreference.SleeperBerthEnabledData(DriverStatusActivity.this, 0,
                                        SaveSharedPreference.getShiftTimerValue(DriverStatusActivity.this));

                                if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                                {
                                    shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                                    SaveSharedPreference.AdverseExemptionsTaken(context, false, Integer.parseInt(drivingTotalHours));
                                    //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                                }

                                System.out.println("starting new trip");
                                int cnt = SaveSharedPreference.getDayCount(DriverStatusActivity.this);
                                SaveSharedPreference.DayCounter(DriverStatusActivity.this, ++cnt);

                                dbLogs.updateShiftCount(tableId, String.valueOf(cnt));

                                totalShiftHours = 0;
                                totalDrivingHours = 0;
                                totalOffDutyHours = 0;
                                thirtyFourHourRestart = 0;
                                totalSleeperBerth = 0;
                                SaveSharedPreference.HundredMileRadius(DriverStatusActivity.this, false);//Reset Hundred Mile Status id selected
                                dbLogs.updateStatusTable(1, "true");
                                System.out.println("Updated value to True total shift > 14 hrs");
                                //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                            /*List<String> list = Arrays.asList(hosErrorId.split(","));
                            if (list.contains("2") || "2".equals(hosErrorId) )
                            {

                            }
                            if (hosErrorId.equals("1") || hosErrorId.equals("4") ||hosErrorId.equals("5"))
                            {
                                hosErrorId = "0";
                            }*/

                                hosErrorId = "0";

                                SaveSharedPreference.ThirtyMinuteBreakError(context, false);
                                SaveSharedPreference.DrivingOverElevenHours(context, false);

                                SaveSharedPreference.FourteenSixteenHoursError(context, false);
                                SaveSharedPreference.SixtySevntyHourError(DriverStatusActivity.this, false);
                                SaveSharedPreference.SevenEightDaysError(DriverStatusActivity.this, false);

                                SaveSharedPreference.MinTwoHoursOffDuty(context, false);
                                SaveSharedPreference.MinTwoHourSleeperBerth(context, false);
                                SaveSharedPreference.HosErrorStatus(context, false);

                                drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(context);
                                shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                                // UpdatesHosValuesToTimerAtTheEndOfDailyShift();
                                //SaveSharedPreference.AdverseExemptionsEnabled(context, false);
                                SaveSharedPreference.SleeperBerthExtesionStatus(context, false, 0);
                                assignTotalShiftHoursToGlobalVariable();
                                UpdatesHosValuesToTimerAtTheEndOfDailyShift();


                            }
                            else
                            {
                                if (!CheckForCurrentExemptionForCurrentShift("Emergency"))//Changed
                                {
                                    List<String> list = Arrays.asList(hosErrorId.split(","));

                                    SaveSharedPreference.HosErrorStatus(DriverStatusActivity.this, true);
                                    UpdateErrorIfNotPresent("On duty for more than "+shiftHoursAssigned+" hours", tableId);//newly added

                                    if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                                    {
                                        hosErrorId = "7";

                                    }
                                    else if (list.contains("7") || ("7").equals(hosErrorId))
                                    {
                                        System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                                    }
                                    else
                                    {
                                        hosErrorId = hosErrorId+",7";

                                    }
                                }
                            }
                        }
                        else if (CalculateRemainingShiftHours(context) == 0 && longestSleeperBerthHourForSingleShift<=600 && longestOffDutyHourForSingleShift<=600
                                && !"Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))
                                &&!("Sleep Berth".equals(getLastStatus)) && !("Off Duty".equals(getLastStatus))
                                && !("34 HR Restart".equals(SaveSharedPreference.getDriversSelectedStatus(context))) && !("30 Minute Break".equals(getLastStatus)))//14thNov
                        {
                            if ((longestOffDutyHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift >= 120)
                                    || (longestOffDutyHourForSingleShift >= 120 && longestSleeperBerthHourForSingleShift >= 480)
                                    || (longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                                    || ((SaveSharedPreference.getMinTwoHourSleeperBerth(DriverStatusActivity.this)) && longestOffDutyHourForSingleShift >= 480)
                                    || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(DriverStatusActivity.this)) && longestSleeperBerthHourForSingleShift >= 480)
                            {
                                //the control will be here when there will be a split sleeper berth...
                            }
                            else
                            {
                                List<String> list = Arrays.asList(hosErrorId.split(","));
                                UpdateErrorIfNotPresent("On duty for more than "+shiftHoursAssigned+" hours", tableId);
                                if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                                {
                                    hosErrorId = "7";

                                }
                                else if (list.contains("7") || ("7").equals(hosErrorId))
                                {
                                    System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                                }
                                else
                                {
                                    hosErrorId = hosErrorId+",7";

                                }
                            }
                        }

                        SaveSharedPreference.StatusChanged(DriverStatusActivity.this, false);
                    }
                    else if (longestOffDutyHourForSingleShift >= 480 || (longestOffDutyPlusSleeperBerthForSingleShift >= 480) )
                    {
                        //if (totalShiftHoursForWholeWeek >= 840 && assignedWeeklyCycleMinutes >= 24)
                        //{
                        hoursInMilli = shiftHoursAssigned*3600000;
                        String shiftHoursHms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriverShift.setText(shiftHoursHms);


                        hoursInMilli = shiftDrivingHoursAssigned*3600000;
                        String shiftDrivingHoursAssignedHms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriving.setText(shiftDrivingHoursAssignedHms);

                        if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                        {
                            shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                            SaveSharedPreference.AdverseExemptionsTaken(context, true, Integer.parseInt(drivingTotalHours));
                            //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                        }

                        /*if (SaveSharedPreference.getAdverseExemptionsTakenStatus(context))
                        {
                            shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                            //SaveSharedPreference.AdverseExemptionsTaken(context, false, shiftDrivingHoursAssigned);
                        }*/
                        //}
                    }
                    showDialogue = true;
                }

                else if (longestOffDutyHourForSingleShift >= 480 || (longestOffDutyPlusSleeperBerthForSingleShift >= 480))
                //|| (SaveSharedPreference.getMinTwoHoursOffDutyStatus(context)) && longestOffDutyHourForSingleShift > 480)
                {

                    System.out.println("Reset Daily Cycle, after 600 minutes");
                    if (SaveSharedPreference.getStatusChanged(context))
                    {
                        if (!("Sleep Berth".equals(getLastStatus)) && !("Off Duty".equals(getLastStatus))
                                && !("34 HR Restart".equals(SaveSharedPreference.getDriversSelectedStatus(context))) && !("30 Minute Break".equals(getLastStatus))
                                && !("Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))))
                        {
                            longestOffDutyHourForSingleShift = 0;
                            longestSleeperBerthHourForSingleShift = 0;
                            longestOffDutyHour = 0;
                            longestDrivingHours = 0;
                            longestDrivingHoursForConsecutiveRecords = 0;
                            longestDrivingHoursForConsecutiveRecordsHos = 0;
                            longestSleeperBerthHour = 0;
                            thirtyFourHourRestart = 0;
                            longestDrivingHoursHos = 0;
                            offsleepforbreak = 0;
                            xdBreakCounter=0;

                            ////////////////////////////
                            longestOffDutyPlusSleeperBerth = 0;
                            continuousOffSleeperBerthCounter = 0;
                            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                            longestOffDutyPlusSleeperBerthForSingleShift = 0;
                            offDutyPlusSleeperBerth = 0;
                            ////////////////////////////////////////

                            continousDrivingCounter = 0;
                            continousDrivingCounterHos = 0;
                            continusOffDutyCounter = 0;
                            continusSleeperBerthCounter = 0;
                            continuous34HourRestartCounter = 0;
                            continuous30MinuteBreakCounter = 0;
                            longestSleeperBerthHourForPrevRecords = 0;

                            if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                            {
                                shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                                SaveSharedPreference.AdverseExemptionsTaken(context, false, Integer.parseInt(drivingTotalHours));
                                //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                            }

                            System.out.println("starting new trip");
                            int cnt = SaveSharedPreference.getDayCount(DriverStatusActivity.this);
                            SaveSharedPreference.DayCounter(DriverStatusActivity.this, ++cnt);

                            dbLogs.updateShiftCount(tableId, String.valueOf(cnt));

                            if(exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions"))
                            {
                                exemptionSelected = "0";
                            }

                            totalShiftHours = 0;
                            totalDrivingHours = 0;
                            totalOffDutyHours = 0;
                            totalSleeperBerth = 0;

                            System.out.println("Reset Total Shift to zero from else if");

                            SaveSharedPreference.MinTwoHoursOffDuty(DriverStatusActivity.this, false);
                            SaveSharedPreference.MinTwoHourSleeperBerth(DriverStatusActivity.this, false);

                            //  UpdatesHosValuesToTimerAtTheEndOfDailyShift();
                            SaveSharedPreference.StatusChanged(DriverStatusActivity.this, false);
                            SaveSharedPreference.AdverseExemptionsTaken(context, false, shiftDrivingHoursAssigned);
                            SaveSharedPreference.SleeperBerthExtesionStatus(context, false, 0);
                            assignTotalShiftHoursToGlobalVariable();
                            UpdatesHosValuesToTimerAtTheEndOfDailyShift();

                            SaveSharedPreference.ThirtyMinuteBreakError(DriverStatusActivity.this, false);
                            SaveSharedPreference.FourteenSixteenHoursError(DriverStatusActivity.this, false);
                            SaveSharedPreference.SixtySevntyHourError(DriverStatusActivity.this, false);
                            SaveSharedPreference.SevenEightDaysError(DriverStatusActivity.this, false);
                            SaveSharedPreference.DrivingOverElevenHours(DriverStatusActivity.this, false);

                            hosErrorId = "0";
                        }
                    }

                    else if (longestOffDutyHourForSingleShift >= 480 || (longestOffDutyPlusSleeperBerthForSingleShift >= 480))
                    {
                        System.out.println("Inside Else Reset Daily Cycle, after 600 minutes");

                        //if (totalShiftHoursForWholeWeek >= 840 && assignedWeeklyCycleMinutes >= 24)
                        //{
                        hoursInMilli = shiftHoursAssigned*3600000;
                        String hmsShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriverShift.setText(hmsShift);

                        hoursInMilli = shiftDrivingHoursAssigned*3600000;
                        String hmsDriving = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriving.setText(hmsDriving);

                        if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                        {
                            System.out.println("Inside Else Reset Daily Cycle, after 600 minutes Adverse Conditions");
                            shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                            SaveSharedPreference.AdverseExemptionsTaken(context, true, Integer.parseInt(drivingTotalHours));
                            //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                        }
                        //}
                    }

                    showDialogue = true;
                }

                if ((longestSleeperBerthHourForPrevRecords >= 120 && longestSleeperBerthHourForSingleShift >= 480))
                {

                }


                if (totalDutyHoursForLastSevenDaysGlobal <= 0 && "Driving".equals(GetCurrentStatusFromDatabase(context)))
                {
                    List<String> list = Arrays.asList(hosErrorId.split(","));
                    if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                    {
                        hosErrorId = "2";

                    }
                    else if (list.contains("2") || ("2").equals(hosErrorId))
                    {
                        System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                    }
                    else
                    {
                        hosErrorId = hosErrorId+",2";

                    }

                    System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                    UpdateErrorIfNotPresent("On Duty for more than "+hoursAssigned+" Hours", tableId);
                }


                if (totalDrivingHours > (shiftDrivingHoursAssigned*60))
                {
                    if (getLastStatus.equals("Driving"))
                    {
                        System.out.println(errorValue+", Driving over the "+ shiftDrivingHoursAssigned +" Hours Limit");
                        List<String> list = Arrays.asList(hosErrorId.split(","));

                        if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                        {
                            hosErrorId = "6";

                        }
                        else if (list.contains("6") || ("6").equals(hosErrorId))
                        {
                            System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                        }
                        else
                        {
                            hosErrorId = hosErrorId+",6";

                        }


                        System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                        UpdateErrorIfNotPresent("Driving over the "+ shiftDrivingHoursAssigned +" Hours Limit", tableId);
                        SaveSharedPreference.HosErrorStatus(DriverStatusActivity.this, true);
                    }
                }


                System.out.println("--------------------------> Get Every Minute Update <------------------------");
                System.out.println("Longest Sleeper berth minutes Single Shift --- >"+longestSleeperBerthHourForSingleShift);
                System.out.println("Longest Sleeper berth minutes --- >"+longestSleeperBerthHour);
                System.out.println("Longest Off duty minutes Single Shift --- >"+longestOffDutyHourForSingleShift);
                System.out.println("Longest Off duty minutes --- >"+longestOffDutyHour);
                System.out.println("total on duty minutes --- >"+totalOnDutyHours);
                System.out.println("total off duty minutes --- >"+totalOffDutyHours);
                System.out.println("break minutes --- >"+breakHours);
                System.out.println("long driving minutes --- >"+longestDrivingHoursHos);
                System.out.println("Total Weekly Hours minutes --- >"+totalShiftHoursForWholeWeek);
                System.out.println("Total Shift minutes --- >"+totalShiftHours);
                System.out.println("Total Driving Minutes --- >"+totalDrivingHours);
                System.out.println("Assigned Shift Time --- >"+totalShiftTime);
                System.out.println("34 Hour Restart Time --- >"+thirtyFourHourRestart);
                System.out.println("longestSleeperBerthHourForPrevRecords --- >"+longestSleeperBerthHourForPrevRecords);
                System.out.println("totalDutyHoursForLastSevenDaysGlobal --- > "+totalDutyHoursForLastSevenDaysGlobal);
            }
            else // For Property carrying vehicles
            {
                //if (SaveSharedPreference.getSleeperBerthStatus(DriverStatusActivity.this) && longestSleeperBerthHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift <=600)//Modified 24thOct0901PM
                if (longestSleeperBerthHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift <=600)
                {
                    //System.out.println("endTimeValueLatestInDbFormat --> "+endTimeValueLatestInDbFormat);
                    //System.out.println("shift count --> "+SaveSharedPreference.getDayCount(DriverStatusActivity.this));
                    Cursor getAllPreviousRecordsCursor = dbLogs.getAllPreviousRecordsForCurrentShift(endTimeValueLatestInDbFormat,
                            SaveSharedPreference.getDayCount(DriverStatusActivity.this));//To be replaced with dbvalues

                    //System.out.println("getAllPreviousRecordsCursor --> "+cursorToString(getAllPreviousRecordsCursor));

                    if (getAllPreviousRecordsCursor != null)
                    {
                        while (getAllPreviousRecordsCursor.moveToNext())
                        {
                            String idValue2 = getAllPreviousRecordsCursor.getString(getAllPreviousRecordsCursor.getColumnIndex("_id"));
                            String shiftCount2 = getAllPreviousRecordsCursor.getString(getAllPreviousRecordsCursor.getColumnIndex("shift_count"));
                            String status2 = getAllPreviousRecordsCursor.getString(getAllPreviousRecordsCursor.getColumnIndex("status"));
                            String startDate2 = getAllPreviousRecordsCursor.getString(getAllPreviousRecordsCursor.getColumnIndex("start_date"));
                            String endDate2 = getAllPreviousRecordsCursor.getString(getAllPreviousRecordsCursor.getColumnIndex("end_date"));
                            String startTime2 = getAllPreviousRecordsCursor.getString(getAllPreviousRecordsCursor.getColumnIndex("start_time"));
                            String endTime2 = getAllPreviousRecordsCursor.getString(getAllPreviousRecordsCursor.getColumnIndex("end_time"));
                            String endDateTimeForDB2 = getAllPreviousRecordsCursor.getString(getAllPreviousRecordsCursor.getColumnIndex("date_time"));


                            if(Integer.valueOf(idValue2) > 1 && "Sleep Berth".equals(GetCurrentStatusFromDatabase(context)))
                            {
                                final Cursor previousRecordCursor  = dbLogs.getPreviousRecordHos(endDateTimeForDB2);
                                if (previousRecordCursor != null)
                                {
                                    while (previousRecordCursor.moveToNext())
                                    {
                                        String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                                        String shiftCount = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("shift_count"));
                                        if ("Sleep Berth".equals(status1) && GetCurrentShiftCountFromDatabase(context).equals(shiftCount))
                                        {
                                            String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                                            String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                                            longestSleeperBerthHourForPrevRecords = CalculateTimeDifference(startDate1, startTime1, endDate2,endTime2); //test
                                            System.out.print("longestSleeperBerthHourForPrevRecords --> "+longestSleeperBerthHourForPrevRecords);
                                        }
                                    }
                                    previousRecordCursor.close();
                                }
                            }

                            if ("Sleep Berth".equals(status2) && "Sleep Berth".equals(GetCurrentStatusFromDatabase(context)) && GetCurrentShiftCountFromDatabase(context).equals(shiftCount2))
                            {
                                long sleeperBerthDiff = CalculateTimeDifference(startDate2, startTime2, endDate2,endTime2);
                                if (sleeperBerthDiff > longestSleeperBerthHourForPrevRecords)
                                {
                                    longestSleeperBerthHourForPrevRecords = sleeperBerthDiff;
                                }
                            }
                        }
                        getAllPreviousRecordsCursor.close();
                    }

                }

                if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                {
                    exemptionSelected = "Adverse Conditions";
                    //Toast.makeText(this, "Adverse Condition exemption Added", Toast.LENGTH_SHORT).show();
                    if (!SaveSharedPreference.getAdverseExemptionsTakenStatus(context))
                    {
                        //shiftDrivingHoursAssigned = shiftDrivingHoursAssignedTmp + 2; //Before Covid19 Changes
                        shiftDrivingHoursAssigned = shiftDrivingHoursAssignedTmp + 4; //Covid19 changed this value
                        SaveSharedPreference.AdverseExemptionsTaken(context, true, shiftDrivingHoursAssigned);
                    }
                    //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, true);
                }
                else
                {
                    shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                }

                GetCurrentStatusFromDatabase(DriverStatusActivity.this);

                final Cursor cursor = dbLogs.getErrorColumnRecordById(tableId);
                if (cursor != null)
                {
                    while (cursor.moveToNext())
                    {
                        errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                        errorValuearr = errorValue.split(",");
                        //System.out.println("Error Value --> "+errorValuearr);
                    }
                    cursor.close();
                }

                if (assignedWeeklyCycleMinutes <= 0)
                {
                    weeklyHourReset = true;
                }

                if (longestOffDutyHour > 2040 || thirtyFourHourRestart > 2040 || longestOffDutyPlusSleeperBerthForSingleShift > 2040)
                {
                    System.out.println("Reset Weekly Cycle, 34 hour reset eligible ");
                    if (SaveSharedPreference.getStatusChanged(DriverStatusActivity.this))
                    {
                        if (!("Sleep Berth".equals(getLastStatus)) && !("Off Duty".equals(getLastStatus))
                                && !("34 HR Restart".equals(SaveSharedPreference.getDriversSelectedStatus(context))) && !("30 Minute Break".equals(getLastStatus))
                                && !("Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))))
                        {
                            System.out.println("Reset Weekly Cycle, 34 hour reset clicked ");
                            SaveSharedPreference.SixteenHourHaul(DriverStatusActivity.this, false); // for resetting 16 hour haul exemption if taken
                            drivingHourDiff=0; totalDrivingHours = 0; longestDrivingHours = 0; totalOnDutyHours = 0; totalOffDutyHours = 0;
                            sleeperBerthDiff=0; longestSleeperBerthHour = 0; breakHours = 0; longestOffDutyHour = 0; thirtyFourHourRestart = 0;
                            longestOffDutyHourForSingleShift = 0; longestSleeperBerthHourForSingleShift = 0; totalShiftHours = 0;
                            totalShiftHoursForWholeWeek = hoursAssigned*60;


                            hosErrorId = "0";
                            if(exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions") || exemptionSelected.equals("16 Hour Short Haul Exception"))
                            {
                                exemptionSelected = "0";
                            }

                            SaveSharedPreference.DrivingStatusInterrupted(DriverStatusActivity.this, false);
                            SaveSharedPreference.SaveShiftDrivingTime(DriverStatusActivity.this, 0, false);
                            SaveSharedPreference.SaveShiftTime(context,0,false);
                            SaveSharedPreference.SleeperBerthEnabledData(DriverStatusActivity.this, 0,
                                    SaveSharedPreference.getShiftTimerValue(DriverStatusActivity.this));
                            exemptionSelected = "0";

                            SaveSharedPreference.FourteenSixteenHoursError(DriverStatusActivity.this, false);
                            SaveSharedPreference.SixtySevntyHourError(DriverStatusActivity.this, false);
                            SaveSharedPreference.SevenEightDaysError(DriverStatusActivity.this, false);
                            SaveSharedPreference.ThirtyMinuteBreakError(DriverStatusActivity.this, false);
                            SaveSharedPreference.DrivingOverElevenHours(DriverStatusActivity.this, false);
                            SaveSharedPreference.WeeklyCycleInterupted(context,false,0);

                            System.out.println("starting new Week");
                            int weekCnt = SaveSharedPreference.getWeekCounter(DriverStatusActivity.this);
                            SaveSharedPreference.WeekCounter(DriverStatusActivity.this, ++weekCnt);

                            int cnt = SaveSharedPreference.getDayCount(DriverStatusActivity.this);
                            SaveSharedPreference.DayCounter(DriverStatusActivity.this, ++cnt);

                            dbLogs.updateShiftCount(tableId, String.valueOf(cnt));
                            dbLogs.updateWeeklyShiftCount(tableId, String.valueOf(weekCnt));

                            totalShiftHours = 0;
                            totalDrivingHours = 0;
                            totalOffDutyHours = 0;
                            thirtyFourHourRestart = 0;
                            longestDrivingHoursHos = 0;
                            longestDrivingHoursForConsecutiveRecords = 0;
                            longestDrivingHoursForConsecutiveRecordsHos = 0;
                            offsleepforbreak = 0;
                            xdBreakCounter=0;

                            ////////////////////////////
                            longestOffDutyPlusSleeperBerth = 0;
                            continuousOffSleeperBerthCounter = 0;
                            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                            longestOffDutyPlusSleeperBerthForSingleShift = 0;
                            offDutyPlusSleeperBerth = 0;
                            ////////////////////////////////////////

                            continousDrivingCounter = 0;
                            continousDrivingCounterHos = 0;
                            continusOffDutyCounter = 0;
                            continusSleeperBerthCounter = 0;
                            continuous34HourRestartCounter = 0;
                            continuous30MinuteBreakCounter = 0;
                            longestSleeperBerthHourForPrevRecords = 0;
                            dbLogs.updateStatusTable(1, "false");
                            //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                            assignedWeeklyCycleMinutes = noOfDaysAssinged*24*60;

                            SaveSharedPreference.MinTwoHoursOffDuty(DriverStatusActivity.this, false);
                            SaveSharedPreference.MinTwoHourSleeperBerth(DriverStatusActivity.this, false);
                            SaveSharedPreference.HosErrorStatus(DriverStatusActivity.this, false);

                            drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
                            shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                            //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                            //   UpdatesHosValuesToTimerAtTheEndOfWeeklyShift();
                            SaveSharedPreference.AdverseExemptionsTaken(context, false, shiftDrivingHoursAssigned);
                            SaveSharedPreference.SleeperBerthExtesionStatus(context, false, 0);
                            assignTotalShiftHoursToGlobalVariable();
                            UpdatesHosValuesToTimerAtTheEndOfWeeklyShift();
                        }
                        SaveSharedPreference.StatusChanged(DriverStatusActivity.this, false);
                    }
                    else if (longestOffDutyHour > 2040 || thirtyFourHourRestart > 2040 || longestOffDutyPlusSleeperBerthForSingleShift > 2040)
                    {

                        hoursInMilli = shiftHoursAssigned*3600000;
                        String shiftHoursHms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriverShift.setText(shiftHoursHms);

                        hoursInMilli = hoursAssigned*3600000;
                        String hoursAssignedHms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtCycleStatus.setText(hoursAssignedHms);

                        hoursInMilli = shiftDrivingHoursAssigned*3600000;
                        String shiftDrivingHoursAssignedHms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriving.setText(shiftDrivingHoursAssignedHms);


                        if (SaveSharedPreference.getAdverseExemptionsTakenStatus(context))
                        {
                            shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                            //SaveSharedPreference.AdverseExemptionsTaken(context, false, shiftDrivingHoursAssigned);
                        }

                        errorList.clear();
                        errorRelativeLayout.setVisibility(View.GONE);
                    }

                }

                final Cursor cursorNew = dbLogs.getOnlySelectedShiftRecordsFromActivityTable(String.valueOf(SaveSharedPreference.getDayCount(DriverStatusActivity.this)));
                {
                    if (cursorNew != null)
                    {
                        while (cursorNew.moveToNext())
                        {
                            String errorValue = cursorNew.getString(cursorNew.getColumnIndex("error_hos"));
                        }
                        cursorNew.close();
                    }
                    else
                    {
                        System.out.println("No Errors");
                    }
                }

                if(totalShiftHours > totalShiftTime )
                {
                    System.out.println("totalShiftHours > totalShiftTime ---> ");
                    System.out.println("Reset Daily Cycle,");
                    if (SaveSharedPreference.getStatusChanged(DriverStatusActivity.this))
                    {
                        if (!("Sleep Berth".equals(getLastStatus)) && !("Off Duty".equals(getLastStatus))
                                && !("34 HR Restart".equals(SaveSharedPreference.getDriversSelectedStatus(context))) && !("30 Minute Break".equals(getLastStatus))
                                && !("Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))))
                        {
                            if ((longestOffDutyHourForSingleShift >= 600) || (longestSleeperBerthHourForSingleShift >= 600)
                                    || (thirtyFourHourRestart >= 600)
                                    || (longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                                    //|| (longestOffDutyHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift >= 120) //Pre Covid19
                                    || (longestOffDutyHourForSingleShift >= 420 && longestSleeperBerthHourForSingleShift >= 180)// Post Covid19
                                    //|| (longestOffDutyHourForSingleShift >= 120 && longestSleeperBerthHourForSingleShift >= 480) // Pre Covid19
                                    || (longestOffDutyHourForSingleShift >= 180 && longestSleeperBerthHourForSingleShift >= 420)// Post Covid19
                                    //|| ((SaveSharedPreference.getMinTwoHourSleeperBerth(DriverStatusActivity.this)) && longestOffDutyHourForSingleShift >= 480)
                                    || ((SaveSharedPreference.getMinTwoHourSleeperBerth(DriverStatusActivity.this)) && longestOffDutyHourForSingleShift >= 420)
                                    //|| (SaveSharedPreference.getMinTwoHoursOffDutyStatus(DriverStatusActivity.this)) && longestSleeperBerthHourForSingleShift >= 480
                                    || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(DriverStatusActivity.this)) && longestSleeperBerthHourForSingleShift >= 420
                                    //|| (longestSleeperBerthHourForPrevRecords >= 120 && longestSleeperBerthHourForSingleShift >= 480) // Pre Covid19
                                    || (longestSleeperBerthHourForPrevRecords >= 180 && longestSleeperBerthHourForSingleShift >= 420) // Post Covid19
                            )
                            {
                                //if (longestOffDutyHourForSingleShift > 600)
                                //{
                                longestOffDutyHourForSingleShift = 0;
                                //}
                                //if (longestSleeperBerthHourForSingleShift > 480 || longestSleeperBerthHourForSingleShift > 600)
                                //{
                                longestSleeperBerthHourForSingleShift = 0;
                                //}

                                longestDrivingHours = 0;
                                longestDrivingHoursForConsecutiveRecords = 0;
                                longestDrivingHoursForConsecutiveRecordsHos = 0;
                                longestSleeperBerthHour = 0;
                                longestOffDutyHour = 0;
                                totalOnDutyHours = 0;
                                longestDrivingHoursHos = 0;
                                offsleepforbreak = 0;
                                xdBreakCounter=0;

                                ////////////////////////////
                                longestOffDutyPlusSleeperBerth = 0;
                                continuousOffSleeperBerthCounter = 0;
                                LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                                longestOffDutyPlusSleeperBerthForSingleShift = 0;
                                offDutyPlusSleeperBerth = 0;
                                ////////////////////////////////////////

                                continousDrivingCounter = 0;
                                continousDrivingCounterHos = 0;
                                continusOffDutyCounter = 0;
                                continusSleeperBerthCounter = 0;
                                continuous34HourRestartCounter = 0;
                                continuous30MinuteBreakCounter = 0;
                                longestSleeperBerthHourForPrevRecords = 0;
                                SaveSharedPreference.DrivingStatusInterrupted(DriverStatusActivity.this, false);
                                SaveSharedPreference.SaveShiftDrivingTime(DriverStatusActivity.this, 0, false);
                                SaveSharedPreference.SleeperBerthEnabledData(DriverStatusActivity.this, 0,
                                        SaveSharedPreference.getShiftTimerValue(DriverStatusActivity.this));

                                if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                                {
                                    shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                                    SaveSharedPreference.AdverseExemptionsTaken(context, false, Integer.parseInt(drivingTotalHours));
                                    //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                                }

                                System.out.println("starting new trip");
                                int cnt = SaveSharedPreference.getDayCount(DriverStatusActivity.this);
                                SaveSharedPreference.DayCounter(DriverStatusActivity.this, ++cnt);

                                dbLogs.updateShiftCount(tableId, String.valueOf(cnt));

                                totalShiftHours = 0;
                                totalDrivingHours = 0;
                                totalOffDutyHours = 0;
                                thirtyFourHourRestart = 0;
                                SaveSharedPreference.HundredMileRadius(DriverStatusActivity.this, false);//Reset Hundred Mile Status id selected
                                dbLogs.updateStatusTable(1, "true");
                                System.out.println("Updated value to True total shift > 14 hrs");
                                //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                            /*List<String> list = Arrays.asList(hosErrorId.split(","));
                            if (list.contains("2") || "2".equals(hosErrorId) )
                            {

                            }
                            if (hosErrorId.equals("1") || hosErrorId.equals("4") ||hosErrorId.equals("5"))
                            {
                                hosErrorId = "0";
                            }*/

                                hosErrorId = "0";

                                SaveSharedPreference.ThirtyMinuteBreakError(context, false);
                                SaveSharedPreference.DrivingOverElevenHours(context, false);

                                SaveSharedPreference.FourteenSixteenHoursError(context, false);
                                SaveSharedPreference.SixtySevntyHourError(DriverStatusActivity.this, false);
                                SaveSharedPreference.SevenEightDaysError(DriverStatusActivity.this, false);

                                SaveSharedPreference.MinTwoHoursOffDuty(context, false);
                                SaveSharedPreference.MinTwoHourSleeperBerth(context, false);
                                SaveSharedPreference.HosErrorStatus(context, false);

                                drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(context);
                                shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                                // UpdatesHosValuesToTimerAtTheEndOfDailyShift();
                                //SaveSharedPreference.AdverseExemptionsEnabled(context, false);
                                SaveSharedPreference.SleeperBerthExtesionStatus(context, false, 0);
                                assignTotalShiftHoursToGlobalVariable();
                                UpdatesHosValuesToTimerAtTheEndOfDailyShift();


                            }
                            else
                            {
                                if (!CheckForCurrentExemptionForCurrentShift("Emergency"))//Changed
                                {
                                    List<String> list = Arrays.asList(hosErrorId.split(","));

                                    SaveSharedPreference.HosErrorStatus(DriverStatusActivity.this, true);
                                    UpdateErrorIfNotPresent("On duty for more than "+shiftHoursAssigned+" hours", tableId);//newly added

                                    if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                                    {
                                        hosErrorId = "1";

                                    }
                                    else if (list.contains("1") || ("1").equals(hosErrorId))
                                    {
                                        System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                                    }
                                    else
                                    {
                                        hosErrorId = hosErrorId+",1";

                                    }
                                }
                            }
                        }
                        else if (CalculateRemainingShiftHours(context) == 0 && longestSleeperBerthHourForSingleShift<=600 && longestOffDutyHourForSingleShift<=600
                                && !"Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))
                                &&!("Sleep Berth".equals(getLastStatus)) && !("Off Duty".equals(getLastStatus))
                                && !("34 HR Restart".equals(SaveSharedPreference.getDriversSelectedStatus(context))) && !("30 Minute Break".equals(getLastStatus)))//14thNov
                        {
                            if ((longestOffDutyHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift >= 120)
                                    || (longestOffDutyHourForSingleShift >= 120 && longestSleeperBerthHourForSingleShift >= 480)
                                    || (longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                                    || ((SaveSharedPreference.getMinTwoHourSleeperBerth(DriverStatusActivity.this)) && longestOffDutyHourForSingleShift >= 480) //Split Sleeper Berth
                                    || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(DriverStatusActivity.this)) && longestSleeperBerthHourForSingleShift >= 480) //Split Sleeper Berth
                            {
                                //the control will be here when there will be a split sleeper berth...
                            }
                            else
                            {
                                List<String> list = Arrays.asList(hosErrorId.split(","));
                                UpdateErrorIfNotPresent("On duty for more than "+shiftHoursAssigned+" hours", tableId);
                                if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                                {
                                    hosErrorId = "1";

                                }
                                else if (list.contains("1") || ("1").equals(hosErrorId))
                                {
                                    System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                                }
                                else
                                {
                                    hosErrorId = hosErrorId+",1";

                                }
                            }
                        }

                        SaveSharedPreference.StatusChanged(DriverStatusActivity.this, false);
                    }
                    else if ((longestOffDutyHourForSingleShift >= 600 || longestSleeperBerthHourForSingleShift >=600)
                            ||(thirtyFourHourRestart >= 600)
                            ||(longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                            //|| (longestOffDutyHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift >= 120)// Pre Covid19
                            || (longestOffDutyHourForSingleShift >= 420 && longestSleeperBerthHourForSingleShift >= 180)// Post Covid19
                            //|| (longestOffDutyHourForSingleShift >= 120 && longestSleeperBerthHourForSingleShift >= 480)// Pre Covid19
                            || (longestOffDutyHourForSingleShift >= 180 && longestSleeperBerthHourForSingleShift >= 420)// Post Covid19
                            || ((SaveSharedPreference.getMinTwoHourSleeperBerth(DriverStatusActivity.this)) && longestOffDutyHourForSingleShift >= 420)
                            || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(DriverStatusActivity.this)) && longestSleeperBerthHourForSingleShift >= 420
                            //|| (longestSleeperBerthHourForPrevRecords >= 120 && longestSleeperBerthHourForSingleShift >= 480)// Pre Covid19
                            || (longestSleeperBerthHourForPrevRecords >= 180 && longestSleeperBerthHourForSingleShift >= 420)// Post Covid19
                            )
                    {
                        //if (totalShiftHoursForWholeWeek >= 840 && assignedWeeklyCycleMinutes >= 24)
                        //{
                        hoursInMilli = shiftHoursAssigned*3600000;
                        String shiftHoursHms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriverShift.setText(shiftHoursHms);


                        hoursInMilli = shiftDrivingHoursAssigned*3600000;
                        String shiftDrivingHoursAssignedHms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriving.setText(shiftDrivingHoursAssignedHms);

                        if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                        {
                            shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                            SaveSharedPreference.AdverseExemptionsTaken(context, true, Integer.parseInt(drivingTotalHours));
                            //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                        }

                        /*if (SaveSharedPreference.getAdverseExemptionsTakenStatus(context))
                        {
                            shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                            //SaveSharedPreference.AdverseExemptionsTaken(context, false, shiftDrivingHoursAssigned);
                        }*/
                        //}
                    }
                    showDialogue = true;
                }

                else if ((longestOffDutyHourForSingleShift >= 600) || (longestSleeperBerthHourForSingleShift >= 600)
                        || (thirtyFourHourRestart >= 600)
                        || (longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                        //|| (longestOffDutyHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift >= 120) //Pre Covid19
                        || (longestOffDutyHourForSingleShift >= 420 && longestSleeperBerthHourForSingleShift >= 180)
                        //|| (longestOffDutyHourForSingleShift >= 120 && longestSleeperBerthHourForSingleShift >= 480) //Pre Covid19
                        || (longestOffDutyHourForSingleShift >= 180 && longestSleeperBerthHourForSingleShift >= 420)
                        //|| ((SaveSharedPreference.getMinTwoHourSleeperBerth(context)) && longestOffDutyHourForSingleShift >= 480) //Pre Covid19
                        || ((SaveSharedPreference.getMinTwoHourSleeperBerth(context)) && longestOffDutyHourForSingleShift >= 420)
                        //|| (SaveSharedPreference.getMinTwoHoursOffDutyStatus(context)) && longestSleeperBerthHourForSingleShift >= 480 //Pre Covid19
                        || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(context)) && longestSleeperBerthHourForSingleShift >= 420
                        //|| (longestSleeperBerthHourForPrevRecords >= 120 && longestSleeperBerthHourForSingleShift >= 480) //Pre Covid19
                        || (longestSleeperBerthHourForPrevRecords >= 180 && longestSleeperBerthHourForSingleShift >= 420)
                )
                //|| (SaveSharedPreference.getMinTwoHoursOffDutyStatus(context)) && longestOffDutyHourForSingleShift > 480)
                {

                    System.out.println("Reset Daily Cycle, after 600 minutes");
                    if (SaveSharedPreference.getStatusChanged(context))
                    {
                        if (!("Sleep Berth".equals(getLastStatus)) && !("Off Duty".equals(getLastStatus))
                                && !("34 HR Restart".equals(SaveSharedPreference.getDriversSelectedStatus(context))) && !("30 Minute Break".equals(getLastStatus))
                                && !("Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))))
                        {
                            longestOffDutyHourForSingleShift = 0;
                            longestSleeperBerthHourForSingleShift = 0;
                            longestOffDutyHour = 0;
                            longestDrivingHours = 0;
                            longestDrivingHoursForConsecutiveRecords = 0;
                            longestDrivingHoursForConsecutiveRecordsHos = 0;
                            longestSleeperBerthHour = 0;
                            thirtyFourHourRestart = 0;
                            longestDrivingHoursHos = 0;
                            offsleepforbreak = 0;
                            xdBreakCounter=0;

                            ////////////////////////////
                            longestOffDutyPlusSleeperBerth = 0;
                            continuousOffSleeperBerthCounter = 0;
                            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                            longestOffDutyPlusSleeperBerthForSingleShift = 0;
                            offDutyPlusSleeperBerth = 0;
                            ////////////////////////////////////////

                            continousDrivingCounter = 0;
                            continousDrivingCounterHos = 0;
                            continusOffDutyCounter = 0;
                            continusSleeperBerthCounter = 0;
                            continuous34HourRestartCounter = 0;
                            continuous30MinuteBreakCounter = 0;
                            longestSleeperBerthHourForPrevRecords = 0;

                            if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                            {
                                shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                                SaveSharedPreference.AdverseExemptionsTaken(context, false, Integer.parseInt(drivingTotalHours));
                                //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                            }

                            System.out.println("starting new trip");
                            int cnt = SaveSharedPreference.getDayCount(DriverStatusActivity.this);
                            SaveSharedPreference.DayCounter(DriverStatusActivity.this, ++cnt);

                            dbLogs.updateShiftCount(tableId, String.valueOf(cnt));

                            if(exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions"))
                            {
                                exemptionSelected = "0";
                            }

                            totalShiftHours = 0;
                            totalDrivingHours = 0;
                            totalOffDutyHours = 0;

                            System.out.println("Reset Total Shift to zero from else if");

                            SaveSharedPreference.MinTwoHoursOffDuty(DriverStatusActivity.this, false);
                            SaveSharedPreference.MinTwoHourSleeperBerth(DriverStatusActivity.this, false);

                            //  UpdatesHosValuesToTimerAtTheEndOfDailyShift();
                            SaveSharedPreference.StatusChanged(DriverStatusActivity.this, false);
                            SaveSharedPreference.AdverseExemptionsTaken(context, false, shiftDrivingHoursAssigned);
                            SaveSharedPreference.SleeperBerthExtesionStatus(context, false, 0);
                            assignTotalShiftHoursToGlobalVariable();
                            UpdatesHosValuesToTimerAtTheEndOfDailyShift();

                            SaveSharedPreference.ThirtyMinuteBreakError(DriverStatusActivity.this, false);
                            SaveSharedPreference.FourteenSixteenHoursError(DriverStatusActivity.this, false);
                            SaveSharedPreference.SixtySevntyHourError(DriverStatusActivity.this, false);
                            SaveSharedPreference.SevenEightDaysError(DriverStatusActivity.this, false);
                            SaveSharedPreference.DrivingOverElevenHours(DriverStatusActivity.this, false);

                            hosErrorId = "0";
                        }
                    }

                    else if (((longestOffDutyHourForSingleShift >= 600) || (longestSleeperBerthHourForSingleShift >= 600)
                            ||(thirtyFourHourRestart >= 600)
                            ||(longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                            //|| (longestOffDutyHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift >= 120) //Pre Covid19
                            || (longestOffDutyHourForSingleShift >= 420 && longestSleeperBerthHourForSingleShift >= 180) //Post Covid19
                            //|| (longestOffDutyHourForSingleShift >= 120 && longestSleeperBerthHourForSingleShift >= 480) //Pre Covid19
                            || (longestOffDutyHourForSingleShift >= 180 && longestSleeperBerthHourForSingleShift >= 420) //Post Covid19
                            //|| ((SaveSharedPreference.getMinTwoHourSleeperBerth(DriverStatusActivity.this)) && longestOffDutyHourForSingleShift >= 480) //Pre Covid19
                            || ((SaveSharedPreference.getMinTwoHourSleeperBerth(DriverStatusActivity.this)) && longestOffDutyHourForSingleShift >= 420) //Post Covid19
                            //|| (SaveSharedPreference.getMinTwoHoursOffDutyStatus(DriverStatusActivity.this)) && longestSleeperBerthHourForSingleShift >= 480) //Pre Covid19
                            || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(DriverStatusActivity.this)) && longestSleeperBerthHourForSingleShift >= 420) //Post Covid19
                            //|| (longestSleeperBerthHourForPrevRecords >= 120 && longestSleeperBerthHourForSingleShift >= 480) //Pre Covid19
                            || (longestSleeperBerthHourForPrevRecords >= 180 && longestSleeperBerthHourForSingleShift >= 420)) //Post Covid19
                    {
                        System.out.println("Inside Else Reset Daily Cycle, after 600 minutes");

                        //if (totalShiftHoursForWholeWeek >= 840 && assignedWeeklyCycleMinutes >= 24)
                        //{
                        hoursInMilli = shiftHoursAssigned*3600000;
                        String hmsShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriverShift.setText(hmsShift);

                        hoursInMilli = shiftDrivingHoursAssigned*3600000;
                        String hmsDriving = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(hoursInMilli),
                                TimeUnit.MILLISECONDS.toMinutes(hoursInMilli) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(hoursInMilli)));
                        txtDriving.setText(hmsDriving);

                        if (CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                        {
                            System.out.println("Inside Else Reset Daily Cycle, after 600 minutes Adverse Conditions");
                            shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                            SaveSharedPreference.AdverseExemptionsTaken(context, true, Integer.parseInt(drivingTotalHours));
                            //SaveSharedPreference.AdverseExemptionsEnabled(DriverStatusActivity.this, false);
                        }
                        //}
                    }

                    showDialogue = true;
                }




                if (!"Sleep Berth".equals(GetCurrentStatusFromDatabase(context)) ||  !"Off Duty".equals(GetCurrentStatusFromDatabase(context))
                        ||  !"30 Minute Break".equals(GetCurrentStatusFromDatabase(context))||  !"On Duty".equals(GetCurrentStatusFromDatabase(context)))
                {
                    if (weeklyHourReset)
                    {
                        if (assignedWeeklyCycleMinutes < 0)
                        {
                        /*List<String> list = Arrays.asList(hosErrorId.split(","));
                        if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                        {
                            hosErrorId = "3";

                        }
                        else if (list.contains("3") || ("3").equals(hosErrorId))
                        {
                            System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                        }
                        else
                        {
                            hosErrorId = hosErrorId+",3";

                        }

                        System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);

                        UpdateErrorIfNotPresent("Been on Duty for more than "+noOfDaysAssinged+" Days", tableId);*/
                        }
                    }
                }

                System.out.println("Shift Hours Assigned  --> "+hoursAssigned);
                System.out.println("Total Weekly Hours in Minutes  --> "+hoursAssigned*60);
                //if (totalShiftHoursForWholeWeek > hoursAssigned*60)
                if (totalDutyHoursForLastSevenDaysGlobal <= 0 && "Driving".equals(GetCurrentStatusFromDatabase(context)))
                {
                    List<String> list = Arrays.asList(hosErrorId.split(","));
                    if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                    {
                        hosErrorId = "2";

                    }
                    else if (list.contains("2") || ("2").equals(hosErrorId))
                    {
                        System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                    }
                    else
                    {
                        hosErrorId = hosErrorId+",2";

                    }

                    System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                    UpdateErrorIfNotPresent("On Duty for more than "+hoursAssigned+" Hours", tableId);
                }

                if (longestDrivingHoursHos > 480  && totalOffDutyHours < 30)
                {
                    if (!CheckForCurrentExemptionForCurrentShift("Emergency"))
                    {
                        System.out.println(errorValue+", 30 minute break rest");
                        List<String> list = Arrays.asList(hosErrorId.split(","));

                        if (!CheckForCurrentExemptionForCurrentShift("100 Mile Radius"))
                        {
                            if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                            {
                                hosErrorId = "4";

                            }
                            else if (list.contains("4") || ("4").equals(hosErrorId))
                            {
                                System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                            }
                            else
                            {
                                hosErrorId = hosErrorId+",4";

                            }
                            System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                            UpdateErrorIfNotPresent("Failure to Take Required 30 Minute Break", tableId);
                        }
                        SaveSharedPreference.HosErrorStatus(DriverStatusActivity.this, true);
                    }
                }

                if (xdBreakCounter > 480 && "Driving".equals(GetCurrentStatusFromDatabase(context)))
                {
                    //update error for failure to take 30 min break
                    if (!CheckForCurrentExemptionForCurrentShift("Emergency"))
                    {
                        System.out.println(errorValue + ",30 minute break rest");
                        List<String> list = Arrays.asList(hosErrorId.split(","));

                        if (!CheckForCurrentExemptionForCurrentShift("100 Mile Radius"))
                        {
                            if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                            {
                                hosErrorId = "4";
                            }
                            else if (list.contains("4") || ("4").equals(hosErrorId))
                            {
                                System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                            }
                            else
                            {
                                hosErrorId = hosErrorId+",4";
                            }


                            System.out.println("bh8 From DriverStatus Activity  Failure to Take Required 30 Minute Break--> hosErrorId = " + hosErrorId);
                            UpdateErrorIfNotPresent("Failure to Take Required 30 Minute Break", tableId);
                        }
                        SaveSharedPreference.HosErrorStatus(DriverStatusActivity.this, true);
                    }

                }

                if (totalDrivingHours > (shiftDrivingHoursAssigned*60))
                {
                    if (getLastStatus.equals("Driving"))
                    {
                        System.out.println(errorValue+", Driving over the "+ shiftDrivingHoursAssigned +" Hours Limit");
                        List<String> list = Arrays.asList(hosErrorId.split(","));

                        if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                        {
                            hosErrorId = "5";

                        }
                        else if (list.contains("5") || ("5").equals(hosErrorId))
                        {
                            System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                        }
                        else
                        {
                            hosErrorId = hosErrorId+",5";

                        }


                        System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                        UpdateErrorIfNotPresent("Driving over the "+ shiftDrivingHoursAssigned +" Hours Limit", tableId);
                        SaveSharedPreference.HosErrorStatus(DriverStatusActivity.this, true);
                    }
                }

                if (longestSleeperBerthHourForSingleShift >= 480 && longestSleeperBerthHourForSingleShift <=600)
                {
                    System.out.println("Eligible for Sleeper Berth extension");
                    if (SaveSharedPreference.getStatusChanged(DriverStatusActivity.this))
                    {
                        if (!("Sleep Berth".equals(getLastStatus)) && !("Off Duty".equals(getLastStatus)
                                && !("34 HR Restart".equals(SaveSharedPreference.getDriversSelectedStatus(context)))))
                        {

                        }
                    }
                }

                System.out.println("--------------------------> Get Every Minute Update <------------------------");
                System.out.println("Longest Sleeper berth minutes Single Shift --- >"+longestSleeperBerthHourForSingleShift);
                System.out.println("Longest Sleeper berth minutes --- >"+longestSleeperBerthHour);
                System.out.println("Longest Off duty minutes Single Shift --- >"+longestOffDutyHourForSingleShift);
                System.out.println("Longest Off duty minutes --- >"+longestOffDutyHour);
                System.out.println("total on duty minutes --- >"+totalOnDutyHours);
                System.out.println("total off duty minutes --- >"+totalOffDutyHours);
                System.out.println("break minutes --- >"+breakHours);
                System.out.println("long driving minutes --- >"+longestDrivingHoursHos);
                System.out.println("Total Weekly Hours minutes --- >"+totalShiftHoursForWholeWeek);
                System.out.println("Total Shift minutes --- >"+totalShiftHours);
                System.out.println("Total Driving Minutes --- >"+totalDrivingHours);
                System.out.println("Assigned Shift Time --- >"+totalShiftTime);
                System.out.println("34 Hour Restart Time --- >"+thirtyFourHourRestart);
                System.out.println("longestSleeperBerthHourForPrevRecords --- >"+longestSleeperBerthHourForPrevRecords);
                System.out.println("totalDutyHoursForLastSevenDaysGlobal --- > "+totalDutyHoursForLastSevenDaysGlobal);
            }
        }
        cursorNumbers.close();
        getErrorforList();
    }

    public void getErrorforList()
    {
        Cursor cursorNew = dbLogs.getOnlySelectedShiftRecordsFromActivityTable(String.valueOf(SaveSharedPreference.getDayCount(DriverStatusActivity.this)));
        System.out.println("bhargav  Shift== "+String.valueOf(SaveSharedPreference.getDayCount(DriverStatusActivity.this)));
        if (cursorNew != null)
        {
            if(cursorNew.getCount()==0)
            {
                System.out.println("bhargav get count zero gone== ");
                errorList.clear();
                errorRelativeLayout.setVisibility(View.GONE);
            }
            else
            {
                errorList.clear();
                while (cursorNew.moveToNext())
                {
                    String errorValue = cursorNew.getString(cursorNew.getColumnIndex("error_hos"));

                    System.out.println("bhargav errorList values== " + errorValue);

                    if (errorValue == null || errorValue.equalsIgnoreCase("")) {
                        errorRelativeLayout.setVisibility(View.GONE);
                        //errorList.add("No errors");
                    }
                    else
                    {
                        errorRelativeLayout.setVisibility(View.VISIBLE);
                        if (!errorList.contains(errorValue))
                            errorList.add(errorValue);
                    }
                }
            }
            cursorNew.close();
        }
        else
        {
            System.out.println("bhargav errorList Else clear and gone== ");
            errorList.clear();
            errorRelativeLayout.setVisibility(View.GONE);

        }


        if(errorList.size()>0)
        {

            //DashBoardErrorAdapter adapter = new DashBoardErrorAdapter(errorList, this);
            //handle listview and assign adapter
            ArrayAdapter customAdapter=new ArrayAdapter(this,R.layout.error_list_item,errorList);

            errorListView.setAdapter(customAdapter);
            errorListView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    mScrollView.requestDisallowInterceptTouchEvent(true);
                    int action = event.getActionMasked();
                    switch (action) {
                        case MotionEvent.ACTION_UP:
                            mScrollView.requestDisallowInterceptTouchEvent(false);
                            break;
                    }
                    return false;
                }
            });
        }

        errorListView.deferNotifyDataSetChanged();
    }
    public String GetCurrentStatusFromDatabase(Context context)
    {
        DBLogs dblogs = new DBLogs(context);
        //int id = dblogs.getProfilesCount();
        //final Cursor cursor = dblogs.getTmsRecord(id);
        String currentStatus = "";
        final Cursor cursor = dblogs.getRecordToUpdatePerMinuteFromSequence();
        if( cursor != null && cursor.moveToFirst() )
        {
            getLastStatus = cursor.getString(cursor.getColumnIndex("status"));
            lastStatusStartTime = cursor.getString(cursor.getColumnIndex("start_time"));
            lastStatusEndTime = cursor.getString(cursor.getColumnIndex("end_time"));
            lastStatusId = cursor.getString(cursor.getColumnIndex("_id"));
            currentStatus = getLastStatus;
            cursor.close();
            dblogs.close();//to be closed later
        }
        return currentStatus;
    }

    public String GetCurrentWeekCountFromDatabase(Context context)
    {
        DBLogs dblogs = new DBLogs(context);
        String week_count = "";

        final Cursor cursor = dblogs.getRecordToUpdatePerMinuteFromSequence();
        if( cursor != null && cursor.moveToFirst() )
        {
            week_count = cursor.getString(cursor.getColumnIndex("week_count"));

            cursor.close();
            dblogs.close();
        }
        return week_count;
    }

    public String GetCurrentShiftCountFromDatabase(Context context)
    {
        DBLogs dblogs = new DBLogs(context);
        String shift_count = "";
        final Cursor cursor = dblogs.getRecordToUpdatePerMinuteFromSequence();
        if( cursor != null && cursor.moveToFirst() )
        {
            shift_count = cursor.getString(cursor.getColumnIndex("shift_count"));
            cursor.close();
            dblogs.close();
        }
        return shift_count;
    }

    public void SleeperBerthExtension(long remainingDayShiftHours)
    {

        String hmsDailyShift = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(remainingDayShiftHours),
                TimeUnit.MILLISECONDS.toMinutes(remainingDayShiftHours) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(remainingDayShiftHours)));
        txtDriverShift.setText(hmsDailyShift);

        long remainingShiftHours = SaveSharedPreference.getRemainingDayShiftHours(DriverStatusActivity.this);

        System.out.println("bb inside sleeper birth before addition=== totalShiftTime"+totalShiftTime);
        totalShiftTime = totalShiftTime+(int)longestSleeperBerthHourForSingleShift;
        SaveSharedPreference.SleeperBerthExtesionStatus(context,true,totalShiftTime);

        //shiftHoursAssigned =totalShiftTime;
        //totalShiftHours = totalShiftTime - totalShiftHours;
        System.out.println("bb inside sleeper birth after addition=== totalShiftTime"+totalShiftTime);
        System.out.println("bb inside sleeper birth after addition=== shiftHoursAssigned"+shiftHoursAssigned);
        System.out.println("bb inside sleeper birth === longestSleeperBerthHourForSingleShift"+longestSleeperBerthHourForSingleShift);
        UpdatesHosValuesToTimer();
        SaveSharedPreference.SleeperBerthStatus(DriverStatusActivity.this, false);
        //totalShiftHours = (int) ((remainingShiftHours / 60000));
    }

    public long CalculateTimeDifference(String startDate, String startTime, String endDate, String endTime)
    {
        //int days, hours, min = 0, total_minutes = 0;
        long elapsedDays = 0, elapsedHours = 0, elapsedMinutes = 0, elapsedSeconds = 0;
        long total_minutes = 0;
        {
            String tmp;
            SimpleDateFormat sdf = new SimpleDateFormat("HH.mm dd-MM-yyyy");
            SimpleDateFormat sdfs = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date dt;
            try
            {
                dt = sdf.parse(startTime+" "+startDate);
                tmp = sdfs.format(dt);
                startingTime = sdfs.parse(tmp);
            }
            catch (ParseException e)
            {
                e.printStackTrace();
            }
        }
        {
            String tmp;
            SimpleDateFormat sdf = new SimpleDateFormat("HH.mm dd-MM-yyyy");
            SimpleDateFormat sdfs = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date dt;
            try
            {
                dt = sdf.parse(endTime+" "+endDate);
                tmp = sdfs.format(dt);
                endingTime = sdfs.parse(tmp);
            }
            catch (ParseException e)
            {
                e.printStackTrace();
            }

            //SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date date1 = null;
            Date date2 = null;
            date1 = startingTime; //simpleDateFormat.parse(startingTime);
            date2 = endingTime; //simpleDateFormat.parse(endingTime);
            long difference = 0;

            if (date1 != null && date2 != null)
            {
                difference = date2.getTime() - date1.getTime();
            }
            else
            {
                System.out.println("NPE --> date1, date2 "+date1+", "+date2);
            }

                /*if(difference<0)
                {
                    Date dateMax = simpleDateFormat.parse("24:00");
                    Date dateMin = simpleDateFormat.parse("00:00");
                    difference=(dateMax.getTime() -date1.getTime() )+(date2.getTime()-dateMin.getTime());
                }
                days = (int) (difference / (1000*60*60*24));
                hours = (int) ((difference - (1000*60*60*24*days)) / (1000*60*60));
                min = (int) (difference - (1000*60*60*24*days) - (1000*60*60*hours)) / (1000*60);
                Log.i("log_tag", "Days: "+days+" Hours: "+hours+", Mins: "+min);
                //int minutesDiffrence = 60 - min;
                total_minutes = (hours*60)+min;
                System.out.println("total minutes --> "+total_minutes+" minutes");*/
            //System.out.println("difference --> "+min+" minutes");

            long secondsInMilli = 1000;
            long minutesInMilli = secondsInMilli * 60;
            long hoursInMilli = minutesInMilli * 60;
            long daysInMilli = hoursInMilli * 24;

            elapsedDays = difference / daysInMilli;
            difference = difference % daysInMilli;

            elapsedHours = difference / hoursInMilli;
            difference = difference % hoursInMilli;

            elapsedMinutes = difference / minutesInMilli;
            difference = difference % minutesInMilli;

            elapsedSeconds = difference / secondsInMilli;

            System.out.printf(
                    "%d days, %d hours, %d minutes, %d seconds%n",
                    elapsedDays, elapsedHours, elapsedMinutes, elapsedSeconds);

            total_minutes = (elapsedDays*1440)+(elapsedHours*60)+elapsedMinutes;
            //System.out.println("Total Minutes ----> "+total_minutes);
        }
        return total_minutes;
    }


    public long CalculateElapsedDays(String startDate, String startTime, String endDate, String endTime)
    {

        int diffInDays = 0;
        Date oldDate = new Date();
        Date newDate = new Date();
        {
            String tmp;
            SimpleDateFormat sdf = new SimpleDateFormat("HH.mm dd-MM-yyyy");
            SimpleDateFormat sdfs = new SimpleDateFormat("dd-MM-yyyy");

            Date dt;
            try
            {
                dt = sdf.parse(startTime+" "+startDate);;
                tmp = sdfs.format(dt);
                oldDate = sdfs.parse(tmp);
            }
            catch (ParseException e)
            {
                e.printStackTrace();
            }
        }
        {
            String tmp;
            SimpleDateFormat sdf = new SimpleDateFormat("HH.mm dd-MM-yyyy");
            SimpleDateFormat sdfs = new SimpleDateFormat("dd-MM-yyyy");
            Date dt;
            try
            {
                dt = sdf.parse(endTime+" "+endDate);
                tmp = sdfs.format(dt);
                newDate = sdfs.parse(tmp);
            }
            catch (ParseException e)
            {
                e.printStackTrace();
            }

            diffInDays = (int) ((newDate.getTime() - oldDate.getTime())/ (1000 * 60 * 60 * 24));
            System.out.println("Amlan --> "+diffInDays);
            System.out.println("In days: " + diffInDays + " days.");
        }
        return diffInDays;
    }

    public void UpdateAllVariablesFromDB()
    {
        //tableId = dbLogs.getProfilesCount();
        final Cursor cursor = dbLogs.getRecordToUpdatePerMinuteFromSequence();
        if( cursor != null && cursor.moveToFirst() )
        {
            currentStatus = cursor.getString(cursor.getColumnIndex("status"));
            startTime = cursor.getString(cursor.getColumnIndex("start_time"));
            dateValue = cursor.getString(cursor.getColumnIndex("start_date"));
            endDate = cursor.getString(cursor.getColumnIndex("end_date"));
            endTime = cursor.getString(cursor.getColumnIndex("end_time"));
            dateValueDB = cursor.getString(cursor.getColumnIndex("start_date_time"));
            dateValueDB = dateValueDB.substring(0, dateValueDB.indexOf(' '));
            selectedTime = Float.valueOf(startTime);
            timeValue = GetCurrentTimeStringFormat();
            // to be closed later
        }
        cursor.close();
        //System.out.println("Per Minute Resp "+cursorToString(cursor));
    }

    @Override
    public void onPause()
    {
        super.onPause();
        //onPauseTime = System.currentTimeMillis();
        //SaveSharedPreference.onPauseTime(DriverStatusActivity.this, onPauseTime);
        //SaveSharedPreference.SaveLastStatus(DriverStatusActivity.this, txtLabelCurrentStatus.getText().toString());
        //SaveSharedPreference.SaveDrivingTimerStatusInString(DriverStatusActivity.this, txtDriving.getText().toString());
        isInFront = false;
        dbLogs.close();
    }

    @Override
    public void onBackPressed()
    {
        //super.onBackPressed();
    }

    public void UpdateErrorIfNotPresent(String errorName, int tableId)
    {
        final Cursor cursor = dbLogs.getErrorColumnRecordById(tableId);
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                errorValuearr = errorValue.split(",");
                //System.out.println("Error Value --> "+errorValuearr);

                boolean a = Arrays.asList(errorValuearr).contains(errorName);
                if(!a)
                {
                    String endDateForDB = GetCurrentDateForDB();
                    String timeForDB = GetCurrentTimeStringFormatForDB()+":00";

                    String startTimeForDB = formatter.format(selectedTime).replace(".",":");
                    startTimeForDB = startTimeForDB+":00";

                    if ("".equals(errorValue))
                    {
                        dbLogs.updateErrorStatus(tableId, errorName);
                        dbLogs.updateErrorStatusCopy(tableId, errorName);

                        dbLogs.insertNewTmsActivityRecord(GetCurrentStatusFromDatabase(context),
                                dateValue, formatter.format(selectedTime), GetCurrentDateForDB(), GetCurrentTimeStringFormat(),
                                ""+SaveSharedPreference.getDayCount(DriverStatusActivity.this),
                                errorName,"", endDateForDB +" "+timeForDB, dateValueDB+" "+startTimeForDB,
                                total_engine_hrs, odometerFinalReading, state, city);
                    }
                    else
                    {
                        System.out.println(errorValue+", Weekly Hours have Completed");
                        dbLogs.updateErrorStatus(tableId, errorValue+","+errorName);
                        dbLogs.updateErrorStatusCopy(tableId, errorValue+","+errorName);

                        dbLogs.insertNewTmsActivityRecord(GetCurrentStatusFromDatabase(context),
                                dateValue,
                                formatter.format(selectedTime), GetCurrentDateForDB(),
                                GetCurrentTimeStringFormat(),""+SaveSharedPreference.getDayCount(DriverStatusActivity.this),
                                errorName,"", endDateForDB +" "+timeForDB, dateValueDB+" "+startTimeForDB,
                                total_engine_hrs, odometerFinalReading, state, city);
                    }
                    //dbLogs.updateErrorStatus(tableId, errorValue+","+errorName);
                    //dbLogs.updateErrorStatusCopy(tableId, errorValue+","+errorName);

                }
                //System.out.println("error exists "+a);
            }
            cursor.close();
        }
    }

    public void RefreshTableIdInfo()
    {
        final Cursor cursor = dbLogs.getRecordToUpdatePerMinuteFromSequence();
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                tableId = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
                //get erTableLatestIndex
                //System.out.println("Table id ---> "+tableId + " Data --> "+cursor.getString(cursor.getColumnIndex("_id")));

            }
            cursor.close();
        }
    }

    public void RefreshFormAndMannerTableInfo()
    {
        final Cursor cursor = dbLogs.getFormAndMannerTableLatestIndex();
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                tableIdFormAndManner = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
                //getFormAndMannerTableLatestIndex
                //System.out.println("Table id ---> "+tableId + " Data --> "+cursor.getString(cursor.getColumnIndex("_id")));

            }
            cursor.close();
        }
    }

    public void SixteenHourHaul(Context context)
    {
        long remainingShiftTime = SaveSharedPreference.getShiftTimerValue(context);
        remainingShiftTime = remainingShiftTime+7200000;
        long millis = remainingShiftTime;
        String hms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(millis),
                TimeUnit.MILLISECONDS.toMinutes(millis) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(millis)));
        txtDriverShift.setText(hms);
    }

    public boolean CheckForCurrentExemptionForCurrentShift(String exemptionName) //changed 29/08/17
    {
        RefreshTableIdInfo();
        String currentShift = "";

        final Cursor cursor = dbLogs.getRecordToUpdatePerMinuteFromSequence(); //changed 29/08/17
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                currentShift = cursor.getString(cursor.getColumnIndex("shift_count"));
            }
            cursor.close();
        }

        Cursor getExemptionStatusForCurrentShiftCursor = null;
        RefreshTableIdInfo();
        if (tableId > 0)
        {
            getExemptionStatusForCurrentShiftCursor = dbLogs.checkForExemptionForCurrentShift(currentShift, exemptionName);
        }

        if (getExemptionStatusForCurrentShiftCursor!=null && getExemptionStatusForCurrentShiftCursor.getCount() > 0)
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    public class LoadingUnloadinggDialog
    {
        public void showDialog(Activity activity, String selectedStatus)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_loading_unloading);

            final EditText tripNumber = (EditText)dialog.findViewById(R.id.tripNumber);

            Button complete_btn = (Button)dialog.findViewById(R.id.complete_btn);
            complete_btn.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    if (!tripNumber.getText().toString().isEmpty() && tripNumber.getText().toString().matches("[a-zA-Z0-9]*"))
                    {
                        RefreshFormAndMannerTableInfo();
                        //dbLogs.updateTripIdAndTripStartTimeFromLoadingPopup(GetCurrentDateForDB(), tripNumber.getText().toString(), GetCurrentTimeStringFormatForDB()+":00");
                        trip_id = SaveSharedPreference.getTripId(context);
                        System.out.println("bh2 PreviousTripId="+trip_id);
                        System.out.println("bh2 SaveSharedPreference.getTripId(context)="+SaveSharedPreference.getTripId(context));

                        //Calendar c = Calendar.getInstance();
                        long yourmilliseconds = System.currentTimeMillis();
                        SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
                        df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                        Date resultdate = new Date(yourmilliseconds);
                        String loading_tripid = SaveSharedPreference.getCompanyID(context)+SaveSharedPreference.getDriverID(context)+df.format(resultdate)+"|"+tripNumber.getText().toString().trim();
                        SaveSharedPreference.SaveTripId(context,loading_tripid);
                        // trip_id = tripNumber.getText().toString();
                        dbLogs.updateTripIdAndTripStartTimeFromLoadingPopup(loading_tripid, GetCurrentTimeStringFormatForDB()+":00" ,  String.valueOf(tableIdFormAndManner));

                        System.out.println("bh2 loding...");
                        start_trip = "0"; //selectedStatus.equals("Loading")
                        end_trip = "1"; //selectedStatus.equals("Loading")
                        // trip_id = PreviousTripId;
                        trip_status_value = "1";
                        System.out.println("bh2 loding... trip_id="+trip_id);

                        dialog.dismiss();
                    }
                    else
                    {
                        Toast.makeText(DriverStatusActivity.this, "Please enter your trip number And Special characters are not allowed", Toast.LENGTH_LONG).show();
                        //dialog.dismiss();
                    }
                }
            });
            dialog.show();



            //if (selectedStatus.equals("Loading"))
            //{
            /*System.out.println("bh2 loding...");
            start_trip = "0"; //selectedStatus.equals("Loading")
            end_trip = "1"; //selectedStatus.equals("Loading")
            // trip_id = PreviousTripId;
            System.out.println("bh2 loding... trip_id="+trip_id);*/

//                if (SaveSharedPreference.getLoadingStatus(DriverStatusActivity.this))
//                {
////                    start_trip = "0";
////                    end_trip = "1";
//                    System.out.println("bh2 loding..getLoadingStatus. if "+SaveSharedPreference.getLoadingStatus(DriverStatusActivity.this));
//                    SaveSharedPreference.LoadingStatus(DriverStatusActivity.this, false);
//                }
//                else
//                {
//
//                    SaveSharedPreference.LoadingStatus(DriverStatusActivity.this, true);
//                    System.out.println("bh2 loding..getLoadingStatus. else "+SaveSharedPreference.getLoadingStatus(DriverStatusActivity.this));
//
//                }
            //}
            //else if (selectedStatus.equals("Unloading"))
            //{

            //}
        }
    }

    public void InsertDrivingStatusOnSpeedAboveFive()
    {
        trip_status_value = "2";
        getCurrentStatus = "2";
        fetchLocation(context,"status_change");
        SaveSharedPreference.StatusChanged(DriverStatusActivity.this, true);//13thOct
        selectedTime = Float.valueOf(GetCurrentTimeStringFormat());
        ShowCountDownForBreakOrReset(3, "");
        InsertNewRecord("","");
        prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
    }

    public void updateTripIdAndTripMiles(Context context, String tripId, String tripMiles)
    {
        DBLogs dbLogs = new DBLogs(context);
        final Cursor cursor = dbLogs.getFormAndMannerTableLatestIndex();
        int tableIdFormAndManner = 0;
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                tableIdFormAndManner = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
            }
            cursor.close();
        }

        SaveSharedPreference.SaveTripMiles(context, Float.valueOf(tripMiles));
        trip_miles = Double.valueOf(tripMiles);
        dbLogs.updateTripIdAndTripStartTimeFromLoadingPopup(tripId, GetCurrentTimeStringFormatForDB()+":00" ,  String.valueOf(tableIdFormAndManner));
        SaveSharedPreference.SaveTripId(context, tripId);
        trip_id = tripId;
        dbLogs.close();

        ((ViewActiveTripsActivity)context).finish();
    }

    public void scheduler(final Context context)
    {
       // if(loginFlag==1)

        if(CustomApplication.getInstance().getSpeedByGps()<=0 && speed <=0)
        {
            finalSpeed=0;
        }
        else if(CustomApplication.getInstance().getSpeedByGps()>0 && speed <= 0)
        {
            finalSpeed=CustomApplication.getInstance().getSpeedByGps();
        }
        else if(CustomApplication.getInstance().getSpeedByGps()<=0 && speed >0)
        {
            finalSpeed=speed;
        }
        else if(CustomApplication.getInstance().getSpeedByGps()>0 && speed >0)
        {
            finalSpeed=speed;
        }

        if (bluetoothConnected && (RPMfromELD<=0 || (DeviceDataModel.engine_state =="0")))
        {
            finalSpeed = 0;
        }


        {
            if(finalSpeed < 15){
                //Log.e("TAG","timetick speed less 5 = "+timetick);
                timetick = 0;
            }
            //System.out.println("bh current speed  =="+speed);
            if (finalSpeed > 15  && count == 0 && !"Yards Moved".equals(SaveSharedPreference.getDriversSelectedStatus(context))
                    && !"Personal Conveyance".equals(SaveSharedPreference.getDriversSelectedStatus(context))
                    && !SaveSharedPreference.getAgriculturalExemptionStatus(context))
            {

                final Cursor recordToUpdatePerMinute = dbLogs.getRecordToUpdatePerMinuteFromSequence();//13thOct
                if (recordToUpdatePerMinute != null)
                {
                    while(recordToUpdatePerMinute.moveToNext())
                    {
                        String idValue = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("_id"));
                        String status = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("status"));
                        String startDate = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("start_date"));
                        String endDate = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("end_date"));
                        String startTime = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("start_time"));
                        String endTime = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("end_time"));
                        String startDateTimeForDB = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("start_date_time"));
                        String endDateTimeForDB = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("date_time"));
                        String exemptionName = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("exemption_name"));
                        String errorHos = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("error_hos"));
                        String engineHours = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("engine_hours"));
                        String odoReading = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("odometer_reading"));
                        String stateFromDb = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("state"));
                        String cityFromDb = recordToUpdatePerMinute.getString(recordToUpdatePerMinute.getColumnIndex("city"));

                        long remainingDays = CalculateElapsedDays(startDate, startTime, endDate,endTime);
                        if (remainingDays > 0)
                        {
                            CreateAndUploadInBetweenLogs(Integer.valueOf(idValue), remainingDays, status, errorHos, exemptionName,
                                    engineHours, odoReading, stateFromDb, cityFromDb, endTime, endDateTimeForDB, GetCurrentDate());
                        }
                    }
                    recordToUpdatePerMinute.close();
                }//13thOct



                if(timetick >= 0 && timetick < 11 )
                {
                    Log.e("TAG","timetick if = "+timetick);
                    count2 = 0;
                    count3 = 0;
                    timetick = timetick  + 1;
                    Log.e("TAG","timetick add result = "+timetick);


                }else if(timetick >= 11 ){
                    if (CurrentStatusActivityGreen.getInstance()!=null)
                    {
                        CurrentStatusActivityGreen.getInstance().finish();
                    }

                    Intent intent = new Intent(context, CurrentStatusActivityGreen.class);
                    startActivity(intent);
                    Log.e("TAG","timetick else if = "+timetick);
                    pressedOk = true;
                    speedWasGreaterThanFive = true;
                    count2 = 0;
                    count3 = 0;
                    count++;
                    txtLabelCurrentStatus.setText("Driving");
                    strName="Driving";
                    if (!"Driving".equals(GetCurrentStatusFromDatabase(context)))
                    {
                        SaveSharedPreference.SaveCurrentStatus(context, "Driving");
                        SaveSharedPreference.SaveDriversSelectedStatus(context, "Driving");
                        InsertDrivingStatusOnSpeedAboveFive();
                    }
                    SaveSharedPreference.SaveDriversSelectedStatus(DriverStatusActivity.this, strName);

                }





                System.out.println("bh speed 1 =="+finalSpeed);

                if (askForOnDutyDialogueTimer != null)
                {
                    askForOnDutyDialogueTimer.cancel();
                    insertOnDutyRecordAfterOneMinuteTimer.cancel();
                }

                if (cancelButton != null)
                    cancelButton.performClick();

            }
            if (finalSpeed <15 && count2 == 0)
            {
                timetick = 0;
                if (CurrentStatusActivityGreen.getInstance() != null)
                {
                    CurrentStatusActivityGreen.getInstance().finish();
                }

                System.out.println("bh speed 2 =="+finalSpeed);

                if (cancelButton != null)
                    cancelButton.performClick();


                count2++;
                count = 0;
                count3 = 0;

            }

            if (finalSpeed >=0 && finalSpeed <15 && count3 == 0 && "Driving".equals(GetCurrentStatusFromDatabase(context)))
            {
                timetick = 0;
                //CurrentStatusActivityGreen.getInstance().finish();
                askForOnDutyDialogueTimer = new Timer();
                TimerTask askForOnDutyDialogueTimerTask=null;
                pressedOk = false;
                speedWasEqualToZero = true;
                System.out.println("bh speed 3 =="+finalSpeed);
                //if(askForOnDutyDialogueTimerTask==null)
                {
                    askForOnDutyDialogueTimerTask = new TimerTask()
                    {
                        @Override
                        public void run()
                        {
                            DriverStatusActivity.this.runOnUiThread(new Runnable()
                            {
                                public void run()
                                {
                                    if ("Driving".equals(GetCurrentStatusFromDatabase(context)))
                                    {
                                        askForOnDuty.showDialog(context);
                                    }

                                }
                            });
                        }
                    };
                    askForOnDutyDialogueTimer.schedule(askForOnDutyDialogueTimerTask, 900000);
                }

                insertOnDutyRecordAfterOneMinuteTimer = new Timer();
                TimerTask insertOnDutyRecordAfterOneMinuteTimerTask=null;
                //if(insertOnDutyRecordAfterOneMinuteTimerTask==null)
                {
                    insertOnDutyRecordAfterOneMinuteTimerTask = new TimerTask()
                    {
                        @Override
                        public void run()
                        {
                            DriverStatusActivity.this.runOnUiThread(new Runnable()
                            {
                                public void run()
                                {
                                    boolean flagcheck = false;
                                    if (dialog != null)
                                    {
                                        if (dialog.isShowing())
                                        {
                                            flagcheck = true;
                                            if(finalSpeed !=0)
                                            {
                                                if (cancelButton != null)
                                                    cancelButton.performClick();
                                            }

                                        }
                                    }
                                    else
                                    {
                                        flagcheck = false;

                                        count3 = 0;
                                        count2 = 0;
                                    }
                                    if (!pressedOk && flagcheck && finalSpeed>=0 && finalSpeed <15)
                                    {
                                        //askForOnDuty.showDialog(context);
                                        dialogButton.performClick();
                                        speedWasGreaterThanFive = false;
                                        speedWasEqualToZero = false;
                                        count3 = 0;
                                        count2 = 0;
                                    }
                                }
                            });
                        }
                    };
                    insertOnDutyRecordAfterOneMinuteTimer.schedule(insertOnDutyRecordAfterOneMinuteTimerTask, 960000);
                }
                count3++;

            }

//            if (speed > 0 && speed < 5 && count4 == 0) {
//                pressedOk = true;
//                DriverStatusActivity.this.runOnUiThread(new Runnable() {
//                    public void run() {
//                        if ((speedWasGreaterThanFive && isShowingDialogue) || (speedWasEqualToZero && isShowingDialogue)) {
//                            if (dialog.isShowing()) {
//                                cancelButton.performClick();
//                            }
//                            speedWasEqualToZero = false;
//                            speedWasGreaterThanFive = false;
//                            isShowingDialogue = false;
//                        }
//                    }
//                });
//                count3 = 0;
//                count4++;
//            }
        }
    }



    public class AskForOnDuty
    {
        public void showDialog(Context activity)
        {
            if(dialog==null)
            {
                dialog = new Dialog(activity);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            }
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_ask_for_on_duty_status);

            isShowingDialogue = true;

            cancelButton = (Button) dialog.findViewById(R.id.btn_cancel);
            dialogButton = (Button) dialog.findViewById(R.id.btn_dialog);

            dialogButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    System.out.println("bh timer2  dialogButton ok clicked==");
                    InsertOnDutyStatus();
                    pressedOk = true;
                    dialog.dismiss();
                    isShowingDialogue = false;
                    count3=0;
                    count2 = 0;
                }
            });


            cancelButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    dialog.dismiss();
                    isShowingDialogue = false;
                    count3=0;
                    count2 = 0;

                    if (askForOnDutyDialogueTimer != null)
                    {
                        askForOnDutyDialogueTimer.cancel();
                        insertOnDutyRecordAfterOneMinuteTimer.cancel();
                    }
                }
            });

            if (dialog != null)
            {
                dialog.show();
            }
        }
    }

    public void UpdateDbWithLatestStatusAndTime()
    {
        final Cursor cursor = dbLogs.getRecordToUpdatePerMinuteFromSequence();
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                tableId = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
                System.out.println("Table id ---> "+tableId + " Data --> "+cursor.getString(cursor.getColumnIndex("_id")));
            }
            cursor.close();
        }
        if (tableId != 0)
        {
            timeValue = GetCurrentTimeStringFormat();
            System.out.println("bbtime TimeValue --> "+timeValue);
            String dateValue = GetCurrentDate();

            String endDateForDB = GetCurrentDateForDB();
            String timeForDB = GetCurrentTimeStringFormatForDB()+":00";

            if(dbLogs.updateTmsRecord3(tableId, dateValue, timeValue, String.valueOf(SaveSharedPreference.getDayCount(DriverStatusActivity.this)),
                    String.valueOf(SaveSharedPreference.getWeekCounter(DriverStatusActivity.this)),endDateForDB +" "+timeForDB))
            {
                Toast.makeText(getApplicationContext(), "Tms Record Updated Successfully and shift count " +SaveSharedPreference.getDayCount(DriverStatusActivity.this) ,  Toast.LENGTH_SHORT).show();
                dbLogs.updateTmsRecordCopy(tableId, dateValue, timeValue, String.valueOf(SaveSharedPreference.getDayCount(DriverStatusActivity.this)), endDateForDB +" "+timeForDB);

                SaveSharedPreference.SaveEndTimeForNoOfDaysPassedCalculation(context, dateValue, timeValue);

                if (ViewLogCreated)// not required
                {
                    ViewLogActivity logActivity; // to be replicated in Edit logs Page
                    logActivity = new ViewLogActivity();
                    logActivity.RetrieveAllStatusesForGraph(DriverStatusActivity.this);
                    ViewLogActivity.mChart.invalidate();
                }
            }
            else
            {
                Toast.makeText(getApplicationContext(), "Could not update Record", Toast.LENGTH_SHORT).show();
            }
        }

    }

    public void InsertOnDutyStatus()
    {
        SaveSharedPreference.SaveCurrentStatus(context, "On Duty");
        getCurrentStatus = "3";
        trip_status_value = "8";
        selectedTime = GetCurrentTime();
        txtLabelCurrentStatus.setText("On Duty");
        strName="On Duty";
        SaveSharedPreference.SaveDriversSelectedStatus(context,strName);
        InsertNewRecord("","");
        prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());

    }


    @Override
    protected void onResume()
    {
        super.onResume();
        isInFront = true;
        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();
    }


    public class MyTimer extends CountDownTimer
    {
        long tmp;
        Context context;
        int mychoice;
        public MyTimer(long millisInFuture, long countDownInterval, Context context,int selectedChoice)
        {
            super(millisInFuture, countDownInterval);
            tmp = millisInFuture;
            this.context = context;
            this.mychoice=selectedChoice;
        }

        @Override
        public void onTick(long millisUntilFinished)
        {

            long millis = millisUntilFinished;
            String hms = String.format("%02d:%02d", TimeUnit.MILLISECONDS.toHours(millis),
                    TimeUnit.MILLISECONDS.toMinutes(millis) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(millis)));
            SaveSharedPreference.SaveBreakOrResetCountDownTime(context, millisUntilFinished, true, mychoice);
            txtResetBreakStatus.setText(hms);
        }

        @Override
        public void onFinish()
        {
            txtResetBreakStatus.setText("00:00");
        }
    }

    public class TimerForSpeedCheck extends CountDownTimer
    {
        long tmp;
        Context context;
        long assignedDrivingMinutesInMilli;

        public TimerForSpeedCheck(long millisInFuture, long countDownInterval, Context context, long assignedDrivingMinutesInMilli)
        {
            super(millisInFuture, countDownInterval);
            tmp = millisInFuture;
            this.context = context;
            this.assignedDrivingMinutesInMilli = assignedDrivingMinutesInMilli;
        }

        @Override
        public void onTick(long millisUntilFinished)
        {
            long totalDrivenMinutesInMilliseconds = totalDrivingHours * 60000;
            long millis = assignedDrivingMinutesInMilli - totalDrivenMinutesInMilliseconds;

            scheduler(context);

            if (CurrentStatusActivityGreen.getInstance() != null)
            {
                CurrentStatusActivityGreen.mTxtTime.setText(""+txtDriving.getText());
                if (millis > 18000000)//>5 hrs
                {
                    CurrentStatusActivityGreen.textViewTitle.setBackgroundColor(getResources().getColor(R.color.driving_green));
                    //CurrentStatusActivityGreen.baseTextView.setBackgroundColor(getResources().getColor(R.color.driving_green));
                    CurrentStatusActivityGreen.mTxtTime.setTextColor(getResources().getColor(R.color.driving_green));
                }
                else if (millis < 18000000 && millis > 3000000)
                {
                    CurrentStatusActivityGreen.textViewTitle.setBackgroundColor(getResources().getColor(R.color.driving_yellow));
                    //CurrentStatusActivityGreen.baseTextView.setBackgroundColor(getResources().getColor(R.color.driving_yellow));
                    CurrentStatusActivityGreen.mTxtTime.setTextColor(getResources().getColor(R.color.driving_yellow));
                }
                else if (millis < 3000000)
                {
                    CurrentStatusActivityGreen.textViewTitle.setBackgroundColor(getResources().getColor(R.color.red));
                    //CurrentStatusActivityGreen.baseTextView.setBackgroundColor(getResources().getColor(R.color.red));
                    CurrentStatusActivityGreen.mTxtTime.setTextColor(getResources().getColor(R.color.red));
                }
            }

            if (!BluetoothDeviceListActivity.bluetoothConnected)
            {
                if (bluetoothConnectionCounter == 0)
                {
                    //ShowDialogue();
                    lowerBanner.setVisibility(View.VISIBLE);
                    //banner.setVisibility(View.VISIBLE);
                    //showCustomToast("Bluetooth Connection lost");
                    //ShowBluetoothDisconnectionDialogue();
                    //ViewBluetoothConnectionDialog dialog = new ViewBluetoothConnectionDialog();
                    //dialog.showDialog(DriverStatusActivity.this,"Bluetooth Connection lost" );
                    //ViewBluetoothConnectionDialog("Bluetooth Connection lost");
                    //bannerButton.setText("Disconnected");
                    //bannerButton.setTextColor(Color.RED);
                    //bannerButton.setVisibility(View.VISIBLE);

                    //CallSnackBar();
                    bluetoothConnectionCounter++;
                }

            }
            else
            {
                bluetoothConnectionCounter = 0;
                lowerBanner.setVisibility(View.GONE);
            }
        }

        @Override
        public void onFinish()
        {

        }
    }



    public String GetNextRecordStatus(String endDateTimeForDB)
    {
        final Cursor nextRecordCursor  = dbLogs.getNextRecordStatusForEdit(endDateTimeForDB);
        String status = "";
        if (nextRecordCursor != null)
        {
            while (nextRecordCursor.moveToNext())
            {
                status = nextRecordCursor.getString(nextRecordCursor.getColumnIndex("status"));
            }
            nextRecordCursor.close();
        }
        return status;
    }




    public void showCustomToast(String msg)
    {
        int toastDurationInMilliSeconds = 86400000;
        //inflate the custom toast
        LayoutInflater inflater = getLayoutInflater();
        // Inflate the Layout
        View layout = inflater.inflate(R.layout.custom_toast,(ViewGroup) findViewById(R.id.toast_layout));

        TextView text = (TextView) layout.findViewById(R.id.toast_text);

        // Set the Text to show in TextView
        text.setText(msg);

        final Toast toast = new Toast(getApplicationContext());

        //Setting up toast position, similar to Snackbar
        toast.setGravity(Gravity.BOTTOM | Gravity.LEFT | Gravity.FILL_HORIZONTAL, 0, 0);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        //toast.show();

        // Set the countdown to display the toast
        final CountDownTimer toastCountDown= new CountDownTimer(toastDurationInMilliSeconds, 1000 /*Tick duration*/)
        {
            //toastCountDown = new CountDownTimer(toastDurationInMilliSeconds, 1000 /*Tick duration*/) {
            public void onTick(long millisUntilFinished) {
                toast.show();
            }
            public void onFinish() {
                toast.cancel();
            }
        };

        layout.findViewById(R.id.toast_text).setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                System.out.println("Tapped --> ");
                toastCountDown.cancel();
                toast.cancel();
            }
        });

        // Show the toast and starts the countdown
        toast.show();
        toastCountDown.start();
    }



    @Override
    protected void onStop()
    {
        super.onStop();
        // SmartLocation.with(DriverStatusActivity.this).location().stop();
        //  SmartLocation.with(DriverStatusActivity.this).geocoding().stop();
        Log.d("MainActivity", "Stopping the location service");
        driverStatusActivityRunningStatus = false;
    }


    public void ShowDialogue()
    {
        new MaterialDialog.Builder(DriverStatusActivity.this)
                .content("Bluetooth connection from ELD got Disconnected, Please connect to it")
                .positiveText("OK")
                .onPositive(new MaterialDialog.SingleButtonCallback()
                {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                    {
                        Intent intent1 = new Intent(DriverStatusActivity.this, BluetoothDeviceListActivityPopup.class);
                        startActivity(intent1);
                    }
                })
                .show();
    }

//    private void CheckLatLonDistanceEveryMinute() {
//        LocationInfoModel lm=new LocationInfoModel();
//
//        lm = SaveSharedPreference.getLocationInfoModel(context);
//        if(lm!=null) {
//            oldlat = lm.getLat();
//            oldlon = lm.getLon();
//            float[] result = new float[1];
//          //  Location.distanceBetween(oldlat, oldlon, mBaseViewModel.getLatitude(), mBaseViewModel.getLogitude(), result);
//            System.out.println("bb location distance old lat=" + oldlat);
//            System.out.println("bb location distance old lon =" + oldlon);
//           // System.out.println("bb location distance new lat=" + latitude);
//            //System.out.println("bb location distance new lon =" + longitude);
//            dist= result[0] * 0.00062137119;
//            System.out.println("bb location distance =" + dist);
//
//            //Toast.makeText(context,"old=="+oldlat+" oldlon=="+oldlon +"newlat="+latitude+"newlon="+longitude+"distance ="+dist,Toast.LENGTH_LONG).show();
//
//
//        }
//    }
//    public void callLocationLibrary(){
//        if (SmartLocation.with(context).location().state().locationServicesEnabled())
//        {
//            provider = new LocationGooglePlayServicesProvider();
//            provider.setCheckLocationSettings(true);
//
//            smartLocation = new SmartLocation.Builder(this).logging(true).build();
//            smartLocation.location(provider).start(this);
//            smartLocation.activity().start(this);
//
//        }
//
//    }

    public void sendLastRecordToDummy()
    {
        final Cursor singleLatestRecord = dbLogs.getRecordToUpdatePerMinuteFromSequence();//13thOct
        if (singleLatestRecord != null) {
            while (singleLatestRecord.moveToNext()) {
                String idValue1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("_id"));
                String status1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("status"));
                String startDate1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("start_date"));
                String endDate1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("end_date"));
                String startTime1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("start_time"));
                String endTime1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("end_time"));

                String inputPattern = "dd-MM-yyyy";
                String outputPattern = "yyyy-MM-dd";
                SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
                SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
                // outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                // inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                Date date = null;
                String dbFormattedDate = null;

                try {
                    date = inputFormat.parse(endDate1);
                    dbFormattedDate = outputFormat.format(date);
                } catch (ParseException e) {
                    e.printStackTrace();
                }


                String arr[]=endTime1.split(Pattern.quote("."));
                String timeFormatForUpload=arr[0]+":"+arr[1];

                DummyDataUploadModel dummyRecordModel = new DummyDataUploadModel();
                dummyRecordModel.setD_end_date(dbFormattedDate);
                dummyRecordModel.setD_end_time(timeFormatForUpload);
                dummyList.add(dummyRecordModel);


            }
            singleLatestRecord.close();
        }



    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        //  smartLocation.activity().stop();
        driverStatusActivityInstanceStatus=false;
        Log.e("foreground"," Driver status activity activty On destory called...");
        if (OneMinForeGroundService.IS_SERVICE_RUNNING) {
            startIntent.setAction(TMSConstant.ACTION.STOPFOREGROUND_ACTION);
            //  OneMinForeGroundService.IS_SERVICE_RUNNING = false;
            stopService(startIntent);
        }
        if (bleProgressDialogue != null)
            bleProgressDialogue.cancel();
        disconnect();
        exitApp();
    }

    @Override
    public void onStart()
    {
        super.onStart();
        driverStatusActivityRunningStatus = true;
    }

    public static DriverStatusActivity getInstance()
    {
        return driverStatusActivity;
    }
}


