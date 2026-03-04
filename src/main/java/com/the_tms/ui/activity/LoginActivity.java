package com.the_tms.ui.activity;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.the_tms.models.LoginInfo;
import com.the_tms.ui.viewmodel.LoginViewModel;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;
import com.the_tms.utils.NetworkInfoClass;
import com.the_tms.utils.Utils;


import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import static com.the_tms.ui.activity.DriverStatusActivity.driverStatusActivityInstanceStatus;
import static com.the_tms.utils.TMSConstant.checkForLatestUpdateAPI;

/**
 * Created by Creative Mantra
 */

public class LoginActivity extends Activity implements View.OnClickListener
{
    private static final String TAG = LoginActivity.class.getSimpleName();
    private EditText mEdtCompanyName, mEdtDriverName, mEdtPassword;
    private LoginViewModel mViewModel;
    public static com.victor.loading.rotate.RotateLoading rotateLoading;
    int PERMISSION_ALL = 1;
    final  private int ASK_MULTIPLE_PERMISSION_REQUEST_CODE = 124;
    final  private int REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS = 124;
    String[] PERMISSIONS = {Manifest.permission.WRITE_EXTERNAL_STORAGE,  Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN};
    public static final int loginWithLEDflag=1;
    public static final int loginWithoutLEDflag=2;
    Version currentVersion;
    Version playStoreVersion;
    String newVersion = "";
    Context context;
    private boolean isInFront;
    public final static int PERM_REQUEST_CODE_DRAW_OVERLAYS = 1234;
    public NetworkInfoClass isNetworkAvailable;
    BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    LoginInfo loginInfo= new LoginInfo();
    CheckBox ch_box_rememberme;
    OkHttpClient client;
    ProgressDialog progressDialog;
    String resp = "", getNewVersion = "";
    //FirebaseCrashlytics crashlytics;
    private FirebaseAnalytics mFirebaseAnalytics;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        //crashlytics = FirebaseCrashlytics.getInstance();
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_login);
        context = this;
        client = new OkHttpClient();
