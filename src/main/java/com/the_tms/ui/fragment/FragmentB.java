package com.the_tms.ui.fragment;


import android.database.Cursor;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.the_tms.models.Unlogs.AssignedUnLogsModel;
import com.the_tms.models.Unlogs.UnLogsList;
import com.the_tms.ui.activity.CheckForUnidentifiedLogsByAdmin;
import com.the_tms.ui.adapter.UnidentifiedAssignedLogsAdapter;
import com.the_tms.ui.adapter.UnidentifiedLogsByAdminInterface;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.the_tms.utils.TMSConstant;
import com.tms.R;

import org.json.JSONArray;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.TimeZone;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import static com.the_tms.ui.base.BaseActivity.driverTimeZone;

public class FragmentB extends Fragment implements UnidentifiedLogsByAdminInterface {


    private static final String TAG = "FragmentB";
    ArrayList<AssignedUnLogsModel> list= new ArrayList<>();
    String datalist;
    Gson gson =new Gson();
   public static ListView lView2;
    DBLogs dblogs;
    String startTimeData = "", endTimeData = "", startTimeTmp = "", endTimeTmp = "", date = "", startTimeString, endTimeString,
            id = "", currentStatusFromLogs = "";
    String strName = "";
    JSONArray errorsArray;
    String apilist;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment, container, false);
        lView2 = (ListView) rootView.findViewById(R.id.fragmentUNlistview);
        setmyadapters();
        dblogs = new DBLogs(getActivity());

