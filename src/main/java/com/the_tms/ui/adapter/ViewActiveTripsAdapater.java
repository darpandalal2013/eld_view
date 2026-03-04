package com.the_tms.ui.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.the_tms.models.Model;
import com.the_tms.ui.activity.ViewActiveTripsActivity;
import com.tms.R;

import java.util.ArrayList;

/**
 * Created by Amlan on 8/9/2017.
 */

public class ViewActiveTripsAdapater extends BaseAdapter
{
    private Context context;
    Activity activity;
    public ArrayList<Model> driverStatuslist = new ArrayList<Model>();

    public ViewActiveTripsAdapater(ArrayList<Model> list, Context context)
    {
        this.driverStatuslist = list;
        this.context = context;
    }

    @Override
    public int getViewTypeCount() {
        return getCount();
    }

    @Override
    public int getItemViewType(int position) {

        return position;
    }

    @Override
    public int getCount() {
        return driverStatuslist.size();
    }

    @Override
    public Object getItem(int position) {
        return driverStatuslist.get(position);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }


    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        final ViewHolder holder;

        if (convertView == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.view_active_trips_adapter, null, true);

            holder.txt_totalMilesCovered = (TextView) convertView.findViewById(R.id.txt_totalMilesCovered);
            holder.txt_displayTripId = (TextView) convertView.findViewById(R.id.txt_displayTripId);
            holder.continueBtn = (Button) convertView.findViewById(R.id.continueBtn);

            convertView.setTag(holder);
        }
        else
        {
            // the getTag returns the viewHolder object set as a tag to the view
            holder = (ViewHolder) convertView.getTag();
        }

        Model dsm = driverStatuslist.get(position);

        if(dsm!=null)
        {
            holder.txt_totalMilesCovered.setText(driverStatuslist.get(position).getTotalMiles());
            holder.txt_displayTripId.setText(driverStatuslist.get(position).getDisplayTripId());
        }
        else
        {
        }

        holder.continueBtn.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                Toast.makeText(context, "Total Miles --> "+driverStatuslist.get(position).getTotalMiles()
                                +" display trip id "+driverStatuslist.get(position).getDisplayTripId()
                        , Toast.LENGTH_LONG).show();

                ((ViewActiveTripsActivity)context).callFunctionInDriverStatusActivity(
                        driverStatuslist.get(position).getTripId()+"|"+driverStatuslist.get(position).getDisplayTripId(),
                        driverStatuslist.get(position).getTotalMiles());
            }
        });

        return convertView;
    }

    private class ViewHolder
    {
        protected Button continueBtn;
        private TextView txt_displayTripId, txt_totalMilesCovered;
    }
}
