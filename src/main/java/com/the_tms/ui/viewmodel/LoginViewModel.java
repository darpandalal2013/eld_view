package com.the_tms.ui.viewmodel;

import android.app.ProgressDialog;
import android.content.Intent;

import androidx.annotation.NonNull;

import android.widget.Toast;

import com.afollestad.materialdialogs.MaterialDialog;
import com.the_tms.ui.activity.BluetoothDeviceListActivity;
import com.the_tms.ui.activity.DriverDetailsActivity;
import com.the_tms.ui.activity.DriverStatusActivity;
import com.the_tms.ui.activity.LoginActivity;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.BuildConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.utils.TMSConstant.LoginAPI;

/**
 * Created by Creative Mantra
 */

public class LoginViewModel extends BaseActivity
{
    private static final String TAG = LoginViewModel.class.getSimpleName();
    public LoginActivity mActivity;
    private String token, header;
    String result = "";
    String msg = "";
    String resp = "";
    public String companyAddress = "", company_id = "", driver_id = "";
    OkHttpClient client = new OkHttpClient();
    public String driverIDfromServer="";
    Response responseGlobal;
    ProgressDialog progressDialog;

    public LoginViewModel(LoginActivity activity)
    {
        mActivity = activity;
    }


    public void onLoginClickEvent(String companyName, String driverName, String password , int loginFlag)
    {

        if(BuildConfig.DEBUG)
        {
            System.out.println("bhargav inside BuildConfig.DEBUG"+BuildConfig.DEBUG);

//            companyName="12345";
//            driverName="mrrediehs@gmail.com";
//            password="123456";


//            companyName="7896";
//            driverName="Rahul";
//            password="123456";

//
//            companyName="7896";
//            driverName="bhargav";
//            password="123456";

            /*companyName="869927";
            driverName="darpandalal";
            password="darpan1985";*/
//
//            companyName="iphonemc";
//            driverName="soumya";
//            password="123456";
//
//            companyName="7896";
//            driverName="bhargav";
//            password="123456";
        }
        //OkHttp handler = new OkHttp(companyName, driverName, password);
        this.loginFlag=loginFlag;
//        try
//        {
//            result = handler.execute(LoginAPI).get();
//        }
//        catch (Exception e)
//        {
//            e.printStackTrace();
//        }

        if (!"".equals(companyName.trim()) && !"".equals(password.trim()) && !"".equals(driverName))
        {
            NewLoginApiCall(companyName,password, driverName );
        }
        else
        {
            Toast.makeText(mActivity, "Please fill in all the details", Toast.LENGTH_SHORT).show();
        }




        //mActivity.startActivity(new Intent(mActivity, BluetoothDeviceListActivity.class));
        //mActivity.finish();


    }

    @Override
    public String getActionTitle() {
        return null;
    }

    @Override
    public boolean isDisplayHomeAsUpEnabled() {
        return false;
    }

    @Override
    public boolean hasDrawer() {
        return false;
    }

