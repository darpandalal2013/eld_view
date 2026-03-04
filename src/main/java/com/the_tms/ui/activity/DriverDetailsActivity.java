package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import androidx.annotation.NonNull;
import android.text.Editable;
import android.text.Selection;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.the_tms.service.GpsService;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomEditText;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.ui.activity.CustomApplication.customApplication;
import static com.the_tms.ui.activity.DriverStatusActivity.fuel_type;
import static com.the_tms.ui.activity.DriverStatusActivity.vin;
import static com.the_tms.utils.TMSConstant.AddNewTrailerAPI;
import static com.the_tms.utils.TMSConstant.AddNewTruckAPI;
import static com.the_tms.utils.TMSConstant.FetchDriverDetailsAPI;
import static com.the_tms.utils.TMSConstant.GetTrailerMakeAPI;

public class DriverDetailsActivity extends BaseActivity implements BaseView, View.OnClickListener
{

    private static final String TAG = DriverDetailsActivity.class.getSimpleName();
    EditText mEdtDriverName, mEdtDriver, mEdtTimeZone, mEdtVinNumber;
    EditText mEdtEldId, mEdtCompany, mEdtLicense, mEdtLicenseState;
    private Menu menu;
    CheckBox mCbCoDriver;
    com.victor.loading.rotate.RotateLoading rotateLoading;
    OkHttpClient client = new OkHttpClient();
    TextView mEdtTrailer, mEdtCoDriver;
    String driver_id = "", driver_name, driver_no, tractor_id, tractor_no, trailor_no, time_zone_id, time_zone, vin_no,
            eld_id, company_id, company, license_no, license_state, hos_type, selected_trailer="", co_driver, co_driver_id,
            new_day_hour,meditVinNum="";
    String [] exemption_lists, trailer_list, co_drivers_list, make_id_array, make_title, model_id, model_title;
    String [] driver_first_name, driver_last_name, driver_id_list, nameOfTheDriver;
    String [] trailer_list_ids, unit_numbers, truck_list_ids, truck_unit_nos, fuel_type_lists,truck_vin_number;
    String [] fuelTypes = {"Gasoline","SpecialDiesel","Gasohol","Propane","LNG","CNG","Ethanol","Methanol","E-85","M-85","A55","Biodiesel","Diesel"};
    String [] states = {"Alaska,AK","Arizona,AZ","Arkansas,AR","California,CA","Colorado,CO","Connecticut,CT","Delaware,DE","District of Columbia,DC",
            "Florida,FL","Georgia,GA","Guam,GU","Hawaii,HI","Idaho,ID","Illinois,IL","Indiana,IN","Iowa,IA","Kansas,KS","Kentucky,KY","Louisiana,LA",
            "Maine,ME","Maryland,MD","Massachusetts,MH","Michigan,MI","Micronesia,FM","Minnesota,MN","Mississippi,MS","Missouri,MO",
            "Montana,MT","Nebraska,NE","Nevada,NV","New Hampshire,NH","New Jersey,NJ","New Mexico,NM","New York,NY","North Carolina,NC",
            "North Dakota,ND","Northern Marianas Islands,MP","Ohio,OH","Oklahoma,OK","Oregon,OR","Palau,PW","Pennsylvania,PA","Puerto Rico,PR",
            "Rhode Island,RI","South Carolina,SC","South Dakota,SD","Tennessee,TN","Texas,TX","Utah,UT","Vermont,VT","Virginia,VA","Virgin Islands,VI",
            "Washington,WA","West Virginia,WV","Wisconsin,WI","Wyoming,WY"};
    private String token, header;
    static String truck_make_id = "", truck_model_id = "";
    String cargo_type = "";
    String us_dot = "";

    String [] driverId, startTime, endTime, prevStatus, newStatus;

    String result = "";
    String getTractor_id = "";
    String msg = "";
    CustomTextView txtDriverConfirmDetails, mEdtTractor;
    CustomEditText tripNumber;
    DBLogs dbLogs;

    String unit_no = "", license_state_number = "", license_plate_no = "", make_id = "", model = "",
            year = "", vin_no_truck = "" ;
    static String truck_fuel_type = "";
    public String driver_email;

    private boolean isInFront;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_driver_details, null);
        addLayoutToContainer(v);
        dbLogs = new DBLogs(DriverDetailsActivity.this);

        if(dbLogs.getProfilesCount() > 0)
        {
            //check
            int latestId=dbLogs.getLastSequenceFromTable();
            if(latestId==0)
            {
                final Cursor singleLatestRecord = dbLogs.getRecordToUpdatePerMinute();//13thOct
                if (singleLatestRecord != null)
                {
                    String idValue1="0";
                    while(singleLatestRecord.moveToNext())
                    {
                         idValue1 = singleLatestRecord.getString(singleLatestRecord.getColumnIndex("_id"));
                    }
                    dbLogs.insertLatestSequenceNum(Integer.parseInt(idValue1));
                }
            }



            dbLogs.deleteOldRecordsFromLogsCopy();
            dbLogs.deleteEngineTableRecords();
            dbLogs.deleteLoginTableRecords();
            dbLogs.deleteFormandMannerRecords();
            dbLogs.deleteDvirDataFromTableOneandTWO();
        }
        else
        {
            dbLogs.insertLatestSequenceNum(Integer.parseInt("0"));
        }




        initView(v);
      //  sendLastRecordToDummy();

        if(loginFlag==2)
        {
           //showDialogAtStartForOdo(this);
        }
