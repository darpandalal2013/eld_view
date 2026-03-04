package com.the_tms.ui.adapter;

import android.content.Context;
import androidx.fragment.app.FragmentActivity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.the_tms.models.Unlogs.AssignedUnLogsModel;
import com.the_tms.ui.activity.CheckForUnidentifiedLogsByAdmin;
import com.the_tms.ui.activity.CustomApplication;
import com.tms.R;

import java.util.ArrayList;

import static com.the_tms.ui.activity.CheckForUnidentifiedLogsByAdmin.CalculateTimeDurationForlistToShow;

/**
 * Created by Bhargav on 8/14/2017.
 */

public class UnidentifiedAssignedLogsAdapter extends BaseAdapter {

    private Context context;
    FragmentActivity activity;
    public ArrayList<AssignedUnLogsModel> uLogslist = new ArrayList<>();

    public UnidentifiedLogsByAdminInterface getUnInterface() {
        return unInterface;
    }

    public void setUnInterface(UnidentifiedLogsByAdminInterface unInterface) {
        this.unInterface = unInterface;
    }

    public UnidentifiedLogsByAdminInterface unInterface;
    public UnidentifiedAssignedLogsAdapter(ArrayList<AssignedUnLogsModel> list, Context context) {
        this.uLogslist = list;
        this.context = context;
    }



    @Override
    public int getItemViewType(int position) {

        return position;
    }

    @Override
    public int getCount() {
        return uLogslist.size();
    }

    @Override
    public Object getItem(int position) {
        return uLogslist.get(position);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
         ViewHolder holder ;

        if (convertView == null) {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.list_item_unidentified_logs_layout, null, true);


            holder.tvDriverid = (TextView) convertView.findViewById(R.id.txt_driverid_un);
            holder.tvStartTime = (TextView) convertView.findViewById(R.id.txt_start_time_un);
            holder.tvEndTime = (TextView) convertView.findViewById(R.id.txt_end_time_un);
            holder.tvState = (TextView) convertView.findViewById(R.id.txt_state);
            holder.tvCity = (TextView) convertView.findViewById(R.id.txt_city);
            holder.tvOdo = (TextView) convertView.findViewById(R.id.txt_odo);
            holder.btn_accept = (Button) convertView.findViewById(R.id.btn_accept_un);
            holder.btn_decline = (Button) convertView.findViewById(R.id.btn_decline_un);

            convertView.setTag(holder);
        } else {
     //        the getTag returns the viewHolder object set as a tag to the view
            holder = (ViewHolder) convertView.getTag();
        }

        AssignedUnLogsModel dsm=uLogslist.get(position);

        if(dsm!=null)
        {


            if(!uLogslist.get(position).getStartTime().equals("")) {
                String durationStr = CalculateTimeDurationForlistToShow(uLogslist.get(position).getStartTime(), uLogslist.get(position).getEndTime());
                holder.tvDriverid.setText("" + durationStr);
                holder.tvStartTime.setText("" + uLogslist.get(position).getStartTime());
                holder.tvEndTime.setText("" + uLogslist.get(position).getEndTime());
                holder.tvCity.setText(uLogslist.get(position).getStartCity() + "  ->  " + uLogslist.get(position).getStartCity());
                holder.tvState.setText(uLogslist.get(position).getStartState() + "  ->  " + uLogslist.get(position).getEndState());
                holder.tvOdo.setText(uLogslist.get(position).getStartOdometer() + "  ->  " + uLogslist.get(position).getEndOdometer());
            }

              }else{

        }

        holder.btn_accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AssignedUnLogsModel dsmm=uLogslist.get(position);
                setUnInterface(unInterface);
                if(unInterface!=null) {
                    unInterface.getAssignedUnLogsModel(dsmm);
                    uLogslist.remove(position);
                    UnidentifiedAssignedLogsAdapter.this.notifyDataSetChanged();
                }


            }
        });

        holder.btn_decline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                // write code to upload this logs to server; with unidentified log api in custom App class
                AssignedUnLogsModel dsmm=uLogslist.get(position);
                Log.e("TAG","hello unideiftied logs =   "+dsmm.toString());
                CustomApplication.getInstance().addUnidentifiedRecordToBulk(Integer.valueOf(dsmm.getRecord_id()));
                // send id and get that record and upload
                uLogslist.remove(position);
                UnidentifiedAssignedLogsAdapter.this.notifyDataSetChanged();
                if(uLogslist.isEmpty())
                {
                    ((CheckForUnidentifiedLogsByAdmin)context).finish();
                }


            }
        });

        return convertView;
    }


    public class ViewHolder {

        public Button btn_accept, btn_decline;
        public TextView tvDriverid, tvStartTime, tvEndTime, tvState, tvCity,tvOdo;

    }
}
