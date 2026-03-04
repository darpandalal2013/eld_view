package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.media.MediaScannerConnection;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import androidx.annotation.NonNull;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.kyanogen.signatureview.SignatureView;
import com.the_tms.models.Model;
import com.the_tms.ui.adapter.ViewFragmentApater;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomCheckBox;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.ui.activity.DriverStatusActivity.city;
import static com.the_tms.ui.activity.DriverStatusActivity.state;
import static com.the_tms.utils.TMSConstant.UploadDvirDataAPI;

/**
 * Created by Amlan on 3/7/2017.
 */

public class ViewActivity extends BaseActivity implements View.OnClickListener
{
    LinearLayout add_remove1, add_remove2;
    TextView add_removeTv1, add_removeTv2;
    DBLogs dbLogs;
    com.github.paolorotolo.expandableheightlistview.ExpandableHeightListView listView1, listView2;
    String dvir_column_id = "", dvir_data = "", dvir_data_status = "", dvir_data_values = "";
    ArrayList<Model> listViewModels;
    ArrayList<Model> listViewModels1;
    CustomTextView signatureBtn, currentTime, currentLocation, carrierName, currentOdoReading;
    com.victor.loading.rotate.RotateLoading rotateLoading;
    String msg = "", result = "";
    String endVehilcleDistance = "";
    CustomCheckBox txtVehicleConditionCheckBox, defectsCorrectedCheckBox, defectsNotCorrectedCheckBox;
    public static String truckDescription = "Truck - ";
    public static String trailerDescription = "Trailer - ";
    public static String truckPartNames = "";
    public static String trailerPartNames = "";
    String currentStatus = "", currentDate = "";
    int count = 0;
    private Menu menu;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.view_activity, null);
        addLayoutToContainer(v);
        dbLogs = new DBLogs(this);
        currentDate = getIntent().getStringExtra("currentDate");
        initView(v);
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

    public void initView(View view)
    {
        rotateLoading = (com.victor.loading.rotate.RotateLoading)view.findViewById(R.id.rotateLoading);
        add_remove1 = (LinearLayout)view.findViewById(R.id.add_remove1);
        add_remove1.setOnClickListener(this);
        add_remove2 = (LinearLayout)view.findViewById(R.id.add_remove2);
        add_remove2.setOnClickListener(this);

        add_removeTv1 = (TextView)view.findViewById(R.id.add_removeTv1);
        add_removeTv2 = (TextView)view.findViewById(R.id.add_removeTv2);
        signatureBtn = (CustomTextView) view.findViewById(R.id.signatureBtn);
        signatureBtn.setOnClickListener(this);

        currentTime = (CustomTextView)view.findViewById(R.id.currentTime);
        currentLocation = (CustomTextView)view.findViewById(R.id.currentLocation);
        carrierName = (CustomTextView)view.findViewById(R.id.carrierName);
        currentOdoReading = (CustomTextView)view.findViewById(R.id.currentOdoReading);

        txtVehicleConditionCheckBox = (CustomCheckBox)view.findViewById(R.id.txtVehicleConditionCheckBox);
        defectsCorrectedCheckBox = (CustomCheckBox)view.findViewById(R.id.defectsCorrectedCheckBox);
        defectsNotCorrectedCheckBox = (CustomCheckBox)view.findViewById(R.id.defectsNotCorrectedCheckBox);

        currentTime.setText("Time: "+GetCurrentTimeStringFormatForDB());
        currentLocation.setText("Location: "+state+", "+city);
        carrierName.setText("Carrier Name: "+SaveSharedPreference.getCompany(this));

        final Cursor cursor = dbLogs.getFormAndMannerData(GetCurrentDateForDB());
        if (cursor != null) {
            while (cursor.moveToNext())
            {
                endVehilcleDistance = cursor.getString(cursor.getColumnIndex("end_vehicle_distance"));
                currentOdoReading.setText("Odometer Reading: "+endVehilcleDistance);
            }
        }

        listView1 = (com.github.paolorotolo.expandableheightlistview.ExpandableHeightListView)view.findViewById(R.id.listView1);
        listView2 = (com.github.paolorotolo.expandableheightlistview.ExpandableHeightListView)view.findViewById(R.id.listView2);
    }



    @Override
    public void onClick(View view)
    {
        if (view == add_remove1)
        {
            Intent intent = new Intent(ViewActivity.this, DivrCheckListActivity.class);
            intent.putExtra("currentDate",currentDate);
            startActivity(intent);
        }
        if (view == add_remove2)
        {
            Intent intent = new Intent(ViewActivity.this, AddRemoveDefectUnits.class);
            intent.putExtra("currentDate",currentDate);
            startActivity(intent);
        }
        if (view == signatureBtn)
        {
            count = 0;
            SignatureDialog dialog = new SignatureDialog();
            dialog.showDialog(this);
        }
    }

    @Override
    public void onResume()
    {
        super.onResume();
        listViewModels = new ArrayList<Model>();
        listViewModels1 = new ArrayList<Model>();
        if (dbLogs.getNoRecordsDvirTableForCurrentDayTwo(currentDate) > 0)
        {
            trailerDescription = "Trailer - ";
            trailerPartNames = "";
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
                        int index = Integer.valueOf(dvir_column_id);
                        index = index+40;
                        Model model = new Model();
                        model.setPartName(dvir_data);
                        model.setDefectDescription(dvir_data_values);
                        listViewModels.add(model);
                        trailerDescription = trailerDescription+" "+dvir_data+": "+dvir_data_values+", ";
                        trailerPartNames = trailerPartNames+""+index+",";
                        System.out.println("trailerPartNames --> "+trailerPartNames);
                        System.out.println("trailerDescription --> "+trailerDescription);
                    }
                }
            }
            listView2.setAdapter(new ViewFragmentApater(ViewActivity.this,R.mipmap.ic_launcher,listViewModels));
            listView2.setExpanded(true);
        }

        if (dbLogs.getNoRecordsDvirTableForCurrentDay(currentDate) > 0)
        {
            truckDescription = "Truck - ";
            truckPartNames = "";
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
                        int index = Integer.valueOf(dvir_column_id);
                        index = index+1;
                        Model model = new Model();
                        model.setPartName(dvir_data);
                        model.setDefectDescription(dvir_data_values);
                        listViewModels1.add(model);
                        truckDescription = truckDescription+" "+dvir_data+": "+dvir_data_values+", ";
                        truckPartNames = truckPartNames+""+index+",";
                        System.out.println("truckPartNames --> "+truckPartNames);
                        System.out.println("truckDescription --> "+truckDescription);
                    }
                }
            }
            listView1.setAdapter(new ViewFragmentAdapter1(ViewActivity.this,R.mipmap.ic_launcher,listViewModels1));
            listView1.setExpanded(true);
        }

        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();


    }

    private class UploadDvirData extends AsyncTask<String, Void, String>
    {
        final String IMGUR_CLIENT_ID = "...";
        final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");
        OkHttpClient client = new OkHttpClient();
        String resp = "", truck_id, trailer_id, vehicle_issue_ids = "", status, mileage, date, description, severity, condition_satisfactory,
            defects_corrected, defects_need_correction;

        public UploadDvirData(String truck_id, String trailer_id, String vehicle_issue_ids, String status, String mileage, String date,
                              String description, String severity, String condition_satisfactory, String defects_corrected,
                              String defects_need_correction )
        {
            this.truck_id = truck_id;
            this.trailer_id = trailer_id;
            this.vehicle_issue_ids = vehicle_issue_ids;
            this.status = status;
            this.mileage = mileage;
            this.date = date;
            this.description = description;
            this.severity = severity;
            this.condition_satisfactory = condition_satisfactory;
            this.defects_corrected = defects_corrected;
            this.defects_need_correction = defects_need_correction;
        }

        protected void onPreExecute()
        {
            super.onPreExecute();

            if (txtVehicleConditionCheckBox.isChecked())
            {
                condition_satisfactory = "true";
            }
            if (defectsCorrectedCheckBox.isChecked())
            {
                defects_corrected = "true";
            }
            if (defectsNotCorrectedCheckBox.isChecked())
            {
                defects_need_correction = "true";
            }
            description = truckDescription + " " + trailerDescription;

            System.out.println("bh view description"+description);
            description = description.substring(0,description.length()-1);
            System.out.println("bh view  after substring description"+description);

            vehicle_issue_ids = truckPartNames+trailerPartNames;
            if (!"".equals(vehicle_issue_ids))
            {
                vehicle_issue_ids = vehicle_issue_ids.substring(0,vehicle_issue_ids.length()-1);
            }


            if(mileage.isEmpty() || mileage == null)
            {
                mileage = "0";
            }

            currentStatus = SaveSharedPreference.getDriversSelectedStatus(ViewActivity.this);
            if ("0".equals(currentStatus))
            {
                currentStatus = "No Status";
            }

        }

        @Override
        protected String doInBackground(String... params)
        {
            try
            {
                String sourceImageFile = SaveSharedPreference.getDvirSignatureImagePath(ViewActivity.this);
                File sourceFile = new File(sourceImageFile);

                Log.d("TAG", "File...::::" + sourceFile + " : " + sourceFile.exists());

                final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");
                String filename = sourceImageFile.substring(sourceImageFile.lastIndexOf("/")+1);

                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("truck_id", truck_id)
                        .addFormDataPart("trailer_id", trailer_id)
                        .addFormDataPart("vehicle_issue_ids", vehicle_issue_ids)
                        .addFormDataPart("status", status)
                        .addFormDataPart("mileage", mileage)
                        .addFormDataPart("date", date)
                        .addFormDataPart("description", description)
                        .addFormDataPart("severity", severity)
                        .addFormDataPart("condition_satisfactory", condition_satisfactory)
                        .addFormDataPart("defects_corrected", defects_corrected)
                        .addFormDataPart("defects_need_correction", defects_need_correction)
                        .addFormDataPart("trip_status", currentStatus)
                        .addFormDataPart("uploadfile", filename, RequestBody.create(MEDIA_TYPE_PNG, sourceFile))
                        .build();

                Request request = new Request.Builder().url(params[0]).post(requestBody).build();
                //Request request = new Request.Builder().url(URL_UPLOAD_IMAGE).post(requestBody).build();
                OkHttpClient client = new OkHttpClient();
                Response response = client.newCall(request).execute();
                if (response.isSuccessful())
                {
                    resp = response.body().string();
                }
                else
                {
                    resp = "false";
                    throw new IOException("Unexpected code" + response.toString());
                }

                //Log.e("TAG", "Error: " + res);
                //return new JSONObject(res);

//                response = client.newCall(request).execute();
//                if (!response.isSuccessful())
//                {
//                    resp = response.body().string();
//                    throw new IOException("Unexpected code" + response.toString());
//                }
//                resp = response.body().string();
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            return "";
        }

        protected void onPostExecute(String getResponse)
        {
            if (!"false".equals(resp) && !"".equals(resp))
            {
                JSONObject json = null;
                try
                {
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success"))
                    {
                        /*ViewDialog dialog = new ViewDialog();
                        dialog.showDialog(ViewActivity.this, "DVIR data uploaded Successfully");*/

                        new MaterialDialog.Builder(ViewActivity.this)
                                .content("DVIR data uploaded Successfully")
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback()
                                {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                    {
                                        finish();
                                    }
                                })
                                .show();
                    }

                    else if (msg.equals("signature required"))
                    {
                        new MaterialDialog.Builder(ViewActivity.this)
                                .content("Signature Required")
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback()
                                {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                    {
                                        dialog.dismiss();
                                    }
                                })
                                .show();

                       /* ViewDialog dialog = new ViewDialog();
                        dialog.showDialog(ViewActivity.this, "signature required");*/
                    }
                    else
                    {
                        new MaterialDialog.Builder(ViewActivity.this)
                                .content(msg)
                                .positiveText("OK")
                                .show();
                    }
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }
            }
            else
            {
                new MaterialDialog.Builder(ViewActivity.this)
                        .content("DVIR data uploaded Successfully")
                        .positiveText("OK")
                        .onPositive(new MaterialDialog.SingleButtonCallback()
                        {
                            @Override
                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                            {
                                finish();
                            }
                        })
                        .show();
                //ViewDialog dialog = new ViewDialog();
                //dialog.showDialog(ViewActivity.this, "DVIR data uploaded Successfully");
            }

        }
    }

    public class SignatureDialog
    {
        public void showDialog(Activity activity)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(true);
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
                                    SaveSharedPreference.SaveDvirSignaturePath(ViewActivity.this,  file.getPath());
                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT)
                                    {
                                        new MyMediaScanner(ViewActivity.this, file);
                                    }
                                    else
                                    {
                                        ArrayList<String> toBeScanned = new ArrayList<String>();
                                        toBeScanned.add(file.getAbsolutePath());
                                        String[] toBeScannedStr = new String[toBeScanned.size()];
                                        toBeScannedStr = toBeScanned.toArray(toBeScannedStr);
                                        MediaScannerConnection.scanFile(ViewActivity.this, toBeScannedStr, null, null);
                                    }
                                }
                            }
                        }
                        catch (IOException e)
                        {
                            e.printStackTrace();
                        }
                    }


                    if (count == 0)
                    {
                        UploadDvirData uploadDvirData = new UploadDvirData(SaveSharedPreference.getTractorID(ViewActivity.this),
                                SaveSharedPreference.getSelectedTrailer(ViewActivity.this),"","Pending",endVehilcleDistance,
                                currentDate+" "+GetCurrentTimeStringFormatForDB()+":00","","High","false","false","false");
                        try
                        {
                            count++;
                            result = uploadDvirData.execute(UploadDvirDataAPI+ SaveSharedPreference.getToken(ViewActivity.this)).get();
                        }
                        catch (Exception e)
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