//        GetTask task = new GetTask();
//        task.execute();
        GetTaskNewCall();

        Intent i = new Intent(this, GpsService.class);
        startService(i);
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
        rotateLoading = (com.victor.loading.rotate.RotateLoading)view.findViewById(R.id.rotateLoading);
        mEdtDriverName = (EditText) view.findViewById(R.id.edtDriverName);
        mEdtDriver = (EditText) view.findViewById(R.id.edtDriver);
        mEdtTractor = (CustomTextView) view.findViewById(R.id.edtTractor);
        mEdtTractor.setOnClickListener(new View.OnClickListener()
        {
            int position = -1;
            String tmp, fuelType;
            @Override
            public void onClick(View v)
            {
                AlertDialog.Builder builder1 = new AlertDialog.Builder(DriverDetailsActivity.this);
                builder1.setTitle("Select your Truck No.");
                builder1.setSingleChoiceItems(truck_unit_nos, position, new DialogInterface.OnClickListener()
                {
                    @Override
                    public void onClick(DialogInterface dialog, int which)
                    {
                        position = which;
                        tmp = truck_list_ids[which];
                        fuelType = fuel_type_lists[which];
                        vin=truck_vin_number[which];
                        System.out.println("fuelType -> "+fuelType);
                    }
                })
                        .setNeutralButton("Add New Truck", new DialogInterface.OnClickListener()
                        {
                            @Override
                            public void onClick(DialogInterface dialog, int which)
                            {
                                //GetTrailerMake make = new GetTrailerMake();
                                //make.execute();
                                GetTrailerMakeNewCall();
                            }
                        })

                        .setPositiveButton("OK", new DialogInterface.OnClickListener()
                        {
                            @Override
                            public void onClick(DialogInterface dialog, int id)
                            {
                                if (position == -1)
                                {
                                    Toast.makeText(DriverDetailsActivity.this, "Please select a unit number from the list", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                }
                                else
                                {
                                    mEdtTractor.setText("Tractor#: "+truck_unit_nos[position].trim());
                                    mEdtVinNumber.setText(truck_vin_number[position].trim());
                                    DriverStatusActivity.truck_unit_no = ""+truck_unit_nos[position];
                                    truck_fuel_type = fuelType;
                                    fuel_type = fuelType;
                                    tractor_id = tmp;
                                    SaveSharedPreference.SaveTractorId(DriverDetailsActivity.this, tractor_id);
                                    dialog.dismiss();
                                }
                            }
                        });

                AlertDialog dialog = builder1.create();
                dialog.show();

            }

        });

        mEdtTrailer = (TextView) view.findViewById(R.id.edtTrailer);
        mEdtTrailer.setOnClickListener(new View.OnClickListener()
        {
            int position = -1;
            String tmp;
            @Override
            public void onClick(View v)
            {
                AlertDialog.Builder builder1 = new AlertDialog.Builder(DriverDetailsActivity.this);
                builder1.setTitle("Select your Trailer No.");
                builder1.setSingleChoiceItems(unit_numbers, position, new DialogInterface.OnClickListener()
                {
                    @Override
                    public void onClick(DialogInterface dialog, int which)
                    {
                        position = which;
                        tmp = trailer_list_ids[which];
                        //doctorId = doctorIdToBeSent[which];
                    }
                })
                        .setNeutralButton("Add New Trailer", new DialogInterface.OnClickListener()
                        {
                            @Override
                            public void onClick(DialogInterface dialog, int which)
                            {
                                AddTrailerDialogue dialogue = new AddTrailerDialogue();
                                dialogue.showDialog(DriverDetailsActivity.this);
                            }
                        })

                        .setPositiveButton("OK", new DialogInterface.OnClickListener()
                        {
                            @Override
                            public void onClick(DialogInterface dialog, int id)
                            {
                                if (position == -1)
                                {
                                    Toast.makeText(DriverDetailsActivity.this, "Please select a unit number from the list", Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                }
                                else
                                {
                                    mEdtTrailer.setText("Trailer#: "+unit_numbers[position]);
                                    DriverStatusActivity.trailer_unit_no = ""+unit_numbers[position];
                                    selected_trailer = tmp;


                                    String oldtrailer=SaveSharedPreference.getTrailer_unit_no(DriverDetailsActivity.this);
                                    if(oldtrailer!=null)
                                    {
                                        if(oldtrailer.equals( DriverStatusActivity.trailer_unit_no)){
                                            //same selected trailer.

                                        }else{
                                            // update 2nd trailer in DB form and manner

                                            dbLogs.UpdateMultipleTrailerInFormandManner(""+ DriverStatusActivity.trailer_unit_no);

                                        }

                                    }


                                    SaveSharedPreference.saveTrailerId(DriverDetailsActivity.this, selected_trailer);
                                    dialog.dismiss();
                                }
                            }
                        });

                AlertDialog dialog = builder1.create();
                dialog.show();
            }
        });


        mEdtTimeZone = (EditText) view.findViewById(R.id.edtTimeZone);
        mEdtVinNumber = (EditText) view.findViewById(R.id.edtVinnumber);
        mEdtVinNumber.setText("VIN - ");
        Selection.setSelection(mEdtVinNumber.getText(), mEdtVinNumber.getText().length());
        mEdtVinNumber.addTextChangedListener(new TextWatcher()
        {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count)
            {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,int after)
            {
            }

            @Override
            public void afterTextChanged(Editable s)
            {
                /*if(!s.toString().startsWith("Vin - "))
                {
                    mEdtVinNumber.setText("Vin - ");
                    Selection.setSelection(mEdtVinNumber.getText(), mEdtVinNumber.getText().length());

                }*/

                String prefix = "VIN - ";
                if (!s.toString().startsWith(prefix))
                {
                    String cleanString;
                    String deletedPrefix = prefix.substring(0, prefix.length() - 1);
                    if (s.toString().startsWith(deletedPrefix))
                    {
                        cleanString = s.toString().replaceAll(deletedPrefix, "");
                    }
                    else
                    {
                        cleanString = s.toString().replaceAll(prefix, "");
                    }
                    mEdtVinNumber.setText(prefix + cleanString);
                    mEdtVinNumber.setSelection(prefix.length());
                }

            }
        });

        mEdtEldId = (EditText) view.findViewById(R.id.edtEldId);
        mEdtCompany = (EditText) view.findViewById(R.id.edtDriverCompany);
        mEdtLicense = (EditText) view.findViewById(R.id.edtLicense);
        mEdtLicenseState = (EditText) view.findViewById(R.id.edtLicenseState);
        mCbCoDriver = (CheckBox) view.findViewById(R.id.cbCoDriver);
        txtDriverConfirmDetails = (CustomTextView)view.findViewById(R.id.txtDriverConfirmDetails);
        tripNumber = (CustomEditText) view.findViewById(R.id.tripNumber);
        txtDriverConfirmDetails.setOnClickListener(this);
        mEdtCoDriver = (TextView) view.findViewById(R.id.edtCoDriver);
        mEdtCoDriver.setOnClickListener(new View.OnClickListener()
        {
            int position = -1;
            String tmp;
            @Override
            public void onClick(View v)
            {
                if (mCbCoDriver.isChecked())
                {
                    AlertDialog.Builder builder1 = new AlertDialog.Builder(DriverDetailsActivity.this);
                    builder1.setTitle("Select a trailer ");
                    builder1.setSingleChoiceItems(nameOfTheDriver, position, new DialogInterface.OnClickListener()
                    {
                        @Override
                        public void onClick(DialogInterface dialog, int which)
                        {
                            position = which;
                            tmp = driver_id_list[which];
                            //doctorId = doctorIdToBeSent[which];
                        }
                    })
                            .setPositiveButton("OK", new DialogInterface.OnClickListener()
                            {
                                @Override
                                public void onClick(DialogInterface dialog, int id)
                                {

                                    if (position == -1)
                                    {
                                        Toast.makeText(DriverDetailsActivity.this, "Please select a trailer from the list", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                    }
                                    else
                                    {
                                        mEdtCoDriver.setText("Co-Driver: "+nameOfTheDriver[position]);
                                        System.out.println("id -----------------------------> "+tmp);
                                        co_driver_id = tmp;
                                        co_driver = nameOfTheDriver[position];
                                        SaveSharedPreference.saveCoDriverId(DriverDetailsActivity.this, co_driver_id);
                                        dialog.dismiss();
                                    }
                                }
                            });

                    AlertDialog dialog = builder1.create();
                    dialog.show();
                }
                else
                {
                    Toast.makeText(DriverDetailsActivity.this, "Please check the above option", Toast.LENGTH_SHORT).show();
                }
            }
        });

        if (!BluetoothDeviceListActivity.bluetoothConnected)
        {
            lowerBanner.setVisibility(View.VISIBLE);
        }
        else
        {
            lowerBanner.setVisibility(View.GONE);
        }

    }



    @Override
    public <T> void setDataOnView(T data) {

    }

    @Override
    public void onClick(View view)
    {
        //Intent intent = new Intent(this, DriverStatusActivity.class);
        //startActivity(intent);
        if (view == txtDriverConfirmDetails)
        {
            meditVinNum=mEdtVinNumber.getText().toString().trim().toUpperCase();
            if(meditVinNum.length() > 5)
            {
                vin=meditVinNum.substring(6);
            }


            if (vin.length() < 17)
            {
                if(meditVinNum.isEmpty() || meditVinNum == null || "".equals(meditVinNum))
                {
                    Toast.makeText(this, "VIN number is required, it cannot be blank or empty ", Toast.LENGTH_LONG).show();
                }
                else
                {
                    if (isInFront)
                    {
                        new MaterialDialog.Builder(DriverDetailsActivity.this)
                                .title("TMS")
                                .content("Please enter a valid VIN, it cannot be less than 17 characters")
                                .positiveText("Ok")
                                .onPositive(new MaterialDialog.SingleButtonCallback()
                                {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                    {
                                        dialog.dismiss();
                                    }
                                })
                                .show();
                    }
                }
            }

            else if (!"".equals(selected_trailer) && !selected_trailer.isEmpty() && selected_trailer != null
                    && !mEdtTractor.getText().toString().isEmpty() && !"".equals(mEdtTractor.getText().toString()) &&!"".equals(mEdtVinNumber.getText().toString().trim()) && !"".equals(vin))
            //if (!selected_trailer.equals("") && !mEdtTractor.getText().toString().isEmpty())
            {
                System.out.println("driverStatusActivityRunningStatus --> "+DriverStatusActivity.driverStatusActivityRunningStatus);
                if (DriverStatusActivity.driverStatusActivityRunningStatus)
                {
                    DriverStatusActivity.getInstance().finish();
                }

                SaveSharedPreference.saveVinNumber(context, vin);
                //Insert record to track login activity for csv for eventcode is 1

                InsertLoginLogoutActivityRecord("1");

                //SaveSharedPreference.DriverStatusViewStarted(this, false);
                Intent intent = new Intent(this, DriverStatusActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra("cargo_type",cargo_type);
                startActivity(intent);

                SaveSharedPreference.SaveDriverDetailsFromDriverDetailsPage(DriverDetailsActivity.this, DriverStatusActivity.truck_unit_no,
                        DriverStatusActivity.trailer_unit_no,company,co_driver, co_driver_id);
                DriverDetailsActivity.this.finish();
            }
            else
            {
                Toast.makeText(this, "Both trailer, truck and vin are required ", Toast.LENGTH_SHORT).show();
            }
        }
    }


    public void GetTaskNewCall()
    {
        rotateLoading.start();
         try
         {
             String DriverDetailsURL = FetchDriverDetailsAPI + SaveSharedPreference.getToken(DriverDetailsActivity.this);
             Request request = new Request.Builder().url(DriverDetailsURL).build();
                client.newCall(request).enqueue(new Callback()
                {
                 @Override
                 public void onFailure(Call call, IOException e)
                 {
                     DriverDetailsActivity.this.runOnUiThread(new Runnable()
                     {
                         @Override
                         public void run()
                         {
                             rotateLoading.stop();
                             Toast.makeText(DriverDetailsActivity.this, "Please check your internet connection", Toast.LENGTH_LONG).show();
                         }
                     });
                 }

                 @Override
                 public void onResponse(Call call, Response response) throws IOException {
                     String resp = "";
                     JSONObject driver_all_details;
                     if (response.isSuccessful())
                     {
                         resp = response.body().string();
                         //System.out.println("resp ----> "+resp);
                         JSONObject jsonNew = null;
                         if (!"".equals(resp))
                         {
                             try
                             {
                                 jsonNew = new JSONObject(resp);
                                 driver_all_details = jsonNew.getJSONObject("driver");
                                 driver_id = driver_all_details.getString("driver_id");
                                 driver_name = driver_all_details.getString("driver_name");
                                 driver_no = driver_all_details.getString("driver_no");
                                 driver_email=driver_all_details.getString("driver_email");
                                 //tractor_id = driver_all_details.getString("tractor_id");
                                 //tractor_no = driver_all_details.getString("tractor_no");
                                 trailor_no = driver_all_details.getString("trailor_no");
                                 time_zone_id = driver_all_details.getString("time_zone_id");
                                 time_zone = driver_all_details.getString("time_zone");
                                 cargo_type = driver_all_details.getString("cargo_type");
                                 BaseActivity.driverTimeZone = driver_all_details.getString("time_zone");
                                 // offlineDateTime = GetCurrentTimeStringFormatForDBDriverStatusActivity();
                                 //vin_no = driver_all_details.getString("vin_no");
                                 //  eld_id = driver_all_details.getString("eld_id");

                                 eld_id = BluetoothDeviceListActivity.storedBluetoothAddress;
                                 company_id = driver_all_details.getString("company_id");
                                 company = driver_all_details.getString("company");
                                 license_no = driver_all_details.getString("license_no");
                                 license_state = driver_all_details.getString("license_state");
                                 new_day_hour = driver_all_details.getString("new_day_hour");
                                 us_dot = driver_all_details.getString("dot_no");
                                 SaveSharedPreference.saveUsDot(DriverDetailsActivity.this, us_dot);

                                 dbLogs.updateUSDOTinFormandmanner(us_dot);

                                DriverDetailsActivity.this.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        setValuesToForm( driver_name,driver_no , time_zone, eld_id, company, license_no, license_state);
                                    }
                                });

    //                             mEdtDriverName.setText("Driver Name: "+driver_name);
    //                             mEdtDriver.setText("Driver#: "+driver_no);
    //                             if ("0".equals(SaveSharedPreference.getTractorNo(DriverDetailsActivity.this)))
    //                             {
    //                                 //mEdtTractor.setText("Tractor#: Please add a truck");
    //                             }
    //                             else
    //                             {
    //                                 mEdtTractor.setText("Tractor#: "+SaveSharedPreference.getTractorNo(DriverDetailsActivity.this));
    //                             }
    //
    //                             //truck_unit_no = ""+tractor_no;
    //                             //mEdtTrailer.setText(trailor_no);
    //                             mEdtTimeZone.setText("Time Zone: "+time_zone);
    //                             mEdtVinNumber.setText(vin.trim());
    //                             mEdtEldId.setText("ELD ID#: "+eld_id);
    //                             mEdtCompany.setText("Company: "+company);
    //                             mEdtLicense.setText("License#: "+license_no);
    //                             mEdtLicenseState.setText("License State: "+license_state);
                                 DriverStatusActivity.truck_unit_no = SaveSharedPreference.getTruckUnitNo(DriverDetailsActivity.this);


                                 SaveSharedPreference.saveDriverDetails(DriverDetailsActivity.this, driver_id, time_zone_id, eld_id,
                                         company_id, driver_name, driver_no, trailor_no, time_zone, company, license_no,license_state, new_day_hour,driver_email);



                                 //SaveSharedPreference.SaveTractorId(DriverDetailsActivity.this,  tractor_id);

                                 JSONArray coDrivers = driver_all_details.getJSONArray("co_drivers_list");
                                 JSONObject object = null;
                                 driver_first_name = new String[coDrivers.length()];
                                 driver_last_name = new String[coDrivers.length()];
                                 driver_id_list = new String[coDrivers.length()];
                                 nameOfTheDriver = new String[coDrivers.length()];
                                 for (int i = 0; i < coDrivers.length(); i++ )
                                 {
                                     object = coDrivers.getJSONObject(i);
                                     driver_id_list[i] = object.getString("id");
                                     driver_first_name[i] = object.getString("first_name");
                                     driver_last_name[i] = object.getString("last_name");
                                     nameOfTheDriver[i] = driver_first_name[i] + " " + driver_last_name[i];
                                 }

                                 JSONArray trailer_list = driver_all_details.getJSONArray("trailer_list");
                                 JSONObject jsonObject  = null;
                                 trailer_list_ids = new String[trailer_list.length()];
                                 unit_numbers = new String[trailer_list.length()];
                                 customApplication.setlength(trailer_list.length());

                                 for (int i=0; i<trailer_list.length(); i++)
                                 {
                                     jsonObject = trailer_list.getJSONObject(i);
                                     trailer_list_ids[i] = jsonObject.getString("id");
                                     unit_numbers[i] = jsonObject.getString("unit_no");
                                     customApplication.trailerID[i]=trailer_list_ids[i];
                                     customApplication.trailerNames[i]=unit_numbers[i];

                                     Log.e("trailer_list_ids=", trailer_list_ids[i]);
                                     Log.e("unitNo=", unit_numbers[i]);
                                     Log.e("CustomApplication",CustomApplication.trailerNames[i]);
                                     Log.e("CustomApplication",CustomApplication.trailerID[i]);
                                 }

                                 JSONArray truck_list = driver_all_details.getJSONArray("truck_list");
                                 JSONObject jsonObject1 = null;
                                 truck_list_ids = new String[truck_list.length()];
                                 truck_unit_nos = new String[truck_list.length()];
                                 fuel_type_lists = new String[truck_list.length()];
                                 truck_vin_number = new String[truck_list.length()];
                                 CustomApplication.truckAndVinTable.clear();
                                 for (int i=0; i<truck_list.length(); i++)
                                 {
                                     jsonObject1 = truck_list.getJSONObject(i);
                                     truck_list_ids[i] = jsonObject1.getString("id");
                                     truck_unit_nos[i] = jsonObject1.getString("unit_no");
                                     fuel_type_lists[i] = jsonObject1.getString("fuel_type");
                                     truck_vin_number[i] = jsonObject1.getString("vin_no");
                                     CustomApplication.truckAndVinTable.put(truck_unit_nos[i], truck_vin_number[i].toUpperCase());

                                 }

                                 Log.e(TAG,"truckAndVinTable="+CustomApplication.truckAndVinTable.toString());
                                 JSONObject hos_type_data = null;
                                 hos_type_data = driver_all_details.getJSONObject("hos_type");
                                 String id = hos_type_data.getString("id");
                                 String rule_name = hos_type_data.getString("rule_name");
                                 String no_of_days = hos_type_data.getString("no_of_days");
                                 String no_of_hours = hos_type_data.getString("no_of_hours");
                                 String shift_total_hours = hos_type_data.getString("shift_total_hours");
                                 String shift_driving_hours = hos_type_data.getString("shift_driving_hours");
                                 String thirty_minutes_break = hos_type_data.getString("thirty_minutes_break");
                                 String rest_between_shifts = hos_type_data.getString("rest_between_shifts");
                                 String thirty_four_restart = hos_type_data.getString("thirty_four_restart");
                                 String description = hos_type_data.getString("description");
                                 String personal_conveyance_status = hos_type_data.getString("disable_personal_conveyance");
                                 String yards_moved_status = hos_type_data.getString("disable_yards_moved");
                                 SaveSharedPreference.hos_type_data(DriverDetailsActivity.this, id, rule_name, no_of_days, no_of_hours, shift_total_hours,
                                         shift_driving_hours, thirty_minutes_break, rest_between_shifts, thirty_four_restart, description,
                                         personal_conveyance_status, yards_moved_status);

                                 JSONArray exemption_lists_array = driver_all_details.getJSONArray("exemption_lists");
                             }
                             catch (JSONException e)
                             {
                                 e.printStackTrace();
                             }
                             //mEdtEldId.setText("ELD ID#: 0014565"); // To be removed
                          //
                             DriverDetailsActivity.this.runOnUiThread(new Runnable() {
                                 @Override
                                 public void run() {
                                  //     tripNumber.setText("Trip#: 11456"); // To be removed
                                     rotateLoading.stop();
                                 }
                             });
                /*dbLogs.insertNewFormAndMannerRecord(GetCurrentDateForDB(),"",truck_unit_no, trailer_unit_no,
                        SaveSharedPreference.getTripId(DriverDetailsActivity.this),company,"","",co_driver,"","false");*/
                         }
                         else
                         {
                    /*new MaterialDialog.Builder(DriverDetailsActivity.this)
                            .content("Please check your internet connection and try again")
                            .positiveText("OK")
                            .show();*/
                             DriverDetailsActivity.this.runOnUiThread(new Runnable() {
                                 @Override
                                 public void run() {
                                     rotateLoading.stop();
                                 }
                             });
                         }

                         //To be Uncommented
                         CheckForEditedStatusFromAdminSideNewCall(driver_id,DriverDetailsActivity.this);
    //                     CheckForEditedStatusFromAdminSide checkForEditedStatusFromAdminSide = new CheckForEditedStatusFromAdminSide(driver_id);
    //                     try
    //                     {
    //                         result =  checkForEditedStatusFromAdminSide.execute(CheckForEditedStatusFromAdminSideAPI+SaveSharedPreference.getToken(DriverDetailsActivity.this)).get();
    //                     }
    //                     catch (ExecutionException e)
    //                     {
    //                         e.printStackTrace();
    //                     }
    //                     catch (InterruptedException e)
    //                     {
    //                         e.printStackTrace();
    //                     }




                     }
                     else
                     {
                         resp = response.body().string();
                         DriverDetailsActivity.this.runOnUiThread(new Runnable() {
                             @Override
                             public void run() {
                                 //     tripNumber.setText("Trip#: 11456"); // To be removed
                                 rotateLoading.stop();
                                 Toast.makeText(DriverDetailsActivity.this, "Please check your internet connection", Toast.LENGTH_LONG).show();
                             }
                         });
                        // throw new IOException("Unexpected code" + response.toString());
                     }




                 }
             });



         }
         catch (Exception e)
         {
             Log.e("TAG","exception : "+e);
         }


    }

    public void setValuesToForm(String driver_name,String driver_no ,String time_zone,String eld_id,String company,String license_no,String license_state){
        mEdtDriverName.setText("Driver Name: "+driver_name);
        mEdtDriver.setText("Driver#: "+driver_no);
        if ("0".equals(SaveSharedPreference.getTractorNo(DriverDetailsActivity.this)))
        {
            //mEdtTractor.setText("Tractor#: Please add a truck");
        }
        else
        {
            mEdtTractor.setText("Tractor#: "+SaveSharedPreference.getTractorNo(DriverDetailsActivity.this));
        }

        //truck_unit_no = ""+tractor_no;
        //mEdtTrailer.setText(trailor_no);
        mEdtTimeZone.setText("Time Zone: "+time_zone);
        mEdtVinNumber.setText(vin.trim());
        mEdtEldId.setText("ELD ID#: "+eld_id);
        mEdtCompany.setText("Company: "+company);
        mEdtLicense.setText("License#: "+license_no);
        mEdtLicenseState.setText("License State: "+license_state);
    }

