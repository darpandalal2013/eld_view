package com.the_tms.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import android.util.Log;

import com.the_tms.ui.activity.DriverStatusActivity;
import com.the_tms.utils.TMSConstant;
import com.tms.R;

import java.util.Date;

import static com.the_tms.ui.activity.DriverStatusActivity.driverStatusActivityInstanceStatus;

/**
 * Created by Jimit on 9/22/2017.
 */

public class OneMinForeGroundService extends Service {

    private static final String LOG_TAG = "ForegroundService";
    private static final String CHANNEL_ID = "911";
    public static boolean IS_SERVICE_RUNNING = false;
    final Handler handlerNew = new Handler();
    final int Sixty_SECOND = 60000; // one second
    public static boolean checkAction = false;

    @Override
    public void onCreate() {
        super.onCreate();


        handlerNew.postDelayed(new Runnable() {
            public void run() {
                Log.e(LOG_TAG, "call = " + new Date(System.currentTimeMillis()));
                //  Toast.makeText(getApplicationContext(),"Time = "+new Date(System.currentTimeMillis()),Toast.LENGTH_LONG).show();
                Log.e(LOG_TAG, "driverStatusActivityInstanceStatus = " + driverStatusActivityInstanceStatus);
                if (driverStatusActivityInstanceStatus == true) {
                    Log.e(LOG_TAG, "instance is = " + DriverStatusActivity.getInstance().toString());
                    Log.e(LOG_TAG, "app avail = ");
                    DriverStatusActivity.getInstance().CalculateHos22(OneMinForeGroundService.this);
                } else {
                    Log.e(LOG_TAG, "app closed = ");
                    //   Toast.makeText(getApplicationContext(), "App is closed " + new Date(System.currentTimeMillis()), Toast.LENGTH_LONG).show();
                }

                handlerNew.postDelayed(this, Sixty_SECOND);
            }
        }, Sixty_SECOND);


        //else{
        //   checkAction=false;
        //}
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent.getAction().equals(TMSConstant.ACTION.STARTFOREGROUND_ACTION)) {

            // Create the NotificationChannel, but only on API 26+ because
            // the NotificationChannel class is new and not in the support library
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                CharSequence name = getString(R.string.channel_name);
                String description = getString(R.string.channel_description);
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
                channel.setDescription(description);
                // Register the channel with the system; you can't change the importance
                // or other notification behaviors after this
                NotificationManager notificationManager = getSystemService(NotificationManager.class);
                if (notificationManager != null) {
                    notificationManager.createNotificationChannel(channel);
                }
                Intent notificationIntent = new Intent();
                notificationIntent.setAction(TMSConstant.ACTION.MAIN_ACTION);
                notificationIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0);

                Bitmap icon = BitmapFactory.decodeResource(getResources(),
                        R.mipmap.ic_launcher);

                Notification notification = new NotificationCompat.Builder(this,CHANNEL_ID )
                        .setContentTitle("TMS App")
                        .setTicker("TMS")
                        .setContentText("App is running...")
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setLargeIcon(Bitmap.createScaledBitmap(icon, 128, 128, false))
                        .setContentIntent(pendingIntent)
                        .setOngoing(true)
                        .setChannelId(CHANNEL_ID)
                        .build();

                startForeground(TMSConstant.NOTIFICATION_ID.FOREGROUND_SERVICE, notification);
            } else {


                //  Log.i(LOG_TAG, "Received Start Foreground Intent ");
                Intent notificationIntent = new Intent();
                notificationIntent.setAction(TMSConstant.ACTION.MAIN_ACTION);
                notificationIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0);

                Bitmap icon = BitmapFactory.decodeResource(getResources(),
                        R.mipmap.ic_launcher);

                Notification notification = new NotificationCompat.Builder(this)
                        .setContentTitle("TMS App ")
                        .setTicker("TMS")
                        .setContentText("App is running...")
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setLargeIcon(Bitmap.createScaledBitmap(icon, 128, 128, false))
                        .setContentIntent(pendingIntent)
                        .setOngoing(true)
                        .build();
                startForeground(TMSConstant.NOTIFICATION_ID.FOREGROUND_SERVICE, notification);
            }
            checkAction = true;


        } else if (intent.getAction().equals(TMSConstant.ACTION.STOPFOREGROUND_ACTION)) {
            Log.i(LOG_TAG, "Received Stop Foreground Intent");
            stopForeground(true);
            stopService(intent);

        }
        return START_STICKY;
    }




    @Override
    public void onDestroy() {
        super.onDestroy();

        Log.i(LOG_TAG, "In onDestroy");
    }

    @Override
    public IBinder onBind(Intent intent) {
        // Used only in case of bound services.
        return null;
    }


}