Log.e("tag","fragment 2 apilist="+apilist);

        return rootView;
    }



    @Override
    public void onDestroyView() {
        super.onDestroyView();

    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        }
    public String getConvertedDateTimeAccToDriversTimezone(String dateInString)
    {
        System.out.println("dateInString==="+dateInString);
        String myDriverTime="";
        try {
            TimeZone tz = TimeZone.getTimeZone(driverTimeZone);
            SimpleDateFormat sourceFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            sourceFormat.setTimeZone(tz);
            Date parsed = sourceFormat.parse(dateInString); // => Date is in UTC now

            SimpleDateFormat destFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            destFormat.setTimeZone(tz);

            myDriverTime = destFormat.format(parsed);
            System.out.println("result="+myDriverTime);
            System.out.println("driverTimeZone="+driverTimeZone);
        }catch(Exception e) {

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


    @Override
    public void getAssignedUnLogsModel(AssignedUnLogsModel dm) {
        Log.e("dilog","edit un  in fragment 1 = " + dm.toString() );
        //  unidentifiedogInterfaceObj.getAssignedUnLogsModel(dm);

        strName="Driving";


        String stTemp[]=dm.getStartTime().split(Pattern.quote(" "));
        String  etTemp[]=dm.getEndTime().split(Pattern.quote(" "));;
        String sttime[]=stTemp[1].split(Pattern.quote(":"));
        String ettime[]=etTemp[1].split(Pattern.quote(":"));
        String st=sttime[0]+"."+sttime[1];
        String et=ettime[0]+"."+ettime[1];

        errorsArray = new JSONArray();

        if (startTimeData.equals("") && endTimeData.equals("")) {
            startTimeTmp = st.trim();
            endTimeTmp = et.trim();
            startTimeData=((CheckForUnidentifiedLogsByAdmin)getActivity()).RemoveSecondFromTime(dm.getStartTime());
            endTimeData=((CheckForUnidentifiedLogsByAdmin)getActivity()).RemoveSecondFromTime(dm.getEndTime());

        }

        Cursor cursor = dblogs.getRecordsFromRangeOfDateForUnindentifiedRecord(startTimeData, endTimeData);

        String[] statusArray = new String[cursor.getCount()];
        String[] startTimeArray = new String[cursor.getCount()];
        String[] endTimeArray = new String[cursor.getCount()];
        String[] recordid = new String[cursor.getCount()];
        String[] startdatetimearray = new String[cursor.getCount()];
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                id = cursor.getString(cursor.getColumnIndex("_id"));
                //edittedLogsShiftCount = Integer.valueOf(cursor.getString(cursor.getColumnIndex("shift_count")));
                //editedLogsWeekCount = Integer.valueOf(cursor.getString(cursor.getColumnIndex("week_count")));
                String status = cursor.getString(cursor.getColumnIndex("status"));
                String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                String endTime = cursor.getString(cursor.getColumnIndex("end_time"));
                String startdatetime = cursor.getString(cursor.getColumnIndex("start_date_time"));

                statusArray[cursor.getPosition()] = status;
                startTimeArray[cursor.getPosition()] = startTime;
                endTimeArray[cursor.getPosition()] = endTime;
                recordid[cursor.getPosition()] = id;
                startdatetimearray[cursor.getPosition()] = startdatetime;
            }
        }
        cursor.close();

        System.out.println("AA String Array ---> " + Arrays.toString(statusArray));
        System.out.println("AA startDateArray ---> " + Arrays.toString(startTimeArray));
        System.out.println("AA endDateArray ---> " + Arrays.toString(endTimeArray));

        if (statusArray.length > 1)
        {
            //  Toast.makeText(getActivity(), "You Can only modify a single status or a straight line", Toast.LENGTH_SHORT).show();
            if(startTimeArray[0].equals(startTimeTmp) && endTimeArray[endTimeArray.length-1].equals(endTimeTmp))
            {
                // when start and end time are same
                for (int i = 0; i < statusArray.length ; i++) {
                    dblogs.updateStatusOnly(Integer.valueOf(recordid[i]), strName,"","");
                }
            }
            else {

                dblogs.cleanErrorAndExemptionsColumn();
                dblogs.cleanErrorAndExemptionsColumnInActivityTable();
                dblogs.cleanErrorAndExemptionsColumnInEditActivityTable();
                // for first record check same or split
                if (startTimeArray[0].equals(startTimeTmp)) { // if start time remains same
                    System.out.println("End Time Only Changed");
                    dblogs.updateStatusOnly(Integer.valueOf(recordid[0]), strName,"","");

                }else{
                    dblogs.splitEndRecord(startdatetimearray[0],startTimeData,startTimeTmp, endTimeArray[0], strName,"","");
                }
                // change status of all records in between start and end of array
                for (int i = 1; i <= statusArray.length - 2; i++) {
                    System.out.println("recordid[i]"+recordid[i]);
                    dblogs.updateStatusOnly(Integer.valueOf(recordid[i]), strName,"","");
                }
                // for end record check same or split
                if (endTimeArray[endTimeArray.length - 1].equals(endTimeTmp)) { // if end time remains same
                    System.out.println("Start Time Only Changed");
                    dblogs.updateStatusOnly(Integer.valueOf(recordid[recordid.length-1]), strName,"","");

                }else {
                    dblogs.splitStartRecord(dm.getEndTime(), endTimeData, startTimeArray[startTimeArray.length - 1], endTimeTmp, strName,"","");
                }
            }
            ((CheckForUnidentifiedLogsByAdmin)getActivity()).GetDataAfterEditLogs();
            ((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCalltoApproveUnindetifedStatus(dm.getTripId());
        }

//            else if (statusArray[0].equals("Driving")) // Uncomment
//                {
//                    Toast.makeText(CheckForUnidentifiedLogsByAdmin.this, "Driving Cannot be edited", Toast.LENGTH_SHORT).show();
//                }

        else if (statusArray.length == 1) {
            dblogs.cleanErrorAndExemptionsColumn();
            dblogs.cleanErrorAndExemptionsColumnInActivityTable();
            dblogs.cleanErrorAndExemptionsColumnInEditActivityTable();

            if (startTimeArray[0].equals(startTimeTmp) && endTimeArray[0].equals(endTimeTmp)) {
                System.out.println("Start and End Time are Same");
                dblogs.updateStatusOnly(Integer.valueOf(id), strName,"","");
                ((CheckForUnidentifiedLogsByAdmin)getActivity()).GetDataAfterEditLogs();
                ((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCalltoApproveUnindetifedStatus(dm.getTripId());
                //((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCallToUploadRecord("8", strName, startTimeData, endTimeData);


            } else if (startTimeArray[0].equals(startTimeTmp)) { // if start time remains same
                System.out.println("End Time Only Changed");
                dblogs.splitStartRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName,"","");
                ((CheckForUnidentifiedLogsByAdmin)getActivity()).GetDataAfterEditLogs();
                ((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCalltoApproveUnindetifedStatus(dm.getTripId());
                //  ((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCallToUploadRecord("8", strName, startTimeData, endTimeData);


            } else if (endTimeArray[0].equals(endTimeTmp)) { // if end time remains same
                System.out.println("Start Time Only Changed");
                dblogs.splitEndRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName,"","");
                ((CheckForUnidentifiedLogsByAdmin)getActivity()).GetDataAfterEditLogs();
                ((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCalltoApproveUnindetifedStatus(dm.getTripId());
                //old api call   // ((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCallToUploadRecord("8", strName, startTimeData, endTimeData);


            } else {
                System.out.println("split condition");
                dblogs.splitMiddleRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName,"","");
                ((CheckForUnidentifiedLogsByAdmin)getActivity()).GetDataAfterEditLogs();
                ((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCalltoApproveUnindetifedStatus(dm.getTripId());
                // ((CheckForUnidentifiedLogsByAdmin)getActivity()).networkCallToUploadRecord("8", strName, startTimeData, endTimeData);

            }
        }



    }


    public void setmyadapters(){
        OkHttpClient client = new OkHttpClient();
        String getUlogs = TMSConstant.UnidentifiedLogsAssignedByAdmin;
        Request unlogsAssignedrequest;

        unlogsAssignedrequest = new Request.Builder().url(getUlogs + SaveSharedPreference.getToken(getActivity())).get().build();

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
                    System.out.println("bh=response.body()   respString==" + respString);
                    if(respString!=null) {
                        try {
                            //  json11 = new JSONObject(respString);
                            apilist=respString;
                            if(apilist!=null) {
                                Log.e("tag","fragment 2 inside apilist="+apilist);


                                try {
                                    UnLogsList unlist2;
                                    //  json11 = new JSONObject(respString);
                                    Type type = new TypeToken<UnLogsList>() {
                                    }.getType();
                                    unlist2 = gson.fromJson(apilist, type);
                                    if (unlist2.getUnidentifiedLists().size() <= 0) {
                                        System.out.println("bh== this list is empty==" + list.toString());
                                    } else {
                                        // ArrayList<AssignedUnLogsModel> aslist=new ArrayList<AssignedUnLogsModel>();


                                        //  ArrayList<AssignedUnLogsModel> aslist=new ArrayList<AssignedUnLogsModel>();
                                        for (int i = 0; i < unlist2.getUnidentifiedLists().size(); i++) {
                                            AssignedUnLogsModel asl = new AssignedUnLogsModel();
                                            asl.setRecord_id(unlist2.getUnidentifiedLists().get(i).getRecord_id());
                                            asl.setDriverId(unlist2.getUnidentifiedLists().get(i).getDriverId());
                                            asl.setDriverName(unlist2.getUnidentifiedLists().get(i).getDriverName());
                                            asl.setEndCity(unlist2.getUnidentifiedLists().get(i).getEndCity());
                                            asl.setEndOdometer(unlist2.getUnidentifiedLists().get(i).getEndOdometer());
                                            //   asl.setEndTime(unlist2.getUnidentifiedLists().get(i).getEndTime());
                                            //  asl.setStartTime(unlist2.getUnidentifiedLists().get(i).getStartTime());
                                            String starttime = getConvertedDateTimeAccToDriversTimezone(unlist2.getUnidentifiedLists().get(i).getStartTime());
                                            String endTime = getConvertedDateTimeAccToDriversTimezone(unlist2.getUnidentifiedLists().get(i).getEndTime());
                                            System.out.println("starttime===" + starttime);
                                            System.out.println("endTime===" + endTime);
                                            System.out.println("============================");
                                            asl.setEndTime("" + endTime);
                                            asl.setStartTime("" + starttime);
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

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                if (!list.isEmpty()) {

                                   getActivity().runOnUiThread(new Runnable() {

                                        @Override
                                        public void run() {
                                            lView2.setVisibility(View.VISIBLE);
                                            //instantiate custom adapter
                                            UnidentifiedAssignedLogsAdapter adapter = new UnidentifiedAssignedLogsAdapter(list, getActivity());
                                            //handle listview and assign adapter
                                            adapter.setUnInterface(FragmentB.this);
                                            lView2.setAdapter(adapter);
                                            adapter.notifyDataSetChanged();
                                            // Stuff that updates the UI

                                        }
                                    });



                                }

                            }else{
                                getActivity().runOnUiThread(new Runnable() {

                                    @Override
                                    public void run() {
                                        lView2.setVisibility(View.VISIBLE);
                                        //instantiate custom adapter
                                        UnidentifiedAssignedLogsAdapter adapter = new UnidentifiedAssignedLogsAdapter(list, getActivity());
                                        //handle listview and assign adapter
                                        adapter.setUnInterface(FragmentB.this);
                                        lView2.setAdapter(adapter);
                                        adapter.notifyDataSetChanged();
                                        // Stuff that updates the UI

                                    }
                                });
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }else {
                        System.out.println("bh= resp failed  ==" + respString);
                    }
                }


            }
        });
    }



}