//        if (!"0".equals(SaveSharedPreference.getTimeZoneFromSharedPref(LoginActivity.this)))
//        {
//            offlineDateTime = GetCurrentTimeStringFormatForDBDriverStatusActivity();
//        }


        if(driverStatusActivityInstanceStatus)
        {
            Intent intent = new Intent(this, DriverStatusActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            this.finish();
        }

        isNetworkAvailable = new NetworkInfoClass(this);

        //Stetho.initializeWithDefaults(this);

        mViewModel = new LoginViewModel(this);

        mEdtCompanyName = (EditText) findViewById(R.id.edtCompanyName);
        mEdtDriverName = (EditText) findViewById(R.id.edtDriverName);
        mEdtPassword = (EditText) findViewById(R.id.edtPassword);
        ch_box_rememberme=(CheckBox)findViewById(R.id.ch_rememberme);

        rotateLoading = (com.victor.loading.rotate.RotateLoading)findViewById(R.id.rotateLoading);

        mEdtCompanyName.setTag(mEdtDriverName);

        Utils.setImeiOption(mEdtCompanyName, true, this);

        mEdtDriverName.setTag(mEdtPassword);
        Utils.setImeiOption(mEdtDriverName, true, this);

        Utils.setImeiOption(mEdtPassword, false, this);

        findViewById(R.id.txtLogin).setOnClickListener(this);
        findViewById(R.id.txtLogin2).setOnClickListener(this);

        if(SaveSharedPreference.getLoginInfo(this)!=null)
        {
            loginInfo=SaveSharedPreference.getLoginInfo(this);
            System.out.println("checked ..else" +loginInfo.toString());
            mEdtCompanyName.setText(loginInfo.getCompanyName());
            mEdtDriverName.setText(loginInfo.getDriverName());
            mEdtPassword.setText(loginInfo.getPassword());
        }

        //ScreenOverlayPermission permission = new ScreenOverlayPermission();
        //permission.showDialog(this, "Please turn on screen overlay setting that will be asked on pressing OK");

        if (Build.VERSION.SDK_INT >= 23)
        {
            requestPermissions(new String[]
                            {
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE,  Manifest.permission.CAMERA,
                                    Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_NETWORK_STATE, Manifest.permission.BLUETOOTH,
                                    Manifest.permission.BLUETOOTH_ADMIN},
                    REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
        }

        try
        {
            currentVersion = new Version(getPackageManager().getPackageInfo(getPackageName(), 0).versionName);
        }
        catch (PackageManager.NameNotFoundException e)
        {
            e.printStackTrace();
        }

        if (isNetworkAvailable.isNetworkAvailable())
        {
            //GetVersionCode getVersionCode = new GetVersionCode();
            //getVersionCode.execute();
            CheckForLatestUpdate();
        }
        else
        {
            if (isInFront)
            {
                new MaterialDialog.Builder(LoginActivity.this)
                        .content("Please make sure you are connected to the internet before proceeding further")
                        .positiveText("Ok")
                        .onPositive(new MaterialDialog.SingleButtonCallback() {
                            @Override
                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                            {
                                dialog.dismiss();
                            }
                        })
                        .show();
            }
        }



        logUser();
     //   showDevicesTYpesPopUp();


    }





    @Override
    public void onClick(View view)
    {
        switch (view.getId())
        {
            case R.id.txtLogin:

                if (!mBluetoothAdapter.isEnabled())
                {
                    //enableBT(view);
                    if (isInFront)
                    {
                        new MaterialDialog.Builder(LoginActivity.this)
                                .content("You need to turn on your bluetooth so that you can connect an ELD on the next screen")
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback() {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                    {
                                        enableBT();
                                    }
                                })
                                .show();
                    }
                    //BluetoothDialogue dialogue = new BluetoothDialogue();
                    //dialogue.showDialog(this, "You need to turn on your bluetooth so that you can connect an ELD on the next screen");
                }
                else if (!isGPSEnabled(LoginActivity.this))
                {
                    displayPromptForEnablingGPS(LoginActivity.this);
                }
               /* else if(Build.VERSION.SDK_INT >= 23 && !SaveSharedPreference.getSettingsStatus(LoginActivity.this))
                {
                    new MaterialDialog.Builder(LoginActivity.this)
                            .content("You need to white list this app from battery optimisation settings, you will guided how to do that in the following screen, please follow the steps accordingly.")
                            .positiveText("OK")
                            .onPositive(new MaterialDialog.SingleButtonCallback() {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    Intent intent = new Intent(LoginActivity.this, ViewPagerActivity.class);
                                    startActivity(intent);
                                }
                            })
                            .show();
                }*/
                else if (isNetworkAvailable.isNetworkAvailable())
                {
                   // if(BaseActivityInstanceIsCreated ==false) {
                        storeLoginData();
                        mViewModel.onLoginClickEvent(Utils.getText(mEdtCompanyName), Utils.getText(mEdtDriverName), Utils.getText(mEdtPassword), loginWithLEDflag);
//                    }else{
//                        finish();
//                    }

                }
                else
                {
                    Toast.makeText(this, "Please check your network connection and try again", Toast.LENGTH_LONG).show();
                }
                //add validation

                break;

            case R.id.txtLogin2:
                //Login Without bluetooth
                if (!mBluetoothAdapter.isEnabled())
                {
                    //enableBT(view);
                    if (isInFront)
                    {
                        new MaterialDialog.Builder(LoginActivity.this)
                                .content("You need to turn on your bluetooth so that you can connect an ELD on the next screen")
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback() {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                    {
                                        enableBT();
                                    }
                                })
                                .show();
                    }


                    //BluetoothDialogue dialogue = new BluetoothDialogue();
                    //dialogue.showDialog(this, "You need to turn on your bluetooth so that you can connect an ELD on the next screen");
                }
                else if (!isGPSEnabled(LoginActivity.this))
                {
                    displayPromptForEnablingGPS(LoginActivity.this);
                }
                /*else if(Build.VERSION.SDK_INT >= 23 && !SaveSharedPreference.getSettingsStatus(LoginActivity.this))
                {
                    new MaterialDialog.Builder(LoginActivity.this)
                            .content("You need to white list this app from battery optimisation settings, you will guided how to do that in the following screen, please follow the steps accordingly.")
                            .positiveText("OK")
                            .onPositive(new MaterialDialog.SingleButtonCallback() {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    Intent intent = new Intent(LoginActivity.this, ViewPagerActivity.class);
                                    startActivity(intent);
                                }
                            })
                            .show();
                }*/
                else if (isNetworkAvailable.isNetworkAvailable())
                {
                   // if(BaseActivityInstanceIsCreated ==false)
                    //{
                        storeLoginData();
                        mViewModel.onLoginClickEvent(Utils.getText(mEdtCompanyName), Utils.getText(mEdtDriverName), Utils.getText(mEdtPassword), loginWithoutLEDflag);
//                    }else{
//                        this.finish();
//                    }

                }
                else
                {
                    Toast.makeText(this, "Please check your network connection and try again", Toast.LENGTH_LONG).show();
                }
                //add validation

                break;




        }
    }

    public void storeLoginData(){
        if(ch_box_rememberme.isChecked()){
            System.out.println("checked ..remember if");
            loginInfo.setCompanyName(mEdtCompanyName.getText().toString().trim());
            loginInfo.setDriverName(mEdtDriverName.getText().toString().trim());
            loginInfo.setPassword(mEdtPassword.getText().toString().trim());
            SaveSharedPreference.saveLoginInfo(this,loginInfo);
            System.out.println("checked ..if" +loginInfo.toString());
        }
    }

    public static boolean hasPermissions(Context context, String... permissions)
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && context != null && permissions != null)
        {
            for (String permission : permissions)
            {
                if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }
        return true;
    }

