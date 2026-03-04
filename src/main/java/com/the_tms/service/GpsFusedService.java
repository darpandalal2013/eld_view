package com.the_tms.service;

import android.Manifest;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.GpsSatellite;
import android.location.GpsStatus;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.IBinder;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.util.Log;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.the_tms.models.LocationInfoModel;
import com.the_tms.ui.activity.CustomApplication;

import java.util.ArrayList;
import java.util.List;

import static com.the_tms.ui.activity.CustomApplication.numberOfSatellite;

/**
 * Created by bhargav on 11/16/2017.
 */

public class GpsFusedService extends Service implements
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener, GpsStatus.Listener
      {


    private static final String TAG = "LocationActivity";
    private static final long INTERVAL = 1000 * 10;
    private static final long FASTEST_INTERVAL = 1000 * 5;
          private List<GpsSatellite> satellites = new ArrayList<GpsSatellite>();

          LocationRequest mLocationRequest;
   // GoogleApiClient mGoogleApiClient;
    Location mCurrentLocation;
    String mLastUpdateTime;
          public LocationManager locationManager = null;
    private static final int MY_PERMISSIONS_REQUEST_FINE_LOCATION = 111;
    LocationInfoModel locationInfoModel=new LocationInfoModel();
    private FusedLocationProviderClient mFusedLocationClient;
    private LocationCallback mLocationCallback;
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
      //  mGoogleApiClient.connect();
        return null;
    }


    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate ...............................");
        //show error dialog if GoolglePlayServices not available
        if (!isGooglePlayServicesAvailable()) {
            //  this.finish();

        }
       createLocationRequest();

        mFusedLocationClient= LocationServices.getFusedLocationProviderClient(this);

        mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {

                for (Location location : locationResult.getLocations())
                {
                    Log.d(TAG, "Location update  .....................");
                    Log.d(TAG, "Location latt ="+location.getLatitude());
                    Log.d(TAG, "Location  long ="+location.getLongitude());
                    CustomApplication.getInstance().setLatitude(location.getLatitude());
       CustomApplication.getInstance().setLogitude(location.getLongitude());
                }
            };
        };

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        locationManager.addGpsStatusListener(this);

        startLocationUpdates();


//        mGoogleApiClient = new GoogleApiClient.Builder(this)
//                .addApi(LocationServices.API)
//                .addConnectionCallbacks(this)
//                .addOnConnectionFailedListener(this)
//                .build();
//
//        mGoogleApiClient.connect();
//        if (mGoogleApiClient.isConnected()) {
//            startLocationUpdates();
//            Log.d(TAG, "Location update resumed .....................");
//        }

    }



    @Override
    public boolean stopService(Intent name) {
        Log.d(TAG, "onStop fired ..............");
       // mGoogleApiClient.disconnect();
        stopLocationUpdates();
      //  Log.d(TAG, "isConnected ...............: " + mGoogleApiClient.isConnected());

        return true;
    }

    private boolean isGooglePlayServicesAvailable() {
        int status = GooglePlayServicesUtil.isGooglePlayServicesAvailable(this);
        if (ConnectionResult.SUCCESS == status) {
            return true;
        } else {
            //   GooglePlayServicesUtil.getErrorDialog(status, MainActivity.this, 0).show();
            return false;
        }
    }

    //    synchronized void buildGoogleApiClient() {
//        mGoogleApiClient = new GoogleApiClient.Builder(this)
//                .addConnectionCallbacks(this)
//                .addOnConnectionFailedListener(this)
//                .addApi(LocationServices.API)
//                .build();
//
//
//    }
    protected void createLocationRequest() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(INTERVAL);
        mLocationRequest.setFastestInterval(FASTEST_INTERVAL);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(mLocationRequest);
    }



