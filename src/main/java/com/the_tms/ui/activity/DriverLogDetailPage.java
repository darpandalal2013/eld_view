package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.kyanogen.signatureview.SignatureView;
import com.the_tms.models.CSVdbModel.CSVFormAndMannerDBmodel;
import com.the_tms.models.CSVdbModel.CSVdbModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDataModel;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.tms.R;
import com.the_tms.models.Model;
import com.the_tms.ui.adapter.DriverLogDetailPageAdapter;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.utils.SaveSharedPreference;
import com.victor.loading.rotate.RotateLoading;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * Created by Amlan on 3/7/2017.
 */

public class DriverLogDetailPage extends BaseActivity implements BaseView,View.OnClickListener, OnChartValueSelectedListener
{
    ListView logsListView;
    RotateLoading loading;
    ArrayList<Model> listViewModels = new ArrayList<Model>();
    CustomTextView editButton, formAndMannerBtn, hosErrorBtn, signatureBtn,  txtDisplayError, dvirBtn;
    public static CustomTextView documentsBtn;
    String dateSelected;
    Drawable warningIcon;
    private Menu menu;
    int counter = 0;
    LineDataSet[] sets;
    ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();

    public static LineChart mChart;
    String[] statusTablet = new String[] {"On Duty", "Driving", "Sleeper", "Off Duty", ""};
    String[] statusPhone = new String[] {"ON", "D", "SB", "OFF", ""};
    String[] time = new String[] {"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "N", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
    IAxisValueFormatter formatter;
    IAxisValueFormatter yAxisFormatter;
    ArrayList<Entry> values = new ArrayList<Entry>();
    ArrayList<Entry> valuesAgEx = new ArrayList<Entry>();

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.driver_log_detail_page, null);
        addLayoutToContainer(v);
        dateSelected = getIntent().getStringExtra("date");
        initView(v);
        RetrieveAllStatusesForGraph(DriverLogDetailPage.this, dateSelected);
        logsListView.setAdapter(new DriverLogDetailPageAdapter(DriverLogDetailPage.this, R.mipmap.ic_launcher ,listViewModels));


    }


    @Override
    public String getActionTitle()
    {
        return "Logs Detail Page";
    }

    @Override
    public boolean isDisplayHomeAsUpEnabled() {
        return true;
    }

    @Override
    public boolean hasDrawer() {
        return true;
    }

    @Override
    public void initView(View view)
    {
        warningIcon = getResources().getDrawable(R.drawable.warning_icon);
        txtDisplayError = (CustomTextView)view.findViewById(R.id.txtDisplayError);
        txtDisplayError.setText(dateSelected);
        logsListView = (ListView)view.findViewById(R.id.logsListView);
        loading = (RotateLoading)view.findViewById(R.id.rotateLoading);
        editButton = (CustomTextView)view.findViewById(R.id.editButton);
        editButton.setOnClickListener(this);
        formAndMannerBtn = (CustomTextView)view.findViewById(R.id.formAndMannerBtn);
        formAndMannerBtn.setOnClickListener(this);
        hosErrorBtn = (CustomTextView)view.findViewById(R.id.hosErrorBtn);
        hosErrorBtn.setOnClickListener(this);
        dvirBtn = (CustomTextView)view.findViewById(R.id.dvirBtnTv);
        dvirBtn.setOnClickListener(this);
        signatureBtn = (CustomTextView)view.findViewById(R.id.signatureBtn);
        signatureBtn.setOnClickListener(this);
        documentsBtn = (CustomTextView)view.findViewById(R.id.documentsBtn);
        documentsBtn.setOnClickListener(this);

        mChart = (LineChart) findViewById(R.id.chart1);
        //mChart.setOnChartValueSelectedListener(this);
        //mChart.setDrawGridBackground(false);
        mChart.getDescription().setEnabled(false);
        mChart.setHighlightPerDragEnabled(false);
        mChart.setHighlightPerTapEnabled(false);
        mChart.setTouchEnabled(false);
        mChart.setDragEnabled(false);
        mChart.getAxisLeft().setDrawGridLines(false);
        mChart.getXAxis().setDrawGridLines(false);
        //mChart.setScaleEnabled(true);
        mChart.setPinchZoom(false);
        mChart.setDoubleTapToZoomEnabled(false);
        //mChart.zoomIn();

        formatter = new IAxisValueFormatter()
        {
            @Override
            public String getFormattedValue(float value, AxisBase axis)
            {
                boolean isTablet = getResources().getBoolean(R.bool.isTablet);
                if (isTablet)
                {
                    return statusTablet[(int)value];
                }
                else
                {
                    return statusPhone[(int) value];
                }
                //return status[(int) value];
            }
        };

        /*yAxisFormatter = new IAxisValueFormatter()
        {
            @Override
            public String getFormattedValue(float value, AxisBase axis)
            {
                return time[(int) value];
            }
        };*/



        YAxis yAxis = mChart.getAxisLeft();
        yAxis.setAxisMaximum(4);
        yAxis.setLabelCount(4);
        yAxis.setAxisMinimum(0f);
        //yAxis.enableGridDashedLine(10f, 10f, 2f);
        yAxis.setValueFormatter(formatter);

        XAxis xAxis = mChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f); // only intervals of 1 day
        xAxis.setLabelCount(24);
        xAxis.setAxisMinimum(0f);
        xAxis.setAxisMaximum(1440);
        xAxis.enableGridDashedLine(10f, 10f, 2f);
        xAxis.setValueFormatter(new MyFormatter());

        mChart.getAxisRight().setEnabled(false);
        //chart.getAxisLeft().setEnabled(false);


        if (mChart.getData() != null && mChart.getData().getDataSetCount() > 0)
        {
            mChart.getData().notifyDataChanged();
            mChart.notifyDataSetChanged();
        }
        else
        {
            // add an empty data object
            mChart.setData(new LineData());
            mChart.invalidate();
        }

        if (!BluetoothDeviceListActivity.bluetoothConnected)
        {
            lowerBanner.setVisibility(View.VISIBLE);
        }
        else
        {
            lowerBanner.setVisibility(View.GONE);
        }
    }

    public class MyFormatter implements IAxisValueFormatter
    {
        @Override
        public String getFormattedValue(float value, AxisBase axis)
        {
            return "";
        }
    }

    @Override
    public <T> void setDataOnView(T data) {

    }

    @Override
    public void onClick(View view)
    {
        if (view == editButton)
        {
            //if (dateSelected.equals(GetCurrentDate()))
            {
                //Toast.makeText(this, "You cannot edit today's logs", Toast.LENGTH_SHORT).show();
            }
            //else
            {
                Intent intent = new Intent(DriverLogDetailPage.this, EditStatusActivity.class).putExtra("dateSelected",dateSelected);
                startActivity(intent);
            }

        }
        if (view == formAndMannerBtn)
        {
            Intent intent = new Intent(DriverLogDetailPage.this, FormAndMannerActivity.class).putExtra("dateSelected", dateSelected);
            startActivity(intent);
        }
        if (view == hosErrorBtn)
        {
            Intent intent = new Intent(DriverLogDetailPage.this, HosErrorActivity.class).putExtra("dateSelected",dateSelected);
            startActivity(intent);
        }
        if (view == signatureBtn)
        {
            SignatureDialog dialog = new SignatureDialog();
            dialog.showDialog(this);
        }
        if (view == documentsBtn)
        {
            Intent intent = new Intent(DriverLogDetailPage.this, com.the_tms.camera.DocumentsActivityNew.class).putExtra("dateSelected",dateSelected);
            startActivity(intent);
        }
        if (view == dvirBtn)
        {
            Intent i = new Intent(this, ViewActivity.class);
            String dbFormatedDate = CovertAppDateToDbFormattedDate(dateSelected);
            i.putExtra("currentDate",dbFormatedDate);
            startActivity(i);
        }
    }

    public void RetrieveAllStatusesForGraph(Context context, String dateSelected)
    {
        DBLogs dblogs = new DBLogs(context);
        //Cursor cursor = null;
        System.out.println("Selected Date --> "+dateSelected);
        System.out.println("Current Date --> "+GetCurrentDate());


        //////////////////////////////////////////////////////////////////
        //for error info
        final Cursor cursor1 = dblogs.getErrorRecordsOnlyFromSelectedDate(dateSelected);
        //System.out.println("Data --> "+cursorToString(cursor));
        int getCount1 = cursor1.getCount();
        int cnt1 = 1;
        if (cursor1 != null)
        {
            while (cursor1.moveToNext())
            {
                String idValue = cursor1.getString(cursor1.getColumnIndex("_id"));
                String status = cursor1.getString(cursor1.getColumnIndex("status"));
                String date = cursor1.getString(cursor1.getColumnIndex("start_date"));
                String endDate = cursor1.getString(cursor1.getColumnIndex("end_date"));
                String startTime = cursor1.getString(cursor1.getColumnIndex("start_time"));
                String endTime = cursor1.getString(cursor1.getColumnIndex("end_time"));
                String exemptions = cursor1.getString(cursor1.getColumnIndex("exemption_name"));
                String error_hos = cursor1.getString(cursor1.getColumnIndex("error_hos"));
                String engineHours = cursor1.getString(cursor1.getColumnIndex("engine_hours"));
                String odo_reading = cursor1.getString(cursor1.getColumnIndex("odometer_reading"));
                String state = cursor1.getString(cursor1.getColumnIndex("state"));
                String city = cursor1.getString(cursor1.getColumnIndex("city"));
                String hosErrors = cursor1.getString(cursor1.getColumnIndex("error_hos"));
                String dateTime = cursor1.getString(cursor1.getColumnIndex("date_time"));

                System.out.println("bhargav error datetime tms=="+dateTime);
                Date errdate=null;
                try {
                    errdate=ConvertStringToDate(dateTime);
                    System.out.println("bhargav errdates=="+errdate);
                } catch (ParseException e) {
                    e.printStackTrace();
                }

                if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                        || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                        || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                {

                }
                else
                {
                    Model model = new Model();

                    model.setTime(endDate + ", " + endTime);
                    model.setCity(city);
                    model.setState(state);
                    if (odo_reading == null) {
                        odo_reading = "0";
                    }
                    model.setOdometer_reading(odo_reading);
                    if(engineHours==null){
                        engineHours="0";
                    }
                    model.setEngine_hrs(engineHours);
                    model.setDriver_status("driver_status");
                    model.setTrip_status("trip_status");
                    model.setExemptions(exemptions);
                    if (hosErrors == null) {
                        hosErrors = "";
                    }
                    model.setHosErrors(hosErrors);
                    //model.setHourTime(jsonObjectTmp.getString("hourTime"));
                    model.setDriverStatus(status);
                    model.setTrip_status("tripStatus");
                    model.setErrorDateTime(errdate);
                    // listViewModels.add(model);
                    if (!date.equals(dateSelected) && cnt1==1)
                    {
                        startTime = "00.00";
                    }
                    cnt1++;
                }
            }
        }


///////////////////////////////////////////////////////////////////////////////

        /*if (dateSelected.equals(GetCurrentDate()))
        {
            cursor = dblogs.getOnlySelectedDateRecordsNew(dateSelected);
        }
        else
        {
            cursor = dblogs.getOnlySelectedDateRecords(dateSelected);
        }*/

        final Cursor cursor = dblogs.getOnlySelectedDateRecordsNew2(dateSelected);
        int getCount = cursor.getCount();
        int cnt = 1;
        float tmpYAxis = 0.5f;
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                String idValue = cursor.getString(cursor.getColumnIndex("_id"));
                String status = cursor.getString(cursor.getColumnIndex("status"));
                String date = cursor.getString(cursor.getColumnIndex("start_date"));
                String endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                String endTime = cursor.getString(cursor.getColumnIndex("end_time"));
                String exemptions = cursor.getString(cursor.getColumnIndex("exemption_name"));
                String error_hos = cursor.getString(cursor.getColumnIndex("error_hos"));
                String engineHours = cursor.getString(cursor.getColumnIndex("engine_hours"));
                String odo_reading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                String state = cursor.getString(cursor.getColumnIndex("state"));
                String city = cursor.getString(cursor.getColumnIndex("city"));
                String hosErrors = cursor.getString(cursor.getColumnIndex("error_hos"));
                String csvlogsData=cursor.getString(cursor.getColumnIndex("csv_data"));


                CSVdbModel cv ;
                Type type = new TypeToken<CSVdbModel>() {}.getType();
                cv = gson.fromJson(csvlogsData, type);
                Log.e("TAG","substatus"+cv.getSub_status());

                String dateTime = cursor.getString(cursor.getColumnIndex("date_time"));
                System.out.println("bhargav error datetime logs=="+dateTime);
                Date errdate=null;
                try {
                    errdate=ConvertStringToDate(dateTime);
                    System.out.println("bhargav errdates=="+errdate);
                } catch (ParseException e) {
                    e.printStackTrace();
                }

                //System.out.println("error_hos --> "+error_hos);
                if (!"".equals(error_hos))
                {
                    //if (SaveSharedPreference.getHosErrorStatus(DriverLogDetailPage.this))
                    {
                        hosErrorBtn.setCompoundDrawablesWithIntrinsicBounds(null, null, warningIcon, null);
                    }
                }

                if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                        || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                        || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                {

                }
                else
                {
                    Model model = new Model();
                    model.setTime(date +", "+ startTime);
                    model.setCity(city);
                    model.setState(state);
                    if (odo_reading == null)
                    {
                        odo_reading = "0";
                    }
                    model.setOdometer_reading(odo_reading);

                    if(engineHours==null)
                    {
                        engineHours="0";
                    }
                    model.setEngine_hrs(engineHours);
                    model.setDriver_status("driver_status");
                    model.setTrip_status("trip_status");
                    model.setExemptions(exemptions);
                    if (hosErrors == null)
                    {
                        hosErrors = "";
                    }
                    model.setHosErrors(hosErrors);
                    //model.setHourTime(jsonObjectTmp.getString("hourTime"));
                    model.setDriverStatus(status +" "+cv.getSub_status());
                    model.setTrip_status("tripStatus");

                    model.setErrorDateTime(errdate);
                    listViewModels.add(model);
                }

                String startTimeTmp = cursor.getString(cursor.getColumnIndex("start_time"));
                String[] startTimeParts = startTimeTmp.split(Pattern.quote("."));
                int startTimePartOne = Integer.valueOf(startTimeParts[0]);
                int startTimePartTwo = Integer.valueOf(startTimeParts[1]);
                startTime = String.valueOf((startTimePartOne*60)+startTimePartTwo);

                if (!date.equals(GetCurrentDateViewLogs(context)) && cnt==1)
                {
                    startTime = "00.00";
                }

                //{
                if (status.equals("On Duty"))
                {
                    tmpYAxis = 0.5f;
                    values.add(new Entry(Float.valueOf(startTime), 0.5f));
                    //System.out.println("On Duty Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("Sleep Berth"))
                {
                    tmpYAxis = 2.5f;
                    values.add(new Entry(Float.valueOf(startTime), 2.5f));
                    //System.out.println("Sleep Berth Start Time "+startTime+" End Time "+endTime);
                }
                else if(status.equals("30 Minute Break"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    //System.out.println("30 Minute Break Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("Driving"))
                {
                    tmpYAxis = 1.5f;
                    values.add(new Entry(Float.valueOf(startTime), 1.5f));
                    //System.out.println("Driving Start Time "+startTime+" End Time "+endTime);
                }


                else if (status.equals("Off Duty"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    //System.out.println("Off Duty Start Time "+startTime+" End Time "+endTime);
                }

                else if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                        || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                        || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                {
                    values.add(new Entry(Float.valueOf(startTime), tmpYAxis));
                    UpdateData();

                    tmpYAxis = 3.5f;
                    valuesAgEx.add(new Entry(Float.valueOf(startTime), 3.5f));
                    valuesAgEx.add(new Entry(Float.valueOf(endTime), 3.5f));
                    //System.out.println("34 HR Restart Start Time "+startTime+" End Time "+endTime);
                    //UpdateData();
                    UpdateAgExData();

                }

                else if (status.equals("34 HR Restart"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    //System.out.println("34 HR Restart Start Time "+startTime+" End Time "+endTime);
                }

                System.out.println("Count "+cnt+ " getCount "+getCount);
                if (cnt == getCount)
                {
                    if(!dateSelected.equals(GetCurrentDate()))
                    {
                        values.add(new Entry(1440f, tmpYAxis));
                    }
                    else
                    {
                        //values.add(new Entry(Float.valueOf(GetCurrentTimeStringFormat()), tmpYAxis));
                        String endTimeTmp = GetCurrentTimeStringFormatViewLogs(context);
                        String[] endTimeParts = endTimeTmp.split(Pattern.quote("."));
                        int endTimePartOne = Integer.valueOf(endTimeParts[0]);
                        int endTimePartTwo = Integer.valueOf(endTimeParts[1]);
                        endTimeTmp = String.valueOf((endTimePartOne*60)+endTimePartTwo);
                        values.add(new Entry(Float.valueOf(endTimeTmp), tmpYAxis));
                    }
                }
                //}
                cnt++;
            }
        }
        //System.out.println("Driver Detail Log Page Data --> "+values);
        System.out.println("bhargav listViewModel size=="+listViewModels.size());
        if(listViewModels.size()>0) {
            Collections.sort(listViewModels,Model.timeComparator);
            System.out.println("bhargav listViewModel size=="+listViewModels.size());
        }
        UpdateData();
        RemoveCircles();
        System.out.println("Driver Detail Log Page Data --> "+cursorToString(cursor));
        cursor.close();
        dblogs.close();


    }
    public Date ConvertStringToDate(String  dateTime) throws ParseException {
        DateFormat formatter ;
        Date date ;
        formatter = new SimpleDateFormat("yyyy-mm-dd hh:mm:ss");
        date = formatter.parse(dateTime);
        System.out.println("bhargav converted date--> "+date);

        return date;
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

    public void UpdateData()
    {
        // create a dataset and give it a type
        ArrayList<Entry> valuesLocal = new ArrayList<Entry>();
        for (int i=0; i<values.size(); i++)
        {
            valuesLocal = values;
        }
        counter++;
        sets = new LineDataSet[1440];

        //LineDataSet set1;
        sets[counter] = new LineDataSet(valuesLocal,"");
        sets[counter].setMode(LineDataSet.Mode.STEPPED);
        sets[counter].setDrawValues(!sets[counter].isDrawValuesEnabled());
        sets[counter].setForm(Legend.LegendForm.NONE);
        sets[counter].setColor(Color.RED);
        sets[counter].setLineWidth(2.5f);
        sets[counter].setDrawFilled(true);
        sets[counter].setFormLineWidth(1f);
        sets[counter].setFormLineDashEffect(new DashPathEffect(new float[]{10f, 5f}, 0f));
        sets[counter].setFormSize(15.f);
        sets[counter].setDrawHighlightIndicators(true);

        dataSets.add(sets[counter]); // add the datasets
        values = new ArrayList<Entry>();
    }

    public void UpdateAgExData()
    {
        // create a dataset and give it a type
        counter++;
        ArrayList<Entry> valuesLocal = new ArrayList<Entry>();
        for (int i=0; i<valuesAgEx.size(); i++)
        {
            valuesLocal = valuesAgEx;
        }
        sets = new LineDataSet[1440];

        //LineDataSet set1;
        sets[counter] = new LineDataSet(valuesLocal,"");
        sets[counter].setMode(LineDataSet.Mode.STEPPED);
        sets[counter].setDrawValues(!sets[counter].isDrawValuesEnabled());
        sets[counter].setForm(Legend.LegendForm.NONE);
        sets[counter].setColor(Color.WHITE,0);
        sets[counter].setLineWidth(0f);
        sets[counter].setDrawFilled(true);
        sets[counter].setFormLineWidth(1f);
        sets[counter].setFormLineDashEffect(new DashPathEffect(new float[]{10f, 5f}, 0f));
        sets[counter].setFormSize(15.f);
        sets[counter].setDrawHighlightIndicators(true);

        dataSets.add(sets[counter]); // add the datasets
        valuesAgEx = new ArrayList<Entry>();
    }

    public void RemoveCircles()
    {
        // create a data object with the datasets
        LineData data = new LineData(dataSets);
        // set data
        mChart.setData(data);
        mChart.invalidate();

        List<ILineDataSet> sets = mChart.getData().getDataSets();

        for (ILineDataSet iSet : sets)
        {
            LineDataSet set = (LineDataSet) iSet;
            if (set.isDrawFilledEnabled())
            {
                set.setDrawFilled(false);
                set.setDrawCircles(false);
            }

            else
            {
                set.setDrawFilled(true);
                set.setDrawCircles(true);
            }
        }
    }

    @Override
    public void onValueSelected(Entry e, Highlight h) {

    }

    @Override
    public void onNothingSelected() {

    }

//    @Override
//    public void onBackPressed()
//    {
//        Intent intent = new Intent(this, DriverStatusActivity.class);
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
//        startActivity(intent);
//        finish();
//    }



    @Override
    public void onResume()
    {
        super.onResume();
        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();

    }



    private void createDirectoryAndSaveFile(Bitmap imageToSave, String fileName)
    {

        File direct = new File(Environment.getExternalStorageDirectory() + "/DirName");

        if (!direct.exists())
        {
            File wallpaperDirectory = new File("/sdcard/DirName/");
            wallpaperDirectory.mkdirs();
        }

        File file = new File(new File("/sdcard/DirName/"), fileName);
        if (file.exists()) {
            file.delete();
        }
        try {
            FileOutputStream out = new FileOutputStream(file);
            imageToSave.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void SaveImage()
    {
        Bitmap finalBitmap = mChart.getChartBitmap();
        String root = Environment.getExternalStorageDirectory().toString();
        File myDir = new File(root + "/saved_images");
        myDir.mkdirs();
        Random generator = new Random();
        int n = 10000;
        n = generator.nextInt(n);
        String fname = "chart_1" +".jpg";
        File file = new File (myDir, fname);
        if (file.exists ()) file.delete ();
        try
        {
            FileOutputStream out = new FileOutputStream(file);
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public class SignatureDialog
    {
        public void showDialog(Activity activity)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_signature);

            TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
            final SignatureView signature_view = (SignatureView)dialog.findViewById(R.id.signature_view);
            Button clearBtn = (Button) dialog.findViewById(R.id.clearBtn);
            clearBtn.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    signature_view.clearCanvas();
                }
            });
            Button uploadBtn = (Button) dialog.findViewById(R.id.updateBtn);
            uploadBtn.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
                    File file = new File(directory, System.currentTimeMillis()+".png");
                    FileOutputStream out = null;
                    Bitmap bitmap = signature_view.getSignatureBitmap();
                    try
                    {
                        out = new FileOutputStream(file);
                        if(bitmap!=null)
                        {
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                        }
                        else
                        {
                            throw new FileNotFoundException();
                        }
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                    finally
                    {
                        try
                        {
                            if (out != null)
                            {
                                out.flush();
                                out.close();

                                if(bitmap!=null)
                                {
                                    Toast.makeText(getApplicationContext(),"Image saved successfully at "+ file.getPath(),Toast.LENGTH_LONG).show();
                                    SaveSharedPreference.SaveSignaturePath(DriverLogDetailPage.this,  file.getPath());
                                    DBLogs dbLogs = new DBLogs(DriverLogDetailPage.this);
                                    //System.out.println("DB Formatted Date --> "+CovertAppDateToDbFormattedDate(dateSelected));
                                    Gson gson=new Gson();

                                    Date date = null;
                                    String inputPattern = "dd-MM-yyyy";
                                    String outputPattern = "yyyy-MM-dd";
                                    String dbFormatedDate="";
                                    SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
                                    SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
                                    try
                                    {
                                        date = inputFormat.parse(dateSelected);
                                        dbFormatedDate = outputFormat.format(date);
                                    }
                                    catch (ParseException e)
                                    {
                                        e.printStackTrace();
                                    }
                                    Cursor mycur = dbLogs.getFormAndMannerData(dbFormatedDate);
                                    CSVFormAndMannerDBmodel cv=new CSVFormAndMannerDBmodel();
                                    String signval="";
                                    String csvdata="";
                                    String csVFormModelJson="";
                                    if (mycur != null) {
                                        while (mycur.moveToNext()) {

                                            signval = mycur.getString(mycur.getColumnIndex("signature"));
                                            String mycsvdata = mycur.getString(mycur.getColumnIndex("csv_form_and_manner_data"));
                                            csvdata=mycsvdata;
                                            Type type = new TypeToken<CSVFormAndMannerDBmodel>() {}.getType();
                                            cv = gson.fromJson(csvdata, type);
                                            Log.e("TAG","bb"+mycsvdata);  // issue here no values coming from column
                                        }
                                    }

                                    if(signval.equals("false")){
                                        cv = new CSVFormAndMannerDBmodel();
                                        cv.setEventCodeFormalfunction("1");
                                        cv.setSignatureTime(""+getYYMMDDFormatDate());
                                        cv.setSignatureDate(""+getHHmmssFormat());
                                        csVFormModelJson = gson.toJson(cv);
                                    }else{

                                        //cv = new CSVFormAndMannerDBmodel();

                                        int cnt=0;
                                        String countval = cv.getEventCodeFormalfunction();
                                        if(countval!=null ) {
                                            if(countval.equals(""))
                                            {
                                                cnt=0;
                                            }else{
                                                cnt = Integer.parseInt(countval);
                                            }
                                        }
                                        if (cnt == 9) {
                                            cnt = 9;
                                        } else {
                                            cnt=cnt+1;
                                        }
                                        cv = new CSVFormAndMannerDBmodel();
                                        cv.setEventCodeFormalfunction("" + cnt);
                                        cv.setSignatureTime("" + getYYMMDDFormatDate());
                                        cv.setSignatureDate("" + getHHmmssFormat());
                                        csVFormModelJson = gson.toJson(cv);

                                    }



                                    // dbLogs.updateSignatureStatusInStatusTable("true", CovertAppDateToDbFormattedDate(dateSelected),csVFormModelJson);
                                    dbLogs.updateSignatureStatusInStatusTable("true",dbFormatedDate,csVFormModelJson);

                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT)
                                    {
                                        new MyMediaScanner(DriverLogDetailPage.this, file);
                                    }
                                    else
                                    {
                                        ArrayList<String> toBeScanned = new ArrayList<String>();
                                        toBeScanned.add(file.getAbsolutePath());
                                        String[] toBeScannedStr = new String[toBeScanned.size()];
                                        toBeScannedStr = toBeScanned.toArray(toBeScannedStr);
                                        MediaScannerConnection.scanFile(DriverLogDetailPage.this, toBeScannedStr, null, null);
                                    }
                                }
                            }
                        }
                        catch (IOException e)
                        {
                            e.printStackTrace();
                        }
                    }

                    dialog.dismiss();
                }
            });
            dialog.show();
        }
    }


    @Override
    public void onBackPressed() {
        this.finish();
    }
}
