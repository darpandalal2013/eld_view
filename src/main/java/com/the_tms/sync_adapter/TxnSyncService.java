package com.the_tms.sync_adapter;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.annotation.Nullable;

/**

 */
public class TxnSyncService extends Service {

    private static TxnSyncAdapter sTxnSyncAdapter = null;
    private static final Object sSyncAdapterLock = new Object();

    @Override
    public void onCreate() {
        synchronized (sSyncAdapterLock){
            if (sTxnSyncAdapter == null){
                sTxnSyncAdapter = new TxnSyncAdapter(getApplicationContext(),true);
            }
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return sTxnSyncAdapter.getSyncAdapterBinder();
    }
}
