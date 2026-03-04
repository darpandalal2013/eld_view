package com.the_tms.ui.activity;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;

import com.the_tms.models.Model;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.utils.DBLogs;
import com.tms.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.TimeZone;

import static com.the_tms.ui.base.BaseActivity.driverTimeZone;

/**
 * Created by Amlan on 5/29/2017.
 */

public class AddRemoveDefectUnits extends Activity implements View.OnClickListener
{

    ListView divrListView;
    ArrayList<Model> listViewModels = new ArrayList<Model>();
    public static CustomTextView saveBtn;
    DBLogs dbLogs;
    CheckBox[] checkboxViewHolder = new CheckBox[15];
    EditText[] checkboxContent = new EditText[15];
    String dvir_column_id = "", dvir_data = "", dvir_data_status = "", dvir_data_values = "", currentDate = "";
    String[] PartNames = new String[]
            {
                    "Brake Connections",
                    "Brakes",
                    "Coupling Device",
                    "King Pin",
                    "Hitch",
                    "Landing Gear",
                    "Lights- ALL",
                    "Reflectors",
                    "Reflective Tape",
                    "Roof",
                    "Suspension System",
                    "Tarpaulin",
                    "Tires",
                    "Wheels/Rims",
                    "Other"
            };

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.divr_check_list_activity2);
        dbLogs = new DBLogs(this);
        saveBtn = (CustomTextView)findViewById(R.id.saveBtn);
        saveBtn.setOnClickListener(this);
        currentDate = getIntent().getStringExtra("currentDate");
        checkboxViewHolder[0] = (CheckBox)findViewById(R.id.checkboxViewHolder0);
        checkboxViewHolder[1] = (CheckBox)findViewById(R.id.checkboxViewHolder1);
        checkboxViewHolder[2] = (CheckBox)findViewById(R.id.checkboxViewHolder2);
        checkboxViewHolder[3] = (CheckBox)findViewById(R.id.checkboxViewHolder3);
        checkboxViewHolder[4] = (CheckBox)findViewById(R.id.checkboxViewHolder4);
        checkboxViewHolder[5] = (CheckBox)findViewById(R.id.checkboxViewHolder5);
        checkboxViewHolder[6] = (CheckBox)findViewById(R.id.checkboxViewHolder6);
        checkboxViewHolder[7] = (CheckBox)findViewById(R.id.checkboxViewHolder7);
        checkboxViewHolder[8] = (CheckBox)findViewById(R.id.checkboxViewHolder8);
        checkboxViewHolder[9] = (CheckBox)findViewById(R.id.checkboxViewHolder9);
        checkboxViewHolder[10] = (CheckBox)findViewById(R.id.checkboxViewHolder10);
        checkboxViewHolder[11] = (CheckBox)findViewById(R.id.checkboxViewHolder11);
        checkboxViewHolder[12] = (CheckBox)findViewById(R.id.checkboxViewHolder12);
        checkboxViewHolder[13] = (CheckBox)findViewById(R.id.checkboxViewHolder13);
        checkboxViewHolder[14] = (CheckBox)findViewById(R.id.checkboxViewHolder14);

        checkboxContent[0] = (EditText)findViewById(R.id.checkboxContent0);
        checkboxContent[1] = (EditText)findViewById(R.id.checkboxContent1);
        checkboxContent[2] = (EditText)findViewById(R.id.checkboxContent2);
        checkboxContent[3] = (EditText)findViewById(R.id.checkboxContent3);
        checkboxContent[4] = (EditText)findViewById(R.id.checkboxContent4);
        checkboxContent[5] = (EditText)findViewById(R.id.checkboxContent5);
        checkboxContent[6] = (EditText)findViewById(R.id.checkboxContent6);
        checkboxContent[7] = (EditText)findViewById(R.id.checkboxContent7);
        checkboxContent[8] = (EditText)findViewById(R.id.checkboxContent8);
        checkboxContent[9] = (EditText)findViewById(R.id.checkboxContent9);
        checkboxContent[10] = (EditText)findViewById(R.id.checkboxContent10);
        checkboxContent[11] = (EditText)findViewById(R.id.checkboxContent11);
        checkboxContent[12] = (EditText)findViewById(R.id.checkboxContent12);
        checkboxContent[13] = (EditText)findViewById(R.id.checkboxContent13);
        checkboxContent[14] = (EditText)findViewById(R.id.checkboxContent14);

        for (int i=0; i<15; i++)
        {
            checkboxViewHolder[i].setText(PartNames[i]);
        }

        if (dbLogs.getNoRecordsDvirTableForCurrentDayTwo(currentDate) > 0)
        {
            final Cursor cursor = dbLogs.getDvirRecordsForCurrentDateOnlyTwo(currentDate);
            if (cursor != null)
            {
                while (cursor.moveToNext())
                {
                    dvir_column_id = cursor.getString(cursor.getColumnIndex("dvir_column_id"));
                    dvir_data = cursor.getString(cursor.getColumnIndex("dvir_data"));
                    dvir_data_status = cursor.getString(cursor.getColumnIndex("dvir_data_status"));
                    dvir_data_values = cursor.getString(cursor.getColumnIndex("dvir_data_values"));

                    if ("true".equals(dvir_data_status))
                    {
                        checkboxViewHolder[Integer.valueOf(dvir_column_id)].setChecked(true);
                        checkboxContent[Integer.valueOf(dvir_column_id)].setVisibility(View.VISIBLE);
                        checkboxContent[Integer.valueOf(dvir_column_id)].setText(dvir_data_values);
                    }

                }
            }
        }

        checkboxViewHolder[0].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[0].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("0");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+0);
                    checkboxContent[0].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[1].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[1].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("1");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+1);
                    checkboxContent[1].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[2].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[2].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("2");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+2);
                    checkboxContent[2].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[3].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[3].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("3");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+3);
                    checkboxContent[3].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[4].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[4].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("4");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+4);
                    checkboxContent[4].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[5].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[5].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("5");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+5);
                    checkboxContent[5].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[6].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[6].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("6");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+6);
                    checkboxContent[6].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[7].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[7].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("7");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+7);
                    checkboxContent[7].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[8].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[8].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("8");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+8);
                    checkboxContent[8].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[9].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[9].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("9");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+9);
                    checkboxContent[9].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[10].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[10].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("10");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+10);
                    checkboxContent[10].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[11].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[11].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("11");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+11);
                    checkboxContent[11].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[12].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[12].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("12");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+12);
                    checkboxContent[12].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[13].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[13].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("13");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+13);
                    checkboxContent[13].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[14].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[14].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("14");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+14);
                    checkboxContent[14].setVisibility(View.GONE);
                }
            }
        });

        for (int i = 0; i<PartNames.length; i++)
        {
            Model model = new Model();
            model.setCheckBoxName(PartNames[i]);
            model.setCheckBoxTextContent("");
            int noOfRecords = dbLogs.getNoRecordsDvirTableForCurrentDayTwo(currentDate);
            if (noOfRecords < 15)
            {
                dbLogs.insertTmsDvirDataTwo(""+i,currentDate,PartNames[i],"false", "");
            }
            else
            {

            }
            listViewModels.add(model);
        }
    }


    public void addNoDescriptionByDeFault(String position)
    {
        if (dbLogs.getNoRecordsDvirTableForCurrentDay(currentDate) > 0)
        {
            checkboxContent[Integer.valueOf(position)].setText(" ");
            //checkboxViewHolder[Integer.valueOf(position)].setChecked(false);
            dbLogs.updateDvirDataTwo(position, currentDate, "false", "");
        }
    }

    public void resetCheckBoxStatusIfChanges(String position)
    {
        if (dbLogs.getNoRecordsDvirTableForCurrentDayTwo(currentDate) > 0)
        {
            checkboxContent[Integer.valueOf(position)].setText("");
            //checkboxViewHolder[Integer.valueOf(position)].setChecked(false);
            dbLogs.updateDvirDataTwo(position, currentDate, "false", "");
        }
    }

    @Override
    public void onClick(View v)
    {
        if (v == saveBtn)
        {
            for (int i=0; i<15; i++)
            {
                String content = checkboxContent[i].getText().toString();
                if (!"".equals(content))
                {
                    //System.out.println("position --> "+i+", content --> "+content);
                    dbLogs.updateDvirDataTwo(""+i,currentDate,"true",content);
                }

            }
            finish();
        }
    }

    public static String GetCurrentDateForDB()
    {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        return dateFormat.format(calendar.getTime());
    }


    @Override
    public void onBackPressed() {
        this.finish();
    }
}
