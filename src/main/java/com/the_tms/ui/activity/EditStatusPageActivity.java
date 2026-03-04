package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.afollestad.materialdialogs.MaterialDialog;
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
import com.the_tms.ui.adapter.EditLogsAdapter;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;
import com.waynell.videorangeslider.RangeSlider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.ui.activity.DriverStatusActivity.cargo_type;
import static com.the_tms.utils.TMSConstant.UpdateTripLogAfterAfterEditAPI;
import static com.the_tms.utils.TMSConstant.UploadErrorsIfPresentAPI;

/**
 * Created by Amlan on 4/22/2017.
 */

public class EditStatusPageActivity extends BaseActivity implements BaseView,View.OnClickListener, OnChartValueSelectedListener
{
    long drivingHourDiff, offDutyHourDiff, sleeperBerthHourDiff, totalDrivingHours = 0, totalOffDutyHours = 0, totalOnDutyHours = 0,
            totalSleeperBerthHours = 0, totalThirtyMinuteBreakHours = 0, longestDrivingHours = 0, longestDrivingHoursForEditLogs = 0,
            longestOffDutyHoursForEditLogs = 0, longestSleeperBerthCounterForEditLogs = 0,
            longestOnDutyForEditLogs = 0, longest34HourResetForEditLogs = 0, offSleeperDiff ;
    long sleeperBerthDiff, onDutyDiff, longestSleeperBerthHour = 0, breakHours = 0, longestOffDutyHour = 0, thirtyFourHourRestart = 0,
            longestOnDuty = 0, timeDiff = 0, thirtyFourHourtimeDiff = 0;
    long longestOffDutyHourForSingleShift = 0, longestSleeperBerthHourForSingleShift = 0, totalShiftHours = 0,
            totalShiftHoursForWholeWeek = 0, totalLongestOffDuty = 0, longestDrivingHoursForConsecutiveRecordsHos = 0,
            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
    Date startingTime = null, endingTime = null;
    String startTimeData = "", endTimeData = "", startTimeTmp = "", endTimeTmp = "", date = "", startTimeString, endTimeString,
            id = "", currentStatusFromLogs = "";
    long offDutyPlusSleeperBerth = 0, longestOffDutyPlusSleeperBerth = 0, longestOffDutyPlusSleeperBerthForSingleShift = 0;
    long totalDutyHoursForLastSevenDaysGlobal = 0;
    RangeSlider slider;
    String result = "";
    public static LineChart mChart;
    String[] statusTablet = new String[] {"On Duty", "Driving", "Sleeper", "Off Duty", ""};
    String[] statusPhone = new String[] {"ON", "D", "SB", "OFF", ""};
    String[] time = new String[]{"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "N", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
    IAxisValueFormatter formatter;
    IAxisValueFormatter yAxisFormatter;
    ArrayList<Entry> values = new ArrayList<Entry>();
    ArrayList<Entry> valuesAgEx = new ArrayList<Entry>();
    EditLogsAdapter adapter;
    CustomTextView startTimePicker, endTimePicker, switchStatusBtn;
    EditText mDriverNotes, edtLocation;
    String dateSelected;
    DecimalFormat decimalFormatter = new DecimalFormat("00.00");
    String strName = "";
    CustomTextView txtUpdate, txtCancel;
    float selectedTime = 0.0f;
    int tableId = 0;
    int columnId = 0;
    ArrayList<Model> listViewModels = new ArrayList<Model>();
    DBLogs dblogs;
    float st, et;
    int totalShiftTime;
    long shiftTimeRemaining;
    String getLastStatus = "";
    int hoursAssigned, shiftHoursAssigned, shiftDrivingHoursAssigned, shiftDrivingHoursAssignedTmp;
    String lastStatus, noOfHours, shiftTotalHours, drivingTotalHours;
    boolean logsEdited = false;
    public String timeValue, dateValue, dateValueDB, currentStatus, startTime, endDate, endTime;
    String errorValue = "", errorStartTime = "";
    String[] errorValuearr = {};
    com.victor.loading.rotate.RotateLoading rotateLoading;
    int continousDrivingCounter = 0;
    int continusOffDutyCounter = 0;
    int continusSleeperBerthCounter = 0;
    int continusOnDutyCounter = 0;
    int continuous30MinuteBreakCounter = 0;
    int continuous34HourCounter = 0;
    int failureToTake30MinuteErrorCounter = 0;
    int OnDutyForMoreThan4HoursErrorCounter = 0;
    int OnDutyForMoreThan60HoursErrorCounter = 0;
    int continuousOffSleeperBerthCounter = 0;
    int continousDrivingCounterHos = 0;
    int edittedLogsShiftCount = 1, editedLogsWeekCount = 1;
    DecimalFormat formatterNew = new DecimalFormat("00.00");
    String errorWithDate = "", idValue, statusValue, startDateValue, endDateValue,  endTimeValue, shiftCountValue,
            errorHosValue, exemptionsValue, dateTimeValue = "", startDateTimeValue = "", engineHoursValue, odoReading,
            stateValue, cityValue, driverNotesValue = "", enteredLocationValue = "";
    String error = "";
    String firstDrivingStartTimeRecorded = "";
    String firstOnDutyOrDrivingStartTimeRecorded = "";
    int drivingcounter = 0, onDutyCounter = 0;
    int cnt = 0;
    int shiftCount = 0;
    Context context;
    String startDateOfTheFirstConsecutiveRecord = "";
    String startTimeOfTheFirstConsecutiveRecord = "";

    String startDateOfTheFirstConsecutiveRecordForOffSleeperBerth = "";
    String startTimeOfTheFirstConsecutiveRecordForOffSleeperBerth = "";

    long TotalOnDuty = 0, TotalThirtyMinuteBreak = 0,  TotalOffDuty = 0;
    private Menu menu;
    JSONArray errorsArray;
    int testCounter = 0;
    int  noOfDaysAssinged;
    long totalDutyHoursForLastSevenDays = 0;
    String msg = "", resp = "";
    ProgressDialog dialog;
    private boolean isInFront;
    int counter = 0;
    LineDataSet[] sets;
    ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();
    int startHourTimePicker = 0, startMinuteTimePicker = 0, endHourTimePicker = 0, endMinuteTimePicker = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_edit_status_page, null);
        addLayoutToContainer(v);
        context = this;
        dblogs = new DBLogs(this);
        dateSelected = getIntent().getStringExtra("dateSelected");

        noOfHours = SaveSharedPreference.getNoOfHours(this);
        hoursAssigned = Integer.parseInt(noOfHours);

        shiftTotalHours = SaveSharedPreference.getTotalShiftHours(this);
        shiftHoursAssigned = Integer.parseInt(shiftTotalHours);

        noOfDaysAssinged = Integer.parseInt(SaveSharedPreference.getNoOfDays(this));

        drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
        shiftDrivingHoursAssignedTmp = shiftDrivingHoursAssigned;
        System.out.println("Driving Hours Assigned --> "+shiftDrivingHoursAssigned);

        errorsArray = new JSONArray();

        lastStatus = SaveSharedPreference.getLastStatus(this);

        initView(v);
        RetrieveAllStatusesForGraph(this);
        //CalculateHos(this);
        //adapter = new EditLogsAdapter(this, R.mipmap.ic_launcher, listViewModels);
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
        if ("Passenger".equals(cargo_type))
        {
            totalShiftTime = 900;
        }
        else
        {
            totalShiftTime = 840;
        }

        mDriverNotes = findViewById(R.id.driverNotes);
        edtLocation = findViewById(R.id.edtLocation);

