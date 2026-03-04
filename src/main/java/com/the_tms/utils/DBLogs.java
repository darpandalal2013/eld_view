package com.the_tms.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDoneException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.util.Patterns;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.the_tms.content_provider.TmsContract;
import com.the_tms.models.BulkUploadRequestModel.Record;
import com.the_tms.models.CSVdbModel.CSVEngineActivityDbmodel;
import com.the_tms.models.CSVdbModel.CSVFormAndMannerDBmodel;
import com.the_tms.models.CSVdbModel.CSVLoginLogoutDBmodel;
import com.the_tms.models.CSVdbModel.CSVdbModel;
import com.the_tms.models.Gps_pojo;
import com.the_tms.models.RecordTableModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDataModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDbModel;
import com.the_tms.ui.activity.CustomApplication;


import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.regex.Pattern;

import static com.the_tms.ui.activity.DriverStatusActivity.city;
import static com.the_tms.ui.activity.DriverStatusActivity.driver_status_changed;
import static com.the_tms.ui.activity.DriverStatusActivity.end_trip;
import static com.the_tms.ui.activity.DriverStatusActivity.getCurrentStatus;
import static com.the_tms.ui.activity.DriverStatusActivity.getOdoMeterReading;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_engine_hrs;
import static com.the_tms.ui.activity.DriverStatusActivity.odometerFinalReading;
import static com.the_tms.ui.activity.DriverStatusActivity.start_trip;
import static com.the_tms.ui.activity.DriverStatusActivity.state;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_status_changed;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_status_value;
import static com.the_tms.ui.base.BaseActivity.GetCurrentTimeStringFormatForDBDriverStatusActivity;
import static com.the_tms.ui.base.BaseActivity.driverTimeZone;
import static com.the_tms.ui.base.BaseActivity.getCSVdbModelForInsert;
import static com.the_tms.ui.activity.CustomApplication.offlineDateTime;


/**
 * Created by Amlan on 3/18/2017.
 */

public class DBLogs extends SQLiteOpenHelper
{
    public static final String DATABASE_NAME = "LogsDatabase.db";
    public static final int DATABASE_VERSION = 4;

    public static final String TMS_TABLE_NAME = "logs";
    public static final String TMS_TABLE_NAME_COPY = "logs_copy";
    public static final String TMS_STATUS_TABLE_NAME = "status_table";
    public static final String TMS_FORM_AND_MANNER_TABLE = "form_and_manner_table";
    public static final String TMS_DVIR_TABLE = "tms_dvir_table";
    public static final String TMS_DVIR_TABLE_TWO = "tms_dvir_table_two";
    public static final String TMS_ACTIVITY_TABLE = "tms_activity_table";
    public static final String TMS_EDIT_ACTIVITY_TABLE = "tms_edit_activity_table";
    public static final String LOGS_LATEST_RECORD_SEQUENCE_VALUE = "logs_latest_record_sequence_value";

    public static final String TMS_TABLE_COLUMN_ID = "_id";
    public static final String STATUS = "status";
    public static final String START_DATE = "start_date";
    public static final String END_DATE = "end_date";
    public static final String START_TIME = "start_time";
    public static final String END_TIME = "end_time";
    public static final String WEEKLY_SHIFT_STARTS = "weekly_shift_starts";
    public static final String DAILY_SHIFT_STARTS = "daily_shift_starts";
    public static final String SHIFT_COUNT = "shift_count";
    public static final String WEEK_COUNT = "week_count";
    public static final String ERROR_HOS = "error_hos";
    public static final String ERROR_HOS_DATE_TIME = "error_hos_date_time";
    public static final String EXEMPTIONS = "exemption_name";
    public static final String STATE = "state";
    public static final String CITY = "city";
    public static final String START_UTC_TIME = "start_utc_time";
    public static final String END_UTC_TIME = "end_utc_time";
    public static final String SHIFTCOMPLETED = "shift_completed";
    public static final String DATETIME = "date_time"; // end date and end time
    public static final String STARTDATETIME = "start_date_time"; // start date and start time
    public static final String CSVDATA = "csv_data"; // csv data


    public static final String TOTAL_MILES = "total_miles";
    public static final String TRUCK_NO = "truck_no";
    public static final String TRAILER_NO = "trailer_no";
    public static final String TRIP_ID = "trip_id";
    public static final String TRIP_START_TIME = "trip_start_time";
    public static final String REMARKS = "remarks";
    public static final String TOTAL_HOURS = "total_hours";
    public static final String COMPANY_ADDRESS = "company_address";
    public static final String SIGNATURE = "signature";
    public static final String END_VEHICLE_DISTANCE = "end_vehicle_distance";
    public static final String START_VEHICLE_DISTANCE = "start_vehicle_distance";
    public static final String ENGINE_HOURS = "engine_hours";
    public static final String ODOMETER_READING = "odometer_reading";
    public static final String CURRENT_ODOMETER_READING = "current_odometer_reading";
    public static final String ELD_MALFUNCTION_ID = "eld_malfunction_id";
    public static final String CSV_FORM_AND_MANNER_DATA = "csv_form_and_manner_data"; // csv data
    public static final String SEQUENCE_NUMBER = "sequence_number";


    public static final String TRAILER_ID = "trailer_id";
    public static final String TRACTOR_ID = "tractor_id";
    public static final String DRIVER_NAME = "driver_name";
    public static final String USDOT = "us_dot";
    public static final String DRIVER_ID = "driver_id";
    public static final String DRIVER_LICENSE = "driver_license";
    public static final String LICENSE_STATE = "license_state";
    public static final String TIME_ZONE = "time_zone";
    public static final String VIN_NUMBER = "vin_number";
    public static final String CO_DRIVER_NAME = "co_driver_name";
    public static final String CO_DRIVER_ID = "co_driver_id";
    public static final String CARIER_NAME = "carrier_name";
    public static final String EXEMPT_DRIVER_STATUS = "exempt_driver_status";
    public static final String START_ENGINE_HRS = "start_engine_HRS";
    public static final String END_ENGINE_HRS = "end_engine_HRS";
    public static final String CURRENT_LOCATION = "current_location";
    public static final String ORIGIN = "origin";
    public static final String DVIR_DATA = "dvir_data";
    public static final String DVIR_DATA_STATUS = "dvir_data_status";
    public static final String DVIR_DATA_VALUES = "dvir_data_values";
    public static final String DVIR_START_DATE = "dvir_start_date";
    public static final String DVIR_COLUMN_ID = "dvir_column_id";

    // Tag table create statement
    private static final String CREATE_TABLE_TAG = "CREATE TABLE IF NOT EXISTS " + TMS_STATUS_TABLE_NAME
            + "(" + TMS_TABLE_COLUMN_ID + " INTEGER PRIMARY KEY," + SHIFTCOMPLETED + " TEXT DEFAULT 'false', " +CURRENT_ODOMETER_READING+ " TEXT "+")";

    private static final String CREATE_FORM_AND_MANNER_TABLE = "CREATE TABLE IF NOT EXISTS " + TMS_FORM_AND_MANNER_TABLE
            + "(" + TMS_TABLE_COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + START_DATE + " TEXT, " + TOTAL_MILES + " TEXT, "
            + TRUCK_NO + " TEXT, " + TRAILER_NO + " TEXT, " + TRIP_ID + " TEXT, " + CARIER_NAME + " TEXT, "
            + TRIP_START_TIME + " TEXT, " + REMARKS + " TEXT, " + CO_DRIVER_NAME + " TEXT, " + TOTAL_HOURS + " TEXT, " + COMPANY_ADDRESS + " TEXT, "
            + START_VEHICLE_DISTANCE + " TEXT, "+ END_VEHICLE_DISTANCE + " TEXT, "+ SIGNATURE + " TEXT, " + TRAILER_ID + " TEXT, "
            + TRACTOR_ID + " TEXT, " + DRIVER_NAME + " TEXT, " + VIN_NUMBER + " TEXT, "+ EXEMPT_DRIVER_STATUS + " TEXT, "
            + START_ENGINE_HRS + " TEXT, "+ END_ENGINE_HRS + " TEXT, "+ CURRENT_LOCATION + " TEXT, "+ USDOT + " TEXT, "
            + DRIVER_ID + " TEXT, "+ LICENSE_STATE + " TEXT, "+ TIME_ZONE + " TEXT, "+ DRIVER_LICENSE + " TEXT, "
            + CO_DRIVER_ID + " TEXT, "+ ORIGIN + " TEXT, "+ ELD_MALFUNCTION_ID + " TEXT, "+ CSV_FORM_AND_MANNER_DATA + " TEXT "+")";

    ///////////////////////////////////////////////////////////////////////////////////////
    //gps data store table for distance calculation
    public static final String GPS_TABLE = "GPS_TABLE";
    public static final String GPS_COLUMN_ID = "column_id";
    public static final String GPS_DATA = "myRowData";

    String CREATE_GPS_TABLE = "CREATE TABLE IF NOT EXISTS " + GPS_TABLE + "("
            + GPS_COLUMN_ID + " INTEGER PRIMARY KEY," + GPS_DATA
            + " TEXT" + ")";
    ///////////////////////////////////////////////////////////////////////////////////////
    //All  new  for bulk upload
    //  Table Columns names
    private static final String TABLE_UPLOAD_LOGS = "UploadLogsTable";
    private static final String KEY_LOGS_OBJ_ID = "id";
    private static final String KEY_LOGS_OBJ_MODELS = "modelObj";
    private static final String KEY_LOGS_TIME = "objTime";

    String CREATE_UPLOAD_LOGS_TABLE = "CREATE TABLE IF NOT EXISTS " +
            TmsContract.TmsUploadLogsclass.TABLE_UPLOAD_LOGS + "("
            + TmsContract.TmsUploadLogsclass.COLUMN_KEY_LOGS_OBJ_ID + " INTEGER PRIMARY KEY," + TmsContract.TmsUploadLogsclass.COLUMN_KEY_LOGS_OBJ_MODELS
            + " TEXT," + TmsContract.TmsUploadLogsclass.COLUMN_KEY_LOGS_TIME + " TEXT" + ")";

    String CREATE_LOGS_LATEST_RECORD_SEQUENCE_VALUE_TABLE = "CREATE TABLE IF NOT EXISTS " + LOGS_LATEST_RECORD_SEQUENCE_VALUE
            + "(" + TMS_TABLE_COLUMN_ID + " INTEGER PRIMARY KEY , "+ SEQUENCE_NUMBER + " INTEGER DEFAULT 0 "+ ")";
//////////////////////////////////////////////////////////////////////////////////

    //   All  new  CSV login logout table  logs
    //  Table Columns names
    private static final String TABLE_LOGIN_LOGOUT_ACTIVITY_LOGS = "LoginLogoutActivityTable";
    private static final String KEY_LOGIN_OBJ_ID = "id";
    private static final String KEY_LOGIN_OBJ_MODELS = "modelObj";
    private static final String KEY_LOGIN_RECORD_TIME = "objTime";

    String CREATE_LOGIN_LOGOUT_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_LOGIN_LOGOUT_ACTIVITY_LOGS + "("
            + KEY_LOGIN_OBJ_ID + " INTEGER PRIMARY KEY," + KEY_LOGIN_OBJ_MODELS
            + " TEXT," + KEY_LOGIN_RECORD_TIME + " TEXT" + ")";

//////////////////////////////////////////////////////////////////////////////////

    //   All  new  CSV engine activity table  logs
    //  Table Columns names
    private static final String TABLE_ENGINE_ACTIVITY_LOGS = "EngineActivityTable";
    private static final String KEY_ENGINE_OBJ_ID = "id";
    private static final String KEY_ENGINE_OBJ_MODELS = "modelObj";
    private static final String KEY_ENGINE_RECORD_TIME = "objTime";

    String CREATE_ENGINE_ACTIVITY_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_ENGINE_ACTIVITY_LOGS + "("
            + KEY_ENGINE_OBJ_ID + " INTEGER PRIMARY KEY," + KEY_ENGINE_OBJ_MODELS
            + " TEXT," + KEY_ENGINE_RECORD_TIME + " TEXT" + ")";
////////////////////////////////////////////////////////////////////////////////////////////
 //   All  new  for un-identifed  logs
    //  Table Columns names
    private static final String TABLE_UN_IDENTIFIED_LOGS = "UnIdentifedLogsTable";
    private static final String KEY_ULOGS_OBJ_ID = "id";
    private static final String KEY_ULOGS_OBJ_MODELS = "modelObj";
    private static final String KEY_ULOGS_TIME = "objTime";

    String CREATE_UN_IDENTIFIED__LOGS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_UN_IDENTIFIED_LOGS + "("
            + KEY_ULOGS_OBJ_ID + " INTEGER PRIMARY KEY," + KEY_ULOGS_OBJ_MODELS
            + " TEXT," + KEY_ULOGS_TIME + " TEXT" + ")";
//////////////////////////////////////////////////////////////////////////////////
    //alter table quires

    // all default values
   public static String csvLOgstring=getDefalultvaluesFORcsvForlogTABLE();

    private static final String ALTER_TABLE_LOGS = "ALTER TABLE "
            + TMS_TABLE_NAME + " ADD COLUMN " + CSVDATA + " TEXT DEFAULT '"+csvLOgstring+"';";

    private static final String ALTER_TABLE_LOGS_COPY = "ALTER TABLE "
            + TMS_TABLE_NAME_COPY + " ADD COLUMN " + CSVDATA + " TEXT DEFAULT '"+csvLOgstring+"';";

   public static String csvdataForFoemandManner=getFormandMannerCSVdefaultData();

    private static final String ALTER_TABLE_FORM_MAMNNER = "ALTER TABLE "
            + TMS_FORM_AND_MANNER_TABLE + " ADD COLUMN " + CSV_FORM_AND_MANNER_DATA + " TEXT DEFAULT '"+csvdataForFoemandManner+"';";

    ///////////////////////////////////////////////////////////////////////////