//
//    public class GetTask extends AsyncTask<String, Void, String>
//    {
//        private Exception exception;
//        String resp = "";
//        JSONObject driver_all_details;
//        protected void onPreExecute()
//        {
//            rotateLoading.start();
//            super.onPreExecute();
//        }
//
//        protected String doInBackground(String... urls)
//        {
//            try
//            {
//                String getResponse =  get(FetchDriverDetailsAPI+SaveSharedPreference.getToken(DriverDetailsActivity.this));
//                return getResponse;
//            }
//            catch (Exception e)
//            {
//                this.exception = e;
//                return null;
//            }
//        }
//
//        public String get(String url) throws IOException
//        {
//            Request request = new Request.Builder().url(url).build();
//            Response response = client.newCall(request).execute();
//            if (response.isSuccessful())
//            {
//                resp = response.body().string();
//                System.out.println("resp ----> "+resp);
//            }
//            else
//            {
//                resp = response.body().string();
//                throw new IOException("Unexpected code" + response.toString());
//            }
//
//            //header = response.header("Authorization");
//            //header = header.substring(7);
//            //System.out.println("header --> "+header);
//            //SaveSharedPreference.saveToken(DriverDetailsActivity.this, header);
//            return response.body().string();
//        }
//
//        protected void onPostExecute(String getResponse)
//        {
//            JSONObject jsonNew = null;
//            if (!"".equals(resp))
//            {
//                try
//                {
//                    jsonNew = new JSONObject(resp);
//                    driver_all_details = jsonNew.getJSONObject("driver");
//                    driver_id = driver_all_details.getString("driver_id");
//                    driver_name = driver_all_details.getString("driver_name");
//                    driver_no = driver_all_details.getString("driver_no");
//                    driver_email=driver_all_details.getString("driver_email");
//                    //tractor_id = driver_all_details.getString("tractor_id");
//                    //tractor_no = driver_all_details.getString("tractor_no");
//                    trailor_no = driver_all_details.getString("trailor_no");
//                    time_zone_id = driver_all_details.getString("time_zone_id");
//                    time_zone = driver_all_details.getString("time_zone");
//                    BaseActivity.driverTimeZone = driver_all_details.getString("time_zone");
//                   // offlineDateTime = GetCurrentTimeStringFormatForDBDriverStatusActivity();
//                    //vin_no = driver_all_details.getString("vin_no");
//                  //  eld_id = driver_all_details.getString("eld_id");
//
//                    eld_id = BluetoothDeviceListActivity.storedBluetoothAddress;
//                    company_id = driver_all_details.getString("company_id");
//                    company = driver_all_details.getString("company");
//                    license_no = driver_all_details.getString("license_no");
//                    license_state = driver_all_details.getString("license_state");
//                    new_day_hour = driver_all_details.getString("new_day_hour");
//
//                    mEdtDriverName.setText("Driver Name: "+driver_name);
//                    mEdtDriver.setText("Driver#: "+driver_no);
//                    if ("0".equals(SaveSharedPreference.getTractorNo(DriverDetailsActivity.this)))
//                    {
//                        //mEdtTractor.setText("Tractor#: Please add a truck");
//                    }
//                    else
//                    {
//                        mEdtTractor.setText("Tractor#: "+SaveSharedPreference.getTractorNo(DriverDetailsActivity.this));
//                    }
//
//                    //truck_unit_no = ""+tractor_no;
//                    //mEdtTrailer.setText(trailor_no);
//                    mEdtTimeZone.setText("Time Zone: "+time_zone);
//                    mEdtVinNumber.setText(vin.trim());
//                    mEdtEldId.setText("ELD ID#: "+eld_id);
//                    mEdtCompany.setText("Company: "+company);
//                    mEdtLicense.setText("License#: "+license_no);
//                    mEdtLicenseState.setText("License State: "+license_state);
//                    DriverStatusActivity.truck_unit_no = SaveSharedPreference.getTractorNo(DriverDetailsActivity.this);
//
//
//                    SaveSharedPreference.saveDriverDetails(DriverDetailsActivity.this, driver_id, time_zone_id, eld_id,
//                            company_id, driver_name, driver_no, trailor_no, time_zone, company, license_no,license_state, new_day_hour,driver_email);
//
//
//
//                    //SaveSharedPreference.SaveTractorId(DriverDetailsActivity.this,  tractor_id);
//
//                    JSONArray coDrivers = driver_all_details.getJSONArray("co_drivers_list");
//                    JSONObject object = null;
//                    driver_first_name = new String[coDrivers.length()];
//                    driver_last_name = new String[coDrivers.length()];
//                    driver_id_list = new String[coDrivers.length()];
//                    nameOfTheDriver = new String[coDrivers.length()];
//                    for (int i = 0; i < coDrivers.length(); i++ )
//                    {
//                        object = coDrivers.getJSONObject(i);
//                        driver_id_list[i] = object.getString("id");
//                        driver_first_name[i] = object.getString("first_name");
//                        driver_last_name[i] = object.getString("last_name");
//                        nameOfTheDriver[i] = driver_first_name[i] + " " + driver_last_name[i];
//                    }
//
//                    JSONArray trailer_list = driver_all_details.getJSONArray("trailer_list");
//                    JSONObject jsonObject  = null;
//                    trailer_list_ids = new String[trailer_list.length()];
//                    unit_numbers = new String[trailer_list.length()];
//                    customApplication.setlength(trailer_list.length());
//
//                    for (int i=0; i<trailer_list.length(); i++)
//                    {
//                        jsonObject = trailer_list.getJSONObject(i);
//                        trailer_list_ids[i] = jsonObject.getString("id");
//                        unit_numbers[i] = jsonObject.getString("unit_no");
//                       customApplication.trailerID[i]=trailer_list_ids[i];
//                       customApplication.trailerNames[i]=unit_numbers[i];
//
//                        Log.e("trailer_list_ids=", trailer_list_ids[i]);
//                        Log.e("unitNo=", unit_numbers[i]);
//                        Log.e("CustomApplication",CustomApplication.trailerNames[i]);
//                        Log.e("CustomApplication",CustomApplication.trailerID[i]);
//                    }
//
//                    JSONArray truck_list = driver_all_details.getJSONArray("truck_list");
//                    JSONObject jsonObject1 = null;
//                    truck_list_ids = new String[truck_list.length()];
//                    truck_unit_nos = new String[truck_list.length()];
//                    fuel_type_lists = new String[truck_list.length()];
//                    truck_vin_number = new String[truck_list.length()];
//                    CustomApplication.truckAndVinTable.clear();
//                    for (int i=0; i<truck_list.length(); i++)
//                    {
//                        jsonObject1 = truck_list.getJSONObject(i);
//                        truck_list_ids[i] = jsonObject1.getString("id");
//                        truck_unit_nos[i] = jsonObject1.getString("unit_no");
//                        fuel_type_lists[i] = jsonObject1.getString("fuel_type");
//                        truck_vin_number[i] = jsonObject1.getString("vin_no");
//                        CustomApplication.truckAndVinTable.put(truck_unit_nos[i], truck_vin_number[i].toUpperCase());
//
//                    }
//
//                    Log.e(TAG,"truckAndVinTable="+CustomApplication.truckAndVinTable.toString());
//                    JSONObject hos_type_data = null;
//                    hos_type_data = driver_all_details.getJSONObject("hos_type");
//                    String id = hos_type_data.getString("id");
//                    String rule_name = hos_type_data.getString("rule_name");
//                    String no_of_days = hos_type_data.getString("no_of_days");
//                    String no_of_hours = hos_type_data.getString("no_of_hours");
//                    String shift_total_hours = hos_type_data.getString("shift_total_hours");
//                    String shift_driving_hours = hos_type_data.getString("shift_driving_hours");
//                    String thirty_minutes_break = hos_type_data.getString("thirty_minutes_break");
//                    String rest_between_shifts = hos_type_data.getString("rest_between_shifts");
//                    String thirty_four_restart = hos_type_data.getString("thirty_four_restart");
//                    String description = hos_type_data.getString("description");
//                    SaveSharedPreference.hos_type_data(DriverDetailsActivity.this, id, rule_name, no_of_days, no_of_hours, shift_total_hours,
//                            shift_driving_hours, thirty_minutes_break, rest_between_shifts, thirty_four_restart, description);
//
//                    JSONArray exemption_lists_array = driver_all_details.getJSONArray("exemption_lists");
//                }
//                catch (JSONException e)
//                {
//                    e.printStackTrace();
//                }
//                //mEdtEldId.setText("ELD ID#: 0014565"); // To be removed
//                tripNumber.setText("Trip#: 11456"); // To be removed
//                rotateLoading.stop();
//            /*dbLogs.insertNewFormAndMannerRecord(GetCurrentDateForDB(),"",truck_unit_no, trailer_unit_no,
//                    SaveSharedPreference.getTripId(DriverDetailsActivity.this),company,"","",co_driver,"","false");*/
//            }
//            else
//            {
//                /*new MaterialDialog.Builder(DriverDetailsActivity.this)
//                        .content("Please check your internet connection and try again")
//                        .positiveText("OK")
//                        .show();*/
//                rotateLoading.stop();
//            }
//
//            //To be Uncommented
//            CheckForEditedStatusFromAdminSide checkForEditedStatusFromAdminSide = new CheckForEditedStatusFromAdminSide(driver_id);
//            try
//            {
//                result =  checkForEditedStatusFromAdminSide.execute(CheckForEditedStatusFromAdminSideAPI+SaveSharedPreference.getToken(DriverDetailsActivity.this)).get();
//            }
//            catch (ExecutionException e)
//            {
//                e.printStackTrace();
//            }
//            catch (InterruptedException e)
//            {
//                e.printStackTrace();
//            }
//            super.onPostExecute(getResponse);
//        }
//    }



