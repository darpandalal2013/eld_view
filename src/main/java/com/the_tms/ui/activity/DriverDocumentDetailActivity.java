package com.the_tms.ui.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ImageView;
import android.widget.TextView;

import com.squareup.picasso.Picasso;
import com.tms.R;

/**
 * Created by Amlan on 26-Dec-17.
 */

public class DriverDocumentDetailActivity extends AppCompatActivity
{
    TextView edtDocType, edtRefNumber, edtDesc;
    ImageView imagePreview;


    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.driver_document_detail_activity);

        String docType = "", refNumber = "",descText = "",imageUrl = "";

        docType = getIntent().getStringExtra("docType");
        refNumber = getIntent().getStringExtra("refNumber");
        descText = getIntent().getStringExtra("descText");
        imageUrl = getIntent().getStringExtra("imageUrl");

        edtDocType = (TextView)findViewById(R.id.edtDocType);
        edtRefNumber = (TextView)findViewById(R.id.edtRefNumber);
        edtDesc = (TextView)findViewById(R.id.edtDesc);
        imagePreview = (ImageView)findViewById(R.id.imagePreview);

        edtDocType.setText(docType);
        edtRefNumber.setText(refNumber);
        edtDesc.setText(descText);
        Picasso.with(DriverDocumentDetailActivity.this).load(imageUrl).into(imagePreview);
    }
}