     public static  String getFormandMannerCSVdefaultData(){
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
    public static String  getDefalultvaluesFORcsvForlogTABLE(){
        CSVdbModel csVdbModel = new CSVdbModel();
        csVdbModel.setEvent_record_status("0");
        csVdbModel.setEvent_record_origin("0");
        csVdbModel.setEventType("0");
        csVdbModel.setEventCode("0");
        csVdbModel.setMalfunction_indicator_status("0");
        csVdbModel.setData_dignostics_event_indicator_status("0");
        csVdbModel.setR_latitude("0");
        csVdbModel.setR_longitude("0");
        // used below when editing any log
        csVdbModel.setLocation_of_driver("");
        csVdbModel.setComments("");
        Gson gson = new Gson();
        String csVdbModelJson = gson.toJson(csVdbModel);
        return csVdbModelJson;
    }

    public static void createDivrTable(SQLiteDatabase database)
    {
        String query;
        query = "CREATE TABLE IF NOT EXISTS "+TMS_DVIR_TABLE+"( "+TMS_TABLE_COLUMN_ID+" INTEGER PRIMARY KEY, "+DVIR_COLUMN_ID+ " TEXT, "
                +DVIR_START_DATE+ " TEXT, " +DVIR_DATA+ " TEXT, " +DVIR_DATA_STATUS+ " TEXT, " +DVIR_DATA_VALUES+ " TEXT " + ")";
        database.execSQL(query);
    }

    public static void createDivrTableTwo(SQLiteDatabase database)
    {
        String query;
        query = "CREATE TABLE IF NOT EXISTS "+TMS_DVIR_TABLE_TWO+"( "+TMS_TABLE_COLUMN_ID+" INTEGER PRIMARY KEY, "+DVIR_COLUMN_ID+ " TEXT, "
                +DVIR_START_DATE+ " TEXT, " +DVIR_DATA+ " TEXT, " +DVIR_DATA_STATUS+ " TEXT, " +DVIR_DATA_VALUES+ " TEXT " + ")";
        database.execSQL(query);
    }

    public DBLogs(Context context)
    {
        super(context, DATABASE_NAME , null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db)
    {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TMS_TABLE_NAME +
                        "(" + TMS_TABLE_COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        STATUS + " TEXT, " +
                        START_DATE + " TEXT, " +
                        START_TIME + " TEXT, " +
                        END_DATE + " TEXT, " +
                        END_TIME + " TEXT, " +
                        SHIFT_COUNT + " TEXT, " +
                        WEEK_COUNT + " TEXT, " +
                        ERROR_HOS + " TEXT, " +
                        EXEMPTIONS + " TEXT, " +
                        DATETIME + " TEXT, " +
                        STARTDATETIME + " datetime,"+
                        ENGINE_HOURS + " datetime,"+
                        ODOMETER_READING + " datetime,"+
                        STATE + " TEXT, " +
                        CITY + " TEXT, " +
                        START_UTC_TIME + " datetime,"+
                        END_UTC_TIME + " datetime,"+
                        CSVDATA + " TEXT " + ")"
        );

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TMS_TABLE_NAME_COPY +
                        "(" + TMS_TABLE_COLUMN_ID + " INTEGER PRIMARY KEY, " +
                        STATUS + " TEXT, " +
                        START_DATE + " TEXT, " +
                        START_TIME + " TEXT, " +
                        END_DATE + " TEXT, " +
                        END_TIME + " TEXT, " +
                        SHIFT_COUNT + " TEXT, " +
                        WEEK_COUNT + " TEXT, " +
                        ERROR_HOS + " TEXT, " +
                        EXEMPTIONS + " TEXT, " +
                        DATETIME + " TEXT, " +
                        STARTDATETIME + " datetime,"+
                        ENGINE_HOURS + " datetime,"+
                        ODOMETER_READING + " TEXT,"+
                        STATE + " TEXT, " +
                        CITY + " TEXT, " +
                        START_UTC_TIME + " datetime,"+
                        END_UTC_TIME + " datetime,"+
                        CSVDATA + " TEXT " + ")"
        );

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TMS_ACTIVITY_TABLE +
                        "(" + TMS_TABLE_COLUMN_ID + " INTEGER PRIMARY KEY, " +
                        STATUS + " TEXT, " +
                        START_DATE + " TEXT, " +
                        START_TIME + " TEXT, " +
                        END_DATE + " TEXT, " +
                        END_TIME + " TEXT, " +
                        SHIFT_COUNT + " TEXT, " +
                        WEEK_COUNT + " TEXT, " +
                        ERROR_HOS + " TEXT, " +
                        EXEMPTIONS + " TEXT, " +
                        DATETIME + " TEXT, " +
                        STARTDATETIME + " datetime,"+
                        ENGINE_HOURS + " datetime,"+
                        ODOMETER_READING + " TEXT,"+
                        STATE + " TEXT, " +
                        CITY + " TEXT " +")"
        );

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TMS_EDIT_ACTIVITY_TABLE +
                        "(" + TMS_TABLE_COLUMN_ID + " INTEGER PRIMARY KEY, " +
                        STATUS + " TEXT, " +
                        START_DATE + " TEXT, " +
                        START_TIME + " TEXT, " +
                        END_DATE + " TEXT, " +
                        END_TIME + " TEXT, " +
                        SHIFT_COUNT + " TEXT, " +
                        WEEK_COUNT + " TEXT, " +
                        ERROR_HOS + " TEXT, " +
                        EXEMPTIONS + " TEXT, " +
                        DATETIME + " TEXT, " +
                        STARTDATETIME + " datetime,"+
                        ENGINE_HOURS + " datetime,"+
                        ODOMETER_READING + " TEXT,"+
                        STATE + " TEXT, " +
                        CITY + " TEXT " +")"
        );

        db.execSQL(CREATE_TABLE_TAG);

        db.execSQL(CREATE_FORM_AND_MANNER_TABLE);

        db.execSQL(CREATE_LOGS_LATEST_RECORD_SEQUENCE_VALUE_TABLE);

        createDivrTable(db);
        createDivrTableTwo(db);
        db.execSQL(CREATE_UPLOAD_LOGS_TABLE);
        db.execSQL(CREATE_UN_IDENTIFIED__LOGS_TABLE);
        db.execSQL(CREATE_LOGIN_LOGOUT_TABLE);
        db.execSQL(CREATE_ENGINE_ACTIVITY_TABLE);

        //db.execSQL(CREATE_GPS_TABLE);
    }





    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
    {

        /*switch (newVersion)
        {

            case 2:
                //upgrade from version 2 to 3
               // db.execSQL(DATABASE_ALTER_TEAM_TO_V3);
                Log.e("TAG","amlan inside case 2 on upgrade");
                break;
            case 3:
                Log.e("TAG","amlan inside case 3 on upgrade");

                db.execSQL(ALTER_TABLE_LOGS);
                db.execSQL(ALTER_TABLE_LOGS_COPY);
                db.execSQL(ALTER_TABLE_FORM_MAMNNER);
                db.execSQL(CREATE_LOGIN_LOGOUT_TABLE);
                db.execSQL(CREATE_ENGINE_ACTIVITY_TABLE);
              //  db.execSQL(CREATE_LOGS_LATEST_RECORD_SEQUENCE_VALUE_TABLE);
                break;

            case 4:
                db.execSQL(CREATE_LOGS_LATEST_RECORD_SEQUENCE_VALUE_TABLE);
                break;
                //and so on.. do not add breaks so that switch will
                //start at oldVersion, and run straight through to the latest

        }*/

        if(oldVersion<3)
        {
            db.execSQL(ALTER_TABLE_LOGS);
            db.execSQL(ALTER_TABLE_LOGS_COPY);
            db.execSQL(ALTER_TABLE_FORM_MAMNNER);
            db.execSQL(CREATE_LOGIN_LOGOUT_TABLE);
            db.execSQL(CREATE_ENGINE_ACTIVITY_TABLE);
        }

        if(oldVersion < 4)
        {
            db.execSQL(CREATE_LOGS_LATEST_RECORD_SEQUENCE_VALUE_TABLE);
        }

//        db.execSQL("DROP TABLE IF EXISTS " + TMS_TABLE_NAME);
//        db.execSQL("DROP TABLE IF EXISTS " + TMS_TABLE_NAME_COPY);
//        db.execSQL("DROP TABLE IF EXISTS " + TMS_STATUS_TABLE_NAME);
//        db.execSQL("DROP TABLE IF EXISTS " + TMS_FORM_AND_MANNER_TABLE );
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_UPLOAD_LOGS);
//        db.execSQL("DROP TABLE IF EXISTS " + TMS_ACTIVITY_TABLE);
//        db.execSQL("DROP TABLE IF EXISTS " + TMS_EDIT_ACTIVITY_TABLE);
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_UN_IDENTIFIED_LOGS);
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENGINE_ACTIVITY_LOGS);
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOGIN_LOGOUT_ACTIVITY_LOGS);
//        onCreate(db);
    }

    public static final String INSERT = "insert into "+ TMS_DVIR_TABLE+ " (" + TMS_TABLE_COLUMN_ID + ", "+ DVIR_DATA + ") values (?, ?)";




    public boolean insertTmsDvirData(String columnId,String dvir_start_date, String dvir_data, String dvir_status, String dvir_data_values)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DVIR_COLUMN_ID, columnId);
        contentValues.put(DVIR_START_DATE, dvir_start_date);
        contentValues.put(DVIR_DATA, dvir_data);
        contentValues.put(DVIR_DATA_STATUS, dvir_status);
        contentValues.put(DVIR_DATA_VALUES, dvir_data_values);
        db.insert(TMS_DVIR_TABLE, null, contentValues);
        return true;
    }

    public boolean insertTmsDvirDataTwo(String columnId,String dvir_start_date, String dvir_data, String dvir_status, String dvir_data_values)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DVIR_COLUMN_ID, columnId);
        contentValues.put(DVIR_START_DATE, dvir_start_date);
        contentValues.put(DVIR_DATA, dvir_data);
        contentValues.put(DVIR_DATA_STATUS, dvir_status);
        contentValues.put(DVIR_DATA_VALUES, dvir_data_values);
        db.insert(TMS_DVIR_TABLE_TWO, null, contentValues);
        return true;
    }

    public int getNoRecordsDvirTableForCurrentDay(String dateInDbFormat)
    {
        String countQuery = "SELECT  * FROM " + TMS_DVIR_TABLE +" WHERE "+DVIR_START_DATE+" = '"+dateInDbFormat+"'";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }

    public int getNoRecordsDvirTableForCurrentDayTwo(String dateInDbFormat)
    {
        String countQuery = "SELECT  * FROM " + TMS_DVIR_TABLE_TWO +" WHERE "+DVIR_START_DATE+" = '"+dateInDbFormat+"'";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }


    public void deleteDvirDataFromTableOneandTWO(){
        //take 1st date from log table .
        //convert date to 2019-05-01 this format from dvir_start_date
        //delete dates less than this date data from dvir table one
       // select start_date from logs where start_date < '16-10-2018';
        //dvir start date format :  	2019-05-01  2018-10-18 18:53:00
        //SELECT date_time FROM logs ORDER BY  date_time  ASC, _id ASC LIMIT 1;


        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT date_time FROM " + TMS_TABLE_NAME+ " ORDER BY " + DATETIME +" ASC, " +TMS_TABLE_COLUMN_ID +" ASC LIMIT 1";
        //System.out.println("getRecordToUpdatePerMinute Query --> "+selectedDateRecordQuery);
        Cursor rest =  db.rawQuery(selectedDateRecordQuery, null);
        String[] dateval = new String[2];
        if (rest != null) {
            while (rest.moveToNext()) {
                String dateTimeCol = rest.getString(rest.getColumnIndex("date_time"));
                // take only date from this string ; i.e no time ;
               dateval = dateTimeCol.split(Pattern.quote(" "));
                }
            }

        if(dateval[0] != null)
        {
            // delete all data DVIR DATA
            deleteDvirRecord(dateval[0].trim());
            deleteDvirRecordFromTableTwo(dateval[0].trim());
        }




    }

    public boolean updateDvirData(String id, String getCurrentDateInDbFormat ,String dvir_data_status ,String dvir_data_values)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DVIR_DATA_STATUS, dvir_data_status);
        contentValues.put(DVIR_DATA_VALUES, dvir_data_values);
        db.update(TMS_DVIR_TABLE, contentValues, DVIR_COLUMN_ID + " = '"+id+"' AND "+DVIR_START_DATE+" = '"+getCurrentDateInDbFormat+"'" , null );
        return true;
    }

    public boolean updateDvirDataTwo(String id, String getCurrentDateInDbFormat ,String dvir_data_status ,String dvir_data_values)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DVIR_DATA_STATUS, dvir_data_status);
        contentValues.put(DVIR_DATA_VALUES, dvir_data_values);
        db.update(TMS_DVIR_TABLE_TWO, contentValues, DVIR_COLUMN_ID + " = '"+id+"' AND "+DVIR_START_DATE+" = '"+getCurrentDateInDbFormat+"'" , null );
        return true;
    }

    public Cursor getDvirRecordsForCurrentDateOnly(String date)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_DVIR_TABLE + " WHERE " + DVIR_START_DATE + "=?" ;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{date});
        return res;
    }

    public Cursor getDvirRecordsForCurrentDateOnlyTwo(String date)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_DVIR_TABLE_TWO + " WHERE " + DVIR_START_DATE + "=?" ;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{date});
        return res;
    }

    public Integer deleteDvirRecord(String selectedDate)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TMS_DVIR_TABLE, DVIR_START_DATE + "<?", new String[]{selectedDate});
    }
    public Integer deleteDvirRecordFromTableTwo(String selectedDate)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TMS_DVIR_TABLE_TWO, DVIR_START_DATE + "<?", new String[]{selectedDate});
    }




    public boolean insertNewFormAndMannerRecord(String start_date, String total_miles, String truck_no, String trailer_no, String trip_id,
                                                String carrier_name, String trip_start_time, String remarks, String co_driver_name,
                                                String total_hours,String company_addrress,String start_vehicle_distance,
                                                String end_behicle_distance, String signature, String trailer_id, String tractor_id,
                                                String driver_name,
                                                String vin_number, String exempt_driver_status, String start_engine_HRS,
                                                String end_engine_HRS, String current_location, String us_dot, String driver_id,
                                                String license_state, String time_zone, String driver_license, String co_driver_id,
                                                String origin, String malfunctionId ,String csvFormData)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(START_DATE, start_date);
        contentValues.put(TOTAL_MILES, total_miles);
        contentValues.put(TRUCK_NO, truck_no);
        contentValues.put(TRAILER_NO, trailer_no);
        contentValues.put(TRIP_ID, trip_id);
        contentValues.put(CARIER_NAME, carrier_name);
        contentValues.put(TRIP_START_TIME, trip_start_time);
        contentValues.put(REMARKS, remarks);
        contentValues.put(CO_DRIVER_NAME, co_driver_name);
        contentValues.put(TOTAL_HOURS, total_hours);
        contentValues.put(COMPANY_ADDRESS, company_addrress);
        contentValues.put(START_VEHICLE_DISTANCE, start_vehicle_distance);
        contentValues.put(END_VEHICLE_DISTANCE, end_behicle_distance);
        contentValues.put(SIGNATURE, signature);

        contentValues.put(TRAILER_ID, trailer_id);
        contentValues.put(TRACTOR_ID, tractor_id);
        contentValues.put(DRIVER_NAME, driver_name);
        contentValues.put(VIN_NUMBER, vin_number);
        contentValues.put(EXEMPT_DRIVER_STATUS, exempt_driver_status);
        contentValues.put(START_ENGINE_HRS, start_engine_HRS);
        contentValues.put(END_ENGINE_HRS, end_engine_HRS);
        contentValues.put(CURRENT_LOCATION, current_location);
        contentValues.put(USDOT, us_dot);
        contentValues.put(DRIVER_ID, driver_id);
        contentValues.put(LICENSE_STATE, license_state);
        contentValues.put(TIME_ZONE, time_zone);
        contentValues.put(DRIVER_LICENSE, driver_license);
        contentValues.put(CO_DRIVER_ID, co_driver_id);
        contentValues.put(ORIGIN, origin);
        contentValues.put(CSV_FORM_AND_MANNER_DATA, csvFormData);
        db.insert(TMS_FORM_AND_MANNER_TABLE, null, contentValues);
        return true;
    }

    public boolean updateTotalMilesAndTotalHoursWithCSVdata(String current_date, String total_miles, String total_hours,
                                                 String start_vehicle_dist, String end_vehicle_distance, String eldMalfunctionId ,String csvFromDataToUpdate)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TOTAL_HOURS, total_hours);
        contentValues.put(TOTAL_MILES, total_miles);
        contentValues.put(START_VEHICLE_DISTANCE, start_vehicle_dist);
        contentValues.put(END_VEHICLE_DISTANCE, end_vehicle_distance);
        contentValues.put(ELD_MALFUNCTION_ID, eldMalfunctionId);
        contentValues.put(CSV_FORM_AND_MANNER_DATA, csvFromDataToUpdate);
        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[] { current_date } );
        return true;
    }
    public boolean updateTotalMilesAndTotalHours(String current_date, String total_miles,String total_hours,
                                                 String start_vehicle_dist, String end_vehicle_distance, String eldMalfunctionId )
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TOTAL_HOURS, total_hours);
        contentValues.put(TOTAL_MILES, total_miles);
        contentValues.put(START_VEHICLE_DISTANCE, start_vehicle_dist);
        contentValues.put(END_VEHICLE_DISTANCE, end_vehicle_distance);
        contentValues.put(ELD_MALFUNCTION_ID, eldMalfunctionId);
        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[] { current_date } );
        return true;
    }


    //new
    public Cursor getStartVehicleDistAndEndVehicleDistFromDB(String start_date)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM form_and_manner_table WHERE start_date = '"+start_date+"'";
        System.out.println("getOnlySelectedDateRecords --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    //new
    public boolean updateTotalMilesOnly(String current_date,  String total_miles)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TOTAL_MILES, total_miles);
        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[] { current_date } );
        return true;
    }

    public void updateTripIdAndTripStartTimeFromLoadingPopup(String trip_id, String startTime, String id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TRIP_ID, trip_id);
        contentValues.put(TRIP_START_TIME, startTime);
        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, TMS_TABLE_COLUMN_ID + " = "+id, null );
    }

    public Cursor getTripStartTimeAndEndTimeFromDB(String date)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_FORM_AND_MANNER_TABLE + " WHERE " + START_DATE + "=?" ;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{date});
        return res;
    }

    public Cursor getStoredDifference(String date)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT " +TOTAL_MILES+ " FROM " + TMS_FORM_AND_MANNER_TABLE + " WHERE " + START_DATE + " = '" + date+"'";
        System.out.println("getStoredDifference "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public boolean updateTripStartTime(String current_date, String start_time)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TRIP_START_TIME, start_time);
        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[] { current_date } );
        return true;
    }

    public Cursor getFormAndMannerData(String date)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_FORM_AND_MANNER_TABLE + " WHERE " + START_DATE + "=?" ;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{date});
        return res;
    }

    public boolean updateEndEngineHrsTime(String current_date, String endEngineHoursTime, String currentLocation,String cd )
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_ENGINE_HRS, endEngineHoursTime);
        contentValues.put(CURRENT_LOCATION, currentLocation);
        contentValues.put(CO_DRIVER_NAME, cd);
        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[] { current_date } );
        return true;
    }




