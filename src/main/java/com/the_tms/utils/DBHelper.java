package com.the_tms.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Created by obaro on 02/04/2015.
 */
public class DBHelper extends SQLiteOpenHelper
{
    public static final String DATABASE_NAME_TYPE = "SQLiteExample.db";
    private static final int DATABASE_VERSION_NO = 2;

    public static final String TMS_TABLE_NAME = "tmsdata";
    public static final String TMS_TABLE_COLUMN_ID = "_id";
    public static final String TMS_TRIP_ID = "trip_id";
    public static final String TMS_COMPANY_ID = "company_id";
    public static final String TMS_TRUCK_ID = "truck_id";
    public static final String TMS_DRIVER_ID = "driver_id";
    public static final String TMS_TIMEZONE_ID = "timezone_id";
    public static final String TMS_TIME_ID = "time_id";
    public static final String TMS_LATITUDE = "latitude";
    public static final String TMS_LONGITUDE = "longitude";
    public static final String TMS_CITY = "city";
    public static final String TMS_STATE = "state";
    public static final String TMS_DISTANCE = "distance";
    public static final String TMS_ODOMETER_READING = "odometer_reading";
    public static final String TMS_START_TRIP = "start_trip";
    public static final String TMS_END_TRIP = "end_trip";
    public static final String TMS_DRIVER_STATUS = "driver_status";
    public static final String TMS_TRIP_STATUS = "trip_status";
    public static final String TMS_CO_DRIVER_ID = "co_driver_id";
    public static final String TMS_MALFUNCTION_DIAGNOSTICS_CODE_ID = "malfunction_diagnostics_code_id";
    public static final String TMS_START_TIME_HOUR = "start_time_hr";
    public static final String TMS_UNIDENTIFIED_RECORD = "unidentified_record";
    public static final String TMS_ELD_MALFUNCTION = "eld_malfunction";
    public static final String TMS_EXEMPT_DRIVER_STATUS = "exempt_driver_status";
    public static final String TMS_ENGINE_HOURS = "engine_hrs";
    public static final String TMS_SPEED = "speed";
    public static final String TMS_HOS_D = "hos_d";
    public static final String TMS_HOS_ND = "hos_nd";
    public static final String TMS_TRAILER_ID = "trailer_id";

    public DBHelper(Context context)
    {
        super(context, DATABASE_NAME_TYPE , null, DATABASE_VERSION_NO);
    }

    @Override
    public void onCreate(SQLiteDatabase db)
    {
        db.execSQL(
                "CREATE TABLE " + TMS_TABLE_NAME +
                        "(" + TMS_TABLE_COLUMN_ID + " INTEGER PRIMARY KEY, " +
                        TMS_TRIP_ID + " TEXT, " +
                        TMS_COMPANY_ID + " TEXT, " +
                        TMS_TRUCK_ID + " TEXT, " +
                        TMS_DRIVER_ID + " TEXT, " +
                        TMS_TIMEZONE_ID + " TEXT, " +
                        TMS_TIME_ID + " TEXT, " +
                        TMS_LATITUDE + " TEXT, " +
                        TMS_LONGITUDE + " TEXT, " +
                        TMS_CITY + " TEXT, " +
                        TMS_STATE + " TEXT, " +
                        TMS_DISTANCE + " TEXT, " +
                        TMS_ODOMETER_READING + " TEXT, " +
                        TMS_START_TRIP + " TEXT, " +
                        TMS_END_TRIP + " TEXT, " +
                        TMS_DRIVER_STATUS + " TEXT, " +
                        TMS_TRIP_STATUS + " TEXT, " +
                        TMS_CO_DRIVER_ID + " TEXT, " +
                        TMS_MALFUNCTION_DIAGNOSTICS_CODE_ID + " TEXT, " +
                        TMS_START_TIME_HOUR + " TEXT, " +
                        TMS_UNIDENTIFIED_RECORD + " TEXT, " +
                        TMS_ELD_MALFUNCTION + " TEXT, " +
                        TMS_EXEMPT_DRIVER_STATUS + " TEXT, " +
                        TMS_ENGINE_HOURS + " TEXT, " +
                        TMS_SPEED + " TEXT, " +
                        TMS_HOS_D + " TEXT, " +
                        TMS_HOS_ND + " TEXT, " +
                        TMS_TRAILER_ID + " TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
    {
        db.execSQL("DROP TABLE IF EXISTS " + TMS_TABLE_NAME);
        onCreate(db);
    }

    public boolean insertNewTmsRecord(String trip_id, String company_id, String truck_id, String driver_id, String timezone_id, String time_id, String latitude,
                                      String longitude, String city, String state, String distance, String odometer_reading, String start_trip,
                                      String end_trip, String driver_status, String trip_status, String co_driver_id, String malfunction_diagnostics_code_id,
                                      String start_time_hr, String unidentified_record, String eld_malfunction, String exempt_driver_status, String engine_hrs,
                                      String speed, String hos_d, String hos_nd, String trailer_id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(TMS_TRIP_ID, trip_id);
        contentValues.put(TMS_COMPANY_ID, company_id);
        contentValues.put(TMS_TRIP_ID, company_id);
        contentValues.put(TMS_TRUCK_ID, truck_id);
        contentValues.put(TMS_DRIVER_ID, driver_id);
        contentValues.put(TMS_TIMEZONE_ID, timezone_id);
        contentValues.put(TMS_TIME_ID, time_id);
        contentValues.put(TMS_LATITUDE, latitude);
        contentValues.put(TMS_LONGITUDE, longitude);
        contentValues.put(TMS_CITY, city);
        contentValues.put(TMS_STATE, state);
        contentValues.put(TMS_DISTANCE, distance);
        contentValues.put(TMS_ODOMETER_READING, odometer_reading);
        contentValues.put(TMS_START_TRIP, start_trip);
        contentValues.put(TMS_END_TRIP, end_trip);
        contentValues.put(TMS_DRIVER_STATUS, driver_status);
        contentValues.put(TMS_TRIP_STATUS, trip_status);
        contentValues.put(TMS_CO_DRIVER_ID, co_driver_id);
        contentValues.put(TMS_MALFUNCTION_DIAGNOSTICS_CODE_ID, malfunction_diagnostics_code_id);
        contentValues.put(TMS_START_TIME_HOUR, start_time_hr);
        contentValues.put(TMS_UNIDENTIFIED_RECORD, unidentified_record);
        contentValues.put(TMS_ELD_MALFUNCTION, eld_malfunction);
        contentValues.put(TMS_EXEMPT_DRIVER_STATUS, exempt_driver_status);
        contentValues.put(TMS_ENGINE_HOURS, engine_hrs);
        contentValues.put(TMS_SPEED, speed);
        contentValues.put(TMS_HOS_D, hos_d);
        contentValues.put(TMS_HOS_ND, hos_nd);
        contentValues.put(TMS_TRAILER_ID, trailer_id);
        db.insert(TMS_TABLE_NAME, null, contentValues);
        return true;
    }

    public int numberOfRows()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, TMS_TABLE_NAME);
        return numRows;
    }