//    public class CheckForEditedStatusFromAdminSide extends AsyncTask<String, Void, String>
//    {
//        private Exception exception;
//        String resp = "";
//        protected void onPreExecute()
//        {
//            rotateLoading.start();
//            super.onPreExecute();
//        }
//
//        protected String doInBackground(String... urls)
//        {
//            try
//            {
//                String getResponse = get("http://52.201.78.219/api/edited-driver-status?token="+SaveSharedPreference.getToken(DriverDetailsActivity.this));
//                return getResponse;
//            }
//            catch (Exception e)
//            {
//                this.exception = e;
//                return null;
//            }
//        }
//
//        public String get(String url) throws IOException
//        {
//            Request request = new Request.Builder().url(url).build();
//            Response response = client.newCall(request).execute();
//            if (response.isSuccessful())
//            {
//                resp = response.body().string();
//                System.out.println("resp ----> "+resp);
//            }
//            else
//            {
//                resp = response.body().string();
//                throw new IOException("Unexpected code" + response.toString());
//            }
//
//            return response.body().string();
//        }
//
//        protected void onPostExecute(String getResponse)
//        {
//            JSONObject jsonNew = null;
//            if (!"".equals(resp))
//            {
//                try
//                {
//                    jsonNew = new JSONObject(resp);
//                    JSONArray driver_logs = jsonNew.getJSONArray("driver_logs");
//                    JSONObject object = null;
//                    driverId = new String[driver_logs.length()];
//                    startTime = new String[driver_logs.length()];
//                    endTime = new String[driver_logs.length()];
//                    prevStatus = new String[driver_logs.length()];
//                    newStatus = new String[driver_logs.length()];
//                    for (int i = 0; i < driver_logs.length(); i++ )
//                    {
//                        object = driver_logs.getJSONObject(i);
//                        driverId[i] = object.getString("driverId");
//                        startTime[i] = object.getString("startTime");
//                        endTime[i] = object.getString("endTime");
//                        prevStatus[i] = object.getString("prevStatus");
//                        newStatus[i] = object.getString("newStatus");
//                    }
//                }
//                catch (JSONException e)
//                {
//                    e.printStackTrace();
//                }
//            }
//            super.onPostExecute(getResponse);
//        }
//    }


    public void GetTrailerMakeNewCall(){

        DriverDetailsActivity.this.runOnUiThread(new Runnable() {
            @Override
            public void run()
            {
                rotateLoading.start();
            }
        });
        String getTrailerMakeURL=GetTrailerMakeAPI+SaveSharedPreference.getToken(DriverDetailsActivity.this);
        Request request = new Request.Builder().url(getTrailerMakeURL).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e)
            {
                DriverDetailsActivity.this.runOnUiThread(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        rotateLoading.stop();
                        Toast.makeText(DriverDetailsActivity.this, "Please check your internet connection", Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException
            {
                String resp = "";
                JSONArray makes;
                if (response.isSuccessful())
                {
                    resp = response.body().string();
                    JSONObject jsonNew = null;
                    if (!"".equals(resp))
                    {
                        try
                        {
                            jsonNew = new JSONObject(resp);
                            JSONObject object = null;
                            makes = jsonNew.getJSONArray("makes");
                            if (makes.length() != 0)
                            {
                                make_id_array = new String[makes.length()];
                                make_title = new String[makes.length()];

                                for (int i = 0; i<makes.length(); i++)
                                {
                                    object = makes.getJSONObject(i);
                                    make_id_array[i] = object.getString("id");
                                    make_title[i] = object.getString("title");
                                }


                            }
                            else
                            {
                                Toast.makeText(DriverDetailsActivity.this, "Oops Something Went Wrong...", Toast.LENGTH_SHORT).show();
                            }

                        }
                        catch (JSONException e)
                        {
                            e.printStackTrace();
                        }
                    }
                    else
                    {
                        DriverDetailsActivity.this.runOnUiThread(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                rotateLoading.stop();
                                Toast.makeText(DriverDetailsActivity.this, "Please check your internet connection", Toast.LENGTH_LONG).show();
                            }
                        });

                    }

                   // rotateLoading.stop();
                    DriverDetailsActivity.this.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            rotateLoading.stop();
                            AddTruckDialogue dialogue = new AddTruckDialogue();
                            dialogue.showDialog(DriverDetailsActivity.this);
                        }
                    });

                }
                else
                {
                    resp = response.body().string();
                }
            }
        });

    }

