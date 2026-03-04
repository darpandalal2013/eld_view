package com.the_tms.content_provider;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import androidx.annotation.Nullable;

import com.the_tms.utils.DBLogs;
import com.the_tms.utils.Debug;


public class TxnContentProvider extends ContentProvider {

    private static final String TAG = "ContentProvider";


    private static final int MATCH_CODE_Bulk_ALL_TXNS = 101;
    private static final int MATCH_CODE_BULK_TXNS_NOT_UPLOADED = 102;
    private static final int MATCH_CODE_BULK_TXNS_TO_DELETE = 103;

    private DBLogs txnDbHelper;
    private static UriMatcher uriMatcher = getUriMatcher();


    private final SQLiteQueryBuilder sqliteQueryBuilder = new SQLiteQueryBuilder();


    private static UriMatcher getUriMatcher() {
        UriMatcher matcher = new UriMatcher(UriMatcher.NO_MATCH);
        matcher.addURI(TmsContract.CONTENT_AUTHORITY,
                TmsContract.PATH_CONFIRM_TXNS_LIST, MATCH_CODE_Bulk_ALL_TXNS);

         matcher.addURI(TmsContract.CONTENT_AUTHORITY,
                TmsContract.PATH_CONFIRM_TXNS_LIST + "/" + TmsContract.PATH_TXNS_TO_DELETE, MATCH_CODE_BULK_TXNS_TO_DELETE);


        return matcher;
    }

    @Override
    public boolean onCreate()
    {
        txnDbHelper = new DBLogs(getContext());
        return true;

    }

    public void setTablesForQueryBuilder(int matchCode) {
        if (matchCode == MATCH_CODE_Bulk_ALL_TXNS || matchCode == MATCH_CODE_BULK_TXNS_NOT_UPLOADED
                || matchCode == MATCH_CODE_BULK_TXNS_TO_DELETE ) {
            sqliteQueryBuilder.setTables(TmsContract.TmsUploadLogsclass.TABLE_UPLOAD_LOGS);
        }
    }
    @Nullable
    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        int matchCode = uriMatcher.match(uri);
        setTablesForQueryBuilder(matchCode);
        Cursor cursor;
        switch (matchCode) {
            case MATCH_CODE_Bulk_ALL_TXNS:
                cursor = sqliteQueryBuilder.query(txnDbHelper.getReadableDatabase(),
                        projection, selection, selectionArgs, null, null, sortOrder);
                Debug.e(TAG, "bulk all uploaded", cursor.getCount());
                break;

            default:
                throw new UnsupportedOperationException("Unknown Uri " + uri);
        }
        return cursor;
    }

    @Nullable
    @Override
    public Uri insert(Uri uri, ContentValues contentValues) {
        synchronized (this) {
            int matchCode = uriMatcher.match(uri);
            setTablesForQueryBuilder(matchCode);
            Uri insertedUri = null;
            Debug.e(TAG, "inside insert:: ", contentValues.toString());

            switch (matchCode) {
                case MATCH_CODE_Bulk_ALL_TXNS:
                    long _id_load = txnDbHelper.getWritableDatabase().insert(TmsContract.TmsUploadLogsclass.TABLE_UPLOAD_LOGS, null, contentValues);
                    if (_id_load > 0) {
                        insertedUri = TmsContract.TmsUploadLogsclass.getInsertedTxnUri(_id_load);
                    } else {
                        throw new android.database.SQLException("Failed to insert row into " + uri);
                    }
                    break;

                default:
                    throw new UnsupportedOperationException("Unknown Uri " + uri);
            }
            return insertedUri;
        }
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        int matchCode = uriMatcher.match(uri);
        setTablesForQueryBuilder(matchCode);
        int rowsDeleted;
        switch (matchCode) {
            case MATCH_CODE_BULK_TXNS_TO_DELETE:
               // selection = SELECTION_LOAD_TXNS_TO_DELETE;
                  rowsDeleted = txnDbHelper.getWritableDatabase().delete(TmsContract.TmsUploadLogsclass.TABLE_UPLOAD_LOGS, selection, selectionArgs);
                Debug.e(TAG,"row deleted :: ",rowsDeleted);
                break;

            default:
                throw new UnsupportedOperationException("Unknown Uri " + uri);
        }
        return rowsDeleted;
    }
    @Override
    public int update(Uri uri, ContentValues contentValues, String selection, String[] selectionArgs) {

        return 0;
    }

    @Nullable
    @Override
    public String getType(Uri uri) {
        return null;
    }

}
