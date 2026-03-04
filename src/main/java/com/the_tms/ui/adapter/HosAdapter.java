package com.the_tms.ui.adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;

import com.the_tms.models.Model;
import com.the_tms.ui.custom.CustomTextView;
import com.tms.R;

import java.util.ArrayList;

/**
 * Created by Creative Mantra
 */

public class HosAdapter extends ArrayAdapter<Model>
{
    private Activity mContext;
    LayoutInflater inflater;
    private ArrayList<Model> mList;
    private int selectedPosition = -1;


    public HosAdapter(Activity ctx, int resource, ArrayList<Model> models)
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
            convertView = inflater.inflate(R.layout.row_layout_date_of_log, parent, false);

            mHolder.llLogs = (LinearLayout)convertView.findViewById(R.id.llLogs);
            mHolder.txtDateOfLogLocation = (CustomTextView) convertView.findViewById(R.id.txtDateOfLogLocation);
            mHolder.txtDateOfLogActivity = (CustomTextView)convertView.findViewById(R.id.txtDateOfLogActivity);
            mHolder.txtErrors = (CustomTextView)convertView.findViewById(R.id.txtErrors);

            convertView.setTag(mHolder);
        }

        final ViewHolder holder = (ViewHolder)convertView.getTag();
        holder.txtDateOfLogLocation.setText("Location:-  "+mList.get(position).getCity()+" "+mList.get(position).getState());
        holder.txtDateOfLogActivity.setText("Event Type Status:-  "+mList.get(position).getDriverStatus());
        holder.txtErrors.setText("Errors: - "+mList.get(position).getHosErrors());
        holder.llLogs.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {

            }
        });

        return convertView;
    }

    static class ViewHolder
    {
        CustomTextView txtDateOfLogLocation;
        CustomTextView txtDateOfLogActivity;
        CustomTextView txtErrors;
        LinearLayout llLogs;
    }
}