//    public class GetTrailerMake extends AsyncTask<String, Void, String>
//    {
//        private Exception exception;
//        String resp = "";
//        JSONArray makes;
//        protected void onPreExecute()
//        {
//            rotateLoading.start();
//            super.onPreExecute();
//        }
//
//        protected String doInBackground(String... urls)
//        {
//            try
//            {
//                String getResponse =  get(GetTrailerMakeAPI+SaveSharedPreference.getToken(DriverDetailsActivity.this));
//                return getResponse;
//            }
//            catch (Exception e)
//            {
//                this.exception = e;
//                return null;
//            }
//        }
//
//        public String get(String url) throws IOException
//        {
//            Request request = new Request.Builder().url(url).build();
//            Response response = client.newCall(request).execute();
//            if (response.isSuccessful())
//            {
//                resp = response.body().string();
//            }
//            else
//            {
//                resp = response.body().string();
//            }
//
//            return response.body().string();
//        }
//
//        protected void onPostExecute(String getResponse)
//        {
//            JSONObject jsonNew = null;
//            if (!"".equals(resp))
//            {
//                try
//                {
//                    jsonNew = new JSONObject(resp);
//                    JSONObject object = null;
//                    makes = jsonNew.getJSONArray("makes");
//                    if (makes.length() != 0)
//                    {
//                        make_id_array = new String[makes.length()];
//                        make_title = new String[makes.length()];
//
//                        for (int i = 0; i<makes.length(); i++)
//                        {
//                            object = makes.getJSONObject(i);
//                            make_id_array[i] = object.getString("id");
//                            make_title[i] = object.getString("title");
//                        }
//
//
//                    }
//                    else
//                    {
//                        Toast.makeText(DriverDetailsActivity.this, "Oops Something Went Wrong...", Toast.LENGTH_SHORT).show();
//                    }
//
//                }
//                catch (JSONException e)
//                {
//                    e.printStackTrace();
//                }
//            }
//            else
//            {
//                new MaterialDialog.Builder(DriverDetailsActivity.this)
//                        .content("Please check your internet connection and try again")
//                        .positiveText("OK")
//                        .show();
//            }
//
//            rotateLoading.stop();
//            AddTruckDialogue dialogue = new AddTruckDialogue();
//            dialogue.showDialog(DriverDetailsActivity.this);
//            super.onPostExecute(getResponse);
//        }
//    }

