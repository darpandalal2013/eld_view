package com.the_tms.content_provider;

import android.content.ContentUris;
import android.net.Uri;
import android.provider.BaseColumns;


public class TmsContract {

    public static final String CONTENT_AUTHORITY = "com.the_tms";
    public static final Uri BASE_CONTENT_URI = Uri.parse("content://" + CONTENT_AUTHORITY);

    // Entire Table Paths
    public static final String PATH_CONFIRM_TXNS_LIST = "UploadLogsTableLIST";
     public static final String PATH_TXNS_TO_DELETE = "uploadeddelete";


    public static final class TmsUploadLogsclass implements BaseColumns{

        public static final Uri CONTENT_URI = BASE_CONTENT_URI.buildUpon().appendPath(PATH_CONFIRM_TXNS_LIST).build();
        public static final String TABLE_UPLOAD_LOGS = "UploadLogsTable";
        public static final String COLUMN_KEY_LOGS_OBJ_ID = "id";
        public static final String COLUMN_KEY_LOGS_OBJ_MODELS = "modelObj";
        public static final String COLUMN_KEY_LOGS_TIME = "objTime";


        public static Uri buildAllTxnsUri(){
            return CONTENT_URI;
        }


        public static Uri getInsertedTxnUri(long id){
            return ContentUris.withAppendedId(CONTENT_URI,id);
        }

        public static Uri buildDeleteTxnsUri(){
            return CONTENT_URI.buildUpon().appendPath(PATH_TXNS_TO_DELETE).build();
        }
    }




}
