package com.the_tms.ui.activity;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;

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
import com.the_tms.models.Model;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.tms.R;
import com.the_tms.ui.adapter.HosAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Created by Amlan on 3/9/2017.
 */

public class HosErrorActivity extends BaseActivity implements BaseView,View.OnClickListener, OnChartValueSelectedListener
{
    private ListView hosErrorList;
    private ImageView mImgGraph;
    CustomTextView txtDisplayError;
    String dateSelected;
    DBLogs dblogs;

    public static LineChart mChart;
    String[] statusTablet = new String[] {"On Duty", "Driving", "Sleeper", "Off Duty", ""};
    String[] statusPhone = new String[] {"ON", "D", "SB", "OFF", ""};
    String[] time = new String[] {"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "N", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
    IAxisValueFormatter formatter;
    IAxisValueFormatter yAxisFormatter;
    ArrayList<Entry> values = new ArrayList<Entry>();
    ArrayList<Entry> valuesAgEx = new ArrayList<Entry>();
    ArrayList<Model> listViewModels = new ArrayList<Model>();
    private Menu menu;
    int counter = 0;
    LineDataSet[] sets;
    ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_hos_error, null);
        addLayoutToContainer(v);
        dateSelected = getIntent().getStringExtra("dateSelected");
        initView(v);
        RetrieveAllStatusesForGraph(this, dateSelected);
        DriverStatusActivity.ViewLogCreated = true;
        hosErrorList.setAdapter(new HosAdapter(this, R.mipmap.ic_launcher, listViewModels));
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
        txtDisplayError = (CustomTextView)view.findViewById(R.id.txtDisplayError);
        txtDisplayError.setText(dateSelected+" Errors Here");
        hosErrorList = (ListView) view.findViewById(R.id.hosErrorList);
        //hosErrorList.setLayoutManager(new LinearLayoutManager(HosErrorActivity.this));
        mImgGraph = (ImageView) view.findViewById(R.id.imgGraph);

        mChart = (LineChart) findViewById(R.id.chart1);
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
    public <T> void setDataOnView(T data)
    {

    }

    @Override
    public void onClick(View view)
    {

    }

    public class MyFormatter implements IAxisValueFormatter
    {
        @Override
        public String getFormattedValue(float value, AxisBase axis)
        {
            return "";
        }
    }



    public void RetrieveAllStatusesForGraph(Context context, String dateSelected)
    {
        dblogs = new DBLogs(context);
        //Cursor cursor = null;
        System.out.println("Selected Date --> "+dateSelected);
        System.out.println("Current Date --> "+GetCurrentDate());
        /*if (dateSelected.equals(GetCurrentDate()))
        {
            cursor = dblogs.getOnlySelectedDateRecordsNew(dateSelected);
        }
        else
        {
            cursor = dblogs.getOnlySelectedDateRecords(dateSelected);
        }*/

        final Cursor cursor = dblogs.getErrorRecordsOnlyFromSelectedDate(dateSelected);
        //System.out.println("Data --> "+cursorToString(cursor));
        int getCount = cursor.getCount();
        int cnt = 1;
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

                Model model = new Model();
                model.setTime(endDate +", "+ endTime);
                model.setCity(city);
                model.setState(state);
                if (odo_reading == null)
                {
                    odo_reading = "0";
                }
                model.setOdometer_reading(odo_reading);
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
                model.setDriverStatus(status);
                model.setTrip_status("tripStatus");
                listViewModels.add(model);

            }
        }





        GenerateGraph();
        //System.out.println("Driver Detail Log Page Data --> "+cursorToString(cursor));
        cursor.close();
        dblogs.close();

    }

    public void GenerateGraph()
    {
        final Cursor ForGraph = dblogs.getOnlySelectedDateRecordsNew(dateSelected); // has to be selected date's record
        int getCount = ForGraph.getCount();
        int cnt = 1;
        float tmpYAxis = 0.5f;
        if (ForGraph != null)
        {
            while (ForGraph.moveToNext())
            {
                String idValue = ForGraph.getString(ForGraph.getColumnIndex("_id"));
                String status = ForGraph.getString(ForGraph.getColumnIndex("status"));
                String date = ForGraph.getString(ForGraph.getColumnIndex("start_date"));
                String endDate = ForGraph.getString(ForGraph.getColumnIndex("end_date"));
                String startTime = ForGraph.getString(ForGraph.getColumnIndex("start_time"));
                String endTime = ForGraph.getString(ForGraph.getColumnIndex("end_time"));

                String startTimeTmp = ForGraph.getString(ForGraph.getColumnIndex("start_time"));
                String[] startTimeParts = startTimeTmp.split(Pattern.quote("."));
                int startTimePartOne = Integer.valueOf(startTimeParts[0]);
                int startTimePartTwo = Integer.valueOf(startTimeParts[1]);
                startTime = String.valueOf((startTimePartOne*60)+startTimePartTwo);

                if (!date.equals(dateSelected) && cnt==1)
                {
                    startTime = "00.00";
                }


                if (status.equals("On Duty"))
                {
                    tmpYAxis = 0.5f;
                    values.add(new Entry(Float.valueOf(startTime), 0.5f));
                    System.out.println("On Duty Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("Sleep Berth"))
                {
                    tmpYAxis = 2.5f;
                    values.add(new Entry(Float.valueOf(startTime), 2.5f));
                    System.out.println("Sleep Berth Start Time "+startTime+" End Time "+endTime);
                }
                else if(status.equals("30 Minute Break"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    System.out.println("30 Minute Break Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("Driving"))
                {

                    tmpYAxis = 1.5f;
                    values.add(new Entry(Float.valueOf(startTime), 1.5f));
                    System.out.println("Driving Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("Off Duty"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    System.out.println("Off Duty Start Time "+startTime+" End Time "+endTime);
                }
                else if (status.equals("34 HR Restart"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    System.out.println("34 HR Restart Start Time "+startTime+" End Time "+endTime);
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

                if (cnt == getCount)
                {
                    if(!dateSelected.equals(GetCurrentDate()))
                    {
                        values.add(new Entry(1440f, tmpYAxis));
                    }
                    else
                    {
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
        System.out.println("Driver Detail Log Page Data --> "+values);
        UpdateData();
        RemoveCircles();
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