    public boolean updateTmsRecord(Integer id, String trip_id, String company_id, String truck_id, String driver_id, String timezone_id, String time_id, String latitude,
                                   String longitude, String city, String state, String distance, String odometer_reading, String start_trip,
                                   String end_trip, String driver_status, String trip_status, String co_driver_id, String malfunction_diagnostics_code_id,
                                   String start_time_hr, String unidentified_record, String eld_malfunction, String exempt_driver_status, String engine_hrs,
                                   String speed, String hos_d, String hos_nd, String trailer_id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(TMS_TRIP_ID, trip_id);
        contentValues.put(TMS_COMPANY_ID, company_id);
        contentValues.put(TMS_TRUCK_ID, truck_id);
        contentValues.put(TMS_DRIVER_ID, driver_id);
        contentValues.put(TMS_TIMEZONE_ID, timezone_id);
        contentValues.put(TMS_TIME_ID, time_id);
        contentValues.put(TMS_LATITUDE, latitude);
        contentValues.put(TMS_LONGITUDE, longitude);
        contentValues.put(TMS_CITY, city);
        contentValues.put(TMS_STATE, state);
        contentValues.put(TMS_DISTANCE, distance);
        contentValues.put(TMS_ODOMETER_READING, odometer_reading);
        contentValues.put(TMS_START_TRIP, start_trip);
        contentValues.put(TMS_END_TRIP, end_trip);
        contentValues.put(TMS_DRIVER_STATUS, driver_status);
        contentValues.put(TMS_TRAILER_ID, trailer_id);
        contentValues.put(TMS_TRIP_STATUS, trip_status);
        contentValues.put(TMS_CO_DRIVER_ID, co_driver_id);
        contentValues.put(TMS_MALFUNCTION_DIAGNOSTICS_CODE_ID, malfunction_diagnostics_code_id);
        contentValues.put(TMS_START_TIME_HOUR, start_time_hr);
        contentValues.put(TMS_UNIDENTIFIED_RECORD, unidentified_record);
        contentValues.put(TMS_ELD_MALFUNCTION, eld_malfunction);
        contentValues.put(TMS_EXEMPT_DRIVER_STATUS, exempt_driver_status);
        contentValues.put(TMS_ENGINE_HOURS, engine_hrs);
        contentValues.put(TMS_SPEED, speed);
        contentValues.put(TMS_HOS_D, hos_d);
        contentValues.put(TMS_HOS_ND, hos_nd);
        db.update(TMS_TABLE_NAME, contentValues, TMS_TABLE_COLUMN_ID + " = ? ", new String[] { Integer.toString(id) } );
        return true;
    }

    public Integer deleteTmsRecord(Integer id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TMS_TABLE_NAME,
                TMS_TABLE_COLUMN_ID + " = ? ",
                new String[] { Integer.toString(id) });
    }

    public Cursor getTmsRecord(int id)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery("SELECT * FROM " + TMS_TABLE_NAME + " WHERE " + TMS_TABLE_COLUMN_ID + "=?", new String[]{Integer.toString(id)});
        return res;
    }

    public Cursor getAllTmsRecords()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor res =  db.rawQuery( "SELECT * FROM " + TMS_TABLE_NAME, null );
        return res;
    }
}