//    public int getFormAndMannerRecordCount()
//    {
//        String countQuery = "SELECT  * FROM " + TMS_FORM_AND_MANNER_TABLE;
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor cursor = db.rawQuery(countQuery, null);
//        int cnt = cursor.getCount();
//        cursor.close();
//        return cnt;
//    }

    public int checkForEmptyRecordForASelectedDate(String date)
    {
        String countQuery = "SELECT  * FROM " + TMS_FORM_AND_MANNER_TABLE  + " WHERE " + START_DATE + " = '"+date+"'";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }

    public int checkForEmptyRecordForASelectedDateForLogsTable(String date)
    {
        String countQuery = "SELECT  * FROM " + TMS_TABLE_NAME  + " WHERE " + START_DATE + " = '"+date+"'";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }

    public boolean insertNewTmsActivityRecord(String status, String start_date, String start_time, String end_date ,
                                      String end_time, String shift_count, String error_hos, String exemption_name,
                                      String date_time, String start_date_time, String engine_hours,
                                      String odometer_reading, String state, String city)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(STATUS, status);
        contentValues.put(START_DATE, start_date);
        contentValues.put(START_TIME, start_time);
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(ERROR_HOS, error_hos);
        contentValues.put(EXEMPTIONS, exemption_name);
        contentValues.put(DATETIME, date_time);
        contentValues.put(STARTDATETIME, start_date_time);
        contentValues.put(ENGINE_HOURS, engine_hours);
        contentValues.put(ODOMETER_READING, odometer_reading);
        contentValues.put(STATE, state);
        contentValues.put(CITY, city);
        db.insert(TMS_ACTIVITY_TABLE, null, contentValues);
        return true;
    }

    public Cursor getOnlySelectedShiftRecordsFromActivityTable(String shiftNumber)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_ACTIVITY_TABLE + " WHERE " + SHIFT_COUNT + "=?" ;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{shiftNumber});
        return res;
    }


    /*public boolean insertNewTmsEditActivityRecord(String status, String start_date, String start_time, String end_date ,
                                              String end_time, String shift_count, String error_hos, String exemption_name,
                                              String date_time, String start_date_time, String engine_hours,
                                              String odometer_reading, String state, String city)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(STATUS, status);
        contentValues.put(START_DATE, start_date);
        contentValues.put(START_TIME, start_time);
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(ERROR_HOS, error_hos);
        contentValues.put(EXEMPTIONS, exemption_name);
        contentValues.put(DATETIME, date_time);
        contentValues.put(STARTDATETIME, start_date_time);
        contentValues.put(ENGINE_HOURS, engine_hours);
        contentValues.put(ODOMETER_READING, odometer_reading);
        contentValues.put(STATE, state);
        contentValues.put(CITY, city);
        db.insert(TMS_EDIT_ACTIVITY_TABLE, null, contentValues);
        return true;
    }*/

    public boolean insertNewTmsRecord(String status, String start_date, String start_time, String end_date ,
                                      String end_time, String shift_count, String week_count, String error_hos, String exemption_name,
                                      String date_time, String start_date_time, String engine_hours,
                                      String odometer_reading, String state, String city)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(STATUS, status);
        contentValues.put(START_DATE, start_date);
        contentValues.put(START_TIME, start_time);
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(WEEK_COUNT, week_count);
        contentValues.put(ERROR_HOS, error_hos);
        contentValues.put(EXEMPTIONS, exemption_name);
        contentValues.put(DATETIME, date_time);
        contentValues.put(STARTDATETIME, start_date_time);
        contentValues.put(ENGINE_HOURS, engine_hours);
        contentValues.put(ODOMETER_READING, odometer_reading);
        contentValues.put(STATE, state);
        contentValues.put(CITY, city);
        db.insert(TMS_TABLE_NAME, null, contentValues);
        return true;
    }

    public boolean insertNewTmsRecord333(String status, String start_date, String start_time, String end_date ,
                                      String end_time, String shift_count, String week_count, String error_hos, String exemption_name,
                                      String date_time, String start_date_time, String engine_hours,
                                      String odometer_reading, String state, String city,String csvData)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(STATUS, status);
        contentValues.put(START_DATE, start_date);
        contentValues.put(START_TIME, start_time);
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(WEEK_COUNT, week_count);
        contentValues.put(ERROR_HOS, error_hos);
        contentValues.put(EXEMPTIONS, exemption_name);
        contentValues.put(DATETIME, date_time);
        contentValues.put(STARTDATETIME, start_date_time);
        contentValues.put(ENGINE_HOURS, engine_hours);
        contentValues.put(ODOMETER_READING, odometer_reading);
        contentValues.put(STATE, state);
        contentValues.put(CITY, city);
        contentValues.put(CSVDATA, csvData);
        db.insert(TMS_TABLE_NAME, null, contentValues);


        return true;
    }



    public boolean insertIntoTmsRecordCopy333(String status, String start_date, String start_time, String end_date ,
                                           String end_time, String shift_count,String week_count,String error_hos, String exemption_name,
                                           String date_time, String start_date_time, String engine_hours,
                                           String odometer_reading, String state, String city,String csvData)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(STATUS, status);
        contentValues.put(START_DATE, start_date);
        contentValues.put(START_TIME, start_time);
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(WEEK_COUNT, week_count);
        contentValues.put(ERROR_HOS, error_hos);
        contentValues.put(EXEMPTIONS, exemption_name);
        contentValues.put(DATETIME, date_time);
        contentValues.put(STARTDATETIME, start_date_time);
        contentValues.put(ENGINE_HOURS, engine_hours);
        contentValues.put(ODOMETER_READING, odometer_reading);
        contentValues.put(STATE, state);
        contentValues.put(CITY, city);
        contentValues.put(CSVDATA, csvData);
        db.insert(TMS_TABLE_NAME_COPY, null, contentValues);
        return true;
    }

    public boolean insertIntoTmsRecordCopy(String status, String start_date, String start_time, String end_date ,
                                            String end_time, String shift_count,String week_count,String error_hos, String exemption_name,
                                           String date_time, String start_date_time, String engine_hours,
                                           String odometer_reading, String state, String city)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(STATUS, status);
        contentValues.put(START_DATE, start_date);
        contentValues.put(START_TIME, start_time);
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(WEEK_COUNT, week_count);
        contentValues.put(ERROR_HOS, error_hos);
        contentValues.put(EXEMPTIONS, exemption_name);
        contentValues.put(DATETIME, date_time);
        contentValues.put(STARTDATETIME, start_date_time);
        contentValues.put(ENGINE_HOURS, engine_hours);
        contentValues.put(ODOMETER_READING, odometer_reading);
        contentValues.put(STATE, state);
        contentValues.put(CITY, city);
        db.insert(TMS_TABLE_NAME_COPY, null, contentValues);
        return true;
    }

    public boolean updateTmsRecord(Integer id, String end_date, String end_time, String shift_count, String week_count, String date_time,String csvDataforUpdate)
    {
        System.out.println("Id --> "+id);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(WEEK_COUNT, week_count);
        contentValues.put(DATETIME, date_time);
        contentValues.put(CSVDATA, csvDataforUpdate);

        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }
    public boolean updateTmsRecord3(Integer id, String end_date, String end_time, String shift_count, String week_count, String date_time)
    {
        System.out.println("Id --> "+id);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(WEEK_COUNT, week_count);
        contentValues.put(DATETIME, date_time);


        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }


    public boolean updateTmsRecordTmp(Integer id, String endTime, String newStatus)
    {
        System.out.println("Id --> "+id);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_TIME, endTime);
        contentValues.put(DATETIME, newStatus);

        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        db.update(TMS_TABLE_NAME_COPY, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }


    public void deleteEngineTableRecords(){

        //engine activity table
        // SELECT * FROM EngineActivityTable ORDER BY id DESC LIMIT 1;
        SQLiteDatabase db1 = this.getReadableDatabase();
        SQLiteDatabase db = this.getWritableDatabase();
        String myid="0";
        try{
            myid=DatabaseUtils.stringForQuery(db1,"SELECT id FROM EngineActivityTable ORDER BY id DESC LIMIT 1",null);

        }catch (Exception e){
            myid="0";
        }
        int sequenceIDlogs = Integer.parseInt(myid);
        int resultid=sequenceIDlogs - 100;
        if(resultid >0)
        {

            String delOldRecordFromLogsCopy = "DELETE FROM " + TABLE_ENGINE_ACTIVITY_LOGS + " WHERE " + KEY_ENGINE_OBJ_ID + " < '" + resultid + "'";
            db.execSQL(delOldRecordFromLogsCopy);
        }

        db1.close();
        db.close();
    }

    public void deleteFormandMannerRecords(){

        SQLiteDatabase db1 = this.getReadableDatabase();
        SQLiteDatabase db = this.getWritableDatabase();
        String myid="0";
        try{
            myid=DatabaseUtils.stringForQuery(db1,"SELECT _id FROM form_and_manner_table ORDER BY _id DESC LIMIT 1",null);
            Log.e("TAG","delete FormandMann current count="+myid);
        }catch (SQLiteDoneException localSQLiteDoneException){
            myid="0";
        }
        int sequenceIDlogs = Integer.parseInt(myid);
        int resultid=sequenceIDlogs - 100;
        if(resultid >0)
        {

            String delOldRecordFromLogsCopy = "DELETE FROM " + TMS_FORM_AND_MANNER_TABLE + " WHERE " + TMS_TABLE_COLUMN_ID + " < '" + resultid + "'";
            db.execSQL(delOldRecordFromLogsCopy);
        }

        db1.close();
        db.close();
    }

    public void deleteLoginTableRecords(){

        //engine activity table
        // SELECT * FROM EngineActivityTable ORDER BY id DESC LIMIT 1;
        SQLiteDatabase db1 = this.getReadableDatabase();
        SQLiteDatabase db = this.getWritableDatabase();
        String myid="0";
        try{
            myid=DatabaseUtils.stringForQuery(db1,"SELECT id FROM LoginLogoutActivityTable ORDER BY id DESC LIMIT 1",null);

        }catch (SQLiteDoneException localSQLiteDoneException){
            myid="0";
        }
        int sequenceIDlogs = Integer.parseInt(myid);
        int resultid=sequenceIDlogs - 100;
        if(resultid >0)
        {

            String delOldRecordFromLogsCopy = "DELETE FROM " + TABLE_LOGIN_LOGOUT_ACTIVITY_LOGS + " WHERE " + KEY_LOGIN_OBJ_ID + " < '" + resultid + "'";
            db.execSQL(delOldRecordFromLogsCopy);
        }
        db1.close();
        db.close();

    }
    public void  deleteOldRecordsFromLogsCopy()
    {
        int sequenceIDlogs = getLastSequenceFromTable();
        int resultid=sequenceIDlogs - 100;
        if(resultid >0)
        {
            SQLiteDatabase db = this.getWritableDatabase();
            String delOldRecordFromLogsCopy = "DELETE FROM " + TMS_TABLE_NAME_COPY + " WHERE " + TMS_TABLE_COLUMN_ID + " < '" + resultid + "'";
            db.execSQL(delOldRecordFromLogsCopy);
        }
    }

    public void deleteRecords(int id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        String delOldRecords = "DELETE FROM "+TMS_TABLE_NAME+" WHERE "+TMS_TABLE_COLUMN_ID+" = "+id;
        db.execSQL(delOldRecords);
        db.close();
    }

    public boolean updateTmsWeekCountRecordTmp(Integer id, String status)
    {
        System.out.println("Id --> "+id);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(STATUS, status);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        db.update(TMS_TABLE_NAME_COPY, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateTmsRecordForDummyRecords(Integer id, String end_date, String end_time, String date_time)
    {
        System.out.println("Id --> "+id);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(DATETIME, date_time);

        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id)} );

        db.close();
        return true;
    }
    public boolean updateTmsRecordForDummyRecordsCopy(Integer id, String end_date, String end_time, String date_time)
    {
        System.out.println("Id --> "+id);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(DATETIME, date_time);

        db.update(TMS_TABLE_NAME_COPY, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateStartTimeTmsRecord(Integer id, String start_date, String start_time, String shift_count, String start_date_time,
                                            String week_count,String csvdd)
    {
        System.out.println("Id --> "+id);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(START_DATE, start_date);
        contentValues.put(START_TIME, start_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(WEEK_COUNT, week_count);
        contentValues.put(STARTDATETIME, start_date_time);
        contentValues.put(CSVDATA, csvdd);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }


    public boolean updateStatusOnly(Integer id, String status, String comments, String driverEnteredLocation)
    {
        System.out.println("Id --> "+id);
        SQLiteDatabase db = this.getWritableDatabase();

        String csvData = "";
        try
        {
            csvData = DatabaseUtils.stringForQuery(db, "SELECT csv_data FROM "+TMS_TABLE_NAME+" WHERE _id = '"+id+"'", null);
        }
        catch (SQLiteDoneException localSQLiteDoneException)
        {
            csvData = "No Records Found";
        }

        //String[] values = new String[csvData.length()];
        CSVdbModel   oldCsvDbmodel=null;
        if (!"".equals(csvData) && !"No Records Found".equals(csvData)) {
            // new way
            Gson gsonObj = new Gson();
            Type type = new TypeToken<CSVdbModel>() {}.getType();
            oldCsvDbmodel = gsonObj.fromJson(csvData, type);

            if (status.equals(TMSConstant.DriversStatus.DRIVING)) {
                oldCsvDbmodel.setEventType("1");
                oldCsvDbmodel.setEventCode("3");
            } else if (status.equals(TMSConstant.DriversStatus.OFF_DUTY)) {
                oldCsvDbmodel.setEventType("1");
                oldCsvDbmodel.setEventCode("1");
            } else if (status.equals(TMSConstant.DriversStatus.ON_DUTY)
                    || (status.equals(TMSConstant.DriversStatus.LOADING))
                    || (status.equals(TMSConstant.DriversStatus.UNLOADING))
                    || (status.equals(TMSConstant.DriversStatus.FUELING))
                    || (status.equals(TMSConstant.DriversStatus.PreTripDVIR))
                    || (status.equals(TMSConstant.DriversStatus.PostTripDVIR))
                    || (status.equals(TMSConstant.DriversStatus.CargoInspection))
                    || (status.equals(TMSConstant.DriversStatus.RoadSideInspection))
                    || (status.equals(TMSConstant.DriversStatus.OTHER))) {
                oldCsvDbmodel.setEventType("1");
                oldCsvDbmodel.setEventCode("4");
            } else if (status.equals(TMSConstant.DriversStatus.SLEEPER_BIRTH)) {
                oldCsvDbmodel.setEventType("1");
                oldCsvDbmodel.setEventCode("2");
            } else if (status.equals(TMSConstant.DriversStatus.YARD_MOVES)) {
                oldCsvDbmodel.setEventType("3");
                oldCsvDbmodel.setEventCode("2");
            } else if (status.equals(TMSConstant.DriversStatus.PERSONAL_CONVENCE)) {
                oldCsvDbmodel.setEventType("3");
                oldCsvDbmodel.setEventCode("1");
            } else {
                //for 30 min break or 34 hr reset
                oldCsvDbmodel.setEventType("1");
                oldCsvDbmodel.setEventCode("1");
            }


            oldCsvDbmodel.setEvent_record_origin("2");
            oldCsvDbmodel.setEvent_record_status("1");

            oldCsvDbmodel.setComments(comments);
            oldCsvDbmodel.setLocation_of_driver(driverEnteredLocation);

            Gson gson = new Gson();
            String csVdbModelJson = gson.toJson(oldCsvDbmodel);

            ContentValues contentValues = new ContentValues();
            contentValues.put(STATUS, status);
            contentValues.put(CSVDATA, csVdbModelJson);
            //String newStringcsv = getCSVdbModelForInsert(status);//Amlan
            db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[]{Integer.toString(id)});
        }
        return true;
    }

    public void insertLatestSequenceNum(int seqID){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TMS_TABLE_COLUMN_ID, 1);
        contentValues.put(SEQUENCE_NUMBER, seqID);
        db.insert(LOGS_LATEST_RECORD_SEQUENCE_VALUE, null, contentValues);
    }
    public int getLastSequenceFromTable(){
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT "+ SEQUENCE_NUMBER+" FROM "+LOGS_LATEST_RECORD_SEQUENCE_VALUE +" LIMIT 1";
        Cursor cursor =  db.rawQuery(selectedDateRecordQuery, null);
        int seqid =0;
        if (cursor != null) {
            while (cursor.moveToNext()) {
                seqid = cursor.getInt(cursor.getColumnIndex(SEQUENCE_NUMBER));
            }
        }
        // String result = DatabaseUtils.(db, "SELECT "+ SEQUENCE_NUMBER+" FROM "+LOGS_LATEST_RECORD_SEQUENCE_VALUE +" LIMIT 1", null);
        return  seqid;
    }

    public void updateSequenceValue()
    {
        SQLiteDatabase db = this.getWritableDatabase();
         String lastSequence = DatabaseUtils.stringForQuery(db, "SELECT seq FROM sqlite_sequence where name = '"+TMS_TABLE_NAME +"'", null);
      Log.d("SEQ","SEQ===="+lastSequence);
        ContentValues contentValues = new ContentValues();
        contentValues.put(SEQUENCE_NUMBER, lastSequence);
        db.update(LOGS_LATEST_RECORD_SEQUENCE_VALUE, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { "1" } );
       // db.update(LOGS_LATEST_RECORD_SEQUENCE_VALUE, contentValues , null,null );
    }

    public Cursor getRecordToUpdatePerMinuteFromSequence()
    {

        SQLiteDatabase db = this.getReadableDatabase();
      //  String result = DatabaseUtils.stringForQuery(db, "SELECT "+ SEQUENCE_NUMBER+" FROM "+LOGS_LATEST_RECORD_SEQUENCE_VALUE +" LIMIT 1", null);
       int sequenceID = getLastSequenceFromTable();
       // int recordSeq =Integer.parseInt(result);
        String query = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + TMS_TABLE_COLUMN_ID + " = "+sequenceID;
        Cursor res =  db.rawQuery(query, null);
        //System.out.println("query --> "+query);
        return res;

    }

    public Cursor getRecordToUpdatePerMinute()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME+ " ORDER BY " + DATETIME +" DESC, " +TMS_TABLE_COLUMN_ID +" DESC LIMIT 1";
        //System.out.println("getRecordToUpdatePerMinute Query --> "+selectedDateRecordQuery);
        Cursor rest =  db.rawQuery(selectedDateRecordQuery, null);
        return rest;
    }

    public void updateStatusOnlyForLastStatus(Integer id, String status)
    {
        if (getProfilesCount() > 0)
        {
            System.out.println("Id --> "+id);
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(STATUS, status);
            db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
            db.update(TMS_TABLE_NAME_COPY, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        }
    }

    public Cursor getTheVeryFirstRecordOfDatabase()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME+ " ORDER BY " + DATETIME +" ASC, " +TMS_TABLE_COLUMN_ID +" ASC LIMIT 1";
        //System.out.println("getRecordToUpdatePerMinute Query --> "+selectedDateRecordQuery);
        Cursor rest =  db.rawQuery(selectedDateRecordQuery, null);
        return rest;
    }

    public Cursor getFormAndMannerTableLatestIndex()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_FORM_AND_MANNER_TABLE+ " ORDER BY " +TMS_TABLE_COLUMN_ID +" DESC LIMIT 1";
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getExemptionStatusForCurrentRecord(int id)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + TMS_TABLE_COLUMN_ID + " = "+String.valueOf(id);
        Cursor res =  db.rawQuery(query, null);
        //System.out.println("query --> "+query);
        return res;
    }

    public Cursor GetCurrentDayShiftCount(String date)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        //select shift_count from logs where end_date = '10-05-2017' Limit 1
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + END_DATE + " = '" +date+"' Limit 1";
        System.out.println("Shift count --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);



        return res;
    }

    public String GetMaxShiftCount()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String result = DatabaseUtils.stringForQuery(db, "SELECT Max("+SHIFT_COUNT+") FROM "+TMS_TABLE_NAME+" LIMIT 1", null);
        return result;
    }

    public Cursor checkForExemptionForCurrentShift(String shiftNumber, String exemptionName)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT "+EXEMPTIONS+" FROM " + TMS_TABLE_NAME + " WHERE " + SHIFT_COUNT
                + " = " +shiftNumber+" AND "+EXEMPTIONS+ " Like '%"+exemptionName+"%'" ;
        System.out.println("final query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getSortedRecordsAsPerDateAfterEdit()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        //String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME+ " ORDER BY " + DATETIME +" ASC, " +SHIFT_COUNT;
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME+ " ORDER BY " + DATETIME +" ASC, " + TMS_TABLE_COLUMN_ID +" ASC";
        System.out.println("getSortedRecordsAsPerDateAfterEdit --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public boolean updateTmsRecordCopy(Integer id, String end_date, String end_time, String shift_count, String date_time)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_DATE, end_date);
        contentValues.put(END_TIME, end_time);
        contentValues.put(SHIFT_COUNT, shift_count);
        contentValues.put(DATETIME, date_time);
        db.update(TMS_TABLE_NAME_COPY, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }



    public boolean updateShiftCount(Integer id, String shift_count)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(SHIFT_COUNT, shift_count);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateWeeklyShiftCount(Integer id, String weekly_shift_count)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(WEEK_COUNT, weekly_shift_count);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateErrorStatus(Integer id,  String error_hos)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ERROR_HOS, error_hos);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        //System.out.println("Update Query "+contentValues);
        return true;
    }

    /* Added by ALok */
    public Cursor getLogsByStartDate(String start_date)
    {
//        SELECT _id, date_time, odometer_reading,engine_hours,
//        (SELECT case when round(A.odometer_reading - B.odometer_reading,2) < 0 then 0 else  case when round(A.odometer_reading - B.odometer_reading,2) > 9999 then 9999 else  round(A.odometer_reading - B.odometer_reading,2)  end  end
//        FROM logs as B
//        WHERE B.date_time = (SELECT MAX(date_time) FROM logs C WHERE C.date_time < A.date_time)) AS ododifference,
//        (SELECT case when round(A.engine_hours - B.engine_hours,2) < 0 then 0 else  case when round(A.engine_hours - B.engine_hours,2) > 99 then 99 else  round(A.engine_hours - B.engine_hours,2)  end  end
//        FROM logs as B
//        WHERE B.date_time = (SELECT MAX(date_time) FROM logs C WHERE C.date_time < A.date_time)) AS engindifference
//        FROM logs as A WHERE start_date = '25-04-2018' ORDER BY start_date_time
        SQLiteDatabase db = this.getReadableDatabase();
        String query3="SELECT *,\n" +
                "        (SELECT case when round(A.odometer_reading - B.odometer_reading,2) < 0 then 0 else  case when round(A.odometer_reading - B.odometer_reading,2) > 9999 then 0 else  round(A.odometer_reading - B.odometer_reading,2)  end  end\n" +
                "        FROM logs as B\n" +
                "        WHERE B.date_time = (SELECT MAX(date_time) FROM logs C WHERE C.date_time < A.date_time)) AS ododifference,\n" +
                "        (SELECT case when round(A.engine_hours - B.engine_hours,1) < 0 then 0 else  case when round(A.engine_hours - B.engine_hours,1) > 99 then 0 else  round(A.engine_hours - B.engine_hours,1)  end  end\n" +
                "        FROM logs as B\n" +
                "        WHERE B.date_time = (SELECT MAX(date_time) FROM logs C WHERE C.date_time < A.date_time)) AS engindifference\n" +
                "        FROM logs as A WHERE start_date = '"+start_date+"' ORDER BY start_date_time";


        String query2="SELECT *,\n" +
                "        (SELECT round(A.odometer_reading - B.odometer_reading,2)\n" +
                "        FROM logs as B\n" +
                "        WHERE B.date_time = (SELECT MAX(date_time) FROM logs C WHERE C.date_time < A.date_time)) AS ododifference,\n" +
                "        (SELECT round(A.engine_hours - B.engine_hours,2)\n" +
                "        FROM logs as B\n" +
                "        WHERE B.date_time = (SELECT MAX(date_time) FROM logs C WHERE C.date_time < A.date_time)) AS engindifference\n" +
                "        FROM logs as A WHERE start_date = '"+start_date+"' ORDER BY start_date_time";


        String selectedDateRecordQuery = "SELECT  * FROM logs WHERE start_date = '"+start_date+"' ORDER BY start_date_time";
        //System.out.println("New Query --> "+selectedDateRecordQuery);
        System.out.println("getOnlySelectedDateRecords --> "+query3);
        Cursor res =  db.rawQuery(query3, null);
        return res;
    }


    public boolean updateErrorStatusCopy(Integer id,  String error_hos)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(ERROR_HOS, error_hos);
        db.update(TMS_TABLE_NAME_COPY, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateExemptionName(Integer id,  String exemption_name)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(EXEMPTIONS, exemption_name);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateExemptionNameCopy(Integer id,  String exemption_name)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(EXEMPTIONS, exemption_name);
        db.update(TMS_TABLE_NAME_COPY, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public Integer deleteRecord(String selectedDate)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TMS_TABLE_NAME, END_DATE + "<?", new String[]{selectedDate});
    }

    public Integer deleteRecordCopy(String selectedDate)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TMS_TABLE_NAME_COPY, END_DATE + "<?", new String[]{selectedDate});
    }

    public Cursor getErrorColumnRecordById(int id)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery("SELECT " +ERROR_HOS +" FROM " + TMS_TABLE_NAME + " WHERE " + TMS_TABLE_COLUMN_ID + "=?", new String[]{Integer.toString(id)});
        return res;
    }



    public Cursor getAllRecordsById(int id)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + TMS_TABLE_COLUMN_ID + " = "+id;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        System.out.println("Res --> "+selectedDateRecordQuery);
        return res;
    }

    public Cursor getAllRecordsByIdForEditLogs(int id)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + TMS_TABLE_COLUMN_ID + " = "+id;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        System.out.println("Res --> "+selectedDateRecordQuery);
        return res;
    }