//  private class GetTruckModel extends AsyncTask<String, Void, String>
//    {
//        private Exception exception;
//        String resp;
//        JSONArray models;
//        protected void onPreExecute()
//        {
//            rotateLoading.start();
//            super.onPreExecute();
//        }
//
//        protected String doInBackground(String... urls)
//        {
//            try
//            {
//                String getResponse = get("http://52.201.78.219/api/model/lists/1?token="+SaveSharedPreference.getToken(DriverDetailsActivity.this));
//                return getResponse;
//            }
//            catch (Exception e)
//            {
//                this.exception = e;
//                return null;
//            }
//        }
//
//        public String get(String url) throws IOException
//        {
//            Request request = new Request.Builder().url(url).build();
//            Response response = client.newCall(request).execute();
//            resp = response.body().string();
//            return response.body().string();
//        }
//
//        protected void onPostExecute(String getResponse)
//        {
//            JSONObject jsonNew = null;
//            try
//            {
//                jsonNew = new JSONObject(resp);
//                JSONObject object = null;
//                models = jsonNew.getJSONArray("models");
//                if (models.length() != 0)
//                {
//                    model_id = new String[models.length()];
//                    model_title = new String[models.length()];
//
//                    for (int i = 0; i<models.length(); i++)
//                    {
//                        object = models.getJSONObject(i);
//                        model_id[i] = object.getString("id");
//                        model_title[i] = object.getString("title");
//                    }
//                }
//                else
//                {
//                    Toast.makeText(DriverDetailsActivity.this, "Oops Something Went Wrong...", Toast.LENGTH_SHORT).show();
//                }
//
//            }
//            catch (JSONException e)
//            {
//                e.printStackTrace();
//            }
//            rotateLoading.stop();
//            super.onPostExecute(getResponse);
//        }
//    }

    public class AddTruckDialogue
    {

        public void showDialog(Activity activity)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_add_a_truck);

            final CustomEditText unitNumberEt, licensePlateNumberET;
            unitNumberEt = (CustomEditText)dialog.findViewById(R.id.unitNumberEt);
            licensePlateNumberET = (CustomEditText)dialog.findViewById(R.id.licensePlateNumberET);
            final CustomEditText VinNumberTv = (CustomEditText)dialog.findViewById(R.id.VinNumberTv);
            VinNumberTv.setText("");

            final CustomTextView truckMakeTv = (CustomTextView)dialog.findViewById(R.id.truckMakeTv);
            final CustomTextView truckModelTv = (CustomTextView)dialog.findViewById(R.id.truckModelTv);
            final CustomTextView licensePlateTv = (CustomTextView)dialog.findViewById(R.id.licensePlateTv);
            licensePlateTv.setOnClickListener(new View.OnClickListener()
            {
                int position = -1;
                String tmp;
                @Override
                public void onClick(View v)
                {
                    AlertDialog.Builder builder1 = new AlertDialog.Builder(DriverDetailsActivity.this);
                    builder1.setTitle("Select your Truck Make");
                    builder1.setSingleChoiceItems(states, position, new DialogInterface.OnClickListener()
                    {
                        @Override
                        public void onClick(DialogInterface dialog, int which)
                        {
                            position = which;
                            tmp = states[which];
                        }
                    })
                            .setPositiveButton("OK", new DialogInterface.OnClickListener()
                            {
                                @Override
                                public void onClick(DialogInterface dialog, int id)
                                {
                                    if (position == -1)
                                    {
                                        Toast.makeText(DriverDetailsActivity.this, "Please select a state from the list", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                    }
                                    else
                                    {
                                        licensePlateTv.setText(states[position]);
                                        dialog.dismiss();
                                    }
                                }
                            });

                    AlertDialog dialog = builder1.create();
                    dialog.show();
                }
            });

            /*truckModelTv.setOnClickListener(new View.OnClickListener()
            {
                int position = -1;
                String tmp;
                @Override
                public void onClick(View v)
                {
                    AlertDialog.Builder builder1 = new AlertDialog.Builder(DriverDetailsActivity.this);
                    builder1.setTitle("Select your Truck Make");
                    builder1.setSingleChoiceItems(model_title, position, new DialogInterface.OnClickListener()
                    {
                        @Override
                        public void onClick(DialogInterface dialog, int which)
                        {
                            position = which;
                            tmp = model_title[which];
                            truck_model_id = model_id[which];
                            System.out.println("truck_model_id -----> "+truck_model_id);
                        }
                    })
                            .setPositiveButton("OK", new DialogInterface.OnClickListener()
                            {
                                @Override
                                public void onClick(DialogInterface dialog, int id)
                                {
                                    if (position == -1)
                                    {
                                        Toast.makeText(DriverDetailsActivity.this, "Please select a make number from the list", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                    }
                                    else
                                    {
                                        truckModelTv.setText(model_title[position]);
                                        dialog.dismiss();
                                    }
                                }
                            });
                    AlertDialog dialog = builder1.create();
                    dialog.show();
                }
            });*/

            /*truckMakeTv.setOnClickListener(new View.OnClickListener()
            {
                int position = -1;
                String tmp;
                @Override
                public void onClick(View v)
                {
                    AlertDialog.Builder builder1 = new AlertDialog.Builder(DriverDetailsActivity.this);
                    builder1.setTitle("Select your Truck Make");
                    builder1.setSingleChoiceItems(make_title, position, new DialogInterface.OnClickListener()
                    {
                        @Override
                        public void onClick(DialogInterface dialog, int which)
                        {
                            position = which;
                            tmp = make_title[which];
                            truck_make_id = make_id_array[which];
                            System.out.println("truck_make_id -----> "+truck_make_id);
                        }
                    })
                            .setPositiveButton("OK", new DialogInterface.OnClickListener()
                            {
                                @Override
                                public void onClick(DialogInterface dialog, int id)
                                {
                                    if (position == -1)
                                    {
                                        Toast.makeText(DriverDetailsActivity.this, "Please select a make number from the list", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                    }
                                    else
                                    {
                                        truckMakeTv.setText(make_title[position]);
                                        dialog.dismiss();

                                        GetTruckModel truckModel = new GetTruckModel();
                                        truckModel.execute();
                                    }
                                }
                            });

                    AlertDialog dialog = builder1.create();
                    dialog.show();
                }
            });*/

            final CustomTextView fuelTypeButton = (CustomTextView)dialog.findViewById(R.id.fuelTypeTv);
            fuelTypeButton.setOnClickListener(new View.OnClickListener()
            {
                int position = -1;
                String tmp;
                @Override
                public void onClick(View v)
                {
                    AlertDialog.Builder builder1 = new AlertDialog.Builder(DriverDetailsActivity.this);
                    builder1.setTitle("Select Fuel type");
                    builder1.setSingleChoiceItems(fuelTypes, position, new DialogInterface.OnClickListener()
                    {
                        @Override
                        public void onClick(DialogInterface dialog, int which)
                        {
                            position = which;
                            tmp = fuelTypes[which];
                        }
                    })

                    .setNegativeButton("Cancel", new DialogInterface.OnClickListener()
                    {
                        @Override
                        public void onClick(DialogInterface dialog, int which)
                        {
                            dialog.dismiss();
                        }
                    })

                    .setPositiveButton("OK", new DialogInterface.OnClickListener()
                {
                    @Override
                    public void onClick(DialogInterface dialog, int id)
                    {
                        if (position == -1)
                        {
                            Toast.makeText(DriverDetailsActivity.this, "Please select a fuel type from the list", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }
                        else
                        {
                            fuelTypeButton.setText(fuelTypes[position]);
                            dialog.dismiss();
                        }
                    }
                });

                    AlertDialog dialog = builder1.create();
                    dialog.show();
                }
            });

            Button addButton = (Button) dialog.findViewById(R.id.addButton);
            addButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    unit_no = unitNumberEt.getText().toString();
                    license_state_number = licensePlateTv.getText().toString();
                    license_plate_no = licensePlateNumberET.getText().toString();
                    truck_fuel_type = fuelTypeButton.getText().toString();
                    vin_no_truck = VinNumberTv.getText().toString().toUpperCase();


                    System.out.println("unit_no"+unit_no+" license_state_number"+ license_state_number+" license_plate_no "+license_plate_no
                    +" truck_fuel_type"+truck_fuel_type +" vin_no_truck"+vin_no_truck+" make id"+truck_make_id +" make title"+truck_model_id);


                    //if (unit_no.isEmpty() || "0".equals(unit_no) || license_state_number.isEmpty() || license_state_number.)
                    //!"".equals()
                    /*if ((!unit_no.isEmpty() && unit_no != null && !"".equals(unit_no))
                            && (!license_state_number.isEmpty() && license_state_number != null && !"".equals(license_state_number))
                            && (!license_plate_no.isEmpty() && license_plate_no != null && !"".equals(license_plate_no))
                            && (!truck_make_id.isEmpty() && truck_make_id != null && !"".equals(truck_make_id))
                            && (!truck_model_id.isEmpty() && truck_model_id!= null && !"".equals(truck_model_id))
                            && (!vin_no_truck.isEmpty() && vin_no_truck != null && !"".equals(vin_no_truck))
                            && (truck_fuel_type.isEmpty() && truck_fuel_type != null && !"".equals(truck_fuel_type)))*/


                    if (!"".equals(unit_no)
                            && (!"".equals(license_state_number))
                            && (!"".equals(license_plate_no))
                            && (!"".equals(vin_no_truck))
                            && (!"".equals(truck_fuel_type)))
                    {
                        Pattern p = Pattern.compile("[^a-zA-Z0-9]");
                        if(vin_no_truck.length()!=17 || p.matcher(vin_no_truck).find()==true){

                            //dialog.dismiss();
                            new MaterialDialog.Builder(DriverDetailsActivity.this)
                                    .content("Vin should be 17 digit alphanumeric and No special Characters allowed ")
                                    .positiveText("OK")
                                    .show();

                        }else {
                            dialog.dismiss();
                            AddNewTruckNewCall(unit_no, license_state_number, license_plate_no, truck_make_id, truck_model_id, year, vin_no_truck, truck_fuel_type);
//                            AddNewTruck handler = new AddNewTruck(unit_no, license_state_number, license_plate_no, truck_make_id, truck_model_id, year, vin_no_truck, truck_fuel_type);
//                            try {
//                                result = handler.execute(AddNewTruckAPI + SaveSharedPreference.getToken(DriverDetailsActivity.this)).get();
//                            } catch (ExecutionException e) {
//                                e.printStackTrace();
//                            } catch (InterruptedException e) {
//                                e.printStackTrace();
//                            }

                        }
                    }
                    else
                    {
                        //dialog.dismiss();
                        Toast.makeText(DriverDetailsActivity.this, "Please fill in all the details", Toast.LENGTH_LONG).show();
                    }





                }
            });

            Button cancelButton = (Button) dialog.findViewById(R.id.cancelButton);
            cancelButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    dialog.dismiss();
                }
            });
            dialog.show();
        }
    }

    public class AddTrailerDialogue
    {
        public void showDialog(Activity activity)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_add_a_trailer);

            final CustomEditText unitNumberEt = (CustomEditText)dialog.findViewById(R.id.unitNumberEt);


            Button addTrailerButton = (Button) dialog.findViewById(R.id.addTrailerButton);
            addTrailerButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    unit_no = unitNumberEt.getText().toString();
                    if (!"".equals(unit_no.trim()) && unit_no!= null && unit_no.matches("[a-zA-Z0-9]*"))
                    {
                        dialog.dismiss();
                        AddNewTrailerNewCall(unit_no);
                    }
                    else
                    {
                        Toast.makeText(DriverDetailsActivity.this, "Trailer unit number cannot be blank and special characters are not allowed", Toast.LENGTH_LONG).show();
                    }

