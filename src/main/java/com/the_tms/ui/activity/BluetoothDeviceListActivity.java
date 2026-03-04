/*
 * Copyright (C) 2009 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import com.iosix.eldblelib.EldBleError;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.TMSConstant;
import com.tms.R;
import com.the_tms.utils.SaveSharedPreference;

import java.util.HashMap;
import java.util.Set;

import static com.the_tms.ui.activity.CustomApplication.selectedDeviceType;
import static com.the_tms.ui.activity.CustomApplication.showVinDiloueFlag;
import static com.the_tms.ui.activity.DriverStatusActivity.RPMfromELD;
import static com.the_tms.ui.activity.DriverStatusActivity.getEngine_speed;

/**
 * This Activity appears as a dialog. It lists any paired devices and
 * devices detected in the area after discovery. When a device is chosen
 * by the user, the MAC address of the device is sent back to the parent
 * Activity in the result Intent.
 */
public class BluetoothDeviceListActivity extends BaseActivity implements BaseView, View.OnClickListener
{
    // Debugging
    private static final boolean D = true;

    // Return Intent extra
    public static final String EXTRA_DEVICE_ADDRESS = "device_address";

    // Member fields
    private BluetoothAdapter mBtAdapter;
    private ArrayAdapter<String> mPairedDevicesArrayAdapter;
    public static ArrayAdapter<String> mNewDevicesArrayAdapter;

    private static final String TAG = "VNA-BT";
    private static final int REQUEST_CONNECT_DEVICE_INSECURE = 1;
    private HashMap<String, String> newData;
    private HashMap<String, Integer> monitorFields;
    public static TextView VinNumberTv;
    CustomTextView proceedBtn, disconnectBtn;
    public static String storedBluetoothAddress = "";
    ImageView scanRefreshImageview;
    public static boolean bluetoothConnected = false;
    MediaPlayer mp;
    private static final int REQUEST_BASE = 100;
    private static final int REQUEST_BT_ENABLE = REQUEST_BASE + 1;
    public static String info;



    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        // Setup the window
        //requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS);
        View v = LayoutInflater.from(this).inflate(R.layout.device_list_tr, null);
        addLayoutToContainer(v);
        //setContentView(R.layout.device_list_tr);

        // Set result CANCELED in case the user backs out
        setResult(Activity.RESULT_CANCELED);
        showVinDiloueFlag=true;
        int choice=SaveSharedPreference.getSelectedDeviec(this);
        if(choice==0) {
            showDevicesTYpesPopUp();
            //showDialogAtStartForOdo(this);
        }else {
            selectedDeviceType=choice;
            //showDialogAtStartForOdo(this);
        }
        mp = MediaPlayer.create(BluetoothDeviceListActivity.this, R.raw.sound_final);

