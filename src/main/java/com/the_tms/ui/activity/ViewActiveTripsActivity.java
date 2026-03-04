package com.the_tms.ui.activity;

import android.app.Activity;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import com.the_tms.models.Model;
import com.the_tms.ui.adapter.DriverAdapter;
import com.the_tms.ui.adapter.ViewActiveTripsAdapater;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.viewmodel.DriverStatusModel;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import static com.the_tms.utils.TMSConstant.GetActiveTripsAPI;

/**
 * Created by Amlan on 8/9/2017.
 */

public class ViewActiveTripsActivity extends Activity
{
    DBLogs dbLogs;
    ListView myListview;
    //ArrayList<DriverStatusModel> list;
    ArrayList<Model> listNew = new ArrayList<Model>();
    OkHttpClient client = new OkHttpClient();
    String[] tripId, trip_id_display, end_trip, total_miles;
    ViewActiveTripsAdapater adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        //View v = LayoutInflater.from(this).inflate(R.layout.activity_view_active_trips, null);
        setContentView(R.layout.activity_view_active_trips);

        //addLayoutToContainer(v);
        dbLogs = new DBLogs(this);
        initView();
    }



    public void initView()
    {
        myListview = (ListView)findViewById(R.id.viewActiveTripsListview);

        GetActiveTrips activeTrips = new GetActiveTrips();
        activeTrips.execute();

        //list = getIntent().getParcelableArrayListExtra("statusModels");


    }





    @Override
    public void onResume()
    {
        super.onResume();
    }


    public class GetActiveTrips extends AsyncTask<String, Void, String>
    {
        private Exception exception;
        String resp = "";
        protected void onPreExecute()
        {
            //rotateLoading.start();
            super.onPreExecute();
        }

        protected String doInBackground(String... urls)
        {
            try
            {
                String getResponse = get(GetActiveTripsAPI+ SaveSharedPreference.getToken(ViewActiveTripsActivity.this));
                return getResponse;
            }
            catch (Exception e)
            {
                this.exception = e;
                return null;
            }
        }

        public String get(String url) throws IOException
        {
            Request request = new Request.Builder().url(url).build();
            Response response = client.newCall(request).execute();
            if (response.isSuccessful())
            {
                resp = response.body().string();
                System.out.println("resp ----> "+resp);
            }
            else
            {
                resp = response.body().string();
                throw new IOException("Unexpected code" + response.toString());
            }

            return response.body().string();
        }

        protected void onPostExecute(String getResponse)
        {
            JSONObject jsonNew = null;
            if (!"".equals(resp))
            {
                try
                {
                    jsonNew = new JSONObject(resp);
                    JSONArray activeTrips = jsonNew.getJSONArray("results");
                    JSONObject object = null;
                    JSONObject idObject = null;
                    tripId = new String[activeTrips.length()];
                    trip_id_display = new String[activeTrips.length()];
                    end_trip = new String[activeTrips.length()];
                    total_miles = new String[activeTrips.length()];
                    for (int i = 0; i < activeTrips.length(); i++ )
                    {
                        object = activeTrips.getJSONObject(i);
                        idObject = object.getJSONObject("_id");
                        //tripId[i] = idObject.getString("trip_id");
                        //trip_id_display[i] = object.getString("trip_id_display");
                        //end_trip[i] = object.getString("end_trip");
                        //total_miles[i] = object.getString("total_miles");
                        Model model = new Model();
                        model.setTripId(idObject.getString("trip_id"));
                        model.setDisplayTripId(object.getString("trip_id_display"));
                        model.setEndTripId(object.getString("end_trip"));
                        model.setTotalMiles(object.getString("total_miles"));
                        listNew.add(model);
                    }
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }

                if (!listNew.isEmpty())
                {
                    adapter = new ViewActiveTripsAdapater(listNew, ViewActiveTripsActivity.this);
                    myListview.setAdapter(adapter);
                }
                else
                {
                    Toast.makeText(ViewActiveTripsActivity.this, "No Active trips found", Toast.LENGTH_LONG).show();
                }


            }
            super.onPostExecute(getResponse);
        }
    }



    public void callFunctionInDriverStatusActivity(String tripId, String tripMiles)
    {
        DriverStatusActivity driverStatusActivity = new DriverStatusActivity();
        driverStatusActivity.updateTripIdAndTripMiles(ViewActiveTripsActivity.this, tripId, tripMiles);
    }


    /*@Override
    public boolean onCreateOptionsMenu(Menu menu)
    {
        getMenuInflater().inflate(R.menu.menu, menu);
        //bluetoothIcon = menu.findItem(R.id.connect_bluetooth);
        connect_button = menu.findItem(R.id.action_connect);
        if (btConnected)
        {
            connect_button.setTitle(R.string.bluetooth_connected_status);
        }
        else
        {
            connect_button.setTitle(R.string.bluetooth_disconnected_status);
        }

        return true;
    }*/





}
