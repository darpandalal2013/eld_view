package com.the_tms.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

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
import com.github.mikephil.charting.interfaces.datasets.IDataSet;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.the_tms.models.Model;
import com.the_tms.ui.adapter.LogsAdapter;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.tms.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import static com.the_tms.ui.activity.CustomApplication.offlineDateTime;

/**
 * Created by Amlan on 3/9/2017.
 */

public class ViewLogActivity extends BaseActivity implements BaseView,View.OnClickListener, OnChartValueSelectedListener
{
    private TextView mTxtHours;
    private ListView mRvLogs;
    public static ImageView mImgGraph;
    private View mViewDividerLogs;
    CustomTextView txtToday;
    public static CustomTextView mCbDateTime;
    public static CustomTextView txtHours;
    ArrayList<Model> listViewModels = new ArrayList<Model>();
    private Menu menu;
    int counter = 0;
    LineDataSet[] sets;
    ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();


    public static LineChart mChart;
    String[] statusTablet = new String[] {"On Duty", "Driving", "Sleeper", "Off Duty", ""};
    String[] statusPhone = new String[] {"ON", "D", "SB", "OFF", ""};
    String[] time = new String[] {"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "N", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
    IAxisValueFormatter formatter;
    IAxisValueFormatter xAxisFormatter;
    ArrayList<Entry> values = new ArrayList<Entry>();
    ArrayList<Entry> valuesAgEx = new ArrayList<Entry>();
//    Date startingTime = null, endingTime = null;
//    int drivingHourDiff, totalDrivingHours = 0 ,longestDrivingHours = 0, totalOnDutyHours = 0, totalOffDutyHours = 0;
//    int sleeperBerthDiff, longestSleeperBerthHour = 0, breakHours = 0, longestOffDutyHour = 0, thirtyFourHourRestart = 0;

    //    private final String[] dates = {"01/3/2017","02/3/2017","24/2/2017","23/2/2017","22/2/2017","21/2/2017","20/2/2017","17/2/2017","16/2/2017",
//            "15/2/2017","14/2/2017","13/2/2017","10/2/2017"};
//    private final String[] hours = {"11.6 Hours","10.4 Hours","9.6 Hours","14.1 Hours","9.8 Hours","8.6 Hours","9.2 Hours","11.1 Hours",
//            "10.6 Hours","9 Hours","6.8 Hours","11 Hours","9.7 Hours",};
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_view_log, null);
        addLayoutToContainer(v);
        initView(v);

        RetrieveAllStatusesForGraph(this);
        DriverStatusActivity.ViewLogCreated = true;
        mRvLogs.setAdapter(new LogsAdapter(this,R.mipmap.ic_launcher, listViewModels));
    }

