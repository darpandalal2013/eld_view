package com.the_tms.service;

import android.app.Activity;
import android.app.IntentService;
import android.content.Intent;
import android.os.Bundle;
import android.os.Message;
import android.os.Messenger;
import androidx.annotation.Nullable;
import android.util.Log;

import com.google.gson.Gson;
import com.the_tms.utils.SaveSharedPreference;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.utils.TMSConstant.BulkUploadAPI;

/**
 * Created by Bhargav on 7/10/2017.
 */

public class UploadService extends IntentService {
    /**
     * Creates an IntentService.  Invoked by your subclass's constructor.
     *
     * @param name Used to name the worker thread, important only for debugging.
     */

    Intent requestIntent;
    OkHttpClient client = new OkHttpClient();
    String req=null;
    //  public static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private RequestBody body1 = null;
    public static final String BulkUploadURL = BulkUploadAPI;
    private Gson gson = new Gson();
    private JSONObject json;
    private String respString="";
    private String msg;

    public UploadService() {
        super("bulk upload");
    }

    @Override
    protected void onHandleIntent(@Nullable Intent intent) {
        this.requestIntent = intent;
        req = requestIntent.getStringExtra("myrequest");
        System.out.println("bh77 inside service ");
        System.out.println("bh77 inside service request "+req);
        RequestBody body1 = new FormBody.Builder()
                .add("records", req).build();


        callBulkUploadApi(body1);
    }

    private void callBulkUploadApi(RequestBody reqToUploadbody) {

        Request request = new Request.Builder().url(BulkUploadURL + SaveSharedPreference.getToken(this)).post(reqToUploadbody).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {

                System.out.println("bh inside Upload service onFailure==");
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    // response fail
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
                        if (msg.equals("success")) {
                            System.out.println("bh7=response    msg==" + msg);
                            callBackTohandler(msg);
                        }else {
                            callBackTohandler(msg);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }


            }
        });


    }

    public void callBackTohandler(String resp){
        Bundle extras = requestIntent.getExtras();
        if (extras != null) {
            Messenger messenger = (Messenger) extras.get("MESSENGER");
            Message msg = Message.obtain();
            msg.arg1 = Activity.RESULT_OK;
            System.out.println("bh7 inside callback Handler"+resp);
            msg.obj = resp;
            try {
                messenger.send(msg);
            } catch (android.os.RemoteException e1) {
                Log.e(getClass().getName(), "Exception sending message-", e1);
            }
            System.gc();
        }

    }


}
