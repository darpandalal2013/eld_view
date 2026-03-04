package com.the_tms.ui.adapter;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;


import com.the_tms.ui.activity.CheckForEditedStatusByAdminActivity;
import com.the_tms.ui.activity.CheckForUnidentifiedLogsByAdmin;
import com.the_tms.ui.viewmodel.DriverStatusModel;
import com.tms.R;

import java.util.ArrayList;

/**
 * Created by Jimit on 6/7/2017.
 */

public class DriverAdapter extends BaseAdapter {


    private Context context;
    Activity activity;
    public ArrayList<DriverStatusModel> driverStatuslist = new ArrayList<DriverStatusModel>();
    public EditLogsByAdminInterface eldi;

    public EditLogsByAdminInterface getEldi() {
        return eldi;
    }

    public void setEldi(EditLogsByAdminInterface eldi) {
        this.eldi = eldi;
    }

    public DriverAdapter(ArrayList<DriverStatusModel> list, Context context) {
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
            convertView = inflater.inflate(R.layout.list_item_view, null, true);


            holder.tvDriverid = (TextView) convertView.findViewById(R.id.txt_driverid);
            holder.tvStartTime = (TextView) convertView.findViewById(R.id.txt_start_time);
            holder.tvEndTime = (TextView) convertView.findViewById(R.id.txt_end_time);
            holder.tvPrevStatus = (TextView) convertView.findViewById(R.id.txt_prev_status);
            holder.tvNewStatus = (TextView) convertView.findViewById(R.id.txt_new_status);
            holder.btn_accept = (Button) convertView.findViewById(R.id.btn_accept);
            holder.btn_decline = (Button) convertView.findViewById(R.id.btn_decline);

            convertView.setTag(holder);
        } else {
            // the getTag returns the viewHolder object set as a tag to the view
            holder = (ViewHolder) convertView.getTag();
        }

        DriverStatusModel dsm=driverStatuslist.get(position);

        if(dsm!=null)
        {
            holder.tvDriverid.setText(driverStatuslist.get(position).getDriverId());
            holder.tvStartTime.setText(driverStatuslist.get(position).getStartTime());
            holder.tvEndTime.setText(driverStatuslist.get(position).getEndTime());
            holder.tvPrevStatus.setText(driverStatuslist.get(position).getPrevStatus());
            holder.tvNewStatus.setText(driverStatuslist.get(position).getNewStaus());
        }else{

        }

        holder.btn_accept.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                DriverStatusModel statusModel=  driverStatuslist.get(position);
                setEldi(eldi);
                if(eldi!=null)
                {
                    eldi.getDriverStatusModel(statusModel ,1);
                }

                //setEldi(eldi);
                //Log.e("my Driver","position =="+position+"  data=="+statusModel.toString());
                //((CheckForEditedStatusByAdminActivity)context).finish();
                //check date and time
                // String date=
            }
        });

        holder.btn_decline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DriverStatusModel statusModel=  driverStatuslist.get(position);
                setEldi(eldi);
                if(eldi!=null) {
                    eldi.getDriverStatusModel(statusModel ,2);
                }

                driverStatuslist.remove(position);
                DriverAdapter.this.notifyDataSetChanged();
                if(driverStatuslist.isEmpty()){
                    ((CheckForEditedStatusByAdminActivity)context).finish();
                }
                Log.e("my Driver","position =="+position+"  data=="+statusModel.toString());



            }
        });

        return convertView;
    }

    private class ViewHolder {

        protected Button btn_accept, btn_decline;
        private TextView tvDriverid, tvStartTime, tvEndTime, tvPrevStatus, tvNewStatus;

    }
}
