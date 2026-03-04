package com.the_tms.authenticator;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.annotation.Nullable;

/**

 */
public class TxnAuthenticatorService extends Service {

    private TxnAuthenticator mTxnAuthenticator;

    @Override
    public void onCreate() {
        mTxnAuthenticator = new TxnAuthenticator(this);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return mTxnAuthenticator.getIBinder();
    }
}
