package com.the_tms.ui.adapter;

/**
 * Created by Amlan on 22-Dec-17.
 */
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.squareup.picasso.Picasso;
import com.the_tms.models.Model;
import com.the_tms.ui.activity.DriverDocumentDetailActivity;
import com.tms.R;

import java.util.ArrayList;

public class DriverDocumentsAdapter extends BaseAdapter
{
    private Context context;
    Activity activity;
    String imgUrlConstant;
    public ArrayList<Model> driverDocslist = new ArrayList<Model>();

    public DriverDocumentsAdapter(ArrayList<Model> list, Context context, String imgUrlConstant)
    {
        this.driverDocslist = list;
        this.context = context;
        this.imgUrlConstant = imgUrlConstant;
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
        return driverDocslist.size();
    }

    @Override
    public Object getItem(int position) {
        return driverDocslist.get(position);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }


    @Override
    public View getView(final int position, View convertView, ViewGroup parent)
    {
        final ViewHolder holder;

        if (convertView == null)
        {
            holder = new ViewHolder();
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.driver_documents_adapter, null, true);

            holder.docType = (TextView) convertView.findViewById(R.id.docType);
            holder.refNumber = (TextView) convertView.findViewById(R.id.refNumber);
            holder.descText = (TextView) convertView.findViewById(R.id.descText);
            holder.docThumbnail = (ImageView)convertView.findViewById(R.id.docThumbnail);
            holder.linearLayout = (LinearLayout)convertView.findViewById(R.id.linearLayout);
            //holder.continueBtn = (Button) convertView.findViewById(R.id.continueBtn);

            convertView.setTag(holder);
        }
        else
        {
            // the getTag returns the viewHolder object set as a tag to the view
            holder = (ViewHolder) convertView.getTag();
        }

        Model dsm = driverDocslist.get(position);

        if(dsm!=null)
        {
            holder.docType.setText(driverDocslist.get(position).getDocType());
            holder.refNumber.setText(driverDocslist.get(position).getReference_number());
            holder.descText.setText(driverDocslist.get(position).getDescription());
            Picasso.with(context).load(imgUrlConstant+driverDocslist.get(position).getImage_name()).resize(60, 60)
                    .centerInside().into(holder.docThumbnail);
        }
        else
        {
        }

        holder.linearLayout.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
           /*((DriverDocumentsActivity)context).callFunctionInDriverStatusActivity(
                        driverDocslist.get(position).getTripId()+"|"+driverDocslist.get(position).getDisplayTripId(),
                        driverDocslist.get(position).getTotalMiles());*/

                Intent intent = new Intent(context, DriverDocumentDetailActivity.class);
                intent.putExtra("docType",driverDocslist.get(position).getDocType());
                intent.putExtra("refNumber",driverDocslist.get(position).getReference_number());
                intent.putExtra("descText",driverDocslist.get(position).getDescription());
                intent.putExtra("imageUrl",imgUrlConstant+driverDocslist.get(position).getImage_name());
                context.startActivity(intent);
            }
        });

        return convertView;
    }

    private class ViewHolder
    {
        //Button continueBtn;
        TextView docType, refNumber, descText;
        ImageView docThumbnail;
        LinearLayout linearLayout;
    }
}