//    public Cursor getTmsRecordCopy(int id)
//    {
//        SQLiteDatabase db = this.getReadableDatabase();
//        Cursor res =  db.rawQuery("SELECT * FROM " + TMS_TABLE_NAME_COPY + " WHERE " + TMS_TABLE_COLUMN_ID + "=?", new String[]{Integer.toString(id)});
//        return res;
//    }

    public Cursor getOnlySelectedDateRecordsNew2(String selectedDate)
    {


        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "select * from (SELECT * FROM logs WHERE start_date = '"+selectedDate+"' ORDER BY start_date_time ASC) order by start_date_time";
        System.out.println("getOnlySelectedDateRecordsNew2 --> "+selectedDateRecordQuery);
        Cursor res = db.rawQuery(selectedDateRecordQuery, null);
        return res;

//select * from (SELECT * FROM logs WHERE start_date = '24-04-2017' ORDER BY start_date_time ASC) union select * from (SELECT * FROM logs WHERE start_date = '23-04-2017' ORDER BY start_date_time DESC limit 1)
    }

    public Cursor getOnlySelectedDateRecordsNew(String selectedDate)
    {
        String inputPattern = "dd-MM-yyyy";
        String outputPattern = "yyyy-MM-dd";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        Date date = null;
        String str = null;

        try {
            date = inputFormat.parse(selectedDate);
            str = outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        String untildate = str;//can take any date in current format
        SimpleDateFormat dateFormat = new SimpleDateFormat( "yyyy-MM-dd" );
        Calendar calNew = Calendar.getInstance();
        try
        {
            calNew.setTime( dateFormat.parse(untildate));
        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }
        calNew.add( Calendar.DATE, -1 );
        String convertedDate = dateFormat.format(calNew.getTime());
        //System.out.println("Date decreased by one.."+convertedDate);


        String inputPatternNew = "yyyy-MM-dd";
        String outputPatternNew = "dd-MM-yyyy";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);

        Date dateNew = null;
        String strNew = null;

        try
        {
            dateNew = inputFormatNew.parse(convertedDate);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e)
        {
            e.printStackTrace();
        }

        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "select * from (SELECT  * FROM logs WHERE start_date = '"+strNew+"' ORDER BY start_date_time DESC limit 1) union select * from (SELECT  * FROM logs WHERE start_date = '"+selectedDate+"' ORDER BY start_date_time ASC) order by start_date_time";
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;

        //select * from (SELECT  * FROM logs WHERE start_date = '24-04-2017' ORDER BY start_date_time ASC) union select * from (SELECT  * FROM logs WHERE start_date = '23-04-2017' ORDER BY start_date_time DESC limit 1)
    }

    public void addTime()
    {
        String myTime = "14:10";
        SimpleDateFormat df = new SimpleDateFormat("HH:mm");
        Date d = new Date();
        try
        {
            d = df.parse(myTime);
        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        cal.add(Calendar.MINUTE, 10);
        String newTime = df.format(cal.getTime());
    }

    public Cursor getOnlySelectedDateRecordsByEndDate(String selectedDate)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " + START_DATE + " = '" +selectedDate+"' OR " + END_DATE + " = '"+ selectedDate +"' ORDER BY " + STARTDATETIME + " ASC";
        System.out.println("getOnlySelectedDateRecords --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;

        //select * from (SELECT  * FROM logs WHERE start_date = '24-04-2017' ORDER BY start_date_time ASC) union select * from (SELECT  * FROM logs WHERE start_date = '23-04-2017' ORDER BY start_date_time DESC limit 1)
    }

    public Cursor getErrorRecordsOnlyFromSelectedDate(String selectedDate)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_ACTIVITY_TABLE + " WHERE (" + START_DATE + " = '" +selectedDate+"' OR " + END_DATE + " = '"+ selectedDate +"') AND "+ERROR_HOS +" != '' "+" ORDER BY " + STARTDATETIME + " ASC";
        System.out.println("getErrorRecordsOnlyFromSelectedDate --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;

        //select * from (SELECT  * FROM logs WHERE start_date = '24-04-2017' ORDER BY start_date_time ASC) union select * from (SELECT  * FROM logs WHERE start_date = '23-04-2017' ORDER BY start_date_time DESC limit 1)
    }

    public Cursor getOnlySelectedDateRecords(String selectedDate)
    {
        SQLiteDatabase db = this.getReadableDatabase();



        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " + START_DATE + " = '" +selectedDate+"' ORDER BY " + STARTDATETIME + " ASC";
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;

        //select * from (SELECT  * FROM logs WHERE start_date = '24-04-2017' ORDER BY start_date_time ASC) union select * from (SELECT  * FROM logs WHERE start_date = '23-04-2017' ORDER BY start_date_time DESC limit 1)
    }

    public Cursor getAllDetailsOfSelectedRecord(String startTime, String endTime, String selectedDate)
    {
        //System.out.println("Selected Dsate --> "+selectedDate);
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " + START_TIME + " =  " + startTime + " AND "
                + END_TIME + " = " + endTime + " AND " + START_DATE + " = '"+selectedDate +"' AND " + END_DATE + " = '"+selectedDate +"'";

        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor  getRecordsFromRangeOfDateForUnindentifiedRecord(String startTime, String endTime)
    {
        //System.out.println("Start Time --> "+startTime +" End Time --> "+endTime);
        SQLiteDatabase db = this.getReadableDatabase();

        //String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE "+DATETIME+ " BETWEEN '" + startTime + "' AND '" + endTime + "'";
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " +STARTDATETIME +" < '"+endTime+"' AND "+DATETIME+" > '"+startTime+"'" +" ORDER BY " + DATETIME + " ASC"; ;

        //System.out.println("Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getRecordsFromRangeOfDate(String startTime, String endTime)
    {
        //System.out.println("Start Time --> "+startTime +" End Time --> "+endTime);
        SQLiteDatabase db = this.getReadableDatabase();

        //String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE "+DATETIME+ " BETWEEN '" + startTime + "' AND '" + endTime + "'";
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " +STARTDATETIME +" < '"+endTime+"' AND "+DATETIME+" > '"+startTime+"'";

        //System.out.println("Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public String getMaxweekCount(){

        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  MAX(week_count) FROM " + TMS_TABLE_NAME ;
        String result = DatabaseUtils.stringForQuery(db, selectedDateRecordQuery+" LIMIT 1", null);
        System.out.println("Max count --> "+selectedDateRecordQuery);
        System.out.println("Max count result--> "+result);
        return result;
        //direct query call


    }

    public Cursor getLastSevenDaysOnDutyAndDrivingRecords(String endDateInDbFormat, int currentWeekCount, int dayDiff)
    {
        /*String inputPattern = "yyyy-MM-dd  HH:mm:ss";
        String outputPattern = "yyyy-MM-dd";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        Date date = null;
        String str = null;

        try
        {
            date = inputFormat.parse(endDateInDbFormat);
            str = outputFormat.format(date);
        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }*/

        String untildate = endDateInDbFormat;//can take any date in current format
        SimpleDateFormat dateFormat = new SimpleDateFormat( "yyyy-MM-dd" );
        dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Calendar calNew = Calendar.getInstance();
        try
        {
            calNew.setTime( dateFormat.parse(untildate));
        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }
        calNew.add( Calendar.DATE, - dayDiff );
        String convertedDate = dateFormat.format(calNew.getTime());
        convertedDate = convertedDate+" 00:00:00";
        System.out.println("From DB Date after diff "+convertedDate);
        System.out.println("From DB Date endDateInDbFormat "+endDateInDbFormat);
        System.out.println("currentWeekCount --> "+currentWeekCount);
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE "+WEEK_COUNT+ " = '"+currentWeekCount+"' AND "+DATETIME+" <= '"+endDateInDbFormat+ "' AND "+STARTDATETIME+" >= '"+convertedDate+"' AND "+STATUS +" IN ( 'On Duty', 'Driving' )";
        //String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE "+WEEK_COUNT+ " = '"+currentWeekCount+"' AND "+DATETIME+" <= '"+endDateInDbFormat+ "' AND "+STARTDATETIME+" >= '"+convertedDate+"'";


        //SELECT * FROM   logs   WHERE WEEK_COUNT  = '1' AND date_time <= '2017-10-03 23:59:00' AND start_date_time >= '2017-10-01 05:16:00' AND status IN ('On Duty','Driving');

        System.out.println("Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getPreviousRecord(String startTime)
    {
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " +STARTDATETIME+ " <= '"
                +  startTime  +"' ORDER BY " + DATETIME + " DESC LIMIT 1 ";
        SQLiteDatabase db = this.getReadableDatabase();
        System.out.println("Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;

    }

    public Cursor getStartDateTimePreviousRecord(String startTime)
    {
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " +STARTDATETIME+ " <= '"
                +  startTime  +"' ORDER BY " + STARTDATETIME + " DESC LIMIT 1 ";




        SQLiteDatabase db = this.getReadableDatabase();
        System.out.println("Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;

    }

    public boolean splitStartRecord(String startTime, String endTime, String startTimeTmp, String endTimeTmp, String newStatusSelected,
                                    String comments, String driverEnteredLocation)
    {
        Cursor cursor = getRecordsFromRangeOfDate(startTime, endTime);
        Gson gson = new Gson();
        //System.out.println("Start Record to be modified --> "+cursorToString(cursor));
        String idValue = "", status = "", oldStartDate = "", endDate = "", oldStartTime = "", oldEndTime = "", shifCount = "",
                week_count = "" ,dateTimeCol = "", startDateCol = "" ,oldcsvdata="";
        boolean splitStartRecordStatus;

        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                idValue = cursor.getString(cursor.getColumnIndex("_id"));
                status = cursor.getString(cursor.getColumnIndex("status"));
                oldStartDate = cursor.getString(cursor.getColumnIndex("start_date"));
                shifCount = cursor.getString(cursor.getColumnIndex("shift_count"));
                endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                week_count = cursor.getString(cursor.getColumnIndex("week_count"));
                oldStartTime = cursor.getString(cursor.getColumnIndex("start_time"));
                oldEndTime = cursor.getString(cursor.getColumnIndex("end_time"));
                oldcsvdata = cursor.getString(cursor.getColumnIndex("csv_data"));
                dateTimeCol = cursor.getString(cursor.getColumnIndex("date_time"));
                dateTimeCol = dateTimeCol.substring(0, dateTimeCol.indexOf(' '));

                startDateCol = cursor.getString(cursor.getColumnIndex("start_date_time"));
                startDateCol = startDateCol.substring(0, startDateCol.indexOf(' '));
            }
        }

        if (!"".equals(idValue) && !"".equals(status) && !"".equals(oldStartDate) && !"".equals(shifCount) && !"".equals(endDate)
                && !"".equals(week_count) && !"".equals(oldEndTime) && !"".equals(dateTimeCol) && !"".equals(startDateCol))
        {
            String endTimeForDB = endTimeTmp.replace(".",":");
            String startTimeForDB = startTimeTmp.replace(".",":");

            Type type = new TypeToken<CSVdbModel>() {}.getType();
            CSVdbModel  csVdbModel = gson.fromJson(oldcsvdata, type);
            csVdbModel.setEvent_record_status("1");
            csVdbModel.setEvent_record_origin("1");
            //csVdbModel.setComments(comments);

            String csVdbModelJson = gson.toJson(csVdbModel);
            if (updateStartTimeTmsRecord(Integer.valueOf(idValue), oldStartDate, endTimeTmp, shifCount, startDateCol +" "+endTimeForDB+":00", week_count,csVdbModelJson))
            {
                System.out.println("From DB --> Old Record Updated for Unchanged start time");
            }
            String newStringcsv = getCSVdbModelForInsert(newStatusSelected,comments,"CreateNewRecord", driverEnteredLocation);
            if (insertNewTmsRecord333(newStatusSelected, oldStartDate, startTimeTmp, endDate, endTimeTmp, shifCount, week_count,"","", dateTimeCol+" "+endTimeForDB+":00", startDateCol +" "+startTimeForDB+":00",getTotal_engine_hrs, getOdoMeterReading, state, city,newStringcsv))
            {
                System.out.println("From DB --> New Split Record Created for Unchanged start time");
            }

            splitStartRecordStatus = true;
        }
        else
        {
            splitStartRecordStatus = false;
        }
        return  splitStartRecordStatus;
    }

    public void updateCityState(int id, String city, String state)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(STATE, state);
        contentValues.put(CITY, city);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );

    }

    public boolean splitEndRecord(String startTime, String endTime, String startTimeTmp, String endTimeTmp, String newStatusSelected, String comments, String driverEnteredLocation)
    {
        Cursor cursor = getStartDateTimePreviousRecord(startTime);
        //System.out.println("Start Record to be modified --> "+cursorToString(cursor));
        Gson gson = new Gson();
        String idValue = "", status = "", oldStartDate = "", endDate = "", oldStartTime = "", oldEndTime = "", shifCount = "",
                week_count = "",dateTimeCol = "", startDateCol = "" ,oldcsvdata="";
        boolean splitEndRecordStatus;
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                idValue = cursor.getString(cursor.getColumnIndex("_id"));
                status = cursor.getString(cursor.getColumnIndex("status"));
                oldStartDate = cursor.getString(cursor.getColumnIndex("start_date"));
                shifCount = cursor.getString(cursor.getColumnIndex("shift_count"));
                week_count = cursor.getString(cursor.getColumnIndex("week_count"));
                endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                oldStartTime = cursor.getString(cursor.getColumnIndex("start_time"));
                oldEndTime = cursor.getString(cursor.getColumnIndex("end_time"));

                oldcsvdata = cursor.getString(cursor.getColumnIndex("csv_data"));

                dateTimeCol = cursor.getString(cursor.getColumnIndex("date_time"));
                dateTimeCol = dateTimeCol.substring(0, dateTimeCol.indexOf(' '));

                startDateCol = cursor.getString(cursor.getColumnIndex("start_date_time"));
                startDateCol = startDateCol.substring(0, startDateCol.indexOf(' '));
            }
        }

        if (!"".equals(idValue) && !"".equals(status) && !"".equals(oldStartDate) && !"".equals(shifCount) && !"".equals(endDate)
                && !"".equals(week_count) && !"".equals(oldEndTime) && !"".equals(dateTimeCol) && !"".equals(startDateCol))
        {
            String startTimeForDB = startTimeTmp.replace(".",":");


            Type type = new TypeToken<CSVdbModel>() {}.getType();
            CSVdbModel  cv = gson.fromJson(oldcsvdata, type);
            cv.setEvent_record_status("1");
            cv.setEvent_record_origin("1");
            //cv.setComments(comments);
            String csVdbModelJson = gson.toJson(cv);
            if (updateTmsRecord(Integer.valueOf(idValue), oldStartDate, startTimeTmp, shifCount, week_count, startDateCol +" "+startTimeForDB+":00",csVdbModelJson))
            {
                System.out.println("From DB --> Old Record Updated for Unchanged end time");
            }


            String endTimeForDB = endTimeTmp.replace(".",":");
            String newStringcsv=  getCSVdbModelForInsert(newStatusSelected, comments,"CreateNewRecord",driverEnteredLocation);
            if (insertNewTmsRecord333(newStatusSelected, oldStartDate, startTimeTmp, endDate, endTimeTmp, shifCount,
                    week_count, "","", dateTimeCol+" "+endTimeForDB+":00", startDateCol +" "+startTimeForDB+":00",
                    getTotal_engine_hrs, odometerFinalReading, state, city,newStringcsv))
            {
                System.out.println("From DB --> New Split Record Created for Unchanged end time");
            }
            splitEndRecordStatus = true;
        }
        else
        {
            splitEndRecordStatus = false;
        }

        return  splitEndRecordStatus;
    }

    public boolean splitMiddleRecord(String startTime, String endTime, String startTimeTmp, String endTimeTmp,
                                     String newStatusSelected, String comments, String driverEnteredLocation)
    {
        Gson gson=new Gson();
        Cursor cursor = getStartDateTimePreviousRecord(startTime);
        //System.out.println("Current Recor to be modified --> "+cursorToString(cursor));
        String idValue = "", status = "", oldStartDate = "", endDate = "", oldStartTime = "", oldEndTime = "", shifCount = "",
                week_count = "", dateTimeCol = "", startDateCol = "" ,oldcsvdata="";
        boolean splitMiddleRecordStatus;
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                idValue = cursor.getString(cursor.getColumnIndex("_id"));
                status = cursor.getString(cursor.getColumnIndex("status"));
                oldStartDate = cursor.getString(cursor.getColumnIndex("start_date"));
                shifCount = cursor.getString(cursor.getColumnIndex("shift_count"));
                endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                week_count = cursor.getString(cursor.getColumnIndex("week_count"));
                oldStartTime = cursor.getString(cursor.getColumnIndex("start_time"));
                oldEndTime = cursor.getString(cursor.getColumnIndex("end_time"));
                oldcsvdata = cursor.getString(cursor.getColumnIndex("csv_data"));
                dateTimeCol = cursor.getString(cursor.getColumnIndex("date_time"));
                dateTimeCol = dateTimeCol.substring(0, dateTimeCol.indexOf(' '));

                startDateCol = cursor.getString(cursor.getColumnIndex("start_date_time"));
                startDateCol = startDateCol.substring(0, startDateCol.indexOf(' '));
            }
        }

        if (!"".equals(idValue) && !"".equals(status) && !"".equals(oldStartDate) && !"".equals(shifCount) && !"".equals(endDate)
                && !"".equals(week_count) && !"".equals(oldEndTime) && !"".equals(dateTimeCol) && !"".equals(startDateCol))
        {
            String startTimeForUpdate = startTimeTmp.replace(".",":");

            Type type = new TypeToken<CSVdbModel>() {}.getType();
            CSVdbModel  csVdbModel = gson.fromJson(oldcsvdata, type);
            csVdbModel.setEvent_record_status("1");
            csVdbModel.setEvent_record_origin("1");
            String originalComment = csVdbModel.getComments();
            //csVdbModel.setComments(comments);

            String csVdbModelJson = gson.toJson(csVdbModel);
            if (updateTmsRecord(Integer.valueOf(idValue), endDate, startTimeTmp, shifCount, week_count, dateTimeCol+" "+startTimeForUpdate+":00",csVdbModelJson))
            {
                System.out.println("From DB --> Old Record Updated");
            }

            String endTimeForDB = endTimeTmp.replace(".",":");
            String startTimeForDB = startTimeTmp.replace(".",":");
            String newStringcsv=  getCSVdbModelForInsert(newStatusSelected, comments,"CreateNewRecord", driverEnteredLocation);
            if (insertNewTmsRecord333(newStatusSelected, oldStartDate, startTimeTmp, endDate, endTimeTmp,
                    shifCount, week_count, "","", dateTimeCol+" "+endTimeForDB+":00", startDateCol +" "+startTimeForDB+":00",
                    getTotal_engine_hrs, odometerFinalReading, state, city,newStringcsv))
            {
                System.out.println("From DB --> New Split Record Created");
            }

            String oldEndTimeDB = oldEndTime.replace(".",":");
            String endTimeDB = endTimeTmp.replace(".",":");
            String newStringcsv2=  getCSVdbModelForInsert(status, originalComment,"NewRecord","");
            if (insertNewTmsRecord333(status, oldStartDate, endTimeTmp, endDate, oldEndTime, shifCount, week_count, "","",
                    dateTimeCol+" "+oldEndTimeDB+":00", dateTimeCol+" "+endTimeDB+":00",getTotal_engine_hrs,
                    odometerFinalReading, state, city,newStringcsv2))
            {
                System.out.println("From DB --> New 2nd Split Record Created");
            }
            splitMiddleRecordStatus = true;
        }
        else
        {
            splitMiddleRecordStatus = false;
        }
        return splitMiddleRecordStatus;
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


    public Cursor getOnlySelectedDateRecordsCopy(String selectedDate)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME_COPY + " WHERE " + END_DATE + "=?" ;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{selectedDate});
        return res;
    }

    public Cursor getOnlyUniqueDateRecords()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " GROUP BY " + END_DATE + " ORDER BY " + DATETIME +" ASC";
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getOnlyUniqueDateRecordsCopy()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME_COPY + " GROUP BY " + END_DATE;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getOnlySelectedShiftRecords(String shiftNumber)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        //String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " + SHIFT_COUNT + " = " ;
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " + SHIFT_COUNT + " = '" +shiftNumber+ "' ORDER BY " + DATETIME +" ASC, " +TMS_TABLE_COLUMN_ID +" ASC ";
        //Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{shiftNumber});
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getOnlySelectedWeekRecords(String shiftNumber)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " + WEEK_COUNT + " = '" +shiftNumber+ "' ORDER BY " + DATETIME +" ASC, " +TMS_TABLE_COLUMN_ID +" ASC ";
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getOnlySelectedShiftRecordsCopy(String shiftNumber)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  * FROM " + TMS_TABLE_NAME_COPY + " WHERE " + SHIFT_COUNT + "=?" ;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{shiftNumber});
        return res;
    }

    public int getProfilesCount()
    {
        String countQuery = "SELECT  * FROM " + TMS_TABLE_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }

    public int getProfilesCountCopy()
    {
        String countQuery = "SELECT  * FROM " + TMS_TABLE_NAME_COPY;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }

    public String getTableAsString(SQLiteDatabase db, String tableName)
    {
        String tableString = String.format("Table %s:\n", tableName);
        Cursor allRows  = db.rawQuery("SELECT * FROM " + tableName, null);
        if (allRows.moveToFirst() )
        {
            String[] columnNames = allRows.getColumnNames();
            do
            {
                for (String name: columnNames)
                {
                    tableString += String.format("%s: %s\n", name, allRows.getString(allRows.getColumnIndex(name)));
                }
                tableString += "\n";

            } while (allRows.moveToNext());
        }

        return tableString;
    }

    public int getRecordsCount(String selectedDate)
    {
        String countQuery = "SELECT  * FROM " + TMS_TABLE_NAME + " WHERE " + END_DATE + "LIKE" + "=?" + selectedDate;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }

    public Cursor getOnlyUniqueDates()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT  DISTINCT " + END_DATE + " FROM " + TMS_TABLE_NAME;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public boolean updateEndTime(Integer id,  String shift_count)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(SHIFT_COUNT, shift_count);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public Cursor getAllTmsRecords()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "SELECT * FROM " + TMS_TABLE_NAME, null );
        return res;
    }

    //Status Table
    public boolean insertNewTmsStatusRecord(String status, String currentOdoMeterReading)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(SHIFTCOMPLETED, status);
        contentValues.put(CURRENT_ODOMETER_READING, currentOdoMeterReading);
        db.insert(TMS_STATUS_TABLE_NAME, null, contentValues);

        return true;
    }

    public boolean updateStatusTable(Integer id,  String status)
    {
        System.out.println("Called from DB for Update "+ status);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(SHIFTCOMPLETED, status);
        db.update(TMS_STATUS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateSignatureStatusInStatusTable( String status, String dateInDBFormat,String CSVDATA)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(SIGNATURE, status);
        contentValues.put(CSV_FORM_AND_MANNER_DATA, CSVDATA);

        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = '" +dateInDBFormat+"'", null);
        return true;
    }

    public Cursor getStatusFromDB()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT " + SHIFTCOMPLETED + " FROM " + TMS_STATUS_TABLE_NAME;
        System.out.println("Driving Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public boolean updateOdometerReading(Integer id,  String odometerReading)
    {
        System.out.println("Called from DB for Update "+ odometerReading);
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(CURRENT_ODOMETER_READING, odometerReading);
        db.update(TMS_STATUS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public Cursor getOdometerValuaFromDB()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT " + CURRENT_ODOMETER_READING + " FROM " + TMS_STATUS_TABLE_NAME;
        System.out.println("Driving Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }


    public int getStatusTableCount()
    {
        String countQuery = "SELECT  * FROM " + TMS_STATUS_TABLE_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }

    public void cleanErrorAndExemptionsColumn()
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ERROR_HOS, "");
        //values.put(EXEMPTIONS, "");
        db.update(TMS_TABLE_NAME, values, null, null);
    }

    public void cleanErrorAndExemptionsColumnInActivityTable()
    {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("delete from "+ TMS_ACTIVITY_TABLE);
    }

    public void cleanErrorAndExemptionsColumnInEditActivityTable()
    {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("delete from "+ TMS_EDIT_ACTIVITY_TABLE);
    }

    public int getStatusTableCountCopy()
    {
        String countQuery = "SELECT  * FROM " + TMS_STATUS_TABLE_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int cnt = cursor.getCount();
        cursor.close();
        return cnt;
    }

    public int numberOfRows()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, TMS_TABLE_NAME);
        return numRows;
    }

    public boolean updateTmsStatusRecord(Integer id,  String end_time)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_TIME, end_time);
        db.update(TMS_STATUS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateTmsWeeklyStartStatusRecord(Integer id,  String weekly_shift_starts)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(WEEKLY_SHIFT_STARTS, weekly_shift_starts);
        db.update(TMS_STATUS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public boolean updateTmsDailyStartStatusRecord(Integer id,  String daily_shift_starts)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DAILY_SHIFT_STARTS, daily_shift_starts);
        db.update(TMS_STATUS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public void FindAndDeleteWrongRecord()
    {
        // find record whose start date =30-11-2017 and end_date=29-11-2017
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery =  "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + START_DATE +" = '30-11-2017' AND "+  END_DATE + " = '29-11-2017' AND "+END_TIME +" = '23.59'";
        Cursor rest =  db.rawQuery(selectedDateRecordQuery, null);
        int selectedId = 0, idTobeDeleted = 0, currentShiftCount = 0;
        if (rest != null)
        {
            while (rest.moveToNext())
            {
                selectedId =  Integer.valueOf(rest.getString(rest.getColumnIndex("_id")));
                currentShiftCount =  Integer.valueOf(rest.getString(rest.getColumnIndex("shift_count")));
                idTobeDeleted = selectedId+1;
            }
            rest.close();
        }
        if (selectedId != 0 && currentShiftCount != 0)
        {
            String delCurruptedRecord = "DELETE FROM "+TMS_TABLE_NAME+" WHERE "+TMS_TABLE_COLUMN_ID+" = "+idTobeDeleted;
            db.execSQL(delCurruptedRecord);

            updateCorrectedValues(selectedId);
            //clearErrorRecordIfPresent(currentShiftCount);
        }


    }

    public void updateCorrectedValues(Integer id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(END_DATE, "30-11-2017");
        contentValues.put(DATETIME, "2017-11-30 23:59:00");

        //String updateQuery = "UPDATE "+TMS_TABLE_NAME+ " SET " +END_DATE+ " = '30-11-2017', "+ DATETIME +" = '2017-11-30 23:59:00' WHERE "+START_DATE+" = "+"30-11-2017" +" AND "+END_DATE +" = 29-11-2017 "+"AND "+END_TIME+" = 23.59";
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );

    }

    public void clearErrorRecordIfPresent(Integer id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ERROR_HOS, "");
        db.update(TMS_TABLE_NAME, values, SHIFT_COUNT + " = ? ", new String[] { Integer.toString(id) } );
        db.execSQL("delete from "+ TMS_ACTIVITY_TABLE +" WHERE "+SHIFT_COUNT+ " = "+id);
    }

    public Integer deleteTmsRecord(Integer id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TMS_TABLE_NAME, TMS_TABLE_COLUMN_ID + " = ? ",new String[] { Integer.toString(id) });
    }

    public Cursor getTmsStatusRecord(int id)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery("SELECT * FROM " + TMS_STATUS_TABLE_NAME + " WHERE " + TMS_TABLE_COLUMN_ID + "=?", new String[]{Integer.toString(id)});
        return res;
    }

    public void updateTripIdInFormAndManner(String date, String tripId)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TRIP_ID, tripId);
        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[]{date});
    }

    public void updateRemarkInFormAndManner(String date, String remark)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(REMARKS, remark);
        db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[]{date});
    }

    public String getTripIdInitialsForTheSelectedDate(String date)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT "+TRIP_ID+" FROM "+TMS_FORM_AND_MANNER_TABLE +" WHERE "+ START_DATE + " = '"+date+"'";
        return DatabaseUtils.stringForQuery(db, query, null);
        //direct query to get the result
    }

    public void UpdateMultipleTrailerInFormandManner(String trailer2)
    {
        String cDate=GetCurrentDateForDB();
        SQLiteDatabase db = this.getWritableDatabase();
        String oldtrailer=null;

        String oldtrailerQuery = "SELECT "+TRAILER_NO+" FROM " + TMS_FORM_AND_MANNER_TABLE + " WHERE " + START_DATE + " = '"+cDate+"'";

        Cursor cursor = db.rawQuery(oldtrailerQuery, null);
        if(cursor!=null)
        {
            if (cursor.moveToFirst())
            {
                do
                {
                    oldtrailer = cursor.getString(cursor.getColumnIndex("trailer_no"));

                } while (cursor.moveToNext());
            }
        }
        if(oldtrailer!=null)
        {
            String addedTrailer=oldtrailer +" "+trailer2;
            ContentValues contentValues = new ContentValues();
            contentValues.put(TRAILER_NO, addedTrailer);
            db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[] { cDate } );
        }


    }

    public void UpdateMultipleTrailerInFormandManner2(String trailer2, String trailer2Id)
    {
        String cDate=GetCurrentDateForDB();
        SQLiteDatabase db = this.getWritableDatabase();
        String oldtrailer=null;

        String oldtrailerQuery = "SELECT "+TRAILER_NO+" FROM " + TMS_FORM_AND_MANNER_TABLE + " WHERE " + START_DATE + " = '"+cDate+"'";

        Cursor cursor = db.rawQuery(oldtrailerQuery, null);
        if(cursor!=null)
        {
            if (cursor.moveToFirst())
            {
                do
                {
                    oldtrailer = cursor.getString(cursor.getColumnIndex("trailer_no"));

                } while (cursor.moveToNext());
            }
        }


        if(oldtrailer!=null)
        {
            //direct query
            String oldTrailerId = DatabaseUtils.stringForQuery(db, "SELECT "+TRAILER_ID+ " FROM " +TMS_FORM_AND_MANNER_TABLE+" WHERE "+START_DATE+ " = '"+cDate+"'", null);
            String addedTrailer=oldtrailer +" "+trailer2;
            String addedTrailerId = oldTrailerId +" "+ trailer2Id;
            ContentValues contentValues = new ContentValues();
            contentValues.put(TRAILER_NO, addedTrailer);
            contentValues.put(TRAILER_ID, addedTrailerId);
            db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, START_DATE + " = ? ", new String[] { cDate } );
        }


    }

    public Cursor getPreviousRecordHos (String date_time)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        //String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + TMS_TABLE_COLUMN_ID + " < "+ id + " ORDER BY " + TMS_TABLE_COLUMN_ID +" DESC LIMIT 1 ";
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + DATETIME + " < '"+date_time+"' ORDER BY " + DATETIME +" DESC, " +TMS_TABLE_COLUMN_ID +" DESC LIMIT 1";
                                        //SELECT * FROM logs WHERE date_time < "2017-08-20 00:25:00" ORDER BY date_time DESC, _id DESC LIMIT 1

        //String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME+ " ORDER BY " + DATETIME +" DESC, " +TMS_TABLE_COLUMN_ID +" DESC LIMIT 1";
        System.out.println("Consecutive Driving Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getNextRecordStatusForEdit (String date_time)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + DATETIME + " > '"+date_time+"' ORDER BY " + DATETIME +" ASC, " +TMS_TABLE_COLUMN_ID +" ASC LIMIT 1";

        System.out.println("Consecutive Driving Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getAllPreviousRecordsForCurrentShift (String date_time, int currentShiftNumber)
    {
        /*SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME
                + " WHERE " + SHIFT_COUNT + " = " +currentShiftNumber+ " And "+ TMS_TABLE_COLUMN_ID +" <= "+id;
        System.out.println("New Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;*/

        SQLiteDatabase db = this.getReadableDatabase();
                                        //SELECT * FROM logs WHERE shift_count = 4 And date_time < '2017-09-05 09:10:00' order by date_time asc, _id asc
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + SHIFT_COUNT + " = " +currentShiftNumber+ " And " + DATETIME + " < '"+date_time+"' ORDER BY " + DATETIME +" ASC, " +TMS_TABLE_COLUMN_ID+" ASC";
        System.out.println("Consecutive Driving Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }

    public Cursor getAllPreviousRecordsForCurrentShiftNew (String current_status, int currentShiftNumber)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        //select * from logs where start_date_time <= (select start_date_time from logs where shift_count = '2' and status != 'Off Duty' order by start_date_time desc limit 1) order by start_date_time, _id
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME + " WHERE " +STARTDATETIME+ " <= (SELECT "+STARTDATETIME+" FROM "+TMS_TABLE_NAME+" WHERE "+SHIFT_COUNT+" = '"+currentShiftNumber+"' AND "+STATUS+" != '"+current_status+"' ORDER BY "+STARTDATETIME+" desc limit 1) ORDER BY "+STARTDATETIME+", "+TMS_TABLE_COLUMN_ID;
        System.out.println("Consecutive Driving Query --> "+selectedDateRecordQuery);
        Cursor res =  db.rawQuery(selectedDateRecordQuery, null);
        return res;
    }


    public void updateUSDOTinFormandmanner(String usdotnum){
        // check first in usdot column number is available or not
        //if same found no update
        //if differnet update all;
        SQLiteDatabase db = this.getWritableDatabase();
        String selectedDateRecordQuery = "SELECT us_dot FROM " + TMS_FORM_AND_MANNER_TABLE  ;
        Cursor res1 =  db.rawQuery(selectedDateRecordQuery, null);
        //check usdot val is differnet or not ?
        boolean isCorrectVal= false;

        String dotval="";
        if (res1 != null)
        {
            while (res1.moveToNext())
            {
                dotval = res1.getString(res1.getColumnIndex("us_dot"));
                if(dotval.equalsIgnoreCase(usdotnum))
                {
                    isCorrectVal=false;
                    break;
                    //break here no update require
                }else {
                    isCorrectVal=true;
                    break;
                    // break loop here and update all coulmn values with correct val
                }

            }
        }

        if(isCorrectVal==true)
        {
            //update form_and_manner_table set us_dot = 100
            ContentValues contentValues = new ContentValues();
            contentValues.put(USDOT, usdotnum);
            db.update(TMS_FORM_AND_MANNER_TABLE, contentValues, null ,null);


        }
        db.close();
    }
//////////////////////////////////////////
    //aLL OPERATIONS for Upload bulk records

    // Adding new contact
    public void addUploadModel(RecordTableModel uploadRecordModel) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_LOGS_OBJ_MODELS, uploadRecordModel.getRecord_obj()); //  obj
        values.put(KEY_LOGS_TIME, uploadRecordModel.getTime()); //  time
        db.insert(TABLE_UPLOAD_LOGS, null, values);

    }

//    public void UpdateUploadLogsStatusForSameTime(String currentStatus ,String trip_status_value){
//
//        String selectedDateRecordQuery = "SELECT * FROM " + TABLE_UPLOAD_LOGS+ " ORDER BY " + KEY_LOGS_TIME +" DESC, " +KEY_LOGS_OBJ_ID +" DESC LIMIT 1";
//        SQLiteDatabase db = this.getWritableDatabase();
//        Cursor mycursor = db.rawQuery(selectedDateRecordQuery, null);
//        RecordTableModel myrecord=null;
//        if(mycursor!=null) {
//            while (mycursor.moveToNext()) {
//                    myrecord = new RecordTableModel();
//                    myrecord.setRecord_id(Integer.parseInt(mycursor.getString(0)));
//                    myrecord.setRecord_obj(mycursor.getString(1));
//                    myrecord.setTime(mycursor.getString(2));
//            }
//
//        }
//        mycursor.close();
//
//        Gson gson = new Gson();
//        Type type = new TypeToken<Record>() {}.getType();
//        if(myrecord!=null) {
//            Record upm2 = gson.fromJson(myrecord.getRecord_obj(), type);
//            upm2.setDriverStatus("" + currentStatus);
//            upm2.setTripStatus("" + trip_status_value);
//            String recoredJson = gson.toJson(upm2);
//            myrecord.setRecord_obj(recoredJson);
//            myrecord.setTime(offlineDateTime);
//            //change status and update status
//            ContentValues values = new ContentValues();
//            values.put(KEY_LOGS_OBJ_MODELS, myrecord.getRecord_obj()); //  obj
//            values.put(KEY_LOGS_TIME, myrecord.getTime()); //  time
//          //  db.update(TABLE_UPLOAD_LOGS, values, null, null);
//            db.update(TABLE_UPLOAD_LOGS, values, KEY_LOGS_OBJ_ID + " = ? ", new String[] { Integer.toString(myrecord.getRecord_id()) } );
//        }
//
//    }

//public RecordTableModel getLatestRecordFromUploadLogsTable(){
//
//    // Select All Query
//  //  String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME+ " ORDER BY " + DATETIME +" DESC, " +TMS_TABLE_COLUMN_ID +" DESC LIMIT 1";
//    //String selectedDateRecordQuery = "SELECT * FROM " + TABLE_UPLOAD_LOGS+ "   BY " + KEY_LOGS_OBJ_ID +" DESC, " +TMS_TABLE_COLUMN_ID +" DESC LIMIT 1";
//
//    String selectQuery = "SELECT * FROM " + TABLE_UPLOAD_LOGS + " WHERE id = ( SELECT MAX(id) FROM " + TABLE_UPLOAD_LOGS + ") ORDER BY id ASC ";
//
//    SQLiteDatabase db = this.getWritableDatabase();
//
//    Cursor cursor = db.rawQuery(selectQuery, null);
//    RecordTableModel myrecord=null;
//    if(cursor!=null) {
//        if (cursor.moveToFirst()) {
//            do {
//                myrecord = new RecordTableModel();
//                myrecord.setRecord_id(Integer.parseInt(cursor.getString(0)));
//                myrecord.setRecord_obj(cursor.getString(1));
//                myrecord.setTime(cursor.getString(2));
//            } while (cursor.moveToNext());
//        }
//
//    }
//    return  myrecord;
//    }

//
//    public List<RecordTableModel> getRemainingRecordsexcludingLatest() {
//        //SELECT * FROM `tms_activity_table` WHERE _id <(SELECT MAX(_id) From `tms_activity_table`) ORDER BY `_rowid_` ASC ;
//        List<RecordTableModel> modelObjList = new ArrayList<RecordTableModel>();
//
//        // Select All Query
//      //  String selectQuery = "SELECT * FROM " + TABLE_UPLOAD_LOGS + " WHERE id = ( SELECT MAX(id) FROM " + TABLE_UPLOAD_LOGS + ") ORDER BY id ASC ";
//
//        SQLiteDatabase db = this.getWritableDatabase();
//
//       // Cursor cursor = db.rawQuery(selectQuery, null);
//        //check current time+1 and record time if it is same ; then get remainng record else get all records to upload
//        RecordTableModel myrecord = getLatestRecordFromUploadLogsTable();
//
//            if(myrecord!=null) {
//
//              String addedtime = addtwoMinute(myrecord.getTime(),2);
//                try{
//                SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
//                df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//                Date recordDate = df.parse(addedtime);
//
//                SimpleDateFormat df2 = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
//                df2.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//                Date currentDate= df2.parse(offlineDateTime);
//
//
//
//                if (recordDate.getTime() < currentDate.getTime())
//                {
//                    //upload all records//
//                    // Select All Query
//                    String selectQuery2 = "SELECT  * FROM " + TABLE_UPLOAD_LOGS;
//                    Cursor cursor2 = db.rawQuery(selectQuery2, null);
//
//                    // looping through all rows and adding to list
//                    if (cursor2.moveToFirst()) {
//                        do {
//                            RecordTableModel myrecord2 = new RecordTableModel();
//                            myrecord2.setRecord_id(Integer.parseInt(cursor2.getString(0)));
//                            myrecord2.setRecord_obj(cursor2.getString(1));
//                            myrecord2.setTime(cursor2.getString(2));
//                            modelObjList.add(myrecord2);
//                        } while (cursor2.moveToNext());
//                    }
//                    // return contact list
//                }
//                else
//                {
//
//                    //get remaining records to upload //
//                    // Select All Query
//                    String selectQuery1 = "SELECT  * FROM " + TABLE_UPLOAD_LOGS + " WHERE id < (SELECT MAX(id) FROM " + TABLE_UPLOAD_LOGS + ") ORDER BY id ASC";
//                    Cursor cursor1 = db.rawQuery(selectQuery1, null);
//                    // looping through all rows and adding to list
//                    if (cursor1.moveToFirst()) {
//                        do {
//                            RecordTableModel myrecord1 = new RecordTableModel();
//                            myrecord1.setRecord_id(Integer.parseInt(cursor1.getString(0)));
//                            myrecord1.setRecord_obj(cursor1.getString(1));
//                            myrecord1.setTime(cursor1.getString(2));
//                            modelObjList.add(myrecord1);
//                        } while (cursor1.moveToNext());
//                    }
//                }
//                }   catch (ParseException e) {
//                    System.out.println(" Parsing Exception");
//                }
//
//                catch (Exception e) {
//                    System.out.println(" Parsing Exception");
//                }
//
//            }
//        db.close();
//        System.out.println("bh upload record size=="+modelObjList.size());
//        System.out.println("bh upload record list=="+modelObjList.toString());
//    return modelObjList;
//
//    }
//
//    public static String addtwoMinute(String myTime, int number) {
//        try {
//            SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
//            df.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//            Date d = df.parse(myTime);
//            Calendar cal = Calendar.getInstance();
//            cal.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
//            cal.setTime(d);
//            cal.add(Calendar.MINUTE, number);
//            String newTime = df.format(cal.getTime());
//            System.out.println("Added Time --> " + newTime);
//            return newTime;
//        } catch (ParseException e) {
//            System.out.println(" Parsing Exception");
//        }
//        return null;
//    }


    // Getting All Contacts
    public List<RecordTableModel> getAllrecordsToUpload() {
        List<RecordTableModel> modelObjList = new ArrayList<RecordTableModel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_UPLOAD_LOGS + " limit 10";

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                RecordTableModel myrecord = new RecordTableModel();
                myrecord.setRecord_id(Integer.parseInt(cursor.getString(0)));
                myrecord.setRecord_obj(cursor.getString(1));
                myrecord.setTime(cursor.getString(2));
                modelObjList.add(myrecord);
            } while (cursor.moveToNext());
        }
        // return contact list
        db.close();
        System.out.println("bh upload record size=="+modelObjList.size());
        System.out.println("bh upload record list=="+modelObjList.toString());
        return modelObjList;
    }



