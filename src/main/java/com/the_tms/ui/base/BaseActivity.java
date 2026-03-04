package com.the_tms.ui.base;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationManager;
import android.media.MediaPlayer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.os.PowerManager;
import android.provider.Settings;
import androidx.annotation.NonNull;
import com.google.android.material.appbar.AppBarLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.iosix.eldblelib.EldBleConnectionStateChangeCallback;
import com.iosix.eldblelib.EldBleDataCallback;
import com.iosix.eldblelib.EldBleError;
import com.iosix.eldblelib.EldBleScanCallback;
import com.iosix.eldblelib.EldBroadcast;
import com.iosix.eldblelib.EldBroadcastTypes;
import com.iosix.eldblelib.EldBufferRecord;
import com.iosix.eldblelib.EldCachedDataRecord;
import com.iosix.eldblelib.EldCachedEngineoffRecord;
import com.iosix.eldblelib.EldCachedEngineonRecord;
import com.iosix.eldblelib.EldCachedPeriodicRecord;
import com.iosix.eldblelib.EldCachedPoweronRecord;
import com.iosix.eldblelib.EldDataRecord;
import com.iosix.eldblelib.EldEngineStates;
import com.iosix.eldblelib.EldFirmwareUpdateCallback;
import com.iosix.eldblelib.EldLatestRecords;
import com.iosix.eldblelib.EldManager;
import com.iosix.eldblelib.EldScanObject;
import com.the_tms.ui.activity.EnableAutoDateAndTimePromptActivity;
import com.the_tms.ui.custom.CustomEditText;
import com.tms.R;
import com.kyanogen.signatureview.SignatureView;
import com.the_tms.models.BulkUploadRequestModel.Record;
import com.the_tms.models.CSVdbModel.CSVEngineActivityDbmodel;
import com.the_tms.models.CSVdbModel.CSVFormAndMannerDBmodel;
import com.the_tms.models.CSVdbModel.CSVLoginLogoutDBmodel;
import com.the_tms.models.CSVdbModel.CSVdbModel;
import com.the_tms.models.DummyDataUploadModel;
import com.the_tms.models.LocationInfoModel;
import com.the_tms.models.RecordTableModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDataModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDbModel;
import com.the_tms.models.iosixModels.DeviceDataModel;
import com.the_tms.service.OneMinForeGroundService;
import com.the_tms.ui.activity.BluetoothDeviceListActivity;
import com.the_tms.ui.activity.BluetoothDeviceListActivityPopup;
import com.the_tms.ui.activity.CheckForEditedStatusByAdminActivity;
import com.the_tms.ui.activity.CheckForUnidentifiedLogsByAdmin;
import com.the_tms.ui.activity.CurrentStatusActivityGreen;
import com.the_tms.ui.activity.CustomApplication;
import com.the_tms.ui.activity.DriverDetailsActivity;
import com.the_tms.ui.activity.DriverStatusActivity;
import com.the_tms.ui.activity.EnableGPSPrompt;
import com.the_tms.ui.activity.LoginActivity;
import com.the_tms.ui.activity.ViewActiveTripsActivity;
import com.the_tms.ui.viewmodel.DriverStatusModel;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.TMSConstant;
import com.the_tms.utils.XMLParser;

import com.the_tms.ui.viewmodel.BaseViewModel;
import com.the_tms.utils.DBHelper;
import com.the_tms.utils.NetworkInfoClass;
import com.the_tms.utils.SaveSharedPreference;
import com.the_tms.utils.Utils;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParserException;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

import static com.the_tms.ui.activity.BluetoothDeviceListActivity.VinNumberTv;
import static com.the_tms.ui.activity.BluetoothDeviceListActivity.bluetoothConnected;
import static com.the_tms.ui.activity.BluetoothDeviceListActivity.info;
import static com.the_tms.ui.activity.BluetoothDeviceListActivity.mNewDevicesArrayAdapter;
import static com.the_tms.ui.activity.BluetoothDeviceListActivity.storedBluetoothAddress;
import static com.the_tms.ui.activity.BluetoothDeviceListActivityPopup.mNewDevicesArrayAdapter1;
import static com.the_tms.ui.activity.CustomApplication.numberOfSatellite;
import static com.the_tms.ui.activity.CustomApplication.offlineDateTime;
import static com.the_tms.ui.activity.CustomApplication.selectedDeviceType;
import static com.the_tms.ui.activity.CustomApplication.showVinDiloueFlag;
import static com.the_tms.ui.activity.DriverStatusActivity.EnginePowerUp;
import static com.the_tms.ui.activity.DriverStatusActivity.LogoutCounter;
import static com.the_tms.ui.activity.DriverStatusActivity.RPMfromELD;
import static com.the_tms.ui.activity.DriverStatusActivity.SPN;
import static com.the_tms.ui.activity.DriverStatusActivity.city;
import static com.the_tms.ui.activity.DriverStatusActivity.currentmiles;
import static com.the_tms.ui.activity.DriverStatusActivity.driverStatusActivityInstanceStatus;
import static com.the_tms.ui.activity.DriverStatusActivity.driverStatusActivityRunningStatus;
import static com.the_tms.ui.activity.DriverStatusActivity.driver_status_changed;
import static com.the_tms.ui.activity.DriverStatusActivity.dummyList;
import static com.the_tms.ui.activity.DriverStatusActivity.endEngineHours;
import static com.the_tms.ui.activity.DriverStatusActivity.endTripValueInFloat;
import static com.the_tms.ui.activity.DriverStatusActivity.end_trip;
import static com.the_tms.ui.activity.DriverStatusActivity.engine_speed;
import static com.the_tms.ui.activity.DriverStatusActivity.firstTimeOdoAssignCounter;
import static com.the_tms.ui.activity.DriverStatusActivity.fuel_type;
import static com.the_tms.ui.activity.DriverStatusActivity.getCurrentStatus;
import static com.the_tms.ui.activity.DriverStatusActivity.getEngine_speed;
import static com.the_tms.ui.activity.DriverStatusActivity.getOdoMeterReading;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_distance_travelled;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_engine_hrs;
import static com.the_tms.ui.activity.DriverStatusActivity.hoursOfDriving;
import static com.the_tms.ui.activity.DriverStatusActivity.hoursOfNotDriving;
import static com.the_tms.ui.activity.DriverStatusActivity.miles_today;
import static com.the_tms.ui.activity.DriverStatusActivity.odometerFinalReading;
import static com.the_tms.ui.activity.DriverStatusActivity.offDutyStatusSelectedCounterForUpload;
import static com.the_tms.ui.activity.DriverStatusActivity.pDialog;
import static com.the_tms.ui.activity.DriverStatusActivity.previousMiles;
import static com.the_tms.ui.activity.DriverStatusActivity.startEngineHours;
import static com.the_tms.ui.activity.DriverStatusActivity.start_trip;
import static com.the_tms.ui.activity.DriverStatusActivity.state;
import static com.the_tms.ui.activity.DriverStatusActivity.total_distance_travelled;
import static com.the_tms.ui.activity.DriverStatusActivity.total_engine_hrs;
import static com.the_tms.ui.activity.DriverStatusActivity.trailer_unit_no;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_id;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_miles;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_status_changed;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_status_value;
import static com.the_tms.ui.activity.DriverStatusActivity.vin;
import static com.the_tms.ui.activity.LoginActivity.rotateLoading;
import static com.the_tms.utils.TMSConstant.AddNewTrailerAPI;
import static com.the_tms.utils.TMSConstant.CheckForEditedStatusFromAdminSideAPI;
import static com.the_tms.utils.TMSConstant.CheckLicenseAPI;
import static com.the_tms.utils.TMSConstant.DataBaseAndSharedPrefBackupApi;
import static com.the_tms.utils.TMSConstant.REQUEST_BT_ENABLE;
import static com.the_tms.utils.TMSConstant.UploadFormAndMannerAPI;
import static com.the_tms.utils.TMSConstant.UploadLogsAPI;


/**
 * Created by Creative Mantra
 */
public abstract class BaseActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener

{
    private static final String TAG = BaseActivity.class.getSimpleName();
    public static int number_of_indentified_record;
    public static AppBarLayout mAppBarLayout;
    public static RelativeLayout mRlContainer;
    public static LinearLayout lowerBanner;
    public static DrawerLayout mDrawerLayout;
    public static CoordinatorLayout mRootLayout;
    private ImageView mImgDrawerUserImage;
    private TextView mTxtDrawerUserName;
    public static TextView bannerButton;
    public ProgressBar mProgress;
    public ProgressBar mPbLoader;
    public BaseViewModel mViewModel;
    public static View mToolBarView;
    public ImageView mImgLogoToolBar;
    public static LocationInfoModel locationInfoModel = new LocationInfoModel();

    private static final int REQUEST_CONNECT_DEVICE_INSECURE = 1;
    private static final UUID sppUUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final byte RS232_FLAG = (byte) 0xC0;
    private static final byte RS232_ESCAPE = (byte) 0xDB;
    private static final byte RS232_ESCAPE_FLAG = (byte) 0xDC;
    private static final byte RS232_ESCAPE_ESCAPE = (byte) 0xDD;
    private static final String DEGREE = " \u00b0F";
    private static final int ACK = 0;
    private static final int FA_J1939 = 1;
    private static final int FD_J1939 = 2;
    private static final int FA_J1708 = 3;
    private static final int FD_J1708 = 4;
    private static final int TX_J1939 = 5;
    private static final int RX_J1939 = 6;
    private static final int TX_J1708 = 8;
    private static final int RX_J1708 = 9;
    private static final int STATS = 23;

    private static final int VNA_MSG_REC_BATCH = 81;
    private static final int VNA_MSG_REC_TOTAL = 80;
    private static final int VNA_MSG_REC_DISCARD = 82;
    private static final long VNA_MSG_REQ = 255;
    private static final long VNA_MSG_LOGIN = 85;
    private static final long VNA_MSG_LOGOUT = 86;
    public static String INACTIVE_TROUBLE_CODE = "Inactivetroublecode";
    public static String ACTIVE_TROUBLE_CODE = "activetroublecode";
    private static final double KM_TO_MI = 0.621371;
    private static final double L_TO_GAL = 0.264172;
    private static final double KPA_TO_PSI = 0.145037738;
    private static final double KW_TO_HP = 1.34102209;
    private static final Integer MAX_16 = 0xffff;
    private static final Integer MAX_32 = 0xffffffff;
    private static final Integer MAX_8 = 0xff;
    public static final int ERR_32 = 0xFB000000;
    public static final int ERR_8 = 0xFB;
    public static final int ERR_16 = 0xFB00;
    private boolean connected;
    public static BluetoothSocket bluetoothSocket;
    private byte[] m_buffer;
    private int m_count;
    private boolean isInvalid;
    private boolean isStuffed;
    private int m_size;
    private HashMap<String, String> newData;
    private HashMap<String, Integer> monitorFields;
    private boolean using_metric = false;
    private static final double MI_TO_KM = 1.60934;
    private static final double PSI_TO_KPA = 6.89475729;
    private static final String CELSIUS = "C";
    private static final String FAHRENHEIT = "F";
    private static final double GAL_TO_L = 3.78541;
    byte[] buffer = new byte[1024];
    int buf_len = 0;
    public static MenuItem connect_button = null;
    public static MenuItem gps_indicator = null;
    public static boolean btConnected = false;
    int ack_count = 0;
    static String oldOdomoterval = "0";
    static float oldCurrentMiles = 0;
    String result = null;
    public static Context context;
    public int position = -1;
    boolean ioxConnectionStatus;
    public double trip = 0.0, newTripValue = 0.0, startVehilcleDistance = 0.0;
    public Gson gson = new Gson();
    OkHttpClient client = new OkHttpClient();
    String token, header, license_no;
    DBLogs dbLogs;
    int personID = 0;
    private DBHelper dbHelper;
    public NetworkInfoClass isNetworkAvailable;
    public static String hosErrorId = "";
    public static String exemptionSelected = "0";
    public static String driverTimeZone = "";
    public static double speed = 0 ,finalSpeed=0;
    boolean gotVinNumber = false;
    int vinCounter = 0;


    private Handler locationChecker;
    private Runnable locationCheckTask;
    private boolean locationFetched;
    //public static String purpose = "";
    //public static String purpose = "";
    boolean uploadLogsSuccessStatus = false;
    public static ProgressDialog bleProgressDialogue;
    private String enteredVinNumber[];

    public boolean askVinAlertFlag = false;
    public AskManuallyEnterVindiogueTimer vinalerttimer = null;
    //  public BluetoothStatusCheckTimer bleTimer = null;
    // public static boolean bluetoothDisconnectedFlag=false;
    private float curretMileFixedVar;
    PowerManager.WakeLock wakeLock;
    private Menu menu;
    public static String calledFrom = "fromList";
    public static boolean Logoutflag = false;
    public static String versionName = "";

    DecimalFormat formatter = new DecimalFormat("00.00");
    String dateSelected;

    public static String hoursOfDrivenTime = "0";
    public static String hoursOfNotDrivenTime = "0";
    public static String weeklyDrivenHours = "0";
    String [] driverId, startTime, endTime, prevStatus, newStatus;
    String manufacturer = "";
    String model = "";
    int version = 0;
    String versionRelease = "";
    public static int dateCounter = 0;
    public Intent startIntent;
    public static boolean BaseActivityInstanceIsCreated = false;
    public static String bluetoothConnectedStatus = "0", enginePowerStatus = "0";
    public static int loginFlag;
    public static EldManager mEldManager;
    public static String BLEaddress="";
    public static final double miConst= 0.621371;
    double OdoInkm=0.0;
    public static double OdoInkmTmp=0.0;
    public String vinum="";
    public Snackbar snackbar;
    private CoordinatorLayout coordinatorLayout;
    public static final long APP_EXIT_TIMEOUT = 14400000; //300000 5 min = 5 * 60 * 1000 ms
    public boolean flagForUnidetifiedRecord=false;
    int onetimelogCounter=0;
    public String tmp;
    //ProgressDialog dialog;
    String resp = "";
    MediaPlayer mp;
    String msg = "", selected_trailer="", unit_no = "";
    public static String cityName = "", stateName = "";
    TextView location_textview;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //System.out.println("oncreate called ");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base);
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id.main_content);


        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MyWakelockTag");
        wakeLock.acquire();
        mEldManager = EldManager.GetEldManager(this,"123456789A");
        startIntent = new Intent(this, OneMinForeGroundService.class);
        mp = MediaPlayer.create(BaseActivity.this, R.raw.sound_final);
