package com.the_tms.sync_adapter;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.AbstractThreadedSyncAdapter;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SyncResult;
import android.database.Cursor;
import android.os.Bundle;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;


import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.the_tms.models.BulkUploadRequestModel.Record;
import com.the_tms.models.BulkUploadRequestModel.UploadRecordModel;
import com.the_tms.models.RecordTableModel;
import com.the_tms.utils.Debug;
import com.the_tms.utils.SaveSharedPreference;
import com.the_tms.content_provider.TmsContract.TmsUploadLogsclass;
import com.tms.R;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.content_provider.TmsContract.CONTENT_AUTHORITY;
import static com.the_tms.utils.TMSConstant.BulkUploadAPI;

/**

 */

public class TxnSyncAdapter extends AbstractThreadedSyncAdapter {

    private static final String TAG = "SyncAdapter";
    private static final int SYNC_INTERVAL = 120; // in seconds

    private Context context;

    private final String[] BULK_TXNS_PROJECTION = {
            TmsUploadLogsclass.COLUMN_KEY_LOGS_OBJ_ID,
            TmsUploadLogsclass.COLUMN_KEY_LOGS_OBJ_MODELS,
            TmsUploadLogsclass.COLUMN_KEY_LOGS_TIME,

    };

    //private final int COL_POSITION_ID = 0;
    private final int COL_POSITION_OBJ_ID = 0;
    private final int COL_POSITION_OBJ_MODEL = 1;
    private final int COL_POSITION_OBJ_TIME = 2;



    String req = null;
    String request=null;

    List<RecordTableModel> recordList = new ArrayList<RecordTableModel>();;
//for network call
Intent requestIntent;
    OkHttpClient client = new OkHttpClient();

    //  public static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private RequestBody body1 = null;
    public static final String BulkUploadURL =BulkUploadAPI;
    private Gson gson = new Gson();
    private JSONObject json;
    private String respString="";
    private String msg;
    private String recordCount;


    public TxnSyncAdapter(Context context, boolean autoInitialize) {
        super(context, autoInitialize);
        this.context = context;
    }

    @Override
    public void onPerformSync(Account account, Bundle bundle, String authority, ContentProviderClient contentProviderClient, SyncResult syncResult) {

        Debug.e(TAG, "..............................Sync started", "..............");

        ContentResolver contentResolver = context.getContentResolver();
        String loadSortOrder = TmsUploadLogsclass.COLUMN_KEY_LOGS_TIME + " ASC";
        Cursor bulkCursor = contentResolver.query(TmsUploadLogsclass.buildAllTxnsUri(), BULK_TXNS_PROJECTION, null, null, loadSortOrder);
        Debug.e(TAG, "load cursor count ", bulkCursor.getCount());
        //prepare request from table
        if(bulkCursor.getCount()>0) {
            request = BulkUpload(bulkCursor);
            if(request!=null) {
                PostBulkRequest(request);
            }
        }
    }

    public String BulkUpload(Cursor cursor) {
        Gson gson = new Gson();
        if(cursor!=null) {
            if (cursor.moveToFirst()) {
                do {
                    RecordTableModel myrecord = new RecordTableModel();
                    myrecord.setRecord_id(Integer.parseInt(cursor.getString(COL_POSITION_OBJ_ID)));
                    myrecord.setRecord_obj(cursor.getString(COL_POSITION_OBJ_MODEL));
                    myrecord.setTime(cursor.getString(COL_POSITION_OBJ_TIME));
                    recordList.add(myrecord);
                } while (cursor.moveToNext());
            }
            //cursor==null

          //  System.out.println("bh77  in customApp bulkupload recordList" + recordList.toString());
            UploadRecordModel uploadRecordModel = new UploadRecordModel();
            List<Record> recordlistToUpload = new ArrayList<>();
            if (!recordList.isEmpty()) {
                for (int i = 0; i < recordList.size(); i++) {
                    RecordTableModel rdm2 = recordList.get(i);
                    // Gson gson2 = new Gson();
                    Type type = new TypeToken<Record>() {
                    }.getType();
                    Record upm2 = gson.fromJson(rdm2.getRecord_obj(), type);
                    recordlistToUpload.add(upm2);
                }
                uploadRecordModel.setRecords(recordlistToUpload);
                System.out.println("bh77  Upload JSON == " + uploadRecordModel.toString());
                req = gson.toJson(uploadRecordModel);
                System.out.println("bh77  Upload JSON request == " + req);
                // call service is request is not null

            }
        }// if cursor is not null ends
        return req;

    }