//    public void permissionToDrawOverlays()
//    {
//        if (android.os.Build.VERSION.SDK_INT >= 23) {   //Android M Or Over
//            if (!Settings.canDrawOverlays(this)) {
//                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
//                startActivityForResult(intent, PERM_REQUEST_CODE_DRAW_OVERLAYS);
//            }
//        }
//    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        if (requestCode == PERM_REQUEST_CODE_DRAW_OVERLAYS)
//        {
//            AskGorPermissionDialogue dialogue = new AskGorPermissionDialogue();
//            dialogue.showDialog(this,"Please allow all the permissions for the app to function properly ");
//
//            if (android.os.Build.VERSION.SDK_INT >= 23)
//            {   //Android M Or Over
//                if (!Settings.canDrawOverlays(this))
//                {
//                    // ADD UI FOR USER TO KNOW THAT UI for SYSTEM_ALERT_WINDOW permission was not granted earlier...
//
//                }
//            }
//        }
//    }

    public void enableBT()
    {
        BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (!mBluetoothAdapter.isEnabled())
        {
            Intent intentBtEnabled = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            // The REQUEST_ENABLE_BT constant passed to startActivityForResult() is a locally defined integer (which must be greater than 0), that the system passes back to you in your onActivityResult()
            // implementation as the requestCode parameter.
            int REQUEST_ENABLE_BT = 1;
            startActivityForResult(intentBtEnabled, REQUEST_ENABLE_BT);


        }
    }

//    public static boolean setBluetooth(boolean enable)
//    {
//        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
//        boolean isEnabled = bluetoothAdapter.isEnabled();
//        if (enable && !isEnabled)
//        {
//            return bluetoothAdapter.enable();
//        }
//        else if(!enable && isEnabled)
//        {
//            return bluetoothAdapter.disable();
//        }
//        // No need to change bluetooth state
//        return true;
//    }

//    public class BluetoothDialogue
//    {
//        public void showDialog(Activity activity, String msg)
//        {
//            final Dialog dialog = new Dialog(activity);
//            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//            dialog.setCancelable(false);
//            dialog.setContentView(R.layout.dialogue_design);
//
//            TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
//            text.setText(msg);
//
//            Button dialogButton = (Button) dialog.findViewById(R.id.btn_dialog);
//            dialogButton.setOnClickListener(new View.OnClickListener()
//            {
//                @Override
//                public void onClick(View v)
//                {
//                    /*Intent intentOpenBluetoothSettings = new Intent();
//                    intentOpenBluetoothSettings.setAction(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
//                    startActivity(intentOpenBluetoothSettings);*/
//                    enableBT();
//                    dialog.dismiss();
//                }
//            });
//            dialog.show();
//        }
//    }

