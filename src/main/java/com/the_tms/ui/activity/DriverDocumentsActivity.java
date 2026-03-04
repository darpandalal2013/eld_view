package com.the_tms.ui.activity;

import android.os.AsyncTask;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import android.widget.ListView;
import android.widget.Toast;

import com.the_tms.models.Model;
import com.the_tms.ui.adapter.DriverDocumentsAdapter;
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

import static com.the_tms.utils.TMSConstant.UploadDocumentsAPI;

/**
 * Created by Amlan on 22-Dec-17.
 */

public class DriverDocumentsActivity extends AppCompatActivity
{
    ListView myListview;
    //ArrayList<DriverStatusModel> list;
    ArrayList<Model> listNew = new ArrayList<Model>();
    OkHttpClient client = new OkHttpClient();
    String[] docType, reference_number, description, image_name;
    DriverDocumentsAdapter adapter;
    String img_base_url = "";

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.driver_documents_activity);

        //addLayoutToContainer(v);
        initView();
    }



    public void initView()
    {
        myListview = (ListView)findViewById(R.id.DriverdocListview);

        FetchDriverDocuments driverDocuments = new FetchDriverDocuments();
        driverDocuments.execute();
    }





    @Override
    public void onResume()
    {
        super.onResume();
    }


    public class FetchDriverDocuments extends AsyncTask<String, Void, String>
    {
        private Exception exception;
        String resp = "";
        JSONObject driver_all_details;
        OkHttpClient client = new OkHttpClient();

        protected void onPreExecute()
        {
            super.onPreExecute();
        }

        protected String doInBackground(String... urls) {
            try
            {
                String getResponse = get(UploadDocumentsAPI + SaveSharedPreference.getToken(DriverDocumentsActivity.this));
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
                System.out.println("resp ----> " + resp);
            }
            else
            {
                resp = response.body().string();
                throw new IOException("Unexpected code" + response.toString());
            }

            //header = response.header("Authorization");
            //header = header.substring(7);
            //System.out.println("header --> "+header);
            //SaveSharedPreference.saveToken(DriverDetailsActivity.this, header);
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

                    img_base_url = jsonNew.getString("img_base_url");
                    JSONArray activeTrips = jsonNew.getJSONArray("driver_docs");
                    JSONObject object = null;
                    docType = new String[activeTrips.length()];
                    reference_number = new String[activeTrips.length()];
                    description = new String[activeTrips.length()];
                    image_name = new String[activeTrips.length()];
                    for (int i = 0; i < activeTrips.length(); i++ )
                    {
                        object = activeTrips.getJSONObject(i);
                        //tripId[i] = idObject.getString("trip_id");
                        //trip_id_display[i] = object.getString("trip_id_display");
                        //end_trip[i] = object.getString("end_trip");
                        //total_miles[i] = object.getString("total_miles");
                        Model model = new Model();
                        model.setDocType(object.getString("type"));
                        model.setReference_number(object.getString("reference_number"));
                        model.setDescription(object.getString("description"));
                        model.setImage_name(object.getString("image_name"));
                        listNew.add(model);
                    }
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }

                if (!listNew.isEmpty())
                {
                    adapter = new DriverDocumentsAdapter(listNew, DriverDocumentsActivity.this, img_base_url);
                    myListview.setAdapter(adapter);
                }
                else
                {
                    Toast.makeText(DriverDocumentsActivity.this, "You haven't uploaded any documents ", Toast.LENGTH_LONG).show();
                }


            }
            super.onPostExecute(getResponse);
        }
    }



    public void callFunctionInDriverStatusActivity(String tripId, String tripMiles)
    {
        DriverStatusActivity driverStatusActivity = new DriverStatusActivity();
        driverStatusActivity.updateTripIdAndTripMiles(DriverDocumentsActivity.this, tripId, tripMiles);
    }


}

