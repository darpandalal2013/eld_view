package com.the_tms.ui.adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.the_tms.models.Model;
import com.the_tms.ui.custom.CustomTextView;
import com.tms.R;
import com.the_tms.ui.activity.ViewLogActivity;

import java.util.ArrayList;

/**
 * Created by Creative Mantra
 */

public class LogsAdapter extends ArrayAdapter<Model>
{
    private Activity mContext;
    LayoutInflater inflater;
    private ArrayList<Model> mList;
    private int selectedPosition = -1;


    public LogsAdapter(Activity ctx, int resource, ArrayList<Model> models)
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
            convertView = inflater.inflate(R.layout.row_layout_logs, parent, false);

            mHolder.llLogs = (LinearLayout)convertView.findViewById(R.id.llLogs);
            mHolder.cbDateTime = (CustomTextView) convertView.findViewById(R.id.cbDateTime);
            mHolder.txtHours = (CustomTextView)convertView.findViewById(R.id.txtHours);
            mHolder.warningSign = (ImageView)convertView.findViewById(R.id.warningSign);

            convertView.setTag(mHolder);
        }

        final ViewHolder holder = (ViewHolder)convertView.getTag();
        holder.cbDateTime.setText(mList.get(position).getDate());
        holder.txtHours.setText(mList.get(position).getHours());
        holder.warningSign.setBackgroundResource(mList.get(position).getResId());
        holder.llLogs.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {

            }
        });

        holder.cbDateTime.setTag(position);
        holder.cbDateTime.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                ((ViewLogActivity)mContext).NextActivity(mList.get(position).getDate());
            }
        });
        return convertView;
    }

    static class ViewHolder
    {
        CustomTextView cbDateTime;
        CustomTextView txtHours;
        ImageView warningSign;
        LinearLayout llLogs;
    }
}
