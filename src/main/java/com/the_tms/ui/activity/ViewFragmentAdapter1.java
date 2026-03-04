package com.the_tms.ui.activity;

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
 * Created by Amlan on 6/1/2017.
 */

public class ViewFragmentAdapter1 extends ArrayAdapter<Model>
{
    private Activity mContext;
    LayoutInflater inflater;
    private ArrayList<Model> mList;


    public ViewFragmentAdapter1(Activity ctx, int resource, ArrayList<Model> models)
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
            convertView = inflater.inflate(R.layout.view_fragment_adapter, parent, false);

            mHolder.partName = (CustomTextView)convertView.findViewById(R.id.partName);
            mHolder.defectDescription = (CustomTextView)convertView.findViewById(R.id.defectDescription);

            convertView.setTag(mHolder);
        }

        final ViewHolder holder = (ViewHolder)convertView.getTag();
        holder.partName.setText(mList.get(position).getPartName() +" | "+mList.get(position).getDefectDescription());
        //holder.defectDescription.setText(mList.get(position).getDefectDescription());
        return convertView;
    }



    static class ViewHolder
    {
        CustomTextView partName, defectDescription;
    }
}