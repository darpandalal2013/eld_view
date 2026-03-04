package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.media.MediaScannerConnection;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.kyanogen.signatureview.SignatureView;
import com.squareup.picasso.Picasso;
import com.the_tms.models.CSVdbModel.CSVFormAndMannerDBmodel;
import com.the_tms.permission.PermissionsActivity;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.utils.TMSConstant.UploadFormAndMannerAPI;

/**
 * Created by Amlan on 3/8/2017.
 */

public class FormAndMannerActivity extends BaseActivity implements BaseView,View.OnClickListener
{
    static String dateString, start_time, total_miles, truck_id, trailer_id, remark, total_hrs, shipper, tripIdFromDb;
    private TextView mEdtDate, mEdtTotalMiles, mEdtTruck, mEdtTrailer, mEdtCarrier, mEdtStartTime, mEdtOfficeAddress, mEdtCoDriver, mEdtTotalHRS;
    private EditText   mEdtRemark,  mEdtShipper, tripId;
    //TextView txtUpdateFormAndManner;
    com.victor.loading.rotate.RotateLoading rotateLoading;
    String result = "";
    ImageView mEdtSignature;
    DBLogs dbLogs;
    String dateSelected = "";
    Context mContext;
    String dbFormatedDate = null;
    ProgressDialog progressDialog;
    String resp = "", msg = "";
    private Menu menu;
    private boolean isInFront;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_form_and_manner, null);
        addLayoutToContainer(v);
        mContext = this;
        dbLogs = new DBLogs(mContext);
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

    @Override
    public void initView(View view)
    {
        dateSelected = getIntent().getStringExtra("dateSelected");
        String inputPattern = "dd-MM-yyyy";
        String outputPattern = "yyyy-MM-dd";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        if (!BluetoothDeviceListActivity.bluetoothConnected)
        {
            lowerBanner.setVisibility(View.VISIBLE);
        }
        else
        {
            lowerBanner.setVisibility(View.GONE);
        }

        Date date = null;
        try
        {
            date = inputFormat.parse(dateSelected);
            dbFormatedDate = outputFormat.format(date);
        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }

        rotateLoading = (com.victor.loading.rotate.RotateLoading)view.findViewById(R.id.rotateLoading);
        view.findViewById(R.id.txtUpdateFormAndManner).setOnClickListener(this);
        view.findViewById(R.id.signLogTv).setOnClickListener(this);
        mEdtDate = (TextView) view.findViewById(R.id.edtErrorDate);
        mEdtTotalMiles = (TextView) view.findViewById(R.id.edtTotalMiles);
        mEdtTruck = (TextView) view.findViewById(R.id.edtTruck);
        mEdtTrailer = (TextView) view.findViewById(R.id.edtTrailer);
        mEdtCarrier = (TextView) view.findViewById(R.id.edtCarrier);
        mEdtSignature = (ImageView) view.findViewById(R.id.edtSignature);
        mEdtStartTime = (TextView) view.findViewById(R.id.edtStartTime);
        mEdtOfficeAddress = (TextView) view.findViewById(R.id.edtMOfficeAddress);
        mEdtCoDriver = (TextView) view.findViewById(R.id.edtCoDriver);
        mEdtTotalHRS = (TextView) view.findViewById(R.id.edtTotalHrs);
        mEdtShipper = (EditText) view.findViewById(R.id.edtShipper);
        tripId = (EditText) view.findViewById(R.id.tripId);
        mEdtRemark = (EditText) view.findViewById(R.id.edtRemarks);




        final Cursor cursor = dbLogs.getFormAndMannerData(dbFormatedDate);
        if (cursor != null)
        {
            int counter = 0;
            while (cursor.moveToNext())
            {
                dateString = cursor.getString(cursor.getColumnIndex("start_date"));
                start_time = cursor.getString(cursor.getColumnIndex("trip_start_time"));
                total_miles = cursor.getString(cursor.getColumnIndex("total_miles"));
                truck_id = cursor.getString(cursor.getColumnIndex("tractor_id"));
                trailer_id = cursor.getString(cursor.getColumnIndex("trailer_id"));
                remark = cursor.getString(cursor.getColumnIndex("remarks"));
                total_hrs = cursor.getString(cursor.getColumnIndex("total_hours"));
                tripIdFromDb = cursor.getString(cursor.getColumnIndex("trip_id"));


                mEdtDate.setText("Date - "+cursor.getString(cursor.getColumnIndex("start_date")));
                mEdtTotalMiles.setText("Total Miles - "+cursor.getString(cursor.getColumnIndex("total_miles")));
                mEdtTruck.setText("Truck - "+cursor.getString(cursor.getColumnIndex("truck_no")));
                mEdtTrailer.setText("Trailer - "+cursor.getString(cursor.getColumnIndex("trailer_no")));
                mEdtCarrier.setText("Carrier -  "+cursor.getString(cursor.getColumnIndex("carrier_name")));
                mEdtStartTime.setText("Start Time - "+cursor.getString(cursor.getColumnIndex("trip_start_time")));
                mEdtRemark.setText("Remarks - "+cursor.getString(cursor.getColumnIndex("remarks")));
                Selection.setSelection(mEdtRemark.getText(), mEdtRemark.getText().length());

                if (cursor.getString(cursor.getColumnIndex("co_driver_name")).equals("0"))
                {
                    mEdtCoDriver.setText("Co-Driver - None");
                }
                else
                {
                    mEdtCoDriver.setText("Co-Driver - "+cursor.getString(cursor.getColumnIndex("co_driver_name")));
                }

                mEdtTotalHRS.setText("Total Hours - "+cursor.getString(cursor.getColumnIndex("total_hours")));
                mEdtOfficeAddress.setText(""+cursor.getString(cursor.getColumnIndex("company_address")));
                String tmpStr = tripIdFromDb.substring(tripIdFromDb.indexOf("|")+1);
                tripId.setText("Trip# - "+tmpStr);
                Selection.setSelection(tripId.getText(), tripId.getText().length());

                tripId.addTextChangedListener(new TextWatcher()
                {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2)
                    {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2)
                    {

                    }

                    @Override
                    public void afterTextChanged(Editable editable)
                    {
                        if (!editable.toString().startsWith("Trip# - "))
                        {
                            tripId.setText("Trip# - ");
                            Selection.setSelection(tripId.getText(), tripId.getText().length());
                        }
                    }
                });

                mEdtRemark.addTextChangedListener(new TextWatcher()
                {
                    @Override
                    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2)
                    {

                    }

                    @Override
                    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2)
                    {

                    }

                    @Override
                    public void afterTextChanged(Editable editable)
                    {
                        if (!editable.toString().startsWith("Remarks - "))
                        {
                            mEdtRemark.setText("Remarks - ");
                            Selection.setSelection(mEdtRemark.getText(), mEdtRemark.getText().length());
                        }
                    }
                });
                counter++;
            }
            if (counter == 0)
            {
                new MaterialDialog.Builder(FormAndMannerActivity.this)
                        .content("No Form and Manner Records found for this date")
                        .neutralText("Ok")
                        .onNeutral(new MaterialDialog.SingleButtonCallback() {
                            @Override
                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                            {
                                dialog.dismiss();
                                FormAndMannerActivity.this.finish();
                            }
                        })
                .show();
            }
        }

        Picasso.with(FormAndMannerActivity.this).load("file://"+ SaveSharedPreference.getSignatureImagePath(FormAndMannerActivity.this)).fit().into(mEdtSignature);
    }

    @Override
    public <T> void setDataOnView(T data) {

    }

    @Override
    public void onClick(View view)
    {
        switch (view.getId())
        {
            case R.id.txtUpdateFormAndManner:
                
                if (!"0".equals(SaveSharedPreference.getSignatureImagePath(FormAndMannerActivity.this)))
                {
                    String tripIdFromForm = tripId.getText().toString();
                    if(tripIdFromForm.length() > 8) {
                        tripIdFromForm = tripIdFromForm.substring(8).trim();

                    }else{
                        tripIdFromForm = tripIdFromForm.trim();
                    }
                    String remarkFromForm = mEdtRemark.getText().toString();

                    if(remarkFromForm.length() > 10) {

                        remarkFromForm = remarkFromForm.substring(10).trim();
                    }else{
                        remarkFromForm = remarkFromForm.trim();
                    }
                    if (!"".equals(tripIdFromForm))
                    {
                        if (tripIdFromDb.equals(tripIdFromForm) && remark.equals(remarkFromForm))
                        {
                            UploadFormAndMannerData(dateString, start_time, total_miles, truck_id, trailer_id, remark, total_hrs, "",tripIdFromDb);
                        }
                        else
                        {
                            String tripIdForTheSelectedDate = dbLogs.getTripIdInitialsForTheSelectedDate(dateString);
                            tripIdForTheSelectedDate = tripIdForTheSelectedDate.substring(0, tripIdForTheSelectedDate.indexOf("|")+1);
                            System.out.println("tripIdForTheSelectedDate --> "+tripIdForTheSelectedDate);
                            tripIdForTheSelectedDate = tripIdForTheSelectedDate+tripIdFromForm;
                            System.out.println("tripIdForTheSelectedDate --> "+tripIdForTheSelectedDate);

                            /*long yourmilliseconds = System.currentTimeMillis();
                            SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
                            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                            Date resultdate = new Date(yourmilliseconds);
                            String loading_tripid = SaveSharedPreference.getCompanyID(context)+SaveSharedPreference.getDriverID(context)+df.format(resultdate)+"|"+tripIdFromForm;*/
                            //SaveSharedPreference.SaveTripId(context,tripIdForTheSelectedDate);
                            dbLogs.updateTripIdInFormAndManner(dateString, tripIdForTheSelectedDate);
                            dbLogs.updateRemarkInFormAndManner(dateString, remarkFromForm);
                            UploadFormAndMannerData(dateString, start_time, total_miles, truck_id, trailer_id, remarkFromForm, total_hrs, "",tripIdFromForm);
                        }
                    }
                    else
                    {
                        Toast.makeText(mContext, "Trip id cannot be empty or null", Toast.LENGTH_LONG).show();
                    }
                }
                else 
                {
                    Toast.makeText(mContext, "You will have to the sign form and manner report before uploading it", Toast.LENGTH_LONG).show();
                    //ShowMessage("You will have to the sign form and manner report before uploading it", mContext);
                }
                
                break;
            case R.id.signLogTv:
                SignatureDialog dialog = new SignatureDialog();
                dialog.showDialog(this);
                break;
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
                                    SaveSharedPreference.SaveSignaturePath(FormAndMannerActivity.this,  file.getPath());
                                    Picasso.with(FormAndMannerActivity.this).load("file://"+ SaveSharedPreference.getSignatureImagePath(FormAndMannerActivity.this)).fit().into(mEdtSignature);
                                    DBLogs dbLogs = new DBLogs(FormAndMannerActivity.this);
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
                                        new MyMediaScanner(FormAndMannerActivity.this, file);
                                    }
                                    else
                                    {
                                        ArrayList<String> toBeScanned = new ArrayList<String>();
                                        toBeScanned.add(file.getAbsolutePath());
                                        String[] toBeScannedStr = new String[toBeScanned.size()];
                                        toBeScannedStr = toBeScanned.toArray(toBeScannedStr);
                                        MediaScannerConnection.scanFile(FormAndMannerActivity.this, toBeScannedStr, null, null);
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

    public void ShowMessage(String msg, Context context)
    {
        new MaterialDialog.Builder(FormAndMannerActivity.this)
                .content(msg)
                .positiveText("OK")
                .show();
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


    public void UploadFormAndMannerData(String date, String start_time, String total_miles, String truck_id, String trailer_id, String remark,
                                        String total_hrs, String shipper, String trip_id)
    {
        resp = "";
        msg = "";
        FormAndMannerActivity.this.runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                progressDialog = new ProgressDialog(FormAndMannerActivity.this);
                progressDialog.setCancelable(false);
                progressDialog.setMessage("Uploading Form and Manner info. please wait...");
                progressDialog.show();
            }
        });

        try
        {
            String sourceImageFile = SaveSharedPreference.getSignatureImagePath(FormAndMannerActivity.this);
            File sourceFile = new File(sourceImageFile);

            Log.d("TAG", "File...::::" + sourceFile + " : " + sourceFile.exists());

            final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/*");
            String filename = sourceImageFile.substring(sourceImageFile.lastIndexOf("/")+1);

            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("date", date)
                    .addFormDataPart("start_time", start_time)
                    .addFormDataPart("total_miles", total_miles)
                    .addFormDataPart("truck_id", truck_id)
                    .addFormDataPart("trailer_id", trailer_id)
                    .addFormDataPart("remark", remark)
                    .addFormDataPart("total_hrs", total_hrs)
                    .addFormDataPart("shipper", "0")
                    .addFormDataPart("uploadfile", filename, RequestBody.create(MEDIA_TYPE_PNG, sourceFile))
                    .addFormDataPart("trip_id", trip_id)
                    .build();

            Request request = new Request.Builder().url(UploadFormAndMannerAPI+SaveSharedPreference.getToken(FormAndMannerActivity.this)).post(requestBody).build();
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();

            client.newCall(request).enqueue(new Callback()
            {
                @Override
                public void onFailure(Call call, IOException e)
                {
                    FormAndMannerActivity.this.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            if (progressDialog.isShowing())
                            {
                                progressDialog.dismiss();
                                Toast.makeText(mContext, "Couldn't connect to the server, please try again", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException
                {
                    FormAndMannerActivity.this.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            if (progressDialog.isShowing())
                            {
                                progressDialog.dismiss();
                            }
                        }
                    });

                    if (!response.isSuccessful())
                    {
                        throw new IOException("Unexpected code" + response.toString());
                    }
                    resp = response.body().string();

                    if (!"".equals(resp))
                    {
                        JSONObject json = null;
                        try
                        {
                            json = new JSONObject(resp);
                            msg = json.getString("message");
                            if (msg.equals("success"))
                            {
                                FormAndMannerActivity.this.runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        new MaterialDialog.Builder(FormAndMannerActivity.this)
                                                .content("Form and Manner Data uploaded successfully")
                                                .cancelable(false)
                                                .positiveText("OK").onPositive(new MaterialDialog.SingleButtonCallback()
                                        {
                                            @Override
                                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                            {
                                                finish();
                                            }
                                        }).show();
                                    }
                                });
                                //Toast.makeText(FormAndMannerActivity.this, "Form and Manner Data uploaded successfully", Toast.LENGTH_LONG).show();
                                //ShowMessage("Form and Manner Data uploaded successfully", mContext);

                            }

                            else if (msg.equals("signature required"))
                            {
                                FormAndMannerActivity.this.runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        Toast.makeText(FormAndMannerActivity.this, "Signature required", Toast.LENGTH_LONG).show();
                                    }
                                });

                                //ShowMessage("Signature required", mContext);
                            }
                            else
                            {
                                FormAndMannerActivity.this.runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        if (isInFront)
                                        {
                                            new MaterialDialog.Builder(FormAndMannerActivity.this)
                                                    .content(msg)
                                                    .positiveText("OK")
                                                    .show();
                                        }
                                    }
                                });
                                //Toast.makeText(FormAndMannerActivity.this, msg, Toast.LENGTH_LONG).show();
                                //ShowMessage(msg, mContext);
                            }
                        }
                        catch (JSONException e)
                        {
                            e.printStackTrace();
                        }
                    }
                    else
                    {
                        FormAndMannerActivity.this.runOnUiThread(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                Toast.makeText(FormAndMannerActivity.this, "Couldn't connect to the server, please check your internet connection and try again", Toast.LENGTH_LONG).show();
                            }
                        });

                        //ShowMessage("Couldn't connect to the server, please check your internet connection and try again", mContext);
                    }

                }
            });



        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private class UploadFormAndManner extends AsyncTask<String, Void, String>
    {
        final String IMGUR_CLIENT_ID = "...";
        final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");
        OkHttpClient client = new OkHttpClient();
        String resp = "", date, start_time, total_miles, truck_id, trailer_id, remark, total_hrs, shipper,trip_id;
        Response response;


        public UploadFormAndManner(String date, String start_time, String total_miles, String truck_id, String trailer_id, String remark,
                           String total_hrs, String shipper,String trip_id)
        {
            this.date = date;
            this.start_time = start_time;
            this.total_miles = total_miles;
            this.truck_id = truck_id;
            this.trailer_id = trailer_id;
            this.remark = remark;
            this.total_hrs = total_hrs;
            this.shipper = shipper;
            this.trip_id=trip_id;
        }

        protected void onPreExecute()
        {
            rotateLoading.start();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {
            try
            {
                String sourceImageFile = SaveSharedPreference.getSignatureImagePath(FormAndMannerActivity.this);
                File sourceFile = new File(sourceImageFile);

                Log.d("TAG", "File...::::" + sourceFile + " : " + sourceFile.exists());

                final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/*");
                String filename = sourceImageFile.substring(sourceImageFile.lastIndexOf("/")+1);

                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("date", date)
                        .addFormDataPart("start_time", start_time)
                        .addFormDataPart("total_miles", total_miles)
                        .addFormDataPart("truck_id", truck_id)
                        .addFormDataPart("trailer_id", trailer_id)
                        .addFormDataPart("remark", remark)
                        .addFormDataPart("total_hrs", total_hrs)
                        .addFormDataPart("shipper", "0")
                        .addFormDataPart("uploadfile", filename, RequestBody.create(MEDIA_TYPE_PNG, sourceFile))
                        .addFormDataPart("trip_id", trip_id)
                        .build();

                Request request = new Request.Builder().url(params[0]).post(requestBody).build();
                //Request request = new Request.Builder().url(URL_UPLOAD_IMAGE).post(requestBody).build();
                OkHttpClient client = new OkHttpClient();
                /*Response response = client.newCall(request).execute();
                String res = response.body().string();
                Log.e("TAG", "Error: " + res);*/
                //return new JSONObject(res);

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
            if (!"".equals(resp))
            {
                JSONObject json = null;
                try
                {
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success"))
                    {
                        Toast.makeText(FormAndMannerActivity.this, "Form and Manner Data uploaded successfully", Toast.LENGTH_LONG).show();
                        //ShowMessage("Form and Manner Data uploaded successfully", mContext);

                    }

                    else if (msg.equals("signature required"))
                    {
                        Toast.makeText(FormAndMannerActivity.this, "Signature required", Toast.LENGTH_LONG).show();
                        //ShowMessage("Signature required", mContext);
                    }
                    else
                    {
                        Toast.makeText(FormAndMannerActivity.this, msg, Toast.LENGTH_LONG).show();
                        //ShowMessage(msg, mContext);
                    }
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }
            }
            else
            {
                Toast.makeText(FormAndMannerActivity.this, "Couldn't connect to the server, please check your internet connection and try again", Toast.LENGTH_LONG).show();
                //ShowMessage("Couldn't connect to the server, please check your internet connection and try again", mContext);
            }


            rotateLoading.stop();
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

    @Override
    public void onPause() {
        super.onPause();
        isInFront = false;
    }




    private void startPermissionsActivity(String[] permission)
    {
        PermissionsActivity.startActivityForResult(this, 0, permission);
    }

    @Override
    public void onBackPressed() {
        this.finish();
    }

    public class GenericTextWatcher implements TextWatcher
    {
        View view;
        GenericTextWatcher(View view)
        {
            this.view = view;
        }

        @Override
        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2)
        {

        }

        @Override
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2)
        {

        }

        @Override
        public void afterTextChanged(Editable editable)
        {
            String text = editable.toString();
            switch (view.getId())
            {
                case R.id.tripId:
                    tripId.setText("Trip# - ");
                    break;

                case R.id.edtRemarks:
                    mEdtRemark.setText("Remarks - ");
                    break;
            }
            /*if (!editable.toString().startsWith("Trip# - "))
            {
                tripId.setText("Trip# - ");
            }
            else if (!editable.toString().startsWith("Remarks - "))
            {
                mEdtRemark.setText("Remarks - ");
            }*/
        }
    }
}
