package com.the_tms.ui.adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RelativeLayout;

import com.the_tms.ui.custom.CustomTextView;
import com.tms.R;
import com.the_tms.models.Model;
import com.the_tms.ui.activity.EditStatusActivity;

import java.util.ArrayList;
import java.util.regex.Pattern;

/**
 * Created by Amlan on 4/22/2017.
 */

public class EditLogsAdapter extends ArrayAdapter<Model>
{
    private Activity mContext;
    LayoutInflater inflater;
    private ArrayList<Model> mList;
    int i =18;


    public EditLogsAdapter(Activity ctx, int resource, ArrayList<Model> models)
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
            convertView = inflater.inflate(R.layout.edit_logs_list_view_adapter, parent, false);

            mHolder.status = (CustomTextView) convertView.findViewById(R.id.status);
            mHolder.startTime = (CustomTextView)convertView.findViewById(R.id.startTime);
            mHolder.totalTime = (CustomTextView)convertView.findViewById(R.id.totalTime);
            mHolder.relativeLayout = (RelativeLayout) convertView.findViewById(R.id.relativeLayout);

            convertView.setTag(mHolder);
        }

        final ViewHolder holder = (ViewHolder)convertView.getTag();
        holder.status.setText(mList.get(position).getStatus());
        holder.startTime.setText(mList.get(position).getStartTime()+" - "+mList.get(position).getEndTime());
        long diff = mList.get(position).getDifferenceInMinutes();
        long hours = diff/60%24;
        long minutes = diff%60;
        holder.totalTime.setText(hours +" hr : "+ minutes+" min");
        holder.relativeLayout.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                System.out.println("Time --> "+mList.get(position).getStartTime() +" - "+mList.get(position).getEndTime());
                /*if (mList.get(position).getStatus().equals("D")) //Uncomment
                {
                    Toast.makeText(mContext, "You cannot Edit a Driving Status", Toast.LENGTH_SHORT).show();
                }
                else*/
                {
                    //To be implemented later
                    String startTimeTmp = mList.get(position).getStartTime();
                    String[] startTimeParts = startTimeTmp.split(Pattern.quote("."));
                    int startTimePartOne = Integer.valueOf(startTimeParts[0]);
                    int startTimePartTwo = Integer.valueOf(startTimeParts[1]);

                    String endTimeTmp = mList.get(position).getEndTime();
                    String[] endTimeParts = endTimeTmp.split(Pattern.quote("."));
                    int endTimePartOne = Integer.valueOf(endTimeParts[0]);
                    int endTimePartTwo = Integer.valueOf(endTimeParts[1]);
                    //To be implemented later

                    float startTime = Float.valueOf(mList.get(position).getStartTime());
                    float endTime = Float.valueOf(mList.get(position).getEndTime());

                    int start_Time = (startTimePartOne*60)+startTimePartTwo;
                    int end_Time = (endTimePartOne*60)+endTimePartTwo;

                    ((EditStatusActivity)mContext).NextActivity(start_Time, end_Time, startTime, endTime);
                }
            }
        });

        return convertView;
    }

    static class ViewHolder
    {
        CustomTextView status, startTime, totalTime;
        RelativeLayout relativeLayout;
    }
}