//    public class ScreenOverlayPermission
//    {
//        public void showDialog(Activity activity, String msg)
//        {
//            final Dialog dialog = new Dialog(activity);
//            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//            dialog.setCancelable(false);
//            dialog.setContentView(R.layout.dialogue_design);
//
//            TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
//            text.setText(msg);
//
//            Button dialogButton = (Button) dialog.findViewById(R.id.btn_dialog);
//            dialogButton.setOnClickListener(new View.OnClickListener()
//            {
//                @Override
//                public void onClick(View v)
//                {
//                    /*Intent intentOpenBluetoothSettings = new Intent();
//                    intentOpenBluetoothSettings.setAction(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
//                    startActivity(intentOpenBluetoothSettings);*/
//                    permissionToDrawOverlays();
//                    dialog.dismiss();
//                }
//            });
//            dialog.show();
//        }
//    }

    public class AskGorPermissionDialogue
    {
        public void showDialog(final Activity activity, String msg)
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
                    if(!hasPermissions(activity, PERMISSIONS))
                    {
                        //Toast.makeText(activity, "Please grant all the permissions", Toast.LENGTH_LONG).show();
                        ActivityCompat.requestPermissions(activity, PERMISSIONS, PERMISSION_ALL);
                    }
                    dialog.dismiss();
                }
            });
            dialog.show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS:
            {
                Map<String, Integer> perms = new HashMap<String, Integer>();
                // Initial
                perms.put(Manifest.permission.ACCESS_FINE_LOCATION, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.CAMERA, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.WRITE_EXTERNAL_STORAGE, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.READ_EXTERNAL_STORAGE, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.BLUETOOTH, PackageManager.PERMISSION_GRANTED);
                perms.put(Manifest.permission.BLUETOOTH_ADMIN, PackageManager.PERMISSION_GRANTED);
                // Fill with results
                for (int i = 0; i < permissions.length; i++)
                    perms.put(permissions[i], grantResults[i]);
                // Check for ACCESS_FINE_LOCATION
                if (perms.get(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        && perms.get(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        && perms.get(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
                        && perms.get(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
                        && perms.get(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
                {
                    // All Permissions Granted
                    //insertDummyContact();
                } else {
                    // Permission Denied
                    //Toast.makeText(this, "Some Permission is Denied", Toast.LENGTH_SHORT).show();
                }
            }
            break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    public boolean isGPSEnabled (Context mContext)
    {
        LocationManager locationManager = (LocationManager)
                mContext.getSystemService(Context.LOCATION_SERVICE);
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    public static void displayPromptForEnablingGPS(final Activity activity)
    {
        final AlertDialog.Builder builder =  new AlertDialog.Builder(activity);
        final String action = Settings.ACTION_LOCATION_SOURCE_SETTINGS;
        final String message = "Do you want open GPS setting?";

        builder.setMessage(message)
                .setPositiveButton("OK",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int id) {
                                activity.startActivity(new Intent(action));
                                d.dismiss();
                            }
                        })
                .setNegativeButton("Cancel",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int id) {
                                d.cancel();
                            }
                        });
        builder.create().show();
    }

    private void logUser() {
        // TODO: Use the current user's information
        // You can call any combination of these three methods
        //crashlytics.setUserIdentifier("amlan123");
        //crashlytics.setUserEmail("amlan.mohapatra444@gmail.com");
        //crashlytics.setUserName("User");
        //crashlytics.setUserId("amlan123");
        if(SaveSharedPreference.getLoginInfo(this)!=null)
        {
            loginInfo=SaveSharedPreference.getLoginInfo(this);
            assert loginInfo != null;
            String driverName = loginInfo.getDriverName();
            mFirebaseAnalytics.setUserId(driverName);
        }
        //mFirebaseAnalytics.setUserId("amlan123");
    }

    public void exitApp()
    {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        int pid = android.os.Process.myPid();
        android.os.Process.killProcess(pid);
        finish();
    }

    public void CheckForLatestUpdate()
    {
        resp = "";
        getNewVersion = "";
        this.runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                progressDialog = new ProgressDialog(context);
                progressDialog.setCancelable(false);
                progressDialog.setMessage("Initializing please wait...");
                progressDialog.show();
            }
        });

        try
        {
            Request request = new Request.Builder().url(checkForLatestUpdateAPI).build();
            client.newCall(request).enqueue(new Callback()
            {
                @Override
                public void onFailure(Call call, IOException e)
                {
                    LoginActivity.this.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            if (isInFront)
                            {
                                if (progressDialog.isShowing())
                                {
                                    progressDialog.dismiss();
                                }
                                Toast.makeText(context, "Please check your internet connection and try again", Toast.LENGTH_LONG).show();
                            }
                        }
                    });

                }

                @Override
                public void onResponse(Call call, Response response) throws IOException
                {
                    resp = response.body().string();
                    LoginActivity.this.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            if (progressDialog.isShowing())
                            {
                                progressDialog.dismiss();
                            }

                            JSONObject jsonObject = null;
                            if (!"".equals(resp))
                            {
                                try
                                {
                                    jsonObject = new JSONObject(resp);
                                    getNewVersion = jsonObject.getString("android");

                                    if (!"".equals(getNewVersion))
                                    {
                                        playStoreVersion = new Version(getNewVersion);
                                        if (currentVersion.compareTo(playStoreVersion) == -1)
                                        {
                                            if (isInFront)
                                            {
                                                AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this, R.style.AppCompatAlertDialogStyle);
                                                builder.setTitle("The Tms");
                                                builder.setMessage("Please update your app to the latest version");
                                                builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
                                                {
                                                    @Override
                                                    public void onClick(DialogInterface dialog, int which)
                                                    {
                                                        dialog.dismiss();
                                                        Intent i = new Intent(Intent.ACTION_VIEW);
                                                        i.setData(Uri.parse("https://play.google.com/store/apps/details?id="+LoginActivity.this.getPackageName()));
                                                        startActivity(i);
                                                    }
                                                });

                                                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener()
                                                {
                                                    @Override
                                                    public void onClick(DialogInterface dialog, int which)
                                                    {
                                                        dialog.dismiss();
                                                    }
                                                });
                                                builder.show();
                                            }

                                        }
                                    }
                                }
                                catch (JSONException e)
                                {
                                    e.printStackTrace();
                                }
                            }
                            else
                            {
                                if (isInFront)
                                {
                                    new MaterialDialog.Builder(LoginActivity.this)
                                            .content("Oops something went please try again")
                                            .positiveText("OK")
                                            .show();
                                }
                            }
                        }
                    });
                }
            });
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }



