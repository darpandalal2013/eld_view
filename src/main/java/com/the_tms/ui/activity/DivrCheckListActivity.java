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

public class DivrCheckListActivity extends Activity implements View.OnClickListener
{
    ListView divrListView;
    ArrayList<Model> listViewModels = new ArrayList<Model>();
    DBLogs dbLogs;
    public static int postion;
    CheckBox[] checkboxViewHolder = new CheckBox[39];
    EditText[] checkboxContent = new EditText[39];
    String dvir_column_id = "", dvir_data = "", dvir_data_status = "", dvir_data_values = "", currentDate = "";
    public static CustomTextView saveBtn, cancelBtn;
    String[] PartNames = new String[]
            {
                    "Air Compressor",
                    "Airlines",
                    "Battery",
                    "Belts and Hoses",
                    "Body",
                    "Brake Accessories",
                    "Brakes(Parking)",
                    "Brakes",
                    "Clutch",
                    "Coupling Devices",
                    "Defroster/Heater",
                    "Drive Line",
                    "Engine",
                    "Exhaust",
                    "Fifth Wheel",
                    "Fluid Levels",
                    "Frame/Assembly",
                    "Front Axle",
                    "Fuel Tanks",
                    "Horn",
                    "Lights",
                    "Mirrors",
                    "Muffler",
                    "Oil Pressure",
                    "Radiator",
                    "Reflectors",
                    "Safety Equipment",
                    "Starter",
                    "Steering",
                    "Suspension System",
                    "Tire",
                    "Chains",
                    "Tires",
                    "Transmission",
                    "Trip Recorder",
                    "Wheels and Rims",
                    "Windows",
                    "Windshield Wipers",
                    "other"
            };

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.divr_check_list_activity);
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
        checkboxViewHolder[15] = (CheckBox)findViewById(R.id.checkboxViewHolder15);
        checkboxViewHolder[16] = (CheckBox)findViewById(R.id.checkboxViewHolder16);
        checkboxViewHolder[17] = (CheckBox)findViewById(R.id.checkboxViewHolder17);
        checkboxViewHolder[18] = (CheckBox)findViewById(R.id.checkboxViewHolder18);
        checkboxViewHolder[19] = (CheckBox)findViewById(R.id.checkboxViewHolder19);
        checkboxViewHolder[20] = (CheckBox)findViewById(R.id.checkboxViewHolder20);
        checkboxViewHolder[21] = (CheckBox)findViewById(R.id.checkboxViewHolder21);
        checkboxViewHolder[22] = (CheckBox)findViewById(R.id.checkboxViewHolder22);
        checkboxViewHolder[23] = (CheckBox)findViewById(R.id.checkboxViewHolder23);
        checkboxViewHolder[24] = (CheckBox)findViewById(R.id.checkboxViewHolder24);
        checkboxViewHolder[25] = (CheckBox)findViewById(R.id.checkboxViewHolder25);
        checkboxViewHolder[26] = (CheckBox)findViewById(R.id.checkboxViewHolder26);
        checkboxViewHolder[27] = (CheckBox)findViewById(R.id.checkboxViewHolder27);
        checkboxViewHolder[28] = (CheckBox)findViewById(R.id.checkboxViewHolder28);
        checkboxViewHolder[29] = (CheckBox)findViewById(R.id.checkboxViewHolder29);
        checkboxViewHolder[30] = (CheckBox)findViewById(R.id.checkboxViewHolder30);
        checkboxViewHolder[31] = (CheckBox)findViewById(R.id.checkboxViewHolder31);
        checkboxViewHolder[32] = (CheckBox)findViewById(R.id.checkboxViewHolder32);
        checkboxViewHolder[33] = (CheckBox)findViewById(R.id.checkboxViewHolder33);
        checkboxViewHolder[34] = (CheckBox)findViewById(R.id.checkboxViewHolder34);
        checkboxViewHolder[35] = (CheckBox)findViewById(R.id.checkboxViewHolder35);
        checkboxViewHolder[36] = (CheckBox)findViewById(R.id.checkboxViewHolder36);
        checkboxViewHolder[37] = (CheckBox)findViewById(R.id.checkboxViewHolder37);
        checkboxViewHolder[38] = (CheckBox)findViewById(R.id.checkboxViewHolder38);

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
        checkboxContent[15] = (EditText)findViewById(R.id.checkboxContent15);
        checkboxContent[16] = (EditText)findViewById(R.id.checkboxContent16);
        checkboxContent[17] = (EditText)findViewById(R.id.checkboxContent17);
        checkboxContent[18] = (EditText)findViewById(R.id.checkboxContent18);
        checkboxContent[19] = (EditText)findViewById(R.id.checkboxContent19);
        checkboxContent[20] = (EditText)findViewById(R.id.checkboxContent20);
        checkboxContent[21] = (EditText)findViewById(R.id.checkboxContent21);
        checkboxContent[22] = (EditText)findViewById(R.id.checkboxContent22);
        checkboxContent[23] = (EditText)findViewById(R.id.checkboxContent23);
        checkboxContent[24] = (EditText)findViewById(R.id.checkboxContent24);
        checkboxContent[25] = (EditText)findViewById(R.id.checkboxContent25);
        checkboxContent[26] = (EditText)findViewById(R.id.checkboxContent26);
        checkboxContent[27] = (EditText)findViewById(R.id.checkboxContent27);
        checkboxContent[28] = (EditText)findViewById(R.id.checkboxContent28);
        checkboxContent[29] = (EditText)findViewById(R.id.checkboxContent29);
        checkboxContent[30] = (EditText)findViewById(R.id.checkboxContent30);
        checkboxContent[31] = (EditText)findViewById(R.id.checkboxContent31);
        checkboxContent[32] = (EditText)findViewById(R.id.checkboxContent32);
        checkboxContent[33] = (EditText)findViewById(R.id.checkboxContent33);
        checkboxContent[34] = (EditText)findViewById(R.id.checkboxContent34);
        checkboxContent[35] = (EditText)findViewById(R.id.checkboxContent35);
        checkboxContent[36] = (EditText)findViewById(R.id.checkboxContent36);
        checkboxContent[37] = (EditText)findViewById(R.id.checkboxContent37);
        checkboxContent[38] = (EditText)findViewById(R.id.checkboxContent38);



        for (int i=0; i<39; i++)
        {
            checkboxViewHolder[i].setText(PartNames[i]);
        }

        if (dbLogs.getNoRecordsDvirTableForCurrentDay(currentDate) > 0)
        {
            final Cursor cursor = dbLogs.getDvirRecordsForCurrentDateOnly(currentDate);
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

                    //itemChecked.add(Integer.valueOf(dvir_column_id), Boolean.valueOf(dvir_data_status));
                    //itemCheckedValues.add(Integer.valueOf(dvir_column_id), dvir_data_values);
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

        checkboxViewHolder[15].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[15].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("15");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+16);
                    checkboxContent[15].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[16].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[16].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("16");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+16);
                    checkboxContent[16].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[17].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[17].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("17");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+17);
                    checkboxContent[17].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[18].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[18].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("18");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+18);
                    checkboxContent[18].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[19].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[19].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("19");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+19);
                    checkboxContent[19].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[20].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[20].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("20");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+20);
                    checkboxContent[20].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[21].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[21].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("21");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+21);
                    checkboxContent[21].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[22].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[22].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("22");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+22);
                    checkboxContent[22].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[23].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[23].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("23");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+23);
                    checkboxContent[23].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[24].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[24].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("24");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+24);
                    checkboxContent[24].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[25].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[25].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("25");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+25);
                    checkboxContent[25].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[26].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[26].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("26");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+26);
                    checkboxContent[26].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[27].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[27].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("27");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+27);
                    checkboxContent[27].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[28].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[28].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("28");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+28);
                    checkboxContent[28].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[29].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[29].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("29");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+29);
                    checkboxContent[29].setVisibility(View.GONE);
                }
            }
        });

        checkboxViewHolder[30].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[30].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("30");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+30);
                    checkboxContent[30].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[31].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[31].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("31");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+31);
                    checkboxContent[31].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[32].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[32].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("32");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+32);
                    checkboxContent[32].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[33].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[33].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("33");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+33);
                    checkboxContent[33].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[34].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[34].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("34");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+34);
                    checkboxContent[34].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[35].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[35].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("35");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+35);
                    checkboxContent[35].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[36].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[36].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("36");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+36);
                    checkboxContent[36].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[37].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[37].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("37");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+37);
                    checkboxContent[37].setVisibility(View.GONE);
                }
            }
        });
        checkboxViewHolder[38].setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
            {
                if (isChecked)
                {
                    checkboxContent[38].setVisibility(View.VISIBLE);
                    addNoDescriptionByDeFault("38");
                }
                else
                {
                    resetCheckBoxStatusIfChanges(""+38);
                    checkboxContent[38].setVisibility(View.GONE);
                }
            }
        });

        for (int i = 0; i<PartNames.length; i++)
        {
            Model model = new Model();
            model.setCheckBoxName(PartNames[i]);
            model.setCheckBoxTextContent("");
            int noOfRecords = dbLogs.getNoRecordsDvirTableForCurrentDay(currentDate);
            if (noOfRecords < 39)
            {
                dbLogs.insertTmsDvirData(""+i,currentDate,PartNames[i],"false", "");
            }
            else
            {

            }
            listViewModels.add(model);
        }
        //divrListView.setAdapter(new DivrAdapter(DivrCheckListActivity.this, R.mipmap.ic_launcher ,listViewModels));
    }

    public void resetCheckBoxStatusIfChanges(String position)
    {
        if (dbLogs.getNoRecordsDvirTableForCurrentDay(currentDate) > 0)
        {
            checkboxContent[Integer.valueOf(position)].setText("");
            //checkboxViewHolder[Integer.valueOf(position)].setChecked(false);
            dbLogs.updateDvirData(position, currentDate, "false", "");
        }
    }

    public void addNoDescriptionByDeFault(String position)
    {
        if (dbLogs.getNoRecordsDvirTableForCurrentDay(currentDate) > 0)
        {
            checkboxContent[Integer.valueOf(position)].setText(" ");
            //checkboxViewHolder[Integer.valueOf(position)].setChecked(false);
            dbLogs.updateDvirData(position, currentDate, "false", "");
        }
    }

    @Override
    public void onClick(View v)
    {
        if (v == saveBtn)
        {
            for (int i=0; i<39; i++)
            {
                String content = checkboxContent[i].getText().toString();
                if (!"".equals(content))
                {
                    //System.out.println("position --> "+i+", content --> "+content);
                    dbLogs.updateDvirData(""+i,currentDate,"true",content);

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