        final Cursor cursor = dblogs.getRecordToUpdatePerMinute();
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                tableId = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
            }
            cursor.close();
        }

        if (!BluetoothDeviceListActivity.bluetoothConnected)
        {
            lowerBanner.setVisibility(View.VISIBLE);
        }
        else
        {
            lowerBanner.setVisibility(View.GONE);
        }

        rotateLoading = (com.victor.loading.rotate.RotateLoading)view.findViewById(R.id.rotateLoading);
        //getError = (CustomTextView)findViewById(R.id.getError);
        //getError.setOnClickListener(this);
        switchStatusBtn = (CustomTextView) findViewById(R.id.switchStatusBtn);
        switchStatusBtn.setOnClickListener(this);
        endTimePicker = (CustomTextView) findViewById(R.id.endTimePicker);
        endTimePicker.setOnClickListener(this);
        startTimePicker = (CustomTextView) findViewById(R.id.startTimePicker);
        startTimePicker.setOnClickListener(this);
        txtUpdate = (CustomTextView) findViewById(R.id.txtUpdate);
        txtUpdate.setOnClickListener(this);
        txtCancel = (CustomTextView) findViewById(R.id.txtCancel);
        txtCancel.setOnClickListener(this);
        mChart = (LineChart) findViewById(R.id.chart1);
        //mChart.setOnChartValueSelectedListener(this);
        //mChart.setDrawGridBackground(false);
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


        mChart.setOnChartValueSelectedListener(new OnChartValueSelectedListener()
        {
            @Override
            public void onValueSelected(Entry e, Highlight h)
            {
                mChart.getXAxis().getValueFormatter().getFormattedValue(e.getX(), mChart.getXAxis());
                System.out.println("Values --> " + mChart.getXAxis().getValueFormatter().getFormattedValue(e.getX(), mChart.getXAxis()));
            }

            @Override
            public void onNothingSelected() {
            }
        });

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
            mChart.setData(new LineData());
            mChart.invalidate();
        }

        slider = (RangeSlider) findViewById(R.id.range_slider);

        int startTime = getIntent().getIntExtra("startTime", 0);
        int endTime = getIntent().getIntExtra("endTime", 0);

        st = getIntent().getFloatExtra("st", 0);
        et = getIntent().getFloatExtra("et", 0);

        try
        {
            SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
            SimpleDateFormat df2 = new SimpleDateFormat("yyyy-MM-dd");
            date = df2.format(format.parse(dateSelected));

        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }

        startTimeString = decimalFormatter.format(st);
        startTimeString = startTimeString.replace(".", ":");

        endTimeString = decimalFormatter.format(et);
        endTimeString = endTimeString.replace(".", ":");

        startTimePicker.setText("Start Time: " + decimalFormatter.format(st));
        endTimePicker.setText("End Time: " + decimalFormatter.format(et));

        System.out.println("StartTime --> " + startTime);
        System.out.println("EndTime --> " + endTime);
        slider.setRangeIndex(startTime, endTime);

        slider.setRangeChangeListener(new RangeSlider.OnRangeChangeListener()
        {
            @Override
            public void onRangeChange(RangeSlider rangeSlider, int leftPinIndex, int rightPinIndex)
            {
                int startHour = leftPinIndex / 60 % 24;
                int endHour = rightPinIndex / 60 % 24;

                int startMinute = leftPinIndex % 60;
                int endMinute = rightPinIndex % 60;

                startTimeTmp = String.format("%02d", startHour) + "." + String.format("%02d", startMinute);
                endTimeTmp = String.format("%02d", endHour) + "." + String.format("%02d", endMinute);

                startTimeData = date + " " + String.format("%02d", startHour) + ":" + String.format("%02d", startMinute) + ":00";
                endTimeData = date + " " + String.format("%02d", endHour) + ":" + String.format("%02d", endMinute) + ":00";

                startTimePicker.setText("Start Time: " + String.format("%02d", startHour) + ":" + String.format("%02d", startMinute));
                startHourTimePicker = Integer.parseInt(String.format("%02d", startHour));
                startMinuteTimePicker = Integer.parseInt(String.format("%02d", startMinute));

                endTimePicker.setText("End Time: " + String.format("%02d", endHour) + ":" + String.format("%02d", endMinute));
                endHourTimePicker = Integer.parseInt(String.format("%02d", endHour));
                endMinuteTimePicker = Integer.parseInt(String.format("%02d", endMinute));
            }
        });
    }

    public void endTimePickerMethod(View view)
    {
        String endTimeString = decimalFormatter.format(et);
        System.out.print("startTimeString--> "+endTimeString);
        SimpleDateFormat enTimeformatter = new SimpleDateFormat("HH.mm");
        Date edTime = null;
        try
        {
            edTime = enTimeformatter.parse(endTimeString);
        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }
        if (endHourTimePicker == 0)
            endHourTimePicker = edTime.getHours();

        if (endMinuteTimePicker == 0)
            endMinuteTimePicker = edTime.getMinutes();

        TimePickerDialog endTimePickerDialog;
        endTimePickerDialog = new TimePickerDialog(EditStatusPageActivity.this, new TimePickerDialog.OnTimeSetListener()
        {
            @Override
            public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute)
            {
                slider.moveRightThumbByIndexNew((selectedHour*60)+selectedMinute);
                endTimePicker.setText("Start Time: "+String.format("%02d", selectedHour)+":"+String.format("%02d", selectedMinute));
                endTimeTmp = String.format("%02d", selectedHour)+"."+String.format("%02d", selectedMinute);
                endTimeData = date + " " + String.format("%02d", selectedHour)+":"+String.format("%02d", selectedMinute) + ":00";
                endHourTimePicker = selectedHour;
                endMinuteTimePicker = selectedMinute;
            }
        }, endHourTimePicker, endMinuteTimePicker, true);
        endTimePickerDialog.setTitle("Select Time");
        endTimePickerDialog.show();
    }

    public void startTimePickerMethod(View view)
    {
        String startTimeString = decimalFormatter.format(st);
        System.out.print("startTimeString--> "+startTimeString);
        SimpleDateFormat formatter = new SimpleDateFormat("HH.mm");
        Date dTime = null;
        try
        {
            dTime = formatter.parse(startTimeString);
        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }
        if (startHourTimePicker == 0)
            startHourTimePicker = dTime.getHours();

        if (startMinuteTimePicker == 0)
            startMinuteTimePicker = dTime.getMinutes();

        TimePickerDialog mTimePicker;
        mTimePicker = new TimePickerDialog(EditStatusPageActivity.this, new TimePickerDialog.OnTimeSetListener()
        {
            @Override
            public void onTimeSet(TimePicker timePicker, int selectedHour, int selectedMinute)
            {
                slider.moveLeftThumbByIndexNew((selectedHour*60)+selectedMinute);
                startTimePicker.setText("Start Time: "+String.format("%02d", selectedHour)+":"+String.format("%02d", selectedMinute));
                startTimeTmp = String.format("%02d", selectedHour)+"."+String.format("%02d", selectedMinute);
                startTimeData = date + " " + String.format("%02d", selectedHour)+":"+String.format("%02d", selectedMinute) + ":00";
                startHourTimePicker = selectedHour;
                startMinuteTimePicker = selectedMinute;
            }
        }, startHourTimePicker, startMinuteTimePicker, true);
        mTimePicker.setTitle("Select Time");
        mTimePicker.show();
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

                if (!date.equals(dateSelected) && cnt == 1)
                {
                    startTime = "00.00";
                }


                if (status.equals("On Duty"))
                {
                    tmpYAxis = 0.5f;
                    values.add(new Entry(Float.valueOf(startTime), 0.5f));
                    System.out.println("On Duty Start Time " + startTime + " End Time " + endTime);
                }
                else if (status.equals("Sleep Berth"))
                {
                    tmpYAxis = 2.5f;
                    values.add(new Entry(Float.valueOf(startTime), 2.5f));
                    System.out.println("Sleep Berth Start Time " + startTime + " End Time " + endTime);
                }
                else if (status.equals("30 Minute Break"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    System.out.println("30 Minute Break Start Time " + startTime + " End Time " + endTime);
                }
                else if (status.equals("Driving"))
                {

                    tmpYAxis = 1.5f;
                    values.add(new Entry(Float.valueOf(startTime), 1.5f));
                    System.out.println("Driving Start Time " + startTime + " End Time " + endTime);
                }

                else if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                        || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                        || status.equals("Agricultural Exemption") || status.equals("Authorized Personal Use"))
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
                    System.out.println("Off Duty Start Time " + startTime + " End Time " + endTime);
                }
                else if (status.equals("34 HR Restart"))
                {
                    tmpYAxis = 3.5f;
                    values.add(new Entry(Float.valueOf(startTime), 3.5f));
                    System.out.println("34 HR Restart Start Time " + startTime + " End Time " + endTime);
                }

                if (cnt == getCount)
                {
                    if (!dateSelected.equals(GetCurrentDate()))
                    {
                        values.add(new Entry(1439f, tmpYAxis));
                    }
                    else
                    {
                        String endTimeTmp = GetCurrentTimeStringFormat();
                        String[] endTimeParts = endTimeTmp.split(Pattern.quote("."));
                        int endTimePartOne = Integer.valueOf(endTimeParts[0]);
                        int endTimePartTwo = Integer.valueOf(endTimeParts[1]);
                        endTimeTmp = String.valueOf((endTimePartOne*60)+endTimePartTwo);
                        values.add(new Entry(Float.valueOf(endTimeTmp), tmpYAxis));

                        //values.add(new Entry(Float.valueOf(GetCurrentTimeStringFormat()), tmpYAxis));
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
    public <T> void setDataOnView(T data) {

    }

    public long  CalculateTimeDifference(String startDate, String startTime, String endDate, String endTime)
    {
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

    @Override
    public void onClick(View view)
    {
        switch (view.getId()) {
            case R.id.switchStatusBtn:

                AlertDialog.Builder builderSingle = new AlertDialog.Builder(EditStatusPageActivity.this);
                builderSingle.setTitle("Switch Status");
                final ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(EditStatusPageActivity.this, android.R.layout.select_dialog_singlechoice);
                arrayAdapter.add("Off Duty");
                arrayAdapter.add("Sleep Berth");
                arrayAdapter.add("Driving");
                arrayAdapter.add("On Duty");

                builderSingle.setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });

                builderSingle.setAdapter(arrayAdapter, new DialogInterface.OnClickListener()
                {
                    @Override
                    public void onClick(DialogInterface dialog, int which)
                    {
                        strName = arrayAdapter.getItem(which);
                        switchStatusBtn.setText(strName);
                    }
                });
                builderSingle.show();
                break;

            case R.id.txtUpdate:

                if (mDriverNotes.getText().toString().trim() != null)
                {
                    driverNotesValue = mDriverNotes.getText().toString().trim(); //new
                    if (driverNotesValue.length() > 59)
                    {
                        driverNotesValue = driverNotesValue.substring(0,59);
                    }
                }

                if (edtLocation.getText().toString().trim() != null)
                {
                    enteredLocationValue = edtLocation.getText().toString().trim(); //new
                    if (enteredLocationValue.length() == 0)
                    {
                        enteredLocationValue = "not mentioned";
                    }
                    if (enteredLocationValue.length()>0 && enteredLocationValue.length()<5)
                    {
                        enteredLocationValue = enteredLocationValue+"     ";
                        enteredLocationValue = enteredLocationValue.substring(0,5);
                    }
                    else
                    {
                        if (enteredLocationValue.length() > 59)
                        {
                            enteredLocationValue = enteredLocationValue.substring(0,59);
                        }
                    }
                }

                if(("".equals(driverNotesValue)||driverNotesValue.matches("[a-zA-Z0-9 ]*"))
                        && ("".equals(enteredLocationValue) || enteredLocationValue.matches("[a-zA-Z0-9 ]*")))
                {
                    final Cursor newCursor = dblogs.getRecordToUpdatePerMinute();
                    String currentStartTime = "";

                    while (newCursor.moveToNext())
                    {
                        currentStartTime = newCursor.getString(newCursor.getColumnIndex("start_date_time"));
                    }
                    if (!"".equals(strName))
                    {
                        errorsArray = new JSONArray();
                        //if (!GetCurrentDate().equals(dateSelected))//remove todays date check
                        //{
                        if (startTimeData.equals(""))
                        {
                            startTimeTmp = decimalFormatter.format(st);
                            startTimeData = date + " " + startTimeString + ":00";
                        }

                        if (endTimeData.equals(""))
                        {
                            endTimeTmp = decimalFormatter.format(et);
                            endTimeData = date + " " + endTimeString + ":00";
                        }


                        if (!startTimeData.equals(currentStartTime))
                        {
                            // get current record start time == startTimeData; then block this edit
                            //else do edit
                            //
                            Cursor cursor = dblogs.getRecordsFromRangeOfDate(startTimeData, endTimeData);
                            if (cursor.getCount() != 0)
                            {
                                String[] statusArray = new String[cursor.getCount()];
                                String[] startTimeArray = new String[cursor.getCount()];
                                String[] endTimeArray = new String[cursor.getCount()];
                                String[] idstatusArray= new String[cursor.getCount()];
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

                                        statusArray[cursor.getPosition()] = status;
                                        startTimeArray[cursor.getPosition()] = startTime;
                                        endTimeArray[cursor.getPosition()] = endTime;
                                        idstatusArray[cursor.getPosition()] = id;


                                    }
                                }
                                cursor.close();

                                if (statusArray.length > 1)
                                {
                                    Toast.makeText(EditStatusPageActivity.this, "You Can only modify a single status or a straight line", Toast.LENGTH_SHORT).show();
                                }
                                else if (statusArray[0].equals("Driving")) // Uncomment
                                {
                                    Toast.makeText(EditStatusPageActivity.this, "Driving Cannot be edited", Toast.LENGTH_SHORT).show();
                                }
                                else if (statusArray.length == 1)
                                {
                                    dblogs.cleanErrorAndExemptionsColumn();
                                    dblogs.cleanErrorAndExemptionsColumnInActivityTable();
                                    dblogs.cleanErrorAndExemptionsColumnInEditActivityTable();

                                    if (startTimeArray[0].equals(startTimeTmp) && endTimeArray[0].equals(endTimeTmp))
                                    {
                                        System.out.println("Start and End Time are Same");
                                        dblogs.updateStatusOnly(Integer.valueOf(id), strName, driverNotesValue, enteredLocationValue);
                                        driverNotesValue = "";
                                        enteredLocationValue = "";
                                        BeginEditing editing = new BeginEditing();
                                        editing.execute();
                                        updateEditedLogsOnServer("8", strName, startTimeData, endTimeData);

                                    }
                                    else if (startTimeArray[0].equals(startTimeTmp)) { // if start time remains same
                                        System.out.println("End Time Only Changed");
                                        if (dblogs.splitStartRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName,driverNotesValue, enteredLocationValue))
                                        {
                                            driverNotesValue = "";
                                            enteredLocationValue = ""; //new
                                            BeginEditing editing = new BeginEditing();
                                            editing.execute();
                                            updateEditedLogsOnServer("8", strName, startTimeData, endTimeData);

                                        }
                                        else
                                        {
                                            Toast.makeText(context, "You can only modify a single status or a straight line", Toast.LENGTH_LONG).show();
                                            //ShowMessage("You can only modify a single status or a straight line",context);
                                        }
                                    }
                                    else if (endTimeArray[0].equals(endTimeTmp)) { // if end time remains same
                                        System.out.println("Start Time Only Changed");
                                        if (dblogs.splitEndRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName, driverNotesValue, enteredLocationValue))
                                        {
                                            driverNotesValue = "";
                                            enteredLocationValue = ""; //new
                                            BeginEditing editing = new BeginEditing();
                                            editing.execute();
                                            updateEditedLogsOnServer("8", strName, startTimeData, endTimeData);
                                        }
                                        else
                                        {
                                            Toast.makeText(context, "You can only modify a single status or a straight line", Toast.LENGTH_LONG).show();
                                            //ShowMessage("You can only modify a single status or a straight line",context);
                                        }
                                    }
                                    else
                                    {
                                        System.out.println("split condition");
                                        if (dblogs.splitMiddleRecord(startTimeData, endTimeData, startTimeTmp, endTimeTmp, strName, driverNotesValue, enteredLocationValue))
                                        {
                                            driverNotesValue = "";
                                            BeginEditing editing = new BeginEditing();
                                            editing.execute();
                                            updateEditedLogsOnServer("8", strName, startTimeData, endTimeData);
                                        }
                                        else
                                        {
                                            Toast.makeText(context, "You can only modify a single status or a straight line", Toast.LENGTH_LONG).show();
                                            //ShowMessage("You can only modify a single status or a straight line",context);
                                        }
                                    }
                                }
                            }
                            else
                            {
                                Toast.makeText(context, "You can only modify a single status or a straight line", Toast.LENGTH_LONG).show();
                                //ShowMessage("You can only modify a single status or a straight line",context);
                            }
                        }
                        else
                        {
                            Toast.makeText(EditStatusPageActivity.this, "You Cannot Edit Today's Current Status", Toast.LENGTH_LONG).show();
                        }



                    }
                    else
                    {
                        Toast.makeText(this,"Please select status from list.",Toast.LENGTH_SHORT).show();
                    }
                }
                else
                {
                    Toast.makeText(context, "Special characters are not allowed in comments", Toast.LENGTH_SHORT).show();
                }
                break;
            case R.id.txtCancel:
                break;

            /*case R.id.getError:
                //totalOffDutyHours = 0;
                //totalOnDutyHours = 0;
                //totalShiftHours = 0; // changed
                //totalDrivingHours =0; // changed
                break;*/

            case R.id.startTimePicker:
                startTimePickerMethod(startTimePicker);
                break;

            case R.id.endTimePicker:
                endTimePickerMethod(endTimePicker);
                break;
        }
    }

    public void errorChangeCodeFor7days(){


        //weekcount
        String wkcnt=dblogs.getMaxweekCount();
        int cnt=0;
        if (wkcnt != null)
        {
            cnt=Integer.parseInt(wkcnt);

        }

        while (cnt!=(cnt-2)){
            if(cnt==0)
            {
                return;
            }else {
                totalDutyHoursForLastSevenDays = 0;
                final Cursor lastSevenDaysOnDutyAndDrivingRecordsCursor = dblogs.getLastSevenDaysOnDutyAndDrivingRecords(GetCurrentDateForDB() + " 23:59:00", cnt, noOfDaysAssinged - 1);
                if (lastSevenDaysOnDutyAndDrivingRecordsCursor != null) {
                    while (lastSevenDaysOnDutyAndDrivingRecordsCursor.moveToNext())
                    {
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

    public class BeginEditing extends AsyncTask<Void, Void, Void>
    {

        @Override
        protected void onPreExecute()
        {
            // Runs on UI thread
            EditStatusPageActivity.this.runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    //rotateLoading.start();
                    dialog = new ProgressDialog(EditStatusPageActivity.this);
                    dialog.setCancelable(false);
                    dialog.setMessage("Updating edited logs onto the server...");
                    dialog.show();
                }
            });
        }

        @Override
        protected Void doInBackground(Void... voids)
        {
            GetDataAfterEditLogs();
            return null;
        }

        @Override
        protected void onPostExecute(Void res)
        {
            // Runs on the UI thread
            EditStatusPageActivity.this.runOnUiThread(new Runnable() {
                @Override
                public void run()
                {
                    /*if (dialog.isShowing())
                    {
                        dialog.dismiss();
                    }*/
                    //rotateLoading.stop();
                }
            });
        }
    }

    public void GetDataAfterEditLogs()
    {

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

        totalShiftHours = 0;
        totalShiftHoursForWholeWeek = 0;
        longestOffDutyHoursForEditLogs = 0;
        drivingcounter = 0;
        onDutyCounter = 0;
        cnt = 0;
        edittedLogsShiftCount = 1;
        editedLogsWeekCount = 1;
        TotalOnDuty = 0;
        TotalThirtyMinuteBreak = 0;
        TotalOffDuty = 0;
        totalDutyHoursForLastSevenDaysGlobal = 0;
        totalDutyHoursForLastSevenDays = 0;

        SaveSharedPreference.DayCounter(EditStatusPageActivity.this, 1);
        SaveSharedPreference.WeekCounter(EditStatusPageActivity.this, 1);
        final Cursor cursor = dblogs.getSortedRecordsAsPerDateAfterEdit();
        //System.out.println("getSortedRecordsAsPerDateAfterEdit --> "+cursorToString(cursor));
        errorChangeCodeFor7days();
        for (int i = 0; i <= cursor.getCount(); i++)
        {
            if( cursor != null)
            {
                while (cursor.moveToNext())
                {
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
                    String current_week_count = cursor.getString(cursor.getColumnIndex("week_count"));


                    dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));
                    dblogs.updateWeeklyShiftCount(columnId, String.valueOf(editedLogsWeekCount));

                    CalculateHosAfterEditingLogs(idValue, endDateTimeForDB, status, startDate, endDate, startTime,
                            endTime, start_date_time, current_shift_count, current_week_count);
                    //CheckForHosErrors(idValue, status);
                }
            }
        }
        System.out.println("cursor size --> "+cursor.getCount());
        cursor.close();

        CallErrorUploadingAPI();

    }

    public void CalculateHosAfterEditingLogs(String idValue, String endDateTimeForDB, String status, String startDate, String endDate,
                                             String startTime, String endTime, String start_date_time, String current_shift_count,
                                             String current_week_count)
    {

        if (status.equals("On Duty"))
        {
            continousDrivingCounter = 0;
            continusOffDutyCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous30MinuteBreakCounter = 0;
            continuous34HourCounter = 0;
            continuousOffSleeperBerthCounter = 0;
            //longestOffDutyHour = 0;

            if (continusOnDutyCounter == 0)
            {
                onDutyDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += onDutyDiff; // moved
            }
            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOnDuty += diff;
            totalShiftHoursForWholeWeek += diff;
            totalOnDutyHours += diff;

            final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null)
            {
                while (previousRecordCursor.moveToNext())
                {
                    String status1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("On Duty".equals(status1))
                    {
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (continusOnDutyCounter == 1)
                        {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        longestOnDutyForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                        //totalShiftHours += longestOnDutyForEditLogs; // moved
                        System.out.print("longestOnDutyForEditLogs --> "+longestOnDutyForEditLogs);
                        //longestOnDuty = longestOnDutyForEditLogs;

                    }
                }
                previousRecordCursor.close();
            }



            if (onDutyDiff > longestOnDuty)
            {
                longestOnDuty = onDutyDiff;
            }
            if (continusOnDutyCounter > 0)
            {
                if (longestOnDutyForEditLogs > longestOnDuty)
                {
                    longestOnDuty = longestOnDutyForEditLogs;
                }
            }
            continusOnDutyCounter++;



            longestOffDutyPlusSleeperBerth = 0;
            continuousOffSleeperBerthCounter = 0;
            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
            offDutyPlusSleeperBerth = 0;
            startDateOfTheFirstConsecutiveRecordForOffSleeperBerth = "";
            startTimeOfTheFirstConsecutiveRecordForOffSleeperBerth = "";
        }
        else if (status.equals("Sleep Berth"))
        {
            continusOnDutyCounter = 0;
            continousDrivingCounter = 0;
            continusOffDutyCounter = 0;
            continuous30MinuteBreakCounter = 0;
            continuous34HourCounter = 0;

            if (continusSleeperBerthCounter == 0)
            {
                sleeperBerthDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += sleeperBerthDiff; //Moved
                //totalOffDutyHours += sleeperBerthDiff; //Moved
            }
            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOffDuty += diff;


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

                        longestSleeperBerthCounterForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                        System.out.print("longestSleeperBerthCounterForEditLogs --> "+longestSleeperBerthCounterForEditLogs);
                        //totalShiftHours += sleeperBerthDiff; //Moved
                        //totalOffDutyHours += sleeperBerthDiff; //Moved
                        //longestSleeperBerthHour = longestSleeperBerthCounterForEditLogs;

                    }
                }
                previousRecordCursor.close();
            }



            if (sleeperBerthDiff > longestSleeperBerthHour)
            {
                longestSleeperBerthHour = sleeperBerthDiff;
                longestSleeperBerthHourForSingleShift = sleeperBerthDiff;
                longestSleeperBerthCounterForEditLogs = sleeperBerthDiff;
            }

            if (continusSleeperBerthCounter > 0)
            {
                if (longestSleeperBerthCounterForEditLogs > longestSleeperBerthHour)
                {
                    longestSleeperBerthHourForSingleShift = longestSleeperBerthCounterForEditLogs;
                    longestSleeperBerthHour = longestSleeperBerthCounterForEditLogs;
                }
            }

            totalLongestOffDuty += longestSleeperBerthHourForSingleShift;

            if (longestSleeperBerthHour > 120)
            {
                if (!"Passenger".equals(cargo_type))
                {
                    SaveSharedPreference.MinTwoHourSleeperBerth(EditStatusPageActivity.this, true);
                }
            }

            continusSleeperBerthCounter++;
            DriverStatusActivity.longestSleeperBerthHour = 0;
            DriverStatusActivity.longestSleeperBerthHourForSingleShift = 0;

            CalculateOffSleeperBerth(status, idValue, endDateTimeForDB, startDate, startTime, endDate, endTime);
        }
        else if (status.equals("30 Minute Break"))
        {
            continusOnDutyCounter = 0;
            continousDrivingCounter = 0;
            continusOffDutyCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous34HourCounter = 0;
            continuousOffSleeperBerthCounter = 0;

            if (continuous30MinuteBreakCounter == 0)
            {
                timeDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += timeDiff; //moved
                //totalOffDutyHours += timeDiff; //moved
            }
            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOffDuty += diff;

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

                        longestSleeperBerthCounterForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                        System.out.print("longestSleeperBerthCounterForEditLogs --> "+longestSleeperBerthCounterForEditLogs);
                        //totalShiftHours += longestSleeperBerthCounterForEditLogs;
                        //totalOffDutyHours += longestSleeperBerthCounterForEditLogs;
                        //longestSleeperBerthHour = longestSleeperBerthCounterForEditLogs;

                    }
                    previousRecordCursor.close();
                }
            }

            TotalThirtyMinuteBreak += timeDiff;


            if (timeDiff > breakHours)
            {
                breakHours = timeDiff;
            }

            if (continuous30MinuteBreakCounter > 0)
            {
                // if this counter is true then only assigns longest consecutive hrs
                breakHours = longestSleeperBerthCounterForEditLogs;
            }

            if (breakHours >= 30)
            {
                TotalThirtyMinuteBreak = breakHours;
            }

            continuous30MinuteBreakCounter++;
            DriverStatusActivity.breakHours = 0;

            longestOffDutyPlusSleeperBerth = 0;
            continuousOffSleeperBerthCounter = 0;
            LongestOffSleeperBerthHourForConsecutiveRecords = 0;
