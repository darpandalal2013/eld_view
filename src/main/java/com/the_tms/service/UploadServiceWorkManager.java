package com.the_tms.service;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ListenableWorker;
import androidx.work.NetworkType;
import androidx.work.WorkerParameters;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.the_tms.models.BulkUploadRequestModel.Record;
import com.the_tms.models.BulkUploadRequestModel.UploadRecordModel;
import com.the_tms.models.RecordTableModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDbModel;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.NetworkInfoClass;
import com.the_tms.utils.SaveSharedPreference;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.utils.TMSConstant.BulkUploadAPI;

public class UploadServiceWorkManager extends ListenableWorker
{
    Intent requestIntent;
    OkHttpClient client = new OkHttpClient();

    //  public static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private RequestBody body1 = null;
    public static final String BulkUploadURL = BulkUploadAPI;
    private Gson gson = new Gson();
    private JSONObject json;
    private String respString="";
    private String msg;

    DBLogs db;
    NetworkInfoClass nic;
    public static boolean checkInternetFlag = false;
    List<RecordTableModel> recordList = null;
    private int bluetoothConnectionCounter=0;
    List<UnidentifiedDbModel> unidentifiedDbModelList = null;
    String req = null;
    String request=null;


    /**
     * @param appContext   The application {@link Context}
     * @param workerParams Parameters to setup the internal state of this worker
     */
    public UploadServiceWorkManager(@NonNull Context appContext, @NonNull WorkerParameters workerParams)
    {
        super(appContext, workerParams);
    }

    @NonNull
    @Override
    public ListenableFuture<Result> startWork()
    {
        nic = new NetworkInfoClass(getApplicationContext());
        db = new DBLogs(getApplicationContext());

        // DBLogs dbLogs = new DBLogs(UploadService2.this);
        //  final Cursor cursor = dbLogs.getRecordToUpdatePerMinute();
        //  System.out.println("Called from service --> "+cursor.getCount());

        /*ActivityManager am = (ActivityManager) UploadService2.this.getSystemService(ACTIVITY_SERVICE);
// The first in the list of RunningTasks is always the foreground task.
        ActivityManager.RunningTaskInfo foregroundTaskInfo = am.getRunningTasks(1).get(0);
        String foregroundTaskPackageName = foregroundTaskInfo .topActivity.getPackageName();
        PackageManager pm = UploadService2.this.getPackageManager();
        PackageInfo foregroundAppPackageInfo = null;
        try
        {
            foregroundAppPackageInfo = pm.getPackageInfo(foregroundTaskPackageName, 0);
            String foregroundTaskAppName = foregroundAppPackageInfo.applicationInfo.loadLabel(pm).toString();
            Toast.makeText(this, "foregroundTaskAppName "+foregroundTaskAppName, Toast.LENGTH_LONG).show();
            System.out.println("foregroundTaskAppName "+foregroundTaskAppName);
        }
        catch (PackageManager.NameNotFoundException e)
        {
            e.printStackTrace();
        }*/


        req = BulkUpload();
        System.out.println("bh77 inside service Fire ");
        System.out.println("bh77 inside service request "+req);

        if(req!=null ) {
            if(!req.isEmpty()) {
                RequestBody body1 = new FormBody.Builder().add("records", req).build();
                callBulkUploadApi(body1);
            }
        }
        return null;
    }

    public String BulkUpload()
    {
        Gson gson = new Gson();
        recordList = db.getAllrecordsToUpload();

        System.out.println("bh77  in customApp bulkupload recordList"+recordList.toString());
        System.out.println("bh77  in customApp bulkupload recordList.size"+recordList.size());
        UploadRecordModel uploadRecordModel = new UploadRecordModel();
        List<Record> recordlistToUpload =new ArrayList<>();
        if (!recordList.isEmpty()) {
            for (int i = 0; i < recordList.size(); i++) {
                RecordTableModel rdm2 = recordList.get(i);
                // Gson gson2 = new Gson();
                Type type = new TypeToken<Record>() {}.getType();
                Record upm2 = gson.fromJson(rdm2.getRecord_obj(), type);
                recordlistToUpload.add(upm2);
            }
            uploadRecordModel.setRecords(recordlistToUpload);
            System.out.println("bh77  Upload JSON == " + uploadRecordModel.toString());
            req = gson.toJson(uploadRecordModel);
            System.out.println("bh77  Upload JSON request == " + req);
            // call service is request is not null

        }
        return req;

    }

    private void callBulkUploadApi(RequestBody reqToUploadbody)
    {

        Request request = new Request.Builder().url(BulkUploadURL + SaveSharedPreference.getToken(getApplicationContext())).post(reqToUploadbody).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {

                System.out.println("bh inside Upload service onFailure==");
                if(!recordList.isEmpty()) {
                    System.out.println("bh 2019 Upload service onFailure==" + recordList.toString());
                    System.out.println("bh inside Upload service onFailure size=="+recordList.size());
                }else{
                    System.out.println("bh inside Upload service onFailure== list is empty" );
                }
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful())
                {
                    // response fail
                    response.close();//After Covid19
                    //throw new IOException("Unexpected code " + response);
                }
                else
                {
                    //resposne success

                    //    System.out.println("bh7==="+response.body().string());
                    // System.out.println("bh7=response.body().toString()=="+response.body().toString());
                    respString= response.body().string();
                    //System.out.println("bh7=response.body()   respString==" + respString);
                    try {
                        json = new JSONObject(respString);

                        msg = json.getString("message");
                        if (msg.equals("success")) {


                            System.out.println("bh7=response    msg==" + msg);

                            try {
                                System.out.println("bh7 Result recordList ==" + recordList.size());
                                System.out.println("bh7 Result recordList ==" + recordList.toString());

                                if (!recordList.isEmpty()) {

                                    for (int i = 0; i < recordList.size(); i++) {
                                        System.out.println("bh7 for loop start ==");
                                        RecordTableModel rdm2 = recordList.get(i);
                                        System.out.println("bh7 for loop rdm2 ==" + rdm2.toString());
                                        db.deleteBulkRecord(rdm2.getRecord_id());
                                        System.out.println("bh7 for loop recordList ==" + rdm2.getRecord_id());
                                    }

                                }
                                recordList.clear();
                                //  req=null;
                                // request=null;

                            } catch (Exception e) {
                                e.printStackTrace();
                            }


                            //  callBackTohandler(msg);
                        }else {
                            //callBackTohandler(msg);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }


            }
        });


    }
}
