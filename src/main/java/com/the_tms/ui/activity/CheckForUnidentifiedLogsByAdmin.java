package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.MaterialDialog;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.the_tms.models.Model;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDataModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDbModel;
import com.the_tms.models.Unlogs.AssignedUnLogsModel;
import com.the_tms.models.Unlogs.UnLogsList;
import com.the_tms.models.Unlogs.UnidentifiedList;
import com.the_tms.ui.adapter.EditLogsAdapter;
import com.the_tms.ui.adapter.ViewPagerAdapter;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.the_tms.utils.TMSConstant;
import com.tms.R;
import com.waynell.videorangeslider.RangeSlider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.ui.activity.DriverStatusActivity.cargo_type;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_id;
import static com.the_tms.ui.base.BaseActivity.driverTimeZone;
import static com.the_tms.ui.base.BaseActivity.exemptionSelected;
import static com.the_tms.ui.base.BaseActivity.hosErrorId;

import static com.the_tms.utils.TMSConstant.UntripApproveURL;
import static com.the_tms.utils.TMSConstant.UploadErrorsIfPresentAPI;

/**
 * Created by Bhargav on 8/14/2017.
 */

public class CheckForUnidentifiedLogsByAdmin extends AppCompatActivity {


    ArrayList<AssignedUnLogsModel> list = new ArrayList<>();
    Gson gson = new Gson();
    String getResponceIntent;
    UnLogsList unlist2 = new UnLogsList();
    UnidentifiedList uml = new UnidentifiedList();
    ListView lView;
    private boolean isInFront;
    String apiRespList = "";
    String LocalList = "";
    List<UnidentifiedDbModel> unidentifiedDbModelList = null;
    long totalDutyHoursForLastSevenDays = 0;
    long drivingHourDiff, offDutyHourDiff, sleeperBerthHourDiff, totalDrivingHours = 0, longestDrivingHours = 0, longestDrivingHoursForEditLogs = 0,
            totalSleeperBerthHours = 0, totalThirtyMinuteBreakHours = 0, longestOffDutyHoursForEditLogs = 0, longestSleeperBerthCounterForEditLogs = 0, totalOnDutyHours = 0, totalOffDutyHours = 0,
            longestOnDutyForEditLogs = 0, longest34HourResetForEditLogs = 0;
    long sleeperBerthDiff, onDutyDiff, longestSleeperBerthHour = 0, breakHours = 0, longestOffDutyHour = 0, thirtyFourHourRestart = 0,
            longestOnDuty = 0, timeDiff = 0, thirtyFourHourtimeDiff = 0;
    long longestOffDutyHourForSingleShift = 0, longestSleeperBerthHourForSingleShift = 0, totalShiftHours = 0, totalShiftHoursForWholeWeek = 0, totalLongestOffDuty = 0;
    Date startingTime = null, endingTime = null;
    String startTimeData = "", endTimeData = "", startTimeTmp = "", endTimeTmp = "", date = "", startTimeString, endTimeString,
            id = "", currentStatusFromLogs = "";
    UnidentifiedDbModel udbm;
    RangeSlider slider;
    String result = "";
    public static LineChart mChart;
    String[] status = new String[]{"On Duty", "Sleeper", "Driving", "Off Duty", ""};
    String[] time = new String[]{"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "N", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
    IAxisValueFormatter formatter;
    IAxisValueFormatter yAxisFormatter;
    ArrayList<Entry> values = new ArrayList<Entry>();
    EditLogsAdapter adapter;
    CustomTextView startTimePicker, endTimePicker, switchStatusBtn, getError;
    String dateSelected;
    DecimalFormat decimalFormatter = new DecimalFormat("00.00");
    String strName = "";
    CustomTextView txtUpdate, txtCancel;
    float selectedTime = 0.0f;
    int tableId = 0;
    int columnId = 0;
    ArrayList<Model> listViewModels = new ArrayList<Model>();
    DBLogs dblogs;
    // float st, et;
    int totalShiftTime;
    long shiftTimeRemaining;
    String getLastStatus = "";
    int hoursAssigned, shiftHoursAssigned, shiftDrivingHoursAssigned, shiftDrivingHoursAssignedTmp;
    String lastStatus, noOfHours, shiftTotalHours, drivingTotalHours;
    boolean logsEdited = false;
    public String timeValue, dateValue, dateValueDB, currentStatus, startTime, endDate, endTime;
    String errorValue = "", errorStartTime = "";
    String[] errorValuearr = {};
    // public com.victor.loading.rotate.RotateLoading rotateLoading;
    int continousDrivingCounter = 0;
    int continusOffDutyCounter = 0;
    int continusSleeperBerthCounter = 0;
    int continusOnDutyCounter = 0;
    int continuous30MinuteBreakCounter = 0;
    int continuous34HourCounter = 0;
    int edittedLogsShiftCount = 1, editedLogsWeekCount = 1;

    int failureToTake30MinuteErrorCounter = 0;
    int OnDutyForMoreThan4HoursErrorCounter = 0;
    int OnDutyForMoreThan60HoursErrorCounter = 0;
    int noOfDaysAssinged;
    long TotalOnDuty = 0, TotalThirtyMinuteBreak = 0, TotalOffDuty = 0;

    DecimalFormat formatterNew = new DecimalFormat("00.00");
    String errorWithDate = "", idValue, statusValue, startDateValue, endDateValue, startTimeValue, endTimeValue, shiftCountValue,
            errorHosValue, exemptionsValue, dateTimeValue, startDateTimeValue, engineHoursValue, odoReading,
            stateValue, cityValue;
    String error = "";
    String firstDrivingStartTimeRecorded = "";
    String firstOnDutyOrDrivingStartTimeRecorded = "";
    int drivingcounter = 0, onDutyCounter = 0;
    int counter = 0;
    int shiftCount = 0;
    Context context;
    String startDateOfTheFirstConsecutiveRecord = "";
    String startTimeOfTheFirstConsecutiveRecord = "";
    private Menu menu;
    ProgressDialog dialog;
    String resp = "", msg = "";
    JSONArray errorsArray;
    int testCounter = 0;
    TextView ActTiTle;//txtToolbarTitleHome
    long totalDutyHoursForLastSevenDaysGlobal = 0;
    long offDutyPlusSleeperBerth = 0, longestOffDutyPlusSleeperBerth = 0, longestOffDutyPlusSleeperBerthForSingleShift = 0,
            longestDrivingHoursForConsecutiveRecordsHos = 0,
            LongestOffSleeperBerthHourForConsecutiveRecords = 0, offSleeperDiff;
    int continuousOffSleeperBerthCounter = 0, continousDrivingCounterHos = 0;

    TabLayout tabLayout;
    ViewPager viewPager;
    ViewPagerAdapter viewPagerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.check_for_unidentified_logs);

        ActTiTle = (TextView) findViewById(R.id.txtToolbarTitleHome);
        ActTiTle.setText("Unidentified Logs");
        context = this;
        dblogs = new DBLogs(this);

        if ("Passenger".equals(cargo_type)) {
            totalShiftTime = 900;
        } else {
            totalShiftTime = 840;
        }
        final Cursor cursor = dblogs.getRecordToUpdatePerMinute();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                tableId = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
            }
        }

        //String apiList= callAdminAssignedDriverLogs();
        String localList = showUnidenfiedLogsToDriverIfPresent();


        noOfHours = SaveSharedPreference.getNoOfHours(this);
        hoursAssigned = Integer.parseInt(noOfHours);

        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Click action
                CheckForUnidentifiedLogsByAdmin.this.finish();
            }
        });
        shiftTotalHours = SaveSharedPreference.getTotalShiftHours(this);
        shiftHoursAssigned = Integer.parseInt(shiftTotalHours);
        noOfDaysAssinged = Integer.parseInt(SaveSharedPreference.getNoOfDays(this));
        drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
        System.out.println("Driving Hours Assigned --> " + shiftDrivingHoursAssigned);
        errorsArray = new JSONArray();
        shiftDrivingHoursAssignedTmp = shiftDrivingHoursAssigned;
        lastStatus = SaveSharedPreference.getLastStatus(this);
        // getResponceIntent = getIntent().getStringExtra("UNLIST");
        /////////////////////////////////////////////////////////////
/*         lView = (ListView) findViewById(R.id.myListview);

        try
        {
            //  json11 = new JSONObject(respString);
            Type type = new TypeToken<UnLogsList>() {}.getType();
             unlist2 = gson.fromJson(getResponceIntent, type);
            if (unlist2.getUnidentifiedLists().size()<=0)
            {
                System.out.println("bh== this list is empty==" + list.toString());
            }
            else
            {
       // ArrayList<AssignedUnLogsModel> aslist=new ArrayList<AssignedUnLogsModel>();


      //  ArrayList<AssignedUnLogsModel> aslist=new ArrayList<AssignedUnLogsModel>();
            for (int i=0;i<unlist2.getUnidentifiedLists().size();i++)
            {
                AssignedUnLogsModel asl=new AssignedUnLogsModel();
                asl.setRecord_id(unlist2.getUnidentifiedLists().get(i).getRecord_id());
                asl.setDriverId(unlist2.getUnidentifiedLists().get(i).getDriverId());
                asl.setDriverName(unlist2.getUnidentifiedLists().get(i).getDriverName());
                asl.setEndCity(unlist2.getUnidentifiedLists().get(i).getEndCity());
                asl.setEndOdometer(unlist2.getUnidentifiedLists().get(i).getEndOdometer());
             //   asl.setEndTime(unlist2.getUnidentifiedLists().get(i).getEndTime());
              //  asl.setStartTime(unlist2.getUnidentifiedLists().get(i).getStartTime());
                String starttime=getConvertedDateTimeAccToDriversTimezone(unlist2.getUnidentifiedLists().get(i).getStartTime());
                String endTime=getConvertedDateTimeAccToDriversTimezone(unlist2.getUnidentifiedLists().get(i).getEndTime());
                System.out.println("starttime==="+starttime);
                System.out.println("endTime==="+endTime);
                System.out.println("============================");
                asl.setEndTime(""+endTime);
                asl.setStartTime(""+starttime);
                asl.setStartCity(unlist2.getUnidentifiedLists().get(i).getStartCity());
                asl.setStartOdometer(unlist2.getUnidentifiedLists().get(i).getStartOdometer());
                asl.setStartState(unlist2.getUnidentifiedLists().get(i).getStartState());
                asl.setEndState(unlist2.getUnidentifiedLists().get(i).getEndState());
                asl.setTripId(unlist2.getUnidentifiedLists().get(i).getTripId());
                asl.setTruckUnitNo(unlist2.getUnidentifiedLists().get(i).getTruckUnitNo());
                list.add(asl);
            }

              //  list = (ArrayList<UnidentifiedList>) unlist2.getUnidentifiedLists();
                System.out.println("bh== this list==" + list.toString());
            }

            }catch(Exception e ){
                e.printStackTrace();
            }*/