//        if (!OneMinForeGroundService.IS_SERVICE_RUNNING) {
//            startIntent.setAction(TMSConstant.ACTION.STARTFOREGROUND_ACTION);
//            startService(startIntent);
//            OneMinForeGroundService.IS_SERVICE_RUNNING = true;
//        }


        context = this;
        BaseActivityInstanceIsCreated = true;
        dbLogs = new DBLogs(BaseActivity.this);
        offlineDateTime = GetCurrentTimeStringFormatForDBDriverStatusActivity();
        manufacturer = Build.MANUFACTURER;
        model = Build.MODEL;
        version = Build.VERSION.SDK_INT;
        versionRelease = Build.VERSION.RELEASE;

        Log.e("MyActivity", "manufacturer " + manufacturer
                + " \n model " + model
                + " \n version " + version
                + " \n versionRelease " + versionRelease
        );

        try {
            versionName = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            //System.out.println("versionName --> " + versionName);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }


        IntentFilter filter1 = new IntentFilter();
        filter1.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        filter1.addAction(BluetoothDevice.ACTION_ACL_DISCONNECT_REQUESTED);
        filter1.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        this.registerReceiver(mReceiver1, filter1);

        //statusActivity = new DriverStatusActivity();
        initView();
        dbHelper = new DBHelper(this);
        //  dbUploadHelper=new DBUploadHelper(this);
        isNetworkAvailable = new NetworkInfoClass(this);
        mEldManager = EldManager.GetEldManager(this,"123456789A");
        // locationChecker = new Handler();
//        locationCheckTask = new Runnable()
//        {
//            @Override
//            public void run() {
//                SmartLocation.with(context).location().stop();
//                if (!locationFetched) {
//                    latitude = 0.0;
//                    longitude = 0.0;
//                    Toast.makeText(context, "We couldn't retrieve your current location. Please try again or reset location services.", Toast.LENGTH_SHORT).show();
//                    // if(CustomApplication.checkInternetFlag==true) {
//                    UploadLogs uploadLogs = new UploadLogs(context, "logs");
//                    try {
//                        result = uploadLogs.execute("http://52.201.78.219/api/trip-log?token=" + SaveSharedPreference.getToken(context)).get();
//                    } catch (ExecutionException e) {
//                        e.printStackTrace();
//                    } catch (InterruptedException e) {
//                        e.printStackTrace();
//                    }
//
//                }
//            }
//        };



    }

    public void CallIOSIXconnection() {


        ScanForEld();
//        EldBleError err=mEldManager.ScanForElds(bleScanCallbackList);
//        if(err.equals("java.lang.IllegalArgumentException")){
//            Log.e("TAG","Scan already started");
//        }

        // mEldManager.ConnectToELd(bleDataCallback);

    }
    public EldBleConnectionStateChangeCallback bleConnectionStateChangeCallback = new EldBleConnectionStateChangeCallback() {
        @Override
        public void onConnectionStateChange(final int newState) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    //Log.e("state","new state=="+newState);
                    Log.e("state","new state=="+newState);
                    if(newState==0){
                        //
                        //ScanForEld();
                        Toast.makeText(context,"Please click on refresh at top right corner",Toast.LENGTH_LONG).show();
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();

                        // mNewDevicesArrayAdapter.clear();
                        if(mEldManager!=null ) {
                            mEldManager.DisconnectEld();
                        }
                        ScanForEld();
                    }

                    //  mDataView.append("New State of connection"+ Integer.toString(newState,10)+"\r\n");
                }
            });

        }
    };

    public  void ScanForEld()
    {

        EldBleError eldBleError=mEldManager.ScanForElds(bleScanCallbackList);
        if ( eldBleError== EldBleError.BLUETOOTH_NOT_ENABLED)
        {
            mEldManager.EnableBluetooth(TMSConstant.REQUEST_BT_ENABLE);

        }
        else if(eldBleError== EldBleError.ELD_CONNECTED)
        {
            Log.e("scan"," scan enum=="+eldBleError);

            Log.e("scan"," scan connected enum=="+eldBleError.getCode() +" description : "+eldBleError.getDescription());
        }
        else if(eldBleError== EldBleError.RECORD_OUT_OF_RANGE)
        {
            Log.e("scan"," scan  range enum=="+eldBleError.getCode() +" description : "+eldBleError.getDescription());

        }
        else if(eldBleError== EldBleError.SUCCESS)
        {

//            this.runOnUiThread(new Runnable()
//            {
//                @Override
//                public void run()
//                {
//                    if (!BaseActivity.this.isFinishing())
//                    {
//
//                        showBLEprogressDialoge("Connecting to device...");
//                    }
//                    else
//                    {
//                        if (bleProgressDialogue != null)
//                            bleProgressDialogue.cancel();
//                    }
//
////
////                    if (!BaseActivity.this.isFinishing())
////                    {
////                        showBLEprogressDialoge("Fetching license no. Please Wait... ");
////                    }
////                    else
////                    {
////                        if (bleProgressDialogue != null)
////                            bleProgressDialogue.cancel();
////                    }
//
//                }
//            });

            //   mEldManager.DisconnectEld();
            this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    //
//                    if (!BaseActivity.this.isFinishing())
//                    {
//
//                        showBLEprogressDialoge("Connecting to device...");
//                    }
//                    else
//                    {
//                        if (bleProgressDialogue != null)
//                            bleProgressDialogue.cancel();
//                    }
                    Toast.makeText(context,"Please wait...",Toast.LENGTH_SHORT).show();

                    if(mEldManager!=null ) {
                        mEldManager.DisconnectEld();
                    }

                }
            });
            Log.e("scan"," scan state succesful 0  enum=="+eldBleError.getCode() +" description : "+eldBleError.getDescription());
        }else{
            Log.e("scan"," scan else enum=="+eldBleError.getCode() +" description : "+eldBleError.getDescription());
        }
    }
    public  EldBleScanCallback bleScanCallbackList = new EldBleScanCallback() {

        @Override
        public void onScanResult(ArrayList deviceList) {

            final String strDevice;
            EldScanObject so;

            if (deviceList!=null)
            {
                Log.e("TAG","deviceList=="+deviceList.toString());
                so=(EldScanObject)deviceList.get(0);
                strDevice=so.getDeviceId();
                Log.e("TAG","mytag so.()=="+so.getRssi());
                Log.e("TAG","mytag so.()=="+so.getDeviceId());
                Log.e("TAG","mytag so.()tosr=="+so.toString());
                Log.e("TAG", "my list1==" + strDevice);
                BLEaddress = strDevice;
                storedBluetoothAddress=strDevice;
                mNewDevicesArrayAdapter.add("IOSIX-" + BLEaddress);
                //below arraylist for blepop up reconnect scan
                if(mNewDevicesArrayAdapter1!=null) {
                    mNewDevicesArrayAdapter1.add("IOSIX-" + BLEaddress);
                }
                Log.e("TAG", "my device==" + BLEaddress);

                btConnected = false;
// mEldManager.ConnectToELd(bleDataCallback, EnumSet.of(EldBroadcastTypes.ELD_BUFFER_RECORD, EldBroadcastTypes.ELD_CACHED_RECORD, EldBroadcastTypes.ELD_DATA_RECORD),bleConnectionStateChangeCallback,strDevice);
                connectIOSIX(BLEaddress);



            }
        }
    };

    public void connectIOSIX( String strDevice){
        BaseActivity.this.runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                if (!BaseActivity.this.isFinishing())
                {

                    showBLEprogressDialoge("Connecting to device...", context);
                }
                else
                {
                    if (bleProgressDialogue != null)
                        bleProgressDialogue.cancel();
                }


            }
        });

        mEldManager.ConnectToELd(bleDataCallback, EnumSet.of(EldBroadcastTypes.ELD_BUFFER_RECORD, EldBroadcastTypes.ELD_CACHED_RECORD, EldBroadcastTypes.ELD_DATA_RECORD),bleConnectionStateChangeCallback,strDevice);

    }


    public EldFirmwareUpdateCallback fwUpdateCallback = new EldFirmwareUpdateCallback() {
        @Override
        public void onUpdateNotification(final String status) {

            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    final String data;
                    data=status;
                    Toast.makeText(context,"Status : "+data,Toast.LENGTH_LONG).show();
                    Log.e("TAG","my firmware onUpdateNotification===="+data);
                }
            });
        }
    };


    public EldBleDataCallback bleDataCallback = new EldBleDataCallback() {
        @Override
        public void OnDataRecord(final EldBroadcast dataRec, final EldBroadcastTypes RecordType) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    bluetoothConnected = true;


                    if (dataRec != null) {
                        //////////////////////////////////new way to get data/////////////////////////////
                        btConnected = true;
                        if (RecordType==EldBroadcastTypes.ELD_DATA_RECORD)
                        {

                            //for Engine state
                            EldEngineStates engineStates=((EldDataRecord)(dataRec)).getEngineState();
                            DeviceDataModel.engine_state = engineStates.toString();
                            //for VIN
                            DeviceDataModel.vin_number = ((EldDataRecord)(dataRec)).getVin();
                            // for rpm in double
                            Double rmpd= ((EldDataRecord)(dataRec)).getRpm();
                            DeviceDataModel.rpm = String.valueOf(rmpd);
                            //for speed in double
                            Double spd=((EldDataRecord)(dataRec)).getSpeed();
                            DeviceDataModel.speed =String.valueOf(spd);
                            //for odometer
                            Double odo=((EldDataRecord)(dataRec)).getOdometer();
                            DeviceDataModel.odometer_number =String.valueOf(odo);
                            //for trip distance
                            Double td=((EldDataRecord)(dataRec)).getTripDistance();
                            DeviceDataModel.trip_distance =String.valueOf(td);
                            //engine hours
                            Double enghours=((EldDataRecord)(dataRec)).getEngineHours();
                            DeviceDataModel.engine_hours =String.valueOf(enghours);
                            //for voltage
                            Double volty=((EldDataRecord)(dataRec)).getVoltage();
                            DeviceDataModel.voltage =String.valueOf(volty);

                            String currentVersion=((EldDataRecord)(dataRec)).getFirmwareVersion();
                            //System.out.println("current Firmware Version --> "+currentVersion);
                            System.out.println("current Firmware Version "+currentVersion);

                            /*final String Status;
                            Status=mEldManager.CheckFirmwareUpdate();
                            materialCustomDilogueForFirmwareUpdate(Status);*/

//
//                            speed = (float) (spd * miConst);
//                            engine_speed = String.valueOf(spd * miConst);
//                            total_engine_hrs = DeviceDataModel.engine_hours;
//
//                            // for Engine powerup and power down activity
//                            if(rmpd==0){
//                                RPMfromELD = 0.0;
//                            }else {
//                                RPMfromELD=rmpd;
//                                if (RPMfromELD == 0 && EnginePowerUp == 1) {
//                                    //insert record in Engine power up shut dowtn activity table
//                                    //   if(driverStatusActivityRunningStatus==true)
//                                    {
//                                        insertEngineActivity("3");
//                                        EnginePowerUp = 0;
//                                    }
//                                    Log.e("TAG", " power down code 3 record inserted== ");
//
//                                } else if (RPMfromELD > 0 && EnginePowerUp == 0) {
//                                    //insert record in Engine power up activity table
//                                    // engine is power up here . engine started here
//                                    if (driverStatusActivityRunningStatus == true) {
//                                        insertEngineActivity("1");
//                                        EnginePowerUp = 1;
//                                    }
//                                    Log.e("TAG", " power down code 1 record inserted== ");
//                                }
//                            }
//
//
//
//                            if (startEngineHours == 0) {
//                                startEngineHours = Float.parseFloat(DeviceDataModel.engine_hours);
//                                total_engine_hrs = DeviceDataModel.engine_hours;
//                            }
//                            endEngineHours = Float.parseFloat(DeviceDataModel.engine_hours);
//                           // total_engine_hrs = DeviceDataModel.engine_hours;
//
//                            //for ododmeter
//
//                            double odoInMi = odo * miConst;
//                            String convertodo = String.format("%.2f", odoInMi);
//                            getOdoMeterReading = convertodo;

                            /////////////////////////////////////////////////////////////old data changes//
//                            DeviceDataModel.engine_state = pat[0];
//                            DeviceDataModel.vin_number = pat[1];
//                            DeviceDataModel.rpm = pat[2];
//                            DeviceDataModel.speed = pat[3];
//                            DeviceDataModel.odometer_number = pat[4];
//                            DeviceDataModel.trip_distance = pat[5];
//                            DeviceDataModel.engine_hours = pat[6];
//                            DeviceDataModel.voltage = pat[7];
                            if (DeviceDataModel.rpm .equals("") ||DeviceDataModel.rpm .matches(".*[A-Za-z].*")) {
                                //error val
                                RPMfromELD = 0.0;
                            } else {
                                RPMfromELD = Double.parseDouble(DeviceDataModel.rpm );

                                if (RPMfromELD == 0 && EnginePowerUp == 1) {
                                    //insert record in Engine power up shut dowtn activity table
                                    //   if(driverStatusActivityRunningStatus==true)
                                    {
                                        insertEngineActivity("3");
                                        EnginePowerUp = 0;
                                        enginePowerStatus = "2";
                                    }
                                    Log.e("TAG", " power down code 3 record inserted== ");

                                } else if (RPMfromELD > 0 && EnginePowerUp == 0) {
                                    //insert record in Engine power up activity table
                                    // engine is power up here . engine started here
                                    if (driverStatusActivityRunningStatus == true) {
                                        insertEngineActivity("1");
                                        EnginePowerUp = 1;
                                        enginePowerStatus = "1";
                                    }
                                    Log.e("TAG", " power down code 1 record inserted== ");
                                }
                            }


                            Double sd = 0.0;
                            if (DeviceDataModel.speed.equals("")) {
                                sd = CustomApplication.getInstance().getSpeedByGps();
                            } else if (DeviceDataModel.speed.contains("Data")) {
                                sd =  CustomApplication.getInstance().getSpeedByGps();
                            }
                            else if(DeviceDataModel.speed.equals("0.0")){
                                sd = CustomApplication.getInstance().getSpeedByGps();

                            }
                            else {
                                sd = Double.parseDouble(DeviceDataModel.speed);
                            }

                            speed = (float) (sd * miConst);
                            engine_speed = String.valueOf(sd * miConst);




                            total_engine_hrs = DeviceDataModel.engine_hours;
                            //System.out.println("prev total_engine_hrs -> "+total_engine_hrs);
                            if (!DeviceDataModel.speed.equals("") && (DeviceDataModel.speed.matches(".*[0-9].*")) && !DeviceDataModel.speed.matches(".*[A-Za-z].*"))
                            {
                                if (startEngineHours == 0)
                                {
                                    startEngineHours = Float.parseFloat(DeviceDataModel.engine_hours);
                                    total_engine_hrs = DeviceDataModel.engine_hours;
                                    //Execute function only once and Assign the final value to Engine Hours

                                    AssignEngineHoursValue(DeviceDataModel.engine_hours);
                                }


                                endEngineHours = Float.parseFloat(DeviceDataModel.engine_hours);
                                total_engine_hrs = DeviceDataModel.engine_hours;
                                //System.odut.println("endEngineHours -> "+endEngineHours);
                            }
//                            else {
//                                if (startEngineHours == 0) {
//                                    startEngineHours = (float) 0.0;
//                                    total_engine_hrs = "0";
//                                }
//                                endEngineHours = (float) 0.0;
//                                total_engine_hrs = "0";
//                            }



                            if (! DeviceDataModel.odometer_number.equals("") && ( DeviceDataModel.odometer_number.matches(".*[0-9].*")) && ! DeviceDataModel.odometer_number.matches(".*[A-Za-z].*"))
                            {
                                OdoInkm = Double.valueOf(DeviceDataModel.odometer_number);
                                OdoInkmTmp = OdoInkm;

                                if(firstTimeOdoAssignCounter == 0)
                                {
                                    AssignOdoHoursValue(BaseActivity.this, DeviceDataModel.odometer_number);
                                    firstTimeOdoAssignCounter++;
                                }

                                //System.out.println("AM only numbers --> "+OdoInkm);
                            }
                            else
                            {
                                OdoInkm = OdoInkmTmp;
                                if(firstTimeOdoAssignCounter == 0)
                                {
                                    AssignOdoHoursValue(BaseActivity.this, DeviceDataModel.odometer_number);
                                    firstTimeOdoAssignCounter++;
                                }
                                //System.out.println("AM other characters --> "+OdoInkm);
                            }


                            double odoInMi = OdoInkm * miConst;
                            String convertodo = String.format("%.2f", odoInMi);
                            getOdoMeterReading = convertodo;
                            System.out.println("ODO final --> "+getOdoMeterReading);
                            System.out.println("ODO final from device --> "+OdoInkm);
                            //difference= Float.valueOf(DeviceDataModel.trip_distance);
                            vin = "";

                            if (DeviceDataModel.vin_number == null ||  DeviceDataModel.vin_number.equals("")) {

                                vin = "";

                            } else {

                                vin = DeviceDataModel.vin_number;
                            }

                            /// comment
/*

                            if (SaveSharedPreference.getOldTripDistance(context) == 0)
                            {
                                startVehilcleDistance = odoInMi;
                                DriverStatusActivity.tripValueInfloat = (float) odoInMi;
                            }
                            else
                            {
                                DriverStatusActivity.tripValueInfloat = SaveSharedPreference.getOldTripDistance(context);
                            }


//                            if (startVehilcleDistance == 0) {
//                                startVehilcleDistance = odoInMi;
//                                 DriverStatusActivity.tripValueInfloat = (float) odoInMi;
//                            }
                            endTripValueInFloat = (float) odoInMi;
                            double subtraction = (endTripValueInFloat - startVehilcleDistance);
                            miles_today = (double) (subtraction * miConst);
                            trip_miles = (double) (subtraction * miConst);

*/

                            if (previousMiles == 0 && currentmiles == 0) {
                                previousMiles = Float.valueOf(convertodo);
                                SaveSharedPreference.SavecurretMileFixedVariable(context, previousMiles);
                                currentmiles = Float.valueOf(convertodo);
                                DriverStatusActivity.difference = 0;
                                // System.out.println("bh1 previousMiles==0 && currentmiles==0 Diff --> "+ DriverStatusActivity.difference);
                            } else {

                                if (Float.valueOf(convertodo) < 0) {
                                    currentmiles = oldCurrentMiles;

                                } else {

                                    oldCurrentMiles = Float.valueOf(convertodo);
                                    currentmiles = Float.valueOf(convertodo);
                                }


                            }


                            if(showVinDiloueFlag==true) {
                                if (vin == null || vin.equals("")) {
                                    if (vinCounter == 0) {
                                        if (bleProgressDialogue != null)
                                            bleProgressDialogue.cancel();

                                        VinNumberTv.setText("VIN - " + vin);
                                        SaveSharedPreference.saveVinNumber(context, vin);
                                        if (!BaseActivity.this.isFinishing()) {
                                            new MaterialDialog.Builder(BaseActivity.this)
                                                    .content("No truck available with provided vin no, please add a truck on next page")
                                                    .positiveText("OK")
                                                    .onPositive(new MaterialDialog.SingleButtonCallback() {
                                                        @Override
                                                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                                            Intent intent = new Intent(BaseActivity.this, DriverDetailsActivity.class);
                                                            startActivity(intent);
                                                        }
                                                    })
                                                    .show();
                                        }


                                        SaveSharedPreference.SaveTractorNo(context, "0");
                                        vinCounter++;
                                    }

                                } else {
                                    ////////////////////
                                    if (vinCounter == 0) {

                                        if (!BaseActivity.this.isFinishing()) {
                                            showBLEprogressDialoge("Fetching license no. Please Wait... ", context);
                                        } else {
                                            if (bleProgressDialogue != null)
                                                bleProgressDialogue.cancel();
                                        }

                                        OkHttp licenseCall = new OkHttp(vin);
                                        try {
                                            token = SaveSharedPreference.getToken(BaseActivity.this);
                                            result = licenseCall.execute(CheckLicenseAPI + token).get();
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        vinCounter++;
                                    }
                                }
                            }
                        }// end of ELD_DATA_RECORD

                        if(RecordType==EldBroadcastTypes.ELD_BUFFER_RECORD){
                            EldBufferRecord rec = (EldBufferRecord) dataRec;
                            Log.e("TAG","cachedDATA===="+rec.getStartSeqNo());
                            Log.e("TAG","cachedDATA===="+rec.getEndSeqNo());
                            Log.e("TAG","cachedDATA===="+rec.getTotRecords());
                            Log.e("TAG","cachedDATA===="+rec.getStorageRemaining());

                            if(!SaveSharedPreference.getTimeZoneFromSharedPref(context).equalsIgnoreCase("0")) {
                                if ( (rec.getStartSeqNo() != 0) || (rec.getEndSeqNo() !=0))
                                {
                                    mEldManager.RequestRecord(rec.getStartSeqNo());
                                }
                            }
                        }

                        if (RecordType==EldBroadcastTypes.ELD_CACHED_RECORD) {
                            //Shows how to get to the specific record types created based on the broadcast info
                            EldCachedDataRecord rec = (EldCachedDataRecord) dataRec;
                            UnidentifiedDbModel lastrecord = dbLogs.getLastUnidentifiedRecord();
                            if (rec instanceof EldCachedPeriodicRecord) {
                                Log.e("TAG", "cachedDATA====" + rec.getBroadcastString());
                                Log.e("TAG", "getCourse====" + rec.getCourse());
                                Log.e("TAG", "getDop====" + rec.getDop());
                                Log.e("TAG", "getEngineHours====" + rec.getEngineHours());
                                Log.e("TAG", "getGpsSpeed====" + rec.getGpsSpeed());
                                Log.e("TAG", "getLattitude====" + rec.getLattitude());
                                Log.e("TAG", "getLongitude====" + rec.getLongitude());
                                Log.e("TAG", "getMslAlt====" + rec.getMslAlt());
                                Log.e("TAG", "getNumSats====" + rec.getNumSats());
                                Log.e("TAG", "getOdometer====" + rec.getOdometer());
                                Log.e("TAG", "getRpm====" + rec.getRpm());
                                Log.e("TAG", "getSpeed====" + rec.getSpeed());
                                Log.e("TAG", "cachedDATA====" +  ((EldCachedPeriodicRecord) rec).getUnixTime());

                                Double odometerinkm=rec.getOdometer();
                                Double ODODO = odometerinkm * miConst;
                                Double tracedSpeed=rec.getSpeed();
                                Double engineHOURS=rec.getEngineHours();
                                Double engineSPEED=rec.getEngineHours();
                                Double LATTITUDE=rec.getLattitude();
                                Double LONGITUDE=rec.getLongitude();
                                long RecordedUnixtime= ((EldCachedPeriodicRecord) rec).getUnixTime();


                                Date your_date=new Date(RecordedUnixtime * 1000);

                                TimeZone.setDefault(TimeZone.getTimeZone(SaveSharedPreference.getTimeZoneFromSharedPref(context)));


                                Log.e("TAG", "your_date====" + your_date);
                                Calendar cal = Calendar.getInstance();
                                cal.setTime(your_date);
                                int year = cal.get(Calendar.YEAR);
                                int month = cal.get(Calendar.MONTH);
                                int day = cal.get(Calendar.DAY_OF_MONTH);
                                int hh = cal.get(Calendar.HOUR_OF_DAY);
                                int mm = cal.get(Calendar.MINUTE);
                                int ss = cal.get(Calendar.SECOND);
                                month=month+1;

                                String st="yourDate ="+your_date+" ,Datetime ="+year+"/"+month+"/"+day+"/  =" +hh+":"+mm+":"+ss+ " ,odo = "+ ODODO +" ,speed = "+ tracedSpeed +" ,engineHours = "+engineHOURS + " ,enginespeed = "+engineSPEED + " ,latt = "+LATTITUDE +" ,longitude = "+LONGITUDE;
                                Log.e("TAG", "sb====" + st);

                                //sbUnidentifiedBuilder.append(st + " \n");

                                //UnidentifiedDbModel lastrecord1 = dbLogs.getLastUnidentifiedRecord();
                                //System.out.println("u lastrecord base=="+lastrecord.toString());

                                if (lastrecord != null) {
                                    // check speed and odometer
                                    System.out.println("u lastrecord in side if ==" + lastrecord.toString());
                                    Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                                    UnidentifiedDataModel lastUDM = new UnidentifiedDataModel();
                                    lastUDM = gson.fromJson(lastrecord.getU_record_obj(), type);


                                    double convertodo =Double.parseDouble(lastUDM.getU_odometer().trim());
                                    double convertspeed = Double.parseDouble(lastUDM.getU_road_speed().trim());
                                    //  String convertodo=String.valueOf(myodo);
                                    // String convertspeed=String.valueOf(roadspeed);


                                    long ConstantK=10000;
                                    double odoDiff=ODODO-convertodo;
                                    if(odoDiff >=0) {
                                        if (tracedSpeed <= 0) {
                                            // record is discarded.
                                            // flagForUnidetifiedRecord=true;
                                            lastUDM.setU_flag_status("completed");
                                            // lastUDM.setU_end_lattmin("" + LATTITUDE);
                                            //lastUDM.setU_end_lonnmin("" + LONGITUDE);
                                            dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                            System.out.println("record is discarded... ");
                                        }
                                        else if (day == 0 || month == 0 || year == 0 || year < 2017) {
                                            // record is discarded.
                                            // flagForUnidetifiedRecord=true;
                                            lastUDM.setU_flag_status("completed");
                                            // lastUDM.setU_end_lattmin("" + LATTITUDE);
                                            //lastUDM.setU_end_lonnmin("" + LONGITUDE);
                                            dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                            System.out.println("record is discarded... ");
                                        }
                                        else{
                                            //valid record but check for wrong odometer val
                                            //if(odoDiff < ConstantK)
                                            {
                                                if(lastUDM.getU_flag_status().equals("completed")) {

                                                    System.out.println("record is checked and inserted... ");
                                                    // add record if speed and odo is different than previous
                                                    UnidentifiedDataModel udm = new UnidentifiedDataModel();
                                                    udm.setU_odometer("" + ODODO);
                                                    udm.setU_enginespeed("" + engineSPEED);
                                                    udm.setU_engineHours("" + engineHOURS);
                                                    udm.setU_endEngineHours("" + engineHOURS);
                                                    udm.setU_road_speed("" + tracedSpeed);
                                                    udm.setU_lattmin("" + LATTITUDE);
                                                    udm.setU_lonnmin("" + LONGITUDE);
                                                    udm.setU_end_lattmin("" + LATTITUDE);
                                                    udm.setU_end_lonnmin("" + LONGITUDE);
                                                    udm.setU_day(""+day);
                                                    udm.setU_month(""+month);
                                                    udm.setU_year(""+year);
                                                    udm.setU_hour(""+hh);
                                                    udm.setU_min(""+mm);
                                                    udm.setU_second(""+ss);
                                                    udm.setU_driver_id("");
                                                    if ((ODODO - convertodo) > 5) {
                                                        udm.setU_currentMiles("" + ODODO);
                                                        udm.setU_previousMiles("" + ODODO);
                                                    } else {
                                                        udm.setU_currentMiles("" + ODODO);
                                                        udm.setU_previousMiles("" + convertodo);
                                                    }



                                                    String DateFromDevice = year + "-" + month + "-" + day + " " + hh + ":" + mm + ":" + ss;
                                                    udm.setU_start_date_time("" + DateFromDevice);
                                                    udm.setU_end_date_time("" + DateFromDevice);
                                                    udm.setU_ble_address("" + SaveSharedPreference.getDeviceEldId(context));
                                                    udm.setU_end_ododmeter("" + ODODO);
                                                    udm.setU_endEngineHours("" + engineHOURS);
                                                    udm.setU_flag_status("updating");



                                                    String recoredJson = gson.toJson(udm);
                                                    long yourmilliseconds = System.currentTimeMillis();
                                                    DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                                                    dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                                                    Date resultdate = new Date(yourmilliseconds);
                                                    String recordtime = dateFormat.format(resultdate);


                                                    UnidentifiedDbModel unidentifiedDbModel = new UnidentifiedDbModel();
                                                    unidentifiedDbModel.setU_time(recordtime);
                                                    unidentifiedDbModel.setU_record_obj(recoredJson);
                                                    dbLogs.addUnIdentifiedRecodModel(unidentifiedDbModel);

                                                }else{


                                                    lastUDM.setU_end_lattmin("" + LATTITUDE);
                                                    lastUDM.setU_end_lonnmin("" + LONGITUDE);
                                                    lastUDM.setU_flag_status("updating");
                                                    lastUDM.setU_end_ododmeter(""+ODODO);
                                                    lastUDM.setU_endEngineHours("" + engineHOURS);
                                                    String DateFromDevice = year + "-" + month + "-" + day + " " + hh + ":" + mm + ":" + ss;
                                                    lastUDM.setU_end_date_time("" + DateFromDevice);
                                                    dbLogs.updateUnidentifiedRecord(lastUDM ,lastrecord);
                                                }

                                            }

                                        }
                                    }
                                }
                                else {
                                    if (ODODO <= 0) {
                                        //discard this record .do not save .
                                        System.out.println("record is discarded... ");
                                    } else if (tracedSpeed < 0) {
                                        System.out.println("record is discarded... ");
                                    }
                                    else if (day == 0 || month == 0 || year == 0 || year < 2017) {
                                        System.out.println("record is discarded... ");
                                    }
                                    else {
                                        //for first record to be inserted
                                        System.out.println("record is first  inserted... ");
                                        UnidentifiedDataModel udm = new UnidentifiedDataModel();
                                        udm.setU_odometer("" + ODODO);
                                        udm.setU_enginespeed("" + engineSPEED);
                                        udm.setU_road_speed("" + tracedSpeed);
                                        udm.setU_lattmin("" + LATTITUDE);
                                        udm.setU_lonnmin("" + LONGITUDE);
                                        udm.setU_end_lattmin("" + LATTITUDE);
                                        udm.setU_end_lonnmin("" + LONGITUDE);
                                        udm.setU_engineHours("" + engineHOURS);
                                        udm.setU_endEngineHours("" + engineHOURS);
                                        udm.setU_day(""+day);
                                        udm.setU_month(""+(month));
                                        udm.setU_year(""+year);
                                        udm.setU_hour(""+hh);
                                        udm.setU_min(""+mm);
                                        udm.setU_second(""+ss);
                                        udm.setU_driver_id("");
                                        udm.setU_currentMiles("" + ODODO);
                                        udm.setU_previousMiles("" + ODODO);


                                        String DateFromDevice=year+"-"+month+"-"+day+" "+hh+":"+mm+":"+ss;
                                        udm.setU_start_date_time(""+DateFromDevice);
                                        udm.setU_end_date_time(""+DateFromDevice);
                                        udm.setU_ble_address(""+SaveSharedPreference.getDeviceEldId(context));
                                        udm.setU_end_ododmeter(""+ODODO);
                                        udm.setU_flag_status("updating");


                                        String recoredJson = gson.toJson(udm);

                                        long yourmilliseconds = System.currentTimeMillis();
                                        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                                        dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                                        Date resultdate = new Date(yourmilliseconds);
                                        String recordtime = dateFormat.format(resultdate);

                                        UnidentifiedDbModel unidentifiedDbModel = new UnidentifiedDbModel();
                                        unidentifiedDbModel.setU_time(recordtime);
                                        unidentifiedDbModel.setU_record_obj(recoredJson);
                                        dbLogs.addUnIdentifiedRecodModel(unidentifiedDbModel);
                                    }
                                }


                            }
                            else if (rec instanceof EldCachedPoweronRecord) {
                                Log.e("TAG", "cachedDATA====" + ((EldCachedPoweronRecord) rec).getCrashes());
                                Log.e("TAG", "cachedDATA====" + ((EldCachedPoweronRecord) rec).getHardBoots());
                                Log.e("TAG", "cachedDATA====" + ((EldCachedPoweronRecord) rec).getEventTime());
                                if (lastrecord != null) {
                                    // check speed and odometer
                                    System.out.println("u lastrecord in side EldCachedPoweronRecord if ==" + lastrecord.toString());
                                    Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                                    UnidentifiedDataModel lastUDM = new UnidentifiedDataModel();
                                    lastUDM = gson.fromJson(lastrecord.getU_record_obj(), type);
                                    lastUDM.setU_flag_status("completed");
                                    dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                }
                               // sbUnidentifiedBuilder.append( rec.getBroadcastString() + " \n");
//                                mEldManager.DeleteRecord(EldLatestRecords.getInstance().getLastBufferRecord().getStartSeqNo(),
//                                        EldLatestRecords.getInstance().getLastBufferRecord().getStartSeqNo());
                            } else if (rec instanceof EldCachedEngineonRecord) {
                                Log.e("TAG", "cachedDATA====" + ((EldCachedEngineonRecord) rec).getVin());
                                Log.e("TAG", "cachedDATA====" + ((EldCachedEngineonRecord) rec).getUnixTime());
                                Log.e("TAG", "cachedDATA====" + ((EldCachedEngineonRecord) rec).getSeqNum());
                               // sbUnidentifiedBuilder.append( rec.getBroadcastString() + " \n");
                                if (lastrecord != null) {
                                    // check speed and odometer
                                    System.out.println("u lastrecord in side EldCachedEngineonRecord  if ==" + lastrecord.toString());
                                    Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                                    UnidentifiedDataModel lastUDM = new UnidentifiedDataModel();
                                    lastUDM = gson.fromJson(lastrecord.getU_record_obj(), type);
                                    lastUDM.setU_flag_status("completed");
                                    dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                }
                                // Log.e("TAG","cachedDATA===="+((EldCachedEngineonRecord) rec).);
//                                mEldManager.DeleteRecord(EldLatestRecords.getInstance().getLastBufferRecord().getStartSeqNo(),
//                                        EldLatestRecords.getInstance().getLastBufferRecord().getStartSeqNo());

                            } else if (rec instanceof EldCachedEngineoffRecord) {
                               // sbUnidentifiedBuilder.append( rec.getBroadcastString() + " \n");
                                if (lastrecord != null) {
                                    // check speed and odometer
                                    System.out.println("u lastrecord in side EldCachedEngineoffRecord if ==" + lastrecord.toString());
                                    Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                                    UnidentifiedDataModel lastUDM = new UnidentifiedDataModel();
                                    lastUDM = gson.fromJson(lastrecord.getU_record_obj(), type);
                                    lastUDM.setU_flag_status("completed");
                                    dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                }
//                                mEldManager.DeleteRecord(EldLatestRecords.getInstance().getLastBufferRecord().getStartSeqNo(),
//                                        EldLatestRecords.getInstance().getLastBufferRecord().getStartSeqNo());
                                Log.e("TAG", "cachedDATA22====" + ((EldCachedEngineoffRecord) rec).getVin());
                                Log.e("TAG", "cachedDATA66====" + ((EldCachedEngineoffRecord) rec).getUnixTime());
                            } else {
                              //  sbUnidentifiedBuilder.append( rec.getBroadcastString() + " \n");
                                if (lastrecord != null) {
                                    // check speed and odometer
                                    System.out.println("u lastrecord in side EldCachedEngineoffRecord if ==" + lastrecord.toString());
                                    Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                                    UnidentifiedDataModel lastUDM = new UnidentifiedDataModel();
                                    lastUDM = gson.fromJson(lastrecord.getU_record_obj(), type);
                                    lastUDM.setU_flag_status("completed");
                                    dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                }
                                Log.e("TAG", "error====" + ((EldCachedDataRecord) rec).getBroadcastString());
                            }


                            mEldManager.DeleteRecord(EldLatestRecords.getInstance().getLastBufferRecord().getStartSeqNo(),
                                    EldLatestRecords.getInstance().getLastBufferRecord().getStartSeqNo());

                        }


                    }

                }
            });
        }
    };

    public void InitializeAndUploadLogData(Context context, int uploadFlag) {
        //InitializationLocation(context, "logs");
        //purpose = "logs";


        if (uploadFlag == 1) {
            fetchLocation(context, "logs");
        } else if (uploadFlag == 2) {
            //remaining days upload call here
            System.out.println("bh inside remain uploadFlag====" + uploadFlag);
            // CallDummyUploadForLocation();
            UploadDummyRecord();
            // fetchLocation(context, "remaining_days");

        }

        /*UploadLogs uploadLogs = new UploadLogs(context);
        try
        {
            result = uploadLogs.execute("http://52.201.78.219/api/trip-log?token="+SaveSharedPreference.getToken(context)).get();
        }
        catch (ExecutionException e)
        {
            e.printStackTrace();
        }
        catch (InterruptedException e)
        {
            e.printStackTrace();
        }*/
    }

    /*class MyTimerTask extends TimerTask
    {
        public void run()
        {

        }
    }*/

    /**
     * Add layout To Container
     *
     * @param view
     */
    public void addLayoutToContainer(View view) {
        mRlContainer.removeAllViews();
        mRlContainer.addView(view);
    }



    private void initView() {
        // construct a new instance of SimpleLocation

        newData = new HashMap<>();
        monitorFields = new HashMap<>();

        driverTimeZone = SaveSharedPreference.getTimeZoneFromSharedPref(context);

        if (dbLogs.getProfilesCount() > 0) {
            final Cursor getTripStartDateAndEndDate = dbLogs.getTripStartTimeAndEndTimeFromDB(GetCurrentDateForDB());
            if (getTripStartDateAndEndDate != null) {
                while (getTripStartDateAndEndDate.moveToNext()) {
                    DriverStatusActivity.tripValueInfloat = Float.valueOf(getTripStartDateAndEndDate.getString(getTripStartDateAndEndDate.getColumnIndex("start_vehicle_distance")));
                    startVehilcleDistance = Float.valueOf(getTripStartDateAndEndDate.getString(getTripStartDateAndEndDate.getColumnIndex("start_vehicle_distance")));

                    endTripValueInFloat = Float.valueOf(getTripStartDateAndEndDate.getString(getTripStartDateAndEndDate.getColumnIndex("end_vehicle_distance")));
                    getTripStartDateAndEndDate.close();
                }
            }
        }


        //startVehilcleDistance = SaveSharedPreference.getOldTripDistance(BaseActivity.this);

        try {
            mDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
            // mBaseViewModel = new BaseViewModel(this);

            mToolBarView = findViewById(R.id.viewToolbar);
            if (Build.VERSION.SDK_INT >= 21) {
                mToolBarView.setVisibility(View.GONE);
            } else {
                mToolBarView.setVisibility(View.VISIBLE);
            }
            mRootLayout = (CoordinatorLayout) mDrawerLayout.findViewById(R.id.main_content);
            mRlContainer = (RelativeLayout) mDrawerLayout.findViewById(R.id.rlContainer);
            //bannerButton = (TextView)mDrawerLayout.findViewById(R.id.bannerButton);
            lowerBanner = (LinearLayout) findViewById(R.id.lowerBanner);

            Toolbar toolbar = (Toolbar) mDrawerLayout.findViewById(R.id.toolbarHome);
            setActionBar(toolbar);
            mAppBarLayout = (AppBarLayout) findViewById(R.id.appBarHome);
            mImgLogoToolBar = (ImageView) mAppBarLayout.findViewById(R.id.imgToolbarLogo);

            //set action bar title and view
            TextView txtToolbarTitle = (TextView) mAppBarLayout.findViewById(R.id.txtToolbarTitleHome);
            if (Utils.isValidString(getActionTitle())) {
                txtToolbarTitle.setText(getActionTitle());
                txtToolbarTitle.setVisibility(View.VISIBLE);
                mImgLogoToolBar.setVisibility(View.GONE);
            } else {
                mImgLogoToolBar.setVisibility(View.VISIBLE);
                txtToolbarTitle.setVisibility(View.GONE);
//                txtToolbarTitle.setText(getResources().getString(R.string.app_name));
            }

            bannerButton = (TextView) mAppBarLayout.findViewById(R.id.bannerButton);
            bannerButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent1 = new Intent(BaseActivity.this, BluetoothDeviceListActivityPopup.class);
                    startActivity(intent1);
                }
            });

            // set navigation drawer
            NavigationView navigationView = (NavigationView) findViewById(R.id.navigationView);
            View view = navigationView.getHeaderView(0);
            mProgress = (ProgressBar) view.findViewById(R.id.progressCenter);
            mImgDrawerUserImage = (ImageView) view.findViewById(R.id.imgDrawerUserIcon);
            mTxtDrawerUserName = (TextView) view.findViewById(R.id.txtDrawerUserName);
            navigationView.setNavigationItemSelectedListener(this);

            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, mDrawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
            mDrawerLayout.setDrawerListener(toggle);
            toggle.syncState();

            if (hasDrawer()) {
                final Drawable upArrow = ContextCompat.getDrawable(this,
                        R.drawable.ic_drawer_menu);
                getSupportActionBar().setHomeAsUpIndicator(upArrow);
            } else {
                mDrawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
                final Drawable upArrow = ContextCompat.getDrawable(this,
                        R.drawable.ic_drawer_menu);
                getSupportActionBar().setHomeAsUpIndicator(upArrow);
            }

            //set progress bar
            mPbLoader = (ProgressBar) mRootLayout.findViewById(R.id.pbLoaderBaseActivity);
            mPbLoader.getIndeterminateDrawable()
                    .setColorFilter(ContextCompat.getColor(this, R.color.red),
                            PorterDuff.Mode.MULTIPLY);
        } catch (Exception e) {
        }

        if (!bluetoothConnected) {
            lowerBanner.setVisibility(View.VISIBLE);
        } else {
            lowerBanner.setVisibility(View.GONE);
        }

    }

    /**
     * Set toolbar As Actionbar
     *
     * @param toolbar
     */

    public void setActionBar(Toolbar toolbar) {
        setSupportActionBar(toolbar);
        ActionBar actionbar = getSupportActionBar();
        actionbar.setDisplayHomeAsUpEnabled(isDisplayHomeAsUpEnabled());
        actionbar.setTitle("");
        actionbar.setHomeButtonEnabled(true);
    }

    public abstract String getActionTitle();

    public abstract boolean isDisplayHomeAsUpEnabled();

    /**
     * activity has drawer or not
     *
     * @return true/false
     */
    public abstract boolean hasDrawer();

    /**
     * set home indicator Icon
     *
     * @param resId
     */
    public void setHomeIndicator(int resId) {
        getSupportActionBar().setHomeAsUpIndicator(
                ContextCompat.getDrawable(getApplicationContext(), resId));
    }

    /**
     * Drawer Toggle View
     */
    public void toggle() {
        if (mDrawerLayout.isDrawerVisible(GravityCompat.START)) {
            mDrawerLayout.closeDrawer(GravityCompat.START);
        } else {
            mDrawerLayout.openDrawer(GravityCompat.START);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();


        if (bleProgressDialogue != null)
            bleProgressDialogue.cancel();

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bleProgressDialogue != null) {
            bleProgressDialogue.cancel();
        }

        this.unregisterReceiver(mReceiver1);
        wakeLock.release();
        Log.e("foreground", " Base activty On destory called...");
    }

    public View getContainer() {
        return mRootLayout;
    }

    public void showProgressDialog() {
        mPbLoader.setVisibility(View.VISIBLE);
    }

    public void hideProgressDialog() {
        mPbLoader.setVisibility(View.GONE);
    }

    public void setActionbarTitle(String str) {
        TextView txtToolbarTitle = (TextView) mAppBarLayout.findViewById(R.id.txtToolbarTitleHome);
        if (!str.equalsIgnoreCase(getResources().getString(R.string.app_name))) {
            txtToolbarTitle.setText(str);
            txtToolbarTitle.setVisibility(View.VISIBLE);
            mImgLogoToolBar.setVisibility(View.GONE);
        } else {
            txtToolbarTitle.setVisibility(View.GONE);
            mImgLogoToolBar.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        resetDisconnectTimer();
        System.out.println("BaseActivity Resumed ---> ");
        CustomApplication.activityResumed();
        //Log.e("TAG " , "iox in resum  "+ioxConnectionStatus);
        ShowSnackBarWhenDisconnected();

        if (!isTimeAutomatic(context))
        {
            Intent intent = new Intent(context, EnableAutoDateAndTimePromptActivity.class);
            startActivity(intent);
        }

        if (!isGPSEnabled(BaseActivity.this)) {
            Intent intent = new Intent(BaseActivity.this, EnableGPSPrompt.class);
            startActivity(intent);
        }

        if (mDrawerLayout.isDrawerOpen(GravityCompat.START))
            mDrawerLayout.closeDrawer(GravityCompat.START);

        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();

        if (!bluetoothConnected) {
            lowerBanner.setVisibility(View.VISIBLE);
        } else {
            lowerBanner.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onPause() {
        //location.endUpdates();

        // ...
        super.onPause();
        //System.out.println("BaseActivity Paused ---> ");
        CustomApplication.activityPaused();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        switch (id) {

            case R.id.viewActiveTrips:
                //dbLogs.deleteRecords(108);
                //dbLogs.updateTmsRecordTmp(16,"18.46", "2017-09-15 18:46:00");
                //dbLogs.updateTmsWeekCountRecordTmp(19,"Driving");
                //dbLogs.updateTmsRecordTmp(18,"23.59", "2017-09-15 23:59:00");
                //dbLogs.updateTmsWeekCountRecordTmp(27,"30-09-2017", "2017-09-30 23:59:00");

                Intent intent = new Intent(this, ViewActiveTripsActivity.class);
                startActivity(intent);

                //dbLogs.FindAndDeleteWrongRecord();


                break;

            case R.id.ChangeTrailer:

                if (!BaseActivity.this.isFinishing())
                {
                    new MaterialDialog.Builder(this)
                            .title("Select your Trailer No.")
                            .items(CustomApplication.trailerNames)
                            .itemsCallbackSingleChoice(-1, new MaterialDialog.ListCallbackSingleChoice()
                            {
                                @Override
                                public boolean onSelection(MaterialDialog dialog, View view, int which, CharSequence text)
                                {
                                    /**
                                     * If you use alwaysCallSingleChoiceCallback(), which is discussed below,
                                     * returning false here won't allow the newly selected radio button to actually be selected.
                                     **/


                                    if (which == -1)
                                    {
                                        Toast.makeText(BaseActivity.this, "Please select a unit number from the list", Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                    }
                                    else
                                    {

                                        Log.e("position =","check ="+which);
                                        tmp = CustomApplication.trailerID[which];
                                        DriverStatusActivity.trailer_unit_no = ""+CustomApplication.trailerNames[which];
                                        Log.e("position =","check   DriverStatusActivity.trailer_unit_no="+  DriverStatusActivity.trailer_unit_no);
// check same is in DB if present old then update 2 traiers with space
                                        String oldtrailer=SaveSharedPreference.getTrailer_unit_no(BaseActivity.this);
                                        if(oldtrailer!=null)
                                        {
                                            if(oldtrailer.equals(tmp)){
                                                //same selected trailer.
                                            }else{
                                                // update 2nd trailer in DB form and manner
                                                dbLogs.UpdateMultipleTrailerInFormandManner2(""+CustomApplication.trailerNames[which], tmp);
                                            }

                                        }
                                        SaveSharedPreference.saveTrailerId(BaseActivity.this, tmp);
                                        dialog.dismiss();



                                    }


                                    return true;
                                }
                            })
                            .positiveText("Ok")
                            .neutralText("Add new trailer")
                            .onNeutral(new MaterialDialog.SingleButtonCallback() {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    AddTrailerDialogue dialogue = new AddTrailerDialogue();
                                    dialogue.showDialog(BaseActivity.this);
                                }
                            })
                            .show();
                }
                break;

            case R.id.CheckEditLogs:
                CheckForEditedStatusFromAdminSideNewCall(SaveSharedPreference.getDriverID(context) ,this);

//                CheckForEditedStatusFromAdminSide checkForEditedStatusFromAdminSide = new CheckForEditedStatusFromAdminSide(SaveSharedPreference.getDriverID(context));
//                try
//                {
//                    result =  checkForEditedStatusFromAdminSide.execute(CheckForEditedStatusFromAdminSideAPI+SaveSharedPreference.getToken(BaseActivity.this)).get();
//                }
//                catch (ExecutionException e)
//                {
//                    e.printStackTrace();
//                }
//                catch (InterruptedException e)
//                {
//                    e.printStackTrace();
//                }
                //  super.onPostExecute(getResponse);
                break;

            case R.id.CheckUnidentifiedLogs:
                Intent intent11=new Intent(BaseActivity.this,CheckForUnidentifiedLogsByAdmin.class);
                    startActivity(intent11);



                break;
            case R.id.backupData:
                Toast.makeText(context, "Backing up your data, please wait...", Toast.LENGTH_LONG).show();
                BackupDB();
                /*if (!BaseActivity.this.isFinishing())
                {
                    new MaterialDialog.Builder(BaseActivity.this)
                            .content("Use this feature only when you want to login another device")
                            .positiveText("OK")
                            .negativeText("CANCEL")
                            .onPositive(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    dialog.dismiss();
                                    BackupDB();
                                }
                            })
                            .onNegative(new MaterialDialog.SingleButtonCallback()
                            {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    dialog.dismiss();
                                }
                            })
                            .show();
                }*/
                break;

            case R.id.restoreBackup:
                try
                {
                    CheckForExistingBackups("https://ttmsdev01.s3.amazonaws.com/backup/device/"+SaveSharedPreference.getDriverID(context)
                            +"/"+SaveSharedPreference.getDriverID(context)+SaveSharedPreference.getCompanyId(context)+"tmsfile.zip");
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
                break;

            case R.id.requestDebug:

                /*final String Status;
                Status=mEldManager.CheckFirmwareUpdate();
                System.out.println("Version on Server "+Status);
                materialCustomDilogueForFirmwareUpdate(Status, context);*/
                if (!bluetoothConnected)
                {
                    if (!BaseActivity.this.isFinishing())
                    {
                        new MaterialDialog.Builder(BaseActivity.this)
                                .content("No active ELD devices found, please connect to an ELD before trying to update it's firmware")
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
                    }
                }
                else
                {
                    final boolean status;
                    status = mEldManager.RequestDebugData();

                    if (status)
                    {
                        Toast.makeText(context, "Request Debug Successful", Toast.LENGTH_SHORT).show();
                    }
                    else
                    {
                        Toast.makeText(context, "Request Debug Failed", Toast.LENGTH_SHORT).show();
                    }

                    if (!BaseActivity.this.isFinishing())
                    {
                        new MaterialDialog.Builder(BaseActivity.this)
                                .content("Your Mac Address: " + storedBluetoothAddress)
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback() {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                        dialog.dismiss();
                                    }
                                })
                                .show();
                    }
                }
                break;

            case R.id.updateEldFirmware:
                if (bluetoothConnected)
                {
                    CheckForLatestFirmwareVersion(context);
                }
                else
                {
                    if (!BaseActivity.this.isFinishing())
                    {
                        new MaterialDialog.Builder(BaseActivity.this)
                                .content("No active ELD devices found, please connect to an ELD before trying to update it's firmware")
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
                    }
                }
                break;

            case R.id.removeSelectedDeviceChoice:
                SaveSharedPreference.SaveSelectedDevice(BaseActivity.this, 0);
                Toast.makeText(context, "Selected Device Removed. ", Toast.LENGTH_SHORT).show();
                break;

            case R.id.send_unlogs:
                if (driverStatusActivityInstanceStatus == true) {
                    CustomApplication.getInstance().uploadAllUnlogsToserver(BaseActivity.this);
                }else{
                    Toast.makeText(context, "please click confirm details and try again.", Toast.LENGTH_LONG).show();
                }

                break;


            case R.id.logoutBtn:

//                final Cursor cursor = dbLogs.getRecordToUpdatePerMinute();
//                if (cursor != null)
//                {
//                    while (cursor.moveToNext())
//                    {
//                        String status = cursor.getString(cursor.getColumnIndex("status"));
//                        String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
//                        String endTime = cursor.getString(cursor.getColumnIndex("end_time"));
//                        String startDate = cursor.getString(cursor.getColumnIndex("start_date_time"));
//                        String []sd=startDate.split(Pattern.quote(" "));
//
//
//                        if(status.equals("Driving")){
//                            getCurrentStatus ="2";
//                        }else if(status.equals("On Duty")){
//                            getCurrentStatus ="3";
//                        }else if(status.equals("Off Duty")){
//                        getCurrentStatus ="1";
//                             }
//                        else if(status.equals("Sleep Berth")){
//                            getCurrentStatus ="4";
//                        }
//                        else if(status.equals("30 Minute Break")){
//                            getCurrentStatus ="5";
//                        }
//                        System.out.println("mm status  getCurrentStatus"+getCurrentStatus);
//                        System.out.println("mm status  status"+status);
//                        if (startTime.equals(endTime))
//                        {
//                            //yyyy-mm-dd  // hh:mm
//                            String arr[]=startTime.split(Pattern.quote("."));
//                            String timeFormatForUpload=arr[0]+":"+arr[1];
//                            Logoutflag=true;
//                            System.out.println("mm Date --> "+sd[0]+"time --> "+sd[1]);
//                            System.out.println("mm Time --> "+timeFormatForUpload);
//                            prepareUploadRequest(sd[0].trim(),timeFormatForUpload);
//
//                        }
//                    }
//                }
//

                if(LogoutCounter<=0)
                {
                    ++LogoutCounter;
                    String signval = dbLogs.getSignedValueForTodaysDate();
                    if (!signval.equals("")) {
                        dateSelected = GetCurrentDate();
                        if (signval.equalsIgnoreCase("false")) {
                            // pop up sign dilogue
                            InsertOffDutyStatusOnLogout();
                            SignatureDialog dialog = new SignatureDialog();
                            dialog.showDialog(BaseActivity.this);

                        } else {
                            //insert off duty status
                            InsertOffDutyStatusOnLogout();

                            UploadLogs uploadLogs = new UploadLogs(context, "logout");
                            try
                            {
                                result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                            }
                            catch (Exception e)
                            {
                                e.printStackTrace();
                            }


                            // ChangeStatusToOffdutyAndLogout();
                        }
                    }
                }




                break;
        }
        mDrawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    public boolean isGPSEnabled(Context mContext) {
        LocationManager locationManager = (LocationManager)
                mContext.getSystemService(Context.LOCATION_SERVICE);
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    public void CheckForLatestFirmwareVersion(Context context)
    {
        String Status=mEldManager.CheckFirmwareUpdate();
        //System.out.println("Version on Server "+Status);
        System.out.println("Version on Server --> "+Status);
        materialCustomDilogueForFirmwareUpdate(Status, context);
    }

    private Handler appExitHandler = new Handler()
    {
        public void handleMessage(Message msg)
        {
        }
    };

    private Runnable appExitCallback = new Runnable()
    {
        @Override
        public void run()
        {
            if ("Off Duty".equals(GetCurrentStatusFromDatabase(context)) || "Sleep Berth".equals(GetCurrentStatusFromDatabase(context)))
            {
                exitApp();
                System.out.println("Kill The App --> ");
            }
        }
    };

    public void resetDisconnectTimer()
    {
        appExitHandler.removeCallbacks(appExitCallback);
        appExitHandler.postDelayed(appExitCallback, APP_EXIT_TIMEOUT);
    }

    public void stopDisconnectTimer()
    {
        appExitHandler.removeCallbacks(appExitCallback);
    }

    @Override
    public void onUserInteraction()
    {
        resetDisconnectTimer();
        System.out.println("User Interacted with device");
    }


    @Override
    protected void onStop()
    {
        super.onStop();
        stopDisconnectTimer();
    }

    private String GetCurrentStatusFromDatabase(Context context)
    {
        DBLogs dblogs = new DBLogs(context);
        String currentStatus = "";
        final Cursor cursor = dblogs.getRecordToUpdatePerMinuteFromSequence();
        if( cursor != null && cursor.moveToFirst() )
        {
            currentStatus = cursor.getString(cursor.getColumnIndex("status"));
            cursor.close();
            dblogs.close();//to be closed later
        }
        return currentStatus;
    }

    public void ChangeStatusToOffdutyAndLogout()
    {

        //Insert record to track logout activity for csv for eventcode is 2
        InsertLoginLogoutActivityRecord("2");
        if (OneMinForeGroundService.IS_SERVICE_RUNNING) {
            startIntent.setAction(TMSConstant.ACTION.STOPFOREGROUND_ACTION);
            OneMinForeGroundService.IS_SERVICE_RUNNING = false;
            stopService(startIntent);
        }

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                //System.out.println("mm time delays 7 sec");
                System.out.println("mm time delays 7 sec");
                Intent logoutIntent = new Intent(BaseActivity.this, LoginActivity.class);
                startActivity(logoutIntent);
                exitApp();
            }
        }, 7000);
    }

    public class SignatureDialog {
        public void showDialog(Activity activity) {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_signature);

            TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
            final SignatureView signature_view = (SignatureView) dialog.findViewById(R.id.signature_view);
            Button clearBtn = (Button) dialog.findViewById(R.id.clearBtn);
            clearBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    signature_view.clearCanvas();
                }
            });
            Button uploadBtn = (Button) dialog.findViewById(R.id.updateBtn);
            uploadBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
                    File file = new File(directory, System.currentTimeMillis() + ".png");
                    FileOutputStream out = null;
                    Bitmap bitmap = signature_view.getSignatureBitmap();
                    try {
                        out = new FileOutputStream(file);
                        if (bitmap != null) {
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                        } else {
                            throw new FileNotFoundException();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        try {
                            if (out != null) {
                                out.flush();
                                out.close();

                                if (bitmap != null) {
                                    Toast.makeText(getApplicationContext(), "Image saved successfully at " + file.getPath(), Toast.LENGTH_LONG).show();
                                    SaveSharedPreference.SaveSignaturePath(BaseActivity.this, file.getPath());
                                    DBLogs dbLogs = new DBLogs(BaseActivity.this);
                                    //System.out.println("DB Formatted Date --> "+CovertAppDateToDbFormattedDate(dateSelected));
                                    CSVFormAndMannerDBmodel csvFormData = new CSVFormAndMannerDBmodel();
                                    csvFormData.setSignatureTime("" + getHHmmssFormat());
                                    csvFormData.setSignatureDate("" + getYYMMDDFormatDate());
                                    csvFormData.setEventCodeFormalfunction("1");
                                    Gson gson = new Gson();
                                    String csVFormModelJson = gson.toJson(csvFormData);
                                    dbLogs.updateSignatureStatusInStatusTable("true", CovertAppDateToDbFormattedDate(dateSelected), csVFormModelJson);
                                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT) {
                                        new MyMediaScanner(BaseActivity.this, file);
                                    } else {
                                        ArrayList<String> toBeScanned = new ArrayList<String>();
                                        toBeScanned.add(file.getAbsolutePath());
                                        String[] toBeScannedStr = new String[toBeScanned.size()];
                                        toBeScannedStr = toBeScanned.toArray(toBeScannedStr);
                                        MediaScannerConnection.scanFile(BaseActivity.this, toBeScannedStr, null, null);
                                    }
                                    //get data and upload form and manner

                                    UploadLogs uploadLogs = new UploadLogs(context, "logout");
                                    try
                                    {
                                        result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                                    }
                                    catch (Exception e)
                                    {
                                        e.printStackTrace();
                                    }

                                    //GetAndUploadFormaAnadMannerData();

                                }
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }

                    dialog.dismiss();
                }
            });
            dialog.show();
        }
    }

    private void GetAndUploadFormaAnadMannerData() {
        String dateString = "", start_time = "", total_miles = "", truck_id = "", trailer_id = "", remark = "", total_hrs = "", shipper, tripIdFromDb = "";

        Date date = null;
        String inputPattern = "dd-MM-yyyy";
        String outputPattern = "yyyy-MM-dd";
        String dbFormatedDate = "";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
        try {
            date = inputFormat.parse(dateSelected);
            dbFormatedDate = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        final Cursor cursor = dbLogs.getFormAndMannerData(dbFormatedDate);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                dateString = cursor.getString(cursor.getColumnIndex("start_date"));
                start_time = cursor.getString(cursor.getColumnIndex("trip_start_time"));
                total_miles = cursor.getString(cursor.getColumnIndex("total_miles"));
                truck_id = cursor.getString(cursor.getColumnIndex("tractor_id"));
                trailer_id = cursor.getString(cursor.getColumnIndex("trailer_id"));
                remark = cursor.getString(cursor.getColumnIndex("remarks"));
                total_hrs = cursor.getString(cursor.getColumnIndex("total_hours"));
                tripIdFromDb = cursor.getString(cursor.getColumnIndex("trip_id"));


            }
        }
        if (!"0".equals(SaveSharedPreference.getSignatureImagePath(BaseActivity.this)))
        {
            UploadFormAndManner formAndManner = new UploadFormAndManner(dateString, start_time, total_miles, truck_id, trailer_id, remark, total_hrs, "",tripIdFromDb);
            try
            {
                result = formAndManner.execute(UploadFormAndMannerAPI+SaveSharedPreference.getToken(BaseActivity.this)).get();
            }
            catch (ExecutionException e)
            {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        } else {
            if (pDialog != null) {
                pDialog.dismiss();
            }
            Toast.makeText(context, "You will have to the sign form and manner report before uploading it", Toast.LENGTH_SHORT).show();
            //ShowMessage("You will have to the sign form and manner report before uploading it", context);
        }

    }

    private class UploadFormAndManner extends AsyncTask<String, Void, String> {
        final String IMGUR_CLIENT_ID = "...";
        final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");
        OkHttpClient client = new OkHttpClient();
        String resp = "", date, start_time, total_miles, truck_id, trailer_id, remark, total_hrs, shipper, trip_id;
        Response response;


        public UploadFormAndManner(String date, String start_time, String total_miles, String truck_id, String trailer_id, String remark,
                                   String total_hrs, String shipper, String trip_id) {
            this.date = date;
            this.start_time = start_time;
            this.total_miles = total_miles;
            this.truck_id = truck_id;
            this.trailer_id = trailer_id;
            this.remark = remark;
            this.total_hrs = total_hrs;
            this.shipper = shipper;
            this.trip_id = trip_id;
        }

        protected void onPreExecute() {
            // rotateLoading.start();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params) {
            try {
                String sourceImageFile = SaveSharedPreference.getSignatureImagePath(BaseActivity.this);
                File sourceFile = new File(sourceImageFile);

                Log.d("TAG", "File...::::" + sourceFile + " : " + sourceFile.exists());

                final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/*");
                String filename = sourceImageFile.substring(sourceImageFile.lastIndexOf("/") + 1);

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
                if (!response.isSuccessful()) {
                    resp = response.body().string();
                    throw new IOException("Unexpected code" + response.toString());
                }
                resp = response.body().string();
                //return response.body().string();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(String getResponse) {
            if (!"".equals(resp)) {
                JSONObject json = null;
                try {
                    String msg = "";
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success")) {
                        if (pDialog != null) {
                            pDialog.dismiss();
                        }
                        //ShowMessage("Form and Manner Data uploaded successfully", context); //Amlan 27th Feb 0802PM
                        Toast.makeText(BaseActivity.this, "Form and Manner Data uploaded successfully", Toast.LENGTH_LONG).show();

                        //if(LogoutCounter==0)
                        //{
                            //++LogoutCounter;
                            ChangeStatusToOffdutyAndLogout();
                        //}

                    } else if (msg.equals("signature required"))
                    {
                        Toast.makeText(BaseActivity.this, "Signature required", Toast.LENGTH_LONG).show();
                        //ShowMessage("Signature required", context);
                    }
                    else
                    {
                        Toast.makeText(BaseActivity.this, msg, Toast.LENGTH_LONG).show();
                        //ShowMessage(msg, context);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else
            {
                Toast.makeText(BaseActivity.this, "Couldn't connect to the server, please check your internet connection and try again", Toast.LENGTH_LONG).show();
                //ShowMessage("Couldn't connect to the server, please check your internet connection and try again", context);
            }


            //  rotateLoading.stop();
        }
    }

    public void ShowMessage(String msg, Context context)
    {
        if (!BaseActivity.this.isFinishing())
        {
            AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.AppCompatAlertDialogStyle);
            builder.setTitle("The Tms");
            builder.setMessage(msg);
            builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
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


    public void InsertOffDutyStatusOnLogout() {
        SaveSharedPreference.SaveCurrentStatus(context, "Off Duty");
        //DriverStatusActivity.txtLabelCurrentStatus.setText("Off Duty");
        //SaveSharedPreference.SaveCurrentStatus(DriverStatusActivity.this, strName);
        getCurrentStatus = "1";
        trip_status_value = "8";
        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);
        InsertNewRecordForOFF();
    }

    public void InsertNewRecordForOFF() {
        float selectedTime1 = 0.0f;
        selectedTime1 = GetCurrentTime();
        System.out.println("bb selected time 1" + selectedTime1);
        String end_Date = GetCurrentDate()  ;

        driver_status_changed = "1";
        trip_status_changed = "1";

        String endDateForDB = GetCurrentDateForDB();
        String timeForDB = AddOneMinuteFor_Date_time_ColumnAndSend(GetCurrentTimeStringFormatForDB()) + ":00";

        String startTimeForDB = formatter.format(selectedTime1).replace(".", ":");
        startTimeForDB = startTimeForDB + ":00";
        String selectedStatus = SaveSharedPreference.getDriversSelectedStatus(context);
        String csvDbData = getCSVdbModelForInsert(selectedStatus,"","InsertNewOff","");
        String addedEndTime=AddOneMinuteAndSend( GetCurrentTimeStringFormat());


        boolean rc = dbLogs.insertNewTmsRecord333(SaveSharedPreference.retrieveCurrentStatus(context),
                GetCurrentDate(),
                formatter.format(selectedTime1),
                end_Date,
                addedEndTime,
                "" + SaveSharedPreference.getDayCount(BaseActivity.this),
                "" + SaveSharedPreference.getWeekCounter(context),
                "", "", endDateForDB + " " + timeForDB, GetCurrentDateForDB() + " " + startTimeForDB, total_engine_hrs, odometerFinalReading, state, city, csvDbData);

        if (rc == true) {

            dbLogs.updateSequenceValue();
            BaseActivity.this.runOnUiThread(new Runnable() {
                public void run() {
                    Toast.makeText(getApplicationContext(), SaveSharedPreference.retrieveCurrentStatus(context) + " Record Inserted", Toast.LENGTH_SHORT).show();
                }
            });

            dbLogs.insertIntoTmsRecordCopy333(SaveSharedPreference.retrieveCurrentStatus(context),
                    GetCurrentDate(),
                    formatter.format(selectedTime1),
                    end_Date,
                    addedEndTime,
                    "" + SaveSharedPreference.getDayCount(BaseActivity.this),
                    "" + SaveSharedPreference.getWeekCounter(context),
                    "", "", endDateForDB + " " + timeForDB, GetCurrentDateForDB() + " " + startTimeForDB, total_engine_hrs, odometerFinalReading, state, city, csvDbData);
        } else {
            Toast.makeText(getApplicationContext(), "Could not Insert Record", Toast.LENGTH_SHORT).show();
        }

        BaseActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                Toast.makeText(getApplicationContext(), "Tms New Record Added Successfully", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
       /* // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        //bluetoothIcon = menu.findItem(R.id.connect_bluetooth);
        connect_button = menu.findItem(R.id.action_connect);
        return true;*/

        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        this.menu = menu;
        //bluetoothIcon = menu.findItem(R.id.connect_bluetooth);
        //bluetoothIcon = menu.findItem(R.id.connect_bluetooth);
        connect_button = menu.findItem(R.id.action_connect);
        gps_indicator = menu.findItem(R.id.action_GPS);

        if (bluetoothConnected) {
            //connect_button.setTitle(R.string.bluetooth_connected_status);
            connect_button.setIcon(this.getResources().getDrawable(R.mipmap.ic_ble_final_round,null));
            this.invalidateOptionsMenu();
            supportInvalidateOptionsMenu();
        } else {
            //connect_button.setTitle(R.string.bluetooth_disconnected_status);

            //connect_button.setIcon(this.getResources().getDrawable(R.mipmap.ic_ble_disconnected_final_round,null));
            connect_button.setIcon(ContextCompat.getDrawable(this, R.mipmap.ic_ble_disconnected_final_round));
            this.invalidateOptionsMenu();
            supportInvalidateOptionsMenu();

        }
        if(numberOfSatellite > 4)
        {
            //gps_indicator.setIcon(this.getResources().getDrawable(R.mipmap.ic_gps_on_final_round,null));
            gps_indicator.setIcon(ContextCompat.getDrawable(this, R.mipmap.ic_gps_on_final_round));
           // this.invalidateOptionsMenu();
            supportInvalidateOptionsMenu();

        }else{
           // gps_indicator.setIcon(this.getResources().getDrawable(R.mipmap.ic_gps_off_final_round,null));
            gps_indicator.setIcon(ContextCompat.getDrawable(this, R.mipmap.ic_gps_off_final_round));
          //  this.invalidateOptionsMenu();
            supportInvalidateOptionsMenu();
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_connect) {
            connect_button = item;


            if (bluetoothConnected) {
                //connect_button.setTitle(R.string.bluetooth_connected_status);
                connect_button.setIcon(this.getResources().getDrawable(R.mipmap.ic_ble_final_round,null));
                this.invalidateOptionsMenu();
                supportInvalidateOptionsMenu();
            } else {
                //connect_button.setTitle(R.string.bluetooth_disconnected_status);
                connect_button.setIcon(this.getResources().getDrawable(R.mipmap.ic_ble_disconnected_final_round,null));
                this.invalidateOptionsMenu();
                supportInvalidateOptionsMenu();

            }
            /*else
            {
                disconnect();
            }*/
        }

        return super.onOptionsItemSelected(item);
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Log.e("TAG","onactivtyres= info =="+info);
        if (selectedDeviceType==2) {
            // Check which request we're responding to
            if (requestCode == REQUEST_BT_ENABLE) {
                // Make sure the request was successful
                if (resultCode == RESULT_OK) {
                    mEldManager.ScanForElds(bleScanCallbackList);
                } else {
                    bluetoothConnected = false;
                }
            }
        } else {
            switch (requestCode) {

                case REQUEST_CONNECT_DEVICE_INSECURE:
                    Log.e("TAG","myble  requestCode="+requestCode);
                    // When BluetoothDeviceListActivity returns with a bluetoothDevice to connect
                    if (resultCode == Activity.RESULT_OK) {

                        final String address = data.getExtras().getString(BluetoothDeviceListActivity.EXTRA_DEVICE_ADDRESS);
                        Thread connectThread = new Thread(new Runnable() {
                            @Override
                            public void run() {
                                connectDevice(address, 0);
                            }
                        });
                        connectThread.start();



                    }

                    break;
            }
        }
    }

    public float GetCurrentTime() {
        //long yourmilliseconds = System.currentTimeMillis();



        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "HH.mm";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }


        //Date resultdate = new Date(yourmilliseconds);
        return Float.valueOf(strNew);
    }

    public String GetCurrentTimeStringFormat() {
        /*long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat df = new SimpleDateFormat("HH.mm");
        if(BuildConfig.DEBUG)
        {
            System.out.println("Test BuildConfig.DEBUG"+BuildConfig.DEBUG);
        }
        else
        {
            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        }
        Date resultdate = new Date(yourmilliseconds);
        return df.format(resultdate);*/



        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "HH.mm";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }


        return strNew;
    }

    public String GetCurrentTimeStringFormatViewLogs(Context context) {
        /*long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat df = new SimpleDateFormat("HH.mm");
        if(BuildConfig.DEBUG)
        {
            System.out.println("Test BuildConfig.DEBUG"+BuildConfig.DEBUG);
        }
        else
        {
            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        }
        Date resultdate = new Date(yourmilliseconds);
        return df.format(resultdate);*/



        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "HH.mm";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }


        return strNew;
    }

    public String AddOneMinuteAndSend(String myTime){
        String newTime=null;
        try {
            SimpleDateFormat df = new SimpleDateFormat("HH.mm");
            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            Date d = df.parse(myTime);
            Calendar cal = Calendar.getInstance();
            cal.setTime(d);
            cal.add(Calendar.MINUTE, 1);
            newTime = df.format(cal.getTime());
        }catch (Exception e){

        }
        return newTime;
    }

    public String AddOneMinuteFor_Date_time_ColumnAndSend(String myTime){
        String newTime=null;
        try {
            SimpleDateFormat df = new SimpleDateFormat("HH:mm");
            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            Date d = df.parse(myTime);
            Calendar cal = Calendar.getInstance();
            cal.setTime(d);
            cal.add(Calendar.MINUTE, 1);
            newTime = df.format(cal.getTime());
        }catch (Exception e){

        }
        return newTime;
    }

    public String GetCurrentTimeStringFormatForDBwithseconds() {
        long currenttime = System.currentTimeMillis();
        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "HH:mm:ss";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;
        Date resultdate = new Date(currenttime);
        try {
            // dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(resultdate);
        } catch (Exception e) {
            e.printStackTrace();
        }


        return strNew;
    }




    public String GetCurrentTimeStringFormatForDB() {
        /*long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat df = new SimpleDateFormat("HH:mm");
        if(BuildConfig.DEBUG)
        {
            System.out.println("Test BuildConfig.DEBUG"+BuildConfig.DEBUG);
        }
        else
        {
            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        }
        Date resultdate = new Date(yourmilliseconds);
        return df.format(resultdate);*/




        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "HH:mm";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }


        return strNew;
    }

    public String GetCurrentTimeStringFormatForDBForUploadLogs(String purpose) {
        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "HH:mm";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;
        String strNew2 = null;

        if ("logout".equals(purpose)) {
            try {
                SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
                df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                Date d = df.parse(offlineDateTime);
                Calendar cal = Calendar.getInstance();
                cal.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                cal.setTime(d);
                cal.add(Calendar.MINUTE, 1);
                String newTime = df.format(cal.getTime());

                dateNew = inputFormatNew.parse(newTime);
                strNew = outputFormatNew.format(dateNew);

                //System.out.println("Added Time --> "+newTime);
                //return newTime;
            } catch (ParseException e) {
                System.out.println(" Parsing Exception");
            }
        } else {
            try {
                dateNew = inputFormatNew.parse(offlineDateTime);
                strNew = outputFormatNew.format(dateNew);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        return strNew;
    }

    public String GetCurrentDate() {
        /*long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
       // dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        if(BuildConfig.DEBUG)
        {
            System.out.println("Test BuildConfig.DEBUG"+BuildConfig.DEBUG);
        }
        else
        {
            dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        }
        Date resultdate = new Date(yourmilliseconds);
        return dateFormat.format(resultdate);*/



        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "dd-MM-yyyy";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }


        return strNew;
    }

    public String GetCurrentDateViewLogs(Context context) {
        /*long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
       // dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        if(BuildConfig.DEBUG)
        {
            System.out.println("Test BuildConfig.DEBUG"+BuildConfig.DEBUG);
        }
        else
        {
            dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        }
        Date resultdate = new Date(yourmilliseconds);
        return dateFormat.format(resultdate);*/




        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "dd-MM-yyyy";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }


        return strNew;
    }

    public String GetCurrentDateForDB() {
        /*long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
       // dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        if(BuildConfig.DEBUG)
        {
            System.out.println("Test BuildConfig.DEBUG"+BuildConfig.DEBUG);
        }
        else
        {
            dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        }
        Date resultdate = new Date(yourmilliseconds);
        return dateFormat.format(resultdate);*/



        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "yyyy-MM-dd";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return strNew;
    }

    public String GetCurrentDateForDBForDBForUploadLogs(String purpose) {
        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "yyyy-MM-dd";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        if ("logout".equals(purpose) && "23:59".equals(GetCurrentTimeStringFormatForDB())) {
            try {
                SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
                df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                Date d = df.parse(offlineDateTime);
                Calendar cal = Calendar.getInstance();
                cal.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                cal.setTime(d);
                cal.add(Calendar.MINUTE, 1);
                String newTime = df.format(cal.getTime());

                dateNew = inputFormatNew.parse(newTime);
                strNew = outputFormatNew.format(dateNew);

                //System.out.println("Added Time --> "+newTime);
                //return newTime;
            } catch (ParseException e) {
                System.out.println(" Parsing Exception");
            }
        } else {
            try {
                dateNew = inputFormatNew.parse(offlineDateTime);
                strNew = outputFormatNew.format(dateNew);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }


        return strNew;
    }

    public static String addMinute(String myTime, int number) {
        try {
            SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            Date d = df.parse(myTime);
            Calendar cal = Calendar.getInstance();
            cal.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            cal.setTime(d);
            cal.add(Calendar.MINUTE, number);
            String newTime = df.format(cal.getTime());
            System.out.println("Added Time --> " + newTime);
            return newTime;
        } catch (ParseException e) {
            System.out.println(" Parsing Exception");
        }
        return null;
    }


//    public String GetDateForDummyUpload(String date)
//    {
//        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//
//        Date date2 = null;
//        try {
//            date2 = dateFormat.parse(date);
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        System.out.println(date2);
//        return dateFormat.format(date2);
//    }
//    public String GetTimeForDummyUpload(String mytime)
//    {
//        SimpleDateFormat df = new SimpleDateFormat("HH:mm");
//        Date date3 = null;
//        try {
//            date3 = df.parse(mytime);
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return  df.format(date3);
//    }
//
//    public static String CalculatedDate()
//    {
//        Calendar cal = Calendar.getInstance();
//        SimpleDateFormat s = new SimpleDateFormat("dd-MM-yyyy");
//        cal.add(Calendar.DAY_OF_YEAR, - 14);// Current Cycle - 7 not calendar
//        return s.format(new Date(cal.getTimeInMillis()));
//    }

    public class ViewDialog {
        public void showDialog(Activity activity, String msg) {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_design);

            TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
            text.setText(msg);

            Button dialogButton = (Button) dialog.findViewById(R.id.btn_dialog);
            dialogButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    //mContext.recreate();
                }
            });
            dialog.show();
        }
    }