//    // Deleting single contact
//    public void deletePrinter(UploadRecordModel contact) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        db.delete(TABLE_UPLOAD_LOGS, KEY_LOGS_OBJ_ID + " = ?",
//                new String[] { String.valueOf(contact.get_id()) });
//        db.close();
//    }

    public void deleteBulkRecord(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_UPLOAD_LOGS, KEY_LOGS_OBJ_ID + " = ?",
                new String[] { String.valueOf(id) });
        db.close();
    }


    public void deleteOldRecords(String cFirst,String cSec,String cThird)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        String delOldRecords = "DELETE FROM "+TMS_TABLE_NAME+" WHERE "+WEEK_COUNT+" NOT IN ('"+cFirst+"','"+cSec+"','"+cThird+"')";
        Log.e("del","delete query=="+delOldRecords);
        db.execSQL(delOldRecords);
       // db.delete(TMS_TABLE_NAME, WEEK_COUNT + " <= ?", new String[] { String.valueOf(WeeklyCount) });
        db.close();
    }

    public Cursor getTheFirstRecordOfTheCurrentWeeklyShift(int current_weekly_shift_count)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME+ " WHERE "+ WEEK_COUNT +" = "+current_weekly_shift_count+" ORDER BY " + DATETIME +" ASC, " +TMS_TABLE_COLUMN_ID +" ASC LIMIT 1";
        //SELECT * FROM logs WHERE shift_count = 5 ORDER BY date_time ASC, _id DESC LIMIT 1
        System.out.println("getTheFirstRecordOfTheCurrentWeeklyShift Query --> "+selectedDateRecordQuery);
        Cursor rest =  db.rawQuery(selectedDateRecordQuery, null);
        return rest;

    }

    public Cursor getTheFirstDrivingRecordOfTheCurrentShift(int current_shift_count)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        //SELECT * FROM logs WHERE shift_count = 3 and status = 'Driving' ORDER BY date_time ASC, _id ASC Limit 1
        String selectedDateRecordQuery = "SELECT * FROM " + TMS_TABLE_NAME+ " WHERE "+ SHIFT_COUNT +" = "+current_shift_count+" AND "+STATUS +" = 'Driving'"+" ORDER BY " + DATETIME +" ASC, " +TMS_TABLE_COLUMN_ID +" ASC LIMIT 1";
        //System.out.println("getTheFirstDrivingRecordOfTheCurrentShift Query --> "+selectedDateRecordQuery);
        Cursor rest =  db.rawQuery(selectedDateRecordQuery, null);
        return rest;

    }

    public String getSignedValueForTodaysDate()
    {
        String signatureVal="";
        String cDate=GetCurrentDateForDB();
        String signatureValQuery = "SELECT "+SIGNATURE+" FROM " + TMS_FORM_AND_MANNER_TABLE + " WHERE " + START_DATE + " = '"+cDate+"'";
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(signatureValQuery, null);
        if(cursor!=null)
        {
            if (cursor.moveToFirst())
            {
                do
                {
                    signatureVal = cursor.getString(cursor.getColumnIndex("signature"));

                } while (cursor.moveToNext());
            }
        }

        return signatureVal;
    }

    public String GetCurrentDateForDB()
    {
        /*Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        return dateFormat.format(calendar.getTime());*/
        offlineDateTime = GetCurrentTimeStringFormatForDBDriverStatusActivity();

        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "yyyy-MM-dd";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try
        {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e)
        {
            e.printStackTrace();
        }
        return strNew;
    }