//
//
//        for (int i=0;i<unlist2.getUnidentifiedLists().size();i++){
//            UnidentifiedList asl=new UnidentifiedList();
//            asl.setDriverId(unlist2.getUnidentifiedLists().get(i).getDriverId());
//            asl.setDriverName(unlist2.getUnidentifiedLists().get(i).getDriverName());
//            asl.setEndCity(unlist2.getUnidentifiedLists().get(i).getEndCity());
//            asl.setEndOdometer(unlist2.getUnidentifiedLists().get(i).getEndOdometer());
//            asl.setEndTime(unlist2.getUnidentifiedLists().get(i).getEndTime());
//            asl.setStartTime(unlist2.getUnidentifiedLists().get(i).getStartTime());
//            asl.setStartCity(unlist2.getUnidentifiedLists().get(i).getStartCity());
//            asl.setStartOdometer(unlist2.getUnidentifiedLists().get(i).getStartOdometer());
//            asl.setStartState(unlist2.getUnidentifiedLists().get(i).getStartState());
//            asl.setEndState(unlist2.getUnidentifiedLists().get(i).getEndState());
//            asl.setTripId(unlist2.getUnidentifiedLists().get(i).getTripId());
//            asl.setTruckUnitNo(unlist2.getUnidentifiedLists().get(i).getTruckUnitNo());
//            list.add(asl);
//        }
        ///////////////////////////////////////////////////////
        /*if(!list.isEmpty()) {


            //instantiate custom adapter
            UnidentifiedAssignedLogsAdapter adapter = new UnidentifiedAssignedLogsAdapter(list, CheckForUnidentifiedLogsByAdmin.this);
            //handle listview and assign adapter
            adapter.setUnInterface(this);
            lView.setAdapter(adapter);

        }*/


        tabLayout = findViewById(R.id.tabs);
        viewPager = findViewById(R.id.viewPager);
        viewPagerAdapter = new ViewPagerAdapter(getSupportFragmentManager(), localList);
        viewPager.setAdapter(viewPagerAdapter);
        tabLayout.setupWithViewPager(viewPager);
    }


    public String showUnidenfiedLogsToDriverIfPresent() {
        List<UnidentifiedList> unidentifiedLists = new ArrayList<>();
        Gson gson = new Gson();
        unidentifiedDbModelList = dblogs.getRemainingUnidentofedRecords();


        if (!unidentifiedDbModelList.isEmpty()) {
            // Calendar c = Calendar.getInstance();
            //System.out.println("Current time => "+c.getTime());
            UnLogsList unLogsList = new UnLogsList();
            // String u_tripid =  SaveSharedPreference.getCompanyID(context)+SaveSharedPreference.getDriverID(context)+df.format(resultdate)+ TMSConstant.TRIP_CONSTANT;

            for (int i = 0; i < unidentifiedDbModelList.size(); i++) {
                UnidentifiedDbModel udbm = unidentifiedDbModelList.get(i);
                Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                UnidentifiedDataModel uDataModel = gson.fromJson(udbm.getU_record_obj(), type);
                UnidentifiedList uml = new UnidentifiedList();

                if( uDataModel.getU_start_date_time()!= null || uDataModel.getU_end_date_time()!=null )
                {
                    uml.setDriverId("" + uDataModel.getU_driver_id());
                    uml.setRecord_id(udbm.getU_record_id());
                    uml.setStartTime("" + uDataModel.getU_start_date_time());
                    uml.setEndTime("" + uDataModel.getU_end_date_time());
                    uml.setStartOdometer("" + uDataModel.getU_odometer());
                    uml.setEndOdometer("" + uDataModel.getU_end_ododmeter());
                    uml.setStartCity("" + uDataModel.getU_start_city());
                    uml.setStartState("" + uDataModel.getU_start_state());
                    uml.setEndCity("" + uDataModel.getU_end_city());
                    uml.setEndState("" + uDataModel.getU_end_state());
                    // add to list
                    unidentifiedLists.add(uml);
                }else{
                    dblogs.deleteUnidentifiedRecord(udbm.getU_record_id());
                }

            }

            unLogsList.setUnidentifiedLists(unidentifiedLists);
            String unlogliststring = gson.toJson(unLogsList);
            if (unlogliststring != null) {
                try {
                    //  json11 = new JSONObject(respString);
//                    Intent intent11=new Intent(DriverStatusActivity.this,CheckForUnidentifiedLogsByAdmin.class);
//                    intent11.putExtra("UNLIST",unlogliststring);
//                    startActivity(intent11);
                    LocalList = unlogliststring;


                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                System.out.println("bh= resp failed  ==" + unlogliststring);
            }


        } else {
            System.out.println("unidetified table is empty ");
        }

        return LocalList;
    }

    public String getConvertedDateTimeAccToDriversTimezone(String dateInString) {
        System.out.println("dateInString===" + dateInString);
        String myDriverTime = "";
        try {
            SimpleDateFormat sourceFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sourceFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date parsed = sourceFormat.parse(dateInString); // => Date is in UTC now

            TimeZone tz = TimeZone.getTimeZone(driverTimeZone);
            SimpleDateFormat destFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            destFormat.setTimeZone(tz);

            myDriverTime = destFormat.format(parsed);
            System.out.println("result=" + myDriverTime);
            System.out.println("driverTimeZone=" + driverTimeZone);
        } catch (Exception e) {

        }
        return myDriverTime;
//        System.out.println("dateInString==="+dateInString);
//        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        formatter.setTimeZone(TimeZone.getDefault());
//        Date date = new Date();
//        String abc="";
//        try {
//             date = formatter.parse(dateInString);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        SimpleDateFormat formatter2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        formatter2.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//        Calendar cal = new GregorianCalendar();
//        cal.setTime(date);
//        abc= formatter2.format(cal.getTime());
//        return abc;
    }

    public String RemoveSecondFromTime(String receivedDateTime) {

        String inputPatternNew = "yyyy-MM-dd HH:mm:ss";
        String outputPatternNew = "yyyy-MM-dd HH:mm:SS";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try {
            dateNew = inputFormatNew.parse(receivedDateTime);
            strNew = outputFormatNew.format(dateNew);
            System.out.println("Added Time1 --> " + strNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return strNew;
    }

//    @Override
//    public void getAssignedUnLogsModel(AssignedUnLogsModel dm)
//    {
//        Debug.e("dilog","edit UN log by admin activity",dm.toString());
////        {
////            "unidentified_lists": [{
////            "_id": {
////                "trip_id": "1720170811195005"
////            },
////            "trip_id": "1720170811195005",
////                    "driver_id": 55,
////                    "driver_name": "John  Wesley",
////                    "truck_unit_no": "unit_11",
////                    "start_time": "2017-08-11 14:16:00",
////                    "end_time": "2017-08-11 14:16:00",
////                    "start_city": "Mumbai",
////                    "end_city": "Mumbai",
////                    "start_state": "MH",
////                    "end_state": "MH",
////                    "start_odometer": "1180",
////                    "end_odometer": "1180"
////
//
//        strName="Driving";
//
//
//        String stTemp[]=dm.getStartTime().split(Pattern.quote(" "));
//        String  etTemp[]=dm.getEndTime().split(Pattern.quote(" "));;
//        String sttime[]=stTemp[1].split(Pattern.quote(":"));
//        String ettime[]=etTemp[1].split(Pattern.quote(":"));
//        String st=sttime[0]+"."+sttime[1];
//        String et=ettime[0]+"."+ettime[1];
//
//        errorsArray = new JSONArray();
//
//        if (startTimeData.equals("") && endTimeData.equals("")) {
//            startTimeTmp = st.trim();
//            endTimeTmp = et.trim();
//            startTimeData=RemoveSecondFromTime(dm.getStartTime());
//            endTimeData=RemoveSecondFromTime(dm.getEndTime());
//
//        }
//
//        Cursor cursor = dblogs.getRecordsFromRangeOfDate(startTimeData, endTimeData);
//
//        String[] statusArray = new String[cursor.getCount()];
//        String[] startTimeArray = new String[cursor.getCount()];
//        String[] endTimeArray = new String[cursor.getCount()];
//        if (cursor != null)
//        {
//            while (cursor.moveToNext())
//            {
//                id = cursor.getString(cursor.getColumnIndex("_id"));
//                //edittedLogsShiftCount = Integer.valueOf(cursor.getString(cursor.getColumnIndex("shift_count")));
//                //editedLogsWeekCount = Integer.valueOf(cursor.getString(cursor.getColumnIndex("week_count")));
//                String status = cursor.getString(cursor.getColumnIndex("status"));
//                String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
//                String endTime = cursor.getString(cursor.getColumnIndex("end_time"));
//
//                statusArray[cursor.getPosition()] = status;
//                startTimeArray[cursor.getPosition()] = startTime;
//                endTimeArray[cursor.getPosition()] = endTime;
//            }
//        }
//        cursor.close();
//
//                System.out.println("AA String Array ---> " + Arrays.toString(statusArray));
//                System.out.println("AA startDateArray ---> " + Arrays.toString(startTimeArray));
//               System.out.println("AA endDateArray ---> " + Arrays.toString(endTimeArray));
//
//        if (statusArray.length > 1)
//        {
//            Toast.makeText(CheckForUnidentifiedLogsByAdmin.this, "You Can only modify a single status or a straight line", Toast.LENGTH_SHORT).show();
//        }
//
////            else if (statusArray[0].equals("Driving")) // Uncomment
////                {
////                    Toast.makeText(CheckForUnidentifiedLogsByAdmin.this, "Driving Cannot be edited", Toast.LENGTH_SHORT).show();
////                }
//
//        else if (statusArray.length == 1) {
//            dblogs.cleanErrorAndExemptionsColumn();
//            dblogs.cleanErrorAndExemptionsColumnInActivityTable();
//            dblogs.cleanErrorAndExemptionsColumnInEditActivityTable();
//
//            if (startTimeArray[0].equals(startTimeTmp) && endTimeArray[0].equals(endTimeTmp)) {
//                System.out.println("Start and End Time are Same");
//                dblogs.updateStatusOnly(Integer.valueOf(id), strName);
//                GetDataAfterEditLogs();
//                networkCallToUploadRecord("8", strName, startTimeData, endTimeData);
//
//
//            } else if (startTimeArray[0].equals(startTimeTmp)) { // if start time remains same
//                System.out.println("End Time Only Changed");
//                dblogs.splitStartRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName);
//                GetDataAfterEditLogs();
//                networkCallToUploadRecord("8", strName, startTimeData, endTimeData);
//
//
//            } else if (endTimeArray[0].equals(endTimeTmp)) { // if end time remains same
//                System.out.println("Start Time Only Changed");
//                dblogs.splitEndRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName);
//                GetDataAfterEditLogs();
//                networkCallToUploadRecord("8", strName, startTimeData, endTimeData);
//
//
//            } else {
//                System.out.println("split condition");
//                dblogs.splitMiddleRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName);
//                GetDataAfterEditLogs();
//                networkCallToUploadRecord("8", strName, startTimeData, endTimeData);
//
//            }
//        }
//
//
//
//
//    }// interface method ends here


    public String callAdminAssignedDriverLogs() {

        OkHttpClient client = new OkHttpClient();
        String getUlogs = TMSConstant.UnidentifiedLogsAssignedByAdmin;
        Request unlogsAssignedrequest;

        unlogsAssignedrequest = new Request.Builder().url(getUlogs + SaveSharedPreference.getToken(this)).get().build();

        client.newCall(unlogsAssignedrequest).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {

                System.out.println("bh inside Upload service onFailure==");
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    // response fail
                    throw new IOException("Unexpected code " + response);
                } else {

                    String respString = response.body().string();
                    Log.e("TAG", "bh=response.body()   respString==" + respString);
                    if (respString != null) {
                        try {
                            //  json11 = new JSONObject(respString);
                            apiRespList = respString;

//                            Intent intent11=new Intent(BaseActivity.this,CheckForUnidentifiedLogsByAdmin.class);
//                            intent11.putExtra("UNLIST",respString);
//                            startActivity(intent11);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        System.out.println("bh= resp failed  ==" + respString);
                    }
                }


            }
        });
        return apiRespList;
    }

    public void networkCalltoApproveUnindetifedStatus(String trip_id_selected) {

        String approveUnlogsStatusURL = UntripApproveURL + SaveSharedPreference.getToken(CheckForUnidentifiedLogsByAdmin.this);
        //  OkHttpClient client = new OkHttpClient();
        OkHttpClient client = new OkHttpClient()
                .newBuilder()
                .writeTimeout(80, TimeUnit.SECONDS)
                .readTimeout(80, TimeUnit.SECONDS)
                .build();

        msg = "";
        resp = "";
        RequestBody body = new FormBody.Builder()
                .add("trip_id", trip_id_selected)
                .build();
        Request request = new Request.Builder().url(approveUnlogsStatusURL).post(body).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        //rotateLoading.stop();
//                        if (dialog.isShowing())
//                        {
//                            dialog.dismiss();
//                        }
                        ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                        dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Please check your internet connection and try again");
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
//                if (dialog.isShowing())
//                {
//                    dialog.dismiss();
//                }
                resp = response.body().string();
                JSONObject json = null;
                if (!"".equals(resp)) {
                    try {
                        json = new JSONObject(resp);
                        msg = json.getString("message");
                        if (msg.equals("success")) {
                            CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                    dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Trip Log updated successfully");
                                }
                            });
                            //ViewDialog dialog = new ViewDialog();
                            //dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Trip Log updated successfully");
                        } else if (msg.equals("fail")) {
                            CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                    dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Trip Log couldn't update");
                                }
                            });
                            //ViewDialog dialog = new ViewDialog();
                            //dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Trip Log couldn't update");
                        } else {
                            CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                    dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, msg);
                                }
                            });

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                } else {
                    CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                            dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Please check your internet connection and try again");
                        }
                    });
                }
            }
        });

    }


    public void networkCallToUploadRecord(String new_trip_status, String str_Name, String start_TimeData, String end_TimeData, int objId) {


        Gson gson = new Gson();
        if (objId != 0) {

            udbm = dblogs.getSpecificUnidentifiedRecord(objId);
            Type type = new TypeToken<UnidentifiedDataModel>() {
            }.getType();
            String u_tripid = trip_id;
            UnidentifiedDataModel uDataModel = gson.fromJson(udbm.getU_record_obj(), type);

            JSONObject start_obj = new JSONObject();
            try {
                start_obj.put("latitude", uDataModel.getU_lattmin());
                start_obj.put("longitude", uDataModel.getU_lonnmin());
                start_obj.put("odometer_reading", uDataModel.getU_odometer());
                start_obj.put("city", uDataModel.getU_start_city());
                start_obj.put("state", uDataModel.getU_start_state());
                start_obj.put("engine_hrs", uDataModel.getU_engineHours());
                start_obj.put("speed", uDataModel.getU_road_speed());
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

            JSONObject end_obj = new JSONObject();
            try {
                end_obj.put("latitude", uDataModel.getU_end_lattmin());
                end_obj.put("longitude", uDataModel.getU_end_lonnmin());
                end_obj.put("odometer_reading", uDataModel.getU_end_ododmeter());
                end_obj.put("city", uDataModel.getU_end_city());
                end_obj.put("state", uDataModel.getU_end_state());
                end_obj.put("engine_hrs", uDataModel.getU_engineHours());
                end_obj.put("speed", uDataModel.getU_road_speed());
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }


            String status = "2";

            RequestBody body = new FormBody.Builder()
                    .add("new_trip_status", new_trip_status)
                    .add("new_driver_status", status)
                    .add("start", uDataModel.getU_start_date_time())
                    .add("end", uDataModel.getU_end_date_time())
                    .add("is_unidentified", "1")
                    .add("start_records", start_obj.toString())
                    .add("end_records", end_obj.toString())
                    .build();

            Request request = new Request.Builder().url(TMSConstant.UpdateTripLogAfterAfterEditAPI + SaveSharedPreference.getToken(context)).post(body).build();
            Log.e("bbk", "unidentified body===" + body);
            Log.e("bbk", "unidentified req===" + request);
            OkHttpClient client = new OkHttpClient();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e("bbk", "unidentified error===" + e.toString());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    Log.e("bbk", "unidentified resp===" + response.toString());

                    JSONObject json = null;
                    if (!"".equals(response.toString())) {
                        try {
                            json = new JSONObject(response.toString());
                            msg = json.getString("message");
                            if (msg.equals("success")) {
                                dblogs.deleteUnidentifiedRecord(udbm.getU_record_id());
                                new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                                        .content("Unidentified Log updated successfully")
                                        .positiveText("OK")
                                        .show();
                            } else if (msg.equals("fail")) {
                                new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                                        .content("Unidentified Log couldn't update")
                                        .positiveText("OK")
                                        .show();
                            } else {
                                new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                                        .content(msg)
                                        .positiveText("OK")
                                        .show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                }
            });

        } else {
            System.out.println("unidetified table is empty ");
        }

        // UpdateTripLogAfterAfterEdit logAfterAfterEdit = new UpdateTripLogAfterAfterEdit(trip_id_selected);

//        UpdateTripLogAfterAfterEdit logAfterAfterEdit = new UpdateTripLogAfterAfterEdit(tripnewstatus, str_Name, start_TimeData, end_TimeData);
//        try
//        {
//            result = logAfterAfterEdit.execute(UntripApproveURL + SaveSharedPreference.getToken(CheckForUnidentifiedLogsByAdmin.this)).get();
//        }
//        catch (ExecutionException e)
//        {
//            e.printStackTrace();
//        }
//        catch (InterruptedException e)
//        {
//            e.printStackTrace();
//        }
    }

    public void GetDataAfterEditLogs() {
        failureToTake30MinuteErrorCounter = 0;
        OnDutyForMoreThan4HoursErrorCounter = 0;
        OnDutyForMoreThan60HoursErrorCounter = 0;
        totalDrivingHours = 0;
        totalOffDutyHours = 0;
        totalOnDutyHours = 0;
        totalSleeperBerthHours = 0;
        totalThirtyMinuteBreakHours = 0;
        longestOffDutyHourForSingleShift = 0;
        longestSleeperBerthHourForSingleShift = 0;
        totalLongestOffDuty = 0;
        totalDutyHoursForLastSevenDays = 0;
        totalShiftHours = 0;
        totalShiftHoursForWholeWeek = 0;
        longestOffDutyHoursForEditLogs = 0;
        drivingcounter = 0;
        onDutyCounter = 0;
        counter = 0;
        edittedLogsShiftCount = 1;
        editedLogsWeekCount = 1;
        TotalOnDuty = 0;
        TotalThirtyMinuteBreak = 0;
        TotalOffDuty = 0;
        totalDutyHoursForLastSevenDaysGlobal = 0;
        SaveSharedPreference.DayCounter(CheckForUnidentifiedLogsByAdmin.this, 1);
        SaveSharedPreference.WeekCounter(CheckForUnidentifiedLogsByAdmin.this, 1);
        final Cursor cursor = dblogs.getSortedRecordsAsPerDateAfterEdit();
        //System.out.println("getSortedRecordsAsPerDateAfterEdit --> "+cursorToString(cursor));
        errorChangeCodeFor7days();
        for (int i = 0; i <= cursor.getCount(); i++) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String idValue = cursor.getString(cursor.getColumnIndex("_id"));
                    columnId = Integer.valueOf(idValue);
                    String status = cursor.getString(cursor.getColumnIndex("status"));
                    currentStatusFromLogs = status;
                    String startDate = cursor.getString(cursor.getColumnIndex("start_date"));
                    String endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                    String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                    String endDateTimeForDB = cursor.getString(cursor.getColumnIndex("date_time"));
                    String endTime = cursor.getString(cursor.getColumnIndex("end_time"));
                    String start_date_time = cursor.getString(cursor.getColumnIndex("start_date_time"));
                    String current_shift_count = cursor.getString(cursor.getColumnIndex("shift_count"));


                    dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));
                    dblogs.updateWeeklyShiftCount(columnId, String.valueOf(editedLogsWeekCount));

                    CalculateHosAfterEditingLogs(idValue, endDateTimeForDB, status, startDate, endDate, startTime,
                            endTime, start_date_time, current_shift_count);
                    //CheckForHosErrors(idValue, status);
                }
            }
        }
        System.out.println("cursor size --> " + cursor.getCount());
        cursor.close();

        CallErrorUploadingAPI();

    }

    public void CalculateHosAfterEditingLogs(String idValue, String endDateTimeForDB, String status, String startDate, String endDate,
                                             String startTime, String endTime, String start_date_time, String current_shift_count) {

        if (status.equals("On Duty")) {
            continousDrivingCounter = 0;
            continusOffDutyCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous30MinuteBreakCounter = 0;
            continuous34HourCounter = 0;
            continuousOffSleeperBerthCounter = 0;
            //longestOffDutyHour = 0;

            if (continusOnDutyCounter == 0) {
                onDutyDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += onDutyDiff; // moved
            }
            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOnDuty += diff;
            totalShiftHoursForWholeWeek += diff;
            totalOnDutyHours += diff;

            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null) {
                while (previousRecordCursor.moveToNext()) {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("On Duty".equals(status1)) {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continusOnDutyCounter == 1) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        longestOnDutyForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate, endTime);
                        //totalShiftHours += longestOnDutyForEditLogs; // moved
                        System.out.print("longestOnDutyForEditLogs --> " + longestOnDutyForEditLogs);
                        //longestOnDuty = longestOnDutyForEditLogs;

                    }
                }
                previousRecordCursor.close();
            }


            if (onDutyDiff > longestOnDuty) {
                longestOnDuty = onDutyDiff;
            }
            if (continusOnDutyCounter > 0) {
                if (longestOnDutyForEditLogs > longestOnDuty) {
                    longestOnDuty = longestOnDutyForEditLogs;
                }
            }
            continusOnDutyCounter++;


            longestOffDutyPlusSleeperBerth = 0;
            continuousOffSleeperBerthCounter = 0;
            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
            offDutyPlusSleeperBerth = 0;
        } else if (status.equals("Sleep Berth")) {
            continusOnDutyCounter = 0;
            continousDrivingCounter = 0;
            continusOffDutyCounter = 0;
            continuous30MinuteBreakCounter = 0;
            continuous34HourCounter = 0;

            if (continusSleeperBerthCounter == 0) {
                sleeperBerthDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += sleeperBerthDiff; //Moved
                //totalOffDutyHours += sleeperBerthDiff; //Moved
            }
            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOffDuty += diff;


            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null) {
                while (previousRecordCursor.moveToNext()) {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Sleep Berth".equals(status1)) {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continusSleeperBerthCounter == 1) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        longestSleeperBerthCounterForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate, endTime);
                        System.out.print("longestSleeperBerthCounterForEditLogs --> " + longestSleeperBerthCounterForEditLogs);
                        //totalShiftHours += sleeperBerthDiff; //Moved
                        //totalOffDutyHours += sleeperBerthDiff; //Moved
                        //longestSleeperBerthHour = longestSleeperBerthCounterForEditLogs;

                    }
                }
                previousRecordCursor.close();
            }


            if (sleeperBerthDiff > longestSleeperBerthHour) {
                longestSleeperBerthHour = sleeperBerthDiff;
                longestSleeperBerthHourForSingleShift = sleeperBerthDiff;
                longestSleeperBerthCounterForEditLogs = sleeperBerthDiff;
            }

            if (continusSleeperBerthCounter > 0) {
                if (longestSleeperBerthCounterForEditLogs > longestSleeperBerthHour) {
                    longestSleeperBerthHourForSingleShift = longestSleeperBerthCounterForEditLogs;
                    longestSleeperBerthHour = longestSleeperBerthCounterForEditLogs;
                }
            }

            totalLongestOffDuty += longestSleeperBerthHourForSingleShift;

            if (longestSleeperBerthHour > 120) {
                SaveSharedPreference.MinTwoHourSleeperBerth(CheckForUnidentifiedLogsByAdmin.this, true);
            }

            continusSleeperBerthCounter++;
            DriverStatusActivity.longestSleeperBerthHour = 0;
            DriverStatusActivity.longestSleeperBerthHourForSingleShift = 0;

            CalculateOffSleeperBerth(status, idValue, endDateTimeForDB, startDate, startTime, endDate, endTime);
        } else if (status.equals("30 Minute Break")) {
            continusOnDutyCounter = 0;
            continousDrivingCounter = 0;
            continusOffDutyCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous34HourCounter = 0;
            continuousOffSleeperBerthCounter = 0;

            if (continuous30MinuteBreakCounter == 0) {
                timeDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += timeDiff; //moved
                //totalOffDutyHours += timeDiff; //moved
            }
            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOffDuty += diff;

            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null) {
                while (previousRecordCursor.moveToNext()) {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("30 Minute Break".equals(status1)) {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continuous30MinuteBreakCounter == 1) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        longestSleeperBerthCounterForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate, endTime);
                        System.out.print("longestSleeperBerthCounterForEditLogs --> " + longestSleeperBerthCounterForEditLogs);
                        //totalShiftHours += longestSleeperBerthCounterForEditLogs;
                        //totalOffDutyHours += longestSleeperBerthCounterForEditLogs;
                        //longestSleeperBerthHour = longestSleeperBerthCounterForEditLogs;

                    }
                    previousRecordCursor.close();
                }
            }

            TotalThirtyMinuteBreak += timeDiff;


            if (timeDiff > breakHours) {
                breakHours = timeDiff;
            }

            if (continuous30MinuteBreakCounter > 0) {
                // if this counter is true then only assigns longest consecutive hrs
                breakHours = longestSleeperBerthCounterForEditLogs;
            }

            if (breakHours >= 30) {
                TotalThirtyMinuteBreak = breakHours;
            }

            continuous30MinuteBreakCounter++;
            DriverStatusActivity.breakHours = 0;

            longestOffDutyPlusSleeperBerth = 0;
            continuousOffSleeperBerthCounter = 0;
            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
            offDutyPlusSleeperBerth = 0;
        } else if (status.equals("Driving")) {
            continusOffDutyCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous30MinuteBreakCounter = 0;
            continuous34HourCounter = 0;
            continuousOffSleeperBerthCounter = 0;

            if (continousDrivingCounter == 0) {
                drivingHourDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalDrivingHours += drivingHourDiff;// moved
                //totalShiftHours += drivingHourDiff; // moved
            }

            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOnDuty += diff;
            totalShiftHoursForWholeWeek += diff;
            totalDrivingHours += diff;

            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null) {
                while (previousRecordCursor.moveToNext()) {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Driving".equals(status1)) {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continousDrivingCounter == 1) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }
                        longestDrivingHoursForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate, endTime);
                        //totalDrivingHours += longestDrivingHoursForEditLogs; // moved
                        //totalShiftHours += longestDrivingHoursForEditLogs; // moved
                        System.out.print("longestDrivingHoursForEditLogs --> " + longestDrivingHoursForEditLogs);
                        //longestDrivingHours = longestDrivingHoursForEditLogs;

                    }
                }

                previousRecordCursor.close();
            }


            //TotalDriving += drivingHourDiff;

            if (drivingHourDiff > longestDrivingHours) {
                longestDrivingHours = drivingHourDiff;
            }
            if (continousDrivingCounter > 0) {
                if (longestDrivingHoursForEditLogs > longestDrivingHours) {
                    longestDrivingHours = longestDrivingHoursForEditLogs;
                }
            }

            continousDrivingCounter++;
            DriverStatusActivity.longestDrivingHoursHos = 0;

            longestOffDutyPlusSleeperBerth = 0;
            continuousOffSleeperBerthCounter = 0;
            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
            offDutyPlusSleeperBerth = 0;

            System.out.println("totalDrivingHours after edit --> " + totalDrivingHours);
            System.out.println("columnId --> " + idValue);
            System.out.println("longestDrivingHours --> " + longestDrivingHours);
        } else if (status.equals("Off Duty")) {
            continusOnDutyCounter = 0;
            continousDrivingCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous30MinuteBreakCounter = 0;
            continuous34HourCounter = 0;

            if (continusOffDutyCounter == 0) {
                offDutyHourDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += offDutyHourDiff; //Moved
                //totalOffDutyHours += offDutyHourDiff; //Moved
            }

            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOffDuty += diff;
            totalOffDutyHours += diff;

            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null) {
                while (previousRecordCursor.moveToNext()) {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Off Duty".equals(status1)) {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continusOffDutyCounter == 1) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        longestOffDutyHoursForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate, endTime);
                        System.out.print("longestOffDutyHoursForEditLogs --> " + longestOffDutyHoursForEditLogs);
                        //totalShiftHours += longestOffDutyHoursForEditLogs; //Moved
                        //totalOffDutyHours += longestOffDutyHoursForEditLogs; //Moved
                        //longestOffDutyHour = longestOffDutyHoursForEditLogs;

                    }
                }

                previousRecordCursor.close();
            }


            if (offDutyHourDiff > longestOffDutyHour) {
                longestOffDutyHour = offDutyHourDiff;
                longestOffDutyHourForSingleShift = offDutyHourDiff;
            }
            if (continusOffDutyCounter > 0) {
                // if this counter is true then only assigns longest consecutive hrs
                if (longestOffDutyHoursForEditLogs > longestOffDutyHour) {
                    longestOffDutyHourForSingleShift = longestOffDutyHoursForEditLogs;
                    longestOffDutyHour = longestOffDutyHoursForEditLogs;
                }
            }

            totalLongestOffDuty += longestOffDutyHourForSingleShift;

            if (longestOffDutyHour > 120) {
                SaveSharedPreference.MinTwoHoursOffDuty(CheckForUnidentifiedLogsByAdmin.this, true);
            }

            continusOffDutyCounter++;
            DriverStatusActivity.longestOffDutyHour = 0;
            DriverStatusActivity.longestOffDutyHourForSingleShift = 0;

            CalculateOffSleeperBerth(status, idValue, endDateTimeForDB, startDate, startTime, endDate, endTime);
        } else if (status.equals("34 HR Restart")) {
            continusOnDutyCounter = 0;
            continousDrivingCounter = 0;
            continusOffDutyCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous30MinuteBreakCounter = 0;

            if (continuous34HourCounter == 0) {
                thirtyFourHourtimeDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += thirtyFourHourtimeDiff; //moved
            }
            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOffDuty += diff;

            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null) {
                while (previousRecordCursor.moveToNext()) {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Off Duty".equals(status1)) {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continuous34HourCounter == 1) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        longest34HourResetForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate, endTime);
                        //System.out.print("longest34HourResetForEditLogs --> "+longest34HourResetForEditLogs);
                        //totalShiftHours += longest34HourResetForEditLogs; //moved

                    }
                }
                previousRecordCursor.close();
            }


            if (thirtyFourHourtimeDiff > thirtyFourHourRestart) {
                thirtyFourHourRestart = thirtyFourHourtimeDiff;
            }

            if (continuous34HourCounter > 0) {
                // if this counter is true then only assigns longest consecutive hrs
                if (longest34HourResetForEditLogs > thirtyFourHourRestart) {
                    thirtyFourHourRestart = longest34HourResetForEditLogs;
                }
            }
            continuous34HourCounter++;
        }


        //totalShiftHoursForWholeWeek += totalDrivingHours+totalOnDutyHours;
        if ("Passenger".equals(cargo_type)) {
            totalShiftHours = totalDrivingHours + totalOnDutyHours;
        } else {
            totalShiftHours = totalDrivingHours + totalOnDutyHours + TotalOffDuty;
        }

        System.out.println("--------------------------Edit Status Page----------------------------");
        System.out.println("totalShiftHours  ---> " + totalShiftHours);
        System.out.println("ShiftCount  ---> " + current_shift_count);
        System.out.println("WeekCount  ---> " + editedLogsWeekCount);
        System.out.println("totalShiftHoursForWholeWeek  ---> " + totalShiftHoursForWholeWeek);
        System.out.println("Longest Sleep Berth ---> " + longestSleeperBerthHour);
        //System.out.println("Longest Driving ---> "+longestDrivingHours);
        System.out.println("Longest off Duty ---> " + longestOffDutyHour);
        System.out.println("Longest 30 Minute Break ---> " + breakHours);
        System.out.println("Longest 34 Hour ---> " + thirtyFourHourRestart);

        CheckForHosErrors(idValue, status, current_shift_count, endDateTimeForDB);

    }

    public void CheckForHosErrors(String idValue, String status, String current_shift_count, String endDateTimeForDB) {
        System.out.println("CheckForHosErrors --> " + totalDrivingHours);

        if ("Passenger".equals(cargo_type)) // For Passenger carrying vehicles
        {
            if (CheckForCurrentExemptionForCurrentShift(current_shift_count, "Adverse Condition")) {
                Toast.makeText(this, "Adverse Condition exemption Added", Toast.LENGTH_SHORT).show();
                //dblogs.updateExemptionName(Integer.valueOf(idValue), "Adverse Conditions");
                shiftDrivingHoursAssigned = shiftDrivingHoursAssignedTmp + 2;
                SaveSharedPreference.AdverseExemptionsTaken(context, true, shiftDrivingHoursAssigned);
            } else {
                shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
            }

            GetLastStatusFromDatabase(CheckForUnidentifiedLogsByAdmin.this);


            if (CheckForCurrentExemptionForCurrentShift(current_shift_count, "16 Hour Short Haul Exception")) {
                if ("Passenger".equals(cargo_type)) {
                    totalShiftTime = 900 + 120;
                } else {
                    totalShiftTime = 840 + 120;
                }

            } else {
                if ("Passenger".equals(cargo_type)) {
                    totalShiftTime = 900;
                } else {
                    totalShiftTime = 840;
                }

            }

            if (totalShiftHours > totalShiftTime) {
                System.out.println("Reset Daily Cycle, from edit status page totalShiftHours > totalShiftTime");
                if (!("Sleep Berth".equals(status))
                        && !("Off Duty".equals(status))
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status))) {
                    if ((longestOffDutyHour >= 480) || (longestOffDutyPlusSleeperBerthForSingleShift >= 480)) {
                        testCounter = 0;
                        /*if (longestOffDutyHourForSingleShift > 600)
                        {
                            longestOffDutyHourForSingleShift = 0;
                        }*/

                        if (longestOffDutyHoursForEditLogs >= 480) {
                            longestOffDutyHoursForEditLogs = 0;
                        }

                        //if (longestSleeperBerthHourForSingleShift > 600)
                        {
                            longestSleeperBerthHourForSingleShift = 0;
                        }
                        totalLongestOffDuty = 0;

                        if (longestSleeperBerthCounterForEditLogs >= 480) {
                            longestSleeperBerthCounterForEditLogs = 0;
                        }
                        longestDrivingHoursForEditLogs = 0;

                        System.out.println("starting new trip, from edit status page");
                        //int cnt = SaveSharedPreference.getDayCount(EditStatusPageActivity.this);
                        ++edittedLogsShiftCount;
                        SaveSharedPreference.DayCounter(CheckForUnidentifiedLogsByAdmin.this, edittedLogsShiftCount);
                        dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));

                        longestSleeperBerthHour = 0;
                        longestOffDutyHour = 0;
                        totalShiftHours = 0;
                        //totalDrivingHours = 0;
                        //totalOffDutyHours = 0;
                        //longestDrivingHours = 0;
                        //TotalOnDuty = 0;
                        //TotalOffDuty = 0;
                        longestOffDutyHourForSingleShift = 0;

                        OnDutyForMoreThan4HoursErrorCounter = 0;
                        failureToTake30MinuteErrorCounter = 0;

                        /////////////////////////////////////////////
                        longestOffDutyPlusSleeperBerth = 0;
                        continuousOffSleeperBerthCounter = 0;
                        LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                        longestOffDutyPlusSleeperBerthForSingleShift = 0;
                        offDutyPlusSleeperBerth = 0;
                        ////////////////////////////////////////////////////

                        SaveSharedPreference.HundredMileRadius(CheckForUnidentifiedLogsByAdmin.this, false);//Reset Hundred Mile Status id selected
                        dblogs.updateStatusTable(1, "true");
                        System.out.println("Updated value to True total shift > 14 hrs");
                        //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                        if (hosErrorId.equals("1") || hosErrorId.equals("4") || hosErrorId.equals("5")) {
                            hosErrorId = "0";
                        }

                        errorValuearr = new String[]{};
                        ;
                        errorValue = "";
                        error = "";

                        SaveSharedPreference.FourteenSixteenHoursError(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.ThirtyMinuteBreakError(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.DrivingOverElevenHours(CheckForUnidentifiedLogsByAdmin.this, false);

                        SaveSharedPreference.MinTwoHoursOffDuty(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.MinTwoHourSleeperBerth(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, false);

                        drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
                        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);

                        //SaveSharedPreference.AdverseExemptionsEnabled(CheckForUnidentifiedLogsByAdmin.this, false);

                    } else if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency")) {
                        if ("Driving".equals(status) || "On Duty".equals(status)) {
                            //if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "16 Hour Short Haul Exception"))
                            //{
                            System.out.println(errorValue + ", On duty for more than 14/16 hours");
                            hosErrorId = "7";
                            System.out.println("From DriverStatus Activity --> hosErrorId = " + hosErrorId);
                            UpdateErrorIfNotPresent("On Duty for more than " + shiftHoursAssigned + " Hours", hosErrorId, Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                            SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, true);
                            //}

                        }
                    } else {
                        if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency"))//Changed
                        {
                            SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, true);
                        }
                    }

                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB)))) {
                    TotalOnDuty = 0;
                    TotalOffDuty = 0;
                    if (continousDrivingCounter == 0) {
                        totalDrivingHours = 0;
                        longestDrivingHours = 0;
                    }
                    if (continusOnDutyCounter == 0) {
                        totalOnDutyHours = 0;
                    }
                    //longestOffDutyHourForSingleShift = 0;
                }
            } else if ((longestOffDutyHour >= 480) || (longestOffDutyPlusSleeperBerthForSingleShift >= 480)) {
                System.out.println("Reset Daily Cycle, after 600 minutes");
                if (!("Sleep Berth".equals(status)) && !("Off Duty".equals(status))
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status))) {
                    testCounter = 0;
                    //if (SaveSharedPreference.getStatusChanged(CheckForUnidentifiedLogsByAdmin.this))
                    {
                    /*if (longestOffDutyHourForSingleShift > 600)
                    {
                        longestOffDutyHourForSingleShift = 0;
                    }*/

                        if (longestOffDutyHoursForEditLogs >= 480) {
                            longestOffDutyHoursForEditLogs = 0;
                        }

                        //if (longestSleeperBerthHourForSingleShift > 600)
                        {
                            longestSleeperBerthHourForSingleShift = 0;
                        }
                        totalLongestOffDuty = 0;

                        if (longestSleeperBerthCounterForEditLogs >= 480) {
                            longestSleeperBerthCounterForEditLogs = 0;
                        }

                        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);

                        OnDutyForMoreThan4HoursErrorCounter = 0;
                        failureToTake30MinuteErrorCounter = 0;

                        longestDrivingHoursForEditLogs = 0;
                        longestOffDutyHour = 0;
                        longestSleeperBerthHour = 0;
                        //longestDrivingHours = 0;
                        //TotalOnDuty = 0;
                        //TotalOffDuty = 0;
                        longestOffDutyHourForSingleShift = 0;

                        /////////////////////////////////////////////
                        longestOffDutyPlusSleeperBerth = 0;
                        continuousOffSleeperBerthCounter = 0;
                        LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                        longestOffDutyPlusSleeperBerthForSingleShift = 0;
                        offDutyPlusSleeperBerth = 0;
                        ////////////////////////////////////////////////////

                        System.out.println("starting new trip, after 600 minutes");
                        //int cnt = SaveSharedPreference.getDayCount(CheckForUnidentifiedLogsByAdmin.this);
                        ++edittedLogsShiftCount;
                        SaveSharedPreference.DayCounter(CheckForUnidentifiedLogsByAdmin.this, edittedLogsShiftCount);
                        dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));
                        if (exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions")) {
                            exemptionSelected = "0";
                        }
                        totalShiftHours = 0;
                        //totalDrivingHours = 0;
                        //totalOffDutyHours = 0;
                        errorValuearr = new String[]{};
                        errorValue = "";
                        error = "";

                        System.out.println("Reset Total Shift to zero from else if");
                        SaveSharedPreference.MinTwoHoursOffDuty(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.MinTwoHourSleeperBerth(CheckForUnidentifiedLogsByAdmin.this, false);
                        //SaveSharedPreference.StatusChanged(CheckForUnidentifiedLogsByAdmin.this, false);
                    }
                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB)))) {
                    TotalOnDuty = 0;
                    TotalOffDuty = 0;
                    if (continousDrivingCounter == 0) {
                        totalDrivingHours = 0;
                        longestDrivingHours = 0;
                    }
                    if (continusOnDutyCounter == 0) {
                        totalOnDutyHours = 0;
                    }

                    //longestOffDutyHourForSingleShift = 0;
                }
            }

            if (totalDrivingHours > (shiftDrivingHoursAssigned * 60)) {
                //if ("Off Duty".equals(status)||"Driving".equals(status))
                if ("Driving".equals(status)) {
                    System.out.println(errorValue + ", Driving over the " + shiftDrivingHoursAssigned + " Hours Limit");

                    List<String> list = Arrays.asList(hosErrorId.split(","));

                    if ("".equals(hosErrorId) || "0".equals(hosErrorId)) {
                        hosErrorId = "6";
                        SaveSharedPreference.SaveAllTheErrors(context, hosErrorId);
                    } else if (list.contains("6") || ("6").equals(hosErrorId)) {
                        System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                    } else {
                        hosErrorId = hosErrorId + ",6";
                        SaveSharedPreference.SaveAllTheErrors(context, hosErrorId);
                    }


                    System.out.println("From DriverStatus Activity --> hosErrorId = " + hosErrorId);
                    UpdateErrorIfNotPresent("Driving over the " + shiftDrivingHoursAssigned + " Hours Limit", hosErrorId, Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                    SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, true);
                }
            }
        } else // For Property carrying vehicles
        {
            if (CheckForCurrentExemptionForCurrentShift(current_shift_count, "Adverse Condition")) {
                Toast.makeText(this, "Adverse Condition exemption Added", Toast.LENGTH_SHORT).show();
                //dblogs.updateExemptionName(Integer.valueOf(idValue), "Adverse Conditions");
                shiftDrivingHoursAssigned = shiftDrivingHoursAssignedTmp + 2;
                SaveSharedPreference.AdverseExemptionsTaken(context, true, shiftDrivingHoursAssigned);
            } else {
                shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
            }

            GetLastStatusFromDatabase(CheckForUnidentifiedLogsByAdmin.this);


            if (CheckForCurrentExemptionForCurrentShift(current_shift_count, "16 Hour Short Haul Exception")) {
                if ("Passenger".equals(cargo_type)) {
                    totalShiftTime = 900 + 120;
                } else {
                    totalShiftTime = 840 + 120;
                }

            } else {
                if ("Passenger".equals(cargo_type)) {
                    totalShiftTime = 900;
                } else {
                    totalShiftTime = 840;
                }

            }

            //if (longestOffDutyHour > 2040 || thirtyFourHourRestart > 2040 || longestOffDutyHour+longestSleeperBerthHour > 2040)
            if (longestOffDutyHour > 2040 || thirtyFourHourRestart > 2040 || longestOffDutyPlusSleeperBerthForSingleShift > 2040) {
                System.out.println("Reset Weekly Cycle, from edit status page 2040");

                //if (testCounter == 0)
                //{
                if (!("Sleep Berth".equals(status))
                        && !("Off Duty".equals(status)
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status)))) {
                    System.out.println("Reset Weekly Cycle, from edit status page");
                    SaveSharedPreference.SixteenHourHaul(CheckForUnidentifiedLogsByAdmin.this, false); // for resetting 16 hour haul exemption if taken
                    drivingHourDiff = 0;
                    offDutyHourDiff = 0;
                    //totalDrivingHours = 0;
                    sleeperBerthHourDiff = 0;
                    //longestDrivingHours = 0;
                    longestDrivingHoursForEditLogs = 0;
                    //totalOnDutyHours = 0;
                    //totalOffDutyHours = 0;
                    sleeperBerthDiff = 0;
                    longestSleeperBerthHour = 0;
                    breakHours = 0;
                    longestOffDutyHour = 0;
                    thirtyFourHourRestart = 0;
                    longestSleeperBerthHourForSingleShift = 0;
                    totalLongestOffDuty = 0;
                    totalShiftHours = 0;
                    longestOffDutyHoursForEditLogs = 0;
                    longestSleeperBerthCounterForEditLogs = 0;
                    //TotalOnDuty = 0;
                    //TotalOffDuty = 0;
                    longestOffDutyHourForSingleShift = 0;

                    /////////////////////////////////////////////
                    longestOffDutyPlusSleeperBerth = 0;
                    continuousOffSleeperBerthCounter = 0;
                    LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
                    offDutyPlusSleeperBerth = 0;
                    ////////////////////////////////////////////////////

                    //hosErrorId = "0";
                    if (exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions") || exemptionSelected.equals("16 Hour Short Haul Exception")) {
                        exemptionSelected = "0";
                    }
                    SaveSharedPreference.FourteenSixteenHoursError(CheckForUnidentifiedLogsByAdmin.this, false);
                    SaveSharedPreference.SixtySevntyHourError(CheckForUnidentifiedLogsByAdmin.this, false);
                    SaveSharedPreference.SevenEightDaysError(CheckForUnidentifiedLogsByAdmin.this, false);
                    SaveSharedPreference.ThirtyMinuteBreakError(CheckForUnidentifiedLogsByAdmin.this, false);
                    SaveSharedPreference.DrivingOverElevenHours(CheckForUnidentifiedLogsByAdmin.this, false);

                    System.out.println("starting new Week");

                    ++editedLogsWeekCount;
                    SaveSharedPreference.WeekCounter(CheckForUnidentifiedLogsByAdmin.this, editedLogsWeekCount);
                    dblogs.updateWeeklyShiftCount(columnId, String.valueOf(editedLogsWeekCount));

                    ++edittedLogsShiftCount;
                    SaveSharedPreference.DayCounter(CheckForUnidentifiedLogsByAdmin.this, edittedLogsShiftCount);
                    dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));

                    OnDutyForMoreThan4HoursErrorCounter = 0;
                    OnDutyForMoreThan60HoursErrorCounter = 0;
                    failureToTake30MinuteErrorCounter = 0;

                    errorValuearr = new String[]{};
                    errorValue = "";
                    error = "";
                    //totalShiftHours = 0;

                    //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                    SaveSharedPreference.MinTwoHoursOffDuty(CheckForUnidentifiedLogsByAdmin.this, false);
                    SaveSharedPreference.MinTwoHourSleeperBerth(CheckForUnidentifiedLogsByAdmin.this, false);
                    SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, false);

                    drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
                    shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                    //SaveSharedPreference.AdverseExemptionsEnabled(CheckForUnidentifiedLogsByAdmin.this, false);
                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB)))) {
                    if (testCounter == 0) {
                        TotalOnDuty = 0;
                        TotalOffDuty = 0;
                        //longestOffDutyHour = 0;
                        if (continousDrivingCounter == 0) {
                            //if (testCounter == 0)
                            //{
                            totalDrivingHours = 0;
                            longestDrivingHours = 0;
                            totalShiftHoursForWholeWeek = 0;
                            //}
                        }
                        if (continusOnDutyCounter == 0) {
                            totalOnDutyHours = 0;
                        }

                        testCounter++;
                    }

                    //longestOffDutyHourForSingleShift = 0;
                }

                //}


            }


            if (totalShiftHours > totalShiftTime) {

                System.out.println("Reset Daily Cycle, from edit status page totalShiftHours > totalShiftTime");
                //if (SaveSharedPreference.getStatusChanged(CheckForUnidentifiedLogsByAdmin.this))
                //{
                if (!("Sleep Berth".equals(status))
                        && !("Off Duty".equals(status))
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status))) {
                    if ((longestOffDutyHour >= 600) || (longestSleeperBerthHour >= 600)
                            || (longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                            || (longestOffDutyHour >= 480 && longestSleeperBerthHour >= 120)
                            || (longestOffDutyHour >= 120 && longestSleeperBerthHour >= 480)
                            || ((SaveSharedPreference.getMinTwoHourSleeperBerth(CheckForUnidentifiedLogsByAdmin.this)) && longestOffDutyHour >= 480)
                            || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(CheckForUnidentifiedLogsByAdmin.this)) && longestSleeperBerthHour >= 480) {
                        testCounter = 0;
                        /*if (longestOffDutyHourForSingleShift > 600)
                        {
                            longestOffDutyHourForSingleShift = 0;
                        }*/

                        if (longestOffDutyHoursForEditLogs >= 600) {
                            longestOffDutyHoursForEditLogs = 0;
                        }

                        //if (longestSleeperBerthHourForSingleShift > 600)
                        {
                            longestSleeperBerthHourForSingleShift = 0;
                        }
                        totalLongestOffDuty = 0;

                        if (longestSleeperBerthCounterForEditLogs >= 600) {
                            longestSleeperBerthCounterForEditLogs = 0;
                        }
                        longestDrivingHoursForEditLogs = 0;

                        System.out.println("starting new trip, from edit status page");
                        //int cnt = SaveSharedPreference.getDayCount(CheckForUnidentifiedLogsByAdmin.this);
                        ++edittedLogsShiftCount;
                        SaveSharedPreference.DayCounter(CheckForUnidentifiedLogsByAdmin.this, edittedLogsShiftCount);
                        dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));

                        longestSleeperBerthHour = 0;
                        longestOffDutyHour = 0;
                        totalShiftHours = 0;
                        //totalDrivingHours = 0;
                        //totalOffDutyHours = 0;
                        //longestDrivingHours = 0;
                        //TotalOnDuty = 0;
                        //TotalOffDuty = 0;
                        longestOffDutyHourForSingleShift = 0;

                        OnDutyForMoreThan4HoursErrorCounter = 0;
                        failureToTake30MinuteErrorCounter = 0;

                        /////////////////////////////////////////////
                        longestOffDutyPlusSleeperBerth = 0;
                        continuousOffSleeperBerthCounter = 0;
                        LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                        longestOffDutyPlusSleeperBerthForSingleShift = 0;
                        offDutyPlusSleeperBerth = 0;
                        ////////////////////////////////////////////////////

                        SaveSharedPreference.HundredMileRadius(CheckForUnidentifiedLogsByAdmin.this, false);//Reset Hundred Mile Status id selected
                        dblogs.updateStatusTable(1, "true");
                        System.out.println("Updated value to True total shift > 14 hrs");
                        //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                        if (hosErrorId.equals("1") || hosErrorId.equals("4") || hosErrorId.equals("5")) {
                            hosErrorId = "0";
                        }

                        errorValuearr = new String[]{};
                        ;
                        errorValue = "";
                        error = "";

                        SaveSharedPreference.FourteenSixteenHoursError(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.ThirtyMinuteBreakError(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.DrivingOverElevenHours(CheckForUnidentifiedLogsByAdmin.this, false);

                        SaveSharedPreference.MinTwoHoursOffDuty(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.MinTwoHourSleeperBerth(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, false);

                        drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
                        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);

                        //SaveSharedPreference.AdverseExemptionsEnabled(CheckForUnidentifiedLogsByAdmin.this, false);

                    } else if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency")) {
                        if ("Driving".equals(status) || "On Duty".equals(status)) {
                            //if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "16 Hour Short Haul Exception"))
                            //{
                            System.out.println(errorValue + ", On duty for more than 14/16 hours");
                            hosErrorId = "1";
                            System.out.println("From DriverStatus Activity --> hosErrorId = " + hosErrorId);
                            UpdateErrorIfNotPresent("On Duty for more than " + shiftHoursAssigned + " Hours", hosErrorId, Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                            SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, true);
                            //}

                        }
                    } else {
                        if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency"))//Changed
                        {
                            SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, true);
                        }
                    }

                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB)))) {
                    TotalOnDuty = 0;
                    TotalOffDuty = 0;
                    if (continousDrivingCounter == 0) {
                        totalDrivingHours = 0;
                        longestDrivingHours = 0;
                    }
                    if (continusOnDutyCounter == 0) {
                        totalOnDutyHours = 0;
                    }
                    //longestOffDutyHourForSingleShift = 0;
                }
            } else if ((longestOffDutyHour >= 600) || (longestSleeperBerthHour >= 600)
                    || (longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                    || (longestOffDutyHour >= 480 && longestSleeperBerthHour >= 120)
                    || (longestOffDutyHour >= 120 && longestSleeperBerthHour >= 480)
                    || ((SaveSharedPreference.getMinTwoHourSleeperBerth(CheckForUnidentifiedLogsByAdmin.this)) && longestOffDutyHour >= 480)
                    || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(CheckForUnidentifiedLogsByAdmin.this)) && longestSleeperBerthHour >= 480) {

                System.out.println("Reset Daily Cycle, after 600 minutes");
                if (!("Sleep Berth".equals(status)) && !("Off Duty".equals(status))
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status))) {
                    testCounter = 0;
                    //if (SaveSharedPreference.getStatusChanged(CheckForUnidentifiedLogsByAdmin.this))
                    {
                    /*if (longestOffDutyHourForSingleShift > 600)
                    {
                        longestOffDutyHourForSingleShift = 0;
                    }*/

                        if (longestOffDutyHoursForEditLogs >= 600) {
                            longestOffDutyHoursForEditLogs = 0;
                        }

                        //if (longestSleeperBerthHourForSingleShift > 600)
                        {
                            longestSleeperBerthHourForSingleShift = 0;
                        }
                        totalLongestOffDuty = 0;

                        if (longestSleeperBerthCounterForEditLogs >= 600) {
                            longestSleeperBerthCounterForEditLogs = 0;
                        }

                        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);

                        OnDutyForMoreThan4HoursErrorCounter = 0;
                        failureToTake30MinuteErrorCounter = 0;

                        longestDrivingHoursForEditLogs = 0;
                        longestOffDutyHour = 0;
                        longestSleeperBerthHour = 0;
                        //longestDrivingHours = 0;
                        //TotalOnDuty = 0;
                        //TotalOffDuty = 0;
                        longestOffDutyHourForSingleShift = 0;

                        /////////////////////////////////////////////
                        longestOffDutyPlusSleeperBerth = 0;
                        continuousOffSleeperBerthCounter = 0;
                        LongestOffSleeperBerthHourForConsecutiveRecords = 0;
                        longestOffDutyPlusSleeperBerthForSingleShift = 0;
                        offDutyPlusSleeperBerth = 0;
                        ////////////////////////////////////////////////////

                        System.out.println("starting new trip, after 600 minutes");
                        //int cnt = SaveSharedPreference.getDayCount(CheckForUnidentifiedLogsByAdmin.this);
                        ++edittedLogsShiftCount;
                        SaveSharedPreference.DayCounter(CheckForUnidentifiedLogsByAdmin.this, edittedLogsShiftCount);
                        dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));
                        if (exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions")) {
                            exemptionSelected = "0";
                        }
                        totalShiftHours = 0;
                        //totalDrivingHours = 0;
                        //totalOffDutyHours = 0;
                        errorValuearr = new String[]{};
                        errorValue = "";
                        error = "";

                        System.out.println("Reset Total Shift to zero from else if");
                        SaveSharedPreference.MinTwoHoursOffDuty(CheckForUnidentifiedLogsByAdmin.this, false);
                        SaveSharedPreference.MinTwoHourSleeperBerth(CheckForUnidentifiedLogsByAdmin.this, false);
                        //SaveSharedPreference.StatusChanged(CheckForUnidentifiedLogsByAdmin.this, false);
                    }
                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        || ("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB)))) {
                    TotalOnDuty = 0;
                    TotalOffDuty = 0;
                    if (continousDrivingCounter == 0) {
                        totalDrivingHours = 0;
                        longestDrivingHours = 0;
                    }
                    if (continusOnDutyCounter == 0) {
                        totalOnDutyHours = 0;
                    }

                    //longestOffDutyHourForSingleShift = 0;
                }
            }

            if (totalDrivingHours > (shiftDrivingHoursAssigned * 60)) {
                //if ("Off Duty".equals(status)||"Driving".equals(status))
                if ("Driving".equals(status)) {
                    System.out.println(errorValue + ", Driving over the " + shiftDrivingHoursAssigned + " Hours Limit");

                    List<String> list = Arrays.asList(hosErrorId.split(","));

                    if ("".equals(hosErrorId) || "0".equals(hosErrorId)) {
                        hosErrorId = "5";
                        SaveSharedPreference.SaveAllTheErrors(context, hosErrorId);
                    } else if (list.contains("5") || ("5").equals(hosErrorId)) {
                        System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                    } else {
                        hosErrorId = hosErrorId + ",5";
                        SaveSharedPreference.SaveAllTheErrors(context, hosErrorId);
                    }


                    System.out.println("From DriverStatus Activity --> hosErrorId = " + hosErrorId);
                    UpdateErrorIfNotPresent("Driving over the " + shiftDrivingHoursAssigned + " Hours Limit", hosErrorId, Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                    SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, true);
                }
            }

            if ((longestDrivingHours > 480 && longestOffDutyPlusSleeperBerthForSingleShift < 30))// || (longestDrivingHours > 480 && longestSleeperBerthHour < 30))//changed 30/8/17
            {
                if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency")) {
                    System.out.println(errorValue + ", 30 minute break rest");

                    if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "100 Mile Radius")) {
                        hosErrorId = "4";
                        System.out.println("From DriverStatus Activity --> hosErrorId = " + hosErrorId);
                        UpdateErrorIfNotPresent("Failure to Take Required 30 Minute Break", hosErrorId, Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                    }
                    SaveSharedPreference.HosErrorStatus(CheckForUnidentifiedLogsByAdmin.this, true);
                }
            }

        /*if (totalDutyHoursForLastSevenDaysGlobal <= 0 && "Driving".equals(status))
        {
            hosErrorId = "2";
            System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
            UpdateErrorIfNotPresent("On Duty for more than "+hoursAssigned+" Hours", hosErrorId, Integer.valueOf(idValue),endDateTimeForDB, current_shift_count);
        }*/

        /*if (totalShiftHoursForWholeWeek > hoursAssigned*60) old weekly shift error check code don't use
        {
            hosErrorId = "2";
            System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
            UpdateErrorIfNotPresent("On Duty for more than "+hoursAssigned+" Hours", hosErrorId, Integer.valueOf(idValue),endDateTimeForDB, current_shift_count);
        }*/
        }
    }


    public void CalculateOffSleeperBerth(String status, String idValue, String endDateTimeForDB,
                                         String startDate, String startTime, String endDate, String endTime) {
        DBLogs dblogs = new DBLogs(context);
        //continusOffDutyCounter = 0;
        continousDrivingCounterHos = 0;
        continuous30MinuteBreakCounter = 0;
        longestDrivingHoursForConsecutiveRecordsHos = 0;

        offSleeperDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
        //TotalSleepBerth += offSleeperDiff;

        if (continuousOffSleeperBerthCounter == 0) {
            //first time assigns hrs
            LongestOffSleeperBerthHourForConsecutiveRecords = offSleeperDiff;
        }

        if (Integer.valueOf(idValue) > 1) {
            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null) {
                while (previousRecordCursor.moveToNext()) {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Sleep Berth".equals(status1) || "Off Duty".equals(status1)) {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continuousOffSleeperBerthCounter == 1) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        LongestOffSleeperBerthHourForConsecutiveRecords = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate, endTime);
                        System.out.print("getLongestSleeperBerthHourForConsecutiveRecords --> " + LongestOffSleeperBerthHourForConsecutiveRecords);
                    }
                }
                previousRecordCursor.close();
            }
        }

        longestOffDutyPlusSleeperBerth = longestOffDutyPlusSleeperBerth + offSleeperDiff;
        longestOffDutyPlusSleeperBerthForSingleShift = longestOffDutyPlusSleeperBerth;

       /* if (offSleeperDiff > longestOffDutyPlusSleeperBerth)
        {
            longestOffDutyPlusSleeperBerth = offSleeperDiff;
            longestOffDutyPlusSleeperBerthForSingleShift = offSleeperDiff;
        }*/
        if (continuousOffSleeperBerthCounter > 0) {
            if (LongestOffSleeperBerthHourForConsecutiveRecords > longestOffDutyPlusSleeperBerthForSingleShift) {
                longestOffDutyPlusSleeperBerthForSingleShift = LongestOffSleeperBerthHourForConsecutiveRecords;
            }
        }
        continuousOffSleeperBerthCounter++;
        dblogs.close();
    }

    public void errorChangeCodeFor7days() {
        //weekcount
        String wkcnt = dblogs.getMaxweekCount();
        int cnt = 0;
        if (wkcnt != null) {
            cnt = Integer.parseInt(wkcnt);

        }

        while (cnt != (cnt - 2)) {
            if (cnt == 0) {
                return;
            } else {
                totalDutyHoursForLastSevenDays = 0;
                final Cursor lastSevenDaysOnDutyAndDrivingRecordsCursor = dblogs.getLastSevenDaysOnDutyAndDrivingRecords(GetCurrentDateForDB() + " 23:59:00", cnt, noOfDaysAssinged - 1);
                if (lastSevenDaysOnDutyAndDrivingRecordsCursor != null) {
                    while (lastSevenDaysOnDutyAndDrivingRecordsCursor.moveToNext()) {
                        String status = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("status"));
                        System.out.println("Status --> " + status);
                        String idValue = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("_id"));
                        String startDate = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("start_date"));
                        String endDate = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("end_date"));
                        String startTime = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("start_time"));
                        String endTime = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("end_time"));
                        String endDateTimeForDB = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("date_time"));
                        String current_shift_count = lastSevenDaysOnDutyAndDrivingRecordsCursor.getString(lastSevenDaysOnDutyAndDrivingRecordsCursor.getColumnIndex("shift_count"));
                        long timeDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                        totalDutyHoursForLastSevenDays += timeDiff;

                        totalDutyHoursForLastSevenDaysGlobal = (hoursAssigned * 60) - totalDutyHoursForLastSevenDays;
                        if (totalDutyHoursForLastSevenDaysGlobal < 0) {
                            totalDutyHoursForLastSevenDaysGlobal = 0;
                        }

                        if (totalDutyHoursForLastSevenDaysGlobal <= 0 && "Driving".equals(status)) {
                            hosErrorId = "2";
                            System.out.println("From DriverStatus Activity --> hosErrorId = " + hosErrorId);
                            UpdateErrorIfNotPresent("On Duty for more than " + hoursAssigned + " Hours", hosErrorId, Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                        }


                    }
                    lastSevenDaysOnDutyAndDrivingRecordsCursor.close();
                }
                cnt--;
            }

        }


    }

    private class UpdateTripLogAfterAfterEdit extends AsyncTask<String, Void, String> {
        OkHttpClient client = new OkHttpClient();
        String resp = "", msg = "";
        String new_trip_status, new_driver_status, start, end;
        Response response;


        public UpdateTripLogAfterAfterEdit(String new_trip_status, String new_driver_status, String start, String end) {
            this.new_trip_status = new_trip_status;
            this.new_driver_status = new_driver_status;
            this.start = start;
            this.end = end;
        }

        protected void onPreExecute() {
            // rotateLoading.start();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params) {
            String status = "1";
            if ("Off Duty".equals(new_driver_status)) {
                status = "1";
            } else if ("Sleep Berth".equals(new_driver_status)) {
                status = "4";
            } else if ("Driving".equals(new_driver_status)) {
                status = "2";
            } else if ("On Duty".equals(new_driver_status)) {
                status = "3";
            }
            RequestBody body = new FormBody.Builder()
                    .add("new_trip_status", new_trip_status)
                    .add("new_driver_status", status)
                    .add("start", start)
                    .add("end", end)
                    .build();
            Request request = new Request.Builder().url(params[0]).post(body).build();
            try {
                response = client.newCall(request).execute();
                if (!response.isSuccessful()) {
                    resp = response.body().string();
                    throw new IOException("Unexpected code" + response.toString());
                } else {
                    resp = response.body().string();
                }

                //return response.body().string();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(String getResponse) {
            JSONObject json = null;
            if (!"".equals(resp)) {
                try {
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success")) {
                        new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                                .content("Trip Log updated successfully")
                                .positiveText("OK")
                                .show();
                    } else if (msg.equals("fail")) {
                        new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                                .content("Trip Log couldn't update")
                                .positiveText("OK")
                                .show();
                    } else {
                        new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                                .content(msg)
                                .positiveText("OK")
                                .show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            //rotateLoading.stop();
        }
    }

    private class UploadErrorsIfPresent extends AsyncTask<String, Void, String> {
        OkHttpClient client = new OkHttpClient();
        String resp = "", msg = "";
        String startTimeOfTheFirstRecordOfDB = "";
        String endTimeOfTheLastRecordOfDB = "";
        Response response;


        public UploadErrorsIfPresent() {

        }

        protected void onPreExecute() {
            //rotateLoading.start();

            final Cursor startTimeCursor = dblogs.getTheVeryFirstRecordOfDatabase();
            if (startTimeCursor != null) {
                while (startTimeCursor.moveToNext()) {
                    startTimeOfTheFirstRecordOfDB = startTimeCursor.getString(startTimeCursor.getColumnIndex("start_date_time"));
                }
                startTimeCursor.close();
            }


            final Cursor endTimeCursor = dblogs.getRecordToUpdatePerMinute();
            if (endTimeCursor != null) {
                while (endTimeCursor.moveToNext()) {
                    endTimeOfTheLastRecordOfDB = endTimeCursor.getString(endTimeCursor.getColumnIndex("date_time"));
                }
                endTimeCursor.close();
            }

            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params) {
//            String status = "1";
//            if ("Off Duty".equals(new_hos_error))
//            {
//                status = "1";
//            }
//            else if ("Sleep Berth".equals(new_hos_error))
//            {
//                status = "4";
//            }
//            else if ("Driving".equals(new_hos_error))
//            {
//                status = "2";
//            }
//            else if ("On Duty".equals(new_hos_error))
//            {
//                status = "3";
//            }

            //172550
            //113050
            //hos_errors[]:{"time":"2017-02-25 14:45:00","error_id":2}
            //start:2017-02-25 00:00:00 start time of the very first record in the DB
            //end:2017-02-25 23:59:59 end time of the current record

            RequestBody body = new FormBody.Builder()
                    .add("hos_errors", errorsArray.toString())
                    .add("start", startTimeOfTheFirstRecordOfDB)
                    .add("end", endTimeOfTheLastRecordOfDB)
                    .build();
            Request request = new Request.Builder()
                    .url(params[0]).post(body).build();
            try {
                response = client.newCall(request).execute();
                if (!response.isSuccessful()) {
                    resp = response.body().string();
                    throw new IOException("Unexpected code" + response.toString());
                }
                resp = response.body().string();
                //return response.body().string();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(String getResponse) {
            JSONObject json = null;
            try {
                json = new JSONObject(resp);
                msg = json.getString("message");
                if (msg.equals("success")) {
                    new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                            .content("Error logs updated successfully")
                            .positiveText("OK")
                            .show();
                } else if (msg.equals("fail")) {
                    new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                            .content("Error Log couldn't be uploaded")
                            .positiveText("OK")
                            .show();
                } else {
                    new MaterialDialog.Builder(CheckForUnidentifiedLogsByAdmin.this)
                            .content(msg)
                            .positiveText("OK")
                            .show();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }

            // rotateLoading.stop();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        isInFront = true;
    }

    @Override
    public void onPause() {
        super.onPause();
        isInFront = false;
    }

    public void GetLastStatusFromDatabase(Context context) {
        DBLogs dblogs = new DBLogs(context);
        final Cursor cursor = dblogs.getRecordToUpdatePerMinute();
        if (cursor != null && cursor.moveToFirst()) {
            getLastStatus = cursor.getString(cursor.getColumnIndex("status"));
            //to be closed later
        }
        cursor.close();
        dblogs.close();
    }

    public long CalculateTimeDifference(String startDate, String startTime, String endDate, String endTime) {
        //int days, hours, min = 0, total_minutes = 0;
        long elapsedDays = 0, elapsedHours = 0, elapsedMinutes = 0, elapsedSeconds = 0;
        long total_minutes = 0;
        {
            String tmp;
            SimpleDateFormat sdf = new SimpleDateFormat("HH.mm dd-MM-yyyy");
            SimpleDateFormat sdfs = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date dt;
            try {
                dt = sdf.parse(startTime + " " + startDate);
                tmp = sdfs.format(dt);
                startingTime = sdfs.parse(tmp);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        {
            String tmp;
            SimpleDateFormat sdf = new SimpleDateFormat("HH.mm dd-MM-yyyy");
            SimpleDateFormat sdfs = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date dt;
            try {
                dt = sdf.parse(endTime + " " + endDate);
                tmp = sdfs.format(dt);
                endingTime = sdfs.parse(tmp);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date date1 = null;
            Date date2 = null;
            date1 = startingTime; //simpleDateFormat.parse(startingTime);
            date2 = endingTime; //simpleDateFormat.parse(endingTime);

            long difference = date2.getTime() - date1.getTime();
//                if(difference<0)
//                {
//                    Date dateMax = simpleDateFormat.parse("24:00");
//                    Date dateMin = simpleDateFormat.parse("00:00");
//                    difference=(dateMax.getTime() -date1.getTime() )+(date2.getTime()-dateMin.getTime());
//                }
//                days = (int) (difference / (1000*60*60*24));
//                hours = (int) ((difference - (1000*60*60*24*days)) / (1000*60*60));
//                min = (int) (difference - (1000*60*60*24*days) - (1000*60*60*hours)) / (1000*60);
//                Log.i("log_tag", "Days: "+days+" Hours: "+hours+", Mins: "+min);
//                //int minutesDiffrence = 60 - min;
//                total_minutes = (hours*60)+min;
//                System.out.println("total minutes --> "+total_minutes+" minutes");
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

                /*System.out.printf(
                        "%d days, %d hours, %d minutes, %d seconds%n",
                        elapsedDays, elapsedHours, elapsedMinutes, elapsedSeconds);*/

            total_minutes = (elapsedDays * 1440) + (elapsedHours * 60) + elapsedMinutes;
            //System.out.println("Total Minutes ----> "+total_minutes);
        }
        return total_minutes;
    }

    public void SleeperBerthExtension(long remainingDayShiftHours) {

        totalShiftTime = (int) ((shiftTimeRemaining / (1000 * 60)) % 60);
    }

    public boolean CheckForCurrentExemptionForCurrentShift(String current_shift_count, String exemptionName) {
        //RefreshTableIdInfo(); //10thJan
        //String currentShift = dblogs.GetMaxShiftCount();

        boolean exceptionStatus = false;

        //Cursor getExemptionStatusForCurrentShiftCursor = null;
        //RefreshTableIdInfo();
        if (dblogs.getProfilesCount() > 0) {
            Cursor getExemptionStatusForCurrentShiftCursor = dblogs.checkForExemptionForCurrentShift(current_shift_count, exemptionName);
            if (getExemptionStatusForCurrentShiftCursor != null && getExemptionStatusForCurrentShiftCursor.getCount() > 0) {
                getExemptionStatusForCurrentShiftCursor.close();
                exceptionStatus = true;
            } else {
                //getExemptionStatusForCurrentShiftCursor.close();
                exceptionStatus = false;
            }
        }

        return exceptionStatus;
    }

    public void RefreshTableIdInfo() {
        final Cursor cursor = dblogs.getRecordToUpdatePerMinute();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                tableId = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
                //getFormAndMannerTableLatestIndex
                //System.out.println("Table id ---> "+tableId + " Data --> "+cursor.getString(cursor.getColumnIndex("_id")));
            }
        }
    }

    public String GetNextRecordStatus(String endDateTimeForDB) {
        final Cursor nextRecordCursor = dblogs.getNextRecordStatusForEdit(endDateTimeForDB);
        String status = "";
        if (nextRecordCursor != null) {
            while (nextRecordCursor.moveToNext()) {
                status = nextRecordCursor.getString(nextRecordCursor.getColumnIndex("status"));

            }
            nextRecordCursor.close();
        }
        return status;
    }

    public void UpdateErrorIfNotPresent(String errorName, String errorId, int tableId, String endDateTimeForDB, String current_shift_count) {
        System.out.println("Error Name --> " + errorName);
        String errorTime = "";

        //-------------------%%%%%%%%%%%%%%%%%%-------------------
        if ("Failure to Take Required 30 Minute Break".equals(errorName)) {
            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null && previousRecordCursor.getCount() > 0) {
                while (previousRecordCursor.moveToNext()) {
                    String status = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Driving".equals(status)) {
                        OnDutyForMoreThan4HoursErrorCounter = 0;
                        OnDutyForMoreThan60HoursErrorCounter = 0;
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (failureToTake30MinuteErrorCounter == 0) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;

                            errorValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("error_hos"));
                            errorStartTime = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date_time"));
                            //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                            statusValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                            startDateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                            endDateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("end_date"));
                            String startTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));
                            endTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("end_time"));
                            shiftCountValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("shift_count"));
                            //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                            exemptionsValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("exemption_name"));
                            dateTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("date_time"));
                            startDateTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date_time"));
                            engineHoursValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("engine_hours"));
                            odoReading = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("odometer_reading"));
                            stateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("state"));
                            cityValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("city"));

                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:" + errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 8 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 8);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());


                            dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                    startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                    errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                    engineHoursValue, odoReading, stateValue, cityValue);

                            AddThirtyMinuteBreakToArrayIfNotPresent(startDateTimeValue, errorName, "4", tableId);
                        }
                        failureToTake30MinuteErrorCounter++;
                        previousRecordCursor.close();
                    } else {
                        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                        if (cursor != null) {
                            while (cursor.moveToNext()) {
                                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                                errorStartTime = cursor.getString(cursor.getColumnIndex("start_date_time"));
                                //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                                statusValue = cursor.getString(cursor.getColumnIndex("status"));
                                startDateValue = cursor.getString(cursor.getColumnIndex("start_date"));
                                endDateValue = cursor.getString(cursor.getColumnIndex("end_date"));
                                String startTimeValue = cursor.getString(cursor.getColumnIndex("start_time"));
                                endTimeValue = cursor.getString(cursor.getColumnIndex("end_time"));
                                shiftCountValue = cursor.getString(cursor.getColumnIndex("shift_count"));
                                //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                                exemptionsValue = cursor.getString(cursor.getColumnIndex("exemption_name"));
                                dateTimeValue = cursor.getString(cursor.getColumnIndex("date_time"));
                                startDateTimeValue = cursor.getString(cursor.getColumnIndex("start_date_time"));
                                engineHoursValue = cursor.getString(cursor.getColumnIndex("engine_hours"));
                                odoReading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                                stateValue = cursor.getString(cursor.getColumnIndex("state"));
                                cityValue = cursor.getString(cursor.getColumnIndex("city"));

                                Date errorStrtTime = new Date();
                                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                try {
                                    errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                                System.out.println("This is the Actual Date:" + errorStrtTime);
                                Calendar cal = new GregorianCalendar();
                                cal.setTime(errorStrtTime);

                                //Adding 8 Hours to your Date
                                cal.add(Calendar.HOUR_OF_DAY, 8);
                                dateTimeValue = simpleDateFormat.format(cal.getTime());
                                System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                                errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());


                                dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                        startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                        errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                        engineHoursValue, odoReading, stateValue, cityValue);

                                AddThirtyMinuteBreakToArrayIfNotPresent(startDateTimeValue, errorName, "4", tableId);
                            }
                        }
                        failureToTake30MinuteErrorCounter = 0;
                    }
                }
            } else {
                final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                        errorStartTime = cursor.getString(cursor.getColumnIndex("start_date_time"));
                        //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                        statusValue = cursor.getString(cursor.getColumnIndex("status"));
                        startDateValue = cursor.getString(cursor.getColumnIndex("start_date"));
                        endDateValue = cursor.getString(cursor.getColumnIndex("end_date"));
                        String startTimeValue = cursor.getString(cursor.getColumnIndex("start_time"));
                        endTimeValue = cursor.getString(cursor.getColumnIndex("end_time"));
                        shiftCountValue = cursor.getString(cursor.getColumnIndex("shift_count"));
                        //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                        exemptionsValue = cursor.getString(cursor.getColumnIndex("exemption_name"));
                        dateTimeValue = cursor.getString(cursor.getColumnIndex("date_time"));
                        startDateTimeValue = cursor.getString(cursor.getColumnIndex("start_date_time"));
                        engineHoursValue = cursor.getString(cursor.getColumnIndex("engine_hours"));
                        odoReading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                        stateValue = cursor.getString(cursor.getColumnIndex("state"));
                        cityValue = cursor.getString(cursor.getColumnIndex("city"));

                        Date errorStrtTime = new Date();
                        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        try {
                            errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                        System.out.println("This is the Actual Date:" + errorStrtTime);
                        Calendar cal = new GregorianCalendar();
                        cal.setTime(errorStrtTime);


                        //Adding 8 Hours to your Date
                        cal.add(Calendar.HOUR_OF_DAY, 8);
                        dateTimeValue = simpleDateFormat.format(cal.getTime());
                        System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                        errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());

                        dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                engineHoursValue, odoReading, stateValue, cityValue);

                        AddThirtyMinuteBreakToArrayIfNotPresent(startDateTimeValue, errorName, "4", tableId);
                    }
                }
                failureToTake30MinuteErrorCounter++;
            }
        }

        //---------------------------------%%%%%%%%%%%%%%%%%%%%%%%%%%%------------------------------
        if ("1".equals(errorId)) {
            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null && previousRecordCursor.getCount() > 0) {
                while (previousRecordCursor.moveToNext()) {
                    String status = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Driving".equals(status) || "On Duty".equals(status)) {
                        failureToTake30MinuteErrorCounter = 0;
                        OnDutyForMoreThan60HoursErrorCounter = 0;
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (OnDutyForMoreThan4HoursErrorCounter == 0) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;

                            errorValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("error_hos"));
                            errorStartTime = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date_time"));
                            //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                            statusValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                            startDateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                            endDateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("end_date"));
                            String startTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));
                            endTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("end_time"));
                            shiftCountValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("shift_count"));
                            //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                            exemptionsValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("exemption_name"));
                            dateTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("date_time"));
                            startDateTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date_time"));
                            engineHoursValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("engine_hours"));
                            odoReading = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("odometer_reading"));
                            stateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("state"));
                            cityValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("city"));

                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:" + errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 14 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 14);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());


                            dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                    startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                    errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                    engineHoursValue, odoReading, stateValue, cityValue);

                            if ("Passenger".equals(cargo_type)) {
                                AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "7", tableId);
                            } else {
                                AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "1", tableId);
                            }
                        }
                        OnDutyForMoreThan4HoursErrorCounter++;
                        previousRecordCursor.close();
                    } else {
                        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                        if (cursor != null) {
                            while (cursor.moveToNext()) {
                                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                                errorStartTime = cursor.getString(cursor.getColumnIndex("start_date_time"));
                                //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                                statusValue = cursor.getString(cursor.getColumnIndex("status"));
                                startDateValue = cursor.getString(cursor.getColumnIndex("start_date"));
                                endDateValue = cursor.getString(cursor.getColumnIndex("end_date"));
                                String startTimeValue = cursor.getString(cursor.getColumnIndex("start_time"));
                                endTimeValue = cursor.getString(cursor.getColumnIndex("end_time"));
                                shiftCountValue = cursor.getString(cursor.getColumnIndex("shift_count"));
                                //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                                exemptionsValue = cursor.getString(cursor.getColumnIndex("exemption_name"));
                                dateTimeValue = cursor.getString(cursor.getColumnIndex("date_time"));
                                startDateTimeValue = cursor.getString(cursor.getColumnIndex("start_date_time"));
                                engineHoursValue = cursor.getString(cursor.getColumnIndex("engine_hours"));
                                odoReading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                                stateValue = cursor.getString(cursor.getColumnIndex("state"));
                                cityValue = cursor.getString(cursor.getColumnIndex("city"));

                                Date errorStrtTime = new Date();
                                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                try {
                                    errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                                System.out.println("This is the Actual Date:" + errorStrtTime);
                                Calendar cal = new GregorianCalendar();
                                cal.setTime(errorStrtTime);

                                //Adding 8 Hours to your Date
                                cal.add(Calendar.HOUR_OF_DAY, 14);
                                dateTimeValue = simpleDateFormat.format(cal.getTime());
                                System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                                errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());


                                dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                        startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                        errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                        engineHoursValue, odoReading, stateValue, cityValue);

                                if ("Passenger".equals(cargo_type)) {
                                    AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "7", tableId);
                                } else {
                                    AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "1", tableId);
                                }
                            }
                        }
                        OnDutyForMoreThan4HoursErrorCounter = 0;
                    }
                }
            } else {
                final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                        errorStartTime = cursor.getString(cursor.getColumnIndex("start_date_time"));
                        //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                        statusValue = cursor.getString(cursor.getColumnIndex("status"));
                        startDateValue = cursor.getString(cursor.getColumnIndex("start_date"));
                        endDateValue = cursor.getString(cursor.getColumnIndex("end_date"));
                        String startTimeValue = cursor.getString(cursor.getColumnIndex("start_time"));
                        endTimeValue = cursor.getString(cursor.getColumnIndex("end_time"));
                        shiftCountValue = cursor.getString(cursor.getColumnIndex("shift_count"));
                        //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                        exemptionsValue = cursor.getString(cursor.getColumnIndex("exemption_name"));
                        dateTimeValue = cursor.getString(cursor.getColumnIndex("date_time"));
                        startDateTimeValue = cursor.getString(cursor.getColumnIndex("start_date_time"));
                        engineHoursValue = cursor.getString(cursor.getColumnIndex("engine_hours"));
                        odoReading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                        stateValue = cursor.getString(cursor.getColumnIndex("state"));
                        cityValue = cursor.getString(cursor.getColumnIndex("city"));

                        Date errorStrtTime = new Date();
                        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        try {
                            errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                        System.out.println("This is the Actual Date:" + errorStrtTime);
                        Calendar cal = new GregorianCalendar();
                        cal.setTime(errorStrtTime);

                        //Adding 8 Hours to your Date
                        cal.add(Calendar.HOUR_OF_DAY, 14);
                        dateTimeValue = simpleDateFormat.format(cal.getTime());
                        System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                        errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());

                        dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                engineHoursValue, odoReading, stateValue, cityValue);

                        if ("Passenger".equals(cargo_type)) {
                            AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "7", tableId);
                        } else {
                            AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "1", tableId);
                        }
                    }
                }
                OnDutyForMoreThan4HoursErrorCounter++;
            }
        }

        //-----------------------%%%%%%%%%%%%%%%----------------------------------

        if (errorId.contains("2")) {
            final Cursor previousRecordCursor = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null && previousRecordCursor.getCount() > 0) {
                while (previousRecordCursor.moveToNext()) {
                    String status = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Driving".equals(status) || "On Duty".equals(status)) {
                        failureToTake30MinuteErrorCounter = 0;
                        OnDutyForMoreThan4HoursErrorCounter = 0;

                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (OnDutyForMoreThan60HoursErrorCounter == 0) {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;

                            errorValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("error_hos"));
                            errorStartTime = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date_time"));
                            //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                            statusValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                            startDateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                            endDateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("end_date"));
                            String startTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));
                            endTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("end_time"));
                            shiftCountValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("shift_count"));
                            //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                            exemptionsValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("exemption_name"));
                            dateTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("date_time"));
                            startDateTimeValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date_time"));
                            engineHoursValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("engine_hours"));
                            odoReading = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("odometer_reading"));
                            stateValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("state"));
                            cityValue = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("city"));

                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:" + errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 14 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 14);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());


                            dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                    startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                    errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                    engineHoursValue, odoReading, stateValue, cityValue);

                            AddOnDutyForMoreThan60HoursErrorIfNotPresent(startDateTimeValue, errorName, "2", tableId);
                        }
                        OnDutyForMoreThan60HoursErrorCounter++;
                        previousRecordCursor.close();
                    } else {
                        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                        if (cursor != null) {
                            while (cursor.moveToNext()) {
                                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                                errorStartTime = cursor.getString(cursor.getColumnIndex("start_date_time"));
                                //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                                statusValue = cursor.getString(cursor.getColumnIndex("status"));
                                startDateValue = cursor.getString(cursor.getColumnIndex("start_date"));
                                endDateValue = cursor.getString(cursor.getColumnIndex("end_date"));
                                String startTimeValue = cursor.getString(cursor.getColumnIndex("start_time"));
                                endTimeValue = cursor.getString(cursor.getColumnIndex("end_time"));
                                shiftCountValue = cursor.getString(cursor.getColumnIndex("shift_count"));
                                //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                                exemptionsValue = cursor.getString(cursor.getColumnIndex("exemption_name"));
                                dateTimeValue = cursor.getString(cursor.getColumnIndex("date_time"));
                                startDateTimeValue = cursor.getString(cursor.getColumnIndex("start_date_time"));
                                engineHoursValue = cursor.getString(cursor.getColumnIndex("engine_hours"));
                                odoReading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                                stateValue = cursor.getString(cursor.getColumnIndex("state"));
                                cityValue = cursor.getString(cursor.getColumnIndex("city"));

                                Date errorStrtTime = new Date();
                                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                try {
                                    errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                                System.out.println("This is the Actual Date:" + errorStrtTime);
                                Calendar cal = new GregorianCalendar();
                                cal.setTime(errorStrtTime);

                                //Adding 8 Hours to your Date
                                cal.add(Calendar.HOUR_OF_DAY, 14);
                                dateTimeValue = simpleDateFormat.format(cal.getTime());
                                System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                                errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());


                                dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                        startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                        errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                        engineHoursValue, odoReading, stateValue, cityValue);

                                AddOnDutyForMoreThan60HoursErrorIfNotPresent(startDateTimeValue, errorName, "2", tableId);
                            }
                        }
                        OnDutyForMoreThan60HoursErrorCounter = 0;
                    }
                }
            } else {
                final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                        errorStartTime = cursor.getString(cursor.getColumnIndex("start_date_time"));
                        //idValue = cursor.getString(cursor.getColumnIndex("_id"));
                        statusValue = cursor.getString(cursor.getColumnIndex("status"));
                        startDateValue = cursor.getString(cursor.getColumnIndex("start_date"));
                        endDateValue = cursor.getString(cursor.getColumnIndex("end_date"));
                        String startTimeValue = cursor.getString(cursor.getColumnIndex("start_time"));
                        endTimeValue = cursor.getString(cursor.getColumnIndex("end_time"));
                        shiftCountValue = cursor.getString(cursor.getColumnIndex("shift_count"));
                        //errorHosValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                        exemptionsValue = cursor.getString(cursor.getColumnIndex("exemption_name"));
                        dateTimeValue = cursor.getString(cursor.getColumnIndex("date_time"));
                        startDateTimeValue = cursor.getString(cursor.getColumnIndex("start_date_time"));
                        engineHoursValue = cursor.getString(cursor.getColumnIndex("engine_hours"));
                        odoReading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                        stateValue = cursor.getString(cursor.getColumnIndex("state"));
                        cityValue = cursor.getString(cursor.getColumnIndex("city"));

                        Date errorStrtTime = new Date();
                        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        try {
                            errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                        System.out.println("This is the Actual Date:" + errorStrtTime);
                        Calendar cal = new GregorianCalendar();
                        cal.setTime(errorStrtTime);

                        //Adding 8 Hours to your Date
                        cal.add(Calendar.HOUR_OF_DAY, 14);
                        dateTimeValue = simpleDateFormat.format(cal.getTime());
                        System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                        errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());

                        dblogs.insertNewTmsActivityRecord(statusValue, startDateValue,
                                startTimeValue, endDateValue, endTimeValue, "" + shiftCountValue,
                                errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                engineHoursValue, odoReading, stateValue, cityValue);

                        AddOnDutyForMoreThan60HoursErrorIfNotPresent(startDateTimeValue, errorName, "2", tableId);
                    }
                }
                OnDutyForMoreThan60HoursErrorCounter++;
            }
        }

        //--------------------------------------------%%%%%%%%%%%%%%%%%%%%%%%%%%----------------------------------------

        if (errorId.contains("5") || errorId.contains("6")) {
            final Cursor allRecordsByIdForEditLogsCursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
            if (allRecordsByIdForEditLogsCursor != null) {
                while (allRecordsByIdForEditLogsCursor.moveToNext()) {
                    errorValue = allRecordsByIdForEditLogsCursor.getString(allRecordsByIdForEditLogsCursor.getColumnIndex("error_hos"));
                }
                allRecordsByIdForEditLogsCursor.close();
            }

            final Cursor cursor = dblogs.getTheFirstDrivingRecordOfTheCurrentShift(Integer.valueOf(current_shift_count));
            if (cursor != null && cursor.getCount() > 0) {
                while (cursor.moveToNext()) {
                    String startDateTimeValue = cursor.getString(cursor.getColumnIndex("start_date_time"));

                    boolean a = Arrays.asList(errorValuearr).contains(errorName);
                    if (!a) {
                        error = error + errorName + ",";
                        errorValuearr = error.split(",");
                        //System.out.println("Arrays to String --> "+Arrays.toString(errorValuearr));

                        Date errorStrtTime = new Date();
                        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        try {
                            errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }

                        System.out.println("This is the Actual Date:" + errorStrtTime);
                        Calendar cal = new GregorianCalendar();
                        cal.setTime(errorStrtTime);

                        //Adding 11 Hours to your Date
                        cal.add(Calendar.HOUR_OF_DAY, 11);
                        dateTimeValue = simpleDateFormat.format(cal.getTime());
                        errorTime = simpleDateFormat.format(cal.getTime());
                        System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                        errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());

                        JSONObject errorsObj = new JSONObject();
                        try {
                            errorsObj.put("time", simpleDateFormat.format(cal.getTime()));
                            errorsObj.put("error_id", "5");
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        errorsArray.put(errorsObj);
                        System.out.println("the JSON ARRAY is" + errorsArray);


                        if ("".equals(errorValue)) {
                            dblogs.updateErrorStatus(tableId, errorName);
                        } else {
                            System.out.println(errorValue + ", Weekly Hours have Completed");
                            dblogs.updateErrorStatus(tableId, errorValue + "," + errorName);
                            //dblogs.updateErrorStatusCopy(tableId, errorValue + "," + errorName);
                        }
                    }
                }
                cursor.close();
            }
        }

        //--------------------------------------------%%%%%%%%%%%%%%%%%%%%%%%%%%-----------------------------------------


