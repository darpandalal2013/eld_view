package com.the_tms.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.widget.EditText;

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
import com.github.paolorotolo.expandableheightlistview.ExpandableHeightListView;
import com.google.gson.reflect.TypeToken;
import com.the_tms.models.CSVdbModel.CSVdbModel;
import com.the_tms.models.Model;
import com.the_tms.ui.adapter.EditLogsAdapter;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Created by Amlan on 3/8/2017.
 */

public class EditStatusActivity extends BaseActivity implements BaseView,View.OnClickListener, OnChartValueSelectedListener
{

    CustomTextView mTvLocation;
    long drivingHourDiff, totalDrivingHours = 0 ,longestDrivingHours = 0, totalOnDutyHours = 0, totalOffDutyHours = 0;
    long sleeperBerthDiff, longestSleeperBerthHour = 0, breakHours = 0, longestOffDutyHour = 0, thirtyFourHourRestart = 0;
    long longestOffDutyHourForSingleShift = 0, longestSleeperBerthHourForSingleShift = 0, totalShiftHours = 0;
    Date startingTime = null, endingTime = null;
    public static LineChart mChart;
    String[] statusTablet = new String[] {"On Duty", "Driving", "Sleeper", "Off Duty", ""};
    String[] statusPhone = new String[] {"ON", "D", "SB", "OFF", ""};
    String[] time = new String[] {"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "N", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
    IAxisValueFormatter formatter;
    IAxisValueFormatter yAxisFormatter;
    ArrayList<Entry> values = new ArrayList<Entry>();
    ArrayList<Entry> valuesAgEx = new ArrayList<Entry>();
    EditLogsAdapter adapter;
    ExpandableHeightListView expandable_listView;
    ArrayList<Model> listViewModels = new ArrayList<Model>();
    String dateSelected, startDateOne = "";
    private Menu menu;
    int counter = 0;
    LineDataSet[] sets;
    ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();
    int cnt = 0;
    DBLogs dbLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.edit_status_activity, null);
        addLayoutToContainer(v);
        dateSelected = getIntent().getStringExtra("dateSelected");
        dbLogs = new DBLogs(this);
        initView(v);
        RetrieveAllStatusesForGraph(this);
        CalculateHos(this);
        adapter = new EditLogsAdapter(this, R.mipmap.ic_launcher, listViewModels);
        expandable_listView.setAdapter(adapter);
        expandable_listView.setExpanded(true);
        //ReInitializeSlider(8, 16);
    }

    public void NextActivity(int startTime, int endTime, float st, float et)
    {
        Intent intent = new Intent(this, EditStatusPageActivity.class);
        intent.putExtra("dateSelected",dateSelected);
        intent.putExtra("startTime",startTime);
        intent.putExtra("endTime", endTime);
        intent.putExtra("st", st);
        intent.putExtra("et", et);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    @Override
    public String getActionTitle() {
        return "Edit Status";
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
        mTvLocation = (CustomTextView) view.findViewById(R.id.edtLocation);
        expandable_listView = (ExpandableHeightListView) view.findViewById(R.id.expandable_listView);

        mChart = (LineChart) findViewById(R.id.chart1);
        //mChart.setOnChartValueSelectedListener(this);
        //mChart.setDrawGridBackground(false);
        mChart.getDescription().setEnabled(false);
        //mChart.setHighlightPerDragEnabled(false);
        mChart.setHighlightPerTapEnabled(false);
        mChart.setHighlightPerDragEnabled(false);
        mChart.setTouchEnabled(false);
        mChart.setDragEnabled(false);
        //mChart.setScaleEnabled(true);
        mChart.setPinchZoom(false);
        mChart.getAxisLeft().setDrawGridLines(false);
        mChart.getXAxis().setDrawGridLines(false);
        mChart.setDoubleTapToZoomEnabled(false);
        /*mChart.setOnDragListener(new View.OnDragListener()
        {
            @Override
            public boolean onDrag(View v, DragEvent event)
            {
                System.out.println("Dragging ----> ");
                return false;
            }
        });*/

        /*mChart.setOnChartValueSelectedListener(new OnChartValueSelectedListener()
        {
            @Override
            public void onValueSelected(Entry e, Highlight h)
            {
                mChart.getXAxis().getValueFormatter().getFormattedValue(e.getX(), mChart.getXAxis());
                System.out.println("Values --> "+mChart.getXAxis().getValueFormatter().getFormattedValue(e.getX(), mChart.getXAxis()));
            }

            @Override
            public void onNothingSelected() {

            }
        });*/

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
    }

    public class MyFormatter implements IAxisValueFormatter
    {
        @Override
        public String getFormattedValue(float value, AxisBase axis)
        {
            return "";
        }
    }

    public void RetrieveAllStatusesForGraph(Context context)
    {
        DBLogs dblogs = new DBLogs(context);
        System.out.println("Date --> "+dateSelected);
        final Cursor cursorNew = dblogs.getOnlySelectedDateRecordsByEndDate(dateSelected); // has to be selected date's record
        //System.out.println("Unique Date ----> "+cursorToString(cursorNew));
        if (cursorNew != null)
        {
            while (cursorNew.moveToNext())
            {
                Model model = new Model();
                String status = cursorNew.getString(cursorNew.getColumnIndex("status"));
                String startDate = cursorNew.getString(cursorNew.getColumnIndex("start_date"));
                String startTime = cursorNew.getString(cursorNew.getColumnIndex("start_time"));
                String endDate = cursorNew.getString(cursorNew.getColumnIndex("end_date"));
                String endTime = cursorNew.getString(cursorNew.getColumnIndex("end_time"));
                String csvlogsData=cursorNew.getString(cursorNew.getColumnIndex("csv_data"));


                CSVdbModel cv ;
                Type type = new TypeToken<CSVdbModel>() {}.getType();
                cv = gson.fromJson(csvlogsData, type);
                Log.e("TAG","substatus"+cv.getSub_status());


                if (!startDate.equals(endDate))
                {
                    if (cnt == 0)
                    {
                        if (!startDateOne.equals(startDate))
                        {
                            startDateOne = startDate;
                            model.setStartTime("00.00");
                            cnt++;
                            if (status.equals("Off Duty"))
                            {
                                model.setStatus("OFF");
                            }
                            if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                                    || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                                    || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                            {
                                model.setStatus("AgEx");
                            }
                            if (status.equals("30 Minute Break"))
                            {
                                model.setStatus("30Min");
                            }
                            if (status.equals("On Duty"))
                            {
                                if("".equals(cv.getSub_status()))
                                {
                                    model.setStatus("ON");
                                }else{
                                    model.setStatus("" + cv.getSub_status());
                                }
                            }
                            if (status.equals("Driving"))
                            {
                                model.setStatus("D");
                            }
                            if (status.equals("Sleep Berth"))
                            {
                                model.setStatus("SB");
                            }
                            if (status.equals("34 HR Restart"))
                            {
                                model.setStatus("OFF");
                            }
                            //System.out.println("Date ---> "+endDate);

                            model.setEndTime(endTime);
                            long diff = CalculateTimeDifference(endDate,"00.00",endDate,endTime);
                            System.out.println("Diff -> "+diff);
                            if (diff !=0)
                            {
                                model.setDifferenceInMinutes(diff);
                            }
                            listViewModels.add(model);
                        }
                        else
                        {
                            long difference = CalculateTimeDifference(startDate,startTime,endDate,endTime);
                            model.setStartTime(startTime);
                            model.setEndTime("23.59");
                            if (status.equals("Off Duty"))
                            {
                                model.setStatus("OFF");
                            }
                            if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                                    || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                                    || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                            {
                                model.setStatus("AgEx");
                            }
                            if (status.equals("30 Minute Break"))
                            {
                                model.setStatus("30Min");
                            }
                            if (status.equals("On Duty"))
                            {
                                if("".equals(cv.getSub_status()))
                                {
                                    model.setStatus("ON");
                                }else{
                                    model.setStatus("" + cv.getSub_status());
                                }
                            }
                            if (status.equals("Driving"))
                            {
                                model.setStatus("D");
                            }
                            if (status.equals("Sleep Berth"))
                            {
                                model.setStatus("SB");
                            }
                            if (status.equals("34 HR Restart"))
                            {
                                model.setStatus("OFF");
                            }
                            //System.out.println("Date ---> "+endDate);

                            model.setDifferenceInMinutes(difference);
                            long diff = CalculateTimeDifference(startDate,startTime,startDate,"23.59");
                            System.out.println("Diff -> "+diff);
                            if (diff !=0)
                            {
                                model.setDifferenceInMinutes(diff);
                            }
                            listViewModels.add(model);
                        }

                    }
                    else if(!startDateOne.equals(endDate))
                    {
                        long difference = CalculateTimeDifference(startDate,startTime,endDate,endTime);
                        if (difference != 0)
                        {
                            model.setStartTime(startTime);
                            model.setEndTime("23.59");
                            if (status.equals("Off Duty"))
                            {
                                model.setStatus("OFF");
                            }
                            if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                                    || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                                    || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                            {
                                model.setStatus("AgEx");
                            }
                            if (status.equals("30 Minute Break"))
                            {
                                model.setStatus("30Min");
                            }
                            if (status.equals("On Duty"))
                            {
                                if("".equals(cv.getSub_status()))
                                {
                                    model.setStatus("ON");
                                }else{
                                    model.setStatus("" + cv.getSub_status());
                                }
                            }
                            if (status.equals("Driving"))
                            {
                                model.setStatus("D");
                            }
                            if (status.equals("Sleep Berth"))
                            {
                                model.setStatus("SB");
                            }
                            if (status.equals("34 HR Restart"))
                            {
                                model.setStatus("OFF");
                            }
                            //System.out.println("Date ---> "+endDate);

                            model.setDifferenceInMinutes(difference);
                            long diff = CalculateTimeDifference(startDate,startTime,startDate,"23.59");
                            System.out.println("Diff -> "+diff);
                            if (diff !=0)
                            {
                                model.setDifferenceInMinutes(diff);
                            }
                            listViewModels.add(model);
                        }
                    }

                }

                else if(startDate.equals(endDate))
                {
                    startDateOne = startDate;
                    long difference = CalculateTimeDifference(startDate,startTime,endDate,endTime);
                    if (difference != 0)
                    {
                        System.out.println("Diff --> "+difference);
                        if (status.equals("Off Duty"))
                        {
                            model.setStatus("OFF");
                        }
                        if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                                || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                                || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                        {
                            model.setStatus("AgEx");
                        }
                        if (status.equals("30 Minute Break"))
                        {
                            model.setStatus("30Min");
                        }
                        if (status.equals("On Duty"))
                        {
                            if("".equals(cv.getSub_status()))
                            {
                                model.setStatus("ON");
                            }else{
                                model.setStatus("" + cv.getSub_status());
                            }

                        }
                        if (status.equals("Driving"))
                        {
                            model.setStatus("D");
                        }
                        if (status.equals("Sleep Berth"))
                        {
                            model.setStatus("SB");
                        }
                        if (status.equals("34 HR Restart"))
                        {
                            model.setStatus("OFF");
                        }
                        //System.out.println("Date ---> "+endDate);

                        model.setStartTime(startTime);
                        model.setEndTime(endTime);
                        model.setDifferenceInMinutes(difference);
                        listViewModels.add(model);
                    }
                }

            }
        }

        final Cursor cursor = dblogs.getOnlySelectedDateRecordsNew(dateSelected); // has to be selected date's record
        int getCount = cursor.getCount();
        float tmpYAxis = 0.5f;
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

                String startTimeTmp = cursor.getString(cursor.getColumnIndex("start_time"));
                String[] startTimeParts = startTimeTmp.split(Pattern.quote("."));
                int startTimePartOne = Integer.valueOf(startTimeParts[0]);
                int startTimePartTwo = Integer.valueOf(startTimeParts[1]);
                startTime = String.valueOf((startTimePartOne*60)+startTimePartTwo);

                if (!date.equals(GetCurrentDateViewLogs(context)) && cnt==1)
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
                cnt++;

            }
        }
        UpdateData();
        RemoveCircles();
        //System.out.println("Graph Data --> "+cursorToString(cursor));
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

    @Override
    public <T> void setDataOnView(T data)
    {

    }

    public void CalculateHos(Context context)
    {
        long TotalOnDuty = 0, TotalSleepBerth = 0, TotalThirtyMinuteBreak = 0, TotalDriving = 0, TotalOffDuty = 0, TotalShiftHours = 0;
        DBLogs dblogs = new DBLogs(context);
        final Cursor cursor = dblogs.getOnlySelectedShiftRecords(String.valueOf(SaveSharedPreference.getDayCount(EditStatusActivity.this)));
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

                if (status.equals("On Duty"))
                {
                    TotalOnDuty += CalculateTimeDifference(startDate, startTime, endDate,endTime);

                }
                else if (status.equals("Sleep Berth"))
                {
                    sleeperBerthDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    if (sleeperBerthDiff > longestSleeperBerthHour)
                    {
                        longestSleeperBerthHour = sleeperBerthDiff;
                        longestSleeperBerthHourForSingleShift = sleeperBerthDiff;

                        if (longestSleeperBerthHour < 480) // to be fixed, this counter is always counting
                        {
                            TotalSleepBerth += CalculateTimeDifference(startDate, startTime, endDate,endTime);
                        }

                        if (longestSleeperBerthHour > 120)
                        {
                            SaveSharedPreference.MinTwoHourSleeperBerth(EditStatusActivity.this, true);
                        }
                    }
                }

                else if(status.equals("30 Minute Break"))
                {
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
                    //totalOffDutyHours += CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    //TotalShiftHours += CalculateTimeDifference(startDate, startTime, endDate,endTime);
                }

                else if (status.equals("Driving"))
                {
                    drivingHourDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    TotalDriving += drivingHourDiff;
                    if (drivingHourDiff > longestDrivingHours)
                    {
                        longestDrivingHours = drivingHourDiff;
                    }
                }

                else if (status.equals("Off Duty"))
                {
                    TotalOffDuty += CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    long timeDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    if (timeDiff > longestOffDutyHour)
                    {
                        longestOffDutyHour = timeDiff;
                        longestOffDutyHourForSingleShift = timeDiff;

                        if (longestOffDutyHour > 120)
                        {
                            SaveSharedPreference.MinTwoHoursOffDuty(EditStatusActivity.this, true);
                        }
                    }
                }
                else if (status.equals("34 HR Restart"))
                {
                    long timeDiff = CalculateTimeDifference(startDate, startTime, endDate,endTime);
                    if (timeDiff > thirtyFourHourRestart)
                    {
                        thirtyFourHourRestart = timeDiff;
                    }
                }
            }
        }

        cursor.close();
        dblogs.close();

        totalOffDutyHours = TotalSleepBerth + TotalThirtyMinuteBreak + TotalOffDuty + thirtyFourHourRestart;
        totalOnDutyHours = TotalOnDuty + TotalDriving;
        totalShiftHours = TotalOnDuty + TotalSleepBerth + TotalThirtyMinuteBreak + TotalDriving + TotalOffDuty + TotalShiftHours;
        totalDrivingHours = TotalDriving;

//        System.out.println("--------------------------> CalculateHos <------------------------");
//        System.out.println("Longest Sleeper berth hour Single Shift --- >"+longestSleeperBerthHourForSingleShift);
//        System.out.println("Longest Sleeper berth hour --- >"+longestSleeperBerthHour);
//        System.out.println("Longest Off duty hour Single Shift --- >"+longestOffDutyHourForSingleShift);
//        System.out.println("Longest Off duty hour --- >"+longestOffDutyHour);
//        System.out.println("total on duty hours --- >"+totalOnDutyHours);
//        System.out.println("total off duty hours --- >"+totalOffDutyHours);
//        System.out.println("break hours --- >"+breakHours);
//        System.out.println("long driving hours --- >"+longestDrivingHours);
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

            total_minutes = (elapsedDays*1440)+(elapsedHours*60)+elapsedMinutes;
            //System.out.println("Total Minutes ----> "+total_minutes);
        }
        return total_minutes;
    }

    @Override
    public void onClick(View view)
    {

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