//////////////////////////////////////////////////
    //ALL OPERATIONS for login logout
public void addLoginLogoutActivityRecord(CSVLoginLogoutDBmodel csvLoginLogoutDBmodel)
{
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = new ContentValues();
    long yourmilliseconds = System.currentTimeMillis();
    DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
    Date resultdate = new Date(yourmilliseconds);
    String recordtime = dateFormat.format(resultdate);
    Gson gson = new Gson();
    String csvData=gson.toJson(csvLoginLogoutDBmodel);
    values.put(KEY_LOGIN_OBJ_MODELS, csvData); //  obj
    values.put(KEY_LOGIN_RECORD_TIME, recordtime); //  time
    db.insert(TABLE_LOGIN_LOGOUT_ACTIVITY_LOGS, null, values);
}

public  List<CSVLoginLogoutDBmodel> getLoginRecordsByDatewise(String date){
    SQLiteDatabase db = this.getReadableDatabase();
    List<CSVLoginLogoutDBmodel> modelObjList = new ArrayList<CSVLoginLogoutDBmodel>();
    Gson gson = new Gson();
    String selectedDateRecordQuery = "SELECT  * FROM " + TABLE_LOGIN_LOGOUT_ACTIVITY_LOGS + " WHERE " + KEY_LOGIN_RECORD_TIME + "=?" ;
    Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{date});

    // UnidentifiedDbModel myrecord =null ;
    // looping through all rows and adding to list
    if (res.moveToFirst()) {
        do {

            CSVLoginLogoutDBmodel myrecord ;
            int seq=Integer.parseInt(res.getString(0));
            String dat=res.getString(1);
            String time=res.getString(2);
            Type type = new TypeToken<CSVLoginLogoutDBmodel>() {}.getType();
            myrecord=gson.fromJson(dat,type);
            myrecord.setSequenceNO(""+String.format("%04d",seq));
            modelObjList.add(myrecord);
        } while (res.moveToNext());
    }
    // return contact list
    db.close();
    System.out.println("bh login list size=="+modelObjList.size());
    System.out.println("bh login list=="+modelObjList.toString());
    return modelObjList;


}



    public  void updateUnidentifiedRecord(UnidentifiedDataModel unidentifiedDataModel ,UnidentifiedDbModel lastrecord){


        Gson gson = new Gson();
        String recoredJson = gson.toJson(unidentifiedDataModel);

        UnidentifiedDbModel unidentifiedDbModel = new UnidentifiedDbModel();
        unidentifiedDbModel.setU_record_obj(recoredJson);
        unidentifiedDbModel.setU_time(lastrecord.getU_time());
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_ULOGS_OBJ_MODELS, unidentifiedDbModel.getU_record_obj()); //  obj
        values.put(KEY_ULOGS_TIME, unidentifiedDbModel.getU_time()); //  time
        db.update(TABLE_UN_IDENTIFIED_LOGS , values ,KEY_ULOGS_OBJ_ID + " = ? " , new String[] { Integer.toString(lastrecord.getU_record_id()) } );

    }


    //getRemaining all unidentified records before current date;
    public List<UnidentifiedDbModel>  getUnidentifiedRecordByDateForCSV(String currentdate){

        List<UnidentifiedDbModel> modelObjList = new ArrayList<UnidentifiedDbModel>();
//    long yourmilliseconds = System.currentTimeMillis();

        String inputPattern = "yyyy-MM-dd";
        String outputPattern = "yyyy/MM/dd";

        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);

        inputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        outputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));

        Date dateConverted = null;
        String recordtime = null;

        try {
            dateConverted = inputFormat.parse(currentdate);
            recordtime = outputFormat.format(dateConverted);
        } catch (ParseException e) {
            e.printStackTrace();
        }


        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_UN_IDENTIFIED_LOGS +" where "+KEY_ULOGS_TIME+" like'%"+recordtime+"%'";

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(selectQuery, null);
        // UnidentifiedDbModel myrecord =null ;
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                UnidentifiedDbModel myrecord = new UnidentifiedDbModel();
                myrecord.setU_record_id(Integer.parseInt(cursor.getString(0)));
                myrecord.setU_record_obj(cursor.getString(1));
                myrecord.setU_time(cursor.getString(2));
                modelObjList.add(myrecord);
            } while (cursor.moveToNext());
        }
        // return contact list
        cursor.close();
        System.out.println("bh unidentified list size=="+modelObjList.size());
        System.out.println("bh unidentified list=="+modelObjList.toString());
        return modelObjList;


    }


    // Getting All unidentified records

    public List<CSVLoginLogoutDBmodel> getLoginLogoutActivity() {
        List<CSVLoginLogoutDBmodel> modelObjList = new ArrayList<CSVLoginLogoutDBmodel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_LOGIN_LOGOUT_ACTIVITY_LOGS;

        SQLiteDatabase db = this.getWritableDatabase();
        Gson gson = new Gson();
        Cursor cursor = db.rawQuery(selectQuery, null);
        // UnidentifiedDbModel myrecord =null ;
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {

                CSVLoginLogoutDBmodel myrecord ;
                int seq=Integer.parseInt(cursor.getString(0));
               String dat=cursor.getString(1);
               String time=cursor.getString(2);
                Type type = new TypeToken<CSVLoginLogoutDBmodel>() {}.getType();
                myrecord=gson.fromJson(dat,type);

                modelObjList.add(myrecord);
            } while (cursor.moveToNext());
        }
        // return contact list
        db.close();
        System.out.println("bh login list size=="+modelObjList.size());
        System.out.println("bh login list=="+modelObjList.toString());
        return modelObjList;
    }