//        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
//        if (cursor != null)
//        {
//            while (cursor.moveToNext())
//            {
//                boolean a = Arrays.asList(errorValuearr).contains(errorName);
//                if (!a)
//                {
//                    error = error+errorName+",";
//                    errorValuearr = error.split(",");
//                    System.out.println("Arrays to String --> "+Arrays.toString(errorValuearr));
//
//                    if ("".equals(errorValue))
//                    {
//                        dblogs.updateErrorStatus(tableId, errorName);
//                        //dblogs.updateErrorStatusCopy(tableId, errorName);
//                    }
//                    else
//                    {
//                        System.out.println(errorValue + ", Weekly Hours have Completed");
//                        dblogs.updateErrorStatus(tableId, errorValue + "," + errorName);
//                        //dblogs.updateErrorStatusCopy(tableId, errorValue + "," + errorName);
//                    }
//                }
//
//                System.out.println("error exists " + a);
//
//            }
//            cursor.close();
//        }
    }

    public void AddThirtyMinuteBreakToArrayIfNotPresent(String startDateTimeValue, String errorName, String errorId, int tableId) {
        String errorTime = "";
        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                boolean a = Arrays.asList(errorValuearr).contains(errorName);
                if (!a) {
                    error = error + errorName + ",";
                    errorValuearr = error.split(",");
                    System.out.println("Arrays to String --> " + Arrays.toString(errorValuearr));

                    //if ("".equals(errorValue))
                    {
                        if (errorId.contains("4")) {
                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:" + errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 8 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 8);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());

                            JSONObject errorsObj = new JSONObject();
                            try {
                                errorsObj.put("time", simpleDateFormat.format(cal.getTime()));
                                errorsObj.put("error_id", "4");
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            errorsArray.put(errorsObj);
                            System.out.println("the JSON ARRAY is" + errorsArray);

                        }
                        //dblogs.updateErrorStatus(tableId, errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorName);
                    }
                    if ("".equals(errorValue)) {
                        dblogs.updateErrorStatus(tableId, errorName);
                    } else {
                        System.out.println(errorValue + ", Weekly Hours have Completed");
                        dblogs.updateErrorStatus(tableId, errorValue + "," + errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorValue + "," + errorName);
                    }
                }
            }
            cursor.close();
        }
    }

    public void AddOnDutyForMoreThan14HoursErrorIfNotPresent(String startDateTimeValue, String errorName, String errorId, int tableId) {
        String errorTime = "";
        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                boolean a = Arrays.asList(errorValuearr).contains(errorName);
                if (!a) {
                    error = error + errorName + ",";
                    errorValuearr = error.split(",");
                    System.out.println("Arrays to String --> " + Arrays.toString(errorValuearr));

                    //if ("".equals(errorValue))
                    {
                        if (errorId.contains("1") || errorId.contains("7")) {
                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:" + errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 8 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 14);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());

                            JSONObject errorsObj = new JSONObject();
                            try {
                                errorsObj.put("time", simpleDateFormat.format(cal.getTime()));
                                if ("Passenger".equals(cargo_type)) {
                                    errorsObj.put("error_id", "7");
                                } else {
                                    errorsObj.put("error_id", "1");
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            errorsArray.put(errorsObj);
                            System.out.println("the JSON ARRAY is" + errorsArray);

                        }
                        //dblogs.updateErrorStatus(tableId, errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorName);
                    }
                    if ("".equals(errorValue)) {
                        dblogs.updateErrorStatus(tableId, errorName);
                    } else {
                        System.out.println(errorValue + ", Weekly Hours have Completed");
                        dblogs.updateErrorStatus(tableId, errorValue + "," + errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorValue + "," + errorName);
                    }
                }
            }
            cursor.close();
        }
    }

    public void AddOnDutyForMoreThan60HoursErrorIfNotPresent(String startDateTimeValue, String errorName, String errorId, int tableId) {
        String errorTime = "";
        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                boolean a = Arrays.asList(errorValuearr).contains(errorName);
                if (!a) {
                    error = error + errorName + ",";
                    errorValuearr = error.split(",");
                    System.out.println("Arrays to String --> " + Arrays.toString(errorValuearr));

                    //if ("".equals(errorValue))
                    {
                        if (errorId.contains("2")) {
                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:" + errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 8 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 14);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:" + simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName + " " + simpleDateFormat.format(cal.getTime());

                            JSONObject errorsObj = new JSONObject();
                            try {
                                errorsObj.put("time", simpleDateFormat.format(cal.getTime()));
                                errorsObj.put("error_id", "2");
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            errorsArray.put(errorsObj);
                            System.out.println("the JSON ARRAY is" + errorsArray);

                        }
                        //dblogs.updateErrorStatus(tableId, errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorName);
                    }
                    if ("".equals(errorValue)) {
                        dblogs.updateErrorStatus(tableId, errorName);
                    } else {
                        System.out.println(errorValue + ", Weekly Hours have Completed");
                        dblogs.updateErrorStatus(tableId, errorValue + "," + errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorValue + "," + errorName);
                    }
                }
            }
            cursor.close();
        }
    }

    public void uploadErrorsIfAny() {
        //dialog.setMessage("Updating data onto servers...");
        resp = "";
        msg = "";
        String startTimeOfTheFirstRecordOfDB = "";
        String endTimeOfTheLastRecordOfDB = "";
        OkHttpClient client = new OkHttpClient()
                .newBuilder()
                .writeTimeout(80, TimeUnit.SECONDS)
                .readTimeout(80, TimeUnit.SECONDS)
                .build();

        final Cursor startTimeCursor = dblogs.getTheVeryFirstRecordOfDatabase();
        if (startTimeCursor != null) {
            while (startTimeCursor.moveToNext()) {
                startTimeOfTheFirstRecordOfDB = startTimeCursor.getString(startTimeCursor.getColumnIndex("start_date_time"));
            }
            startTimeCursor.close();
        }


        final Cursor endTimeCursor = dblogs.getRecordToUpdatePerMinute();
        if (endTimeCursor != null) {
            while (endTimeCursor.moveToNext()) {
                endTimeOfTheLastRecordOfDB = endTimeCursor.getString(endTimeCursor.getColumnIndex("date_time"));
            }
            endTimeCursor.close();
        }
        String uploadErrorAPI = UploadErrorsIfPresentAPI + SaveSharedPreference.getToken(CheckForUnidentifiedLogsByAdmin.this);
        RequestBody body = new FormBody.Builder()
                .add("hos_errors", errorsArray.toString())
                .add("start", startTimeOfTheFirstRecordOfDB)
                .add("end", endTimeOfTheLastRecordOfDB)
                .build();
        Request request = new Request.Builder().url(uploadErrorAPI).post(body).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                        dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Please check your internet connection and try again");
                    }
                });

            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                JSONObject json = null;
                try {
                    resp = response.body().string();
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success")) {
                        CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Error logs updated successfully");
                            }
                        });
                        //ViewDialog dialog = new ViewDialog();
                        //dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Error logs updated successfully");
                    } else if (msg.equals("fail")) {
                        CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Error Log couldn't be uploaded");
                            }
                        });
                        //ViewDialog dialog = new ViewDialog();
                        //dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, "Error Log couldn't be uploaded");
                    } else {
                        CheckForUnidentifiedLogsByAdmin.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                dialog.showDialog(CheckForUnidentifiedLogsByAdmin.this, msg);
                            }
                        });

                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

    }

    public void CallErrorUploadingAPI() {
        uploadErrorsIfAny();
//        CheckForUnidentifiedLogsByAdmin.UploadErrorsIfPresent ifPresent = new CheckForUnidentifiedLogsByAdmin.UploadErrorsIfPresent();
//        try
//        {
//            result = ifPresent.execute(CallErrorUploadingAPI+SaveSharedPreference.getToken(CheckForUnidentifiedLogsByAdmin.this)).get();
//        }
//        catch (ExecutionException e)
//        {
//            e.printStackTrace();
//        }
//        catch (InterruptedException e)
//        {
//            e.printStackTrace();
//        }
    }

    public String GetCurrentDateForDB() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        //dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        return dateFormat.format(calendar.getTime());
    }

    public String GetCurrentTimeStringFormatForDB() {
        Calendar c = Calendar.getInstance();
        SimpleDateFormat df = new SimpleDateFormat("HH:mm");
        //df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        return df.format(c.getTime());
    }

    public class ViewDialogEditLogs {
        public void showDialog(Activity activity, String msg) {
            if (isInFront) {
                final Dialog dialog = new Dialog(activity);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setCancelable(false);
                dialog.setContentView(R.layout.dialogue_design);

                TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
                text.setText(msg);

                Button dialogButton = (Button) dialog.findViewById(R.id.btn_dialog);
                dialogButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                        //mContext.recreate();
                    }
                });
                dialog.show();
            }
        }
    }

    public static String CalculateTimeDurationForlistToShow(String startlogTime, String endLogTime) {
        //String startDate, String startTime, String endDate, String endTime
        //int days, hours, min = 0, total_minutes = 0;
        long elapsedDays = 0, elapsedHours = 0, elapsedMinutes = 0, elapsedSeconds = 0;
        long total_minutes = 0;
        long difference = 0;
        String inputPatternNew = "yyyy-MM-dd HH:mm:ss";
        SimpleDateFormat sdf = new SimpleDateFormat(inputPatternNew);
        Date dt;
        try {
            Date fromDate = sdf.parse(startlogTime);
            Date toDate = sdf.parse(endLogTime);
            difference = toDate.getTime() - fromDate.getTime();

        } catch (ParseException e) {
            e.printStackTrace();
        }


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

        total_minutes = (elapsedDays * 1440) + (elapsedHours * 60) + elapsedMinutes;
        //System.out.println("Total Minutes ----> "+total_minutes);
        String timestr = elapsedHours + " Hr " + elapsedMinutes + " min " + elapsedSeconds + " sec";
        return timestr;
    }

}
