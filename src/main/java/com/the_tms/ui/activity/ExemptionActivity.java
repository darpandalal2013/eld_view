package com.the_tms.ui.activity;

import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.NonNull;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.tms.R;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.view.BaseView;
import com.the_tms.ui.viewmodel.ExemptionViewModel;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;

import java.text.DecimalFormat;

import static com.the_tms.ui.activity.DriverStatusActivity.cargo_type;
import static com.the_tms.ui.activity.DriverStatusActivity.city;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_engine_hrs;
import static com.the_tms.ui.activity.DriverStatusActivity.odometerFinalReading;
import static com.the_tms.ui.activity.DriverStatusActivity.state;
import static com.the_tms.ui.activity.DriverStatusActivity.txtLabelCurrentStatus;

/**
 * Created by Creative Mantra
 */

public class ExemptionActivity extends BaseActivity implements BaseView, View.OnClickListener
{
    private static final String TAG = ExemptionActivity.class.getSimpleName();
    private ExemptionViewModel mViewModel;
    private EditText mEdtAddress, mEdtNotes;
    //RadioGroup exemptionsRadioGroup;
    private DBLogs dbLogs;
    CheckBox emergency, adverseCondition, hundredMileRadius, haulException, agriculturalExemption;
    int tableId;
    String existingExemptionName = "";
    String [] existingExemptionNameArr;
    private Menu menu;


    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_exemption, null);
        addLayoutToContainer(v);
        mViewModel = new ExemptionViewModel(this);
        dbLogs = new DBLogs(this);
        tableId = getIntent().getIntExtra("tableId",0);
        System.out.println("Table Id from Exemption "+tableId);
        initView(v);
    }

    @Override
    public String getActionTitle() {
        return getResources().getString(R.string.exemption);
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
        emergency = (CheckBox)view.findViewById(R.id.emergency);
        adverseCondition = (CheckBox)view.findViewById(R.id.adverseCondition);
        hundredMileRadius = (CheckBox)view.findViewById(R.id.hundredMileRadius);
        haulException = (CheckBox)view.findViewById(R.id.haulException);
        agriculturalExemption = (CheckBox)view.findViewById(R.id.agriculturalExemption);

        if (!BluetoothDeviceListActivity.bluetoothConnected)
        {
            lowerBanner.setVisibility(View.VISIBLE);
        }
        else
        {
            lowerBanner.setVisibility(View.GONE);
        }

        CheckForCurrentExemption();
        //boolean ExemptionPresent = Arrays.asList(existingExemptionNameArr).contains("Emergency");
        if (SaveSharedPreference.getEmergencyExceptionStatus(this))
        {
            emergency.setChecked(true);
        }

        if (CheckForCurrentExemptionForCurrentShift("Adverse Condition"))
        {
            adverseCondition.setChecked(true);
            adverseCondition.setEnabled(false);
        }
        else
        {
            adverseCondition.setChecked(false);
            adverseCondition.setEnabled(true);
        }

        if (SaveSharedPreference.getAgriculturalExemptionStatus(ExemptionActivity.this))
        {
            agriculturalExemption.setChecked(true);
        }
        else
        {
            agriculturalExemption.setChecked(false);
        }

        emergency.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener()
        {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    new MaterialDialog.Builder(ExemptionActivity.this)
                            .title("Emergency")
                            .content("Emergency conditions are declared by the President, state governors, and/or the FMCSA. If an official federal or state institution has not acknowledged an emergency state, the exemption is not applicable.")
                            .positiveText("OK")
                            .onPositive(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    //dbLogs.updateExemptionName(tableId, "Emergency");
                                    //dbLogs.updateExemptionNameCopy(tableId, "Emergency");
                                    UpdateExemption("Emergency");
                                    exemptionSelected = "Emergency";
                                    //CheckForCurrentExemption("Emergency");
                                    SaveSharedPreference.EmergencyExceptionStatus(ExemptionActivity.this, true);
                                    SaveSharedPreference.SaveCurrentStatus(ExemptionActivity.this, "Off Duty");
                                    SaveSharedPreference.StatusChanged(ExemptionActivity.this, true);

                                    DBLogs dbLogs = new DBLogs(ExemptionActivity.this);
                                    String selectedStatus=SaveSharedPreference.getDriversSelectedStatus(context);
                                    String csvDbData=getCSVdbModelForInsert(selectedStatus,"","InsertNewRecordForExemptions","");
                                    dbLogs.insertNewTmsRecord333("Off Duty", GetCurrentDate(), GetCurrentTimeStringFormat(), GetCurrentDate(),
                                            GetCurrentTimeStringFormat(),""+SaveSharedPreference.getDayCount(ExemptionActivity.this),
                                            ""+SaveSharedPreference.getWeekCounter(ExemptionActivity.this),"", "",
                                            GetCurrentDateForDB()+" "+GetCurrentTimeStringFormatForDB()+":00",
                                            GetCurrentDateForDB()+" "+GetCurrentTimeStringFormatForDB()+":00", getTotal_engine_hrs, odometerFinalReading, state, city,csvDbData);

                                    dbLogs.updateSequenceValue();
                                    dbLogs.insertIntoTmsRecordCopy333("Off Duty", GetCurrentDate(), GetCurrentTimeStringFormat(), GetCurrentDate(),
                                            GetCurrentTimeStringFormat(),""+SaveSharedPreference.getDayCount(ExemptionActivity.this),
                                            ""+SaveSharedPreference.getWeekCounter(ExemptionActivity.this), "", "",
                                            GetCurrentDateForDB()+" "+GetCurrentTimeStringFormatForDB()+":00",
                                            GetCurrentDateForDB()+" "+GetCurrentTimeStringFormatForDB()+":00", getTotal_engine_hrs, odometerFinalReading, state, city,csvDbData);

                                    dbLogs.close();

                                    adverseCondition.setEnabled(false);
                                    hundredMileRadius.setEnabled(false);
                                    haulException.setEnabled(false);
                                }
                            })
                            .negativeText("Cancel")
                            .onNegative(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    dialog.dismiss();
                                    if (!SaveSharedPreference.getEmergencyExceptionStatus(ExemptionActivity.this))
                                    {
                                        emergency.setChecked(false);
                                    }
                                }
                            })
                            .show();

                }
                else
                {
                    adverseCondition.setEnabled(true);
                    adverseCondition.setChecked(false);
                    hundredMileRadius.setEnabled(true);
                    hundredMileRadius.setChecked(false);
                    haulException.setChecked(false);

                    exemptionSelected="0"; // 24 octo ......is it required to add in all exemption?
                    SaveSharedPreference.SixteenHourHaul(ExemptionActivity.this, false);
                    //SaveSharedPreference.AdverseExemptionsEnabled(ExemptionActivity.this, false);
                    SaveSharedPreference.HundredMileRadius(ExemptionActivity.this, false);
                    SaveSharedPreference.EmergencyExceptionStatus(ExemptionActivity.this, false);
                }
            }
        });


        /*if (SaveSharedPreference.getAdverseExemptionsStatus(ExemptionActivity.this))
        {
            adverseCondition.setChecked(true);
            adverseCondition.setEnabled(false);
        }*/
        adverseCondition.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener()
        {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    new MaterialDialog.Builder(ExemptionActivity.this)
                            .title("Adverse Condition")
                            .content("Warning if selected that a adverse driving conditions qualifies as “This exemption only works when the adverse driving conditions could not have been known before the start of a drive. Circumstances include weather changes, such as unexpected fog, snow, or the closure of a road due to unforeseen events, like an accident.")
                            .positiveText("OK")
                            .onPositive(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    if (!CheckForCurrentExemptionForCurrentShift("Adverse Condition"))
                                    {
                                        //dbLogs.updateExemptionName(tableId, "Adverse Conditions");
                                        //dbLogs.updateExemptionNameCopy(tableId, "Adverse Conditions");
                                        UpdateExemption("Adverse Conditions");
                                        exemptionSelected = "Adverse Conditions";
                                        //CheckForCurrentExemption("Adverse Conditions");
                                        Toast.makeText(ExemptionActivity.this, "clicked", Toast.LENGTH_SHORT).show();
                                        //SaveSharedPreference.AdverseExemptionsEnabled(ExemptionActivity.this, true);
                                        adverseCondition.setChecked(true);
                                        adverseCondition.setEnabled(false);
                                    }
                                }
                            })
                            .negativeText("Cancel")
                            .onNegative(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    dialog.dismiss();
                                    if (!CheckForCurrentExemptionForCurrentShift("Adverse Conditions"))
                                    {
                                        adverseCondition.setChecked(false);
                                    }
                                    /*if (!SaveSharedPreference.getAdverseExemptionsStatus(ExemptionActivity.this))
                                    {
                                        adverseCondition.setChecked(false);
                                    }*/

                                }
                            })
                            .show();
                }
            }
        });


        if (SaveSharedPreference.getHundredMileRadiusStatus(ExemptionActivity.this))
        {
            hundredMileRadius.setChecked(true);
            hundredMileRadius.setEnabled(false);
            haulException.setEnabled(true);
        }
        else
        {
            haulException.setEnabled(false);
        }

        hundredMileRadius.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener()
        {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    new MaterialDialog.Builder(ExemptionActivity.this)
                            .title("100 mile radius")
                            .content("Are you sure you want to opt for Hundred Mile Radius")
                            .positiveText("OK")
                            .onPositive(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    //dbLogs.updateExemptionName(tableId, "100 Mile Radius");
                                    //dbLogs.updateExemptionNameCopy(tableId, "100 Mile Radius");
                                    UpdateExemption("100 Mile Radius");
                                    exemptionSelected = "100 Mile Radius";
                                    //CheckForCurrentExemption("100 Mile Radius");
                                    hundredMileRadius.setEnabled(false);
                                    hundredMileRadius.setChecked(true);

                                    SaveSharedPreference.HundredMileRadius(ExemptionActivity.this, true);

                                    if (!adverseCondition.isChecked())
                                    {
                                        haulException.setEnabled(true);
                                    }

                                    //Toast.makeText(ExemptionActivity.this, "Clicked", Toast.LENGTH_SHORT).show();
                                    System.out.println("Exception --> 100 Mile Radius");
                                }
                            })
                            .negativeText("Cancel")
                            .onNegative(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    dialog.dismiss();
                                    if (!SaveSharedPreference.getHundredMileRadiusStatus(ExemptionActivity.this))
                                    {
                                        hundredMileRadius.setChecked(false);
                                        /*if (!SaveSharedPreference.getSixteenHourHaulStatus(ExemptionActivity.this))
                                        {
                                            haulException.setEnabled(false);
                                        }*/

                                    }
                                }
                            })
                            .show();

                }
                /*else
                {
                    SaveSharedPreference.HundredMileRadius(ExemptionActivity.this, false);
                    hundredMileRadius.setChecked(false);
                    haulException.setEnabled(false);
                }*/
            }
        });



        if (CheckForCurrentExemptionForCurrentShift("16 Hour Short Haul Exception"))
        {
            haulException.setChecked(true);
            haulException.setEnabled(false);
            if (CheckForCurrentExemptionForCurrentShift("16 Hour Short Haul Exception"))
            {
                adverseCondition.setEnabled(false);
            }

        }


        haulException.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener()
        {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    new MaterialDialog.Builder(ExemptionActivity.this)
                            .title("16 Hour Short Haul Exception")
                            .content("16 Hour Short haul exemption can happen 1 time every cycle for short haul drivers.")
                            .positiveText("OK")
                            .negativeText("Cancel")
                            .onPositive(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    //dbLogs.updateExemptionName(tableId, "16 Hour Short Haul");
                                    //dbLogs.updateExemptionNameCopy(tableId, "16 Hour Short Haul");
                                    UpdateExemption("16 Hour Short Haul Exception");
                                    exemptionSelected = "16 Hour Short Haul Exception";
                                    //CheckForCurrentExemption("16 Hour Short Haul");
                                    adverseCondition.setEnabled(false);

                                    //DriverStatusActivity driverStatusActivity = new DriverStatusActivity();
                                    //driverStatusActivity.SixteenHourHaul(ExemptionActivity.this);

                                    SaveSharedPreference.SixteenHourHaul(ExemptionActivity.this, true);
                                    System.out.println("Exception --> 16 Hour Short Haul added");
                                }
                            })
                            .onNegative(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    haulException.setChecked(false);
                                }
                            })
                            .show();
                }

            }
        });

        agriculturalExemption.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener()
        {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked)
            {
                if (isChecked)
                {
                    new MaterialDialog.Builder(ExemptionActivity.this)
                            .title("Agricultural Exemption")
                            .content("Are you sure you want to opt for Agricultural Exemption")
                            .positiveText("OK")
                            .negativeText("Cancel")
                            .onPositive(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    agriculturalExemption.setChecked(true);
                                    exemptionSelected = "Agricultural Exemption";

                                    UpdateExemption("Agricultural Exemption");
                                    InsertNewRecordForAgriculturalExemption();
                                    txtLabelCurrentStatus.setText("Agricultural Exemption");
                                    SaveSharedPreference.agriculturalExemption(ExemptionActivity.this, true);
                                    dialog.dismiss();
                                }
                            })
                            .onNegative(new MaterialDialog.SingleButtonCallback() {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    agriculturalExemption.setChecked(false);
                                    SaveSharedPreference.agriculturalExemption(ExemptionActivity.this, false);
                                    dialog.dismiss();
                                }
                            })
                            .show();
                }
                else
                {
                    SaveSharedPreference.agriculturalExemption(ExemptionActivity.this, false);
                    exemptionSelected = "0";
                }
            }
        });


        mEdtNotes = (EditText) view.findViewById(R.id.edtExemptionNotes);
        findViewById(R.id.txtUpdate).setOnClickListener(this);
        findViewById(R.id.txtCancel).setOnClickListener(this);

        if ("Passenger".equals(cargo_type))
        {
            agriculturalExemption.setVisibility(View.GONE);
        }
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
            case R.id.txtUpdate:
                finish();
                break;

            case R.id.txtCancel:
                finish();
                break;

        }
    }

    public void RefreshTableIdInfo()
    {
        final Cursor cursor = dbLogs.getRecordToUpdatePerMinute();
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                tableId = Integer.valueOf(cursor.getString(cursor.getColumnIndex("_id")));
            }
        }
    }




    public void CheckForCurrentExemption()
    {
        RefreshTableIdInfo();
        final Cursor getAdverseConstionStatus = dbLogs.getExemptionStatusForCurrentRecord(tableId);
        String currentShift = dbLogs.GetMaxShiftCount();
        if (getAdverseConstionStatus != null)
        {
            while (getAdverseConstionStatus.moveToNext())
            {
                existingExemptionName = getAdverseConstionStatus.getString(getAdverseConstionStatus.getColumnIndex("exemption_name"));
                existingExemptionNameArr = existingExemptionName.split(",");
            }
        }
    }

    public void UpdateExemption(String exemptionName)
    {
        CheckForCurrentExemption();
        if ("".equals(existingExemptionName))
        {
            dbLogs.updateExemptionName(tableId, exemptionName);
            dbLogs.updateExemptionNameCopy(tableId, exemptionName);
        }
        else
        {
            dbLogs.updateExemptionName(tableId, existingExemptionName+","+exemptionName);
            dbLogs.updateExemptionNameCopy(tableId, existingExemptionName+","+exemptionName);
        }
    }

    public boolean CheckForCurrentExemptionForCurrentShift(String exemptionName)
    {
        RefreshTableIdInfo();
        /*final Cursor getCurrentShiftCountCursor = dbLogs.GetCurrentDayShiftCount(GetCurrentDate());

        if (getCurrentShiftCountCursor != null) {
            while (getCurrentShiftCountCursor.moveToNext()) {
                currentShift = getCurrentShiftCountCursor.getString(getCurrentShiftCountCursor.getColumnIndex("shift_count"));

            }
        }*/
        String currentShift = dbLogs.GetMaxShiftCount();
        Cursor getExemptionStatusForCurrentShiftCursor = null;
        RefreshTableIdInfo();
        if (tableId > 0)
        {
            getExemptionStatusForCurrentShiftCursor = dbLogs.checkForExemptionForCurrentShift(currentShift, exemptionName);
        }




        if (getExemptionStatusForCurrentShiftCursor != null && getExemptionStatusForCurrentShiftCursor.getCount() > 0) {
            return true;
        }
        else
        {
            return false;
        }
    }

    public void InsertNewRecordForAgriculturalExemption()
    {

        DecimalFormat formatter = new DecimalFormat("00.00");
        String timeValue = GetCurrentTimeStringFormat();
        String dateValue = GetCurrentDate();
        String dateValueDB = GetCurrentDateForDB();
        String end_time = GetCurrentDate();
        float selectedTime = GetCurrentTime();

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


        SaveSharedPreference.SaveDriversSelectedStatus(context,"Agricultural Exemption");
        //String selectedStatus=SaveSharedPreference.getDriversSelectedStatus(context);
        String csvDbData=getCSVdbModelForInsert("Agricultural Exemption","","InsertNewRecordForAgriculturalExemption","");

        if(dbLogs.insertNewTmsRecord333("Agricultural Exemption",dateValue,
                formatter.format(selectedTime), end_time, GetCurrentTimeStringFormat(),""+SaveSharedPreference.getDayCount(ExemptionActivity.this),
                ""+SaveSharedPreference.getWeekCounter(context),
                "", "", endDateForDB +" "+timeForDB, dateValueDB+" "+startTimeForDB, "0", odometerFinalReading, state, city,csvDbData))
        {
            //update sequence value from squence table whiich is auto increamented value ;
            dbLogs.updateSequenceValue();


            dbLogs.insertIntoTmsRecordCopy333("Agricultural Exemption",dateValue,
                    formatter.format(selectedTime), end_time, GetCurrentTimeStringFormat(),""+SaveSharedPreference.getDayCount(ExemptionActivity.this),
                    ""+SaveSharedPreference.getWeekCounter(context),
                    "", "", endDateForDB +" "+timeForDB, dateValueDB+" "+startTimeForDB, "0", odometerFinalReading, state, city,csvDbData);
        }
        else
        {
            Toast.makeText(getApplicationContext(), "Could not Insert Record", Toast.LENGTH_SHORT).show();
        }

        DriverStatusActivity.getCurrentStatus = "1";
        DriverStatusActivity.trip_status_value = "8";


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