//////////////////////////////////////////
    // all new engine hours
//ALL OPERATIONS for Engin power  activity
public void addEngineActivityRecord(CSVEngineActivityDbmodel csvEngineActivityDbmodel)
{
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = new ContentValues();
    long yourmilliseconds = System.currentTimeMillis();
    DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
    Date resultdate = new Date(yourmilliseconds);
    String recordtime = dateFormat.format(resultdate);
    Gson gson = new Gson();
    String csvData=gson.toJson(csvEngineActivityDbmodel);
    values.put(KEY_ENGINE_OBJ_MODELS, csvData); //  obj
    values.put(KEY_ENGINE_RECORD_TIME, recordtime); //  time
    db.insert(TABLE_ENGINE_ACTIVITY_LOGS, null, values);
    //db.close();
}


    public  List<CSVEngineActivityDbmodel> getEngineRecordsByDatewise(String date){
        SQLiteDatabase db = this.getReadableDatabase();
        List<CSVEngineActivityDbmodel> modelObjList = new ArrayList<CSVEngineActivityDbmodel>();
        Gson gson = new Gson();
        String selectedDateRecordQuery = "SELECT  * FROM " + TABLE_ENGINE_ACTIVITY_LOGS + " WHERE " + KEY_LOGIN_RECORD_TIME + "=?" ;
        Cursor res =  db.rawQuery(selectedDateRecordQuery, new String[]{date});

        // UnidentifiedDbModel myrecord =null ;
        // looping through all rows and adding to list
        if (res.moveToFirst()) {
            do {

                CSVEngineActivityDbmodel myrecord ;
                int seq=Integer.parseInt(res.getString(0));
                String dat=res.getString(1);
                String time=res.getString(2);
                if(dat.contains("eld_user_name")){

                }else {
                    Type type = new TypeToken<CSVEngineActivityDbmodel>() {}.getType();
                    myrecord = gson.fromJson(dat, type);
                    myrecord.setSequenceNO("" + String.format("%04d", seq));
                    modelObjList.add(myrecord);
                }
            } while (res.moveToNext());
        }
        // return contact list
        db.close();
        System.out.println("bh engine list size=="+modelObjList.size());
        System.out.println("bh engine list=="+modelObjList.toString());
        return modelObjList;


    }


    // Getting All unidentified records
    public List<CSVEngineActivityDbmodel> getEngineActivity() {
        List<CSVEngineActivityDbmodel> modelObjList = new ArrayList<CSVEngineActivityDbmodel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_ENGINE_ACTIVITY_LOGS;

        SQLiteDatabase db = this.getWritableDatabase();
        Gson gson = new Gson();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {

                CSVEngineActivityDbmodel myrecord ;
                int seq=Integer.parseInt(cursor.getString(0));
                String dat=cursor.getString(1);
                String time=cursor.getString(2);
                Type type = new TypeToken<CSVEngineActivityDbmodel>() {}.getType();
                myrecord=gson.fromJson(dat,type);
                myrecord.setSequenceNO(""+seq);
                modelObjList.add(myrecord);
            } while (cursor.moveToNext());
        }
        // return contact list
        db.close();
        System.out.println("bh login list size=="+modelObjList.size());
        System.out.println("bh login list=="+modelObjList.toString());
        return modelObjList;
    }