//    public void RetrieveData(Context context)
//    {
//        DBLogs dblogs = new DBLogs(context);
//        int id = dblogs.getStatusTableCount();
//        for (int i=1; i<=id; i++)
//        {
//            final Cursor cursor = dblogs.getTmsStatusRecord(i);
//            if (cursor.moveToFirst())
//            {
//                do
//                {
//                    String idValue = cursor.getString(cursor.getColumnIndex("_id"));
//                    String status = cursor.getString(cursor.getColumnIndex("status"));
//                    String date = cursor.getString(cursor.getColumnIndex("start_date"));
//                    String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
//                    String endTime = cursor.getString(cursor.getColumnIndex("end_time"));
//
//                    String currentDate = GetCurrentDate();
//                    if (currentDate.equals(date))
//                    {
//                        if (status.equals("On Duty"))
//                        {
//
//                        }
//                        else if (status.equals("Sleep Berth"))
//                        {
//
//                        }
//                        else if (status.equals("Driving"))
//                        {
//                            System.out.println("Driving Start Time "+startTime+" End Time "+endTime);
//                        }
//                        else if (status.equals("Off Duty"))
//                        {
//
//                        }
//                    }
//
//                    //System.out.println("_id ------------> "+idValue);
//                    //System.out.println("status ------------> "+status);
//                    //System.out.println("Date ------------> "+date);
//                    //System.out.println("startTime ------------> "+startTime);
//                    //System.out.println("endTime ------------> "+endTime);
//
//                }
//                while(cursor.moveToNext());
//            }
//
//            UpdateData();
//            RemoveCircles();
//            cursor.close();
//            dblogs.close();
//
//        }
//    }

    public void RetrieveAllStatusesForGraph(Context context)
    {
        DBLogs dblogs = new DBLogs(context);
        //final Cursor cursorNewn = dblogs.getOnlyUniqueDateRecords();
        //System.out.println("Unique Date Records ---> "+cursorToString(cursorNewn));
        final Cursor cursorNew = dblogs.getOnlyUniqueDateRecords();
        //System.out.println("Unique Date ----> "+cursorToString(cursorNew));
        if (cursorNew != null)
        {

            while (cursorNew.moveToNext())
            {
                Model model = new Model();
                String endDate = cursorNew.getString(cursorNew.getColumnIndex("end_date"));
                System.out.println("Date ---> "+endDate);
                model.setDate(endDate);
                listViewModels.add(model);
            }
        }



        final Cursor cursor = dblogs.getOnlySelectedDateRecordsNew(GetCurrentDateViewLogs(context));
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
                //String endTime = cursor.getString(cursor.getColumnIndex("end_time"));

                String startTimeTmp = cursor.getString(cursor.getColumnIndex("start_time"));
                String[] startTimeParts = startTimeTmp.split(Pattern.quote("."));
                int startTimePartOne = Integer.valueOf(startTimeParts[0]);
                int startTimePartTwo = Integer.valueOf(startTimeParts[1]);
                startTime = String.valueOf((startTimePartOne*60)+startTimePartTwo);

                //String endTimeTmp = cursor.getString(cursor.getColumnIndex("end_time"));
                //String[] endTimeParts = endTimeTmp.split(Pattern.quote("."));
                //int endTimePartOne = Integer.valueOf(endTimeParts[0]);
                //int endTimePartTwo = Integer.valueOf(endTimeParts[1]);
                //endTime = String.valueOf((endTimePartOne*60)+endTimePartTwo);

                if (!date.equals(GetCurrentDateViewLogs(context)) && cnt==1)
                {
                    startTime = "00.00";
                }

                String endTime = cursor.getString(cursor.getColumnIndex("end_time"));


                if (status.equals("On Duty"))
                {
                    tmpYAxis = 0.5f;
                    values.add(new Entry(Float.valueOf(startTime), 0.5f));
                    //values.add(new Entry(Float.valueOf(endTime), 0.5f));
                    //System.out.println("On Duty Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("Sleep Berth"))
                {
                    tmpYAxis = 2.5f;
                    values.add(new Entry(Float.valueOf(startTime), 2.5f));
                    //values.add(new Entry(Float.valueOf(endTime), 2.5f));
                    //System.out.println("Sleep Berth Start Time "+startTime+" End Time "+endTime);
                }
                else if(status.equals("30 Minute Break"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    //values.add(new Entry(Float.valueOf(endTime), 3.5f));
                    //System.out.println("30 Minute Break Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("Driving"))
                {

                    tmpYAxis = 1.5f;
                    values.add(new Entry(Float.valueOf(startTime), 1.5f));
                    //values.add(new Entry(Float.valueOf(endTime), 1.5f));
                    //System.out.println("Driving Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("Off Duty"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    //values.add(new Entry(Float.valueOf(endTime), 3.5f));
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



                if (cnt == getCount)
                {
                    String endTimeTmp = GetCurrentTimeStringFormatViewLogs(context);
                    String[] endTimeParts = endTimeTmp.split(Pattern.quote("."));
                    int endTimePartOne = Integer.valueOf(endTimeParts[0]);
                    int endTimePartTwo = Integer.valueOf(endTimeParts[1]);
                    endTimeTmp = String.valueOf((endTimePartOne*60)+endTimePartTwo);
                    values.add(new Entry(Float.valueOf(endTimeTmp), tmpYAxis));
                }

                cnt++;

            }

        }
        if(!listViewModels.isEmpty())
            Collections.reverse(listViewModels);
        UpdateData();
        RemoveCircles();
        cursor.close();
        dblogs.close();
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

    @Override
    public void initView(View view)
    {
        //Calendar c = Calendar.getInstance();
        //System.out.println("Current time => "+c.getTime());
        //SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");

        view.findViewById(R.id.txtToday).setOnClickListener(this);
        txtToday = (CustomTextView)view.findViewById(R.id.txtToday);
        mCbDateTime = (CustomTextView) view.findViewById(R.id.cbDateTime);

        System.out.println("From View Logs --> "+offlineDateTime);
        mCbDateTime.setText(GetCurrentDate());

        txtHours = (CustomTextView)view.findViewById(R.id.txtHours);
        txtHours.setText("9.2 Hours");
        mRvLogs = (ListView) view.findViewById(R.id.rvLogs);
        mImgGraph = (ImageView) view.findViewById(R.id.imgGraph);
        mViewDividerLogs = view.findViewById(R.id.viewDividerLogs);
        mViewDividerLogs.setVisibility(View.GONE);
//        for (int i=0; i<dates.length; i++)
//        {
//            Model model = new Model();
//            model.setDate(dates[i]);
//            model.setHours(hours[i]);
//            /*if (hours[i].equals("14.1 Hours"))
//            {
//                model.setResId(R.drawable.warning_icon);
//            }
//            else
//            {
//                model.setResId(R.drawable.blank);
//            }*/
//            listViewModels.add(model);
//        }
        mChart = (LineChart) findViewById(R.id.chart1);
        //mChart.setOnChartValueSelectedListener(this);
        //mChart.setDrawGridBackground(false);
        //mChart.setBackgroundResource(R.drawable.graph_bg);
        mChart.getAxisLeft().setDrawGridLines(false);
        mChart.getXAxis().setDrawGridLines(false);
        mChart.getDescription().setEnabled(false);
        //mChart.setHighlightPerDragEnabled(false);
        mChart.setHighlightPerTapEnabled(false);
        mChart.setHighlightPerDragEnabled(false);
        mChart.setTouchEnabled(false);
        mChart.setDragEnabled(false);
        //mChart.setScaleEnabled(true);
        mChart.setPinchZoom(false);
        mChart.setDoubleTapToZoomEnabled(false);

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

        YAxis yAxis = mChart.getAxisLeft();
        yAxis.setAxisMaximum(4);
        yAxis.setLabelCount(4);
        yAxis.setAxisMinimum(0f);
        //yAxis.enableGridDashedLine(10f, 10f, 2f);
        yAxis.setValueFormatter(formatter);

        XAxis xAxis = mChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setAxisMaximum(1440);
        xAxis.setAxisMinimum(0f);
        xAxis.setLabelCount(24);
        xAxis.enableGridDashedLine(10f, 10f, 2f);
        xAxis.setValueFormatter(new MyFormatter());
        mChart.getAxisRight().setEnabled(false);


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

    }

    @Override
    public <T> void setDataOnView(T data) {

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
    public void onClick(View view)
    {
        switch (view.getId())
        {
            case R.id.txtToday:
                NextActivity(mCbDateTime.getText().toString());
                break;
        }
    }



    @Override
    public void onValueSelected(Entry e, Highlight h)
    {

    }

    @Override
    public void onNothingSelected() {

    }

    public void NextActivity(String date)
    {
        Intent intent = new Intent(this, DriverLogDetailPage.class).putExtra("date",date);
        startActivity(intent);
    }

    /*@Override
    public void onBackPressed()
    {
        calledfrom = "ViewLogActivity";
        Intent intent = new Intent(this, DriverStatusActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK|Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }*/



    @Override
    public void onResume()
    {
        super.onResume();
        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();


    }



    @Override
    public void onBackPressed() {
        this.finish();
    }
}