    public void PostBulkRequest(String req){
        RequestBody reqToUploadbody = new FormBody.Builder().add("records", req).build();

        Request request = new Request.Builder().url(BulkUploadURL + SaveSharedPreference.getToken(context)).post(reqToUploadbody).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                recordList.clear();

                System.out.println("bh inside Upload service onFailure==");
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    // response fail
                    recordList.clear();


                    throw new IOException("Unexpected code " + response);
                } else {
                    //resposne success

                    //    System.out.println("bh7==="+response.body().string());
                    // System.out.println("bh7=response.body().toString()=="+response.body().toString());
                    respString= response.body().string();
                    System.out.println("bh7=response.body()   respString==" + respString);
                    try {
                        json = new JSONObject(respString);

                        msg = json.getString("message");
                        recordCount=json.getString("total_inserted");
                        int rc=Integer.parseInt(recordCount);

                        if (msg.equals("success")) {
                            System.out.println("bh7=response    msg==" + msg);
                            System.out.println("bh7=recordList.size()==" + recordList.size());
                            System.out.println("bh7= rc    ==" + rc);
                            if(rc==recordList.size()) {
                                deleteBulkRecords(Integer.parseInt(recordCount));

                            }else{
                                recordList.clear();
                            }
                        }else {
                            //callBackTohandler(msg);
                            recordList.clear();

                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }


            }
        });


    }



    public void deleteBulkRecords(int id) {
        ContentResolver contentResolver = context.getContentResolver();

        if (!recordList.isEmpty()) {

            for (int i = 0; i < recordList.size(); i++) {
                System.out.println("bh7 for loop start ==");
                RecordTableModel rdm2 = recordList.get(i);
                System.out.println("bh7 for loop rdm2 ==" + rdm2.toString());
                int rowsDeleted = contentResolver.delete(TmsUploadLogsclass.buildDeleteTxnsUri(), TmsUploadLogsclass.COLUMN_KEY_LOGS_OBJ_ID+ " = ?",  new String[] { String.valueOf(rdm2.getRecord_id())});
                System.out.println("bh7 for loop rowsDeleted ==" +rowsDeleted);
            }

        }



         recordList.clear();
        req=null;
        request=null;

    }


    public static void syncImmediately(Context context) {
        Bundle bundle = new Bundle();
        bundle.putBoolean(ContentResolver.SYNC_EXTRAS_MANUAL, true);
        bundle.putBoolean(ContentResolver.SYNC_EXTRAS_EXPEDITED, true);
        ContentResolver.requestSync(CreateOrGetSyncAccount(context), context.getString(R.string.content_tms_authority), bundle);
    }


    public static Account CreateOrGetSyncAccount(Context context) {

        AccountManager accountManager = (AccountManager) context.getSystemService(Context.ACCOUNT_SERVICE);
        // Create the account type and default account
        Account newAccount = new Account(context.getString(R.string.app_name), context.getString(R.string.sync_ac_type));

        if (accountManager.getPassword(newAccount) == null) {

            if (accountManager.addAccountExplicitly(newAccount, "", null) == false) {
                return null;
            }
            ContentResolver.setIsSyncable(newAccount, CONTENT_AUTHORITY, 1);
            ContentResolver.addPeriodicSync(newAccount, context.getString(R.string.content_tms_authority), new Bundle(), SYNC_INTERVAL);
            ContentResolver.setSyncAutomatically(newAccount, context.getString(R.string.content_tms_authority), true);
            syncImmediately(context);

        }

        return newAccount;
    }
}