//    public class ViewBigDialog
//    {
//        public void showDialog(Activity activity, String msg)
//        {
//            final Dialog dialog = new Dialog(activity);
//            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//            dialog.setCancelable(false);
//            dialog.setContentView(R.layout.big_dialogue_design);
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
//                    dialog.dismiss();
//                    //mContext.recreate();
//                }
//            });
//            dialog.show();
//        }
//    }
//
//    public class ExemptionsinfoDialogue
//    {
//
//        public void showDialog(Activity activity, String msg)
//        {
//            final Dialog dialog = new Dialog(activity);
//            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//            dialog.setCancelable(false);
//            dialog.setContentView(R.layout.exemptions_info_dialogue);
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
//                    dialog.dismiss();
//                    //mContext.recreate();
//                }
//            });
//            dialog.show();
//
//        }
//    }


    public class MyMediaScanner implements
            MediaScannerConnection.MediaScannerConnectionClient {

        private MediaScannerConnection mSC;
        private File file;

        public MyMediaScanner(Context context, File file) {
            this.file = file;
            mSC = new MediaScannerConnection(context, this);
            mSC.connect();
        }

        @Override
        public void onMediaScannerConnected() {
            mSC.scanFile(file.getAbsolutePath(), null);
        }

        @Override
        public void onScanCompleted(String path, Uri uri) {
            mSC.disconnect();
        }
    }


   /* public class ViewDialogLicensePlate {

        public void showDialog(Activity activity, String msg) {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_license_plate);

            TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
            text.setText(msg);

            Button yesButton = (Button) dialog.findViewById(R.id.yes_btn);
            yesButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    Intent intent = new Intent(BaseActivity.this, DriverDetailsActivity.class);
                    startActivity(intent);
                    //mContext.recreate();
                }
            });

            Button noButton = (Button) dialog.findViewById(R.id.no_btn);
            noButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    disconnect();
                    Toast.makeText(BaseActivity.this, "Please try to connect to your device once again", Toast.LENGTH_SHORT).show();
                    //mContext.recreate();
                }
            });
            dialog.show();

        }
    }*/

    private class OkHttp extends AsyncTask<String, Void, String> { //Vin Check Call
        OkHttpClient client = new OkHttpClient();
        String vin;
        Response response;
        String msg = "", resp = "";

        public OkHttp(String vin) {
            this.vin = vin;
        }

        @Override
        protected String doInBackground(String... params) {
            RequestBody body = new FormBody.Builder()
                    .add("vin_no", vin)
                    .build();
            Request request = new Request.Builder()
                    .url(params[0]).post(body).build();
            try {
                response = client.newCall(request).execute();
                if (!response.isSuccessful()) {
                    resp = response.body().string();
                    if (bleProgressDialogue != null)
                        bleProgressDialogue.cancel();
                    throw new IOException("Unexpected code" + response.toString());
                }

                resp = response.body().string();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(String getResponse) {
            JSONObject json = null;
            if (!"".equals(resp)) {
                try {
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success") || msg.equals("Selected Truck is not assigned to the driver")) {
                        license_no = json.getString("license_no");
                        System.out.println("license_no ------> " + license_no);
                        SaveSharedPreference.saveLicensePlateNumber(context, license_no);
                        fuel_type = json.getString("fuel_type");
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();
                        if (!BaseActivity.this.isFinishing())
                        {
                            if ("fromList".equals(calledFrom))
                            {
                                if (!BaseActivity.this.isFinishing())
                                {
                                    new MaterialDialog.Builder(BaseActivity.this)
                                            .content(license_no + " Is this your License Plate ?")
                                            .positiveText("OK")
                                            .onPositive(new MaterialDialog.SingleButtonCallback() {
                                                @Override
                                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                                    Intent intent = new Intent(BaseActivity.this, DriverDetailsActivity.class);
                                                    startActivity(intent);
                                                }
                                            })
                                            .show();
                                }
                            }
                        }

                    /*ViewDialogLicensePlate dialogLicensePlate = new ViewDialogLicensePlate();
                    dialogLicensePlate.showDialog(BaseActivity.this, license_no+" Is this your License Plate ?");*/

                        String truckId_fromServer = json.getString("truck_id");
                        String unit_no_fromServer = json.getString("unit_no");
                        SaveSharedPreference.SaveTractorId(BaseActivity.this, truckId_fromServer);
                        //   SaveSharedPreference.SaveTractorNo(BaseActivity.this, unit_no_fromServer);
                        SaveSharedPreference.saveVinNumber(context, vin);

                    } else if (msg.equals("no truck available with provided vin no"))
                    {
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();

                        VinNumberTv.setText("VIN - " + vin);
                        SaveSharedPreference.saveVinNumber(context, vin);

                        if ("fromList".equals(calledFrom))
                        {
                            if (!BaseActivity.this.isFinishing())
                            {
                                new MaterialDialog.Builder(BaseActivity.this)
                                        .content("No truck available with provided vin no, please add a truck on next page")
                                        .positiveText("OK")
                                        .onPositive(new MaterialDialog.SingleButtonCallback() {
                                            @Override
                                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                                Intent intent = new Intent(BaseActivity.this, DriverDetailsActivity.class);
                                                startActivity(intent);
                                            }
                                        })
                                        .show();
                            }
                        }
                        SaveSharedPreference.SaveTractorNo(context, "0");
                    } else if (msg.equals("The token has been blacklisted"))
                    {
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();

                        VinNumberTv.setText("VIN - " + vin);
                        SaveSharedPreference.saveVinNumber(context, vin);

                        if (!BaseActivity.this.isFinishing())
                        {
                            new MaterialDialog.Builder(BaseActivity.this)
                                    .content("UnAuthorized access, Please try logging in once again")
                                    .positiveText("OK")
                                    .show();
                        }


                    }
                    else
                    {
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();
                        if (!BaseActivity.this.isFinishing())
                        {
                            new MaterialDialog.Builder(BaseActivity.this)
                                    .content(msg)
                                    .positiveText("OK")
                                    .show();
                        }

                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            else
            {
                if (bleProgressDialogue != null)
                    bleProgressDialogue.cancel();
                if (!BaseActivity.this.isFinishing()) {
                    new MaterialDialog.Builder(BaseActivity.this)
                            .content("Please check your internet connection and try again")
                            .positiveText("OK")
                            .show();
                }
            }
        }
    }


//    public void GenerateTripId() {
//        Calendar c = Calendar.getInstance();
//        System.out.println("Current time => " + c.getTime());
//
//        SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
//        trip_id = SaveSharedPreference.getCompanyID(BaseActivity.this) + SaveSharedPreference.getDriverID(BaseActivity.this) + df.format(c.getTime());
//        SaveSharedPreference.SaveTripId(BaseActivity.this, trip_id);
//        //Toast.makeText(this, formattedDate, Toast.LENGTH_SHORT).show();
//        //System.out.println("formattedDate --> "+formattedDate);
//    }

    public class UploadLogs extends AsyncTask<String, Void, String> {
        OkHttpClient client = new OkHttpClient();
        String resp, purpose;
        Response response;
        Context context;
        String errorId = "";

        public UploadLogs(Context context, String purpose) {
            this.context = context;
            this.purpose = purpose;
        }

        protected void onPreExecute() {
            hoursOfDrivenTime = DriverStatusActivity.txtDriving.getText().toString();
            hoursOfNotDrivenTime = DriverStatusActivity.txtDriverShift.getText().toString();
            weeklyDrivenHours = DriverStatusActivity.txtCycleStatus.getText().toString();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {

            String selectedStatus = SaveSharedPreference.getDriversSelectedStatus(context);


            if(selectedStatus.trim().equals(TMSConstant.DriversStatus.OFF_DUTY))
            {
                if (onetimelogCounter<3 || SaveSharedPreference.getStatusChanged(context)==true)
                {
                    offDutyStatusSelectedCounterForUpload=false;
                }
            }else if(selectedStatus.trim().equals(TMSConstant.DriversStatus.SLEEPER_BIRTH))
            {
                if (onetimelogCounter<3 || SaveSharedPreference.getStatusChanged(context)==true)
                {
                    offDutyStatusSelectedCounterForUpload=false;
                }
            }else if(selectedStatus.trim().equals(TMSConstant.DriversStatus.HR34_RESTART))
            {
                if (onetimelogCounter<3 || SaveSharedPreference.getStatusChanged(context)==true)
                {
                    offDutyStatusSelectedCounterForUpload=false;
                }
            }
            else{
                offDutyStatusSelectedCounterForUpload = false;
                onetimelogCounter=0;
            }

            if(offDutyStatusSelectedCounterForUpload==false  ) {
                offDutyStatusSelectedCounterForUpload = true;
                onetimelogCounter++;


               // getEngine_speed = engine_speed;
                getEngine_speed=String.valueOf(finalSpeed);
                getTotal_distance_travelled = total_distance_travelled;


                //getTotal_distance_travelled = total_distance_travelled;
               // getTotal_engine_hrs = total_engine_hrs;

                if (trip_id == null || trip_id.isEmpty()) {
                    trip_id = "0";
                }

                if (loginFlag == 2) {
                    bluetoothConnectedStatus = "4";
                }

                if (bluetoothConnected) {
                    bluetoothConnectedStatus = "0";
                }

                String company_id = SaveSharedPreference.getCompanyID(context);
                if (company_id == null || company_id.isEmpty()) {
                    company_id = "0";
                }

                String truck_id = SaveSharedPreference.getTractorID(context);
                if (truck_id == null || truck_id.isEmpty()) {
                    truck_id = "0";
                }

                String trailer_id = SaveSharedPreference.getSelectedTrailer(context);
                if (trailer_id == null || trailer_id.isEmpty()) {
                    trailer_id = "0";
                }

                String co_driver_id = SaveSharedPreference.getCoDriverId(context);
                if (co_driver_id == null || co_driver_id.isEmpty()) {
                    co_driver_id = "0";
                }

                if (trailer_unit_no == null || trailer_unit_no.isEmpty()) {
                    trailer_unit_no = "0";
                }

                if (fuel_type == null || fuel_type.isEmpty()) {
                    fuel_type = "0";
                }

                String driver_id = SaveSharedPreference.getDriverID(context);
                if (driver_id == null || driver_id.isEmpty()) {
                    driver_id = "0";
                }

                String driver_no = SaveSharedPreference.getDriverNo(context);
                if (driver_no == null || driver_no.isEmpty()) {
                    driver_no = "0";
                }

                String driver_name = SaveSharedPreference.getDriverName(context);
                if (driver_name == null || driver_name.isEmpty()) {
                    driver_name = "0";
                }

                String timezone_id = SaveSharedPreference.getTimeZobeID(context);
                if (timezone_id == null || timezone_id.isEmpty()) {
                    timezone_id = "0";
                }

                if (getTotal_distance_travelled == null || getTotal_distance_travelled.isEmpty()) {
                    getTotal_distance_travelled = "0";
                }

                if (start_trip == null || start_trip.isEmpty()) {
                    start_trip = "0"; //start_trip == null || start_trip.isEmpty()
                }

                if (end_trip == null || end_trip.isEmpty()) {
                    end_trip = "0";
                }

                if (getCurrentStatus == null || getCurrentStatus.isEmpty()) {
                    getCurrentStatus = "1";
                }

                if (driver_status_changed == null || driver_status_changed.isEmpty()) {
                    driver_status_changed = "0";
                }

                if (trip_status_value == null || trip_status_value.isEmpty()) {
                    trip_status_value = "0";
                }

                if (trip_status_changed == null || trip_status_changed.isEmpty()) {
                    trip_status_changed = "0";
                }

                if (getTotal_engine_hrs == null || getTotal_engine_hrs.isEmpty() ) {
                    getTotal_engine_hrs = "0";
                }

                if (getEngine_speed == null || getEngine_speed.isEmpty() ) {
                    getEngine_speed = "0";
                }

                if (city == null || city.isEmpty()) {
                    city = "-";
                }

                if (state == null || state.isEmpty()) {
                    state = "-";
                }
                String cal_distnace = CheckLatLonDistanceEveryMinute();
                if(cal_distnace ==null){
                    cal_distnace="-";
                }

                BigDecimal dm = new BigDecimal(cal_distnace);


                double diff =  Double.parseDouble( getOdoMeterReading) - Double.parseDouble(odometerFinalReading);

                if(diff>0){
                    odometerFinalReading=getOdoMeterReading;

                }else{
                    Log.e("TAG","ODO Distance ="+dm.doubleValue());
                    odometerFinalReading=String.valueOf(String.format("%.2f",(Double.parseDouble(odometerFinalReading))+dm.doubleValue()));
                    Log.e("TAG","ODO Distance odometerFinalReading ="+odometerFinalReading);

//                    BigDecimal finOdo = new BigDecimal(odometerFinalReading);
//                    miles_today= miles_today+(finOdo.doubleValue() - CustomApplication.enteredOdometerValue);


                }



                if (Float.valueOf(odometerFinalReading) <= 0.0) {
                    final Cursor cursor = dbLogs.getOdometerValuaFromDB();
                    if (cursor != null) {
                        while (cursor.moveToNext()) {
                            odometerFinalReading = cursor.getString(cursor.getColumnIndex("current_odometer_reading"));
                        }
                        cursor.close();
                        if(Float.valueOf(odometerFinalReading) <= 0.0)
                        {
                            odometerFinalReading=String.valueOf(CustomApplication.enteredOdometerValue);
                        }
                    }
                } else {
                    dbLogs.updateOdometerReading(1, odometerFinalReading);
                }


                if (SaveSharedPreference.getOldTripDistance(context) == 0)
                {
                    startVehilcleDistance = Float.valueOf(odometerFinalReading);;
                    DriverStatusActivity.tripValueInfloat =  Float.valueOf(odometerFinalReading);;
                }
                else
                {
                    DriverStatusActivity.tripValueInfloat = SaveSharedPreference.getOldTripDistance(context);
                }


                endTripValueInFloat =  Float.valueOf(odometerFinalReading);
                double subtraction = (endTripValueInFloat - startVehilcleDistance);
                miles_today =(double) SaveSharedPreference.getMilestoday(context);
                Log.e("mylog","mylog previeous before adding miles ="+miles_today);
               float  added_miles = Float.valueOf(String.format("%.1f",((miles_today)+dm.doubleValue())));
//                double cons=0.10850333165105;
//               double  added_miles =miles_today+cons;


                miles_today = (double) (added_miles );
                Log.e("mylog","mylog added miles ="+miles_today);
                SaveSharedPreference.SaveMilesForToday(context, (float)miles_today);
                trip_miles = (double) (subtraction );



                System.out.println("From Base Activity --> hosErrorId = " + hosErrorId);
                //hosErrorId = SaveSharedPreference.getAllTheErrors(context);

                errorId = hosErrorId;

                //List<String> list = Arrays.asList(hosErrorId.split(","));
                List<String> list = new ArrayList<String>(Arrays.asList(errorId.split(",")));
                if (list.contains("1") && (!SaveSharedPreference.getFourteenSixteenHoursErrorStatus(context))) {
                    System.out.println("From Base Activity --> hosErrorId = 1 " + errorId);
                } else {
                    while (list.remove("1")) ;
                    errorId = FormatErrorString(list);
                }

                if (list.contains("2") && (!SaveSharedPreference.getSixtySevntyHourError(context))) {
                    System.out.println("From Base Activity --> hosErrorId = 2 " + errorId);
                } else {
                    while (list.remove("2")) ;
                    errorId = FormatErrorString(list);
                }

                if (list.contains("3") && (!SaveSharedPreference.getSevenEightDaysError(context))) {
                    System.out.println("From Base Activity --> hosErrorId = 3 " + errorId);
                } else {
                    while (list.remove("3")) ;
                    errorId = FormatErrorString(list);
                }

                if (list.contains("4") && (!SaveSharedPreference.getThirtyMinuteBreakError(context))) {
                    System.out.println("From Base Activity --> hosErrorId = 4 " + errorId);
                } else {
                    while (list.remove("4")) ;
                    errorId = FormatErrorString(list);
                }

                if (list.contains("5") && (!SaveSharedPreference.getDrivingOverElevenHours(context))) {
                    System.out.println("From Base Activity --> hosErrorId = 5 " + errorId);
                } else {
                    while (list.remove("5")) ;
                    errorId = FormatErrorString(list);
                }

                if (hosErrorId == null || hosErrorId.isEmpty() || "".equals(hosErrorId) || ",".equals(hosErrorId)) {
                    hosErrorId = "0";
                }

                if (errorId == null || errorId.isEmpty() || "".equals(errorId) || ",".equals(errorId)) {
                    errorId = "0";
                }
            /*else
            {
                hosErrorId = "0";
                System.out.println("From Base Activity --->made hosErrorId 0");
            }*/




                //String fin_dist=String.format("%.4f",cal_distnace);
                Log.e("TAG","my cal_distnace_normal"+cal_distnace);
                locationInfoModel.setLon(CustomApplication.getInstance().getLogitude());
                locationInfoModel.setLat(CustomApplication.getInstance().getLatitude());
                locationInfoModel.setCity_name(city);
                locationInfoModel.setState_name(state);
                SaveSharedPreference.saveLocationInfoModel(context, locationInfoModel);


                DriverStatusActivity.hoursOfDrivingInHours = hoursOfDriving / 60;
                DriverStatusActivity.hoursOfDrivingInMinutes = hoursOfDriving % 60;
                DriverStatusActivity.hoursOfNotDrivingInHours = hoursOfNotDriving / 60;
                DriverStatusActivity.hoursOfNotDrivingInMinutes = hoursOfNotDriving % 60;

                //for -negative time makes it zero
                if (DriverStatusActivity.hoursOfDrivingInHours < 0) {
                    DriverStatusActivity.hoursOfDrivingInHours = 0;
                }
                if (DriverStatusActivity.hoursOfDrivingInMinutes < 0) {
                    DriverStatusActivity.hoursOfDrivingInMinutes = 0;
                }
                if (DriverStatusActivity.hoursOfNotDrivingInHours < 0) {
                    DriverStatusActivity.hoursOfNotDrivingInHours = 0;
                }
                if (DriverStatusActivity.hoursOfNotDrivingInMinutes < 0) {
                    DriverStatusActivity.hoursOfNotDrivingInMinutes = 0;
                }

                curretMileFixedVar = currentmiles;
                SaveSharedPreference.SavecurretMileFixedVariable(context, curretMileFixedVar);

                RequestBody body = new FormBody.Builder()
                        .add("trip_id[]", trip_id)
                        .add("company_id[]", company_id)
                        .add("truck_id[]", truck_id)
                        .add("truck_unit_no[]", SaveSharedPreference.getTruckUnitNo(BaseActivity.this))
                        .add("trailer_id[]", trailer_id)
                        .add("trailer_unit_no[]", trailer_unit_no)
                        .add("fuel_type[]", fuel_type)
                        .add("driver_id[]", driver_id)
                        .add("driver_no[]", driver_no)
                        .add("driver_name[]", driver_name)
                        .add("hos_errors_id[]", errorId)
                        .add("timezone_id[]", timezone_id)
                        .add("co_driver_id[]", co_driver_id)
                        .add("time[]", GetCurrentDateForDBForDBForUploadLogs(purpose) + " " + GetCurrentTimeStringFormatForDBForUploadLogs(purpose) + ":00")
                        //.add("latitude[]", "" + latitude)
                        .add("latitude[]", "" + CustomApplication.getInstance().getLatitude())
                        //.add("longitude[]", "" + longitude)
                        .add("longitude[]", "" + CustomApplication.getInstance().getLogitude())
                        .add("odometer_reading[]", odometerFinalReading)
                        .add("distance[]", "" + cal_distnace)//only difference between prev dist and current dist
                        .add("trip_miles[]", String.format("%.2f", trip_miles))
                        .add("miles_today[]", String.format("%.2f", miles_today))
                        .add("city[]", city)
                        .add("state[]", state)
                        .add("start_trip[]", start_trip)
                        .add("end_trip[]", end_trip)
                        .add("driver_status[]", getCurrentStatus)//driver_status_shipper_reciever[]*:{0} // Sandeep
                        .add("driver_status_changed[]", driver_status_changed)//by default zero only 1 when driver status changes
                        .add("trip_status[]", trip_status_value)// acc to pic on evernote
                        .add("trip_status_changed[]", trip_status_changed)// by default zero only 1 when activity changes
                        //.add("co_driver_id[]","0")// to added co_driver_id[]: {2}(Co driver id from driver details page)
                        .add("malfunction_diagnostics_code_id[]", SPN)// from eld
                        .add("start_time_hr[]", "17:21") //started trip
                        .add("unidentified_record[]", "0")
                        .add("eld_malfunction[]", "0")// by default zero if any malfunction in eld it will be 1
                        .add("exempt_driver_status[]", exemptionSelected)//exemption by driver
                        .add("engine_hrs[]", getTotal_engine_hrs)
                        .add("speed[]", getEngine_speed)
                        //.add("hos_d[]", "" + DriverStatusActivity.hoursOfDrivingInHours + ":" + DriverStatusActivity.hoursOfDrivingInMinutes)// hours of driving status in hours
                        .add("hos_d[]", hoursOfDrivenTime)
                        //.add("hos_nd[]", DriverStatusActivity.hoursOfNotDrivingInHours + ":" + DriverStatusActivity.hoursOfNotDrivingInMinutes)//any other status other than driving in hours
                        .add("hos_nd[]", hoursOfNotDrivenTime)
                        .add("hos_remaining[]", "0")
                        .add("prev_distance[]", "" + String.valueOf(previousMiles) + "," + String.valueOf(currentmiles))
                        .add("hos_w[]", weeklyDrivenHours)
                        .add("eld_device_number[]", SaveSharedPreference.getDeviceEldId(context))
                        .add("mobile_device_name[]", manufacturer + " " + model + " " + version + " " + versionRelease)
                        .add("mobile_device_version[]", ""+versionName)
                        .add("bt_connected[]", bluetoothConnectedStatus)
                        .add("engine_power_up[]", enginePowerStatus)

//
//            *//**//*driver_status_shipper_reciever[]*:{}
//            hos_remaining[]*:{2} // remaining shifthours (14 hrs)
//            new_driver_status[]:{3}// edit logs part blank by default
//            new_trip_status[]:{2}// edit logs part blank by default
//            new_driver_status_approve[]:{0/1} // value zero always
//            new_trip_status_approve[]:{0/1} // value zero always
//            fuel_seller[]:{ Petro }// dummy text
//            fueling_location[]:{ indiana, IN } // fuel address from fueling popup
//            gallons_purchased[]:{100} // from fueling popup
//            fuel_type[]:{ SpecialDiesel }
//            equipment_fueled[]:{Vehicle} // forget
//            price_per_gallon[]:{123}
//            driver_status_changed[]:{0/1} // From Edit Logs
//            trip_status_changed[]:{0/1}*//**//* // From Edit Logs
                        .build();


                // RequestBody  body= prepareUploadRequest();

                System.out.println("bh request body==>" + body);
                //Request request = new Request.Builder().url(params[0]).post(body).build();
                try {
//                response = client.newCall(request).execute();
//                if (!response.isSuccessful())
//                {
//                    resp = response.body().string();
//                    throw new IOException("Unexpected code" + response.toString());
//                }
//                resp = response.body().string();
                    run(body, params[0]);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return null;
        }

        public void run(RequestBody body, String... params) throws Exception {
            Request request = new Request.Builder().url(params[0]).post(body).build();

            //Request request = new Request.Builder().url(params[0]).post(body).build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e)
                {
                    uploadLogsSuccessStatus = false;
                    prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                    AfterResponseConditionCheck(context, errorId);
                    e.printStackTrace();
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException
                {
                    if (!response.isSuccessful())
                    {
                        uploadLogsSuccessStatus = false;
                        prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDBwithseconds());
                        AfterResponseConditionCheck(context, errorId);
                        response.close();//After Covid19
                        //throw new IOException("Unexpected code " + response);//Before Covid19
                    }
                    else
                    {
                        enginePowerStatus = "0";
                        AfterResponseConditionCheck(context, errorId);
                    }

                    /*Headers responseHeaders = response.headers();
                    for (int i = 0, size = responseHeaders.size(); i < size; i++)
                    {
                        //System.out.println(responseHeaders.name(i) + ": " + responseHeaders.value(i));
                    }

                    System.out.println(response.body().string());*/
                }
            });
        }

        protected void onPostExecute(String getResponse) {
            System.out.println("On post execute --> " + resp);
            //if (getResponse.equals(null))
            //System.out.println("Adding new Record -----> ");
            //persistTmsRecord();

            if (pDialog != null) {
                pDialog.dismiss();
            }



            if ("logout".equals(purpose)) {
                GetAndUploadFormaAnadMannerData();
            }

        }
    }

    private final Runnable readRun = new Runnable() {
        public void run() {
            receiveDataFromBT(bluetoothSocket);
        }
    };
    public static Thread readThread;


    public BluetoothSocket connectDevice(String address, int i) {
        // Get the BluetoothDevice object


        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (bluetoothSocket != null) {

                    if (!BaseActivity.this.isFinishing())
                    {
                        showBLEprogressDialoge("Connecting to device...", context);
                    }
                    else
                    {
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();
                    }
                }

            }
        });


        vinCounter = 0;
        BluetoothDevice bluetoothDevice = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(address);
        connected = false;
        if(bluetoothSocket!=null)
        {
            try {
                bluetoothSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            bluetoothSocket=null;
        }
        try {
            bluetoothSocket = bluetoothDevice.createRfcommSocketToServiceRecord(sppUUID);
            bluetoothSocket.connect();

            this.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    if (bluetoothSocket != null) {
                        if (!BaseActivity.this.isFinishing())
                        {
                            showBLEprogressDialoge("Fetching license no. Please Wait... ", context);
                        }
                        else
                        {
                            if (bleProgressDialogue != null)
                                bleProgressDialogue.cancel();
                        }
                    }


                    if ("".equals(vin.trim()) || vin.trim().isEmpty() || vin == null) {
                        if (vinalerttimer == null) {
                            System.out.println("bh vinalerttimer started.");
                            vinalerttimer = new AskManuallyEnterVindiogueTimer(60000, 1000, context, false); // to be changed
                            vinalerttimer.start();
                        }
                    } else {
                        if (vinalerttimer != null) {
                            vinalerttimer.cancel();
                        }
                    }


                    //bleProgressDialogue.cancel();
                    Toast.makeText(getApplicationContext(), "Connected!", Toast.LENGTH_SHORT).show();
                    if (DriverStatusActivity.viewInitialized) {
                        // DriverStatusActivity.banner.setVisibility(View.GONE);

                        lowerBanner.setVisibility(View.GONE);


                        //bannerButton.setText("Connected");
                        //bannerButton.setTextColor(Color.GREEN);
                        //bannerButton.setVisibility(View.GONE);
                    }
                    if (connect_button != null) connect_button.setTitle("Connected");
                    btConnected = true;
                    newData.put("Frames", "-");

                    //updateLabels();
                }
            });
            connected = true;

            //bluetoothIcon.setIcon(R.drawable.bluetooth_connected);
            init_j1939();
            init_j1708();
            init_unidentifiedLogs();
            //uploadData();
            if (readThread != null && readThread.isAlive()) {
                readThread.interrupt();
                while (readThread.isAlive()) Thread.yield();
            } else {
                readThread = new Thread(readRun);
                readThread.setPriority(4);
                readThread.start();
            }
        } catch (Exception ioex) {
            Log.e(TAG, "", ioex);
        }

        if (!connected) {
            //System.out.println("bh inside    if (!connected) BLE i=" + i);
            if (i < 100)
            {
                connectDevice(address, i + 1);
                // bluetoothDisconnectedFlag=false;
                //System.out.println("bh inside    if (!connected) BLE address=" + address);
            }

            else {

                this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        if (connect_button != null) connect_button.setTitle("Disconnected");
                        btConnected = false;
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();
                        Toast.makeText(getApplicationContext(), "Bluetooth connection error, try again", Toast.LENGTH_SHORT).show();
                        disconnect();

                    }
                });
            }
        }

        return (bluetoothSocket);
    }

    public BluetoothSocket connectDeviceNew(String address, int i) {


        vinCounter = 0;
        BluetoothDevice bluetoothDevice = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(address);
        connected = false;
        try {
            if(bluetoothSocket!=null){
                bluetoothSocket.close();
                bluetoothSocket=null;
            }

            bluetoothSocket = bluetoothDevice.createRfcommSocketToServiceRecord(sppUUID);
            bluetoothSocket.connect();

            this.runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    if (bluetoothSocket != null)
                    {
                        if (!BaseActivity.this.isFinishing())
                        {
                            showBLEprogressDialoge("Fetching license no. Please Wait... ", context);
                        }
                        else
                        {
                            if (bleProgressDialogue != null)
                                bleProgressDialogue.cancel();
                        }
                    }

                    //bleProgressDialogue.cancel();
                    Toast.makeText(getApplicationContext(), "Connected!", Toast.LENGTH_SHORT).show();
                    // DriverStatusActivity.banner.setVisibility(View.GONE);
                    lowerBanner.setVisibility(View.GONE);


                    if (connect_button != null) connect_button.setTitle("Connected");
                    btConnected = true;
                    newData.put("Frames", "-");
                    Toast.makeText(getApplicationContext(), "Connected...", Toast.LENGTH_SHORT).show();

                }
            });
            connected = true;

            //bluetoothIcon.setIcon(R.drawable.bluetooth_connected);
            init_j1939();
            init_j1708();
            init_unidentifiedLogs();
            //uploadData();
            if (readThread != null && readThread.isAlive()) {
                readThread.interrupt();
                while (readThread.isAlive()) Thread.yield();
            } else {
                readThread = new Thread(readRun);
                readThread.setPriority(4);
                readThread.start();
            }
        } catch (Exception ioex) {
            Log.e(TAG, "", ioex);
        }

        if (connected==false) {
            //System.out.println("bh inside    if (!connected) BLE i=" + i);
            if (i < 100) {
                connectDeviceNew(address, i + 1);
                // bluetoothDisconnectedFlag=false;
                //System.out.println("bh inside    if (!connected) BLE address=" + address);
            } else {

                this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (connect_button != null) connect_button.setTitle("Disconnected");
                        btConnected = false;

                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();

                        Toast.makeText(getApplicationContext(), "Bluetooth connection error, try again", Toast.LENGTH_SHORT).show();
                        disconnect();
                    }
                });
            }
        }

        return (bluetoothSocket);
    }

    private void init_unidentifiedLogs() {
        String driveridfromserver = SaveSharedPreference.getDriverIdfromServer(context);
        System.out.println("my base driver id from server=" + driveridfromserver);
        if (!driveridfromserver.equals("0")) {

            if (btConnected == true) {
                if (bluetoothConnected) {
                    sendCommand(driverLogin(driveridfromserver));
                    sendCommand(requestNumberOfRecords());
                    Timer timer = new Timer();
                    timer.schedule(new RequestForUnidentifiedLgsTimer(), 3000, 3000);
                }
            }
        }
    }



    private void reconnect() {
        System.out.println("bh inside recnnect BLE");
        readThread = null;
        if (bluetoothSocket != null) {
            String address = bluetoothSocket.getRemoteDevice().getAddress();
            connected = false;
            try {
                bluetoothSocket.close();
            } catch (IOException e) { /* That's really too bad. */ }
            connectDevice(address, 1);
        } else {
            runOnUiThread(new Runnable() {
                @Override
                public void run()
                {
                    if (bleProgressDialogue != null)
                        bleProgressDialogue.cancel();

                    Toast.makeText(getApplicationContext(), "Bluetooth connection lost. Please reconnect.", Toast.LENGTH_LONG).show();
                }
            });
        }
    }


    public void disconnect() {
        try {
            if (readThread != null) {
                readThread.interrupt();

            }
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
                bluetoothSocket = null;
                if (CurrentStatusActivityGreen.getInstance() != null) {
                    CurrentStatusActivityGreen.getInstance().finish();
                }

                mEldManager.DisconnectEld();
                //bluetoothIcon.setIcon(getResources().getDrawable(R.drawable.bluetooth_icon_new));
            }
        } catch (IOException e) {
            /* We don't really care about the reconnect exceptions */
            Log.e(TAG, "In reconnect", e);
        }
        connected = false;
        if (connect_button != null)
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    connect_button.setTitle("Disconnected");
                }
            });
        btConnected = false;


    }

    public void disconnectOnClick(Context context) {
        try {
            if (readThread != null) readThread.interrupt();
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
                bluetoothSocket = null;
                if (CurrentStatusActivityGreen.getInstance() != null) {
                    CurrentStatusActivityGreen.getInstance().finish();
                }

                //bluetoothIcon.setIcon(getResources().getDrawable(R.drawable.bluetooth_icon_new));
            }
        } catch (IOException e) {
            /* We don't really care about the reconnect exceptions */
            Log.e(TAG, "In reconnect", e);
        }
        connected = false;
        if (connect_button != null)
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    connect_button.setTitle("Disconnected");
                }
            });

        btConnected = false;
    }



    private void receiveDataFromBT(BluetoothSocket socket) {
        try {
            if (socket == null) {
                return;
            }

            InputStream inputStream = socket.getInputStream();

            while (true) {
                try {
                    if (Thread.interrupted()) {
                        inputStream.close();
                        return;
                    }
                    // Read from the InputStream
                    if (inputStream != null && socket != null) {
                        buf_len = inputStream.read(buffer);
                    }
                    Thread.sleep(1);

                    if (buf_len == -1) {
                        inputStream.close();
                        break;
                    }

                    //TRUMP


                    //sendCommand(requestPGNJ1939((byte)0, 65260));
                    //sendCommand(requestPGNJ1939((byte)0, 65254));
                    //sendCommand(requestPGNJ1939((byte)0, 65267));
                    //sendCommand(requestPGNJ1939((byte)0, 65217));
                    //sendCommand(requestPGNJ1939((byte)0, 65253));
                    // requestPGNJ1939((byte)0,65260);

                    parseMessage(buffer, buf_len);

                } catch (IOException e) {
                    if (Thread.interrupted()) {
                        inputStream.close();
                        return;
                    }
                    reconnect();
                    break;
                } catch (InterruptedException e) {
                    inputStream.close();
                    Log.e(TAG, "Interrupted read", e);
                    return;
                }
            }

        } catch (IOException e) {
            Log.e(TAG, "", e);
        }
    }

    private void parseMessage(byte[] buf, int len) {
        for (int i = 0; i < len; i++) {
            processCharFromBus(buf[i]);
        }
    }

    private void processCharFromBus(byte val) {
        try {
            //Is it the start of the message?
            if (val == RS232_FLAG) {
                isInvalid = false;
                isStuffed = false;
                m_size = -1;
                m_count = 0;
            } else if (!isInvalid) {
                if (val == RS232_ESCAPE) {
                    isStuffed = true;
                } else {
                    //If previous byte was an escape, then decode current byte
                    if (isStuffed) {
                        isStuffed = false;
                        if (val == RS232_ESCAPE_FLAG) {
                            val = RS232_FLAG;
                        } else if (val == RS232_ESCAPE_ESCAPE) {
                            val = RS232_ESCAPE;
                        } else {
                            isInvalid = true;
                            // Invalid byte after escape, must abort
                            return;
                        }
                    }
                    //At this point data is always un-stuffed
                    if (m_count < m_buffer.length) {
                        m_buffer[m_count] = val;
                        m_count++;
                    } else {
                        //Full buffer
                    }

                    //At 2 bytes, we have enough info to calculate a real message length
                    if (m_count == 2) {
                        m_size = ((m_buffer[0] << 8) | m_buffer[1]) + 2;
                    }

                    //Have we received the entire message? If so, is it valid?
                    if (m_count == m_size && val == cksum(m_buffer, m_count - 1)) {
                        m_count--; //Ignore the checksum at the end of the message
                        processPacket(m_buffer);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e.getStackTrace()[0]);
        }
    }

    void msgs_gps(byte[] buf, int len) {

        /*Declaration*/
        Integer cnt;
        double lat, lon;


        //lat

        //lat = msbbufto24(buf);
        lat = ((buf[0] & 0xFF) << 8) | ((buf[1] & 0xFF) << 8) | (buf[2] & 0xFF);
        lat = lat / 10000;
        lat = lat + buf[2];

        //lon = msbbufto24(buf);
        lon = ((buf[0] & 0xFF) << 8) | ((buf[1] & 0xFF) << 8) | (buf[2] & 0xFF);
        lon = lon / 10000;
        lon = lon + buf[8];
        //System.out.println(String.format("Lat: %02d %06f %01c   Lon: %03d %06f %01c   SVs: %02d\n",buf[1], lat, buf[6], buf[7], lon, buf[12], buf[13]));
        //System.out.println("Lat "+lat + " Long "+lon);
        //latitude = Double.toString(lat);
        //longitude = Double.toString(lon);
        //System.out.println("latitude --> "+latitude);
        //System.out.println("longitude --> "+longitude);

        newData.put("Latitude", Double.toString(lat));
        newData.put("Longitude", Double.toString(lon));
        //System.out.println("Lat: %02d %06f %01c   Lon: %03d %06f %01c   SVs: %02d\n", buf[1], lat, buf[6], buf[7], lon, buf[12], buf[13]);
///////////////////////////////////////////////////////////////////////////
//Bhargav test
/*
    *//* convert decimal to floating point *//*
        byte buff = buf[3];
        byte[] mybuff={buff};
        lat = msbbufto24(mybuff);
        lat /= 100000;

    *//* add in minutes to floating point *//*
        lat += buf[2];
        byte lonbuf=buf[9];
        byte[]mylonbuff={lonbuf};
          lon = msbbufto24(mylonbuff);

        lon /= 100000;
        lon += buf[8];
    *//*Convert DMM to the new values*//*
        double clatx = lat/60;
        clatx = buf[1] + clatx;
        double clonx = lon/60;
        clonx = buf[7] + clonx;
        System.out.println("bh99 Lat "+lat + " Long "+lon);
        System.out.println("bh99 clatx "+clatx + " clonx "+clonx);*/

//////////////////////////////////////////////////////////////////////////////////////////////
//
//        int cnt = packet[3];
//        int offset = 4;
//        for(int i = 0; i < cnt; i++, offset += 32 ) {
//            if (packet[offset] == 1 /*VNA_REC_VEHICLE_STATUS*/) {
//
//                int latdeg = (packet[offset + 14] & 0xFF);
//                double latmin = (packet[offset + 15] & 0xFF);
//                int latdec = msb_bufto24(packet, offset + 16);
//                latmin += (latdec / 100000.0);
//                char latdir = (char) (packet[offset + 19] & 0xFF);
//
//                int londeg = (packet[offset + 20] & 0xFF);
//                double lonmin = (packet[offset + 21] & 0xFF);
//                int londec = msb_bufto24(packet, offset + 22);
//                lonmin += (londec / 100000.0);
//                char londir = (char) (packet[offset + 25] & 0xFF);
//
//
//            }
//        }


    }

    /*public class DemoTranslation
    {
        public int msbbufto24_U(byte[] buf_U)
        {
            int ret_U;
            ret_U = Byte.toUnsignedInt(buf_U[0]);
            ret_U <<= 8;
            ret_U |= Byte.toUnsignedInt(buf_U[1]);
            ret_U <<= 8;
            ret_U |= Byte.toUnsignedInt(buf_U[2]);

            return ret_U;
        }
    }

    public static void msgsGps(String buf_U, short bufLen_U) {
        byte cnt_U;
        double latMin;
        double lonMin;

		*//* convert decimal to floating point *//*
        latMin = msbbufto24(nnc(buf_U).shift(3));
        latMin /= 100_000;

		*//* add in minutes to floating point *//*
        latMin += Byte.toUnsignedInt(buf_U.get(2));

        lonMin = msbbufto24(nnc(buf_U).shift(9));
        lonMin /= 100_000;
        lonMin += Byte.toUnsignedInt(buf_U.get(8));

        System.out.printf("Lat: %02d %06f %01c   Lon: %03d %06f %01c   SVs: %02d\n", Byte.toUnsignedInt(buf_U.get(1)), latMin, (char) Byte.toUnsignedInt(buf_U.get(6)), Byte.toUnsignedInt(buf_U.get(7)), lonMin, (char) Byte.toUnsignedInt(buf_U.get(12)), Byte.toUnsignedInt(buf_U.get(13)));

        System.out.println();
    }*/

    private int msb_bufto24(byte[] packet, int offset) {
        int ret = (packet[offset] & 0xFF);
        ret <<= 8;
        ret |= (packet[offset + 1] & 0xFF);
        ret <<= 8;
        ret |= (packet[offset + 2] & 0xFF);
        return ret;
    }

    private int msb_bufto16(byte[] packet, int offset) {
        int ret = (packet[offset] & 0xFF);
        ret <<= 8;
        ret |= (packet[offset + 1] & 0xFF);
        return ret;
    }

    public int msbbufto24(byte[] buf) {
        int ret;

        ret = buf[0];
        ret <<= 8;
        ret |= buf[1];
        ret <<= 8;
        ret |= buf[2];
        return ret;
    }

    private void processPacket(byte[] packet) {

        int msgID = packet[2];
        //System.out.println("Packet[2] ---> "+packet[2]);
        if (msgID == RX_J1939) {
            final Integer pgn = ((packet[4] & 0xFF) << 16) | ((packet[5] & 0xFF) << 8) | (packet[6] & 0xFF);
            Double d;
            Integer i;
            Integer length;
            long j;
            String out;
            String out2;
            switch (pgn) {
                case 61444:
                    i = ((packet[14] & 0xFF) << 8) | (packet[13] & 0xFF);
                    if (i.equals(MAX_16)) break;
                    newData.put("RPM", (i * 0.125 + "")); /* SPN 190 */

                    RPMfromELD = (i * 0.125);

                    if (RPMfromELD == 0 && EnginePowerUp == 1) {
                        //insert record in Engine power up shut dowtn activity table
                        //  if(driverStatusActivityRunningStatus==true)
                        {
                            insertEngineActivity("3");
                            EnginePowerUp = 0;
                            enginePowerStatus = "2";
                        }
                        Log.e("TAG", " power down code 3 record inserted== ");

                    } else if (RPMfromELD > 0 && EnginePowerUp == 0) {
                        //insert record in Engine power up activity table
                        // engine is power up here . engine started here
                        if (driverStatusActivityRunningStatus == true) {
                            insertEngineActivity("1");
                            EnginePowerUp = 1;
                            enginePowerStatus = "1";
                            Log.e("TAG", " power down code 1 record inserted== ");
                        }

                    }


                    break;
                case 65262:
                    i = (packet[10] & 0xFF);
                    if (i.equals(MAX_8)) break;
                    d = (i - 40) * 9 / 5.0 + 32;
                    out = String.format("%.1f%s", d, DEGREE);
                    newData.put("Coolant", out); /* SPN 110 */
                    break;

                case 65226:
                    length = (packet[1] - 11) / 4;
                    for (i = 0; i < length; i++) {
                        Integer weird = (packet[14 + i * 4] & 0xff);
                        Integer spn = (packet[12 + i * 4] & 0xff);
                        spn |= ((packet[13 + i * 4] & 0xff) << 8);
                        spn |= ((weird & 0b1110_0000) << 11);
                        Integer fmi = weird & 0b00011111;
                        Integer oc = (packet[15 + i * 4] & 0xff) & 0x7f;
                        if (spn == 0)
                            break;

                        out = String.format("SPN:%d,FMI:%d,ACT:1", spn, fmi, oc);
                        SPN = "" + spn;
                        //newData(out,String.format("SPN:%d,FMI:%d,OC:%d,ACT:1", spn, fmi, oc) + " :: " + ACTIVE_TROUBLE_CODE, "");
                        //System.out.println("DTC Code 65226 --> "+out);
                    }
                    break;

                case 65227:
                    length = (packet[1] - 11) / 4;
                    for (i = 0; i < length; i++) {
                        Integer weird = (packet[14 + i * 4] & 0xff);
                        Integer spn = (packet[12 + i * 4] & 0xff);
                        spn |= ((packet[13 + i * 4] & 0xff) << 8);
                        spn |= ((weird & 0b1110_0000) << 11);
                        Integer fmi = weird & 0b00011111;
                        Integer oc = (packet[15 + i * 4] & 0xff) & 0x7f;
                        if (spn == 0)
                            break;

                        out = String.format("SPN:%d,FMI:%d,ACT:0", spn, fmi, oc);
                        SPN = "" + spn;
                        //newData(out,String.format("SPN:%d,FMI:%d,OC:%d,ACT:0", spn,fmi, oc) + " :: " + INACTIVE_TROUBLE_CODE,"");
                        //System.out.println("DTC Code 65227 --> "+out);
                    }
                    break;

                case 65263:
                    i = (packet[13] & 0xFF);
                    if (i.equals(MAX_8)) break;
                    d = i * 4 * KPA_TO_PSI;
                    out = String.format("%.2f psi", d);
                    newData.put("Oil Pressure", out); /* SPN 100 */
                    break;

                case 65265:
                    /*i = ((packet[12] & 0xFF) << 8) | (packet[11] & 0xFF);//((packet[12] & 0xFF) << 8) | (packet[13] & 0xFF);
                    //System.out.println("value is "+i*KM_TO_MI/256);
                    newData.put("Engine Speed", Double.toString(i*KM_TO_MI/256));
                    engine_speed = Double.toString(i*KM_TO_MI/256);
                    speed = i*KM_TO_MI/256;*/

                    i = ((packet[12] & 0xFF) << 8) | (packet[11] & 0xFF);
                    if (i < ERR_16) {
                        d = i * (1 / 256.0);
                        d = d * KM_TO_MI;
                        out = String.format("%.2f", d);
                        //newData.put("Engine Speed", out);  //SPN 84
                        //if(RPMfromELD>0) {
                        speed = i * KM_TO_MI / 256;
                        engine_speed = out;
//                        }
//                        else{
//                            engine_speed = "0";
//                            speed = 0;
//                        }

                        //  System.out.println("Speed --> " + speed);
                    }

                    break;


       /*         case 65248:         //Engine Trip and Vehicle Distance

                //Engine Trip
                    //*j = ((packet[13] & 0xFF) << 24) | ((packet[12] & 0xFF) << 16) | ((packet[11] & 0xFF) << 8) | (packet[10] & 0xFF);
                    //System.out.println("value for hours "+(j*0.125*KM_TO_MI));//0.125/(j*KM_TO_MI));
                   // newData.put("Trip", Double.toString(j*0.125*KM_TO_MI));*//*
                //newTripValue = j*0.125*KM_TO_MI;

                //System.out.println("Trip --> "+Double.toString(j*0.125*KM_TO_MI));
                //System.out.println("Diff --> "+trip);

                //Total Vehicle Distance
                    //*j = ((packet[17] & 0xFF) << 24) | ((packet[16] & 0xFF) << 16) | ((packet[15] & 0xFF) << 8) | (packet[14] & 0xFF);
                    //System.out.println("value for hours "+(j*0.125*KM_TO_MI));
                 //   newData.put("Total Vehicle Distance", Double.toString(j*0.125*KM_TO_MI));
                //    total_distance_travelled = Double.toString(j*0.125*KM_TO_MI);*//*


//
//
//
//
                    i = (((packet[17] & 0xFF) << 24) | ((packet[16] & 0xFF) << 16)| ((packet[15] & 0xFF) << 8) | ((packet[14] & 0xFF)));
//                 //   if (i < ERR_32)
//                    {
//                        d = i * 0.125 * KM_TO_MI;
//                        out = String.format("%.1f", d);
//                        newData.put("Total Vehicle Distance", out);  //SPN 245
//                        System.out.println("bh6 Total Vehicle Distance --> "+out);
//                        total_distance_travelled = out;
//                        getOdoMeterReading = out;
//                        System.out.println("bh6 getOdoMeterReading -- >"+out);
//                    }
//
//                    //////////////////////
                    if(i.equals(MAX_32)) break;
                if (using_metric) {
                    d = i * 0.005;
                    out = String.format("%.2f", d);
                } else {
                    d = i * 0.005 * KM_TO_MI;
                    out = String.format("%.2f", d);
                    newData.put("Total Vehicle Distance", out);
                    //System.out.println("bh6 Total Vehicle Distance --> "+out);
                    //System.out.println("bh6 getOdoMeterReading -- >"+out);
                    total_distance_travelled = out;
                   // getOdoMeterReading = out;

                }
///////////////////////////////////////
//                  //for negative odometer reading coming from device
                    if(d<0)
                    {
                        getOdoMeterReading=oldOdomoterval;

                    }else {
                        if(Float.valueOf(out)>Float.valueOf(getOdoMeterReading))
                        {
                            oldOdomoterval=out;
                            getOdoMeterReading = out;
                        }


                    }
                    //newData.put("Trip",out);
                    if (startVehilcleDistance == 0)
                    {
                        startVehilcleDistance = Float.valueOf(out);
                        DriverStatusActivity.tripValueInfloat =  Float.valueOf(out);
                    }
                    endTripValueInFloat =  Float.valueOf(out);

                    // DriverStatusActivity.difference =(float) (endTripValueInFloat - startVehilcleDistance);
                    miles_today = (float) (endTripValueInFloat - startVehilcleDistance);
                    trip_miles = (float) (endTripValueInFloat - startVehilcleDistance);
                    ////////////////////////////////////////////////////////////////////////////////////////////////
                    if(previousMiles==0 && currentmiles==0){
                        previousMiles= Float.valueOf(out);
                        SaveSharedPreference.SavecurretMileFixedVariable(context,previousMiles);
                        currentmiles= Float.valueOf(out);
                        DriverStatusActivity.difference=0;
                        if(firstTimeOdoAssignCounter == 0)
                        {
                            AssignOdoHoursValue(BaseActivity.this, out);
                            firstTimeOdoAssignCounter++;
                        }
// System.out.println("bh1 previousMiles==0 && currentmiles==0 Diff --> "+ DriverStatusActivity.difference);
                    }else {

                        if (Float.valueOf(out) < 0) {
                            currentmiles = oldCurrentMiles;
                            if (previousMiles != currentmiles) {
                                DriverStatusActivity.difference = (float) (currentmiles - SaveSharedPreference.getcurretMileFixedVariable(context));

                                System.out.println("bh1 Diff if step2--> " + DriverStatusActivity.difference);
                                System.out.println("bh1 Diff if step3 previousMiles --> " + previousMiles);
                                System.out.println("bh1 Diff if step3 currentmiles --> " + currentmiles);
                                System.out.println("................................................................");
                                if(firstTimeOdoAssignCounter == 0)
                                {
                                    AssignOdoHoursValue(BaseActivity.this, out);
                                    firstTimeOdoAssignCounter++;
                                }
                            } else {
                                DriverStatusActivity.difference = 0;
                            }
                        } else {
                            if (Float.valueOf(out) > currentmiles) {
                                oldCurrentMiles = Float.valueOf(out);
                                currentmiles = Float.valueOf(out);
                                if (previousMiles != currentmiles) {
                                    DriverStatusActivity.difference = (float) (currentmiles - SaveSharedPreference.getcurretMileFixedVariable(context));

                                    System.out.println("bh1 Diff step2--> " + DriverStatusActivity.difference);
                                    System.out.println("bh1 Diff step3 previousMiles --> " + previousMiles);
                                    System.out.println("bh1 Diff step3 currentmiles --> " + currentmiles);
                                    System.out.println("................................................................");
                                    if(firstTimeOdoAssignCounter == 0)
                                    {
                                        AssignOdoHoursValue(BaseActivity.this, out);
                                        firstTimeOdoAssignCounter++;
                                    }
                                } else {
                                    DriverStatusActivity.difference = 0;

                                }
                            }
                        }

                        if (previousMiles == currentmiles) {
                            DriverStatusActivity.difference = 0;
                        }

                    }
//                    newTripValue =  j*0.125*KM_TO_MI;
//                    trip = newTripValue - startVehilcleDistance;
//                    System.out.println("newTripValue "+newTripValue);
//                    System.out.println("equation "+trip);


                //if (startVehilcleDistance<newTripValue)
                //{


                //}
                break;  */


                case 65253:         //Total Engine   Hours
                    //System.out.println("65253");
//                    j = ((packet[13] & 0xFF) << 24) | ((packet[12] & 0xFF) << 16) | ((packet[11] & 0xFF) << 8) | (packet[10] & 0xFF);
//                    //System.out.println("Total Engine Hours: "+(j*0.05));//0.125/(j*KM_TO_MI));
//                    newData.put("Total Engine Hours", Double.toString(j*0.05));
//                    total_engine_hrs = Double.toString(j*0.05);

                    i = (((packet[13] & 0xFF) << 24) | ((packet[12] & 0xFF) << 16) | ((packet[11] & 0xFF) << 8) | ((packet[10] & 0xFF)));
                    if (i.equals(MAX_32)) break;

                    d = i * 0.05;
                    out = String.format("%.2f", d);
                    //newData.put("ENGINE_HOURS", out);  //SPN 247

                    // if(RPMfromELD>0) {


                    total_engine_hrs = out;
                    if (startEngineHours == 0) {
                        startEngineHours = (float) (i * 0.05);
                        AssignEngineHoursValue(""+startEngineHours);
                    }
                    endEngineHours = (float) (i * 0.05);
                    // }
                    System.out.println("Total engine hrs --> "+total_engine_hrs);

                    break;

                case 65217:
                    /*i = (((packet[13] & 0xFF)<<24) | ((packet[12] & 0xFF)<<16) | ((packet[11] & 0xFF)<<8) | ((packet[10] & 0xFF)));
                    if(i.equals(MAX_32)) break;
                    if(using_metric)
                    {
                        d = i * 0.005;
                        out = String.format("%.2f", d);
                    } else {
                        d = i * 0.005 * KM_TO_MI;
                        out = String.format("%.2f", d);
                    }
                    newData.put("Odo",out); *//* SPN 917 */
                    //getOdoMeterReading = out;
                    //System.out.println("Odo --> "+out);
                    /*i = (((packet[17] & 0xFF)<<24) | ((packet[16] & 0xFF)<<16) | ((packet[15] & 0xFF)<<8) | ((packet[14] & 0xFF)));
                    if(i.equals(MAX_32)) break;
                    if(using_metric)
                    {
                        d = i * 0.005;
                        out = String.format("%.2f", d);
                    }
                    else
                        {
                        d = i * 0.005 * KM_TO_MI;
                        out = String.format("%.2f", d);
                    }
                    newData.put("TripOdo", out); *//* SPN 918 *//*
                    //System.out.println("TripOdo --> "+out);*/
///////////////////////////////////////////////////////////////////////////////////
                    i = (((packet[13] & 0xFF) << 24) | ((packet[12] & 0xFF) << 16) | ((packet[11] & 0xFF) << 8) | ((packet[10] & 0xFF)));

                    if (i.equals(MAX_32)) break;
                    if (i < ERR_32) {
                        if (using_metric) {
                            d = i * 0.005;
                            out = String.format("%.2f", d); //issue
                        } else {
                            d = i * 0.005 * KM_TO_MI;
                            out = String.format("%.2f", d);
                        }
                        if (packet[8] == 23) {
                            newData.put("Odo1", out); /* SPN 917 */
                        } else if (packet[8] == 49) {
                            newData.put("Odo2", out); /* SPN 917 */
                        } else if (packet[8] == 0) {
                            newData.put("Odo3", out); /* SPN 917 */

                        } else {
                            newData.put("Odo4", out);
                        }


                        if (newData.containsKey("Odo1")) {
                            out = newData.get("Odo1");
                            // newData.put("Total Vehicle Distance", newData.get("Odo1"));
                            newData.remove("Odo1");
                        } else if (newData.containsKey("Odo2")) {
                            out = newData.get("Odo2");
                            // newData.put("Total Vehicle Distance",newData.get("Odo2"));
                            newData.remove("Odo2");
                        } else if (newData.containsKey("Odo3")) {
                            // out = newData.get("Odo2");
                            //  newData.put("Total Vehicle Distance",newData.get("Odo3"));
                            newData.remove("Odo3");
                        } else if (newData.containsKey("Odo4")) {
                            // out = newData.get("Odo2");
                            //  newData.put("Total Vehicle Distance",newData.get("Odo4"));
                            newData.remove("Odo4");
                        }
                        // comment for trip miles
/*
                        if (SaveSharedPreference.getOldTripDistance(context) == 0)
                        {
                            startVehilcleDistance = Float.valueOf(out);
                            DriverStatusActivity.tripValueInfloat = Float.valueOf(out);
                        }
                        else
                        {
                            DriverStatusActivity.tripValueInfloat = SaveSharedPreference.getOldTripDistance(context);
                        }


                        endTripValueInFloat = Float.valueOf(out);

                        // DriverStatusActivity.difference =(float) (endTripValueInFloat - startVehilcleDistance);
                        miles_today = (double) (endTripValueInFloat - startVehilcleDistance);
                        trip_miles = (double) (endTripValueInFloat - startVehilcleDistance);*/
                        ////////////////////////////////////////////////////////////////////////////////////////////////
                        if (previousMiles == 0 && currentmiles == 0)
                        {
                            previousMiles = Float.valueOf(out);
                            SaveSharedPreference.SavecurretMileFixedVariable(context, previousMiles);
                            currentmiles = Float.valueOf(out);
                            DriverStatusActivity.difference = 0;
                            if(firstTimeOdoAssignCounter == 0)
                            {
                                AssignOdoHoursValue(BaseActivity.this, out);
                                firstTimeOdoAssignCounter++;
                            }
                            // System.out.println("bh1 previousMiles==0 && currentmiles==0 Diff --> "+ DriverStatusActivity.difference);
                        }
                        else
                        {
                            if (Float.valueOf(out) < 0)
                            {
                                currentmiles = oldCurrentMiles;
                                if(firstTimeOdoAssignCounter == 0)
                                {
                                    float tmpFloatValue = (float)currentmiles;
                                    AssignOdoHoursValue(BaseActivity.this, ""+tmpFloatValue);
                                    firstTimeOdoAssignCounter++;
                                }
                            }
                            else
                            {
                                oldCurrentMiles = Float.valueOf(out);
                                currentmiles = Float.valueOf(out);
                                if(firstTimeOdoAssignCounter == 0)
                                {
                                    AssignOdoHoursValue(BaseActivity.this, out);
                                    firstTimeOdoAssignCounter++;
                                }

                            }


                        }


                    }

                    ////////////////////////////////////////////////////////////////////////////
                    //   i = (((packet[13] & 0xFF) << 24) | ((packet[12] & 0xFF) << 16) | ((packet[11] & 0xFF) << 8) | ((packet[10] & 0xFF)));
                    //  if (i.equals(MAX_32)) break;
//                if (using_metric) {
//                    d = i * 0.005;
//                    out = String.format("%.2f", d);
//                } else {
//                    d = i * 0.005 * KM_TO_MI;
//                    out = String.format("%.2f", d);
//
//                    total_distance_travelled = out;
//                    // getOdoMeterReading = out;
//
//                }
                    //////////////

                    if (using_metric) {
                        d = i * 0.005;
                        out2 = String.format("%.2f", d);
                    } else {
                        d = i * 0.005 * KM_TO_MI;
                        out2 = String.format("%.2f", d);
                    }
                    if (packet[8] == 23) {
                        newData.put("Odo6", out2); /* SPN 917 */
                    } else if (packet[8] == 49) {
                        newData.put("Odo7", out2); /* SPN 917 */
                    } else if (packet[8] == 0) {
                        newData.put("Odo8", out2); /* SPN 917 */
                    } else {
                        newData.put("Odo9", out2);
                    }


                    if (newData.containsKey("Odo6")) {
                        out2 = newData.get("Odo6");
                        // newData.put("Total Vehicle Distance", newData.get("Odo1"));
                        newData.remove("Odo6");
                    } else if (newData.containsKey("Odo7")) {
                        out2 = newData.get("Odo7");
                        // newData.put("Total Vehicle Distance",newData.get("Odo2"));
                        newData.remove("Odo7");
                    } else if (newData.containsKey("Odo8")) {
                        // out = newData.get("Odo2");
                        //  newData.put("Total Vehicle Distance",newData.get("Odo3"));
                        newData.remove("Odo8");
                    } else if (newData.containsKey("Odo9")) {
                        // out = newData.get("Odo2");
                        //  newData.put("Total Vehicle Distance",newData.get("Odo4"));
                        newData.remove("Odo9");
                    }


                    //for negative odometer reading coming from device
                    if (d < 0) {
                        getOdoMeterReading = oldOdomoterval;

                    } else {
                        // if(RPMfromELD >0) {
                        //  if (Float.valueOf(out2) > Float.valueOf(getOdoMeterReading)) {
                        oldOdomoterval = out2;
                        getOdoMeterReading = out2;
//                            }
//                        //}
//                        else{
//                            getOdoMeterReading = oldOdomoterval;
//                        }
                    }

                    System.out.println("d --> " + d);

                    break;

                case 65254:         //Time and Date
                    //System.out.println("Array -----------> "+Arrays.toString(packet));
                    String checker = "";

                    //DATE

                    i = (packet[14] & 0xFF);
                    checker = checker + i + " - ";          //day 5+9

                    i = (packet[13] & 0xFF);
                    checker = checker + i + " - ";          //month 4+9

                    i = (packet[15] & 0xFF);
                    checker = checker + i + "";             //year 6+9

                    //System.out.println("Date : "+checker);

                    //TIME

                    checker = "";

                    i = (packet[12] & 0xFF);                //hours 3+9
                    checker = checker + i;
                    i = (packet[11] & 0xFF);                //minutes 2+9
                    checker = checker + ":" + i;
                    i = (packet[10] & 0xFF);                //seconds 1+9
                    //checker = checker + ":" + i*0.25;

                    //System.out.println("Date and Time: "+checker);
                    newData.put("Time", checker);


                    break;

                case 65260:         //VIN Number
                    /*try
                    {
                        String aString = new String(packet, "UTF-8");
                        //System.out.println(aString.replaceAll("[^a-zA-Z0-9*]+",""));
                        vin = aString.replaceAll("[^a-zA-Z0-9*]+","");
                        //vin = vin.substring(0, vin.length()-2);
                        //System.out.println("Vin --> "+vin);
                        if (vinCounter == 0)
                        {
                            OkHttp licenseCall = new OkHttp(vin);
                            try
                            {
                                token = SaveSharedPreference.getToken(BaseActivity.this);
                                result = licenseCall.execute("http://52.201.78.219/api/license-check?token="+token).get();
                            }
                            catch (ExecutionException e)
                            {
                                e.printStackTrace();
                            }
                            catch (InterruptedException e)
                            {
                                e.printStackTrace();
                            }
                            vinCounter++;
                        }


                        newData.put("VIN", aString.replaceAll("[^a-zA-Z0-9*]+",""));
                    }
                    catch (UnsupportedEncodingException e)
                    {
                        e.printStackTrace();
                    }*/
                    //break;

                    StringBuilder sb = new StringBuilder();
                    for (int loop = 10; loop < packet.length; loop++) {
                        sb.append((char) packet[loop]);
                        if (packet[loop] == '*') {
                            break;
                        }
                    }
                    String[] fields = sb.toString().split("\\*");
                    if (fields.length > 0) {
                        String alphaAndDigits = fields[0].replaceAll("[^A-Za-z0-9 ]", "");
                        if (alphaAndDigits.length() >= 17) {
                            //newData.put("VEHICLE_VIN", alphaAndDigits.substring(0, 17),"");
                            newData.put("VIN", alphaAndDigits.substring(0, 17));
                            vin = alphaAndDigits.substring(0, 17);

                            if (vinalerttimer != null) {
                                askVinAlertFlag = false;
                                vinalerttimer.cancel();
                            }
                            if (vinCounter == 0) {
                                if ("".equals(vin.trim()) || vin.trim().isEmpty() || vin == null) {
                                    materialCustomDilogue();
                                } else {
                                    OkHttp licenseCall = new OkHttp(vin);
                                    try {
                                        token = SaveSharedPreference.getToken(BaseActivity.this);
                                        result = licenseCall.execute(CheckLicenseAPI + token).get();
                                    }
                                    catch (Exception e)
                                    {
                                        e.printStackTrace();
                                    }

                                }
                                vinCounter++;
                            }
                        } else {
                            //newData("VEHICLE_VIN", alphaAndDigits, ""); /* SPN 237 */
                            newData.put("VIN", alphaAndDigits);
                            vin = alphaAndDigits;
                            if (vinCounter == 0) {
                                if ("".equals(vin.trim()) || vin.trim().isEmpty() || vin == null) {
                                    materialCustomDilogue();
                                } else {
                                    OkHttp licenseCall = new OkHttp(vin);
                                    try {
                                        token = SaveSharedPreference.getToken(BaseActivity.this);
                                        result = licenseCall.execute(CheckLicenseAPI + token).get();
                                    } catch (Exception e)
                                    {
                                        e.printStackTrace();
                                    }

                                }
                                vinCounter++;
                            }
                        }

                    }
                    break;

                case 65267: //Latitude
                    System.out.println(65267);
            }
        } else if (msgID == RX_J1708) {
            final int pid = ((packet[4] & 0xFF) << 8) | (packet[5] & 0xFF);
            double d;
            Integer i;
            StringBuilder sb;
            String out;
            switch (pid)
            {
                case 84:
                    if (using_metric)
                    {
                        d = (packet[6] & 0xFF) * 0.5 * MI_TO_KM;
                        out = String.format("%.2f", d);
                    }
                    else
                    {
                        d = (packet[6] & 0xFF) * 0.5;
                        out = String.format("%.2f", d);
                    }
                    //System.out.println("Engine Speed ---> "+out);
                    newData.put("Engine Speed", out);

                    //if(RPMfromELD>0) {
                    engine_speed = out;
                    speed = d;
//                    }else{
//                        engine_speed = "0";
//                        speed = 0;
//                    }
                    //System.out.println("Speed --> " + speed);

                    /*if (SaveSharedPreference.getDriverStatusViewStartedStatus(this))
                    {
                        statusActivity.scheduler(BaseActivity.this);
                    }*/
                    break;

                case 100:
                    if (using_metric) {
                        d = (packet[6] & 0xFF) * 0.5 * PSI_TO_KPA;
                        out = String.format("%.2f kPa", d);
                    } else {
                        d = (packet[6] & 0xFF) * 0.5;
                        out = String.format("%.2f psi", d);
                    }
                    //System.out.println("Oil Pressure ---> "+out);
                    newData.put("Oil Pressure", out);
                    break;

                case 110:
                    i = (packet[6] & 0xFF);
                    if (using_metric) {
                        d = i * 9 / 5.0 + 32;
                        out = String.format("%.2f%s%s", d, DEGREE, CELSIUS);
                    } else {
                        out = String.format("%d%s%s", i, DEGREE, FAHRENHEIT);
                    }
                    //System.out.println("Coolant ---> "+out);
                    newData.put("Coolant", out);
                    break;

                case 190:
                    d = (((packet[7] & 0xFF) << 8) | (packet[6] & 0xFF)) * 0.25;
                    out = String.format("%.2f", d);
                    newData.put("RPM", out);

                    RPMfromELD = Double.parseDouble(out);

                    if (RPMfromELD == 0 && EnginePowerUp == 1) {
                        //insert record in Engine power up shut dowtn activity table
                        // if(driverStatusActivityRunningStatus==true)
                        {
                            insertEngineActivity("3");
                            EnginePowerUp = 0;
                            enginePowerStatus = "2";
                            Log.e("TAG", " power down code 3 record inserted== ");
                        }

                    } else if (RPMfromELD > 0 && EnginePowerUp == 0) {
                        //insert record in Engine power up shut dowtn activity table
                        // engine is power up here . engine started here
                        if (driverStatusActivityRunningStatus == true) {
                            insertEngineActivity("1");
                            EnginePowerUp = 1;
                            enginePowerStatus = "1";
                            Log.e("TAG", " power down code 1 record inserted== ");
                        }
                    }

                    break;

                case 194:
                    i = (m_size - 1);
                    for (int j = 6; j < i; ) {
                        int occurance_count = 0;
                    /*
                    *  DTC Identifier
					*  corresponds to a PID/SID
					*/
                        int id = packet[j++] & 0xFF;
                        int dcc = packet[j++] & 0xFF;
					/* True if DTC is active False if inactive */
                        boolean active = (dcc & 0x40) == 0;
					/* True if DTC is from Page 2, False if Page 1 */
                        boolean page2 = (dcc & 0x20) == 0;
					/* True if "id" is a PID, False if "id" is a SID */
                        boolean pid_vs_sid = (dcc & 0x10) == 0;
                        int fmi = (dcc & 0x0F);
					/* OC is only included if bit 8 is set */
                        if ((dcc & 0x80) != 0) {
                            occurance_count = packet[j++] & 0xFF;
                        }
                        //System.out.println("fmi --> "+fmi);
                        SPN = "" + fmi;
                        //System.out.println("occurance_count --> "+occurance_count);
					/* TODO: newTCData */
                    }
                    break;

                case 237:
                    i = m_size - 1;
                    sb = new StringBuilder(i);
                    for (int loop = 6; loop < i; loop++) sb.append((char) packet[loop]);
                    vin = sb.toString();
                    System.out.println("VIN ---> " + sb.toString());
                    newData.put("VIN", sb.toString());
                    if (vinCounter == 0) {
                        if ("".equals(vin.trim()) || vin.trim().isEmpty() || vin == null) {
                            materialCustomDilogue();
                        } else {
                            OkHttp licenseCall = new OkHttp(vin);
                            try {
                                token = SaveSharedPreference.getToken(BaseActivity.this);
                                result = licenseCall.execute(CheckLicenseAPI + token).get();
                            }
                            catch (Exception e)
                            {
                                e.printStackTrace();
                            }
                        }
                        vinCounter++;
                    }

                    break;

                case 244:
                    d = (((packet[9] & 0xFF) << 24) | ((packet[8] & 0xFF) << 16) | ((packet[7] & 0xFF) << 8) | (packet[6] & 0xFF)) * .1;
                    if (using_metric)
                    {
                        out = String.format("%.2f", d * MI_TO_KM);
                    }
                    else
                    {
                        out = String.format("%.2f", d);
                    }
                    newData.put("Trip", out);
//                    if (counter == 1)
//                    {
//                        newTripValue = d;
//                    }
//                    else if (counter == 2)
//                    {
//                        startVehilcleDistance = d;
//                    }
//                    if (startVehilcleDistance>newTripValue)
//                    {
//                        double diff = startVehilcleDistance - newTripValue;
//                        System.out.println("Trip ----> "+diff);
//                        trip = diff;
//                        counter = 0;
//                    }
//                    else
//                    {
//                        trip = 0.0;
//                    }
//                    counter++;
//
//                    newTripValue = d;
//                    if (startVehilcleDistance<newTripValue)
//                    {
//                        trip = newTripValue - startVehilcleDistance;
//                        startVehilcleDistance = newTripValue;
//                    }
//                    System.out.println("Trip --> "+d);
//                    System.out.println("Diff --> "+trip);

                    break;
                case 245:
                    d = (((packet[9] & 0xFF) << 24) | ((packet[8] & 0xFF) << 16) | ((packet[7] & 0xFF) << 8) | (packet[6] & 0xFF)) * .1;
                    if (using_metric)
                    {
                        out = String.format("%.2f", d * MI_TO_KM);
                    }
                    else
                    {
                        out = String.format("%.2f", d);
                    }
                    System.out.println("d --> " + out);
                    newData.put("Total Vehicle Distance", out);
                    total_distance_travelled = out;

                    //comment
/*


                    if (SaveSharedPreference.getOldTripDistance(context) == 0) //testing
                    {
                        startVehilcleDistance = d;
                        DriverStatusActivity.tripValueInfloat = (float) startVehilcleDistance; //testing
                    }
                    else
                    {
                        DriverStatusActivity.tripValueInfloat = SaveSharedPreference.getOldTripDistance(context); //testing
                    }


//                    if (startVehilcleDistance == 0) {
//                        startVehilcleDistance = d;
//                        DriverStatusActivity.tripValueInfloat = (float) startVehilcleDistance;
//                    }
                    endTripValueInFloat = (float) d;

                    // DriverStatusActivity.difference =(float) (endTripValueInFloat - startVehilcleDistance);
                    miles_today = (double) (endTripValueInFloat - startVehilcleDistance);
                    trip_miles = (double) (endTripValueInFloat - startVehilcleDistance);
*/

                    // getOdoMeterReading = out;

                    //////////////
                    //for negative odometer reading coming from device
                    if (d < 0)
                    {
                        getOdoMeterReading = oldOdomoterval;

                    }
                    else
                    {

                        // if(RPMfromELD>0) {
                        oldOdomoterval = out;
                        getOdoMeterReading = out;
//                        }else{
//                            getOdoMeterReading = oldOdomoterval;
//                        }

                    }

                    //System.out.println("startVehilcleDistance --> "+startVehilcleDistance);
                    //System.out.println("endTripValueInFloat --> "+endTripValueInFloat);
                    //System.out.println("Diff --> "+difference);
                    //////////////////////////////////////////////////////////////////////////////////////
                    if (previousMiles == 0 && currentmiles == 0)
                    {
                        previousMiles = Float.valueOf(out);
                        SaveSharedPreference.SavecurretMileFixedVariable(context, previousMiles);
                        currentmiles = Float.valueOf(out);
                        DriverStatusActivity.difference = 0;
                        // System.out.println("bh1 previousMiles==0 && currentmiles==0 Diff --> "+ DriverStatusActivity.difference);
                        if(firstTimeOdoAssignCounter == 0)
                        {
                            AssignOdoHoursValue(BaseActivity.this, out);
                            firstTimeOdoAssignCounter++;
                        }
                    }
                    else
                    {

                        if (Float.valueOf(out) < 0)
                        {
                            currentmiles = oldCurrentMiles;
                            if(firstTimeOdoAssignCounter == 0)
                            {
                                AssignOdoHoursValue(BaseActivity.this, ""+(float)currentmiles);
                                firstTimeOdoAssignCounter++;
                            }
                        }
                        else
                        {
                            oldCurrentMiles = Float.valueOf(out);
                            currentmiles = Float.valueOf(out);
                            if(firstTimeOdoAssignCounter == 0)
                            {
                                AssignOdoHoursValue(BaseActivity.this, out);
                                firstTimeOdoAssignCounter++;
                            }
                        }

                    }

                    break;
                case 247:
                    d = (((packet[9] & 0xFF) << 24) | ((packet[8] & 0xFF) << 16) | ((packet[7] & 0xFF) << 8) | (packet[6] & 0xFF)) * .05;
                    newData.put("Total Engine Hours", d + " hrs");

                    // if(RPMfromELD>0) {
                    total_engine_hrs = "" + d;
                    if (startEngineHours == 0)
                    {
                        startEngineHours = (float) (d * 0.05);
                        AssignEngineHoursValue(""+(float) (d * 0.05));
                    }
                    endEngineHours = (float) (d * 0.05);
                    //}
                     System.out.println("Total Engine Hours ----> "+d+" hrs");
                    break;
            }
        }
        else if (msgID == 69)
        {
            msgs_gps(buffer, buf_len);
        }
        else if (msgID == STATS)
        {
            byte a = packet[11];
            byte b = packet[12];
            byte c = packet[13];
            byte d = packet[14];
            Long canFramesCount = (long) (((a & 0xFF) << 24) | ((b & 0xFF) << 16) | ((c & 0xFF) << 8) | (d & 0xFF));
            newData.put("Frames", canFramesCount + " frames");
            this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    //updateLabels();
                }
            });
        }
        else if (msgID == ACK)
        {
            /* Bark */
            ack_count++;
            //Log.d(TAG, "Ack_Count: " + ack_count);
        } else if (msgID == VNA_MSG_LOGIN)
        {

            System.out.println("Inside Login driver id written in device =");

        }
        else if (msgID == VNA_MSG_REC_TOTAL)
        {
            int num_records = (packet[3] & 0xFF);
            num_records <<= 8;
            num_records |= (packet[4] & 0xFF);
            num_records <<= 8;
            num_records |= (packet[5] & 0xFF);
            num_records <<= 8;
            num_records |= (packet[6] & 0xFF);
            // num_records contains to total number of records storred
            System.out.println("Inside VNA MSG REC TOTAL =" + num_records);
            number_of_indentified_record = num_records;
        } else if (msgID == VNA_MSG_REC_BATCH) {
            int cnt = packet[3];
            int offset = 4;
            for (int i = 0; i < cnt; i++, offset += 35) {
                if (packet[offset] == 1 /*VNA_REC_VEHICLE_STATUS*/) {
                    int driverid = (packet[offset + 2]);
                    System.out.println("mydriver =" + driverid);
                    int tmiles = msb_bufto24(packet, offset + 8);
                    //all vals
                    // int myodo = (packet[offset + 8]);


                    int month = (packet[offset + 29] & 0xFF);
                    String monthval = "";
                    if (month == 11 || month == 12 || month == 10) {
                        monthval = "" + month;
                    } else {
                        monthval = "0" + month;
                    }

                    int day = (packet[offset + 30] & 0xFF);
                    int year = (packet[offset + 31] & 0xFF) + 2000;


                    int hour = (packet[offset + 32] & 0xFF);
                    int min = (packet[offset + 33] & 0xFF);
                    int sec = (packet[offset + 34] & 0xFF);
                    System.out.println("bbb my date  d/m/yyy=" + day + "/" + month + "/" + year + "  || time== " + hour + ":" + min + ":" + sec);

                    //j1939 below is engine hours ==msb_bufto16(packet, offset + 12)
                    //right one
                    //  int engineHours = msb_bufto16(packet, offset + 12);
                    // System.out.println("bbb my engineHours" + engineHours);

                    //for j1708
                    int engineHours = msb_bufto24(packet, offset + 10);
                    System.out.println("bbb my engineSpeed" + engineHours);

                    int engineSpeed = msb_bufto16(packet, offset + 9);
                    System.out.println("bbb my engineSpeed" + engineSpeed);

                    long odoinkm = msb_bufto16(packet, offset + 7);
                   long myodo = (long)(odoinkm * 0.621371);
                    System.out.println("bbb my myodo" + myodo);

                    int roadspeed = ((packet[offset + 15]) & 0xFF);
                    System.out.println("bbb my roadspeed" + roadspeed);

                    // all test
                    //test for engine hours wrong values
//                    int engineSpeed2 = msb_bufto24(packet, offset + 12);
//                    System.out.println("bbb my engineSpeed" + engineSpeed2);
                    //test for engine speed

                    ///////////////////////////////////////////////////////////
                    //test for road speed
//                    int roadspeed5 = msb_bufto16(packet,offset + 10);
//                    System.out.println("bbb my roadspeed" + roadspeed5);
//
//                    int roadspeed6 = msb_bufto24(packet,offset + 10);
//                    System.out.println("bbb my roadspeed" + roadspeed6);


//                    int roadspeed2 = msb_bufto16(packet,offset + 15);
//                    System.out.println("bbb my roadspeed" + roadspeed2);
//
//                    int roadspeed44 = msb_bufto24(packet,offset + 15);
//                    System.out.println("bbb my roadspeed" + roadspeed44);
//
//
//
//                    int roadspeed3 = (packet[offset + 16]);
//                    System.out.println("bbb my roadspeed" + roadspeed3);
//                    int roadspeed4 = msb_bufto16(packet,offset + 16);
//                    System.out.println("bbb my roadspeed" + roadspeed4);
//
//                    int roadspeed47 = msb_bufto24(packet,offset + 16);
//                    System.out.println("bbb my roadspeed" + roadspeed47);


                    //engine hours wrong vals
//                    int enginespeed = msb_bufto16(packet, offset+13);
//                    System.out.println("bbb my enginespeed"+enginespeed);

//                    int enginespeed2 = msb_bufto24(packet, offset+13);
//                    System.out.println("bbb my enginHours2"+enginespeed2);
//
//                    int enginespeed3 = msb_bufto32(packet, offset+13);
//                    System.out.println("bbb my enginHours2"+enginespeed2);
//
//                    int enginespeed11 = msb_bufto16(packet, offset+10);
//                    System.out.println("bbb my enginespeed"+enginespeed);
//
//                    int enginespeed21 = msb_bufto24(packet, offset+10);
//                    System.out.println("bbb my enginHours2"+enginespeed2);
//
//                    int enginespeed31 = msb_bufto32(packet, offset+10);
//                    System.out.println("bbb my enginHours2"+enginespeed2);


//                    lat_min = msbbufto24(&buf[21]);
//                    lat_min /= 100000;
//                    lat_min += buf[20];
//
//                    lon_min = msbbufto24(&buf[27]);
//                    lon_min /= 100000;
//                    lon_min += buf[26];
//
//                    printf("SV: %02d   ", buf[18] );
//
//                    printf("Lat: %02d %06f %01c   Lon: %03d %06f %01c ",
//                            buf[19], lat_min, buf[24], buf[25], lon_min, buf[30]);

                    //check for
//                    int driverid = msb_bufto32(packet, offset+1);
//                    int tmiles = msb_bufto24(packet, offset+5);
//                    int rpm = msb_bufto16(packet, offset+8);
//                    double thours = msb_bufto24(packet, offset+10) / 20;
//                    int direction = (packet[offset + 11] & 0xFF) * 2;
//                    int speed = (packet[offset + 12] & 0xFF) / 2;
//                    int gnsats = (packet[offset + 13] & 0xFF);

                    int latdeg = (packet[offset + 17] & 0xFF);
                    System.out.println("bbb my latdeg" + latdeg);
                    double latmin = (packet[offset + 18] & 0xFF);
                    System.out.println("bbb my latmin" + latmin);
                    int latdec = msb_bufto24(packet, offset + 19);
                    System.out.println("bbb my latdec" + latdec);
                    latmin += (latdec / 100000.0);
                    System.out.println("bbb my final latmin" + latmin);
                    System.out.println("bbb my final latmin/60" + latmin / 60);

                    double latitudefinal = latdeg + (latmin / 60);
                    System.out.println("bbb my latitudefinal ===" + latitudefinal);

                    char latdirection = (char) (packet[offset + 22] & 0xFF);
                    //  long latdir = (packet[offset + 19] & 0xFF);

                    int londeg = (packet[offset + 23] & 0xFF);
                    System.out.println("bbb my londeg" + londeg);
                    double lonmin = (packet[offset + 24] & 0xFF);
                    System.out.println("bbb my lonmin" + lonmin);
                    int londec = msb_bufto24(packet, offset + 25);
                    System.out.println("bbb my londec" + londec);
                    lonmin += (londec / 100000.0);
                    System.out.println("bbb my final lonmin" + lonmin);
                    System.out.println("bbb my final lonmin/60" + lonmin / 60);

                    double longitudefinal = londeg + (lonmin / 60);
                    char londirection = (char) (packet[offset + 28] & 0xFF);
                    String lonFinal = "";
                    if (londirection == 'W' || londirection == 'w') {
                        lonFinal = "-" + longitudefinal;
                    } else {
                        lonFinal = "" + longitudefinal;
                    }
                    System.out.println("bbb my londirection ===" + londirection);
                    // divide by 60 add it to londeg72 and -ve sign according to West and south
                    System.out.println("bbb my londec" + londec);
                    //   long londir = (packet[offset + 25] & 0xFF);


//
//                    double latmin = (packet[offset + 19] & 0xFF);
//                    int latdec = msb_bufto24(packet, offset + 20);
//                    latmin += (latdec / 100000.0);
//                    System.out.println("bbb my latt" + latmin);
//                    // int londeg = (packet[offset + 20] & 0xFF);
//                    double lonmin = (packet[offset + 25] & 0xFF);
//                    int londec = msb_bufto24(packet, offset + 26);
//                    lonmin += (londec / 100000.0);
//                    System.out.println("bbb my lonmin" + lonmin);

                    UnidentifiedDbModel lastrecord = dbLogs.getLastUnidentifiedRecord();
                    // System.out.println("u lastrecord base=="+lastrecord.toString());

                    if (lastrecord != null) {

                        // check speed and odometer
                        //check 1) if BLE address is not same ; insert new record
                        //check2) if flag is completed ; insert new record

                        //System.out.println("u lastrecord in side if ==" + lastrecord.toString());
                        Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                        UnidentifiedDataModel lastUDM = new UnidentifiedDataModel();
                        lastUDM = gson.fromJson(lastrecord.getU_record_obj(), type);


                        long convertodo = Long.parseLong(lastUDM.getU_odometer().trim());
                        long convertspeed = Integer.parseInt(lastUDM.getU_road_speed().trim());
                        //  String convertodo=String.valueOf(myodo);
                        // String convertspeed=String.valueOf(roadspeed);
                        // new logic for unidentified logs:
                        long ConstantK=10000;
                        long odoDiff=myodo-convertodo;
                        if(odoDiff >0){
                            if (roadspeed <= 0) {

                                lastUDM.setU_flag_status("completed");
                                dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                System.out.println("record is discarded... ");
                            }else if (day == 0 || month == 0 || year == 0) {
                                // record is discarded.
                                // flagForUnidetifiedRecord=true;
                                lastUDM.setU_flag_status("completed");
                                dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                System.out.println("record is discarded... ");
                            }
                            else{
                                //valid record but check for wrong odometer val
                                if(odoDiff < ConstantK){
                                    if(lastUDM.getU_flag_status().equals("completed")) {

                                        System.out.println("record is checked and inserted... ");
                                        // add record if speed and odo is different than previous
                                        //flagForUnidetifiedRecord = false;
                                        UnidentifiedDataModel udm = new UnidentifiedDataModel();
                                        udm.setU_odometer("" + myodo);
                                        udm.setU_enginespeed("" + engineSpeed);
                                        udm.setU_engineHours("" + engineHours);
                                        udm.setU_road_speed("" + roadspeed);
                                        udm.setU_lattmin("" + latitudefinal);
                                        udm.setU_lonnmin("" + lonFinal);
                                        udm.setU_end_lattmin("" + latitudefinal);
                                        udm.setU_end_lonnmin("" + lonFinal);
                                        udm.setU_day("" + day);
                                        udm.setU_month("" + monthval);
                                        udm.setU_year("" + year);
                                        udm.setU_hour("" + hour);
                                        udm.setU_min("" + min);
                                        udm.setU_second("" + sec);
                                        udm.setU_driver_id("" + driverid);
                                        if ((myodo - convertodo) > 5) {
                                            udm.setU_currentMiles("" + myodo);
                                            udm.setU_previousMiles("" + myodo);
                                        } else {
                                            udm.setU_currentMiles("" + myodo);
                                            udm.setU_previousMiles("" + convertodo);
                                        }

                                        String DateFromDevice = year + "-" + month + "-" + day + " " + hour + ":" + min + ":" + sec;
                                        udm.setU_start_date_time("" + DateFromDevice);
                                        udm.setU_end_date_time("" + DateFromDevice);
                                        udm.setU_ble_address("" + SaveSharedPreference.getDeviceEldId(context));
                                        udm.setU_end_ododmeter("" + myodo);
                                        udm.setU_endEngineHours("" + engineHours);
                                        udm.setU_flag_status("updating");


                                        String recoredJson = gson.toJson(udm);
                                        long yourmilliseconds = System.currentTimeMillis();
                                        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                                        dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                                        Date resultdate = new Date(yourmilliseconds);
                                        String recordtime = dateFormat.format(resultdate);


                                        UnidentifiedDbModel unidentifiedDbModel = new UnidentifiedDbModel();
                                        unidentifiedDbModel.setU_time(recordtime);
                                        unidentifiedDbModel.setU_record_obj(recoredJson);
                                        dbLogs.addUnIdentifiedRecodModel(unidentifiedDbModel);
                                    }else{
                                        lastUDM.setU_flag_status("updating");
                                        lastUDM.setU_end_ododmeter(""+myodo);
                                        lastUDM.setU_endEngineHours("" + engineHours);
                                        String DateFromDevice = year + "-" + month + "-" + day + " " + hour + ":" + min + ":" + sec;
                                        lastUDM.setU_end_date_time("" + DateFromDevice);
                                        lastUDM.setU_end_lattmin("" + latitudefinal);
                                        lastUDM.setU_end_lonnmin("" + lonFinal);
                                        dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                                    }

                                }else{
                                    // // record is discarded.
                                }



                            }



                        }
                        else{
                            // when odometer is -ve it will complete record
                            lastUDM.setU_flag_status("completed");
                            dbLogs.updateUnidentifiedRecord(lastUDM,lastrecord);
                        }//new logicc end

                        /////////////////////////////////////////////////////////////////////////////////////////////////
                        ///////////////////////////////////////////////
                    /*    if (convertodo >= myodo || myodo <= 0) {
                            //discard this record .do not save .
                            flagForUnidetifiedRecord=true;
                           // lastUDM.setU_flag_status("completed");
                            //dbLogs.updateUnidentifiedRecord(lastUDM);
                            System.out.println("record is discarded... ");
                        } else if (roadspeed < 0) {
                            flagForUnidetifiedRecord=true;
                            lastUDM.setU_flag_status("completed");
                            dbLogs.updateUnidentifiedRecord(lastUDM);
                            System.out.println("record is discarded... ");
                        } else if (day == 0 || month == 0 || year == 0) {
                            flagForUnidetifiedRecord=true;
                            lastUDM.setU_flag_status("completed");
                            dbLogs.updateUnidentifiedRecord(lastUDM);
                            System.out.println("record is discarded... ");
                        } else {


                            //  check first if flag is completed ; insert new record
                            // else update endtime start_ododmeter end-odometer .
                            if(lastUDM.getU_flag_status().equals("completed")) {
                                System.out.println("record is checked and inserted... ");
                                // add record if speed and odo is different than previous
                                flagForUnidetifiedRecord=false;
                                UnidentifiedDataModel udm = new UnidentifiedDataModel();
                                udm.setU_odometer("" + myodo);
                                udm.setU_enginespeed("" + engineSpeed);
                                udm.setU_engineHours("" + engineHours);
                                udm.setU_road_speed("" + roadspeed);
                                udm.setU_lattmin("" + latitudefinal);
                                udm.setU_lonnmin("" + lonFinal);
                                udm.setU_day("" + day);
                                udm.setU_month("" + monthval);
                                udm.setU_year("" + year);
                                udm.setU_hour("" + hour);
                                udm.setU_min("" + min);
                                udm.setU_second("" + sec);
                                udm.setU_driver_id("" + driverid);
                                if ((myodo - convertodo) > 5) {
                                    udm.setU_currentMiles("" + myodo);
                                    udm.setU_previousMiles("" + myodo);
                                } else {
                                    udm.setU_currentMiles("" + myodo);
                                    udm.setU_previousMiles("" + convertodo);
                                }

                            String DateFromDevice=year+"-"+month+"-"+day+" "+hour+":"+min+":"+sec;
                            udm.setU_start_date_time(""+DateFromDevice);
                            udm.setU_end_date_time(""+DateFromDevice);
                            udm.setU_ble_address(""+SaveSharedPreference.getDeviceEldId(context));
                            udm.setU_end_ododmeter(""+myodo);
                            udm.setU_flag_status("updating");


                                String recoredJson = gson.toJson(udm);
                                long yourmilliseconds = System.currentTimeMillis();
                                DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                                dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                                Date resultdate = new Date(yourmilliseconds);
                                String recordtime = dateFormat.format(resultdate);


                                UnidentifiedDbModel unidentifiedDbModel = new UnidentifiedDbModel();
                                unidentifiedDbModel.setU_time(recordtime);
                                unidentifiedDbModel.setU_record_obj(recoredJson);
                                dbLogs.addUnIdentifiedRecodModel(unidentifiedDbModel);
                            }else {
                                if(flagForUnidetifiedRecord==false) {
                                    lastUDM.setU_flag_status("updating");
                                    String DateFromDevice = year + "-" + month + "-" + day + " " + hour + ":" + min + ":" + sec;
                                    lastUDM.setU_end_date_time("" + DateFromDevice);
                                    dbLogs.updateUnidentifiedRecord(lastUDM);
                                }else{
                                    if(convertodo <= myodo){

                                        lastUDM.setU_flag_status("updating");
                                        String DateFromDevice = year + "-" + month + "-" + day + " " + hour + ":" + min + ":" + sec;
                                        lastUDM.setU_end_date_time("" + DateFromDevice);
                                        dbLogs.updateUnidentifiedRecord(lastUDM);
                                    }
                                }

                            }

                        }*/
                    } else {

                        if (myodo <= 0 || myodo==engineSpeed) {
                            //discard this record .do not save .
                            // myodo == enginespeed // case when myodo=35565 value came as same as engine speed //wrong record
                            System.out.println("record is discarded... ");
                        } else if (roadspeed < 0) {
                            System.out.println("record is discarded... ");
                        } else if (day == 0 || month == 0 || year == 0) {
                            System.out.println("record is discarded... ");
                        } else {
                            //for first record to be inserted
                            System.out.println("record is first  inserted... ");
                            UnidentifiedDataModel udm = new UnidentifiedDataModel();
                            udm.setU_odometer("" + myodo);
                            udm.setU_enginespeed("" + engineSpeed);
                            udm.setU_road_speed("" + roadspeed);
                            udm.setU_lattmin("" + latitudefinal);
                            udm.setU_lonnmin("" + lonFinal);
                            udm.setU_end_lattmin("" + latitudefinal);
                            udm.setU_end_lonnmin("" + lonFinal);
                            udm.setU_day("" + day);
                            udm.setU_engineHours("" + engineHours);
                            udm.setU_month("" + monthval);
                            udm.setU_year("" + year);
                            udm.setU_hour("" + hour);
                            udm.setU_min("" + min);
                            udm.setU_second("" + sec);
                            udm.setU_driver_id("" + driverid);
                            udm.setU_currentMiles("" + myodo);
                            udm.setU_previousMiles("" + myodo);
                            udm.setU_endEngineHours("" + engineHours);
                            String DateFromDevice=year+"-"+month+"-"+day+" "+hour+":"+min+":"+sec;
                            udm.setU_start_date_time(""+DateFromDevice);
                            udm.setU_end_date_time(""+DateFromDevice);
                            udm.setU_ble_address(""+SaveSharedPreference.getDeviceEldId(context));
                            udm.setU_end_ododmeter(""+myodo);
                            udm.setU_flag_status("updating");

                            String recoredJson = gson.toJson(udm);

                            long yourmilliseconds = System.currentTimeMillis();
                            DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                            dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                            Date resultdate = new Date(yourmilliseconds);
                            String recordtime = dateFormat.format(resultdate);

                            UnidentifiedDbModel unidentifiedDbModel = new UnidentifiedDbModel();
                            unidentifiedDbModel.setU_time(recordtime);
                            unidentifiedDbModel.setU_record_obj(recoredJson);
                            dbLogs.addUnIdentifiedRecodModel(unidentifiedDbModel);
                        }
                    }

//                    UnidentifiedDataModel udm=new UnidentifiedDataModel();
//                    udm.setU_odometer(""+myodo);
//                    udm.setU_enginespeed(""+engineSpeed);
//                    udm.setU_road_speed(""+roadspeed);
//                    udm.setU_lattmin(""+latmin);
//                    udm.setU_lonnmin(""+lonmin);
//                    udm.setU_day(""+day);
//                    udm.setU_month(""+month);
//                    udm.setU_year(""+year);
//                    udm.setU_hour(""+hour);
//                    udm.setU_min(""+min);
//                    udm.setU_second(""+sec);
//
//                    String recoredJson= gson.toJson(udm);
//                    DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
//                    Calendar cal = Calendar.getInstance();
//                    String recordtime = dateFormat.format(cal.getTime());
//
//                     UnidentifiedDbModel unidentifiedDbModel=new UnidentifiedDbModel();
//                    unidentifiedDbModel.setU_time(recordtime);
//                    unidentifiedDbModel.setU_record_obj(recoredJson);
//                    dbLogs.addUnIdentifiedRecodModel(unidentifiedDbModel);

                }
            }
        }


    }


    private void sendCommand(TxStruct command) {
        String prefix = "";
        if (bluetoothSocket != null) {
            try {
                // if(btConnected) {
                bluetoothSocket.getOutputStream().write(command.getBuf(), 0, command.getLen());
                //}else{
//                    this.runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            Toast.makeText(BaseActivity.this,"Bluetooth Disconnected",Toast.LENGTH_SHORT).show();
//                        }
//                    });

                // }
            } catch (IOException e) {
                Log.e(TAG, "Send Command Socket Closed", e);
            }
        } else {
            disconnect();
        }
    }


    private int cksum(byte[] commandBytes) {
        int count = 0;

        for (int i = 1; i < commandBytes.length; i++) {
            count += uByte(commandBytes[i]);
        }

        return (byte) (~(count & 0xFF) + (byte) 1);
    }

    private int cksum(byte[] data, int numbytes) {
        int count = 0;

        for (int i = 0; i < numbytes; i++) {
            count += uByte(data[i]);
        }
        return (byte) (~(count & 0xFF) + (byte) 1);
    }

    private int uByte(byte b) {
        return (int) b & 0xFF;
    }

    private void init_j1939() {
        //bluetoothIcon.setIcon(getResources().getDrawable(R.drawable.bluetooth_connected));
        m_buffer = new byte[4096];
        m_count = 0;
        // trimUntil = 0;
        long[] initPGN_AddFilter = {61444, 65262, 65263, 65265, 65260, 65217, 65254, 65253, 65267, 65226, 65227};

        for (long pgn : initPGN_AddFilter) {
            sendCommand(filterAddDelJ1939((byte) 0, pgn, true));
        }
        // if(btConnected==true) {driv
        Timer timer = new Timer();
        timer.schedule(new RequestVinAfterEvery3Sec(), 3000, 3000);
        //}
    }

    class RequestForUnidentifiedLgsTimer extends TimerTask {
        public void run() {
            if (bluetoothConnected) {
                if (btConnected == true) {

                    sendCommand(requestRecordBatch());
                    sendCommand(requestRecordDiscard());
                    sendCommand(requestNumberOfRecords());
                    //System.out.println("Vin requested");
                }
            }

        }
    }

    public TxStruct filterAddDelJ1939(byte port, long pgnLong, boolean add) {
        byte[] pgn = new byte[3];

        pgn[0] = (byte) ((pgnLong >> 16) & 0xFF);
        pgn[1] = (byte) ((pgnLong >> 8) & 0xFF);
        pgn[2] = (byte) ((pgnLong) & 0xFF);

        byte[] message = new byte[8];
        byte[] stuffed = new byte[17];
        int cnt;

        message[0] = 0;
        message[1] = 6;
        message[2] = (byte) (add ? FA_J1939 : FD_J1939);
        message[3] = port;
        System.arraycopy(pgn, 0, message, 4, 3);

        message[7] = (byte) cksum(message);


        // Tack on beginning of string marker

        stuffed[0] = RS232_FLAG;


        int esc_cnt = 1;

        // Bytestuff
        for (cnt = 0; cnt < 8; cnt++) {
            if (message[cnt] == RS232_FLAG) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_FLAG;
            } else if (message[cnt] == RS232_ESCAPE) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_ESCAPE;
            } else {
                stuffed[cnt + esc_cnt] = message[cnt];
            }
        }
        return new TxStruct(stuffed, cnt + esc_cnt);
    }

    private TxStruct requestPGNJ1939(byte port, long pgnLong) {
        // c0 00 0a 05 00 pp gg nn 00 00 00 ff xx
        //                  PGN
        byte[] pgn = new byte[3];
        byte[] stuffed = new byte[30];

        pgn[0] = (byte) ((pgnLong) & 0xFF);
        pgn[1] = (byte) ((pgnLong >> 8) & 0xFF);
        pgn[2] = (byte) ((pgnLong >> 16) & 0xFF);

        byte[] message = new byte[14];
        int cnt;

        message[0] = 0;
        message[1] = (byte) (message.length - 2);
        message[2] = TX_J1939;
        message[3] = port;
        System.arraycopy(new byte[]{(byte) 0x00, (byte) 0xEA, (byte) 0x00}, 0, message, 4, 3);

        message[7] = (byte) 255;    // destination addr
        message[8] = (byte) 252;                // source addr
        message[9] = 6;                // priority

        System.arraycopy(pgn, 0, message, 10, 3);

        message[13] = (byte) cksum(message);

        // Tack on beginning of string marker
        stuffed[0] = RS232_FLAG;
        int esc_cnt = 1;
        // bytestuff
        for (cnt = 0; cnt < message.length; cnt++) {
            if (message[cnt] == RS232_FLAG) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_FLAG;
            } else if (message[cnt] == RS232_ESCAPE) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_ESCAPE;
            } else {
                stuffed[cnt + esc_cnt] = message[cnt];
            }
        }
        //System.out.println("Stuffed cnt+esc_cnt "+Arrays.toString(stuffed) + "len "+ cnt+esc_cnt);
        return new TxStruct(stuffed, cnt + esc_cnt);
    }

    private TxStruct driverLogin(String driverid) {

        byte arr[] = driverid.getBytes();
        byte[] message = new byte[8];
        message[0] = 0;
        message[1] = 6;
        message[2] = (byte) VNA_MSG_LOGIN; // 85
        message[3] = arr[0];
        message[4] = 0;
        message[5] = 0;
        message[6] = 0;
        message[7] = (byte) cksum(message, 7);

        int size = message.length * 2 + 1;
        byte[] stuffed = new byte[size];
        int cnt; // Tack on beginning of string marker
        stuffed[0] = RS232_FLAG;
        int esc_cnt = 1;
        // bytestuff
        for (cnt = 0; cnt < message.length; cnt++) {
            if (message[cnt] == RS232_FLAG) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_FLAG;
            } else if (message[cnt] == RS232_ESCAPE) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_ESCAPE;
            } else {
                stuffed[cnt + esc_cnt] = message[cnt];
            }
        }

        return new TxStruct(stuffed, cnt + esc_cnt);
    }


    private TxStruct requestRecordDiscard() {
        byte[] message = new byte[4];
        message[0] = 0;
        message[1] = 2;
        message[2] = VNA_MSG_REC_DISCARD;
        message[3] = (byte) cksum(message, 3);

        int size = message.length * 2 + 1;
        byte[] stuffed = new byte[size];
        int cnt; // Tack on beginning of string marker
        stuffed[0] = RS232_FLAG;
        int esc_cnt = 1;
        // bytestuff
        for (cnt = 0; cnt < message.length; cnt++) {
            if (message[cnt] == RS232_FLAG) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_FLAG;
            } else if (message[cnt] == RS232_ESCAPE) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_ESCAPE;
            } else {
                stuffed[cnt + esc_cnt] = message[cnt];
            }
        }

        return new TxStruct(stuffed, cnt + esc_cnt);
    }

    private TxStruct requestRecordBatch() {
        byte[] message = new byte[6];
        message[0] = 0;
        message[1] = 4;
        message[2] = (byte) VNA_MSG_REQ;
        message[3] = VNA_MSG_REC_BATCH;
        message[4] = 8; // request 8 records, the maximum
        message[5] = (byte) cksum(message, 5);

        int size = message.length * 2 + 1;
        byte[] stuffed = new byte[size];
        int cnt; // Tack on beginning of string marker
        stuffed[0] = RS232_FLAG;
        int esc_cnt = 1;
        // bytestuff
        for (cnt = 0; cnt < message.length; cnt++) {
            if (message[cnt] == RS232_FLAG) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_FLAG;
            } else if (message[cnt] == RS232_ESCAPE) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_ESCAPE;
            } else {
                stuffed[cnt + esc_cnt] = message[cnt];
            }
        }

        return new TxStruct(stuffed, cnt + esc_cnt);
    }

    private TxStruct requestNumberOfRecords() {
        byte[] message = new byte[5];
        message[0] = 0;
        message[1] = 3;
        message[2] = (byte) VNA_MSG_REQ;
        message[3] = VNA_MSG_REC_TOTAL;
        message[4] = (byte) cksum(message, 4);

        int size = message.length * 2 + 1;
        byte[] stuffed = new byte[size];
        int cnt; // Tack on beginning of string marker
        stuffed[0] = RS232_FLAG;
        int esc_cnt = 1;
        // bytestuff
        for (cnt = 0; cnt < message.length; cnt++) {
            if (message[cnt] == RS232_FLAG) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_FLAG;
            } else if (message[cnt] == RS232_ESCAPE) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_ESCAPE;
            } else {
                stuffed[cnt + esc_cnt] = message[cnt];
            }
        }

        return new TxStruct(stuffed, cnt + esc_cnt);
    }

    class TxStruct {
        private byte[] buf;
        private int len;

        public TxStruct()

        {
            buf = new byte[10];
            len = 0;
        }

        public TxStruct(int bufSize, int len) {
            buf = new byte[bufSize];
            this.len = len;
        }

        public TxStruct(byte[] buf, int len) {
            this.buf = buf;
            this.len = len;
        }

        public void setLen(int length) {
            len = length;
        }

        public int getLen() {
            return len;
        }

        public void setBuf(int pos, byte data) {
            if (pos >= 0 && pos < buf.length) buf[pos] = data;
        }

        public byte[] getBuf() {
            return buf;
        }
    }

    private void init_j1708() {

        int[] initPID_AddFilter = {190, 245, 247, 84};
        int[] initPID_TxFilter = {74, 237 };
        for (int pid : initPID_AddFilter) {
            sendCommand(filterAddJ1708(pid));
        }
        for (int pid : initPID_TxFilter) {
            sendCommand(filterAddJ1708(pid));
            sendCommand(globalRequestJ1708(pid));
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Log.e(TAG, "Sleep interruption", e);
            }
        }

    }

    private TxStruct filterAddJ1708(int pid) {
        byte[] message = new byte[6];

        message[0] = 0;
        message[1] = 4;
        message[2] = FA_J1708;
        message[3] = (byte) (pid >> 8);
        message[4] = (byte) pid;
        message[5] = (byte) cksum(message, 5);

        int size = message.length * 2 + 1;
        byte[] stuffed = new byte[size];
        int cnt;// Tack on beginning of string marker
        stuffed[0] = RS232_FLAG;
        int esc_cnt = 1;
        // bytestuff
        for (cnt = 0; cnt < message.length; cnt++) {
            if (message[cnt] == RS232_FLAG) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_FLAG;
            } else if (message[cnt] == RS232_ESCAPE) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_ESCAPE;
            } else {
                stuffed[cnt + esc_cnt] = message[cnt];
            }
        }

        return new TxStruct(stuffed, cnt + esc_cnt);
    }

    private TxStruct globalRequestJ1708(int pid) {
        byte[] message = new byte[9];

        message[0] = 0;
        message[1] = 7;
        message[2] = TX_J1708;
        message[3] = (byte) 180; // mid
        message[4] = 0x00; // pid
        message[5] = 0x00; // pid
        message[6] = 3; // pri
        message[7] = (byte) pid; // request pid
        message[8] = (byte) cksum(message, 8);

        int size = message.length * 2 + 1;
        byte[] stuffed = new byte[size];
        int cnt; // Tack on beginning of string marker
        stuffed[0] = RS232_FLAG;
        int esc_cnt = 1;
        // bytestuff
        for (cnt = 0; cnt < message.length; cnt++) {
            if (message[cnt] == RS232_FLAG) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_FLAG;
            } else if (message[cnt] == RS232_ESCAPE) {
                stuffed[cnt + esc_cnt] = RS232_ESCAPE;
                esc_cnt++;
                stuffed[cnt + esc_cnt] = RS232_ESCAPE_ESCAPE;
            } else {
                stuffed[cnt + esc_cnt] = message[cnt];
            }
        }
        return new TxStruct(stuffed, cnt + esc_cnt);
    }


    public void fetchCityStateForUnidentifiedLogs(String lat, String lon, final int recordid){

        String appendedURL= lat + "," +lon+ ",100&mode=retrieveAddresses";
        Request request = new Request.Builder().url(TMSConstant.GEO_CODE_REVERSE_API+appendedURL).build();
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
                    String resp = "";
                    JSONObject JsonResponse;
                    JSONArray view;
                    JSONArray resultArray=null;
                    Context context;
                    String purpose;

                    JSONObject jsonNew = null;
                    try
                    {
                        jsonNew = new JSONObject(response.body().string());
                        JsonResponse = jsonNew.getJSONObject("Response");
                        //System.out.println("JsonNew --> "+jsonNew);
                        view = JsonResponse.getJSONArray("View");
                        //System.out.println("View --> "+view);
                        JSONObject tmp = null;
                        JSONObject resultTmp = null;
                        JSONObject location = null;
                        JSONObject addressTmp = null;
                        JSONObject address = null;
                        //System.out.println("lenght +"+view.length());
                        for(int n = 0; n < view.length(); n++)
                        {
                            tmp = view.getJSONObject(n);
                            resultArray = tmp.getJSONArray("Result");
                        }
                        //tmp = view.getJSONObject(0);

                        String statename="",cityname="";
                        if (resultArray != null)
                        {
                            for(int n = 0; n < resultArray.length(); n++)
                            {
                                resultTmp = resultArray.getJSONObject(n);
                                location = resultTmp.getJSONObject("Location");
                                addressTmp = location.getJSONObject("Address");
                                statename = addressTmp.getString("State");
                                cityname = addressTmp.getString("City");
                                System.out.println("State: --> " + statename);
                                System.out.println("County: --> " + cityname);

                            }
                        }

                        UnidentifiedDbModel lastrecord=dbLogs.getSpecificUnidentifiedRecord(recordid);
                        Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                        UnidentifiedDataModel uDataModel = gson.fromJson(lastrecord.getU_record_obj(), type);
                        uDataModel.setU_start_city(""+cityname);
                        uDataModel.setU_start_state(""+statename);
                        dbLogs.updateUnidentifiedRecord(uDataModel,lastrecord);

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }


//                    respString= response.body().string();
//                    System.out.println("bh7=response.body()   respString==" + respString);
//                    try {
//                        json = new JSONObject(respString);
//
//                        msg = json.getString("message");
//                        if (msg.equals("success")) {
//                            System.out.println("bh7=response    msg==" + msg);
//                            callBackTohandler(msg);
//                        }else {
//                            callBackTohandler(msg);
//                        }
//
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                    }
                }


            }
        });
    }

    public void fetchCityStateForUnidentifiedLogs2(String lat, String lon, final int recordid){

        String appendedURL= lat + "," +lon+ ",100&mode=retrieveAddresses";
        Request request = new Request.Builder().url(TMSConstant.GEO_CODE_REVERSE_API+appendedURL).build();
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
                    String resp = "";
                    JSONObject JsonResponse;
                    JSONArray view;
                    JSONArray resultArray=null;
                    Context context;
                    String purpose;

                    JSONObject jsonNew = null;
                    try
                    {
                        jsonNew = new JSONObject(response.body().string());
                        JsonResponse = jsonNew.getJSONObject("Response");
                        //System.out.println("JsonNew --> "+jsonNew);
                        view = JsonResponse.getJSONArray("View");
                        //System.out.println("View --> "+view);
                        JSONObject tmp = null;
                        JSONObject resultTmp = null;
                        JSONObject location = null;
                        JSONObject addressTmp = null;
                        JSONObject address = null;
                        //System.out.println("lenght +"+view.length());
                        for(int n = 0; n < view.length(); n++)
                        {
                            tmp = view.getJSONObject(n);
                            resultArray = tmp.getJSONArray("Result");
                        }
                        //tmp = view.getJSONObject(0);

                        String statename="",cityname="";
                        if (resultArray != null)
                        {
                            for(int n = 0; n < resultArray.length(); n++)
                            {
                                resultTmp = resultArray.getJSONObject(n);
                                location = resultTmp.getJSONObject("Location");
                                addressTmp = location.getJSONObject("Address");
                                statename = addressTmp.getString("State");
                                cityname = addressTmp.getString("City");
                                System.out.println("State: --> " + statename);
                                System.out.println("County: --> " + cityname);

                            }
                        }

                        UnidentifiedDbModel lastrecord=dbLogs.getSpecificUnidentifiedRecord(recordid);
                        Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
                        UnidentifiedDataModel uDataModel = gson.fromJson(lastrecord.getU_record_obj(), type);
                        uDataModel.setU_end_city(""+cityname);
                        uDataModel.setU_end_state(""+statename);
                        dbLogs.updateUnidentifiedRecord(uDataModel,lastrecord);
                    }
                    catch (JSONException e)
                    {
                        e.printStackTrace();
                    }

                }
            }
        });
    }

    public void GetCityAndStateNameNew(final Context context, final String purpose)
    {
        String resp = "";

        String url = "https://reverse.geocoder.api.here.com/6.2/reversegeocode.json?app_id=bmydLdqLE3bFlEasv3CA&app_code=Dbl8xqPyQHAXx2AmXBPKhQ&gen=5&prox=" + CustomApplication.getInstance().getLatitude() + "," + CustomApplication.getInstance().getLogitude() + ",100&mode=retrieveAddresses";

        Request request = new Request.Builder().url(url).build();
        client.newCall(request).enqueue(new Callback()
        {
            @Override
            public void onFailure(Call call, IOException e)
            {
                System.out.println("Resp failure  getCity ASYNC -->");
                if ("logs".equals(purpose))
                {
                    UploadLogs uploadLogs = new UploadLogs(context, "logs");
                    try
                    {
                        result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                    }
                    catch (ExecutionException | InterruptedException e1)
                    {
                        e1.printStackTrace();
                    }
                }
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException
            {
                JSONObject JsonResponse;
                JSONArray view;
                JSONArray resultArray = null;

                if (!response.isSuccessful())
                {
                    city = "couldn't retrieve";
                    state = "couldn't retrieve";

                    if ("logs".equals(purpose))
                    {
                        UploadLogs uploadLogs = new UploadLogs(context, "logs");
                        try {
                            result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                        } catch (ExecutionException | InterruptedException e)
                        {
                            e.printStackTrace();
                        }
                    }


                    throw new IOException("Unexpected code " + response);

                }
                else
                {
                    Headers responseHeaders = response.headers();
                    for (int i = 0, size = responseHeaders.size(); i < size; i++)
                    {
                        System.out.println(responseHeaders.name(i) + ": " + responseHeaders.value(i));
                    }
                    JSONObject jsonNew = null;
                    try
                    {
                        jsonNew = new JSONObject(response.body().string());
                        JsonResponse = jsonNew.getJSONObject("Response");
                        //System.out.println("JsonNew --> "+jsonNew);
                        view = JsonResponse.getJSONArray("View");
                        //System.out.println("View --> "+view);
                        JSONObject tmp = null;
                        JSONObject resultTmp = null;
                        JSONObject location = null;
                        JSONObject addressTmp = null;
                        JSONObject address = null;
                        //System.out.println("lenght +"+view.length());
                        for(int n = 0; n < view.length(); n++)
                        {
                            tmp = view.getJSONObject(n);
                            resultArray = tmp.getJSONArray("Result");
                        }
                        //tmp = view.getJSONObject(0);


                        if (resultArray != null)
                        {
                            for(int n = 0; n < resultArray.length(); n++)
                            {
                                resultTmp = resultArray.getJSONObject(n);
                                location = resultTmp.getJSONObject("Location");
                                addressTmp = location.getJSONObject("Address");
                                state = addressTmp.getString("State");
                                city = addressTmp.getString("City");
                            }
                        }

                    }
                    catch (JSONException e)
                    {
                        e.printStackTrace();
                    }
                    if ("logs".equals(purpose))
                    {
                        UploadLogs uploadLogs = new UploadLogs(context, "logs");
                        try
                        {
                            result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                        }
                        catch (ExecutionException | InterruptedException e)
                        {
                            e.printStackTrace();
                        }
                    }
                }
            }
        });
        //return response.body().string();

    }

    public void GetCityAndStateForLoginAndEngineHours(final Context context, final String purpose, final String evCode)
    {
        String resp = "";
        String url = "https://reverse.geocoder.api.here.com/6.2/reversegeocode.json?app_id=bmydLdqLE3bFlEasv3CA&app_code=Dbl8xqPyQHAXx2AmXBPKhQ&gen=5&prox=" + CustomApplication.getInstance().getLatitude() + "," + CustomApplication.getInstance().getLogitude() + ",100&mode=retrieveAddresses";
        Request request = new Request.Builder().url(url).build();
        client.newCall(request).enqueue(new Callback()
        {
            @Override
            public void onFailure(Call call, IOException e)
            {
                cityName = "couldn't retrieve";
                stateName = "couldn't retrieve";
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException
            {
                JSONObject JsonResponse;
                JSONArray view;
                JSONArray resultArray = null;

                if (!response.isSuccessful())
                {
                    cityName = "couldn't retrieve";
                    stateName = "couldn't retrieve";
                    throw new IOException("Unexpected code " + response);
                }
                else
                {
                    Headers responseHeaders = response.headers();
                    for (int i = 0, size = responseHeaders.size(); i < size; i++)
                    {
                        System.out.println(responseHeaders.name(i) + ": " + responseHeaders.value(i));
                    }
                    JSONObject jsonNew = null;
                    try
                    {
                        jsonNew = new JSONObject(response.body().string());
                        JsonResponse = jsonNew.getJSONObject("Response");
                        view = JsonResponse.getJSONArray("View");
                        JSONObject tmp = null;
                        JSONObject resultTmp = null;
                        JSONObject location = null;
                        JSONObject addressTmp = null;
                        JSONObject address = null;
                        for(int n = 0; n < view.length(); n++)
                        {
                            tmp = view.getJSONObject(n);
                            resultArray = tmp.getJSONArray("Result");
                        }

                        if (resultArray != null)
                        {
                            for(int n = 0; n < resultArray.length(); n++)
                            {
                                resultTmp = resultArray.getJSONObject(n);
                                location = resultTmp.getJSONObject("Location");
                                addressTmp = location.getJSONObject("Address");
                                cityName = addressTmp.getString("City");
                                stateName = addressTmp.getString("State");
                            }
                        }

                    }
                    catch (JSONException e)
                    {
                        e.printStackTrace();
                    }
                    if ("login".equals(purpose))
                    {
                        CSVLoginLogoutDBmodel cld = new CSVLoginLogoutDBmodel();
                        cld.setEld_user_name("" + SaveSharedPreference.getDriverName(context));
                        long yourmilliseconds = System.currentTimeMillis();
                        SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");
                        Date resultdate = new Date(yourmilliseconds);
                        cld.setEventDate("" + getMMddyyFormatDate(df.format(resultdate)));
                        cld.setEventTime("" + getHHmmssFormat());
                        cld.setLoginCityName(cityName);
                        cld.setLoginStateName(stateName);
                        if (total_engine_hrs == null) {

                            cld.setTotal_engine_hours("0.0");
                        }
                        else
                        {
                            cld.setTotal_engine_hours("" + total_engine_hrs);
                        }
                        Double myDouble = Double.parseDouble(getOdoMeterReading);
                        Integer intval = Integer.valueOf(myDouble.intValue());
                        cld.setTotal_vehicle_miles("" + intval);
                        cld.setEventCode("" + evCode);
                        dbLogs.addLoginLogoutActivityRecord(cld);
                    }
                    else if ("engineActivity".equals(purpose))
                    {
                        CSVEngineActivityDbmodel engine = new CSVEngineActivityDbmodel();
                        String Vinvalue = SaveSharedPreference.getVInNumber(context);

                        if (!SaveSharedPreference.getTruckUnitNo(context).equals("0") && !Vinvalue.equals("0"))
                        {
                            if (Vinvalue.length() >= 17) {
                                engine.setEventCode("" + evCode);
                                long yourmilliseconds = System.currentTimeMillis();
                                SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");
                                Date resultdate = new Date(yourmilliseconds);
                                engine.setEvenstDate("" + getMMddyyFormatDate(df.format(resultdate)));
                                engine.setEventTime("" + getHHmmssFormat());
                                engine.setEngineCityName(cityName);
                                engine.setEngineStateName(stateName);
                                Double myDouble = Double.parseDouble(getOdoMeterReading);
                                Integer intval = Integer.valueOf(myDouble.intValue());
                                engine.setTotal_vehicle_miles("" + intval);
                                if (total_engine_hrs == null)
                                {
                                    engine.setTotal_engine_hours("0.0");
                                }
                                else
                                {
                                    engine.setTotal_engine_hours("" + total_engine_hrs);
                                }

                                engine.setE_lattitude("" + CustomApplication.getInstance().getLatitude());
                                engine.setE_longitude("" + CustomApplication.getInstance().getLogitude());
                                engine.setCMVpowerUnitNo("" + SaveSharedPreference.getTruckUnitNo(context));
                                engine.setCMVvin("" + SaveSharedPreference.getVInNumber(context));
                                engine.setTrailerNo("" + SaveSharedPreference.getTrailorNo(context));
                                String shipid = SaveSharedPreference.getTripId(context);
                                String mystring[] = shipid.split(Pattern.quote("|"));
                                engine.setShipping_doc_number("" + mystring[0]);
                                dbLogs.addEngineActivityRecord(engine);
                            }
                        }
                    }
                }
            }
        });

    }

    public class GetCityAndStateName extends AsyncTask<String, Void, String> {
        String resp = "";
        JSONObject JsonResponse;
        JSONArray view;
        JSONArray resultArray;
        Context context;
        String purpose;

        public GetCityAndStateName(Context context, String purpose)
        {
            this.context = context;
            this.purpose = purpose;
        }

        protected void onPreExecute() {
            super.onPreExecute();
        }

        protected String doInBackground(String... urls)
        {
            try
            {
                run("https://reverse.geocoder.api.here.com/6.2/reversegeocode.json?app_id=bmydLdqLE3bFlEasv3CA&app_code=Dbl8xqPyQHAXx2AmXBPKhQ&gen=5&prox=" + CustomApplication.getInstance().getLatitude() + "," + CustomApplication.getInstance().getLogitude() + ",100&mode=retrieveAddresses");
                //return getResponse;
            }
            catch (Exception e)
            {
                return null;
            }
            return "0";
        }

        public void run(String url) throws Exception
        {
            Request request = new Request.Builder().url(url).build();
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    System.out.println("Resp failure  getCity ASYNC -->");
                    if ("logs".equals(purpose)) {
                        UploadLogs uploadLogs = new UploadLogs(context, "logs");
                        try
                        {
                            result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                        }
                        catch (ExecutionException | InterruptedException e1)
                        {
                            e1.printStackTrace();
                        }
                    }
                    e.printStackTrace();
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        city = "couldn't retrieve";
                        state = "couldn't retrieve";
                        //System.out.println("bh inside remain days 1 purpose====" + purpose);
                        //  if(CustomApplication.checkInternetFlag==true) {
                        if ("logs".equals(purpose)) {
                            UploadLogs uploadLogs = new UploadLogs(context, "logs");
                            try {
                                result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                            } catch (ExecutionException e) {
                                e.printStackTrace();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }


                        throw new IOException("Unexpected code " + response);
//                        }else{
//                            //bulk insert into db
//                            System.out.println("xx --> NO int");
//                        }
                    } else {
                        Headers responseHeaders = response.headers();
                        for (int i = 0, size = responseHeaders.size(); i < size; i++)
                        {
                            System.out.println(responseHeaders.name(i) + ": " + responseHeaders.value(i));
                        }
                        JSONObject jsonNew = null;
                        try
                        {
                            jsonNew = new JSONObject(response.body().string());
                            JsonResponse = jsonNew.getJSONObject("Response");
                            //System.out.println("JsonNew --> "+jsonNew);
                            view = JsonResponse.getJSONArray("View");
                            //System.out.println("View --> "+view);
                            JSONObject tmp = null;
                            JSONObject resultTmp = null;
                            JSONObject location = null;
                            JSONObject addressTmp = null;
                            JSONObject address = null;
                            //System.out.println("lenght +"+view.length());
                            for(int n = 0; n < view.length(); n++)
                            {
                                tmp = view.getJSONObject(n);
                                resultArray = tmp.getJSONArray("Result");
                            }
                            //tmp = view.getJSONObject(0);


                            if (resultArray != null)
                            {
                                for(int n = 0; n < resultArray.length(); n++)
                                {
                                    resultTmp = resultArray.getJSONObject(n);
                                    location = resultTmp.getJSONObject("Location");
                                    addressTmp = location.getJSONObject("Address");
                                    state = addressTmp.getString("State");
                                    city = addressTmp.getString("City");
                                    //System.out.println("State --> " + state);
                                    //System.out.println("County --> " + city);
                                }
                            }


                            //resultTmp = resultArray.getJSONObject(0);


//                            locationInfoModel.setLon(CustomApplication.getInstance().getLogitude());
//                            locationInfoModel.setLat(CustomApplication.getInstance().getLatitude());
//                            locationInfoModel.setCity_name(city);
//                            locationInfoModel.setState_name(state);
//                            SaveSharedPreference.saveLocationInfoModel(context, locationInfoModel);

                            //     System.out.println("bh locationInfomdel 2 --> " + locationInfoModel.toString());
                        }
                        catch (JSONException e)
                        {
                            e.printStackTrace();
                        }
                        if ("logs".equals(purpose))
                        {
                            UploadLogs uploadLogs = new UploadLogs(context, "logs");
                            try
                            {
                                result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                            }
                            catch (ExecutionException | InterruptedException e)
                            {
                                e.printStackTrace();
                            }
                        }


//                    }else{
//                             // bulk insert data into db
//                             System.out.println("xx --> NO int else loop");
//                         }
                    }
                }
            });
            //return response.body().string();
        }

        protected void onPostExecute(String getResponse) {

            super.onPostExecute(getResponse);
        }
    }


    private void UploadDummyRecord() {
        if (dummyList.size() != 0) {
            System.out.println("bh list UploadDummyRecord size== " + dummyList.size());
            for (int i = 0; i < dummyList.size(); i++) {

                DummyDataUploadModel dm = dummyList.get(i);
                String myend_time = dm.getD_end_time();
                String myend_date = dm.getD_end_date();
                System.out.println("bh  ================================================== ");
                System.out.println("bh  UploadDummyRecord list data== " + dm.toString());
                System.out.println("bh  UploadDummyRecord myend_time== " + myend_time);
                System.out.println("bh  UploadDummyRecord myend_date== " + myend_date);
                System.out.println("bh  ================================================== ");
                prepareUploadRequest(myend_date, myend_time+":00");
            }
            dummyList.clear();
        }
    }

    public void fetchLocation(final Context context, final String purpose)
    {
        //SmartLocation.with(context).location().stop();
        //locationChecker.removeCallbacks(locationCheckTask);

        if (CustomApplication.checkInternetFlag == true)
        {
            /*GetCityAndStateName getCityAndStateName = new GetCityAndStateName(context, purpose);
            getCityAndStateName.execute();*/

            GetCityAndStateNameNew(context, purpose);
        }
        else
        {
            System.out.println("xx no int No geo code call==");
            if ("logs".equals(purpose))
            {
                UploadLogs uploadLogs = new UploadLogs(context, "logs");
                try
                {
                    result = uploadLogs.execute(UploadLogsAPI + SaveSharedPreference.getToken(context)).get();
                }
                catch (ExecutionException | InterruptedException e1)
                {
                    e1.printStackTrace();
                }
            }


            //  prepareUploadRequest(GetCurrentDateForDB(), GetCurrentTimeStringFormatForDB());
            //AfterResponseConditionCheck(context, "");
        }


    }

    public String CovertAppDateToDbFormattedDate(String appFormattedDate) {
        String inputPatternNew = "dd-MM-yyyy";
        String outputPatternNew = "yyyy-MM-dd";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);

        Date dateNew = null;
        String dbFormattedDate = "";

        try {
            dateNew = inputFormatNew.parse(appFormattedDate);
            dbFormattedDate = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return dbFormattedDate;
    }

    public void showBLEprogressDialoge(String msg, Context context)
    {
        if (bleProgressDialogue == null)
        {
            bleProgressDialogue = new ProgressDialog(context);
        }
        bleProgressDialogue.setIndeterminate(true);
        bleProgressDialogue.setCancelable(true);
        bleProgressDialogue.setMessage(msg);
        bleProgressDialogue.show();
    }

    class RequestVinAfterEvery3Sec extends TimerTask {
        public void run() {
            if (bluetoothConnected) {
                if (btConnected == true) {
                    sendCommand(requestPGNJ1939((byte) 0, 65260));
                    //System.out.println("Vin requested");
                }
            }

        }
    }


    class AskManuallyEnterVindiogueTimer extends CountDownTimer {
        long tmp;
        Context context;
        boolean askalertflag;

        public AskManuallyEnterVindiogueTimer(long millisInFuture, long countDownInterval, Context context, boolean askalertflag) {
            super(millisInFuture, countDownInterval);
            tmp = millisInFuture;
            this.context = context;
            this.askalertflag = askalertflag;
        }

        @Override
        public void onTick(long millisUntilFinished) {
            long millis = millisUntilFinished;
            System.out.println("bh Vin searching..=" + millis);
        }

        @Override
        public void onFinish() {
            System.out.println("bh time ends Vin searching stops ask for manual entry..");
            if ("".equals(vin.trim()) || vin.trim().isEmpty() || vin == null) {
                askVinAlertFlag = true;
                AskvinAlert(askVinAlertFlag); // remove
            }

        }
    }

    public void AskvinAlert(final boolean askVinAlertFlag)
    {
        if (askVinAlertFlag)
        {
            if (bleProgressDialogue != null)
                bleProgressDialogue.cancel();
            materialCustomDilogue();
        }
    }

    public void materialCustomDilogue() {

        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if ("fromList".equals(calledFrom)) {
                    if (bleProgressDialogue != null)
                        bleProgressDialogue.cancel();
                    if (!BaseActivity.this.isFinishing())
                    {
                        new MaterialDialog.Builder(BaseActivity.this)
                                .content("Couldn't not find vin number. Please select or add a truck and add a vin number in the next screen")
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback() {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                        System.out.println("bh inside alert clicked Entered vin ==" + vin);

                                        Intent intent = new Intent(BaseActivity.this, DriverDetailsActivity.class);
                                        startActivity(intent);
                                    }
                                })
                                .show();
                    }
                }
            }
        });
    }


    public void materialCustomDilogueForFirmwareUpdate(final String versionStatus) {
        Log.e("TAG","my firmware status version"+versionStatus);
        if(versionStatus.equals(0)){
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(context,"Status : No updates Available",Toast.LENGTH_LONG).show();
                }
            });
        }else {

            this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    //if ("fromList".equals(calledFrom))
                    {
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();

                        if (!BaseActivity.this.isFinishing())
                        {
                            new MaterialDialog.Builder(BaseActivity.this)
                                    .content("Update Version Found "+versionStatus+". Do you want to update Firmware?")
                                    .positiveText("OK")
                                    .onPositive(new MaterialDialog.SingleButtonCallback() {
                                        @Override
                                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                            System.out.println("updateing firmare starts..........");
                                            mEldManager.StartUpdate(fwUpdateCallback);

                                        }
                                    })
                                    .negativeText("Cancle")
                                    .onNegative(new MaterialDialog.SingleButtonCallback() {
                                        @Override
                                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                            dialog.dismiss();
                                        }
                                    })
                                    .show();
                        }

                    }
                }
            });
        }
    }



    public void prepareUploadRequest(String d_received_date, String d_received_time) {

      //  getEngine_speed = engine_speed;
        getEngine_speed=String.valueOf(finalSpeed);


        getTotal_distance_travelled = total_distance_travelled;
       // getTotal_engine_hrs = total_engine_hrs;

        hoursOfDrivenTime = DriverStatusActivity.txtDriving.getText().toString();
        hoursOfNotDrivenTime = DriverStatusActivity.txtDriverShift.getText().toString();
        weeklyDrivenHours = DriverStatusActivity.txtCycleStatus.getText().toString();

        if (trip_id == null || trip_id.isEmpty()) {
            trip_id = "0";
        }


        String company_id = SaveSharedPreference.getCompanyID(context);
        if (company_id == null || company_id.isEmpty()) {
            company_id = "0";
        }

        String truck_id = SaveSharedPreference.getTractorID(context);
        if (truck_id == null || truck_id.isEmpty()) {
            truck_id = "0";
        }

        String trailer_id = SaveSharedPreference.getSelectedTrailer(context);
        if (trailer_id == null || trailer_id.isEmpty()) {
            trailer_id = "0";
        }

        String co_driver_id = SaveSharedPreference.getCoDriverId(context);
        if (co_driver_id == null || co_driver_id.isEmpty()) {
            co_driver_id = "0";
        }

        if (trailer_unit_no == null || trailer_unit_no.isEmpty()) {
            trailer_unit_no = "0";
        }

        if (fuel_type == null || fuel_type.isEmpty()) {
            fuel_type = "0";
        }

        String driver_id = SaveSharedPreference.getDriverID(context);
        if (driver_id == null || driver_id.isEmpty()) {
            driver_id = "0";
        }

        String driver_no = SaveSharedPreference.getDriverNo(context);
        if (driver_no == null || driver_no.isEmpty()) {
            driver_no = "0";
        }

        String driver_name = SaveSharedPreference.getDriverName(context);
        if (driver_name == null || driver_name.isEmpty()) {
            driver_name = "0";
        }

        String timezone_id = SaveSharedPreference.getTimeZobeID(context);
        if (timezone_id == null || timezone_id.isEmpty()) {
            timezone_id = "0";
        }

        if (getTotal_distance_travelled == null || getTotal_distance_travelled.isEmpty()) {
            getTotal_distance_travelled = "0";
        }

        if (loginFlag == 2) {
            bluetoothConnectedStatus = "4";
        }

        if (bluetoothConnected) {
            bluetoothConnectedStatus = "0";
        }

        if (start_trip == null || start_trip.isEmpty()) {
            start_trip = "0";
        }

        if (end_trip == null || end_trip.isEmpty()) {
            end_trip = "0";
        }

        if (getCurrentStatus == null || getCurrentStatus.isEmpty()) {
            getCurrentStatus = "1";
        }



        if (driver_status_changed == null || driver_status_changed.isEmpty()) {
            driver_status_changed = "0";
        }

        if (trip_status_value == null || trip_status_value.isEmpty()) {
            trip_status_value = "0";
        }

        if (trip_status_changed == null || trip_status_changed.isEmpty()) {
            trip_status_changed = "0";
        }

        if (getTotal_engine_hrs == null || getTotal_engine_hrs.isEmpty() ) {
            getTotal_engine_hrs = "0";
        }

        if (getEngine_speed == null || getEngine_speed.isEmpty()) {
            getEngine_speed = "0";
        }

        if (city == null || city.isEmpty() || city.equals("-")) {
            city = "-";
        }

        if (state == null || state.isEmpty() || state.equals("-")) {
            state = "-";
        }

        String cal_distnace = CheckLatLonDistanceEveryMinute();
        //  String login=String.format("%.4f",cal_distnace);
        if(cal_distnace==null)
        {
            cal_distnace="0";
        }
        //if(bluetoothConnected==false)



        BigDecimal dm = new BigDecimal(cal_distnace);


        double diff =  Double.parseDouble( getOdoMeterReading) - Double.parseDouble(odometerFinalReading);

        if(diff>0){
            odometerFinalReading=getOdoMeterReading;

        }else{
            odometerFinalReading=String.valueOf(String.format("%.2f",(Double.parseDouble(odometerFinalReading))+dm.doubleValue()));

        }

        if (SaveSharedPreference.getOldTripDistance(context) == 0)
        {
            startVehilcleDistance = Float.valueOf(odometerFinalReading);;
            DriverStatusActivity.tripValueInfloat =  Float.valueOf(odometerFinalReading);;
        }
        else
        {
            DriverStatusActivity.tripValueInfloat = SaveSharedPreference.getOldTripDistance(context);
        }



        endTripValueInFloat =  Float.valueOf(odometerFinalReading);
        double subtraction = (endTripValueInFloat - startVehilcleDistance);
        miles_today =(double) SaveSharedPreference.getMilestoday(context);
        float  added_miles = Float.valueOf(String.format("%.1f",((miles_today)+dm.doubleValue())));
        miles_today = (double) (added_miles );
        Log.e("mylog","mylog added miles ="+miles_today);
        SaveSharedPreference.SaveMilesForToday(context, (float)miles_today);
        trip_miles = (double) (subtraction);

        if (Float.valueOf(odometerFinalReading) <= 0.0) {
            final Cursor cursor = dbLogs.getOdometerValuaFromDB();
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    odometerFinalReading = cursor.getString(cursor.getColumnIndex("current_odometer_reading"));
                }
                cursor.close();
                if(Float.valueOf(odometerFinalReading) <= 0.0)
                {
                    odometerFinalReading=String.valueOf(CustomApplication.enteredOdometerValue);
                }
            }
        } else {
            dbLogs.updateOdometerReading(1, odometerFinalReading);
        }



        if (hosErrorId == null || hosErrorId.isEmpty() || "".equals(hosErrorId) || ",".equals(hosErrorId)) {
            hosErrorId = "0";
        }

        String errorId = hosErrorId;

        //List<String> list = Arrays.asList(hosErrorId.split(","));
        List<String> list = new ArrayList<String>(Arrays.asList(errorId.split(",")));
        if (list.contains("1") && (!SaveSharedPreference.getFourteenSixteenHoursErrorStatus(context))) {
            System.out.println("From Base Activity --> hosErrorId = 1 " + errorId);
        } else {
            while (list.remove("1")) ;
            errorId = FormatErrorString(list);
        }

        if (list.contains("2") && (!SaveSharedPreference.getSixtySevntyHourError(context))) {
            System.out.println("From Base Activity --> hosErrorId = 2 " + errorId);
        } else {
            while (list.remove("2")) ;
            errorId = FormatErrorString(list);
        }

        if (list.contains("3") && (!SaveSharedPreference.getSevenEightDaysError(context))) {
            System.out.println("From Base Activity --> hosErrorId = 3 " + errorId);
        } else {
            while (list.remove("3")) ;
            errorId = FormatErrorString(list);
        }

        if (list.contains("4") && (!SaveSharedPreference.getThirtyMinuteBreakError(context))) {
            System.out.println("From Base Activity --> hosErrorId = 4 " + errorId);
        } else {
            while (list.remove("4")) ;
            errorId = FormatErrorString(list);
        }

        if (list.contains("5") && (!SaveSharedPreference.getDrivingOverElevenHours(context))) {
            System.out.println("From Base Activity --> hosErrorId = 5 " + errorId);
        } else {
            while (list.remove("5")) ;
            errorId = FormatErrorString(list);
        }

        if (hosErrorId == null || hosErrorId.isEmpty() || "".equals(hosErrorId) || ",".equals(hosErrorId)) {
            hosErrorId = "0";
        }

        if (errorId == null || errorId.isEmpty() || "".equals(errorId) || ",".equals(errorId)) {
            errorId = "0";
        }

        DriverStatusActivity.hoursOfDrivingInHours = hoursOfDriving / 60;
        DriverStatusActivity.hoursOfDrivingInMinutes = hoursOfDriving % 60;
        DriverStatusActivity.hoursOfNotDrivingInHours = hoursOfNotDriving / 60;
        DriverStatusActivity.hoursOfNotDrivingInMinutes = hoursOfNotDriving % 60;

        //for -negative time makes it zero
        if (DriverStatusActivity.hoursOfDrivingInHours < 0) {
            DriverStatusActivity.hoursOfDrivingInHours = 0;
        }
        if (DriverStatusActivity.hoursOfDrivingInMinutes < 0) {
            DriverStatusActivity.hoursOfDrivingInMinutes = 0;
        }
        if (DriverStatusActivity.hoursOfNotDrivingInHours < 0) {
            DriverStatusActivity.hoursOfNotDrivingInHours = 0;
        }
        if (DriverStatusActivity.hoursOfNotDrivingInMinutes < 0) {
            DriverStatusActivity.hoursOfNotDrivingInMinutes = 0;
        }

        if("1".equals(getCurrentStatus) && "8".equals(trip_status_value))
        {
            driver_status_changed = "1";
            trip_status_changed = "1";
        }


        if("4".equals(getCurrentStatus) && "8".equals(trip_status_value))
        {
            driver_status_changed = "1";
            trip_status_changed = "1";
        }

        curretMileFixedVar = currentmiles;
        SaveSharedPreference.SavecurretMileFixedVariable(context, curretMileFixedVar);




        locationInfoModel.setLon(CustomApplication.getInstance().getLogitude());
        locationInfoModel.setLat(CustomApplication.getInstance().getLatitude());
        locationInfoModel.setCity_name(city);
        locationInfoModel.setState_name(state);
        SaveSharedPreference.saveLocationInfoModel(context, locationInfoModel);



        // if(getCurrentStatus.equals("3") || getCurrentStatus.equals("2") || Logoutflag == true)
        {

            Record upm = new Record();
            upm.setTripId(trip_id);
            upm.setCompanyId(company_id);
            upm.setTruckId(truck_id);
            upm.setTruckUnitNo(SaveSharedPreference.getTruckUnitNo(BaseActivity.this));
            upm.setTrailer_id(trailer_id);
            upm.setTrailer_unit_no(trailer_unit_no);
            upm.setFuel_type(fuel_type);
            upm.setDriverId(driver_id);
            upm.setDriverNo(driver_no);
            upm.setDriverName(driver_name);
            upm.setHos_errors_id(errorId);
            upm.setTimezoneId(timezone_id);
            upm.setCo_driver_id(co_driver_id);
            upm.setTime(d_received_date + " " + d_received_time);
            upm.setLatitude("" + CustomApplication.getInstance().getLatitude());
            upm.setLongitude("" + CustomApplication.getInstance().getLogitude());
            upm.setOdometerReading(odometerFinalReading);
            upm.setDistance("" + cal_distnace);
            upm.setTripMiles(String.format("%.2f", trip_miles));
            upm.setMilesToday(String.format("%.2f", miles_today));
            upm.setCity("-");
            upm.setState("-");
            upm.setStartTrip(start_trip);
            upm.setEndTrip(end_trip);
            upm.setDriverStatus(getCurrentStatus);
            upm.setDriver_status_changed(driver_status_changed);
            upm.setTripStatus(trip_status_value);
            upm.setTrip_status_changed(trip_status_changed);
            upm.setMalfunction_diagnostics_code_id(SPN);
            upm.setStartTimeHr("17.21");//started trip
            upm.setUnidentified_record("0");
            upm.setEld_malfunction("0");
            upm.setExemptDriverStatus(exemptionSelected);// by default zero if any malfunction in eld it will be 1
            upm.setEngineHrs(getTotal_engine_hrs);
            upm.setSpeed(getEngine_speed);
            upm.setHos_d("" + hoursOfDrivenTime);
            upm.setHos_nd("" + hoursOfNotDrivenTime);
            upm.setHos_remaining("0");
            upm.setPrev_distance("" + String.valueOf(previousMiles) + "," + String.valueOf(currentmiles));

            upm.setHos_w("" + weeklyDrivenHours);
            upm.setEld_device_number(SaveSharedPreference.getEldID(context));
            upm.setMobile_device_name("Android");
            upm.setMobile_device_version(""+versionName);
            upm.setBt_connected("" + bluetoothConnectedStatus);
            upm.setEngine_power_up(enginePowerStatus);
            // add to BD js

            Gson gson = new Gson();
            String recoredJson = gson.toJson(upm);
            long yourmilliseconds = System.currentTimeMillis();
            DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
            dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            Date resultdate = new Date(yourmilliseconds);
            String recordtime = dateFormat.format(resultdate);
            RecordTableModel rdm = new RecordTableModel();
            rdm.setTime(offlineDateTime);
            rdm.setRecord_obj(recoredJson);
            dbLogs.addUploadModel(rdm);

            // retrive all record from db
        }

    }

    public void AfterResponseConditionCheck(Context context, String errorId) {
        List<String> list = new ArrayList<String>(Arrays.asList(errorId.split(",")));

        if (list.contains("1")) {
            SaveSharedPreference.FourteenSixteenHoursError(context, true);
            while (list.remove("1")) ;
            hosErrorId = FormatErrorString(list);
        }

        if (list.contains("2")) {
            SaveSharedPreference.SixtySevntyHourError(context, true);
            while (list.remove("2")) ;
            hosErrorId = FormatErrorString(list);
        }

        if (list.contains("3")) {
            SaveSharedPreference.SevenEightDaysError(context, true);
            while (list.remove("3")) ;
            hosErrorId = FormatErrorString(list);
        }

        if (list.contains("4")) {
            SaveSharedPreference.ThirtyMinuteBreakError(context, true);
            while (list.remove("4")) ;
            hosErrorId = FormatErrorString(list);
        }

        if (list.contains("5")) {
            SaveSharedPreference.DrivingOverElevenHours(context, true);
            while (list.remove("5")) ;
            hosErrorId = FormatErrorString(list);
        }

        if (start_trip.equals("0") && end_trip.equals("1")) {
            start_trip = "1";
            end_trip = "0";

            //Calendar c = Calendar.getInstance();
            // System.out.println("Current time => " + c.getTime());
            //SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
            //trip_id = SaveSharedPreference.getCompanyID(context)+SaveSharedPreference.getDriverID(context)+df.format(c.getTime());
            trip_id = SaveSharedPreference.getTripId(context);
            SaveSharedPreference.SaveTripId(context, trip_id);
            System.out.println("Generated new Trip id --> " + trip_id);
            trip_miles = 0;
            SaveSharedPreference.SaveTripMiles(context, 0);
        } else {
            start_trip = "0";
            end_trip = "0";
        }

        driver_status_changed = "0";
        trip_status_changed = "0";

        //  BulkUploadApiListModel.allListClear();


        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);
        previousMiles = SaveSharedPreference.getcurretMileFixedVariable(context);

        if ("1".equals(SaveSharedPreference.GetBluetoothConnectedStatus(context))) {
            bluetoothConnectedStatus = "2";
            SaveSharedPreference.SaveBluetoothConnectedStatus(context, "0");
        }

    }

    public void AfterResponseConditionCheckForDriverStatus(Context context)
    {
        if (start_trip.equals("0") && end_trip.equals("1"))
        {
            start_trip = "1";//When start_trip = 0 and end_trip = 1
            end_trip = "0";//When start_trip = 0 and end_trip = 1

            //Calendar c = Calendar.getInstance();
            // System.out.println("Current time => " + c.getTime());
            //SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss");
            //trip_id = SaveSharedPreference.getCompanyID(context)+SaveSharedPreference.getDriverID(context)+df.format(c.getTime());

            trip_id = SaveSharedPreference.getTripId(context); //When start_trip = 0 and end_trip = 1
            SaveSharedPreference.SaveTripId(context, trip_id);//When start_trip = 0 and end_trip = 1
            System.out.println("Generated new Trip id --> " + trip_id);
            trip_miles = 0;
            SaveSharedPreference.SaveTripMiles(context, 0);
        }
        else
        {
            start_trip = "0"; //trip is continuing
            end_trip = "0"; //trip is continuing
        }

        driver_status_changed = "0";
        trip_status_changed = "0";

        //  BulkUploadApiListModel.allListClear();

        SaveSharedPreference.SaveDriverStatusValueAndTripStatusValue(context, getCurrentStatus, trip_status_value);
        previousMiles = SaveSharedPreference.getcurretMileFixedVariable(context);

        if ("1".equals(SaveSharedPreference.GetBluetoothConnectedStatus(context)))
        {
            bluetoothConnectedStatus = "2";
            SaveSharedPreference.SaveBluetoothConnectedStatus(context,"0");
        }

    }



    public void exitApp()
    {
        if (mEldManager != null)
        {
            mEldManager.DisconnectEld();
        }

        if (OneMinForeGroundService.IS_SERVICE_RUNNING)
        {
            startIntent.setAction(TMSConstant.ACTION.STOPFOREGROUND_ACTION);
            //  OneMinForeGroundService.IS_SERVICE_RUNNING = false;
            stopService(startIntent);
        }
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        int pid = android.os.Process.myPid();
        android.os.Process.killProcess(pid);
        finish();
    }

    public String FormatErrorString(List<String> errorList) {
        StringBuilder csvList = new StringBuilder();
        for (String s1 : errorList) {
            csvList.append(s1);
            csvList.append(",");
        }
        String s2 = csvList.toString();
        System.out.println(s2);

        if (s2.length() > 1) {
            s2 = s2.substring(0, s2.length() - 1);
            System.out.println(s2);
        } else {
            System.out.println("empty " + s2);
        }
        return s2;
    }

    public static boolean isTimeAutomatic(Context c)
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1)
        {
            return Settings.Global.getInt(c.getContentResolver(), Settings.Global.AUTO_TIME, 0) == 1;
        }
        else
        {
            return Settings.System.getInt(c.getContentResolver(), Settings.System.AUTO_TIME, 0) == 1;
        }
    }

    public void GetCurrentTimeFromGoogle() {
        /*try
        {
            HttpClient httpclient = new DefaultHttpClient();
            HttpResponse response = httpclient.execute(new HttpGet("https://google.com/"));
            StatusLine statusLine = response.getStatusLine();
            if(statusLine.getStatusCode() == HttpStatus.SC_OK){
                String dateStr = response.getFirstHeader("Date").getValue();
                //Here I do something with the Date String
                System.out.println(dateStr);

            } else{
                //Closes the connection.
                response.getEntity().getContent().close();
                throw new IOException(statusLine.getReasonPhrase());
            }
        }catch (ClientProtocolException e) {
            Log.d("Response", e.getMessage());
        }catch (IOException e) {
            Log.d("Response", e.getMessage());
        }

        OkHttpNew handler = new OkHttpNew();
        try
        {
            result = handler.execute("https://google.com/").get();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }*/


    }

    private class GetDateFromInternet extends AsyncTask<String, Void, String> {
        OkHttpClient client = new OkHttpClient();
        Response response;
        String resp = "";

        public GetDateFromInternet() {

        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params) {
            Request request = new Request.Builder().url(params[0]).build();
            try {
                response = client.newCall(request).execute();
                if (!response.isSuccessful()) {
                    resp = response.body().string();
                    throw new IOException("Unexpected code" + response.toString());
                } else {
                    String dateStr = response.header("Date");
                    System.out.println("Google Date ---> " + dateStr);
                    resp = response.body().string();
                }

                //return response.body().string();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return "";
        }

        @Override
        protected void onPostExecute(String getResponse) {
            super.onPostExecute(result);
        }
    }


    public static String GetCurrentTimeStringFormatForDBDriverStatusActivity()
    {
        long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));

        Date resultdate = new Date(yourmilliseconds);
        System.out.println("Original Time resultdate-->" + resultdate);
        System.out.println("Original Time df.format(resultdate)-->" + df.format(resultdate));

        return df.format(resultdate);

    }


    public static String getCSVdbModelForInsert(String status, String comments, String nameOfCallingFunction, String driverEnteredLocation)
    {

        String csVdbModelJson = null;
        //  String selectedStatus=SaveSharedPreference.retrieveCurrentStatus(context);
        String selectedStatus = status;
        System.out.println("my test base " + selectedStatus);

        CSVdbModel csVdbModel = new CSVdbModel();
        csVdbModel.setEvent_record_status("1");
        if ("CreateNewRecord".equals(nameOfCallingFunction))
        {
            csVdbModel.setEvent_record_origin("2");
        }
        else
        {
            csVdbModel.setEvent_record_origin("1");
        }


        if (selectedStatus.equals(TMSConstant.DriversStatus.DRIVING))
        {
            csVdbModel.setEventType("1");
            csVdbModel.setEventCode("3");
        }
        else if (selectedStatus.equals(TMSConstant.DriversStatus.OFF_DUTY))
        {
            csVdbModel.setEventType("1");
            csVdbModel.setEventCode("1");
        }
        else if (selectedStatus.equals(TMSConstant.DriversStatus.ON_DUTY)
                ||(selectedStatus.equals(TMSConstant.DriversStatus.LOADING))
                ||(selectedStatus.equals(TMSConstant.DriversStatus.UNLOADING))
                ||(selectedStatus.equals(TMSConstant.DriversStatus.FUELING))
                ||(selectedStatus.equals(TMSConstant.DriversStatus.PreTripDVIR))
                ||(selectedStatus.equals(TMSConstant.DriversStatus.PostTripDVIR))
                ||(selectedStatus.equals(TMSConstant.DriversStatus.CargoInspection))
                ||(selectedStatus.equals(TMSConstant.DriversStatus.RoadSideInspection))
                ||(selectedStatus.equals(TMSConstant.DriversStatus.OTHER)))
        {
            csVdbModel.setEventType("1");
            csVdbModel.setEventCode("4");
            // added sub status to show on editing logs screen for on duty sub status.
            csVdbModel.setSub_status(""+selectedStatus);

        }
        else if (selectedStatus.equals("AGEx-Loading")
                ||(selectedStatus.equals("AGEx-Unloading"))
                ||(selectedStatus.equals("AGEx-Fueling"))
                ||(selectedStatus.equals("AGEx-Cargo Inspection"))
                ||(selectedStatus.equals("Agricultural Exemption"))
                ||(selectedStatus.equals("Authorized Personal Use"))
                ||(selectedStatus.equals("AGEx-Roadside Inspection")))
        {
            csVdbModel.setEventType("1");
            csVdbModel.setEventCode("1");
            // added sub status to show on editing logs screen for on duty sub status.
            //csVdbModel.setSub_status(""+selectedStatus);

        }
        else if (selectedStatus.equals(TMSConstant.DriversStatus.SLEEPER_BIRTH))
        {
            csVdbModel.setEventType("1");
            csVdbModel.setEventCode("2");
        }
        else if (selectedStatus.equals(TMSConstant.DriversStatus.YARD_MOVES))
        {
            csVdbModel.setEventType("3");
            csVdbModel.setEventCode("2");
        }
        else if (selectedStatus.equals(TMSConstant.DriversStatus.PERSONAL_CONVENCE))
        {
            csVdbModel.setEventType("3");
            csVdbModel.setEventCode("1");
        }
        else
        {
            //for 30 min break or 34 hr reset
            csVdbModel.setEventType("1");
            csVdbModel.setEventCode("1");
        }
        csVdbModel.setMalfunction_indicator_status("0");
        csVdbModel.setData_dignostics_event_indicator_status("0");
        csVdbModel.setR_latitude("" + CustomApplication.getInstance().getLatitude());
        csVdbModel.setR_longitude("" + CustomApplication.getInstance().getLogitude());
        // used below when editing any log
        csVdbModel.setLocation_of_driver("");
        csVdbModel.setComments(comments);
        csVdbModel.setLocation_of_driver(driverEnteredLocation);
        Gson gson = new Gson();
        csVdbModelJson = gson.toJson(csVdbModel);
        return csVdbModelJson;
    }

    public String getCSVforFormAndMannerDataInsert() {

        CSVFormAndMannerDBmodel csvformData = new CSVFormAndMannerDBmodel();
        csvformData.setEventCodeFormalfunction("0");// for first time
        csvformData.setMalfunctionDate("");
        csvformData.setSignatureDate("");
        csvformData.setSignatureTime("");
        csvformData.setMalfunctionTime("");
        Gson gson = new Gson();
        String csVFormModelJson = gson.toJson(csvformData);

        return csVFormModelJson;

    }

    public String getMMddyyFormatDate(String startDate) {
        String inputPattern6 = "dd-MM-yyyy";
        String outputPattern6 = "MMddyy";
        SimpleDateFormat inputFormat6 = new SimpleDateFormat(inputPattern6);
        SimpleDateFormat outputFormat6 = new SimpleDateFormat(outputPattern6);
        inputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        outputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateConverted = null;
        String dbFormattedDate2 = null;

        try {
            dateConverted = inputFormat6.parse(startDate);
            dbFormattedDate2 = outputFormat6.format(dateConverted);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return dbFormattedDate2;
    }

    public void insertEngineActivity(String evCode)
    {
        GetCityAndStateForLoginAndEngineHours(context, "engineActivity", evCode);

    }

    public void InsertLoginLogoutActivityRecord(String evCode)
    {
       // DBLogs dblogsNew  = new DBLogs(context);
        GetCityAndStateForLoginAndEngineHours(context, "login", evCode);

    }


    public String getYYMMDDFormatDate() {
        long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat df = new SimpleDateFormat("yyMMdd");
        df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date resultdate = new Date(yourmilliseconds);

        return df.format(resultdate);
    }

    public String getHHmmssFormat() {

        long yourmilliseconds = System.currentTimeMillis();
        SimpleDateFormat df = new SimpleDateFormat("HHmmss");
        df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date resultdate = new Date(yourmilliseconds);
        System.out.println("time = " + df.format(resultdate));

        return df.format(resultdate);
    }


    public void ShowSnackBarWhenDisconnected(){
        snackbar = Snackbar
                .make(coordinatorLayout, "Bluetooth is Disconnected", Snackbar.LENGTH_INDEFINITE)
                .setAction("Re-Connect", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        Intent intent1 = new Intent(BaseActivity.this, BluetoothDeviceListActivityPopup.class);
                        startActivity(intent1);
                    }
                });

        if(selectedDeviceType==1) {
            if ((bluetoothConnected == false || btConnected == false) && loginFlag == 1 && BLEaddress.equals("")) {

                //  Log.e("TAG ", "iox in snack  " + ioxConnectionStatus);
                snackbar.show();
            } else {
                snackbar.dismiss();
            }
        }else{
            if ((bluetoothConnected == false || btConnected == false) && loginFlag == 1 ) {

                //  Log.e("TAG ", "iox in snack  " + ioxConnectionStatus);
                snackbar.show();
            } else {
                snackbar.dismiss();
            }
        }
    }


    public void materialCustomDilogueForFirmwareUpdate(final String versionStatus, final Context context)
    {
        Log.e("TAG","my firmware status version"+versionStatus);
        if(versionStatus.equals("0"))
        {
            System.out.println("No new Firmware updates Available");
            runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    Toast.makeText(context,"Status : No Firmware updates Available",Toast.LENGTH_LONG).show();
                }
            });
        }
        else
        {
            this.runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    if (bleProgressDialogue != null)
                        bleProgressDialogue.cancel();

                    if (!BaseActivity.this.isFinishing())
                    {
                        new MaterialDialog.Builder(BaseActivity.this)
                                .content("A new Firmware update Found "+versionStatus+". Do you want to update Firmware?")
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback()
                                {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                    {
                                        dialog.dismiss();
                                        System.out.println("New Firmware update found, updating the device");
                                        mEldManager.StartUpdate(fwUpdateCallback);
                                    }
                                })
                                .negativeText("Cancel")
                                .onNegative(new MaterialDialog.SingleButtonCallback()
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
            });
        }
    }

    public void BackupDB()
    {
        final String inFileName = "/data/data/com.the_tms/databases/LogsDatabase.db";
        File dbFile = new File(inFileName);
        FileInputStream fis = null;
        try
        {
            fis = new FileInputStream(dbFile);

            String outFileName = Environment.getExternalStorageDirectory()+"/TmsLogsDatabase.db";

            // Open the empty db as the output stream
            OutputStream output = new FileOutputStream(outFileName);

            // Transfer bytes from the inputfile to the outputfile
            byte[] buffer = new byte[1024];
            int length;
            try
            {
                while ((length = fis.read(buffer))>0)
                {
                    output.write(buffer, 0, length);
                }
                // Close the streams
                output.flush();
                output.close();
                fis.close();
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }
        }
        catch (FileNotFoundException e)
        {
            e.printStackTrace();
        }

        File ff = new File("/data/data/"+ BaseActivity.this.getPackageName()+ "/shared_prefs/com.the_tms_preferences.xml");
        copyFile(ff.getPath().toString(), Environment.getExternalStorageDirectory()+"/the_tms_preferences_new5.xml");

    }

    public void RestoreDB(String driver_id, String company_id, Activity activity)
    {
        unzipFile(driver_id+company_id+"tmsfile.zip",
                Environment.getExternalStorageDirectory()+"/"+driver_id+company_id+"tmsfile.zip", activity);

        try
        {
            File sd = Environment.getExternalStorageDirectory();
            File data = Environment.getDataDirectory();

            if (sd.canWrite())
            {
                String currentDBPath = "//data/com.the_tms/databases/LogsDatabase.db";
                String backupDBPath = "TmsLogsDatabase.db";
                File currentDB = new File(data, currentDBPath);
                File backupDB = new File(sd, backupDBPath);

                if (currentDB.exists())
                {
                    FileChannel src = new FileInputStream(backupDB).getChannel();
                    FileChannel dst = new FileOutputStream(currentDB).getChannel();
                    dst.transferFrom(src, 0, src.size());
                    src.close();
                    dst.close();
                    Toast.makeText(activity, "Database Restored successfully", Toast.LENGTH_SHORT).show();
                }
            }
        }
        catch (Exception e)
        {
            Toast.makeText(activity, "Import Failed!", Toast.LENGTH_SHORT).show();
        }


        File sd = Environment.getExternalStorageDirectory();
        String backupDBPath1 = "the_tms_preferences_new5.xml";
        File backupDB1 = new File(sd, backupDBPath1);
        //  File backupDB1 = new File(backupDBPath1);
        InputStream is = null;
        try
        {
            is = new BufferedInputStream(new FileInputStream(backupDB1.getAbsolutePath()));
            XMLParser myXMLParser = new XMLParser();
            try
            {
                HashMap dataMap=myXMLParser.parse(is);
                loadSharedPreferencesFromFile(dataMap, activity);
                is.close();
            }
            catch (XmlPullParserException | IOException e)
            //catch ( IOException e)
            {
                e.printStackTrace();
            }
        }
        catch (FileNotFoundException e)
        {
            e.printStackTrace();
        }
    }

    private boolean loadSharedPreferencesFromFile(HashMap hm, Activity activity)
    {
        boolean res = false;

        Map<String, ?> entries = hm;

        try
        {

            SharedPreferences.Editor prefEdit = activity.getSharedPreferences("com.the_tms_preferences", MODE_PRIVATE).edit();
            prefEdit.clear();

            for (Map.Entry<String, ?> entry : entries.entrySet())
            {
                Object v = entry.getValue();
                String key = entry.getKey();
                if (v instanceof Boolean)
                    prefEdit.putBoolean(key, ((Boolean) v).booleanValue());
                else if (v instanceof Float)
                    prefEdit.putFloat(key, ((Float) v).floatValue());
                else if (v instanceof Integer)
                    prefEdit.putInt(key, ((Integer) v).intValue());
                else if (v instanceof Long)
                    prefEdit.putLong(key, ((Long) v).longValue());
                else if (v instanceof String)
                    prefEdit.putString(key, ((String) v));
            }
            prefEdit.commit();
            res = true;
        } catch (Exception e)
        {
            e.printStackTrace();
        }

        return res;
    }

    private void copyFile(String filepath, String storefilepath)
    {
        try
        {
            File f1 = new File(filepath);
            File f2 = new File(storefilepath);
            InputStream in = new FileInputStream(f1);

            OutputStream out = new FileOutputStream(f2);

            byte[] buf = new byte[1024];
            int len;
            while ((len = in.read(buf)) > 0)
            {
                out.write(buf, 0, len);
            }
            in.close();
            out.close();
            System.out.println("File copied.");
        }
        catch (FileNotFoundException ex)
        {
            System.out.println(ex.getMessage());

        }
        catch (IOException e)
        {
            System.out.println(e.getMessage());
        }

        String[] s = new String[2];

        s[0] = Environment.getExternalStorageDirectory() + "/TmsLogsDatabase.db";
        s[1] = Environment.getExternalStorageDirectory() + "/the_tms_preferences_new5.xml";

        zip(s, Environment.getExternalStorageDirectory() + "/"+ SaveSharedPreference.getDriverID(context)+ SaveSharedPreference.getCompanyID(context)+"tmsfile.zip");


    }

    public void zip(String[] _files, String zipFileName)
    {
        final int BUFFER = 2048;
        try
        {
            BufferedInputStream origin = null;
            FileOutputStream dest = new FileOutputStream(zipFileName);
            ZipOutputStream out = new ZipOutputStream(new BufferedOutputStream(dest));
            byte data[] = new byte[BUFFER];

            for (int i = 0; i < _files.length; i++)
            {
                Log.v("Compress", "Adding: " + _files[i]);
                FileInputStream fi = new FileInputStream(_files[i]);
                origin = new BufferedInputStream(fi, BUFFER);

                ZipEntry entry = new ZipEntry(_files[i].substring(_files[i].lastIndexOf("/") + 1));
                out.putNextEntry(entry);
                int count;

                while ((count = origin.read(data, 0, BUFFER)) != -1)
                {
                    out.write(data, 0, count);
                }
                origin.close();
            }

            out.close();


        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        UploadDbAndSharedPref();

        /*BackupDbAndSharedPref backupDbAndSharedPref = new BackupDbAndSharedPref();
        try
        {
            result = backupDbAndSharedPref.execute(DataBaseAndSharedPrefBackupApi+ SaveSharedPreference.getToken(context)).get();
        }
        catch (ExecutionException | InterruptedException e)
        {
            e.printStackTrace();
        }*/
    }

    public void unzipFile(String _zipFile, String _targetLocation, Activity activity)
    {
        if ((_zipFile == null) || (_zipFile.equals("")))
        {
            System.out.println("Invalid source file");
        }
        else
        {
            try
            {
                FileInputStream fin = new FileInputStream(_targetLocation);
                ZipInputStream zin = new ZipInputStream(fin);
                ZipEntry ze = null;
                while ((ze = zin.getNextEntry()) != null)
                {
                    //create dir if required while unzipping
                    if (ze.isDirectory())
                    {
                        //dirChecker(ze.getName());
                    }
                    else
                    {
                        FileOutputStream fout = new FileOutputStream(Environment.getExternalStorageDirectory()+"/" + ze.getName());
                            /*for (int c = zin.read(); c != -1; c = zin.read())
                            {
                                fout.write(c);
                            }*/

                        BufferedOutputStream bufout = new BufferedOutputStream(fout);
                        byte[] buffer = new byte[1024];
                        int read = 0;
                        while ((read = zin.read(buffer)) != -1)
                        {
                            bufout.write(buffer, 0, read);
                        }

                        zin.closeEntry();
                        bufout.close();
                        fout.close();
                    }

                }
                zin.close();
            }
            catch (Exception e)
            {
                System.out.println(e);
            }
        }


    }

    private class BackupDbAndSharedPref extends AsyncTask<String, Void, String>
    {
        OkHttpClient client = new OkHttpClient();
        String resp = "", msg = "";
        File TmsCompressedFile = new File(Environment.getExternalStorageDirectory() + "/"+ SaveSharedPreference.getDriverID(context)+ SaveSharedPreference.getCompanyID(context)+"tmsfile.zip");

        public BackupDbAndSharedPref()
        {

        }

        protected void onPreExecute()
        {

            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("db_file", SaveSharedPreference.getDriverID(context)+ SaveSharedPreference.getCompanyID(context)+"tmsfile.zip", RequestBody.create(MediaType.parse("application/zip"), TmsCompressedFile))
                    .addFormDataPart("xml_file", SaveSharedPreference.getDriverID(context)+ SaveSharedPreference.getCompanyID(context)+"tmsfile.zip", RequestBody.create(MediaType.parse("application/zip"), TmsCompressedFile))
                    .build();

            Request request = new Request.Builder().url(params[0]).post(requestBody).build();
            OkHttpClient client = new OkHttpClient();
            Response response = null;
            try
            {
                response = client.newCall(request).execute();
                if (response.isSuccessful())
                {
                    resp = response.body().string();
                }
                else
                {
                    resp = "false";
                    throw new IOException("Unexpected code" + response.toString());
                }
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }

            return "";
        }

        protected void onPostExecute(String getResponse)
        {
            super.onPostExecute(getResponse);

            JSONObject json = null;
            if (!"".equals(resp))
            {
                try
                {
                    json = new JSONObject(resp);
                    msg = json.getString("message");

                    if (msg.equals("success"))
                    {
                        Toast.makeText(BaseActivity.this, "Your profile data has been backed up successfully.", Toast.LENGTH_LONG).show();
                        /*if (!BaseActivity.this.isFinishing())
                        {
                            new MaterialDialog.Builder(context)
                                    .content("Your profile data has been backed up successfully.")
                                    .positiveText("OK")
                                    .show();
                        }*/

                    }
                    else if (msg.equals("failed"))
                    {
                        Toast.makeText(BaseActivity.this, "Your profile data backup was not successful, please try again", Toast.LENGTH_LONG).show();
                        /*if (!BaseActivity.this.isFinishing())
                        {
                            new MaterialDialog.Builder(context)
                                    .content("Your profile data backup was not successful, please try again")
                                    .positiveText("OK")
                                    .show();
                        }*/
                    }
                    else
                    {
                        if (!BaseActivity.this.isFinishing())
                        {
                            AlertDialog.Builder builder = new AlertDialog.Builder(BaseActivity.this, R.style.AppCompatAlertDialogStyle);
                            builder.setTitle("The TMS");
                            builder.setMessage(msg);
                            builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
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
                catch (JSONException e)
                {
                    e.printStackTrace();
                }
            }
            else
            {
                if (!BaseActivity.this.isFinishing())
                {
                    AlertDialog.Builder builder = new AlertDialog.Builder(BaseActivity.this, R.style.AppCompatAlertDialogStyle);
                    builder.setTitle("The TMS");
                    builder.setMessage("Couldn't connect to the server, please make sure you are connected to the internet");
                    builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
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

    public void UploadDbAndSharedPref()
    {
        BaseActivity.this.runOnUiThread(new Runnable() {
            @Override
            public void run()
            {
                pDialog = new ProgressDialog(BaseActivity.this);
                pDialog.setMessage("Please wait...");
                pDialog.show();
            }
        });

        resp = "";
        msg = "";

        File TmsCompressedFile = new File(Environment.getExternalStorageDirectory() + "/"+ SaveSharedPreference.getDriverID(context)+ SaveSharedPreference.getCompanyID(context)+"tmsfile.zip");
        String uploadBackupAPI = DataBaseAndSharedPrefBackupApi+ SaveSharedPreference.getToken(context);

        OkHttpClient client = new OkHttpClient()
                .newBuilder()
                .connectTimeout(40, TimeUnit.SECONDS)
                .build();
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("db_file", SaveSharedPreference.getDriverID(context)+ SaveSharedPreference.getCompanyID(context)+"tmsfile.zip", RequestBody.create(MediaType.parse("application/zip"), TmsCompressedFile))
                .addFormDataPart("xml_file", SaveSharedPreference.getDriverID(context)+ SaveSharedPreference.getCompanyID(context)+"tmsfile.zip", RequestBody.create(MediaType.parse("application/zip"), TmsCompressedFile))
                .build();
        Request request = new Request.Builder().url(uploadBackupAPI).post(requestBody).build();
        client.newCall(request).enqueue(new Callback()
        {
            @Override
            public void onFailure(Call call, IOException e)
            {
                resp = "false";
                BaseActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run()
                    {
                        if (!BaseActivity.this.isFinishing())
                        {
                            if (pDialog.isShowing())
                            {
                                pDialog.dismiss();
                            }
                            Toast.makeText(BaseActivity.this, "Backup was not successful, please try again", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException
            {
                resp = response.body().string();
                JSONObject jsonObject = null;
                if (!"".equals(resp))
                {
                    try
                    {
                        jsonObject = new JSONObject(resp);
                        msg = jsonObject.getString("message");

                        if (msg.equals("success"))
                        {
                            BaseActivity.this.runOnUiThread(new Runnable()
                            {
                                @Override
                                public void run()
                                {
                                    if (pDialog.isShowing())
                                    {
                                        pDialog.dismiss();
                                    }
                                    if (!BaseActivity.this.isFinishing())
                                        Toast.makeText(BaseActivity.this, "Your profile data has been backed up successfully.", Toast.LENGTH_LONG).show();
                                }
                            });

                        /*if (!BaseActivity.this.isFinishing())
                        {
                            new MaterialDialog.Builder(context)
                                    .content("Your profile data has been backed up successfully.")
                                    .positiveText("OK")
                                    .show();
                        }*/

                        }
                        else if (msg.equals("failed"))
                        {
                            BaseActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run()
                                {
                                    if (pDialog.isShowing())
                                    {
                                        pDialog.dismiss();
                                    }
                                    if (!BaseActivity.this.isFinishing())
                                        Toast.makeText(BaseActivity.this, "Your profile data backup was not successful, please try again", Toast.LENGTH_LONG).show();
                                }
                            });

                        /*if (!BaseActivity.this.isFinishing())
                        {
                            new MaterialDialog.Builder(context)
                                    .content("Your profile data backup was not successful, please try again")
                                    .positiveText("OK")
                                    .show();
                        }*/
                        }
                        else
                        {
                            if (!BaseActivity.this.isFinishing())
                            {
                                AlertDialog.Builder builder = new AlertDialog.Builder(BaseActivity.this, R.style.AppCompatAlertDialogStyle);
                                builder.setTitle("The TMS");
                                builder.setMessage(msg);
                                builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
                                {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which)
                                    {
                                        if (pDialog.isShowing())
                                        {
                                            pDialog.dismiss();
                                        }
                                        dialog.dismiss();
                                    }
                                });
                                builder.show();

                            }
                        }
                    }
                    catch (JSONException e)
                    {
                        e.printStackTrace();
                    }
                }
            }
        });
    }




    /*public void downloadFileSync(String downloadUrl) throws Exception
    {
        *//*OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(downloadUrl).build();
        Response response = client.newCall(request).execute();
        if (!response.isSuccessful())
        {
            throw new IOException("Failed to download file: " + response);
        }*//*





        FileOutputStream fos = new FileOutputStream(Environment.getExternalStorageDirectory()+
                "/"+SaveSharedPreference.getDriverID(context)+SaveSharedPreference.getCompanyID(context)+"tmsfile.zip");
        fos.write(response.body().bytes());
        fos.close();
    }*/



    /*private class CheckForBackupedDataOnServer extends AsyncTask<String, Void, String>
    {
        String resp = "";
        Response response;

        public CheckForBackupedDataOnServer()
        {

        }

        protected void onPreExecute()
        {
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {
            Request request = new Request.Builder().url(params[0]).build();
            try
            {
                response = client.newCall(request).execute();
                if (!response.isSuccessful())
                {
                    throw new IOException("Unexpected code" + response.toString());
                }

                resp = response.body().string();

                Headers responseHeaders = response.headers();
                for (int i = 0, size = responseHeaders.size(); i < size; i++)
                {
                    System.out.println(responseHeaders.name(i) + ": " + responseHeaders.value(i));
                }

                FileOutputStream fos = new FileOutputStream(Environment.getExternalStorageDirectory()+
                        "/"+ SaveSharedPreference.getDriverID(context)+ SaveSharedPreference.getCompanyID(context)+"tmsfile.zip");
                fos.write(response.body().bytes());
                fos.close();
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            return "";
        }

        protected void onPostExecute(String getResponse)
        {
            if (!"".equals(resp))
            {
                if (!BaseActivity.this.isFinishing())
                {
                    new MaterialDialog.Builder(BaseActivity.this)
                            .content("Do you want to restore your previously backed up profile data")
                            .positiveText("OK")
                            .show();
                }
            }
            super.onPostExecute(getResponse);
        }
    }*/

    public void CheckForExistingBackups(String url) throws Exception
    {
        resp = "";
        final OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback()
        {
            @Override public void onFailure(Call call, IOException e) {
                e.printStackTrace();
            }

            @Override public void onResponse(Call call, Response response) throws IOException
            {
                try (ResponseBody responseBody = response.body())
                {
                    if (!response.isSuccessful())
                    {
                        //throw new IOException("Unexpected code " + response);
                    }
                    else
                    {
                        resp = responseBody.toString();
                        Headers responseHeaders = response.headers();
                        for (int i = 0, size = responseHeaders.size(); i < size; i++)
                        {
                            System.out.println(responseHeaders.name(i) + ": " + responseHeaders.value(i));
                        }

                        FileOutputStream fos = new FileOutputStream(Environment.getExternalStorageDirectory()+"/"+SaveSharedPreference.getDriverID(context)
                                + SaveSharedPreference.getCompanyId(context)+"tmsfile.zip");
                        fos.write(response.body().bytes());
                        fos.close();

                        BaseActivity.this.runOnUiThread(new Runnable()
                        {
                            public void run()
                            {
                                if (!BaseActivity.this.isFinishing()) //18th Dec
                                {
                                    AlertDialog.Builder builder = new AlertDialog.Builder(BaseActivity.this, R.style.AppCompatAlertDialogStyle);
                                    builder.setTitle("The Tms");
                                    builder.setMessage("Restoring your previous profile will remove all the existing data on the app, are you sure you want to restore it ?");
                                    builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
                                    {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which)
                                        {
                                            dialog.dismiss();
                                            RestoreDB(SaveSharedPreference.getDriverID(context), SaveSharedPreference.getCompanyId(context),
                                                    BaseActivity.this);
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
                        });
                    }
                }
            }
        });
    }



    //The BroadcastReceiver that listens for bluetooth broadcasts
    private final BroadcastReceiver mReceiver1 = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

            if (BluetoothDevice.ACTION_FOUND.equals(action))
            {
                System.out.println("Bluetooth found");
            }
            else if (BluetoothDevice.ACTION_ACL_CONNECTED.equals(action))
            {
                bluetoothConnected = true;
                snackbar.dismiss();
                if (mp.isPlaying())
                {
                    mp.pause();
                }

                System.out.println("Bluetooth ACTION_ACL_CONNECTED");
            }
            else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action))
            {
                System.out.println("Bluetooth ACTION_DISCOVERY_FINISHED");
            }
            else if (BluetoothDevice.ACTION_ACL_DISCONNECT_REQUESTED.equals(action))
            {
                System.out.println("Bluetooth ACTION_ACL_DISCONNECT_REQUESTED");
            }
            else if (BluetoothDevice.ACTION_ACL_DISCONNECTED.equals(action))
            {
                bluetoothConnected = false;
                bluetoothConnectedStatus = "1";
                SaveSharedPreference.SaveBluetoothConnectedStatus(BaseActivity.this, "1");
                //mp.start();
                System.out.println("Bluetooth ACTION_ACL_DISCONNECTED");
                speed = 0;
                RPMfromELD=0.00;
                //  mEldManager.DisconnectEld();
                BLEaddress="";
                ShowSnackBarWhenDisconnected();



                /*if (Integer.valueOf(getEngine_speed) > 0)
                {
                    //((CurrentStatusActivityGreen )context).finish();
                    CurrentStatusActivityGreen.getInstance().finish();
                    Intent driverStatusIntent = new Intent(context, DriverStatusActivity.class);
                    driverStatusIntent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(driverStatusIntent);
                }*/


            }
        }
    };


    public void CheckForEditedStatusFromAdminSideNewCall(String driver_id , final Activity act){


        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (bluetoothSocket != null) {

                    if (!BaseActivity.this.isFinishing())
                    {
                        showBLEprogressDialoge("please wait...", context);
                    }
                    else
                    {
                        if (bleProgressDialogue != null)
                            bleProgressDialogue.cancel();
                    }
                }

            }
        });

        String CheckAdminURL=CheckForEditedStatusFromAdminSideAPI+SaveSharedPreference.getToken(BaseActivity.this);
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        RequestBody body = new FormBody.Builder()
                .add("driver_id", driver_id)
                .build();
        Request request = new Request.Builder().url(CheckAdminURL).post(body).build();
       client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (bleProgressDialogue != null)
                    bleProgressDialogue.cancel();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String resp = "", msg = "", driver_id = "";
                if (bleProgressDialogue != null)
                    bleProgressDialogue.cancel();

                if (!response.isSuccessful())
                {

                    resp = response.body().string();
                    throw new IOException("Unexpected code" + response.toString());
                }
                else
                {
                    act.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            rotateLoading.stop();
                        }
                    });
                    resp = response.body().string();
                    JSONObject jsonNew = null;
                    if (!"".equals(resp))
                    {
                        try
                        {
                            jsonNew = new JSONObject(resp);
                            if (jsonNew.has("message"))
                            {
                                resp = "false";
                            }
                            else
                            {
                                JSONArray driver_logs = jsonNew.getJSONArray("driver_logs");
                                if(driver_logs!=null && driver_logs.length()>0) {
                                    JSONObject object = null;
                                    driverId = new String[driver_logs.length()];
                                    startTime = new String[driver_logs.length()];
                                    endTime = new String[driver_logs.length()];
                                    prevStatus = new String[driver_logs.length()];
                                    newStatus = new String[driver_logs.length()];
                                    ArrayList<DriverStatusModel> statusModels = new ArrayList<DriverStatusModel>();
                                    for (int i = 0; i < driver_logs.length(); i++) {
                                        object = driver_logs.getJSONObject(i);
                                        //driverId[i] = object.getString("driverId");
                                        //startTime[i] = object.getString("startTime");
                                        //endTime[i] = object.getString("endTime");
                                        //prevStatus[i] = object.getString("prevStatus");
                                        //newStatus[i] = object.getString("newStatus");


                                        DriverStatusModel model = new DriverStatusModel();
                                        model.setDriverId(object.getString("driverId"));
                                        model.setStartTime(object.getString("startTime"));
                                        model.setEndTime(object.getString("endTime"));

                                        model.setPrevStatus(CustomApplication.statusMap.get(object.getString("prevStatus")).toString());
                                        String nets=object.getString("newStatus");
                                        if(nets.equalsIgnoreCase("0")) {

                                            model.setNewStaus("" + CustomApplication.statusMap.get("1").toString());
                                        }else {
                                            model.setNewStaus("" + CustomApplication.statusMap.get(object.getString("newStatus")).toString());
                                        }


                                        statusModels.add(model);
                                    }

                                    Intent intent = new Intent(context, CheckForEditedStatusByAdminActivity.class);
                                    intent.putParcelableArrayListExtra("statusModels", statusModels);
                                    startActivity(intent);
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
                        new MaterialDialog.Builder(context)
                                .content("Please check your internet connection and try again")
                                .positiveText("OK")
                                .show();
                    }


                }
            }
        });

    }




    public class CheckForEditedStatusFromAdminSide extends AsyncTask<String, Void, String>
    {
        String resp = "", msg = "", driver_id = "";
        Response response;

        public CheckForEditedStatusFromAdminSide(String driver_id)
        {
            this.driver_id = driver_id;
        }

        protected void onPreExecute()
        {
            //rotateLoading.start();
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {
            RequestBody body = new FormBody.Builder()
                    .add("driver_id", driver_id)
                    .build();
            Request request = new Request.Builder().url(params[0]).post(body).build();
            try
            {
                response = client.newCall(request).execute();
                if (!response.isSuccessful())
                {
                    resp = response.body().string();
                    throw new IOException("Unexpected code" + response.toString());
                }
                else
                {
                    resp = response.body().string();
                }

                //return response.body().string();
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            return "";
        }

        protected void onPostExecute(String getResponse)
        {
            JSONObject jsonNew = null;
            if (!"".equals(resp))
            {
                try
                {
                    jsonNew = new JSONObject(resp);
                    if (jsonNew.has("message"))
                    {
                        resp = "false";
                    }
                    else
                    {
                        JSONArray driver_logs = jsonNew.getJSONArray("driver_logs");
                        if(driver_logs!=null && driver_logs.length()>0) {
                            JSONObject object = null;
                            driverId = new String[driver_logs.length()];
                            startTime = new String[driver_logs.length()];
                            endTime = new String[driver_logs.length()];
                            prevStatus = new String[driver_logs.length()];
                            newStatus = new String[driver_logs.length()];
                            ArrayList<DriverStatusModel> statusModels = new ArrayList<DriverStatusModel>();
                            for (int i = 0; i < driver_logs.length(); i++) {
                                object = driver_logs.getJSONObject(i);
                                //driverId[i] = object.getString("driverId");
                                //startTime[i] = object.getString("startTime");
                                //endTime[i] = object.getString("endTime");
                                //prevStatus[i] = object.getString("prevStatus");
                                //newStatus[i] = object.getString("newStatus");


                                DriverStatusModel model = new DriverStatusModel();
                                model.setDriverId(object.getString("driverId"));
                                model.setStartTime(object.getString("startTime"));
                                model.setEndTime(object.getString("endTime"));

                                model.setPrevStatus(CustomApplication.statusMap.get(object.getString("prevStatus")).toString());
                                String nets=object.getString("newStatus");
                                if(nets.equalsIgnoreCase("0")) {

                                    model.setNewStaus("" + CustomApplication.statusMap.get("1").toString());
                                }else {
                                    model.setNewStaus("" + CustomApplication.statusMap.get(object.getString("newStatus")).toString());
                                }


                                statusModels.add(model);
                            }

                            Intent intent = new Intent(context, CheckForEditedStatusByAdminActivity.class);
                            intent.putParcelableArrayListExtra("statusModels", statusModels);
                            startActivity(intent);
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
                new MaterialDialog.Builder(context)
                        .content("Please check your internet connection and try again")
                        .positiveText("OK")
                        .show();
            }

            //  rotateLoading.stop();
            super.onPostExecute(getResponse);
        }
    }

    /*public class ViewBluetoothConnectionDialog
    {
        public void showDialog(Activity activity, String msg)
        {
            final Dialog dialog = new Dialog(BaseActivity.this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.custom_toast);

            Window window = dialog.getWindow();
            WindowManager.LayoutParams wlp = window.getAttributes();

            wlp.gravity = Gravity.BOTTOM;
            //wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
            window.setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);
            dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(wlp);

            TextView text = (TextView) dialog.findViewById(R.id.toast_text);

            text.setText(msg);
            dialog.show();
        }
    }*/

    public void ShowAlert(){
        AlertDialog.Builder builder = new AlertDialog.Builder(BaseActivity.this, R.style.AppCompatAlertDialogStyle);
        builder.setTitle("The TMS");
        builder.setMessage("Please wait for a minute before changing the status");
        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private String  CheckLatLonDistanceEveryMinute() {
        LocationInfoModel lm;
        double mydist=0.0;
        lm = SaveSharedPreference.getLocationInfoModel(context);
        if(lm!=null) {
            double  oldlat = lm.getLat();
            double oldlon = lm.getLon();
            float[] result = new float[1];
            Location.distanceBetween(oldlat, oldlon, CustomApplication.getInstance().getLatitude(),  CustomApplication.getInstance().getLogitude(), result);

            System.out.println("bb location distance old lat=" + oldlat);
            System.out.println("bb location distance old lon =" + oldlon);
            System.out.println("bb location distance new lat=" +  CustomApplication.getInstance().getLatitude());
            System.out.println("bb location distance new lon =" +  CustomApplication.getInstance().getLogitude());
            System.out.println("bb location distance result[0] =" + result[0]);
            mydist= result[0] * 0.00062137119;
            System.out.println("bb location distance mydist big =" + BigDecimal.valueOf(mydist));
            System.out.println("bb location distance mydist =" + mydist);
//
//            Gps_pojo gp=new Gps_pojo();
//            gp.setNewlat(CustomApplication.getInstance().getLatitude());
//            gp.setNewlon(CustomApplication.getInstance().getLogitude());
//            gp.setOldlat(oldlat);
//            gp.setOldlon(oldlon);
//            gp.setDistance(mydist);
//            gp.setMydist(""+ BigDecimal.valueOf(mydist));
//            dbLogs.addGPSdata(gp);
            //Toast.makeText(context,"old=="+oldlat+" oldlon=="+oldlon +"newlat="+latitude+"newlon="+longitude+"distance ="+dist,Toast.LENGTH_LONG).show();


        }
        return BigDecimal.valueOf(mydist).toPlainString();
    }


    public void AssignEngineHoursValue(String engineHoursFromBluetoothStream)
    {
        CustomApplication.enteredEngineHours = Double.parseDouble(engineHoursFromBluetoothStream.trim());
        total_engine_hrs=engineHoursFromBluetoothStream;
        getTotal_engine_hrs = engineHoursFromBluetoothStream;
    }

    public void AssignOdoHoursValue(final Activity activity, String odoFromBluetoothStream)
    {
        Log.e("TAG", "my starting odo value  =" + odoFromBluetoothStream);
        CustomApplication.enteredOdometerValue = Double.parseDouble(odoFromBluetoothStream.trim());
        odometerFinalReading = odoFromBluetoothStream;

        // this below code  is to update startodo end odo in forma and manner
        if (SaveSharedPreference.getOldTripDistance(activity) == 0)
        {
            startVehilcleDistance = Float.valueOf(odometerFinalReading);;
            DriverStatusActivity.tripValueInfloat =  Float.valueOf(odometerFinalReading);;
        }
        else
        {
            DriverStatusActivity.tripValueInfloat = SaveSharedPreference.getOldTripDistance(activity);
        }


        endTripValueInFloat =  Float.valueOf(odometerFinalReading);
        double subtraction = (endTripValueInFloat - startVehilcleDistance);
        miles_today = (double) (subtraction );
        trip_miles = (double) (subtraction );

        Log.e("TAG", "my starting odo    CustomApplication.enteredOdometerValue  =" + CustomApplication.enteredOdometerValue);
    }


    public  void showDialogAtStartForOdo(final Activity activity)
    {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.edittext_diloge_frame);

        final EditText enteredOdometer = (EditText)dialog.findViewById(R.id.input_odometer);
        final EditText enteredEnginehours = (EditText)dialog.findViewById(R.id.input_engine_hour);

        Button okButton = (Button) dialog.findViewById(R.id.okbutton);

        okButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if (!enteredOdometer.getText().toString().trim().isEmpty())
                {

                    if(!enteredEnginehours.getText().toString().trim().isEmpty())
                    {
                        String enteredOdo = enteredOdometer.getText().toString();
                        String enteredEngineHr = enteredEnginehours.getText().toString();
                        Log.e("TAG", "my starting odo value  =" + enteredOdo);
                        CustomApplication.enteredOdometerValue = Double.parseDouble(enteredOdo.trim());
                        CustomApplication.enteredEngineHours = Double.parseDouble(enteredEngineHr.trim());
                        odometerFinalReading = enteredOdo;
                        total_engine_hrs=enteredEngineHr;
                        getTotal_engine_hrs = enteredEngineHr;

                        // this below code  is to update startodo end odo in forma and manner
                        if (SaveSharedPreference.getOldTripDistance(activity) == 0)
                        {
                            startVehilcleDistance = Float.valueOf(odometerFinalReading);;
                            DriverStatusActivity.tripValueInfloat =  Float.valueOf(odometerFinalReading);;
                        }
                        else
                        {
                            DriverStatusActivity.tripValueInfloat = SaveSharedPreference.getOldTripDistance(activity);
                        }


                        endTripValueInFloat =  Float.valueOf(odometerFinalReading);
                        double subtraction = (endTripValueInFloat - startVehilcleDistance);
                          miles_today = (double) (subtraction );
                        trip_miles = (double) (subtraction );

                        Log.e("TAG", "my starting odo    CustomApplication.enteredOdometerValue  =" + CustomApplication.enteredOdometerValue);
                        dialog.dismiss();
                    }
                }

            }
        });
        dialog.show();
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
                        Toast.makeText(BaseActivity.this, "Trailer unit number cannot be blank and special characters are not allowed", Toast.LENGTH_LONG).show();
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

    public void AddNewTrailerNewCall (final String unit_no)
    {

        BaseActivity.this.runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                rotateLoading.start();
            }
        });

        String AddNewTrailerURL=AddNewTrailerAPI+SaveSharedPreference.getToken(BaseActivity.this);

        RequestBody body = new FormBody.Builder()
                .add("unit_no", unit_no)
                .build();
        Request request = new Request.Builder().url(AddNewTrailerURL).post(body).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                BaseActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run()
                    {
                        rotateLoading.stop();
                        //if (isInFront)
                        {
                            new MaterialDialog.Builder(BaseActivity.this)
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
                BaseActivity.this.runOnUiThread(new Runnable()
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
                            BaseActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run()
                                {
                                    ViewDialogDriverDetailsPage dialog = new ViewDialogDriverDetailsPage();
                                    dialog.showDialog(BaseActivity.this, "Trailer Added Successfully");
                                    DriverStatusActivity.trailer_unit_no = ""+unit_no;
                                    String oldtrailer=SaveSharedPreference.getTrailer_unit_no(BaseActivity.this);
                                    if(!"0".equals(oldtrailer))
                                    {
                                        if(oldtrailer.equals(unit_no))
                                        {
                                            //same selected trailer.
                                        }
                                        else
                                        {
                                            // update 2nd trailer in DB form and manner
                                            dbLogs.UpdateMultipleTrailerInFormandManner(unit_no);
                                        }

                                    }
                                    SaveSharedPreference.saveTrailerId(BaseActivity.this, selected_trailer);
                                }
                            });

                        }
                        else if ("Token Signature could not be verified.".equals(msg))
                        {
                            ViewDialogDriverDetailsPage dialog = new ViewDialogDriverDetailsPage();
                            dialog.showDialog(BaseActivity.this, "Token Signature could not be verified, please try again");
                        }
                        else
                        {
                            BaseActivity.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run()
                                {
                                    //if (isInFront)
                                    {
                                        new MaterialDialog.Builder(BaseActivity.this)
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
                    BaseActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            //if (isInFront)
                            {
                                new MaterialDialog.Builder(BaseActivity.this)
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

    public class ViewDialogDriverDetailsPage
    {
        public void showDialog(Activity activity, String msg)
        {
            //if (isInFront)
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
