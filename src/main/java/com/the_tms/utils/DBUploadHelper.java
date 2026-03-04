//package com.the_tms.utils;
//
//import android.content.ContentValues;
//import android.content.Context;
//import android.database.Cursor;
//import android.database.sqlite.SQLiteDatabase;
//import android.database.sqlite.SQLiteOpenHelper;
//
//import com.the_tms.models.RecordTableModel;
//
//import java.util.ArrayList;
//
//import java.util.List;
//
///**
// * Created by Bhargav on 7/11/2017.
// */
//
//public class DBUploadHelper extends SQLiteOpenHelper {
//
//    private static final int DATABASE_VERSION_UPLOAD = 1;
//
//    // Database Name
//    private static final String DATABASE_NAME_UPLOAD = "TMSlogsUpload";
//
//    //  Table Columns names
//    private static final String TABLE_UPLOAD_LOGS = "UploadLogsTable";
//    private static final String KEY_LOGS_OBJ_ID = "id";
//    private static final String KEY_LOGS_OBJ_MODELS = "modelObj";
//    private static final String KEY_LOGS_TIME = "objTime";
//
//    String CREATE_UPLOAD_LOGS_TABLE = "CREATE TABLE " + TABLE_UPLOAD_LOGS + "("
//            + KEY_LOGS_OBJ_ID + " INTEGER PRIMARY KEY," + KEY_LOGS_OBJ_MODELS
//            + " TEXT," + KEY_LOGS_TIME + " TEXT" + ")";
//
//    public DBUploadHelper(Context context) {
//        super(context, DATABASE_NAME_UPLOAD, null, DATABASE_VERSION_UPLOAD);
//    }
//
//    // Creating Tables
//    @Override
//    public void onCreate(SQLiteDatabase db) {
//        db.execSQL(CREATE_UPLOAD_LOGS_TABLE);
//        System.out.println("bhdb Upload heloper created");
//    }
//
//    // Upgrading database
//    @Override
//    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
//        // Drop older table if existed
//        db.execSQL("DROP TABLE IF EXISTS " + TABLE_UPLOAD_LOGS);
//        onCreate(db);
//    }
//
//    //aLL OPERATIONS
//
//    // Adding new contact
//    public void addUploadModel(RecordTableModel uploadRecordModel) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues values = new ContentValues();
//        values.put(KEY_LOGS_OBJ_MODELS, uploadRecordModel.getRecord_obj()); //  obj
//        values.put(KEY_LOGS_TIME, uploadRecordModel.getTime()); //  time
//        db.insert(TABLE_UPLOAD_LOGS, null, values);
//        db.close(); // Closing database connection
//    }
//
//
//
//    // Getting All Contacts
//    public List<RecordTableModel> getAllrecordsToUpload() {
//        List<RecordTableModel> modelObjList = new ArrayList<RecordTableModel>();
//        // Select All Query
//        String selectQuery = "SELECT  * FROM " + TABLE_UPLOAD_LOGS;
//
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        Cursor cursor = db.rawQuery(selectQuery, null);
//
//        // looping through all rows and adding to list
//        if (cursor.moveToFirst()) {
//            do {
//                RecordTableModel myrecord = new RecordTableModel();
//                myrecord.setRecord_id(Integer.parseInt(cursor.getString(0)));
//                myrecord.setRecord_obj(cursor.getString(1));
//                myrecord.setTime(cursor.getString(2));
//                modelObjList.add(myrecord);
//            } while (cursor.moveToNext());
//        }
//        // return contact list
//        db.close();
//        System.out.println("bh upload record size=="+modelObjList.size());
//        System.out.println("bh upload record list=="+modelObjList.toString());
//        return modelObjList;
//    }
//
//
//
////    // Deleting single contact
////    public void deletePrinter(UploadRecordModel contact) {
////        SQLiteDatabase db = this.getWritableDatabase();
////        db.delete(TABLE_UPLOAD_LOGS, KEY_LOGS_OBJ_ID + " = ?",
////                new String[] { String.valueOf(contact.get_id()) });
////        db.close();
////    }
//
//    public void deleteRecord(int id) {
//        SQLiteDatabase db = this.getWritableDatabase();
//        db.delete(TABLE_UPLOAD_LOGS, KEY_LOGS_OBJ_ID + " = ?",
//                new String[] { String.valueOf(id) });
//        db.close();
//
//    }
//
//}