    public void NewLoginApiCall(final String companyName, String pass, final String userName)
    {

        mActivity.runOnUiThread(new Runnable() {
            @Override
            public void run()
            {
                //rotateLoading.start();
                progressDialog = new ProgressDialog(mActivity);
                progressDialog.setCancelable(false);
                progressDialog.setMessage("Logging you in please wait...");
                progressDialog.show();
            }
        });

        RequestBody body = new FormBody.Builder()
                .add("username", userName)
                .add("password", pass)
                .add("company", companyName)
                .build();
        Request request = new Request.Builder().url(LoginAPI).post(body).build();
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        client.newCall(request).enqueue(new Callback()
        {
            @Override
            public void onFailure(Call call, IOException e)
            {
                System.out.println("Login fail --> "+e);
                mActivity.runOnUiThread(new Runnable() {
                    @Override
                    public void run()
                    {
                        if (progressDialog.isShowing())
                        {
                            progressDialog.dismiss();
                        }
                        Toast.makeText(mActivity, "Please check your internet connection and try again", Toast.LENGTH_LONG).show();
                        //rotateLoading.stop();
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException
            {

                mActivity.runOnUiThread(new Runnable()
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
                    resp = response.body().string();
                    JSONObject json = null;
                    if (!"".equals(resp))
                    {
                        try
                        {
                            json = new JSONObject(resp);
                            msg = json.getString("message");
                            if (msg.equals("Invalid Login"))
                            {
                                mActivity.runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        new MaterialDialog.Builder(mActivity)
                                                .content("Invalid Login Credentials, Please try again")
                                                .positiveText("OK")
                                                .show();
                                    }
                                });
                            }
                            else
                            {
                                mActivity.runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        new MaterialDialog.Builder(mActivity)
                                                .content(msg)
                                                .positiveText("OK")
                                                .show();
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
                        mActivity.runOnUiThread(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                if (progressDialog.isShowing())
                                {
                                    progressDialog.dismiss();
                                }
                                new MaterialDialog.Builder(mActivity)
                                        .content("Couldn't connect to the server, please make sure you are connected to the internet")
                                        .positiveText("OK")
                                        .show();
                            }
                        });

                    }
                }
                else
                {
                    resp = response.body().string();
                    JSONObject json = null;
                    if (!"".equals(resp))
                    {
                        try
                        {
                            json = new JSONObject(resp);
                            msg = json.getString("message");

                            //System.out.println("msg ---> "+msg);
                            if (msg.equals("success"))
                            {
                                token = json.getString("token");
                                System.out.println("token --------------> "+token);
                                System.out.println("msg --------------> "+msg);

                                SaveSharedPreference.saveToken(mActivity, token);
                                companyAddress = json.getString("company_address");
                                company_id = json.getString("company_id");
                                driver_id = json.getString("driver_id");
                                SaveSharedPreference.SaveDriverLoginId(mActivity, userName);
                                driverIDfromServer=json.getString("driver_id");
                                System.out.println("my driver id from server="+driverIDfromServer);
                                SaveSharedPreference.SaveDriverIDfromServer(mActivity,driverIDfromServer);
                                SaveSharedPreference.SavecurretMileFixedVariable(mActivity,0);
                                SaveSharedPreference.UploadLogsTimerClassIntilizationStatus(mActivity, false);
                                SaveSharedPreference.ViewStarted(mActivity, false);
                                checkConditionAndIntent();
                            }
                            else if (msg.equals("Invalid Login"))
                            {
                                mActivity.runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        new MaterialDialog.Builder(mActivity)
                                                .content("Invalid Login Credentials, Please try again")
                                                .positiveText("OK")
                                                .show();
                                    }
                                });

                            }
                            else
                            {
                                mActivity.runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        new MaterialDialog.Builder(mActivity)
                                                .content(msg)
                                                .positiveText("OK")
                                                .show();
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
                        mActivity.runOnUiThread(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                new MaterialDialog.Builder(mActivity)
                                        .content("Couldn't connect to the server, please make sure you are connected to the internet")
                                        .positiveText("OK")
                                        .show();
                            }
                        });

                    }
                    SaveSharedPreference.CompanyAddressFromLoginPage(mActivity, companyAddress);
                }
            }
        });

    }




    public void checkConditionAndIntent()
    {
        if(loginFlag==1)
        {
            mActivity.runOnUiThread(new Runnable()
            {
                public void run()
                {
                    BaseActivity activity = new BaseActivity()
                    {
                        @Override
                        public String getActionTitle() {
                            return null;
                        }

                        @Override
                        public boolean isDisplayHomeAsUpEnabled() {
                            return false;
                        }

                        @Override
                        public boolean hasDrawer() {
                            return false;
                        }
                    };


                    activity.disconnectOnClick(mActivity);
                    DriverStatusActivity.FIRST_TIME_LATLONG_FLAG=true;
                    mActivity.startActivity(new Intent(mActivity, BluetoothDeviceListActivity.class));
                    mActivity.finish();
                }
            });

        }
        else
        {
            DriverStatusActivity.FIRST_TIME_LATLONG_FLAG=true;
            SaveSharedPreference.UploadLogsTimerClassIntilizationStatus(mActivity, false);
            mActivity.startActivity(new Intent(mActivity, DriverDetailsActivity.class));
            mActivity.finish();
        }
    }


}