//    @Override
//    public void onConnected(@Nullable Bundle bundle) {
//      //  Log.d(TAG, "onConnected - isConnected ...............: " + mGoogleApiClient.isConnected());
//        startLocationUpdates();
//    }
    protected void startLocationUpdates() {
        try {

            int permissionCheck = ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_FINE_LOCATION);

            if (permissionCheck == PackageManager.PERMISSION_GRANTED) {

                LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                        .addLocationRequest(mLocationRequest);
                mFusedLocationClient.requestLocationUpdates(mLocationRequest, mLocationCallback,null);
//                //Execute location service call if user has explicitly granted ACCESS_FINE_LOCATION..
//                PendingResult<Status> pendingResult = LocationServices..requestLocationUpdates(
//                        mGoogleApiClient, mLocationRequest, this);
                Log.d(TAG, "Location update started ..............: ");
            }else {
                Log.d(TAG, "Location update not  started ..............: ");
            }

        }catch (SecurityException se){se.printStackTrace();}
    }


//    @Override
//    public void onConnectionSuspended(int i) {
//
//    }
//
//    @Override
//    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
//        Log.d(TAG, "Connection failed: " + connectionResult.toString());
//    }

//    @Override
//    public void onLocationChanged(Location location) {
//        Log.d(TAG, "Firing onLocationChanged..............................................");
//        mCurrentLocation = location;
//        mLastUpdateTime = DateFormat.getTimeInstance().format(new Date());
//
//        CustomApplication.getInstance().setLatitude(mCurrentLocation.getLatitude());
//        CustomApplication.getInstance().setLogitude(mCurrentLocation.getLongitude());
//
//    }
//



    protected void stopLocationUpdates() {
       // LocationServices.FusedLocationApi.removeLocationUpdates(mGoogleApiClient, this);
        Log.d(TAG, "Location update stopped .......................");
    }


          @Override
          public void onGpsStatusChanged(int event) {

              if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                  // TODO: Consider calling
                  //    ActivityCompat#requestPermissions
                  // here to request the missing permissions, and then overriding
                  //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                  //                                          int[] grantResults)
                  // to handle the case where the user grants the permission. See the documentation
                  // for ActivityCompat#requestPermissions for more details.
                  return;
              }
              GpsStatus gpsStatus = locationManager.getGpsStatus(null);

              switch(event) {
                  case android.location.GpsStatus.GPS_EVENT_STARTED:
                      break;
                  case android.location.GpsStatus.GPS_EVENT_SATELLITE_STATUS:
                      satellites.clear();
                      gpsStatus = locationManager.getGpsStatus(gpsStatus);
                      for (GpsSatellite sat : gpsStatus.getSatellites()) {
                          if (sat.usedInFix()) {
                              satellites.add(sat);
                          }
                      }
                      numberOfSatellite=satellites.size();
                      // Toast.makeText(this,"gps  satellite size "+satellites.size(),Toast.LENGTH_SHORT).show();
                      //Log.e("TAG","gps  satellite size "+satellites.size());
                      break;
                  case android.location.GpsStatus.GPS_EVENT_FIRST_FIX:
                      break;
                  case android.location.GpsStatus.GPS_EVENT_STOPPED:
                      break;
              }

          }

          @Override
          public void onConnected(@Nullable Bundle bundle) {

          }

          @Override
          public void onConnectionSuspended(int i) {

          }

          @Override
          public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

          }

//          @Override
//          public void onLocationChanged(Location location) {
//              Log.d(TAG, "Firing onLocationChanged..............................................");
//              mCurrentLocation = location;
//              mLastUpdateTime = DateFormat.getTimeInstance().format(new Date());
//              //  String lat = String.valueOf();
//              //String lng = String.valueOf(mCurrentLocation.getLongitude());
//              // locationInterface.setcurrentLaon(mCurrentLocation.getLongitude());
//              //locationInterface.setcurrentLat(mCurrentLocation.getLatitude());
//              CustomApplication.getInstance().setLatitude(mCurrentLocation.getLatitude());
//              CustomApplication.getInstance().setLogitude(mCurrentLocation.getLongitude());
//
//              if (location.hasSpeed())
//              {
//                  String spd = String.format(Locale.ENGLISH, "%.0f", location.getSpeed() * 3.6 * 0.62137119);
//                  Log.e("TAG", "speed BY GPS service==" + spd);
//                  //getEngine_speed = spd;
//                  //speed = Double.parseDouble(spd);
//                  double speedByGps = Double.parseDouble(spd);
//                  CustomApplication.getInstance().setSpeedByGps(speedByGps);
//              }
//              else
//              {
//                  CustomApplication.getInstance().setSpeedByGps(0);
//              }
          //}


      }