//                    AddNewTrailer addNewTrailer = new AddNewTrailer(unit_no);
//                    try
//                    {
//                        result = addNewTrailer.execute(AddNewTrailerAPI+SaveSharedPreference.getToken(DriverDetailsActivity.this)).get();
//                    }
//                    catch (ExecutionException e)
//                    {
//                        e.printStackTrace();
//                    }
//                    catch (InterruptedException d)
//                    {
//                        d.printStackTrace();
//                    }

                }
            });

            Button cancelButton = (Button) dialog.findViewById(R.id.cancelButton);
            cancelButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    dialog.dismiss();
                    //mContext.recreate();
                }
            });
            dialog.show();
        }
    }

    public void AddNewTruckNewCall(final String unit_no, String license_state_number, String license_plate_no, String make_id, String model, String year,final String vin_no_truck, final String truck_fuel_type)
    {

        DriverDetailsActivity.this.runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                rotateLoading.start();
            }
        });
        String addNewTruckNewCall=AddNewTruckAPI + SaveSharedPreference.getToken(DriverDetailsActivity.this);

        RequestBody body = new FormBody.Builder()
                .add("unit_no", unit_no)
                .add("license_state", license_state_number)
                .add("license_plate_no", license_plate_no)
                .add("make_id", "8")
                .add("model", "1")
                .add("year", "2015")
                .add("vin_no", vin_no_truck)
                .add("fuel_type", truck_fuel_type)
                .build();
        Request request = new Request.Builder().url(addNewTruckNewCall).post(body).build();
       client.newCall(request).enqueue(new Callback() {
           @Override
           public void onFailure(Call call, IOException e)
           {
               DriverDetailsActivity.this.runOnUiThread(new Runnable()
               {
                   @Override
                   public void run()
                   {
                       rotateLoading.stop();
                       if (isInFront)
                       {
                           new MaterialDialog.Builder(DriverDetailsActivity.this)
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
               DriverDetailsActivity.this.runOnUiThread(new Runnable()
               {
                   @Override
                   public void run()
                   {
                       rotateLoading.stop();
                   }
               });

               String  truck_fuel_type="";
               String resp = "";
               if (!response.isSuccessful())
               {
                   resp = response.body().string();
                   throw new IOException("Unexpected code" + response.toString());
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
                           DriverStatusActivity.truck_unit_no = ""+unit_no;
                           getTractor_id = json.getString("truck_id");
                           fuel_type = truck_fuel_type;
                           DriverDetailsActivity.this.runOnUiThread(new Runnable()
                           {
                               @Override
                               public void run()
                               {
                                   if (isInFront)
                                   {
                                       new MaterialDialog.Builder(DriverDetailsActivity.this)
                                               .content("Truck Added Successfully")
                                               .positiveText("OK")
                                               .show();
                                   }


                                   mEdtVinNumber.setText("VIN - "+vin_no_truck.trim());
                                   SaveSharedPreference.SaveTractorId(DriverDetailsActivity.this, getTractor_id);

                                   if (!"".equals(unit_no))
                                   {
                                       mEdtTractor.setText("Tractor# "+unit_no);
                                   }
                               }
                           });

                       }
                       else
                       {
                           DriverDetailsActivity.this.runOnUiThread(new Runnable()
                           {
                               @Override
                               public void run()
                               {
                                   if (isInFront)
                                   {
                                       new MaterialDialog.Builder(DriverDetailsActivity.this)
                                               .content(msg)
                                               .positiveText("OK")
                                               .show();
                                   }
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
                   DriverDetailsActivity.this.runOnUiThread(new Runnable()
                   {
                       @Override
                       public void run()
                       {
                           if (isInFront)
                           {
                               new MaterialDialog.Builder(DriverDetailsActivity.this)
                                       .content("Please check your internet connection and try again")
                                       .positiveText("OK")
                                       .show();
                           }
                       }
                   });

               }

           }
       });

    }
//    private class AddNewTruck extends AsyncTask<String, Void, String>
//    {
//        OkHttpClient client = new OkHttpClient();
//        String resp = "", unit_no, license_state_number, license_plate_no, make_id, model, year, vin_no_truck, truck_fuel_type;
//        Response response;
//
//
//        public AddNewTruck(String unit_no, String license_state_number, String license_plate_no, String make_id, String model,
//                           String year, String vin_no_truck, String truck_fuel_type)
//        {
//            this.unit_no = unit_no;
//            this.license_state_number = license_state_number;
//            this.license_plate_no = license_plate_no;
//            this.make_id = make_id;
//            this.model = model;
//            this.year = year;
//            this.vin_no_truck = vin_no_truck;
//            this.truck_fuel_type = truck_fuel_type;
//        }
//
//        protected void onPreExecute()
//        {
//            rotateLoading.start();
//
//            super.onPreExecute();
//        }
//
//        @Override
//        protected String doInBackground(String... params)
//        {
//            RequestBody body = new FormBody.Builder()
//                    .add("unit_no", unit_no)
//                    .add("license_state", license_state_number)
//                    .add("license_plate_no", license_plate_no)
//                    .add("make_id", "8")
//                    .add("model", "1")
//                    .add("year", "2015")
//                    .add("vin_no", vin_no_truck)
//                    .add("fuel_type", truck_fuel_type)
//                    .build();
//            Request request = new Request.Builder()
//                    .url(params[0]).post(body).build();
//            try
//            {
//                response = client.newCall(request).execute();
//                if (!response.isSuccessful())
//                {
//                    resp = response.body().string();
//                    throw new IOException("Unexpected code" + response.toString());
//                }
//                resp = response.body().string();
//                //return response.body().string();
//            }
//            catch (Exception e)
//            {
//                e.printStackTrace();
//            }
//            return null;
//        }
//
//        protected void onPostExecute(String getResponse)
//        {
//            JSONObject json = null;
//            if (!"".equals(resp))
//            {
//                try
//                {
//                    json = new JSONObject(resp);
//                    msg = json.getString("message");
//                    if (msg.equals("success"))
//                    {
//                        new MaterialDialog.Builder(DriverDetailsActivity.this)
//                                .content("Truck Added Successfully")
//                                .positiveText("OK")
//                                .show();
//
//                        DriverStatusActivity.truck_unit_no = ""+unit_no;
//                        getTractor_id = json.getString("truck_id");
//                        mEdtVinNumber.setText("VIN - "+vin_no_truck.trim());
//                        SaveSharedPreference.SaveTractorId(DriverDetailsActivity.this, getTractor_id);
//                        fuel_type = truck_fuel_type;
//                        if (!"".equals(unit_no))
//                        {
//                            mEdtTractor.setText("Tractor# "+unit_no);
//                        }
//                    }
//                    else
//                    {
//                        new MaterialDialog.Builder(DriverDetailsActivity.this)
//                                .content(msg)
//                                .positiveText("OK")
//                                .show();
//
//
//                    /*msg = msg.substring(12, msg.length()-4);
//                    System.out.println("msg ---> "+msg);
//
//                    if ("The vin no has already been taken".equals(msg))
//                    {
//                        ViewDialog dialog = new ViewDialog();
//                        dialog.showDialog(DriverDetailsActivity.this, msg);
//                    }*/
//                    }
//                }
//                catch (JSONException e)
//                {
//                    e.printStackTrace();
//                }
//            }
//            else
//            {
//                new MaterialDialog.Builder(DriverDetailsActivity.this)
//                        .content("Please check your internet connection and try again")
//                        .positiveText("OK")
//                        .show();
//            }
//
//            rotateLoading.stop();
//        }
//    }


    public void AddNewTrailerNewCall (final String unit_no)
    {
        DriverDetailsActivity.this.runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                rotateLoading.start();
            }
        });

        String AddNewTrailerURL=AddNewTrailerAPI+SaveSharedPreference.getToken(DriverDetailsActivity.this);

        RequestBody body = new FormBody.Builder()
                .add("unit_no", unit_no)
                .build();
        Request request = new Request.Builder().url(AddNewTrailerURL).post(body).build();

         client.newCall(request).enqueue(new Callback() {
             @Override
             public void onFailure(Call call, IOException e) {
                 DriverDetailsActivity.this.runOnUiThread(new Runnable() {
                     @Override
                     public void run()
                     {
                         rotateLoading.stop();
                         if (isInFront)
                         {
                             new MaterialDialog.Builder(DriverDetailsActivity.this)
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
                 DriverDetailsActivity.this.runOnUiThread(new Runnable()
                 {
                     @Override
                     public void run()
                     {
                         rotateLoading.stop();
                     }
                 });
                 String resp = "";

                 if (!response.isSuccessful())
                 {
                     resp = response.body().string();
                     throw new IOException("Unexpected code" + response.toString());
                 }
                 resp = response.body().string();

                 if (!"".equals(resp))
                 {
                     try
                     {
                         JSONObject json = null;
                         json = new JSONObject(resp);

                         msg = json.getString("message");
                         if ("success".equals(msg))
                         {
                             String trailer_id = json.getString("trailer_id");
                             selected_trailer = trailer_id;
                             DriverDetailsActivity.this.runOnUiThread(new Runnable() {
                                 @Override
                                 public void run() {

                                     ViewDialogDriverDetailsPage dialog = new ViewDialogDriverDetailsPage();
                                     dialog.showDialog(DriverDetailsActivity.this, "Trailer Added Successfully");
                                     DriverStatusActivity.trailer_unit_no = ""+unit_no;
                                     mEdtTrailer.setText("Trailer# "+unit_no);
                                     SaveSharedPreference.saveTrailerId(DriverDetailsActivity.this, selected_trailer);
                                 }
                             });

                         }
                         else if ("Token Signature could not be verified.".equals(msg))
                         {
                             ViewDialogDriverDetailsPage dialog = new ViewDialogDriverDetailsPage();
                             dialog.showDialog(DriverDetailsActivity.this, "Token Signature could not be verified, please try again");
                         }
                         else
                         {
                             DriverDetailsActivity.this.runOnUiThread(new Runnable() {
                                 @Override
                                 public void run()
                                 {
                                     if (isInFront)
                                     {
                                         new MaterialDialog.Builder(DriverDetailsActivity.this)
                                                 .content(msg)
                                                 .positiveText("OK")
                                                 .show();
                                     }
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
                     DriverDetailsActivity.this.runOnUiThread(new Runnable() {
                         @Override
                         public void run() {

                             if (isInFront)
                             {
                                 new MaterialDialog.Builder(DriverDetailsActivity.this)
                                         .content("Please check your internet connection and try again")
                                         .positiveText("OK")
                                         .show();
                             }
                         }
                     });
                 }

             }
         });
    }

//    private class AddNewTrailer extends AsyncTask<String, Void, String>
//    {
//        OkHttpClient client = new OkHttpClient();
//        String resp = "", unit_no;
//        Response response;
//
//        public AddNewTrailer(String unit_no)
//        {
//            this.unit_no = unit_no;
//        }
//
//        protected void onPreExecute()
//        {
//            rotateLoading.start();
//            super.onPreExecute();
//        }
//
//        @Override
//        protected String doInBackground(String... params)
//        {
//
//            RequestBody body = new FormBody.Builder()
//                    .add("unit_no", unit_no)
//                    .build();
//            Request request = new Request.Builder()
//                    .url(params[0]).post(body).build();
//            try
//            {
//                response = client.newCall(request).execute();
//                if (!response.isSuccessful())
//                {
//                    resp = response.body().string();
//                    throw new IOException("Unexpected code" + response.toString());
//                }
//                resp = response.body().string();
//
//                //return response.body().string();
//            }
//            catch (Exception e)
//            {
//                e.printStackTrace();
//            }
//            return null;
//        }
//
//        protected void onPostExecute(String getResponse)
//        {
//            JSONObject json = null;
//            if (!"".equals(resp))
//            {
//                try
//                {
//                    json = new JSONObject(resp);
//
//                    msg = json.getString("message");
//                    if ("success".equals(msg))
//                    {
//                        ViewDialog dialog = new ViewDialog();
//                        dialog.showDialog(DriverDetailsActivity.this, "Trailer Added Successfully");
//                        DriverStatusActivity.trailer_unit_no = ""+unit_no;
//                        mEdtTrailer.setText("Trailer# "+unit_no);
//
//                        String trailer_id = json.getString("trailer_id");
//                        selected_trailer = trailer_id;
//                        SaveSharedPreference.saveTrailerId(DriverDetailsActivity.this, selected_trailer);
//                    }
//                    else if ("Token Signature could not be verified.".equals(msg))
//                    {
//                        ViewDialog dialog = new ViewDialog();
//                        dialog.showDialog(DriverDetailsActivity.this, "Token Signature could not be verified, please try again");
//                    }
//                    else
//                    {
//                        new MaterialDialog.Builder(DriverDetailsActivity.this)
//                                .content(msg)
//                                .positiveText("OK")
//                                .show();
//                    }
//
//                }
//                catch (JSONException e)
//                {
//                    e.printStackTrace();
//                }
//            }
//            else
//            {
//                new MaterialDialog.Builder(DriverDetailsActivity.this)
//                        .content("Please check your internet connection and try again")
//                        .positiveText("OK")
//                        .show();
//            }
//            rotateLoading.stop();
//        }
//    }




    @Override
    public void onResume()
    {
        super.onResume();
        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();
        isInFront = true;

    }

    @Override
    public void onPause()
    {
        super.onPause();
        isInFront = false;
    }

    public class ViewDialogDriverDetailsPage
    {
        public void showDialog(Activity activity, String msg)
        {
            if (isInFront)
            {
                final Dialog dialog = new Dialog(activity);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setCancelable(false);
                dialog.setContentView(R.layout.dialogue_design);

                TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
                text.setText(msg);

                Button dialogButton = (Button) dialog.findViewById(R.id.btn_dialog);
                dialogButton.setOnClickListener(new View.OnClickListener()
                {
                    @Override
                    public void onClick(View v)
                    {
                        dialog.dismiss();
                        //mContext.recreate();
                    }
                });
                dialog.show();
            }
        }
    }



}