//////////////////////////////////////////

///////////////////////////////////////////
    //aLL OPERATIONS for Un-identified logs

    // Adding new contact
    public void addUnIdentifiedRecodModel(UnidentifiedDbModel unlogsRecordModel)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_ULOGS_OBJ_MODELS, unlogsRecordModel.getU_record_obj()); //  obj
        values.put(KEY_ULOGS_TIME, unlogsRecordModel.getU_time()); //  time
        db.insert(TABLE_UN_IDENTIFIED_LOGS, null, values);
    }

    public UnidentifiedDbModel getLastUnidentifiedRecord()
    {
        String lastRecordQuery = "SELECT * FROM " + TABLE_UN_IDENTIFIED_LOGS +" ORDER BY " +KEY_ULOGS_OBJ_ID  + " DESC LIMIT 1 ";
        SQLiteDatabase db = this.getWritableDatabase();
        System.out.println("u Query --> "+lastRecordQuery);
        Cursor cursor = db.rawQuery(lastRecordQuery, null);
        UnidentifiedDbModel myrecord =null ;
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                myrecord = new UnidentifiedDbModel();
                myrecord.setU_record_id(Integer.parseInt(cursor.getString(0)));
                myrecord.setU_record_obj(cursor.getString(1));
                myrecord.setU_time(cursor.getString(2));

            } while (cursor.moveToNext());
        }
        // return contact list
        db.close();
        //System.out.println("bh upload record last=="+myrecord.toString());
        // System.out.println("bh upload record list=="+modelObjList.toString());
        return myrecord;
        //SELECT * FROM tablename ORDER BY column DESC LIMIT 1;
    }


    public List<UnidentifiedDbModel>  getcompleted10daysOlderRecordsFromUndenfiedLogs(Context ctx){
        Gson gson = new Gson();
        List<UnidentifiedDbModel> modelObjList = new ArrayList<UnidentifiedDbModel>();

        long yourmilliseconds = System.currentTimeMillis();
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date resultdate = new Date(yourmilliseconds);
        //  String recordtime = dateFormat.format(resultdate);
        //  System.out.println("resultdate="+resultdate);
        try {
            Calendar cal = Calendar.getInstance();
            cal.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            cal.setTime(resultdate);
            cal.add(Calendar.DAY_OF_YEAR, - 10);
            Date daysBeforeDate = cal.getTime();
            System.out.println("daysBeforeDate="+daysBeforeDate);
            String recordtime = dateFormat.format(daysBeforeDate);
            System.out.println("recordtime="+recordtime);

            // Select All Query
            String selectQuery = "SELECT  * FROM " + TABLE_UN_IDENTIFIED_LOGS +" where "+ KEY_ULOGS_TIME + " < '"+ recordtime +"'";

            SQLiteDatabase db = this.getWritableDatabase();
            Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
            Cursor cursor = db.rawQuery(selectQuery, null);
            if (cursor.moveToFirst()) {
                do {
                    UnidentifiedDbModel myrecord = new UnidentifiedDbModel();
                    myrecord.setU_record_id(Integer.parseInt(cursor.getString(0)));
                    myrecord.setU_record_obj(cursor.getString(1));
                    myrecord.setU_time(cursor.getString(2));
                    UnidentifiedDataModel uDataModel = gson.fromJson(myrecord.getU_record_obj(), type);

                    if(uDataModel.getU_flag_status()!= null) {
                        if (uDataModel.getU_flag_status().equalsIgnoreCase("completed") && (uDataModel.getU_start_city() == null || uDataModel.getU_start_city().equalsIgnoreCase("")
                                || uDataModel.getU_end_city() == null || uDataModel.getU_end_city().equalsIgnoreCase("")
                                || uDataModel.getU_start_state() == null || uDataModel.getU_start_state().equalsIgnoreCase("")
                                || uDataModel.getU_end_state() == null || uDataModel.getU_end_state().equalsIgnoreCase(""))) {
                            modelObjList.add(myrecord);
                        }
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        }catch (Exception e)
        {
            Log.e("Tag","exception "+e);
        }
        return modelObjList;
    }




    public List<UnidentifiedDbModel>  getcompletedRecordsFromUndenfiedLogs(){
        Gson gson = new Gson();
        List<UnidentifiedDbModel> modelObjList = new ArrayList<UnidentifiedDbModel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_UN_IDENTIFIED_LOGS ;

        SQLiteDatabase db = this.getWritableDatabase();
        Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                UnidentifiedDbModel myrecord = new UnidentifiedDbModel();
                myrecord.setU_record_id(Integer.parseInt(cursor.getString(0)));
                myrecord.setU_record_obj(cursor.getString(1));
                myrecord.setU_time(cursor.getString(2));
                UnidentifiedDataModel uDataModel = gson.fromJson(myrecord.getU_record_obj(), type);

                if(uDataModel.getU_flag_status()!= null) {
                    if (uDataModel.getU_flag_status().equalsIgnoreCase("completed") && (uDataModel.getU_start_city() == null || uDataModel.getU_start_city().equalsIgnoreCase("")
                            || uDataModel.getU_end_city() == null || uDataModel.getU_end_city().equalsIgnoreCase("")
                            || uDataModel.getU_start_state() == null || uDataModel.getU_start_state().equalsIgnoreCase("")
                            || uDataModel.getU_end_state() == null || uDataModel.getU_end_state().equalsIgnoreCase(""))) {
                        modelObjList.add(myrecord);
                    }
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return modelObjList;
    }


    //getRemaining all unidentified records before current date;
    public List<UnidentifiedDbModel>  getRemainingUnidentofedRecords(){
        List<UnidentifiedDbModel> modelObjList = new ArrayList<UnidentifiedDbModel>();
        long yourmilliseconds = System.currentTimeMillis();
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
        dateFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date resultdate = new Date(yourmilliseconds);
        String recordtime = dateFormat.format(resultdate);

        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_UN_IDENTIFIED_LOGS +" where "+KEY_ULOGS_TIME+" < '"+recordtime+"'";

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(selectQuery, null);
        // UnidentifiedDbModel myrecord =null ;
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                UnidentifiedDbModel myrecord = new UnidentifiedDbModel();
                myrecord.setU_record_id(Integer.parseInt(cursor.getString(0)));
                myrecord.setU_record_obj(cursor.getString(1));
                myrecord.setU_time(cursor.getString(2));
                modelObjList.add(myrecord);
            } while (cursor.moveToNext());
        }
        // return contact list
        cursor.close();
        System.out.println("bh unidentified list size=="+modelObjList.size());
        System.out.println("bh unidentified list=="+modelObjList.toString());
        return modelObjList;


    }
    // Getting All unidentified records
    public List<UnidentifiedDbModel> getAllUnidentifiedrecordsToUpload() {
        List<UnidentifiedDbModel> modelObjList = new ArrayList<UnidentifiedDbModel>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_UN_IDENTIFIED_LOGS;

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(selectQuery, null);
        // UnidentifiedDbModel myrecord =null ;
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                UnidentifiedDbModel myrecord = new UnidentifiedDbModel();
                myrecord.setU_record_id(Integer.parseInt(cursor.getString(0)));
                myrecord.setU_record_obj(cursor.getString(1));
                myrecord.setU_time(cursor.getString(2));
                modelObjList.add(myrecord);
            } while (cursor.moveToNext());
        }
        // return contact list
        cursor.close();
        System.out.println("bh unidentified list size=="+modelObjList.size());
        System.out.println("bh unidentified list=="+modelObjList.toString());
        return modelObjList;
    }

    public void deleteUnidentifiedRecord(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_UN_IDENTIFIED_LOGS, KEY_ULOGS_OBJ_ID + " = ?",
                new String[] { String.valueOf(id) });
        db.close();

    }

    public UnidentifiedDbModel getSpecificUnidentifiedRecord(int id)
    {
        String lastRecordQuery = "SELECT * FROM " + TABLE_UN_IDENTIFIED_LOGS + " WHERE " + KEY_ULOGS_OBJ_ID + "=?"  ;
        SQLiteDatabase db = this.getWritableDatabase();
        System.out.println("u Query --> "+lastRecordQuery);
        Cursor cursor = db.rawQuery(lastRecordQuery,  new String[] { String.valueOf(id) });
        UnidentifiedDbModel myrecord =null ;
        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                myrecord = new UnidentifiedDbModel();
                myrecord.setU_record_id(Integer.parseInt(cursor.getString(0)));
                myrecord.setU_record_obj(cursor.getString(1));
                myrecord.setU_time(cursor.getString(2));

            } while (cursor.moveToNext());
        }
        // return contact list
        cursor.close();
        //System.out.println("bh upload record last=="+myrecord.toString());
        // System.out.println("bh upload record list=="+modelObjList.toString());
        return myrecord;
        //SELECT * FROM tablename ORDER BY column DESC LIMIT 1;

    }

public void addGPSdata(Gps_pojo gpsPojo){
    Gson gson = new Gson();
    String gpsdata=gson.toJson(gpsPojo);
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(GPS_DATA, gpsdata); //  obj
    db.insert(GPS_TABLE, null, values);
}

    @Override
    public void onOpen(SQLiteDatabase db)
    {
        super.onOpen(db);
        db.disableWriteAheadLogging();
    }


public void UpdateVinInFormAndMannerTable(){
    SQLiteDatabase db = this.getReadableDatabase();
    SQLiteDatabase dbr = this.getWritableDatabase();
    String selectedDateRecordQuery = "SELECT  * FROM " + TMS_FORM_AND_MANNER_TABLE ;
    Cursor cursor =  db.rawQuery(selectedDateRecordQuery,null);
    if (cursor != null) {
        while (cursor.moveToNext()) {
           String tractor_id = cursor.getString(cursor.getColumnIndex("tractor_id"));
          String  tractor_no = cursor.getString(cursor.getColumnIndex("truck_no"));
          String  formAndMannerRecordID=cursor.getString(cursor.getColumnIndex("_id"));
          String  vin_fromdb = cursor.getString(cursor.getColumnIndex("vin_number"));
          if(CustomApplication.truckAndVinTable.get(tractor_no)!=null ){
              //update vin
              if(CustomApplication.truckAndVinTable.get(tractor_no).isEmpty()==false) {
                  ContentValues contentValues = new ContentValues();
                  contentValues.put(VIN_NUMBER, CustomApplication.truckAndVinTable.get(tractor_no).toUpperCase());
                  int cnt = dbr.update(TMS_FORM_AND_MANNER_TABLE, contentValues, TMS_TABLE_COLUMN_ID + " = '" + formAndMannerRecordID + "'", null);
                  Log.e("TAG", "updated vin in form table=" + cnt);
              }
          }
        }
    }

}



}