//    private class GetVersionCode extends AsyncTask<Void, String, String>
//    {
//        @Override
//        protected String doInBackground(Void... voids)
//        {
//            try
//            {
//                newVersion = Jsoup.connect("https://play.google.com/store/apps/details?id=" + LoginActivity.this.getPackageName() + "&hl=en")
//                        .timeout(30000)
//                        .userAgent("Mozilla/5.0 (Windows; U; WindowsNT 5.1; en-US; rv1.8.1.6) Gecko/20070725 Firefox/2.0.0.6")
//                        .referrer("http://www.google.com")
//                        .get()
//                        .select("div.W4P4ne div.JHTxhe div.xyOfqd div.hAyfc div span.htlgb")
//                        .get(2)
//                        .ownText();
//                return newVersion;
//            }
//            catch (Exception e)
//            {
//                return newVersion;
//            }
//        }
//
//        @Override
//        protected void onPostExecute(String onlineVersion)
//        {
//            super.onPostExecute(onlineVersion);
//            if (!"".equals(newVersion))
//            {
//                playStoreVersion = new Version(onlineVersion);
//                if (currentVersion.compareTo(playStoreVersion) == -1)
//                {
//                    if (isInFront)
//                    {
//                        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this, R.style.AppCompatAlertDialogStyle);
//                        builder.setTitle("The Tms");
//                        builder.setMessage("Please update your app to the latest version");
//                        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
//                        {
//                            @Override
//                            public void onClick(DialogInterface dialog, int which)
//                            {
//                                dialog.dismiss();
//                                Intent i = new Intent(Intent.ACTION_VIEW);
//                                i.setData(Uri.parse("https://play.google.com/store/apps/details?id="+LoginActivity.this.getPackageName()));
//                                startActivity(i);
//                            }
//                        });
//
//                        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener()
//                        {
//                            @Override
//                            public void onClick(DialogInterface dialog, int which)
//                            {
//                                dialog.dismiss();
//                            }
//                        });
//                        builder.show();
//                    }
//                }
//                Log.d("update", "Current version " + currentVersion + "playstore version " + onlineVersion);
//            }
//        }
//    }

    public class Version implements Comparable<Version>
    {
        private String version;

        public final String get()
        {
            return this.version;
        }

        public Version(String version)
        {
            if(version == null)
                throw new IllegalArgumentException("Version can not be null");
            if(!version.matches("[0-9]+(\\.[0-9]+)*"))
                throw new IllegalArgumentException("Invalid version format");
            this.version = version;
        }

        @Override public int compareTo(Version that)
        {
            if(that == null)
                return 1;
            String[] thisParts = this.get().split("\\.");
            String[] thatParts = that.get().split("\\.");
            int length = Math.max(thisParts.length, thatParts.length);
            for(int i = 0; i < length; i++)
            {
                int thisPart = i < thisParts.length ?
                        Integer.parseInt(thisParts[i]) : 0;
                int thatPart = i < thatParts.length ?
                        Integer.parseInt(thatParts[i]) : 0;
                if(thisPart < thatPart)
                    return -1;
                if(thisPart > thatPart)
                    return 1;
            }
            return 0;
        }

        @Override public boolean equals(Object that)
        {
            if(this == that)
                return true;
            if(that == null)
                return false;
            if(this.getClass() != that.getClass())
                return false;
            return this.compareTo((Version) that) == 0;
        }

    }

    @Override
    public void onResume()
    {
        super.onResume();
        isInFront = true;
    }

    @Override
    public void onPause()
    {
        super.onPause();
        isInFront = false;
    }
}