        VinNumberTv = (TextView)findViewById(R.id.VinNumberTv);
        VinNumberTv.setText("VIN - "+ DriverStatusActivity.vin);
        scanRefreshImageview= (ImageView) findViewById(R.id.imgRefreshDevices);
        // Initialize the button to perform device discovery
        scanRefreshImageview.setOnClickListener(new OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                doDiscovery();
            }
        });
        Button scanButton = (Button) findViewById(R.id.button_scan);
        scanButton.setOnClickListener(new OnClickListener()
        {
            public void onClick(View v)
            {
                doDiscovery();
                v.setVisibility(View.GONE);

            }
        });

        proceedBtn = (CustomTextView)findViewById(R.id.proceedBtn);
        proceedBtn.setOnClickListener(this);
        disconnectBtn = (CustomTextView)findViewById(R.id.disconnectBtn);
        disconnectBtn.setOnClickListener(this);

        newData = new HashMap<>();
        monitorFields = new HashMap<>();

        // Initialize array adapters. One for already paired devices and
        // one for newly discovered devices
        mPairedDevicesArrayAdapter = new ArrayAdapter<>(this, R.layout.device_name);
        mNewDevicesArrayAdapter = new ArrayAdapter<>(this, R.layout.device_name);
        mNewDevicesArrayAdapter.clear();
        // Find and set up the ListView for paired devices
        ListView pairedListView = (ListView) findViewById(R.id.paired_devices);
        pairedListView.setAdapter(mPairedDevicesArrayAdapter);
        pairedListView.setOnItemClickListener(mDeviceClickListener);

        // Find and set up the ListView for newly discovered devices
        ListView newDevicesListView = (ListView) findViewById(R.id.new_devices);
        newDevicesListView.setAdapter(mNewDevicesArrayAdapter);
        newDevicesListView.setOnItemClickListener(mDeviceClickListener);

        // Register for broadcasts when a device is discovered
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        this.registerReceiver(mReceiver, filter);

        // Register for broadcasts when discovery has finished
        filter = new IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        this.registerReceiver(mReceiver, filter);

        // Get the local Bluetooth adapter
        mBtAdapter = BluetoothAdapter.getDefaultAdapter();

        // Get a set of currently paired devices
        Set<BluetoothDevice> pairedDevices = mBtAdapter.getBondedDevices();

        // If there are paired devices, add each one to the ArrayAdapter
        if (pairedDevices.size() > 0)
        {
            findViewById(R.id.title_paired_devices).setVisibility(View.VISIBLE);
            for (BluetoothDevice device : pairedDevices)
            {
                mPairedDevicesArrayAdapter.add(device.getName() + "\n" + device.getAddress());
            }
        }
        else
        {
            String noDevices = getResources().getText(R.string.none_paired).toString();
            mPairedDevicesArrayAdapter.add(noDevices);
        }

        IntentFilter filter1 = new IntentFilter();
        filter1.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        filter1.addAction(BluetoothDevice.ACTION_ACL_DISCONNECT_REQUESTED);
        filter1.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        this.registerReceiver(mReceiver1, filter1);
    }



    public void showDevicesTYpesPopUp(){
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.device_type_layout);
        // set the custom dialog components - text, image and button
        ImageButton dialogButton = (ImageButton) dialog.findViewById(R.id.imageView1deviceType);
        // if button is clicked, close the custom dialog
        dialogButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.e("TAG","device type1 ");

                selectedDeviceType=1;
                SaveSharedPreference.SaveSelectedDevice(BluetoothDeviceListActivity.this, selectedDeviceType);
                dialog.dismiss();
            }
        });

        // set the custom dialog components - text, image and button
        ImageButton dialogButton2 = (ImageButton) dialog.findViewById(R.id.imageView2deviceTYpe);
        // if button is clicked, close the custom dialog
        dialogButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.e("TAG","device type2 ");
                selectedDeviceType=2;
                SaveSharedPreference.SaveSelectedDevice(BluetoothDeviceListActivity.this, selectedDeviceType);
                dialog.dismiss();
            }
        });
        dialog.show();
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
                /*if (mp.isPlaying())
                {
                    mp.pause();
                }*/

                //CheckForLatestFirmwareVersion();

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
                enginePowerStatus = "2";
                SaveSharedPreference.SaveBluetoothConnectedStatus(BluetoothDeviceListActivity.this, "1");
                //mp.start();
                /*mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener()
                {
                    int n = 0;
                    @Override
                    public void onCompletion(MediaPlayer mp)
                    {
                        if (n < 15)
                        {
                            mp.start();
                            n++;
                        }
                    }
                });
                mp.start();*/
                System.out.println("Bluetooth ACTION_ACL_DISCONNECTED");
                speed = 0;
                RPMfromELD=0.00;
             //   mEldManager.DisconnectEld();
             //   ShowSnackBarWhenDisconnected();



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

    @Override
    public String getActionTitle()
    {
        return null;
    }

    @Override
    public boolean isDisplayHomeAsUpEnabled() {
        return true;
    }

    @Override
    public boolean hasDrawer() {
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(snackbar!=null)
            snackbar.dismiss();
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();

        // Make sure we're not doing discovery anymore
        if (mBtAdapter != null)
        {
            mBtAdapter.cancelDiscovery();
        }

        if (bleProgressDialogue != null)
        {
            bleProgressDialogue.cancel();
        }

        // Unregister broadcast listeners
        this.unregisterReceiver(mReceiver);
        this.unregisterReceiver(mReceiver1);
    }

    /**
     * Start device discover with the BluetoothAdapter
     */
    private void doDiscovery()
    {
        if (D)
            Log.d(TAG, "doDiscovery()");
//
//        if(mEldManager!=null ) {
//            mEldManager.DisconnectEld();
//        }


        if(selectedDeviceType==1) {
            // Indicate scanning in the title
            setProgressBarIndeterminateVisibility(true);
            setTitle(R.string.scanning);

            // Turn on sub-title for new devices
            findViewById(R.id.title_new_devices).setVisibility(View.VISIBLE);

            // If we're already discovering, stop it
            if (mBtAdapter.isDiscovering()) {
                mBtAdapter.cancelDiscovery();
            }

            // Request discover from BluetoothAdapter
            mBtAdapter.startDiscovery();
        }else if(selectedDeviceType==2){
             CallIOSIXconnection();
        }
    }

    // The on-click listener for all devices in the ListViews
    private final OnItemClickListener mDeviceClickListener = new OnItemClickListener()
    {
        public void onItemClick(AdapterView<?> av, View v, int arg2, long arg3) {
            // Cancel discovery because it's costly and we're about to connect
            mBtAdapter.cancelDiscovery();

            calledFrom = "fromList";
            if (selectedDeviceType == 1) {
                // Get the device MAC address, which is the last 17 chars in the View
                info = ((TextView) v).getText().toString();
                String address = info.substring(info.length() - 17);

                System.out.println("bmm address --> " + address);
                System.out.println("bmm info --> " + info);
                SaveSharedPreference.SaveEldId(BluetoothDeviceListActivity.this, address);

                // Create the result Intent and include the MAC address
                Intent intent = new Intent();
                intent.putExtra(EXTRA_DEVICE_ADDRESS, address);
                BluetoothDeviceListActivity.this.setResult(Activity.RESULT_OK, intent);
                //finish();
                final String bluetoothAddress = intent.getExtras().getString(BluetoothDeviceListActivity.EXTRA_DEVICE_ADDRESS);
                storedBluetoothAddress = bluetoothAddress;
                Log.e("MYTAG", "address==" + address);
                Log.e("MYTAG", "storedBluetoothAddress==" + storedBluetoothAddress);

//            Thread connectThread = new Thread(new Runnable()
//            {
//                @Override
//                public void run()
//                {
//                    Log.e("MYTAG","BLE addr=="+BLEaddress);
//                    if (info.contains("IOSiX"))
//                    {
//                        SaveSharedPreference.SaveEldId(BluetoothDeviceListActivity.this, BLEaddress);
//                        CallIOSIXconnection();
//                    }
//                    else
//                    {
//                        connectDevice(bluetoothAddress, 0);
//                    }
//                }
//            });
//            connectThread.start();
                Thread connectThread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        connectDevice(bluetoothAddress, 0);

                    }
                });
                connectThread.start();
            }else if(selectedDeviceType==2){
                info = ((TextView) v).getText().toString();
                String addr=info.replace("IOSIX-","");
                SaveSharedPreference.SaveEldId(BluetoothDeviceListActivity.this, BLEaddress);
                Log.e("tag","ble isoix address="+info);
                connectIOSIX(addr);

            }
        }

    };

    // The BroadcastReceiver that listens for discovered devices and
    // changes the title when discovery is finished
    private final BroadcastReceiver mReceiver = new BroadcastReceiver()
    {
        @Override
        public void onReceive(Context context, Intent intent)
        {
            String action = intent.getAction();

            // When discovery finds a device
            if (BluetoothDevice.ACTION_FOUND.equals(action))
            {
                // Get the BluetoothDevice object from the Intent
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                // If it's already paired, skip it, because it's been listed already
                if (device.getBondState() != BluetoothDevice.BOND_BONDED)
                {
                    mNewDevicesArrayAdapter.add(device.getName() + "\n" + device.getAddress());
                }
                // When discovery is finished, change the Activity title
            }
            else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action))
            {
                setProgressBarIndeterminateVisibility(false);
                setTitle(R.string.select_device);
                if (mNewDevicesArrayAdapter.getCount() == 0)
                {
                    String noDevices = getResources().getText(R.string.none_found).toString();
                    mNewDevicesArrayAdapter.add(noDevices);
                }
            }
            else if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action))
            {
                final int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE,
                        BluetoothAdapter.ERROR);
                switch (state)
                {
                    case BluetoothAdapter.STATE_OFF:
                        //setButtonText("Bluetooth off");
                        System.out.println("Bluetooth off --->");
                        break;
                    case BluetoothAdapter.STATE_TURNING_OFF:
                        //setButtonText("Turning Bluetooth off...");
                        System.out.println("Turning Bluetooth off --->");
                        break;
                    case BluetoothAdapter.STATE_ON:
                        //setButtonText("Bluetooth on");
                        System.out.println("Bluetooth on --->");
                        break;
                    case BluetoothAdapter.STATE_TURNING_ON:
                        //setButtonText("Turning Bluetooth on...");
                        System.out.println("Turning Bluetooth on --->");
                        break;
                }
            }
        }
    };


//    public void onActivityResult(int requestCode, int resultCode, Intent data)
//    {
//        switch (requestCode)
//        {
//            case REQUEST_CONNECT_DEVICE_INSECURE:
//                // When BluetoothDeviceListActivity returns with a bluetoothDevice to connect
//                if (resultCode == Activity.RESULT_OK)
//                {
//
//                }
//                break;
//        }
//    }


    @Override
    public void onClick(View v)
    {
        if (v == proceedBtn)
        {
            SaveSharedPreference.UploadLogsTimerClassIntilizationStatus(this, false);
            Intent intent = new Intent(this, DriverDetailsActivity.class);
            startActivity(intent);
        }
        if (v == disconnectBtn)
        {
            mEldManager.DisconnectEld();
            bluetoothConnected = false;
            bluetoothConnectedStatus = "1";
            SaveSharedPreference.SaveBluetoothConnectedStatus(BluetoothDeviceListActivity.this, "1");
            disconnect();
        }
    }

    @Override
    public void initView(View view) {

    }

    @Override
    public <T> void setDataOnView(T data) {

    }



}