//                    longestOffDutyPlusSleeperBerthForSingleShift = 0;
            offDutyPlusSleeperBerth = 0;
            startDateOfTheFirstConsecutiveRecordForOffSleeperBerth = "";
            startTimeOfTheFirstConsecutiveRecordForOffSleeperBerth = "";
        }
        else if (status.equals("Driving"))
        {
            continusOffDutyCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous30MinuteBreakCounter = 0;
            continuous34HourCounter = 0;
            continuousOffSleeperBerthCounter = 0;

            if (continousDrivingCounter == 0)
            {
                drivingHourDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalDrivingHours += drivingHourDiff;// moved
                //totalShiftHours += drivingHourDiff; // moved
            }

            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOnDuty += diff;
            totalShiftHoursForWholeWeek += diff;
            totalDrivingHours += diff;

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

                        if (continousDrivingCounter == 1)
                        {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }
                        longestDrivingHoursForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord,startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                        //totalDrivingHours += longestDrivingHoursForEditLogs; // moved
                        //totalShiftHours += longestDrivingHoursForEditLogs; // moved
                        System.out.print("longestDrivingHoursForEditLogs --> "+longestDrivingHoursForEditLogs);
                        //longestDrivingHours = longestDrivingHoursForEditLogs;

                    }
                }

                previousRecordCursor.close();
            }


            //TotalDriving += drivingHourDiff;

            if (drivingHourDiff > longestDrivingHours)
            {
                longestDrivingHours = drivingHourDiff;
            }
            if (continousDrivingCounter > 0)
            {
                if (longestDrivingHoursForEditLogs > longestDrivingHours)
                {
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
            startDateOfTheFirstConsecutiveRecordForOffSleeperBerth = "";
            startTimeOfTheFirstConsecutiveRecordForOffSleeperBerth = "";

            System.out.println("totalDrivingHours after edit --> "+totalDrivingHours);
            System.out.println("columnId --> "+idValue);
            System.out.println("longestDrivingHours --> "+longestDrivingHours);
        }
        else if (status.equals("Off Duty"))
        {
            continusOnDutyCounter = 0;
            continousDrivingCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous30MinuteBreakCounter = 0;
            continuous34HourCounter = 0;

            if (continusOffDutyCounter == 0)
            {
                offDutyHourDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += offDutyHourDiff; //Moved
                //totalOffDutyHours += offDutyHourDiff; //Moved
            }

            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOffDuty += diff;
            totalOffDutyHours += diff;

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

                        longestOffDutyHoursForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                        System.out.print("longestOffDutyHoursForEditLogs --> "+longestOffDutyHoursForEditLogs);
                        //totalShiftHours += longestOffDutyHoursForEditLogs; //Moved
                        //totalOffDutyHours += longestOffDutyHoursForEditLogs; //Moved
                        //longestOffDutyHour = longestOffDutyHoursForEditLogs;

                    }
                }

                previousRecordCursor.close();
            }



            if (offDutyHourDiff > longestOffDutyHour)
            {
                longestOffDutyHour = offDutyHourDiff;
                longestOffDutyHourForSingleShift = offDutyHourDiff;
            }
            if (continusOffDutyCounter > 0)
            {
                // if this counter is true then only assigns longest consecutive hrs
                if (longestOffDutyHoursForEditLogs > longestOffDutyHour)
                {
                    longestOffDutyHourForSingleShift = longestOffDutyHoursForEditLogs;
                    longestOffDutyHour = longestOffDutyHoursForEditLogs;
                }
            }

            totalLongestOffDuty += longestOffDutyHourForSingleShift;

            if (longestOffDutyHour > 120)
            {
                if (!"Passenger".equals(cargo_type))
                {
                    SaveSharedPreference.MinTwoHoursOffDuty(EditStatusPageActivity.this, true);
                }
            }

            continusOffDutyCounter++;
            DriverStatusActivity.longestOffDutyHour = 0;
            DriverStatusActivity.longestOffDutyHourForSingleShift = 0;

            CalculateOffSleeperBerth(status, idValue, endDateTimeForDB, startDate, startTime, endDate, endTime);
        }

        else if (status.equals("34 HR Restart"))
        {
            continusOnDutyCounter = 0;
            continousDrivingCounter = 0;
            continusOffDutyCounter = 0;
            continusSleeperBerthCounter = 0;
            continuous30MinuteBreakCounter = 0;

            if (continuous34HourCounter == 0)
            {
                thirtyFourHourtimeDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
                //totalShiftHours += thirtyFourHourtimeDiff; //moved
            }
            long diff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalOffDuty += diff;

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

                        if (continuous34HourCounter == 1)
                        {
                            startDateOfTheFirstConsecutiveRecord = startDate1;
                            startTimeOfTheFirstConsecutiveRecord = startTime1;
                        }

                        longest34HourResetForEditLogs = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecord, startTimeOfTheFirstConsecutiveRecord, endDate,endTime);
                        //System.out.print("longest34HourResetForEditLogs --> "+longest34HourResetForEditLogs);
                        //totalShiftHours += longest34HourResetForEditLogs; //moved

                    }
                }
                previousRecordCursor.close();
            }



            if (thirtyFourHourtimeDiff > thirtyFourHourRestart)
            {
                thirtyFourHourRestart = thirtyFourHourtimeDiff;
            }

            if (continuous34HourCounter > 0)
            {
                // if this counter is true then only assigns longest consecutive hrs
                if (longest34HourResetForEditLogs > thirtyFourHourRestart)
                {
                    thirtyFourHourRestart = longest34HourResetForEditLogs;
                }
            }
            continuous34HourCounter++;
        }



        //dblogs.close();


        //totalShiftHoursForWholeWeek += totalDrivingHours+totalOnDutyHours;
        if ("Passenger".equals(cargo_type))
        {
            totalShiftHours = totalDrivingHours+totalOnDutyHours;
        }
        else
        {
            totalShiftHours = totalDrivingHours+totalOnDutyHours+TotalOffDuty;
        }

        System.out.println("--------------------------Edit Status Page----------------------------");
        System.out.println("totalShiftHours  ---> "+totalShiftHours);
        System.out.println("ShiftCount  ---> "+current_shift_count);
        System.out.println("WeekCount  ---> "+editedLogsWeekCount);
        System.out.println("totalShiftHoursForWholeWeek  ---> "+totalShiftHoursForWholeWeek);
        System.out.println("Longest Sleep Berth ---> "+longestSleeperBerthHour);
        //System.out.println("Longest Driving ---> "+longestDrivingHours);
        System.out.println("Longest off Duty ---> "+longestOffDutyHour);
        System.out.println("Longest 30 Minute Break ---> "+breakHours);
        System.out.println("Longest 34 Hour ---> "+thirtyFourHourRestart);

        CheckForHosErrors(idValue, status, current_shift_count, endDateTimeForDB);

    }



    public void CheckForHosErrors(String idValue, String status, String current_shift_count, String endDateTimeForDB)
    {
        System.out.println("CheckForHosErrors --> "+totalDrivingHours);

        if ("Passenger".equals(cargo_type)) // For Passenger carrying vehicles
        {
            if (CheckForCurrentExemptionForCurrentShift(current_shift_count, "Adverse Condition"))
            {
                Toast.makeText(this, "Adverse Condition exemption Added", Toast.LENGTH_SHORT).show();
                //dblogs.updateExemptionName(Integer.valueOf(idValue), "Adverse Conditions");
                shiftDrivingHoursAssigned = shiftDrivingHoursAssignedTmp + 2;
                SaveSharedPreference.AdverseExemptionsTaken(context, true, shiftDrivingHoursAssigned);
            }
            else
            {
                shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
            }

            GetLastStatusFromDatabase(EditStatusPageActivity.this);



            if (CheckForCurrentExemptionForCurrentShift(current_shift_count,"16 Hour Short Haul Exception"))
            {
                if ("Passenger".equals(cargo_type))
                {
                    totalShiftTime = 900+120;
                }
                else
                {
                    totalShiftTime = 840+120;
                }
            }
            else
            {
                if ("Passenger".equals(cargo_type))
                {
                    totalShiftTime = 900;
                }
                else
                {
                    totalShiftTime = 840;
                }
            }

            if(totalShiftHours > totalShiftTime)
            {
                System.out.println("Reset Daily Cycle, from edit status page totalShiftHours > totalShiftTime");
                if (!("Sleep Berth".equals(status))
                        && !("Off Duty".equals(status))
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status)))
                {
                    if ((longestOffDutyHour >= 480) || (longestOffDutyPlusSleeperBerthForSingleShift >= 480))
                    {
                        testCounter = 0;
                        /*if (longestOffDutyHourForSingleShift > 600)
                        {
                            longestOffDutyHourForSingleShift = 0;
                        }*/

                        if (longestOffDutyHoursForEditLogs >= 480)
                        {
                            longestOffDutyHoursForEditLogs = 0;
                        }

                        //if (longestSleeperBerthHourForSingleShift > 600)
                        {
                            longestSleeperBerthHourForSingleShift = 0;
                        }
                        totalLongestOffDuty = 0;

                        if (longestSleeperBerthCounterForEditLogs >= 480)
                        {
                            longestSleeperBerthCounterForEditLogs = 0;
                        }
                        longestDrivingHoursForEditLogs = 0;

                        System.out.println("starting new trip, from edit status page");
                        //int cnt = SaveSharedPreference.getDayCount(EditStatusPageActivity.this);
                        ++edittedLogsShiftCount;
                        SaveSharedPreference.DayCounter(EditStatusPageActivity.this, edittedLogsShiftCount);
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

                        SaveSharedPreference.HundredMileRadius(EditStatusPageActivity.this, false);//Reset Hundred Mile Status id selected
                        dblogs.updateStatusTable(1, "true");
                        System.out.println("Updated value to True total shift > 14 hrs");
                        //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                        if (hosErrorId.equals("1") || hosErrorId.equals("4") ||hosErrorId.equals("5") ||hosErrorId.equals("6")||hosErrorId.equals("7"))
                        {
                            hosErrorId = "0";
                        }

                        errorValuearr = new String[]{};;
                        errorValue = "";
                        error = "";

                        SaveSharedPreference.FourteenSixteenHoursError(EditStatusPageActivity.this, false);
                        SaveSharedPreference.ThirtyMinuteBreakError(EditStatusPageActivity.this, false);
                        SaveSharedPreference.DrivingOverElevenHours(EditStatusPageActivity.this, false);

                        SaveSharedPreference.MinTwoHoursOffDuty(EditStatusPageActivity.this, false);
                        SaveSharedPreference.MinTwoHourSleeperBerth(EditStatusPageActivity.this, false);
                        SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, false);

                        drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
                        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);

                        //SaveSharedPreference.AdverseExemptionsEnabled(EditStatusPageActivity.this, false);

                    }

                    else if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency"))
                    {
                        if ("Driving".equals(status) || "On Duty".equals(status))
                        {
                            //if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "16 Hour Short Haul Exception"))
                            //{
                            System.out.println(errorValue+", On duty for more than 14/16 hours");
                            hosErrorId = "7";
                            System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                            UpdateErrorIfNotPresent("On Duty for more than "+shiftHoursAssigned+" Hours", hosErrorId, Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                            SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, true);
                            //}

                        }
                    }
                    else
                    {
                        if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency"))//Changed
                        {
                            SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, true);
                        }
                    }

                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB))))
                {
                    TotalOnDuty = 0;
                    TotalOffDuty = 0;
                    if (continousDrivingCounter == 0)
                    {
                        totalDrivingHours = 0;
                        longestDrivingHours = 0;
                    }
                    if (continusOnDutyCounter == 0)
                    {
                        totalOnDutyHours = 0;
                    }
                    //longestOffDutyHourForSingleShift = 0;
                }
            }

            else if ((longestOffDutyHour >= 480) || (longestOffDutyPlusSleeperBerthForSingleShift >= 480))
            {
                System.out.println("Reset Daily Cycle, after 600 minutes");
                if (!("Sleep Berth".equals(status)) && !("Off Duty".equals(status))
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status)))
                {
                    testCounter = 0;
                    //if (SaveSharedPreference.getStatusChanged(EditStatusPageActivity.this))
                    {
                    /*if (longestOffDutyHourForSingleShift > 600)
                    {
                        longestOffDutyHourForSingleShift = 0;
                    }*/

                        if (longestOffDutyHoursForEditLogs >= 480)
                        {
                            longestOffDutyHoursForEditLogs = 0;
                        }

                        //if (longestSleeperBerthHourForSingleShift > 600)
                        {
                            longestSleeperBerthHourForSingleShift = 0;
                        }
                        totalLongestOffDuty = 0;

                        if (longestSleeperBerthCounterForEditLogs >= 480)
                        {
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
                        //int cnt = SaveSharedPreference.getDayCount(EditStatusPageActivity.this);
                        ++edittedLogsShiftCount;
                        SaveSharedPreference.DayCounter(EditStatusPageActivity.this, edittedLogsShiftCount);
                        dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));
                        if(exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions"))
                        {
                            exemptionSelected = "0";
                        }
                        totalShiftHours = 0;
                        //totalDrivingHours = 0;
                        //totalOffDutyHours = 0;
                        errorValuearr = new String[]{};
                        errorValue = "";
                        error = "";

                        System.out.println("Reset Total Shift to zero from else if");
                        SaveSharedPreference.MinTwoHoursOffDuty(EditStatusPageActivity.this, false);
                        SaveSharedPreference.MinTwoHourSleeperBerth(EditStatusPageActivity.this, false);
                        //SaveSharedPreference.StatusChanged(EditStatusPageActivity.this, false);
                    }
                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB))))
                {
                    TotalOnDuty = 0;
                    TotalOffDuty = 0;
                    if (continousDrivingCounter == 0)
                    {
                        totalDrivingHours = 0;
                        longestDrivingHours = 0;
                    }
                    if (continusOnDutyCounter == 0)
                    {
                        totalOnDutyHours = 0;
                    }

                    //longestOffDutyHourForSingleShift = 0;
                }
            }

            if (totalDrivingHours > (shiftDrivingHoursAssigned*60))
            {
                //if ("Off Duty".equals(status)||"Driving".equals(status))
                if ("Driving".equals(status))
                {
                    System.out.println(errorValue+", Driving over the "+ shiftDrivingHoursAssigned +" Hours Limit");

                    List<String> list = Arrays.asList(hosErrorId.split(","));

                    if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                    {
                        hosErrorId = "6";
                        SaveSharedPreference.SaveAllTheErrors(context, hosErrorId);
                    }
                    else if (list.contains("6") || ("6").equals(hosErrorId))
                    {
                        System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                    }
                    else
                    {
                        hosErrorId = hosErrorId+",6";
                        SaveSharedPreference.SaveAllTheErrors(context, hosErrorId);
                    }


                    System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                    UpdateErrorIfNotPresent("Driving over the "+ shiftDrivingHoursAssigned +" Hours Limit", hosErrorId,Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                    SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, true);
                }
            }
        }
        else // For Property carrying vehicles
        {
            if (CheckForCurrentExemptionForCurrentShift(current_shift_count, "Adverse Condition"))
            {
                //Toast.makeText(this, "Adverse Condition exemption Added", Toast.LENGTH_SHORT).show();
                //dblogs.updateExemptionName(Integer.valueOf(idValue), "Adverse Conditions");
                //shiftDrivingHoursAssigned = shiftDrivingHoursAssignedTmp + 2;//Before Covid19
                shiftDrivingHoursAssigned = shiftDrivingHoursAssignedTmp + 4;//After Covid19
                SaveSharedPreference.AdverseExemptionsTaken(context, true, shiftDrivingHoursAssigned);
            }
            else
            {
                shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
            }

            GetLastStatusFromDatabase(EditStatusPageActivity.this);



            if (CheckForCurrentExemptionForCurrentShift(current_shift_count,"16 Hour Short Haul Exception"))
            {
                if ("Passenger".equals(cargo_type))
                {
                    totalShiftTime = 900+120;
                }
                else
                {
                    totalShiftTime = 840+120;
                }

            }
            else
            {
                if ("Passenger".equals(cargo_type))
                {
                    totalShiftTime = 900;
                }
                else
                {
                    totalShiftTime = 840;
                }

            }

            //if (longestOffDutyHour > 2040 || thirtyFourHourRestart > 2040 || longestOffDutyHour+longestSleeperBerthHour > 2040)
            if (longestOffDutyHour > 2040 || thirtyFourHourRestart > 2040 || longestOffDutyPlusSleeperBerthForSingleShift > 2040)
            {
                System.out.println("Reset Weekly Cycle, from edit status page 2040");

                //if (testCounter == 0)
                //{
                if (!("Sleep Berth".equals(status))
                        && !("Off Duty".equals(status)
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status))))
                {
                    System.out.println("Reset Weekly Cycle, from edit status page");
                    SaveSharedPreference.SixteenHourHaul(EditStatusPageActivity.this, false); // for resetting 16 hour haul exemption if taken
                    drivingHourDiff=0;
                    offDutyHourDiff = 0;
                    //totalDrivingHours = 0;
                    sleeperBerthHourDiff = 0;
                    //longestDrivingHours = 0;
                    longestDrivingHoursForEditLogs = 0;
                    //totalOnDutyHours = 0;
                    //totalOffDutyHours = 0;
                    sleeperBerthDiff=0;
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
                    if(exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions") || exemptionSelected.equals("16 Hour Short Haul Exception"))
                    {
                        exemptionSelected = "0";
                    }
                    SaveSharedPreference.FourteenSixteenHoursError(EditStatusPageActivity.this, false);
                    SaveSharedPreference.SixtySevntyHourError(EditStatusPageActivity.this, false);
                    SaveSharedPreference.SevenEightDaysError(EditStatusPageActivity.this, false);
                    SaveSharedPreference.ThirtyMinuteBreakError(EditStatusPageActivity.this, false);
                    SaveSharedPreference.DrivingOverElevenHours(EditStatusPageActivity.this, false);

                    System.out.println("starting new Week");

                    ++editedLogsWeekCount;
                    SaveSharedPreference.WeekCounter(EditStatusPageActivity.this, editedLogsWeekCount);
                    dblogs.updateWeeklyShiftCount(columnId, String.valueOf(editedLogsWeekCount));

                    ++edittedLogsShiftCount;
                    SaveSharedPreference.DayCounter(EditStatusPageActivity.this, edittedLogsShiftCount);
                    dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));

                    OnDutyForMoreThan4HoursErrorCounter = 0;
                    OnDutyForMoreThan60HoursErrorCounter = 0;
                    failureToTake30MinuteErrorCounter = 0;

                    errorValuearr = new String[]{};
                    errorValue = "";
                    error = "";
                    //totalShiftHours = 0;

                    //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                    SaveSharedPreference.MinTwoHoursOffDuty(EditStatusPageActivity.this, false);
                    SaveSharedPreference.MinTwoHourSleeperBerth(EditStatusPageActivity.this, false);
                    SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, false);

                    drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
                    shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);
                    //SaveSharedPreference.AdverseExemptionsEnabled(EditStatusPageActivity.this, false);
                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB))))
                {
                    if (testCounter == 0)
                    {
                        TotalOnDuty = 0;
                        TotalOffDuty = 0;
                        //longestOffDutyHour = 0;
                        if (continousDrivingCounter == 0)
                        {
                            //if (testCounter == 0)
                            //{
                            totalDrivingHours = 0;
                            longestDrivingHours = 0;
                            totalShiftHoursForWholeWeek = 0;
                            //}
                        }
                        if (continusOnDutyCounter == 0)
                        {
                            totalOnDutyHours = 0;
                        }

                        testCounter++;
                    }

                    //longestOffDutyHourForSingleShift = 0;
                }

                //}



            }



            if(totalShiftHours > totalShiftTime)
            {

                System.out.println("Reset Daily Cycle, from edit status page totalShiftHours > totalShiftTime");
                //if (SaveSharedPreference.getStatusChanged(EditStatusPageActivity.this))
                //{
                if (!("Sleep Berth".equals(status))
                        && !("Off Duty".equals(status))
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status)))
                {
                    if ((longestOffDutyHour >= 600) || (longestSleeperBerthHour >= 600)
                            || (longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                            //|| (longestOffDutyHour >= 480 && longestSleeperBerthHour >= 120) //Pre Covid19
                            || (longestOffDutyHour >= 420 && longestSleeperBerthHour >= 180) //Post Covid19
                            //|| (longestOffDutyHour >= 120 && longestSleeperBerthHour >= 480) //Pre Covid19
                            || (longestOffDutyHour >= 180 && longestSleeperBerthHour >= 420) //Post Covid19
                            //|| ((SaveSharedPreference.getMinTwoHourSleeperBerth(EditStatusPageActivity.this)) && longestOffDutyHour >= 480) //Pre Covid19
                            || ((SaveSharedPreference.getMinTwoHourSleeperBerth(EditStatusPageActivity.this)) && longestOffDutyHour >= 420) //Post Covid19
                            //|| (SaveSharedPreference.getMinTwoHoursOffDutyStatus(EditStatusPageActivity.this)) && longestSleeperBerthHour >= 480 //Pre Covid19
                            || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(EditStatusPageActivity.this)) && longestSleeperBerthHour >= 420) //Post Covid19
                    {
                        testCounter = 0;
                        /*if (longestOffDutyHourForSingleShift > 600)
                        {
                            longestOffDutyHourForSingleShift = 0;
                        }*/

                        if (longestOffDutyHoursForEditLogs >= 600)
                        {
                            longestOffDutyHoursForEditLogs = 0;
                        }

                        //if (longestSleeperBerthHourForSingleShift > 600)
                        {
                            longestSleeperBerthHourForSingleShift = 0;
                        }
                        totalLongestOffDuty = 0;

                        if (longestSleeperBerthCounterForEditLogs >= 600)
                        {
                            longestSleeperBerthCounterForEditLogs = 0;
                        }
                        longestDrivingHoursForEditLogs = 0;

                        System.out.println("starting new trip, from edit status page");
                        //int cnt = SaveSharedPreference.getDayCount(EditStatusPageActivity.this);
                        ++edittedLogsShiftCount;
                        SaveSharedPreference.DayCounter(EditStatusPageActivity.this, edittedLogsShiftCount);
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

                        SaveSharedPreference.HundredMileRadius(EditStatusPageActivity.this, false);//Reset Hundred Mile Status id selected
                        dblogs.updateStatusTable(1, "true");
                        System.out.println("Updated value to True total shift > 14 hrs");
                        //SaveSharedPreference.SaveShiftChangeStatus(DriverStatusActivity.this, true);

                        if (hosErrorId.equals("1") || hosErrorId.equals("4") ||hosErrorId.equals("5") ||hosErrorId.equals("6")||hosErrorId.equals("7"))
                        {
                            hosErrorId = "0";
                        }

                        errorValuearr = new String[]{};;
                        errorValue = "";
                        error = "";

                        SaveSharedPreference.FourteenSixteenHoursError(EditStatusPageActivity.this, false);
                        SaveSharedPreference.ThirtyMinuteBreakError(EditStatusPageActivity.this, false);
                        SaveSharedPreference.DrivingOverElevenHours(EditStatusPageActivity.this, false);

                        SaveSharedPreference.MinTwoHoursOffDuty(EditStatusPageActivity.this, false);
                        SaveSharedPreference.MinTwoHourSleeperBerth(EditStatusPageActivity.this, false);
                        SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, false);

                        drivingTotalHours = SaveSharedPreference.getShiftDrivingHours(this);
                        shiftDrivingHoursAssigned = Integer.parseInt(drivingTotalHours);

                        //SaveSharedPreference.AdverseExemptionsEnabled(EditStatusPageActivity.this, false);

                    }

                    else if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency"))
                    {
                        if ("Driving".equals(status) || "On Duty".equals(status))
                        {
                            //if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "16 Hour Short Haul Exception"))
                            //{
                            System.out.println(errorValue+", On duty for more than 14/16 hours");
                            hosErrorId = "1";
                            System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                            UpdateErrorIfNotPresent("On Duty for more than "+shiftHoursAssigned+" Hours", hosErrorId, Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                            SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, true);
                            //}

                        }
                    }
                    else
                    {
                        if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency"))//Changed
                        {
                            SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, true);
                        }
                    }

                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB))))
                {
                    TotalOnDuty = 0;
                    TotalOffDuty = 0;
                    if (continousDrivingCounter == 0)
                    {
                        totalDrivingHours = 0;
                        longestDrivingHours = 0;
                    }
                    if (continusOnDutyCounter == 0)
                    {
                        totalOnDutyHours = 0;
                    }
                    //longestOffDutyHourForSingleShift = 0;
                }
            }

            else if ((longestOffDutyHour >= 600) || (longestSleeperBerthHour >= 600)
                    || (longestOffDutyPlusSleeperBerthForSingleShift >= 600)
                    //|| (longestOffDutyHour >= 480 && longestSleeperBerthHour >= 120) //Pre Covid19
                    || (longestOffDutyHour >= 420 && longestSleeperBerthHour >= 180) //Post Covid19
                    //|| (longestOffDutyHour >= 120 && longestSleeperBerthHour >= 480) //Pre Covid19
                    || (longestOffDutyHour >= 180 && longestSleeperBerthHour >= 420) //Post Covid19
                    //|| ((SaveSharedPreference.getMinTwoHourSleeperBerth(EditStatusPageActivity.this)) && longestOffDutyHour >= 480) //Pre Covid19
                    || ((SaveSharedPreference.getMinTwoHourSleeperBerth(EditStatusPageActivity.this)) && longestOffDutyHour >= 420) //Post Covid19
                    //|| (SaveSharedPreference.getMinTwoHoursOffDutyStatus(EditStatusPageActivity.this)) && longestSleeperBerthHour >= 480 //Pre Covid19
                    || (SaveSharedPreference.getMinTwoHoursOffDutyStatus(EditStatusPageActivity.this)) && longestSleeperBerthHour >= 420) //Post Covid19
            {

                System.out.println("Reset Daily Cycle, after 600 minutes");
                if (!("Sleep Berth".equals(status)) && !("Off Duty".equals(status))
                        && !("34 HR Restart".equals(status))
                        && !("30 Minute Break".equals(status))
                        && !("Personal Conveyance".equals(status)))
                {
                    testCounter = 0;
                    //if (SaveSharedPreference.getStatusChanged(EditStatusPageActivity.this))
                    {
                    /*if (longestOffDutyHourForSingleShift > 600)
                    {
                        longestOffDutyHourForSingleShift = 0;
                    }*/

                        if (longestOffDutyHoursForEditLogs >= 600)
                        {
                            longestOffDutyHoursForEditLogs = 0;
                        }

                        //if (longestSleeperBerthHourForSingleShift > 600)
                        {
                            longestSleeperBerthHourForSingleShift = 0;
                        }
                        totalLongestOffDuty = 0;

                        if (longestSleeperBerthCounterForEditLogs >= 600)
                        {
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
                        //int cnt = SaveSharedPreference.getDayCount(EditStatusPageActivity.this);
                        ++edittedLogsShiftCount;
                        SaveSharedPreference.DayCounter(EditStatusPageActivity.this, edittedLogsShiftCount);
                        dblogs.updateShiftCount(columnId, String.valueOf(edittedLogsShiftCount));
                        if(exemptionSelected.equals("100 Mile Radius") || exemptionSelected.equals("Adverse Conditions"))
                        {
                            exemptionSelected = "0";
                        }
                        totalShiftHours = 0;
                        //totalDrivingHours = 0; 
                        //totalOffDutyHours = 0;
                        errorValuearr = new String[]{};
                        errorValue = "";
                        error = "";

                        System.out.println("Reset Total Shift to zero from else if");
                        SaveSharedPreference.MinTwoHoursOffDuty(EditStatusPageActivity.this, false);
                        SaveSharedPreference.MinTwoHourSleeperBerth(EditStatusPageActivity.this, false);
                        //SaveSharedPreference.StatusChanged(EditStatusPageActivity.this, false);
                    }
                }
                if (("On Duty".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Driving".equals(GetNextRecordStatus(endDateTimeForDB)))
                        ||("Yards Moved".equals(GetNextRecordStatus(endDateTimeForDB))))
                {
                    TotalOnDuty = 0;
                    TotalOffDuty = 0;
                    if (continousDrivingCounter == 0)
                    {
                        totalDrivingHours = 0;
                        longestDrivingHours = 0;
                    }
                    if (continusOnDutyCounter == 0)
                    {
                        totalOnDutyHours = 0;
                    }

                    //longestOffDutyHourForSingleShift = 0;
                }
            }

            if (totalDrivingHours > (shiftDrivingHoursAssigned*60))
            {
                //if ("Off Duty".equals(status)||"Driving".equals(status))
                if ("Driving".equals(status))
                {
                    System.out.println(errorValue+", Driving over the "+ shiftDrivingHoursAssigned +" Hours Limit");

                    List<String> list = Arrays.asList(hosErrorId.split(","));

                    if ("".equals(hosErrorId) || "0".equals(hosErrorId))
                    {
                        hosErrorId = "5";
                        SaveSharedPreference.SaveAllTheErrors(context, hosErrorId);
                    }
                    else if (list.contains("5") || ("5").equals(hosErrorId))
                    {
                        System.out.println("From DriverStatusActivity --> hosErrorId = " + hosErrorId);
                    }
                    else
                    {
                        hosErrorId = hosErrorId+",5";
                        SaveSharedPreference.SaveAllTheErrors(context, hosErrorId);
                    }


                    System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                    UpdateErrorIfNotPresent("Driving over the "+ shiftDrivingHoursAssigned +" Hours Limit", hosErrorId,Integer.valueOf(idValue), endDateTimeForDB, current_shift_count);
                    SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, true);
                }
            }

            if ((longestDrivingHours > 480 && longestOffDutyPlusSleeperBerthForSingleShift < 30))// || (longestDrivingHours > 480 && longestSleeperBerthHour < 30))//changed 30/8/17
            {
                if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "Emergency"))
                {
                    System.out.println(errorValue+", 30 minute break rest");

                    if (!CheckForCurrentExemptionForCurrentShift(current_shift_count, "100 Mile Radius"))
                    {
                        hosErrorId = "4";
                        System.out.println("From DriverStatus Activity --> hosErrorId = "+hosErrorId);
                        UpdateErrorIfNotPresent("Failure to Take Required 30 Minute Break",hosErrorId, Integer.valueOf(idValue),endDateTimeForDB, current_shift_count);
                    }
                    SaveSharedPreference.HosErrorStatus(EditStatusPageActivity.this, true);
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

    public boolean CheckForCurrentExemptionForCurrentShift(String current_shift_count, String exemptionName)
    {
        //RefreshTableIdInfo(); //10thJan
        //String currentShift = dblogs.GetMaxShiftCount();

        boolean exceptionStatus = false;

        //Cursor getExemptionStatusForCurrentShiftCursor = null;
        //RefreshTableIdInfo();
        if (dblogs.getProfilesCount() > 0)
        {
            Cursor getExemptionStatusForCurrentShiftCursor = dblogs.checkForExemptionForCurrentShift(current_shift_count, exemptionName);
            if (getExemptionStatusForCurrentShiftCursor!=null && getExemptionStatusForCurrentShiftCursor.getCount() > 0)
            {
                getExemptionStatusForCurrentShiftCursor.close();
                exceptionStatus = true;
            }
            else
            {
                //getExemptionStatusForCurrentShiftCursor.close();
                exceptionStatus = false;
            }
        }

        return exceptionStatus;
    }


    public void RefreshTableIdInfo()
    {
        final Cursor cursor = dblogs.getRecordToUpdatePerMinute();
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                tableId = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
                //getFormAndMannerTableLatestIndex
                //System.out.println("Table id ---> "+tableId + " Data --> "+cursor.getString(cursor.getColumnIndex("_id")));
            }
            cursor.close();
        }
    }

    public void UpdateErrorIfNotPresent(String errorName, String errorId, int tableId, String endDateTimeForDB, String current_shift_count)
    {
        System.out.println("Error Name --> "+ errorName);
        String errorTime = "";

        //-------------------%%%%%%%%%%%%%%%%%%-------------------
        if ("Failure to Take Required 30 Minute Break".equals(errorName))
        {
            final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null && previousRecordCursor.getCount() > 0)
            {
                while (previousRecordCursor.moveToNext())
                {
                    String status = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Driving".equals(status))
                    {
                        OnDutyForMoreThan4HoursErrorCounter = 0;
                        OnDutyForMoreThan60HoursErrorCounter = 0;
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (failureToTake30MinuteErrorCounter == 0)
                        {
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
                            try
                            {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            }
                            catch (ParseException e)
                            {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:"+errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 8 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 8);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());


                            dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                    startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                    errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                    engineHoursValue, odoReading, stateValue, cityValue);

                            AddThirtyMinuteBreakToArrayIfNotPresent(startDateTimeValue, errorName, "4", tableId);
                        }
                        failureToTake30MinuteErrorCounter++;
                        previousRecordCursor.close();
                    }
                    else
                    {
                        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                        if (cursor != null)
                        {
                            while (cursor.moveToNext())
                            {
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
                                try
                                {
                                    errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                                }
                                catch (ParseException e)
                                {
                                    e.printStackTrace();
                                }
                                System.out.println("This is the Actual Date:"+errorStrtTime);
                                Calendar cal = new GregorianCalendar();
                                cal.setTime(errorStrtTime);

                                //Adding 8 Hours to your Date
                                cal.add(Calendar.HOUR_OF_DAY, 8);
                                dateTimeValue = simpleDateFormat.format(cal.getTime());
                                System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                                errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());


                                dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                        startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                        errorWithDate,exemptionsValue, dateTimeValue, startDateTimeValue,
                                        engineHoursValue, odoReading, stateValue, cityValue);

                                AddThirtyMinuteBreakToArrayIfNotPresent(startDateTimeValue, errorName, "4", tableId);
                            }
                        }
                        failureToTake30MinuteErrorCounter = 0;
                    }
                }
            }
            else
            {
                final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                if (cursor != null)
                {
                    while (cursor.moveToNext())
                    {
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
                        try
                        {
                            errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                        }
                        catch (ParseException e)
                        {
                            e.printStackTrace();
                        }
                        System.out.println("This is the Actual Date:"+errorStrtTime);
                        Calendar cal = new GregorianCalendar();
                        cal.setTime(errorStrtTime);


                        //Adding 8 Hours to your Date
                        cal.add(Calendar.HOUR_OF_DAY, 8);
                        dateTimeValue = simpleDateFormat.format(cal.getTime());
                        System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                        errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());

                        dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                errorWithDate,exemptionsValue, dateTimeValue, startDateTimeValue,
                                engineHoursValue, odoReading, stateValue, cityValue);

                        AddThirtyMinuteBreakToArrayIfNotPresent(startDateTimeValue, errorName, "4", tableId);
                    }
                }
                failureToTake30MinuteErrorCounter++;
            }
        }

        //---------------------------------%%%%%%%%%%%%%%%%%%%%%%%%%%%------------------------------
        if ("1".equals(errorId) || "7".equals(errorId))
        {
            final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null && previousRecordCursor.getCount() > 0)
            {
                while (previousRecordCursor.moveToNext())
                {
                    String status = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Driving".equals(status) || "On Duty".equals(status) )
                    {
                        failureToTake30MinuteErrorCounter = 0;
                        OnDutyForMoreThan60HoursErrorCounter = 0;
                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (OnDutyForMoreThan4HoursErrorCounter == 0)
                        {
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
                            try
                            {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            }
                            catch (ParseException e)
                            {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:"+errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 14 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 14);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());


                            dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                    startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                    errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                    engineHoursValue, odoReading, stateValue, cityValue);

                            if ("Passenger".equals(cargo_type))
                            {
                                AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "7", tableId);
                            }
                            else
                            {
                                AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "1", tableId);
                            }

                        }
                        OnDutyForMoreThan4HoursErrorCounter++;
                        previousRecordCursor.close();
                    }
                    else
                    {
                        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                        if (cursor != null)
                        {
                            while (cursor.moveToNext())
                            {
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
                                try
                                {
                                    errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                                }
                                catch (ParseException e)
                                {
                                    e.printStackTrace();
                                }
                                System.out.println("This is the Actual Date:"+errorStrtTime);
                                Calendar cal = new GregorianCalendar();
                                cal.setTime(errorStrtTime);

                                //Adding 8 Hours to your Date
                                cal.add(Calendar.HOUR_OF_DAY, 14);
                                dateTimeValue = simpleDateFormat.format(cal.getTime());
                                System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                                errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());


                                dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                        startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                        errorWithDate,exemptionsValue, dateTimeValue, startDateTimeValue,
                                        engineHoursValue, odoReading, stateValue, cityValue);

                                if ("Passenger".equals(cargo_type))
                                {
                                    AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "7", tableId);
                                }
                                else
                                {
                                    AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "1", tableId);
                                }
                            }
                        }
                        OnDutyForMoreThan4HoursErrorCounter = 0;
                    }
                }
            }
            else
            {
                final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                if (cursor != null)
                {
                    while (cursor.moveToNext())
                    {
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
                        try
                        {
                            errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                        }
                        catch (ParseException e)
                        {
                            e.printStackTrace();
                        }
                        System.out.println("This is the Actual Date:"+errorStrtTime);
                        Calendar cal = new GregorianCalendar();
                        cal.setTime(errorStrtTime);

                        //Adding 8 Hours to your Date
                        cal.add(Calendar.HOUR_OF_DAY, 14);
                        dateTimeValue = simpleDateFormat.format(cal.getTime());
                        System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                        errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());

                        dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                errorWithDate,exemptionsValue, dateTimeValue, startDateTimeValue,
                                engineHoursValue, odoReading, stateValue, cityValue);

                        if ("Passenger".equals(cargo_type))
                        {
                            AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "7", tableId);
                        }
                        else
                        {
                            AddOnDutyForMoreThan14HoursErrorIfNotPresent(startDateTimeValue, errorName, "1", tableId);
                        }
                    }
                }
                OnDutyForMoreThan4HoursErrorCounter++;
            }
        }

        //-----------------------%%%%%%%%%%%%%%%----------------------------------

        if (errorId.contains("2"))
        {
            final Cursor previousRecordCursor  = dblogs.getPreviousRecordHos(endDateTimeForDB);
            if (previousRecordCursor != null && previousRecordCursor.getCount() > 0)
            {
                while (previousRecordCursor.moveToNext())
                {
                    String status = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("status"));
                    if ("Driving".equals(status) || "On Duty".equals(status) )
                    {
                        failureToTake30MinuteErrorCounter = 0;
                        OnDutyForMoreThan4HoursErrorCounter = 0;

                        String startDate1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_date"));
                        String startTime1 = previousRecordCursor.getString(previousRecordCursor.getColumnIndex("start_time"));

                        if (OnDutyForMoreThan60HoursErrorCounter == 0)
                        {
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
                            try
                            {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            }
                            catch (ParseException e)
                            {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:"+errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 14 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 14);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());


                            dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                    startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                    errorWithDate, exemptionsValue, dateTimeValue, startDateTimeValue,
                                    engineHoursValue, odoReading, stateValue, cityValue);

                            AddOnDutyForMoreThan60HoursErrorIfNotPresent(startDateTimeValue, errorName, "2", tableId);
                        }
                        OnDutyForMoreThan60HoursErrorCounter++;
                        previousRecordCursor.close();
                    }
                    else
                    {
                        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                        if (cursor != null)
                        {
                            while (cursor.moveToNext())
                            {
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
                                try
                                {
                                    errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                                }
                                catch (ParseException e)
                                {
                                    e.printStackTrace();
                                }
                                System.out.println("This is the Actual Date:"+errorStrtTime);
                                Calendar cal = new GregorianCalendar();
                                cal.setTime(errorStrtTime);

                                //Adding 8 Hours to your Date
                                cal.add(Calendar.HOUR_OF_DAY, 14);
                                dateTimeValue = simpleDateFormat.format(cal.getTime());
                                System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                                errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());


                                dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                        startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                        errorWithDate,exemptionsValue, dateTimeValue, startDateTimeValue,
                                        engineHoursValue, odoReading, stateValue, cityValue);

                                AddOnDutyForMoreThan60HoursErrorIfNotPresent(startDateTimeValue, errorName, "2", tableId);
                            }
                        }
                        OnDutyForMoreThan60HoursErrorCounter = 0;
                    }
                }
            }
            else
            {
                final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
                if (cursor != null)
                {
                    while (cursor.moveToNext())
                    {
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
                        try
                        {
                            errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                        }
                        catch (ParseException e)
                        {
                            e.printStackTrace();
                        }
                        System.out.println("This is the Actual Date:"+errorStrtTime);
                        Calendar cal = new GregorianCalendar();
                        cal.setTime(errorStrtTime);

                        //Adding 8 Hours to your Date
                        cal.add(Calendar.HOUR_OF_DAY, 14);
                        dateTimeValue = simpleDateFormat.format(cal.getTime());
                        System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                        errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());

                        dblogs.insertNewTmsActivityRecord(statusValue,startDateValue,
                                startTimeValue, endDateValue, endTimeValue,""+shiftCountValue,
                                errorWithDate,exemptionsValue, dateTimeValue, startDateTimeValue,
                                engineHoursValue, odoReading, stateValue, cityValue);

                        AddOnDutyForMoreThan60HoursErrorIfNotPresent(startDateTimeValue, errorName, "2", tableId);
                    }
                }
                OnDutyForMoreThan60HoursErrorCounter++;
            }
        }

        //--------------------------------------------%%%%%%%%%%%%%%%%%%%%%%%%%%----------------------------------------

        if (errorId.contains("5") || errorId.contains("6"))
        {
            final Cursor allRecordsByIdForEditLogsCursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
            if (allRecordsByIdForEditLogsCursor != null)
            {
                while (allRecordsByIdForEditLogsCursor.moveToNext())
                {
                    errorValue = allRecordsByIdForEditLogsCursor.getString(allRecordsByIdForEditLogsCursor.getColumnIndex("error_hos"));
                }
                allRecordsByIdForEditLogsCursor.close();
            }

            final Cursor cursor = dblogs.getTheFirstDrivingRecordOfTheCurrentShift(Integer.valueOf(current_shift_count));
            if (cursor != null && cursor.getCount() > 0)
            {
                while (cursor.moveToNext())
                {
                    String startDateTimeValue = cursor.getString(cursor.getColumnIndex("start_date_time"));

                    boolean a = Arrays.asList(errorValuearr).contains(errorName);
                    if (!a)
                    {
                        error = error+errorName+",";
                        errorValuearr = error.split(",");
                        //System.out.println("Arrays to String --> "+Arrays.toString(errorValuearr));

                        Date errorStrtTime = new Date();
                        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        try
                        {
                            errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                        }
                        catch (ParseException e)
                        {
                            e.printStackTrace();
                        }

                        System.out.println("This is the Actual Date:"+errorStrtTime);
                        Calendar cal = new GregorianCalendar();
                        cal.setTime(errorStrtTime);

                        //Adding 11 Hours to your Date
                        cal.add(Calendar.HOUR_OF_DAY, 11);
                        dateTimeValue = simpleDateFormat.format(cal.getTime());
                        errorTime = simpleDateFormat.format(cal.getTime());
                        System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                        errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());

                        JSONObject errorsObj = new JSONObject();
                        try
                        {
                            errorsObj.put("time", simpleDateFormat.format(cal.getTime()));
                            if ("Passenger".equals(cargo_type))
                            {
                                errorsObj.put("error_id", "6");
                            }
                            else
                            {
                                errorsObj.put("error_id", "5");
                            }
                        }
                        catch (JSONException e)
                        {
                            e.printStackTrace();
                        }
                        errorsArray.put(errorsObj);
                        System.out.println("the JSON ARRAY is" + errorsArray);



                        if ("".equals(errorValue))
                        {
                            dblogs.updateErrorStatus(tableId, errorName);
                        }
                        else
                        {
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

    public void AddThirtyMinuteBreakToArrayIfNotPresent(String startDateTimeValue, String errorName, String errorId, int tableId)
    {
        String errorTime = "";
        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                boolean a = Arrays.asList(errorValuearr).contains(errorName);
                if (!a)
                {
                    error = error+errorName+",";
                    errorValuearr = error.split(",");
                    System.out.println("Arrays to String --> "+Arrays.toString(errorValuearr));

                    //if ("".equals(errorValue))
                    {
                        if (errorId.contains("4"))
                        {
                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try
                            {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            }
                            catch (ParseException e)
                            {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:"+errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 8 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 8);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());

                            JSONObject errorsObj = new JSONObject();
                            try
                            {
                                errorsObj.put("time", simpleDateFormat.format(cal.getTime()));
                                errorsObj.put("error_id", "4");
                            }
                            catch (JSONException e)
                            {
                                e.printStackTrace();
                            }
                            errorsArray.put(errorsObj);
                            System.out.println("the JSON ARRAY is" + errorsArray);

                        }
                        //dblogs.updateErrorStatus(tableId, errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorName);
                    }
                    if ("".equals(errorValue))
                    {
                        dblogs.updateErrorStatus(tableId, errorName);
                    }
                    else
                    {
                        System.out.println(errorValue + ", Weekly Hours have Completed");
                        dblogs.updateErrorStatus(tableId, errorValue + "," + errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorValue + "," + errorName);
                    }
                }
            }
            cursor.close();
        }
    }

    public void AddOnDutyForMoreThan14HoursErrorIfNotPresent(String startDateTimeValue, String errorName, String errorId, int tableId)
    {
        String errorTime = "";
        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                boolean a = Arrays.asList(errorValuearr).contains(errorName);
                if (!a)
                {
                    error = error+errorName+",";
                    errorValuearr = error.split(",");
                    System.out.println("Arrays to String --> "+Arrays.toString(errorValuearr));

                    //if ("".equals(errorValue))
                    {
                        if (errorId.contains("1") || errorId.contains("7"))
                        {
                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try
                            {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            }
                            catch (ParseException e)
                            {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:"+errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 8 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 14);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());

                            JSONObject errorsObj = new JSONObject();
                            try
                            {
                                errorsObj.put("time", simpleDateFormat.format(cal.getTime()));
                                if ("Passenger".equals(cargo_type))
                                {
                                    errorsObj.put("error_id", "7");
                                }
                                else
                                {
                                    errorsObj.put("error_id", "1");
                                }

                            }
                            catch (JSONException e)
                            {
                                e.printStackTrace();
                            }
                            errorsArray.put(errorsObj);
                            System.out.println("the JSON ARRAY is" + errorsArray);

                        }
                        //dblogs.updateErrorStatus(tableId, errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorName);
                    }
                    if ("".equals(errorValue))
                    {
                        dblogs.updateErrorStatus(tableId, errorName);
                    }
                    else
                    {
                        System.out.println(errorValue + ", Weekly Hours have Completed");
                        dblogs.updateErrorStatus(tableId, errorValue + "," + errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorValue + "," + errorName);
                    }
                }
            }
            cursor.close();
        }
    }

    public void AddOnDutyForMoreThan60HoursErrorIfNotPresent(String startDateTimeValue, String errorName, String errorId, int tableId)
    {
        String errorTime = "";
        final Cursor cursor = dblogs.getAllRecordsByIdForEditLogs(tableId);
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                errorValue = cursor.getString(cursor.getColumnIndex("error_hos"));
                boolean a = Arrays.asList(errorValuearr).contains(errorName);
                if (!a)
                {
                    error = error+errorName+",";
                    errorValuearr = error.split(",");
                    System.out.println("Arrays to String --> "+Arrays.toString(errorValuearr));

                    //if ("".equals(errorValue))
                    {
                        if (errorId.contains("2"))
                        {
                            Date errorStrtTime = new Date();
                            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            try
                            {
                                errorStrtTime = simpleDateFormat.parse(startDateTimeValue);
                            }
                            catch (ParseException e)
                            {
                                e.printStackTrace();
                            }

                            System.out.println("This is the Actual Date:"+errorStrtTime);
                            Calendar cal = new GregorianCalendar();
                            cal.setTime(errorStrtTime);

                            //Adding 8 Hours to your Date
                            cal.add(Calendar.HOUR_OF_DAY, 14);
                            dateTimeValue = simpleDateFormat.format(cal.getTime());
                            errorTime = simpleDateFormat.format(cal.getTime());
                            System.out.println("This is Hours Added Date:"+simpleDateFormat.format(cal.getTime()));
                            errorWithDate = errorName+" "+simpleDateFormat.format(cal.getTime());

                            JSONObject errorsObj = new JSONObject();
                            try
                            {
                                errorsObj.put("time", simpleDateFormat.format(cal.getTime()));
                                errorsObj.put("error_id", "2");
                            }
                            catch (JSONException e)
                            {
                                e.printStackTrace();
                            }
                            errorsArray.put(errorsObj);
                            System.out.println("the JSON ARRAY is" + errorsArray);

                        }
                        //dblogs.updateErrorStatus(tableId, errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorName);
                    }
                    if ("".equals(errorValue))
                    {
                        dblogs.updateErrorStatus(tableId, errorName);
                    }
                    else
                    {
                        System.out.println(errorValue + ", Weekly Hours have Completed");
                        dblogs.updateErrorStatus(tableId, errorValue + "," + errorName);
                        //dblogs.updateErrorStatusCopy(tableId, errorValue + "," + errorName);
                    }
                }
            }
            cursor.close();
        }
    }

    public void CallErrorUploadingAPI()
    {
        uploadErrorsIfAny();
        /*UploadErrorsIfPresent ifPresent = new UploadErrorsIfPresent();
        try
        {
            result = ifPresent.execute(UploadErrorsIfPresentAPI+SaveSharedPreference.getToken(EditStatusPageActivity.this)).get();
        }
        catch (ExecutionException e)
        {
            e.printStackTrace();
        }
        catch (InterruptedException e)
        {
            e.printStackTrace();
        }*/
    }

    public String cursorToString(Cursor cursor)
    {
        //Printing the whole data base
        String cursorString = "";
        if (cursor.moveToFirst()) {
            String[] columnNames = cursor.getColumnNames();
            for (String name : columnNames)
                cursorString += String.format("%s ][ ", name);
            cursorString += "\n";
            do {
                for (String name : columnNames) {
                    cursorString += String.format("%s ][ ", cursor.getString(cursor.getColumnIndex(name)));
                }
                cursorString += "\n";
            }
            while (cursor.moveToNext());
        }
        return cursorString;
    }

    @Override
    public void onValueSelected(Entry e, Highlight h) {

    }

    @Override
    public void onNothingSelected() {

    }

    @Override
    public void onBackPressed()
    {
        super.onBackPressed();
        overridePendingTransition(0, 0);
        this.finish();
    }

    public String GetNextRecordStatus(String endDateTimeForDB)
    {
        final Cursor nextRecordCursor  = dblogs.getNextRecordStatusForEdit(endDateTimeForDB);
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

    public void GetLastStatusFromDatabase(Context context)
    {
        DBLogs dblogs = new DBLogs(context);
        final Cursor cursor = dblogs.getRecordToUpdatePerMinute();
        if( cursor != null && cursor.moveToFirst() )
        {
            getLastStatus = cursor.getString(cursor.getColumnIndex("status"));
            //to be closed later
        }
        cursor.close();
        dblogs.close();
    }

    public void updateEditedLogsOnServer(String new_trip_status, String new_driver_status, String start, String end)
    {
        //dialog.setMessage("Updating data onto servers...");
        String updateEditedLogsOnServerApi = UpdateTripLogAfterAfterEditAPI + SaveSharedPreference.getToken(EditStatusPageActivity.this);
      //  OkHttpClient client = new OkHttpClient();
        OkHttpClient client = new OkHttpClient()
                .newBuilder()
                .writeTimeout(80, TimeUnit.SECONDS)
                .readTimeout(80,TimeUnit.SECONDS)
                .build();

        msg = "";
        resp = "";

        String status = "1";
        if ("Off Duty".equals(new_driver_status))
        {
            status = "1";
        }
        else if ("Sleep Berth".equals(new_driver_status))
        {
            status = "4";
        }
        else if ("Driving".equals(new_driver_status))
        {
            status = "2";
        }
        else if ("On Duty".equals(new_driver_status))
        {
            status = "3";
        }

        RequestBody body = new FormBody.Builder()
                .add("new_trip_status", new_trip_status)
                .add("new_driver_status", status)
                .add("start", start)
                .add("end", end)
                .build();
        Request request = new Request.Builder().url(updateEditedLogsOnServerApi).post(body).build();
        client.newCall(request).enqueue(new Callback()
        {
            @Override
            public void onFailure(Call call, IOException e)
            {
                EditStatusPageActivity.this.runOnUiThread(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        //rotateLoading.stop();
                        if (dialog.isShowing())
                        {
                            dialog.dismiss();
                        }
                        if (isInFront)
                        {
                            new MaterialDialog.Builder(EditStatusPageActivity.this)
                                    .content("Please check your internet connection and try again")
                                    .positiveText("OK")
                                    .show();
                        }
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException
            {
                if (dialog.isShowing())
                {
                    dialog.dismiss();
                }
                resp = response.body().string();
                JSONObject json = null;
                if (!"".equals(resp))
                {
                    try
                    {
                        json = new JSONObject(resp);
                        msg = json.getString("message");
                        if (msg.equals("success"))
                        {
//                            EditStatusPageActivity.this.runOnUiThread(new Runnable() {
//                                @Override
//                                public void run()
//                                {
//                                    new MaterialDialog.Builder(EditStatusPageActivity.this)
//                                            .content("Trip Log updated successfully")
//                                            .positiveText("OK")
//                                            .show();
//                                }
//                            });
                            EditStatusPageActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                    dialog.showDialog(EditStatusPageActivity.this, "Trip Log updated successfully");
                                }
                            });

                        }

                        else if (msg.equals("fail"))
                        {
//                            EditStatusPageActivity.this.runOnUiThread(new Runnable() {
//                                @Override
//                                public void run()
//                                {
//                                    new MaterialDialog.Builder(EditStatusPageActivity.this)
//                                            .content("Trip Log couldn't update")
//                                            .positiveText("OK")
//                                            .show();
//                                }
//                            });
                            EditStatusPageActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                    dialog.showDialog(EditStatusPageActivity.this, "Trip Log couldn't update");
                                }
                            });

                        }
                        else
                        {
//                            EditStatusPageActivity.this.runOnUiThread(new Runnable()
//                            {
//                                @Override
//                                public void run()
//                                {
//                                    new MaterialDialog.Builder(EditStatusPageActivity.this)
//                                            .content(msg)
//                                            .positiveText("OK")
//                                            .show();
//                                }
//                            });

                            EditStatusPageActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                    dialog.showDialog(EditStatusPageActivity.this, msg);
                                }
                            });

                        }
                    }
                    catch (JSONException e)
                    {
                        e.printStackTrace();
                    }
                }
                else
                {
                    EditStatusPageActivity.this.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            if (isInFront)
                            {
                                new MaterialDialog.Builder(EditStatusPageActivity.this)
                                        .content(msg)
                                        .positiveText("Please check your internet connection and try again")
                                        .show();
                            }

                        }
                    });
                }
            }
        });
    }

    private class UpdateTripLogAfterAfterEdit extends AsyncTask<String, Void, String>
    {
        OkHttpClient client = new OkHttpClient();
        String resp = "", msg = "";
        String new_trip_status, new_driver_status, start, end;
        Response response;


        public UpdateTripLogAfterAfterEdit(String new_trip_status, String new_driver_status, String start, String end)
        {
            this.new_trip_status = new_trip_status;
            this.new_driver_status = new_driver_status;
            this.start = start;
            this.end = end;
        }

        protected void onPreExecute()
        {
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {
            String status = "1";
            if ("Off Duty".equals(new_driver_status))
            {
                status = "1";
            }
            else if ("Sleep Berth".equals(new_driver_status))
            {
                status = "4";
            }
            else if ("Driving".equals(new_driver_status))
            {
                status = "2";
            }
            else if ("On Duty".equals(new_driver_status))
            {
                status = "3";
            }
            RequestBody body = new FormBody.Builder()
                    .add("new_trip_status", new_trip_status)
                    .add("new_driver_status", status)
                    .add("start", start)
                    .add("end", end)
                    .build();
            Request request = new Request.Builder().url(params[0]).post(body).build();
            try
            {
                response = client.newCall(request).execute();
                if (!response.isSuccessful())
                {
                    resp = response.body().string();
                    throw new IOException("Unexpected code" + response.toString());
                }
                else
                {
                    resp = response.body().string();
                }

                //return response.body().string();
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(String getResponse)
        {
            JSONObject json = null;
            if (!"".equals(resp))
            {
                try
                {
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success"))
                    {
                        ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                        dialog.showDialog(EditStatusPageActivity.this, "Trip Log updated successfully");
                    }

                    else if (msg.equals("fail"))
                    {
                        ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                        dialog.showDialog(EditStatusPageActivity.this, "Trip Log couldn't update");
                    }
                    else
                    {
                        if (isInFront)
                        {
                            new MaterialDialog.Builder(EditStatusPageActivity.this)
                                    .content(msg)
                                    .positiveText("OK")
                                    .show();
                        }
                    }
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }
            }
        }
    }

    public void CalculateOffSleeperBerth(String status, String idValue, String endDateTimeForDB,
                                         String startDate,String  startTime, String  endDate, String endTime)
    {
        DBLogs dblogs = new DBLogs(context);
        //continusOffDutyCounter = 0;
        continousDrivingCounterHos = 0;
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
                            startDateOfTheFirstConsecutiveRecordForOffSleeperBerth = startDate1;
                            startTimeOfTheFirstConsecutiveRecordForOffSleeperBerth = startTime1;
                        }

                        LongestOffSleeperBerthHourForConsecutiveRecords = CalculateTimeDifference(startDateOfTheFirstConsecutiveRecordForOffSleeperBerth, startTimeOfTheFirstConsecutiveRecordForOffSleeperBerth, endDate,endTime);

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
        System.out.println("idValue ---> "+idValue);
        System.out.println("longestOffDutyPlusSleeperBerthForSingleShift ---> "+longestOffDutyPlusSleeperBerthForSingleShift);
        dblogs.close();
    }

    public void uploadErrorsIfAny()
    {
        //dialog.setMessage("Updating data onto servers...");
        resp = "";
        msg = "";
        String startTimeOfTheFirstRecordOfDB = "";
        String endTimeOfTheLastRecordOfDB = "";
        OkHttpClient client = new OkHttpClient()
            .newBuilder()
                .writeTimeout(80, TimeUnit.SECONDS)
                .readTimeout(80,TimeUnit.SECONDS)
            .build();

        final Cursor startTimeCursor = dblogs.getTheVeryFirstRecordOfDatabase();
        if (startTimeCursor != null)
        {
            while (startTimeCursor.moveToNext())
            {
                startTimeOfTheFirstRecordOfDB = startTimeCursor.getString(startTimeCursor.getColumnIndex("start_date_time"));
            }
            startTimeCursor.close();
        }


        final Cursor endTimeCursor = dblogs.getRecordToUpdatePerMinute();
        if (endTimeCursor != null)
        {
            while (endTimeCursor.moveToNext())
            {
                endTimeOfTheLastRecordOfDB = endTimeCursor.getString(endTimeCursor.getColumnIndex("date_time"));
            }
            endTimeCursor.close();
        }
        String uploadErrorAPI = UploadErrorsIfPresentAPI+ SaveSharedPreference.getToken(EditStatusPageActivity.this);
        RequestBody body = new FormBody.Builder()
                .add("hos_errors", errorsArray.toString())
                .add("start", startTimeOfTheFirstRecordOfDB)
                .add("end", endTimeOfTheLastRecordOfDB)
                .build();
        Request request = new Request.Builder().url(uploadErrorAPI).post(body).build();
        client.newCall(request).enqueue(new Callback()
        {
            @Override
            public void onFailure(Call call, IOException e)
            {
                EditStatusPageActivity.this.runOnUiThread(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        if (isInFront)
                        {
                            new MaterialDialog.Builder(EditStatusPageActivity.this)
                                    .content("Please check your internet connection and try again")
                                    .positiveText("OK")
                                    .show();
                        }
                    }
                });

            }

            @Override
            public void onResponse(Call call, Response response) throws IOException
            {
                JSONObject json = null;
                try
                {
                    resp = response.body().string();
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success"))
                    {
//                        EditStatusPageActivity.this.runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                new MaterialDialog.Builder(EditStatusPageActivity.this)
//                                        .content("Error logs updated successfully")
//                                        .positiveText("OK")
//                                        .show();
//                            }
//                        });
                        EditStatusPageActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                dialog.showDialog(EditStatusPageActivity.this, "Error logs updated successfully");
                            }
                        });

                    }

                    else if (msg.equals("fail"))
                    {
//                        EditStatusPageActivity.this.runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                new MaterialDialog.Builder(EditStatusPageActivity.this)
//                                        .content("Error Log couldn't be uploaded")
//                                        .positiveText("OK")
//                                        .show();
//                            }
//                        });
                        EditStatusPageActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                dialog.showDialog(EditStatusPageActivity.this, "Error Log couldn't be uploaded");
                            }
                        });

                    }
                    else
                    {
//                        EditStatusPageActivity.this.runOnUiThread(new Runnable()
//                        {
//                            @Override
//                            public void run()
//                            {
//                                new MaterialDialog.Builder(EditStatusPageActivity.this)
//                                        .content(msg)
//                                        .positiveText("OK")
//                                        .show();
//                            }
//                        });
                        EditStatusPageActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                                dialog.showDialog(EditStatusPageActivity.this, msg);
                            }
                        });


                    }
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }
            }
        });

    }

    private class UploadErrorsIfPresent extends AsyncTask<String, Void, String>
    {
        OkHttpClient client = new OkHttpClient();
        String resp = "", msg = "";
        String startTimeOfTheFirstRecordOfDB = "";
        String endTimeOfTheLastRecordOfDB = "";
        Response response;


        public UploadErrorsIfPresent()
        {

        }

        protected void onPreExecute()
        {
            final Cursor startTimeCursor = dblogs.getTheVeryFirstRecordOfDatabase();
            if (startTimeCursor != null)
            {
                while (startTimeCursor.moveToNext())
                {
                    startTimeOfTheFirstRecordOfDB = startTimeCursor.getString(startTimeCursor.getColumnIndex("start_date_time"));
                }
                startTimeCursor.close();
            }


            final Cursor endTimeCursor = dblogs.getRecordToUpdatePerMinute();
            if (endTimeCursor != null)
            {
                while (endTimeCursor.moveToNext())
                {
                    endTimeOfTheLastRecordOfDB = endTimeCursor.getString(endTimeCursor.getColumnIndex("date_time"));
                }
                endTimeCursor.close();
            }

            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {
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
            try
            {
                response = client.newCall(request).execute();
                if (!response.isSuccessful())
                {
                    resp = response.body().string();
                    throw new IOException("Unexpected code" + response.toString());
                }
                resp = response.body().string();
                //return response.body().string();
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(String getResponse)
        {
            JSONObject json = null;
            try
            {
                json = new JSONObject(resp);
                msg = json.getString("message");
                if (msg.equals("success"))
                {
                    ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                    dialog.showDialog(EditStatusPageActivity.this, "Error logs updated successfully");
                }

                else if (msg.equals("fail"))
                {
                    ViewDialogEditLogs dialog = new ViewDialogEditLogs();
                    dialog.showDialog(EditStatusPageActivity.this, "Error Log couldn't be uploaded");
                }
                else
                {
                    if (isInFront)
                    {
                        new MaterialDialog.Builder(EditStatusPageActivity.this)
                                .content(msg)
                                .positiveText("OK")
                                .show();
                    }

                }
            }
            catch (JSONException e)
            {
                e.printStackTrace();
            }

        }
    }



    @Override
    public void onResume()
    {
        super.onResume();
        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();
        isInFront = true;


    }



    public class ViewDialogEditLogs
    {

        public void showDialog(Activity activity, String msg)
        {
            if(isInFront)
            {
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


    @Override
    public void onPause() {
        super.onPause();
        isInFront = false;
    }

}



