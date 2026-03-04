package com.the_tms.ui.adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import com.the_tms.models.Model;
import com.the_tms.ui.custom.CustomTextView;
import com.tms.R;

import java.util.ArrayList;

/**
 * Created by Amlan on 3/7/2017.
 */

public class DriverLogDetailPageAdapter extends ArrayAdapter<Model>
{
    private Activity mContext;
    LayoutInflater inflater;
    private ArrayList<Model> mList;
    private int selectedPosition = -1;


    public DriverLogDetailPageAdapter(Activity ctx, int resource, ArrayList<Model> models)
    {
        super(ctx, resource, models);
        this.mContext = ctx;
        inflater = mContext.getLayoutInflater();
        this.mList = models;
    }

    @Override
    public int getCount()
    {
        return mList.size();
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent)
    {
        final int posTmp = position;
        if (convertView == null)
        {
            ViewHolder mHolder = new ViewHolder();
            convertView = inflater.inflate(R.layout.driver_log_detail_page_adapter, parent, false);

            mHolder.txtCbDataOfLog = (CustomTextView)convertView.findViewById(R.id.txtCbDataOfLog);
            mHolder.txtDateOfLogLocation = (CustomTextView)convertView.findViewById(R.id.txtDateOfLogLocation);
            mHolder.txtOdoMeter = (CustomTextView)convertView.findViewById(R.id.txtOdoMeter);
            mHolder.txtEngineHRS = (CustomTextView)convertView.findViewById(R.id.txtEngineHRS);
            mHolder.eventTypeStatus = (CustomTextView)convertView.findViewById(R.id.eventTypeStatus);
            //mHolder.warningSign = (ImageView) convertView.findViewById(R.id.warningSign);
            mHolder.txtExemptions = (CustomTextView)convertView.findViewById(R.id.txtExemptions);
            mHolder.txtErrors = (CustomTextView)convertView.findViewById(R.id.txtErrors);

            convertView.setTag(mHolder);
        }

        final ViewHolder holder = (ViewHolder)convertView.getTag();

        holder.txtCbDataOfLog.setText("Time:-  "+mList.get(position).getTime());
        holder.txtDateOfLogLocation.setText("Location:-  "+mList.get(position).getCity()+", "+mList.get(position).getState());
        holder.txtOdoMeter.setText("Odometer:-  "+mList.get(position).getOdometer_reading());
        holder.txtEngineHRS.setText("Engine Hours:-  "+mList.get(position).getEngine_hrs());
        holder.eventTypeStatus.setText("Event Type Status:-  "+mList.get(position).getDriverStatus());
        //holder.warningSign.setBackgroundResource(mList.get(position).getResId());
        holder.txtErrors.setText("Errors:- "+mList.get(position).getHosErrors());
        holder.txtExemptions.setText("Exemptions:- "+mList.get(position).getExemptions());

        return convertView;
    }



    static class ViewHolder
    {
        CustomTextView txtCbDataOfLog, txtDateOfLogLocation, txtOdoMeter, txtEngineHRS, eventTypeStatus, txtExemptions, txtErrors;
        //ImageView warningSign;
    }
}