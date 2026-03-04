package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import androidx.annotation.NonNull;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.afollestad.materialdialogs.MaterialDialog;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IAxisValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.itextpdf.license.LicenseKey;
import com.itextpdf.text.BadElementException;
import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorker;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import com.itextpdf.tool.xml.css.CssFile;
import com.itextpdf.tool.xml.css.StyleAttrCSSResolver;
import com.itextpdf.tool.xml.html.Tags;
import com.itextpdf.tool.xml.parser.XMLParser;
import com.itextpdf.tool.xml.pipeline.css.CSSResolver;
import com.itextpdf.tool.xml.pipeline.css.CssResolverPipeline;
import com.itextpdf.tool.xml.pipeline.end.PdfWriterPipeline;
import com.itextpdf.tool.xml.pipeline.html.AbstractImageProvider;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipelineContext;
import com.itextpdf.text.pdf.codec.Base64;

import com.opencsv.CSVWriter;
import com.the_tms.models.CSVdataModel.CMVlistModel;
import com.the_tms.models.CSVdataModel.CsvDataModel;
import com.the_tms.models.CSVdataModel.ELDEventAnnotationsCommentsModel;
import com.the_tms.models.CSVdataModel.ELDeventListModel;
import com.the_tms.models.CSVdataModel.EldLoginLogoutReport;
import com.the_tms.models.CSVdataModel.FormMannerReocrds;
import com.the_tms.models.CSVdataModel.UnidentifiedRecordModelCsv;
import com.the_tms.models.CSVdataModel.UserListModel;
import com.the_tms.models.CSVdbModel.CSVEngineActivityDbmodel;
import com.the_tms.models.CSVdbModel.CSVLoginLogoutDBmodel;
import com.the_tms.models.CSVdbModel.CSVdbModel;
import com.the_tms.models.LocationInfoModel;
import com.the_tms.models.Model;
import com.the_tms.models.TotalTimeForPDFmodel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDataModel;
import com.the_tms.models.UnIdentifiedRecordModel.UnidentifiedDbModel;
import com.the_tms.utils.ConversionHelper;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.the_tms.utils.TMSConstant;
import com.tms.R;
import com.victor.loading.rotate.RotateLoading;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.ui.base.BaseActivity.driverTimeZone;

import static com.the_tms.utils.TMSConstant.UploadPdfAPI;
import static com.the_tms.ui.activity.CustomApplication.offlineDateTime;
import static com.the_tms.utils.TMSConstant.UploadPdfDocumentAPI;

public class PdfViewActivity extends Activity implements View.OnClickListener, OnChartValueSelectedListener
{
    long drivingHourDiff, totalDrivingHours = 0, longestDrivingHours = 0,
            totalOnDutyHours = 0, totalOffDutyHours = 0;
    long sleeperBerthDiff, longestSleeperBerthHour = 0, breakHours = 0, longestOffDutyHour = 0, thirtyFourHourRestart = 0;
    long longestOffDutyHourForSingleShift = 0, longestSleeperBerthHourForSingleShift = 0;
    long TotalOnDuty = 0, TotalSleepBerth = 0, TotalThirtyMinuteBreak = 0, TotalDriving = 0, TotalOffDuty = 0;
    Date startingTime = null, endingTime = null;

    String totalOffdutyValue="0.0", totalondutyvalue="0.0",totaldrivingvalue="0.0",totalsleeperbirthvalue="0.0";
    RotateLoading loading;
    String currentDate = "", dbFormattedDate;
    public static LineChart mChart;
    String[] status = new String[] {"On Duty", "Driving", "Sleeper", "Off Duty", ""};
    String[] time = new String[] {"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "N", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"};
    IAxisValueFormatter formatter;
    IAxisValueFormatter yAxisFormatter;
    Context context;
    static String trailer_no,tractor_no, trailer_id, tractor_id, driver_name, vin_number , exempt_driver_status, start_engine_HRS, end_engine_HRS, current_location,
            us_dot,driver_id, driver_license, license_state, time_zone, co_driver_name, co_driver_id, carrier_name, start_odometer,
            end_odometer, miles_today, origin, signature, eldMalfunctionId, eldId ,trip_id ,trip_start_time ,formamnner_start_date;
    public  ArrayList<TotalTimeForPDFmodel> timeObjList=new ArrayList<>();
    String formAndMannerRecordID="";
    Document document;
    File pdfFolder;
    File myFile;
    PdfWriter writer;
    Bitmap graphBitMap;
    Bitmap [] bitmapArray = new Bitmap[8];
    int count = 0;
    String purpose = "";
    String msg = "", result = "";
    public String authDataValue = "";
    List<UserListModel> umlist=new ArrayList<>();
    List<CMVlistModel> cmvlist=new ArrayList<>();
    List<ELDeventListModel> eldEventlist=new ArrayList<>();
    List<ELDEventAnnotationsCommentsModel> eldCommentsList= new ArrayList<>();
    List<EldLoginLogoutReport> eldLoginLogoutReportList= new ArrayList<>();
    List<CSVLoginLogoutDBmodel> eldLoginLogoutAllReportList= new ArrayList<>();
    List<UnidentifiedRecordModelCsv> unRecordListForCsv= new ArrayList<>();
    List<CSVEngineActivityDbmodel> eldEngineAllReportList= new ArrayList<>();
    List<FormMannerReocrds> formmannerRecordsList= new ArrayList<>();
    LocationInfoModel locmodel1;
    File mycsFile;
    public static int authCallcounter=0;
    Gson gson = new Gson();
    int seqVal=0;
    public StringBuilder webbuilder = new StringBuilder();
    String MyFileName;
    ArrayList<Model> listViewModelsofloginEnginandLogs = new ArrayList<Model>();
    String formAndMannerIdForSelectedDateCopy = "1";
    Hashtable hashtable = new Hashtable();
    public String EnteredComments="Inspection";
    public String choice;
    private int sequenceCounter=1;
    public long previousEngineHours=0;
    int counter = 0;
    LineDataSet[] sets;
    ArrayList<ILineDataSet> dataSets = new ArrayList<ILineDataSet>();
    ArrayList<Entry> valuesAgEx = new ArrayList<Entry>();
    ArrayList<Entry> values = new ArrayList<Entry>();

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_view);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        context = this;
        currentDate = getIntent().getStringExtra("currentDate");
        dbFormattedDate = getIntent().getStringExtra("dbFormattedDate");

        purpose = getIntent().getStringExtra("purpose");
        authCallcounter=0;
        initView();
        locmodel1 = SaveSharedPreference.getLocationInfoModel(context);

        if ("view".equals(purpose))
        {
            loading = (RotateLoading)findViewById(R.id.rotateLoading);
            loading.start();
            RetrieveAllStatusesForGraph(this, currentDate);
            getAllTheDataFromFormAndMannerPDF(this, dbFormattedDate);
        }
        else if ("emailPdf".equals(purpose))
        {
            loading = (RotateLoading)findViewById(R.id.rotateLoading);
            loading.start();
            RetrieveAllStatusesForGraph(this, currentDate);
            getAllTheDataFromFormAndMannerPDF(this, dbFormattedDate);
        }
        else
        {

            DotInspectionModeDialogue dialog1 = new DotInspectionModeDialogue();
            dialog1.showDialog(PdfViewActivity.this, "Type");

            //   RetrieveAllStatusesForCSV(this, currentDate);
            //  getAllTheDataFromFormAndMannerCSV(this, dbFormattedDate);
        }

        //RetrieveAllStatusesForGraph(this, currentDate);
        //RetrieveAllStatusesForCSV(this, currentDate);

        //getAllTheDataFromFormAndMannerCSV(this, dbFormattedDate);
    }

    public void initView()
    {

        document = new Document();
        pdfFolder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "pdfdemo");
        if (!pdfFolder.exists())
        {
            pdfFolder.mkdir();
        }

        //Create time stamp
        Date date = new Date() ;
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(date);
        myFile = new File(pdfFolder + timeStamp + ".pdf");

        writer = null;
        try
        {
            writer = PdfWriter.getInstance(document, new FileOutputStream(myFile));
        }
        catch (DocumentException | FileNotFoundException e)
        {
            e.printStackTrace();
        }

        mChart = (LineChart) findViewById(R.id.chart1);
        mChart.setOnChartValueSelectedListener(this);
        mChart.setDrawGridBackground(false);
        mChart.getDescription().setEnabled(false);
        mChart.setHighlightPerDragEnabled(false);
        mChart.setHighlightPerTapEnabled(false);

        formatter = new IAxisValueFormatter()
        {
            @Override
            public String getFormattedValue(float value, AxisBase axis)
            {
                return status[(int) value];
            }
        };

        yAxisFormatter = new IAxisValueFormatter()
        {
            @Override
            public String getFormattedValue(float value, AxisBase axis)
            {
                return time[(int) value];
            }
        };



        YAxis yAxis = mChart.getAxisLeft();
        yAxis.setAxisMaximum(4);
        yAxis.setLabelCount(4);
        yAxis.setAxisMinimum(0f);
        //yAxis.enableGridDashedLine(10f, 10f, 2f);
        yAxis.setValueFormatter(formatter);

        XAxis xAxis = mChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        //xAxis.setGranularity(0.25f); // only intervals of 1 day
        xAxis.setLabelCount(96);
        xAxis.setAxisMinimum(0f);
        xAxis.setAxisMaximum(24);
        xAxis.enableGridDashedLine(10f, 10f, 2f);
        xAxis.setValueFormatter(yAxisFormatter);

        mChart.getAxisRight().setEnabled(false);
        //chart.getAxisLeft().setEnabled(false);


        if (mChart.getData() != null && mChart.getData().getDataSetCount() > 0)
        {
            mChart.getData().notifyDataChanged();
            mChart.notifyDataSetChanged();
        }
        else
        {
            // add an empty data object
            mChart.setData(new LineData());
            mChart.invalidate();
        }


    }

    public void RetrieveAllStatusesForGraph(Context context, String dateSelected)
    {
        values = new ArrayList<Entry>();
        if (count < 8)
        {
            DBLogs dblogs = new DBLogs(context);
            System.out.println("bh4 dateSelected --> "+dateSelected);
            final Cursor cursor = dblogs.getOnlySelectedDateRecordsNew2(dateSelected);

            int getCount = cursor.getCount();
            System.out.println("count --> "+getCount);
            int cnt = 1;
            if (cursor != null)
            {
                while (cursor.moveToNext())
                {
                    String idValue = cursor.getString(cursor.getColumnIndex("_id"));
                    String status = cursor.getString(cursor.getColumnIndex("status"));
                    String date = cursor.getString(cursor.getColumnIndex("start_date"));
                    String endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                    String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                    String endTime = cursor.getString(cursor.getColumnIndex("end_time"));


                    calculateHosForTotalValuesInPdf(idValue,status,date,endDate,startTime,endTime);
                    if (!date.equals(dateSelected) && cnt==1)
                    {
                        startTime = "00.00";
                    }
                    float tmpYAxis = 0.5f;
                    //{
                    if (status.equals("On Duty"))
                    {
                        tmpYAxis = 0.5f;
                        values.add(new Entry(Float.valueOf(startTime), 0.5f));
                        System.out.println("On Duty Start Time "+startTime+" End Time "+endTime);
                    }
                    else if (status.equals("Sleep Berth"))
                    {
                        tmpYAxis = 2.5f;
                        values.add(new Entry(Float.valueOf(startTime), 2.5f));
                        System.out.println("Sleep Berth Start Time "+startTime+" End Time "+endTime);
                    }
                    else if(status.equals("30 Minute Break"))
                    {
                        tmpYAxis = 3.5f;
                        values.add(new Entry(Float.valueOf(startTime), 3.5f));
                        System.out.println("30 Minute Break Start Time "+startTime+" End Time "+endTime);
                    }
                    else if (status.equals("Driving"))
                    {
                        tmpYAxis = 1.5f;
                        values.add(new Entry(Float.valueOf(startTime), 1.5f));
                        System.out.println("Driving Start Time "+startTime+" End Time "+endTime);
                    }
                    else if (status.equals("Off Duty"))
                    {
                        tmpYAxis = 3.5f;
                        values.add(new Entry(Float.valueOf(startTime), 3.5f));
                        System.out.println("Off Duty Start Time "+startTime+" End Time "+endTime);
                    }

                    else if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                            || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                            || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                    {
                        values.add(new Entry(Float.valueOf(startTime), tmpYAxis));
                        UpdateData();

                        tmpYAxis = 3.5f;
                        valuesAgEx.add(new Entry(Float.valueOf(startTime), 3.5f));
                        valuesAgEx.add(new Entry(Float.valueOf(endTime), 3.5f));
                        //System.out.println("34 HR Restart Start Time "+startTime+" End Time "+endTime);
                        //UpdateData();
                        UpdateAgExData();

                    }

                    else if (status.equals("34 HR Restart"))
                    {
                        tmpYAxis = 3.5f;
                        values.add(new Entry(Float.valueOf(startTime), 3.5f));
                        System.out.println("34 HR Restart Start Time "+startTime+" End Time "+endTime);
                    }

                    System.out.println("Count "+cnt+ " getCount "+getCount);
                    if (cnt == getCount)
                    {
                        if(!dateSelected.equals(GetCurrentDate()))
                        {
                            values.add(new Entry(23.59f, tmpYAxis));
                        }
                        else
                        {
                            values.add(new Entry(Float.valueOf(GetCurrentTimeStringFormat()), tmpYAxis));
                        }
                    }
                    cnt++;
                }
            }


            if(totalOnDutyHours!=0) {
                long val=0,remain=0;
                val= totalOnDutyHours / 60;
                remain=totalOnDutyHours % 60;
                totalondutyvalue =String.valueOf(val)+"."+String.valueOf(remain);

            }

            if(totalOffDutyHours!=0) {
                long val=0,remain=0;
                val=totalOffDutyHours / 60;
                remain=totalOffDutyHours % 60;
                totalOffdutyValue =String.valueOf(val)+"."+String.valueOf(remain);
            }
            if(totalDrivingHours!=0) {
                long val=0,remain=0;
                val=totalDrivingHours / 60;
                remain= totalDrivingHours % 60;
                totaldrivingvalue =String.valueOf(val)+"."+String.valueOf(remain);
            }
            if(TotalSleepBerth!=0) {
                long val=0,remain=0;
                val=TotalSleepBerth / 60;
                remain=TotalSleepBerth % 60;
                totalsleeperbirthvalue = String.valueOf(val)+"."+String.valueOf(remain);
            }

            TotalTimeForPDFmodel tpmf = new TotalTimeForPDFmodel();
            tpmf.setT_off_duty(String.valueOf(totalOffdutyValue));
            tpmf.setT_driving(String.valueOf(totaldrivingvalue));
            tpmf.setT_sleeperbirth(String.valueOf(totalsleeperbirthvalue));
            tpmf.setT_on_duty(String.valueOf(totalondutyvalue));

            timeObjList.add(tpmf);
            System.out.println("bh4 timeObjList="+timeObjList.toString());
            System.out.println("bh4 Total_offduty="+totalOffDutyHours);
            System.out.println("bh4 Total_onduty="+totalOnDutyHours);
            System.out.println("bh4 Total_DrivingHours="+totalDrivingHours);
            System.out.println("bh4 Total_SleepBerth="+TotalSleepBerth);

            clearAllvaribales();
            UpdateData();
            RemoveCircles(dateSelected);
            cursor.close();
            dblogs.close();
        }
        else
        {
            createPdf(context, currentDate, dbFormattedDate);
        }


    }

    public void RetrieveAllStatusesForCSV(Context context, String dateSelected)
    {
        values = new ArrayList<Entry>();
        if (count < 8)
        {
            DBLogs dblogs = new DBLogs(context);
            System.out.println("bh4 dateSelected --> "+dateSelected);
            final Cursor cursor = dblogs.getOnlySelectedDateRecordsNew2(dateSelected);

            int getCount = cursor.getCount();
            System.out.println("count --> "+getCount);
            int cnt = 1;
            if (cursor != null)
            {
                while (cursor.moveToNext())
                {
                    String idValue = cursor.getString(cursor.getColumnIndex("_id"));
                    String status = cursor.getString(cursor.getColumnIndex("status"));
                    String date = cursor.getString(cursor.getColumnIndex("start_date"));
                    String endDate = cursor.getString(cursor.getColumnIndex("end_date"));
                    String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                    String endTime = cursor.getString(cursor.getColumnIndex("end_time"));

                    calculateHosForTotalValuesInPdf(idValue,status,date,endDate,startTime,endTime);
                    if (!date.equals(dateSelected) && cnt==1)
                    {
                        startTime = "00.00";
                    }
                    float tmpYAxis = 0.5f;
                    //{
                    if (status.equals("On Duty"))
                    {
                        tmpYAxis = 0.5f;
                        values.add(new Entry(Float.valueOf(startTime), 0.5f));
                        System.out.println("On Duty Start Time "+startTime+" End Time "+endTime);
                    }
                    else if (status.equals("Sleep Berth"))
                    {
                        tmpYAxis = 2.5f;
                        values.add(new Entry(Float.valueOf(startTime), 2.5f));
                        System.out.println("Sleep Berth Start Time "+startTime+" End Time "+endTime);
                    }
                    else if(status.equals("30 Minute Break"))
                    {
                        tmpYAxis = 3.5f;
                        values.add(new Entry(Float.valueOf(startTime), 3.5f));
                        System.out.println("30 Minute Break Start Time "+startTime+" End Time "+endTime);
                    }
                    else if (status.equals("Driving"))
                    {
                        tmpYAxis = 1.5f;
                        values.add(new Entry(Float.valueOf(startTime), 1.5f));
                        System.out.println("Driving Start Time "+startTime+" End Time "+endTime);
                    }
                    else if (status.equals("Off Duty"))
                    {
                        tmpYAxis = 3.5f;
                        values.add(new Entry(Float.valueOf(startTime), 3.5f));
                        System.out.println("Off Duty Start Time "+startTime+" End Time "+endTime);
                    }

                    else if (status.equals("AGEx-Loading") || status.equals("AGEx-Unloading") || status.equals("AGEx-Fueling")
                            || status.equals("AGEx-Cargo Inspection") || status.equals("AGEx-Roadside Inspection")
                            || status.equals("Agricultural Exemption")|| status.equals("Authorized Personal Use"))
                    {
                        values.add(new Entry(Float.valueOf(startTime), tmpYAxis));
                        UpdateData();

                        tmpYAxis = 3.5f;
                        valuesAgEx.add(new Entry(Float.valueOf(startTime), 3.5f));
                        valuesAgEx.add(new Entry(Float.valueOf(endTime), 3.5f));
                        //System.out.println("34 HR Restart Start Time "+startTime+" End Time "+endTime);
                        //UpdateData();
                        UpdateAgExData();

                    }

                    else if (status.equals("34 HR Restart"))
                    {
                        tmpYAxis = 3.5f;
                        values.add(new Entry(Float.valueOf(startTime), 3.5f));
                        System.out.println("34 HR Restart Start Time "+startTime+" End Time "+endTime);
                    }

                    System.out.println("Count "+cnt+ " getCount "+getCount);
                    if (cnt == getCount)
                    {
                        if(!dateSelected.equals(GetCurrentDate()))
                        {
                            values.add(new Entry(23.59f, tmpYAxis));
                        }
                        else
                        {
                            values.add(new Entry(Float.valueOf(GetCurrentTimeStringFormat()), tmpYAxis));
                        }
                    }
                    cnt++;
                }
            }


            if(totalOnDutyHours!=0)
            {
                long val=0,remain=0;
                val= totalOnDutyHours / 60;
                remain=totalOnDutyHours % 60;
                totalondutyvalue =String.valueOf(val)+"."+String.valueOf(remain);

            }

            if(totalOffDutyHours!=0) {
                long val=0,remain=0;
                val=totalOffDutyHours / 60;
                remain=totalOffDutyHours % 60;
                totalOffdutyValue =String.valueOf(val)+"."+String.valueOf(remain);
            }
            if(totalDrivingHours!=0) {
                long val=0,remain=0;
                val=totalDrivingHours / 60;
                remain= totalDrivingHours % 60;
                totaldrivingvalue =String.valueOf(val)+"."+String.valueOf(remain);
            }
            if(TotalSleepBerth!=0) {
                long val=0,remain=0;
                val=TotalSleepBerth / 60;
                remain=TotalSleepBerth % 60;
                totalsleeperbirthvalue = String.valueOf(val)+"."+String.valueOf(remain);
            }

            TotalTimeForPDFmodel tpmf = new TotalTimeForPDFmodel();
            tpmf.setT_off_duty(String.valueOf(totalOffdutyValue));
            tpmf.setT_driving(String.valueOf(totaldrivingvalue));
            tpmf.setT_sleeperbirth(String.valueOf(totalsleeperbirthvalue));
            tpmf.setT_on_duty(String.valueOf(totalondutyvalue));

            timeObjList.add(tpmf);
            System.out.println("bh4 timeObjList="+timeObjList.toString());
            System.out.println("bh4 Total_offduty="+totalOffDutyHours);
            System.out.println("bh4 Total_onduty="+totalOnDutyHours);
            System.out.println("bh4 Total_DrivingHours="+totalDrivingHours);
            System.out.println("bh4 Total_SleepBerth="+TotalSleepBerth);

            clearAllvaribales();
            UpdateData();
            RemoveCircles(dateSelected);
            cursor.close();
            dblogs.close();
        }
        else
        {
            createCSV(context, currentDate, dbFormattedDate);
        }
    }

    public void createCSV(Context context, String dateSelected, String dbFormattedDate)
    {

        try
        {
            String ba1 = "";
            String ba3 = "";

            //StringBuilder sb = new StringBuilder();
            for (int i=0;i<8;i++)
            {

                if(i!=0)
                {
                    dbFormattedDate = getPreviousDateInDBFormat(dbFormattedDate);
                    getAllTheDataFromFormAndMannerCSV(context, dbFormattedDate);
                    dateSelected = getPreviousDate(dateSelected);
                    System.out.println("Selected date ----------------------------->"+dateSelected);
                }
//

                //TotalTimeForPDFmodel ttmf=timeObjList.get(i);
                DBLogs dblogs = new DBLogs(PdfViewActivity.this); // csv data n pdf data
                final Cursor cursor = dblogs.getLogsByStartDate(dateSelected);
                int getCount = cursor.getCount();
                System.out.println("Total Records ----------------------------->"+getCount);
                if (getCount == 0)
                {
                    cursor.close();
                    dblogs.close();
                    continue;
                }

                while (cursor.moveToNext()) // csv data
                {
                    String status = cursor.getString(cursor.getColumnIndex("status"));
                    String log_date = cursor.getString(cursor.getColumnIndex("start_date"));
                    String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                    String engineHours = cursor.getString(cursor.getColumnIndex("engine_hours"));
                    String odo_reading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                    String state = cursor.getString(cursor.getColumnIndex("state"));
                    String city = cursor.getString(cursor.getColumnIndex("city"));
                    String csvlogsData=cursor.getString(cursor.getColumnIndex("csv_data"));
                    String diffodo = cursor.getString(cursor.getColumnIndex("ododifference"));
                    String datetime1 = cursor.getString(cursor.getColumnIndex("date_time"));
                    String engineHourdiff = cursor.getString(cursor.getColumnIndex("engindifference"));
                    Log.e("TAG","LOGS csv data= "+csvlogsData);
                    //sb.append("<tr><td>"+startTime+"</td><td>"+city+","+state+"</td><td>"+odo_reading+"</td><td>"+engineHours+"</td><td>"+status+"</td><td>"+origin+"</td></tr>");

                    String rid=cursor.getString(cursor.getColumnIndex("_id"));
                    String startDate= cursor.getString(cursor.getColumnIndex("start_date"));


                    String inputPattern6 = "dd-MM-yyyy";
                    String outputPattern6 = "MMddyy";
                    SimpleDateFormat inputFormat6 = new SimpleDateFormat(inputPattern6);
                    SimpleDateFormat outputFormat6 = new SimpleDateFormat(outputPattern6);
                    inputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                    outputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                    Date dateConverted = null;
                    String dbFormattedDate2 = null;

                    try
                    {
                        dateConverted = inputFormat6.parse(startDate);
                        dbFormattedDate2 = outputFormat6.format(dateConverted);
                    }
                    catch (ParseException e)
                    {
                        e.printStackTrace();
                    }


                    String abc=startTime.replace(".", ":");
                    System.out.println("dd=="+abc);
                    String inputPattern1 = "HH:mm";
                    String outputPattern1 = "HHmmss";
                    SimpleDateFormat inputFormat1 = new SimpleDateFormat(inputPattern1);
                    SimpleDateFormat outputFormat1 = new SimpleDateFormat(outputPattern1);
                    inputFormat1.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                    outputFormat1.setTimeZone(TimeZone.getTimeZone(driverTimeZone));

                    Date time = null;
                    String formatteedtime = null;

                    try
                    {
                        dateConverted = inputFormat1.parse(abc);
                        formatteedtime = outputFormat1.format(dateConverted);
                    }
                    catch (ParseException e)
                    {
                        e.printStackTrace();
                    }
                    // is odo in table  is null
                    int odoint;
                    if(diffodo == null)
                    {
                         odoint =0;
                    }else {
                         odoint = (int) Double.parseDouble(diffodo);
                    }

                    if(odoint > 9999)
                    {
                        odoint=0;
                    }


                    // if engine hour difference is null ;
                    if(engineHourdiff == null)
                    {
                        engineHourdiff = "0.0";
                    }

                // engine hour difference
                    CSVdbModel cv= new CSVdbModel();
                    Type type = new TypeToken<CSVdbModel>() {}.getType();
                    cv = gson.fromJson(csvlogsData, type);


                    if(cv.getEventCode()!= null || cv.getEventType() != null )
                    {
                        if(cv.getEventCode().equals(""))
                        {
                            cv.setEventCode("1");
                        }
                        if(cv.getEventType().equals(""))
                        {
                            cv.setEventType("1");
                        }
                        if(cv.getR_latitude().equals(""))
                        {
                            cv.setR_latitude("0");
                        }
                        if(cv.getR_longitude().equals(""))
                        {
                            cv.setR_longitude("0");
                        }

                    }else {

                            //for sefty purpose if found null
                            cv.setEventCode("1");
                            cv.setEvent_record_origin("1");
                            cv.setEvent_record_status("1");
                            cv.setEventType("1");
                            cv.setMalfunction_indicator_status("0");
                            cv.setR_latitude("0");
                            cv.setData_dignostics_event_indicator_status("0");
                            cv.setR_longitude("0");

                    }


                    ELDeventListModel eldm=new ELDeventListModel();
                    eldm.setSequenceNo(""+rid);
                    eldm.setRecord_status(""+cv.getEvent_record_status());
                    eldm.setRecord_origin(""+cv.getEvent_record_origin());
                    eldm.setEventType(""+cv.getEventType());
                    eldm.setEventCode(""+cv.getEventCode());
                    eldm.setRecord_date(""+dbFormattedDate2);
                    eldm.setRecord_time(""+formatteedtime);
                    eldm.setVehicle_miles(""+odoint);
                    eldm.setEngine_hours(""+engineHourdiff);
                    eldm.setR_latitude(""+cv.getR_latitude());//? city state?
                    eldm.setR_longitude(""+cv.getR_longitude());// take latlong from logs tables after new column
                    eldm.setDistance("1");

                    String formAndMannerDateFormattedDate = getyyyyMMddFormatDate(dateSelected);
                    if(hashtable.get(formAndMannerDateFormattedDate) == null)
                    {
                        Log.e("TAG","Hashtable contains false := "+hashtable.toString() + "  Dateselected = "+formAndMannerDateFormattedDate);
                        eldm.setOrderNo_forCMV(formAndMannerIdForSelectedDateCopy);
                        eldm.setOrderNo_forOriginator(formAndMannerIdForSelectedDateCopy);
                    }else{
                        eldm.setOrderNo_forCMV(""+hashtable.get(formAndMannerDateFormattedDate));
                        eldm.setOrderNo_forOriginator(""+hashtable.get(formAndMannerDateFormattedDate));
                        formAndMannerIdForSelectedDateCopy=(""+hashtable.get(formAndMannerDateFormattedDate));
                        Log.e("TAG","Hashtable contains true := "+hashtable.toString() + "  Dateselected = "+formAndMannerDateFormattedDate);

                    }



                    eldm.setMalfunction_indicator_status("0");//?
                    eldm.setData_dignostics_event_indicator_status("0");//?
                    // eldm.setEvent_data_check_value("");//?
                    // eldm.setLineDataCheckValue("");//?
                    eldEventlist.add(eldm);

                    /////////////////////////////////////////////////////////////
                    //below part is for comments list :
                    // seqID , ELD user name of originator ,comments ,
                    //Date - YYMMDD , time =HHMMSS ,Drivers location description
                    //lineDataCheckValue .
                    //check if commnet is empty
                    if(cv.getComments()!=null)
                    {

                        if(!"".equals(cv.getComments()))
                        {
                           // Log.e("hello"," no comments found here"+rid);
                      //  }else{
                            Log.e("hello","  comments found here"+rid);
                            String locationDriver ;
                            ELDEventAnnotationsCommentsModel commentModel= new ELDEventAnnotationsCommentsModel();
                            commentModel.setSequenceNo(""+rid);
                            commentModel.setEldUserNameOFRecordOriginator(""+driver_name);
                            commentModel.setCommentOrAnnotationText(""+cv.getComments().toString());
                            commentModel.setEvent_date(""+dbFormattedDate2);
                            commentModel.setEvent_time(""+formatteedtime);
                            commentModel.setDriversLocationDescription(""+cv.getLocation_of_driver());

                            eldCommentsList.add(commentModel);
                        }
                    }
///////////////////////////////////////////////////////////////////////


                }
                cursor.close();
                dblogs.close();
                //sb.append("<tr><td>08:15:00</td> <td>Wilmington, IL</td> <td>0</td> <td>0</td> <td>On Duty Not Driving/Loading</td> <td>Wilmington, IL</td> </tr>");
                //sb.append("<tr><td>08:15:00</td> <td>Wilmington, IL</td> <td>0</td> <td>0</td> <td>On Duty Not Driving/Loading</td> <td>Wilmington, IL</td> </tr>");
                //sb.append("<tr><td>08:15:00</td> <td>Wilmington, IL</td> <td>0</td> <td>0</td> <td>On Duty Not Driving/Loading</td> <td>Wilmington, IL</td> </tr>");
                ////////////////////////////////////////////////////////////////
//                sb.append("</tbody>");
//                sb.append("</thead>");
//                sb.append("</table>");
//                sb.append("</td>");
//                sb.append("</tr>");
//
//                sb.append("<tr><td><img src=\"data:image/png;base64,"+ba3+"\" width=\"30%\"></img></td></tr>");
//                sb.append("</table>");

            }

//            String CSS = "table tr td{padding:10px;} body{font-family:\"arial\"} .info{color:#333333;font-weight:bold;} .info p{font-weight:normal;}";
//            CSS+="table thead th{padding:10px;background:#333333;color:#ffffff;text-transform:uppercase;} .inside-table tr:nth-child(even) td{background:#eeeeee;}";
//
//            LicenseKey.loadLicenseFile(getResources().getXml(R.xml.itextkey));
//            Uri uri=Uri.parse("android.resource://xml/itextkey.xml");
//            LicenseKey.loadLicenseFile(getResources().openRawResource(R.raw.itextkey));
//
//            CSSResolver cssResolver = new StyleAttrCSSResolver();
//            CssFile cssFile = XMLWorkerHelper.getCSS(new ByteArrayInputStream(CSS.getBytes()));
//            cssResolver.addCss(cssFile);
//
//            // HTML
//            HtmlPipelineContext htmlContext = new HtmlPipelineContext(null);
//            htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());
//            htmlContext.setImageProvider(new Base64ImageProvider());
//
//            // Pipelines
//            PdfWriterPipeline pdf = new PdfWriterPipeline(document, writer);
//            HtmlPipeline html = new HtmlPipeline(htmlContext, pdf);
//            CssResolverPipeline css = new CssResolverPipeline(cssResolver, html);
//
//            // XML Worker
//            XMLWorker worker = new XMLWorker(css, true);
//            XMLParser p = new XMLParser(worker);
//            p.parse(new ByteArrayInputStream(sb.toString().getBytes()));
        }
        catch (Exception e)
        {
        }

        //step 5
        //document.close();

        //Toast.makeText(context, ""+myFile.getPath(), Toast.LENGTH_SHORT).show();
        loading.stop();

        //if ("send".equals(purpose))
        //{
        CreateAndSendCSVfileViaMail();
        ///////////////////////////////////////////////////////////////////////////////////////////

        if(choice.equals("email"))
        {
            SendEmailToFMCSAserver(mycsFile.getPath());
        }
        else if(choice.equals("web"))
        {
            MakeWebServiceApiCall();
        }



     /*   new MaterialDialog.Builder(PdfViewActivity.this)
                .content("Please select any one choice")
                .positiveText("Email")
                .onPositive(new MaterialDialog.SingleButtonCallback()
                {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                    {
                        System.out.println("email");
                        SendEmailToFMCSAserver(mycsFile.getPath());

                    }
                })
                .negativeText("Web Service")
                .onNegative(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        MakeWebServiceApiCall();
                        dialog.dismiss();
                    }
                })
                .show();
*/
        try
        {
            Log.e("TAG", "filePATH===" + mycsFile.getPath());
            Log.e("TAG", "filePATH===" + mycsFile.getAbsolutePath());
            Log.e("TAG", "filePATH===" + mycsFile.getCanonicalPath());
            //   Log.e("TAG", "filePATHString===" + readfileintoString(mycsFile));

        }catch (Exception e)
        {
            //   Log.e("TAG", "erro" + e.printStackTrace());
        }
        //dialogue.showDialog(this, myFile.getPath());
        //}
    }

    public String getyyyyMMddFormatDate(String startDate)
    {
        String inputPattern6 = "dd-MM-yyyy";
        String outputPattern6 = "yyyy-MM-dd";
        SimpleDateFormat inputFormat6 = new SimpleDateFormat(inputPattern6);
        SimpleDateFormat outputFormat6 = new SimpleDateFormat(outputPattern6);
        inputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        outputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateConverted = null;
        String dbFormattedDate2 = null;

        try {
            dateConverted = inputFormat6.parse(startDate);
            dbFormattedDate2 = outputFormat6.format(dateConverted);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return dbFormattedDate2;
    }

    public void createPdf(Context context, String dateSelected, String dbFormattedDate)
    {
        System.out.println("BitMap --> "+ Arrays.toString(bitmapArray));
        // step 3
        document.open();

        // step 4
        try
        {
            String ba1 = "";
            String ba3 = "";
            StringBuilder sb = new StringBuilder();
            for (int i=0;i<8;i++)
            {

                Bitmap bitmapOrg = bitmapArray[i];
                ByteArrayOutputStream bao = new ByteArrayOutputStream();
                if (bitmapOrg != null )
                {
                    bitmapOrg.compress(Bitmap.CompressFormat.PNG, 100, bao);
                    byte [] ba = bao.toByteArray();
                    ba1=Base64.encodeBytes(ba);
                }


                Bitmap bMap;
                if ("false".equals(signature))
                {
                    bMap = BitmapFactory.decodeResource(getResources(),  R.drawable.not_signed);
                }
                else
                {
                    bMap = BitmapFactory.decodeFile(SaveSharedPreference.getSignatureImagePath(context));
                }


                if(i!=0)
                {
                    dbFormattedDate = getPreviousDateInDBFormat(dbFormattedDate);
                    getAllTheDataFromFormAndMannerPDF(context, dbFormattedDate);
                    if ("false".equals(signature))
                    {
                        bMap = BitmapFactory.decodeResource(getResources(),  R.drawable.not_signed);
                    }
                    else
                    {
                        bMap = BitmapFactory.decodeFile(SaveSharedPreference.getSignatureImagePath(context));
                    }

                    dateSelected = getPreviousDate(dateSelected);
                    System.out.println("Selected date ----------------------------->"+dateSelected);
                }

                Bitmap bitmapOrg1 = bMap;
                ByteArrayOutputStream bao1 = new ByteArrayOutputStream();
                if (bitmapOrg1 != null ) {
                    bitmapOrg1.compress(Bitmap.CompressFormat.PNG, 100, bao1);
                    byte[] ba2 = bao1.toByteArray();
                    ba3 = Base64.encodeBytes(ba2);
                }

                TotalTimeForPDFmodel ttmf=timeObjList.get(i);

                DBLogs dblogs = new DBLogs(PdfViewActivity.this); // csv data n pdf data
                listViewModelsofloginEnginandLogs.clear();
                final Cursor cursor = dblogs.getLogsByStartDate(dateSelected);
                int getCount = cursor.getCount();
                System.out.println("Total Records ----------------------------->"+getCount);
                if (getCount == 0)
                {
                    cursor.close();
                    dblogs.close();
                    continue;
                }
                sb.append("<table style=\"border-collapse:collapse;width:100%;page-break-after: always;\">");
                sb.append("<tr><td colspan=\"6\"><h2 style=\"color:#e91e63\">Driver Log Detail</h2></td></tr>");
                sb.append("<tr>" +
                        "<td class=\"info\">Log Date <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+dateSelected+"</p></td>" +
                        "</tr>");
                sb.append("<tr>");
                sb.append("<td class=\"info\">Record Date <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+dateSelected+"</p></td>");
                sb.append("<td class=\"info\">USDOT# <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+us_dot+"</p></td>");
                sb.append("<td class=\"info\">Driver License # <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+driver_license+"</p></td>");
                sb.append("<td class=\"info\">License State <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+license_state+"</p></td>");
                sb.append("<td class=\"info\">ELD ID <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+eldId+"</p></td>");
                sb.append("<td class=\"info\">Trailer ID <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+trailer_no+"</p></td>");
                sb.append("</tr>");

                sb.append("<tr>");
                sb.append("<td class=\"info\">Time Zone  <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+time_zone+"</p></td>");
                sb.append("<td class=\"info\">Driver Name <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+driver_name+"</p></td>");
                sb.append("<td class=\"info\">Co-Driver Name <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+co_driver_name+"</p></td>");
                sb.append("<td class=\"info\">ELD Manufacturer <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+"T-TMS"+"</p></td>");
                sb.append("<td class=\"info\">Shipping ID <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+trip_id+"</p></td>");
                sb.append("<td class=\"info\">Data Diagnostics Indicators <p style=\"border-bottom:1px solid #333333;height: 20px;\"></p></td>");
                sb.append("</tr>");

                sb.append("<tr>");
                sb.append("<td class=\"info\">24 HR Start Time <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+SaveSharedPreference.getNewDayHour(context)+"</p></td>");
                sb.append("<td class=\"info\">Driver ID <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+driver_id+"</p></td>");
                sb.append("<td class=\"info\">Co-Driver ID <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+co_driver_id+"</p></td>");
                sb.append("<td class=\"info\">Tractor ID <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+tractor_no+"</p></td>");
                sb.append("<td class=\"info\">Un-IDed Driver Record <p style=\"border-bottom:1px solid #333333;height: 20px;\"></p></td>");
                sb.append("<td class=\"info\">ELD Malfunction <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+eldMalfunctionId+"</p></td>");
                sb.append("</tr>");

                sb.append("<tr>");
                sb.append("<td class=\"info\">Carrier <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+carrier_name+"</p></td>");
                sb.append("<td class=\"info\">Start Odometer <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+start_odometer+"</p></td>");
                sb.append("<td class=\"info\">End Odometer <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+end_odometer+"</p></td>");
                sb.append("<td class=\"info\">Miles Today <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+miles_today+"</p></td>");
                sb.append("<td class=\"info\">VIN# <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+vin_number+"</p></td>");
                sb.append("<td class=\"info\">Exempt Driver Status <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+exempt_driver_status+"</p></td>");
                sb.append("</tr>");

                sb.append("<tr>");
                sb.append("<td class=\"info\">Start Engine HRS <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+start_engine_HRS+"</p></td>");
                sb.append("<td class=\"info\">End Engine HRS <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+end_engine_HRS+"</p></td>");
                sb.append("<td class=\"info\">Current  Location <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+current_location+"</p></td>");
                sb.append("<td class=\"info\">File Comment <p style=\"border-bottom:1px solid #333333;height: 20px;\"></p></td>");
                sb.append("<td class=\"info\">Print/Display Date <p style=\"border-bottom:1px solid #333333;height: 20px;\">"+GetCurrentDateForDB()+"</p></td>");
                sb.append("</tr>");

                //sb.append("<tr><td colspan=\"6\"><img src=\"file:///android_asset/pdf_content/driver-log-chart.png\" width=\"100%\"></img></td></tr>");
                sb.append("<tr><td colspan=\"5\"><img src=\"data:image/png;base64,"+ba1+"\" style=\"width:600px\" width=\"100%\"></img></td>");
                sb.append("<td style=\"width:10%;font-size:20px;text-align:center\">"+ttmf.getT_off_duty()+"<br/>"+ttmf.getT_sleeperbirth()+"<br/>"+ttmf.getT_driving()+"<br/>"+ttmf.getT_on_duty()+"<br/></td>");
                sb.append("</tr>");

                sb.append("<tr>");
                sb.append("<td colspan=\"6\">");
                sb.append("<table class=\"inside-table\" style=\"border-collapse:collapse;width:100%;\" border=\"1\">");
                sb.append("<thead>");
                sb.append("<tr><th>TIME</th><th>Location</th><th>Odometer</th><th>Eng Hours</th><th>Event Type/Status</th><th>Origin</th></tr>");
                sb.append("<tbody>");

                while (cursor.moveToNext()) // csv data
                {
                    String status = cursor.getString(cursor.getColumnIndex("status"));
                    String log_date = cursor.getString(cursor.getColumnIndex("start_date"));
                    String startTime = cursor.getString(cursor.getColumnIndex("start_time"));
                    String engineHours = cursor.getString(cursor.getColumnIndex("engine_hours"));
                    String odo_reading = cursor.getString(cursor.getColumnIndex("odometer_reading"));
                    String state = cursor.getString(cursor.getColumnIndex("state"));
                    String city = cursor.getString(cursor.getColumnIndex("city"));
                    String dateTime = cursor.getString(cursor.getColumnIndex("date_time"));
                    System.out.println("bhargav error datetime tms=="+dateTime);
                    Date mydate=null;
                    try {
                        mydate=ConvertStringToDate(dateTime);
                        System.out.println("bhargav errdates=="+mydate);
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                    Model mm=new Model();
                    mm.setStartTime(startTime);
                    mm.setCity(city);
                    mm.setOdoReading(odo_reading);
                    if(engineHours==null)
                    {
                        engineHours="0";
                    }
                    mm.setEngine_hrs(engineHours);
                    mm.setStatus(status);
                    mm.setState(state);
                    mm.setErrorDateTime(mydate);
                    listViewModelsofloginEnginandLogs.add(mm);

                    //    sb.append("<tr><td>"+startTime+"</td><td>"+city+","+state+"</td><td>"+odo_reading+"</td><td>"+engineHours+"</td><td>"+status+"</td><td>"+origin+"</td></tr>");
                }

                List<CSVLoginLogoutDBmodel> loginrecordlist = dblogs.getLoginRecordsByDatewise(dbFormattedDate);
                String myConvertedtime="00.00";
                for (int k = 0; k <loginrecordlist.size() ; k++)
                {
                    CSVLoginLogoutDBmodel  CSVLoginLogoutDBmodel = loginrecordlist.get(k);
                    try {
                        myConvertedtime= ConvertHHMMSStimeToHH_MM(CSVLoginLogoutDBmodel.getEventTime());
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                    Model mm=new Model();
                    mm.setStartTime(""+myConvertedtime);
                    if(CSVLoginLogoutDBmodel.getLoginCityName() == null || "".equals(CSVLoginLogoutDBmodel.getLoginCityName()))
                    {
                        mm.setCity("-");
                    }
                    else
                    {
                        mm.setCity(""+CSVLoginLogoutDBmodel.getLoginCityName());
                    }

                    mm.setOdoReading("-");
                    mm.setEngine_hrs("-");

                    if(CSVLoginLogoutDBmodel.getEventCode().equals("1")) {
                        mm.setStatus("Login");
                    }else{
                        mm.setStatus("Logout");
                    }
                    if (CSVLoginLogoutDBmodel.getLoginStateName() == null || "".equals(CSVLoginLogoutDBmodel.getLoginStateName()))
                    {
                        mm.setState("-");
                    }
                    else
                    {
                        mm.setState(""+CSVLoginLogoutDBmodel.getLoginStateName());
                    }

                    Date ddtime=DateTimeFormatAsDB(CSVLoginLogoutDBmodel.getEventDate()+" "+CSVLoginLogoutDBmodel.getEventTime());
                    mm.setErrorDateTime(ddtime);
                    listViewModelsofloginEnginandLogs.add(mm);

                }

// take data from engine  ///////////
                List<CSVEngineActivityDbmodel> engineEventList = dblogs.getEngineRecordsByDatewise(dbFormattedDate);
                for (int y = 0; y <engineEventList.size() ; y++)
                {
                    CSVEngineActivityDbmodel cdv=engineEventList.get(y);
                    try {
                        myConvertedtime= ConvertHHMMSStimeToHH_MM(cdv.getEventTime());
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                    Model mm=new Model();
                    mm.setStartTime(""+myConvertedtime);
                    if (cdv.getEngineCityName() == null || "".equals(cdv.getEngineCityName()))
                    {
                        mm.setCity("-");
                    }
                    else
                    {
                        mm.setCity(""+cdv.getEngineCityName());
                    }

                    mm.setOdoReading("-");
                    mm.setEngine_hrs("-");

                    if(cdv.getEventCode().equals("1")) {
                        mm.setStatus("Engine power up");
                    }else{
                        mm.setStatus("Engine shut down");
                    }

                    if (cdv.getEngineStateName() == null || "".equals(cdv.getEngineStateName()))
                    {
                        mm.setState("-");
                    }
                    else
                    {
                        mm.setState(""+cdv.getEngineStateName());
                    }

                    Date ddtime=DateTimeFormatAsDB(cdv.getEvenstDate()+" "+cdv.getEventTime());
                    mm.setErrorDateTime(ddtime);
                    listViewModelsofloginEnginandLogs.add(mm);

                }

                if(listViewModelsofloginEnginandLogs.size()>0) {

                    Collections.sort(listViewModelsofloginEnginandLogs,Model.timeComparator);
                    System.out.println("bhargav listViewModel size=="+listViewModelsofloginEnginandLogs.size());
                }
                for (int j = 0; j < listViewModelsofloginEnginandLogs.size(); j++) {
                    System.out.println("bhargav listViewModel size=="+listViewModelsofloginEnginandLogs.get(j).getErrorDateTime());
                    Model mt=listViewModelsofloginEnginandLogs.get(j);
                    // System.out.println("bhargav listViewModel size=="+listViewModelsofloginEnginandLogs.size());

                    sb.append("<tr><td>"+mt.getStartTime()+"</td><td>"+mt.getCity()+","+mt.getState()+"</td><td>"+mt.getOdoReading()+"</td><td>"+mt.getEngine_hrs()+"</td><td>"+mt.getStatus()+"</td><td>"+origin+"</td></tr>");

                }


                cursor.close();
                dblogs.close();
                //sb.append("<tr><td>08:15:00</td> <td>Wilmington, IL</td> <td>0</td> <td>0</td> <td>On Duty Not Driving/Loading</td> <td>Wilmington, IL</td> </tr>");
                //sb.append("<tr><td>08:15:00</td> <td>Wilmington, IL</td> <td>0</td> <td>0</td> <td>On Duty Not Driving/Loading</td> <td>Wilmington, IL</td> </tr>");
                //sb.append("<tr><td>08:15:00</td> <td>Wilmington, IL</td> <td>0</td> <td>0</td> <td>On Duty Not Driving/Loading</td> <td>Wilmington, IL</td> </tr>");
                sb.append("</tbody>");
                sb.append("</thead>");
                sb.append("</table>");
                sb.append("</td>");
                sb.append("</tr>");

                sb.append("<tr><td><img src=\"data:image/png;base64,"+ba3+"\" width=\"30%\"></img></td></tr>");
                sb.append("</table>");

            }

            String CSS = "table tr td{padding:10px;} body{font-family:\"arial\"} .info{color:#333333;font-weight:bold;} .info p{font-weight:normal;}";
            CSS+="table thead th{padding:10px;background:#333333;color:#ffffff;text-transform:uppercase;} .inside-table tr:nth-child(even) td{background:#eeeeee;}";

            //LicenseKey.loadLicenseFile(getResources().getXml(R.xml.itextkey));
            //Uri uri=Uri.parse("android.resource://xml/itextkey.xml");
            LicenseKey.loadLicenseFile(getResources().openRawResource(R.raw.itextkey));

            CSSResolver cssResolver = new StyleAttrCSSResolver();
            CssFile cssFile = XMLWorkerHelper.getCSS(new ByteArrayInputStream(CSS.getBytes()));
            cssResolver.addCss(cssFile);

            // HTML
            HtmlPipelineContext htmlContext = new HtmlPipelineContext(null);
            htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());
            htmlContext.setImageProvider(new Base64ImageProvider());

            // Pipelines
            PdfWriterPipeline pdf = new PdfWriterPipeline(document, writer);
            HtmlPipeline html = new HtmlPipeline(htmlContext, pdf);
            CssResolverPipeline css = new CssResolverPipeline(cssResolver, html);

            // XML Worker
            XMLWorker worker = new XMLWorker(css, true);
            XMLParser p = new XMLParser(worker);
            p.parse(new ByteArrayInputStream(sb.toString().getBytes()));
        }
        catch (IOException e)
        {
        }

        //step 5
        document.close();

        Toast.makeText(context, ""+myFile.getPath(), Toast.LENGTH_SHORT).show();
        loading.stop();

        //if ("view".equals(purpose))
        //{
        if ("emailPdf".equals(purpose))
        {
            //ExecuteEmailPDF(myFile.getPath());

            EmailDialogue dialogue = new EmailDialogue();
            dialogue.showDialog(this, myFile.getPath());
        }
        else
        {
            Intent intent1 = new Intent(PdfViewActivity.this, PDFViewer.class).putExtra("path", myFile.getPath());
            startActivity(intent1);
        }

        //}
        /*else if ("send".equals(purpose))
        {
            CreateAndSendCSVfileViaMail();
            new MaterialDialog.Builder(PdfViewActivity.this)
                    .content("Please select any one choice")
                    .positiveText("Email")
                    .onPositive(new MaterialDialog.SingleButtonCallback() {
                        @Override
                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                            System.out.println("email");
                            DotInspectionModeDialogue dialogue = new DotInspectionModeDialogue();
                            dialogue.showDialog(PdfViewActivity.this,mycsFile.getPath());
                            dialog.dismiss();
                        }
                    })
                    .negativeText("Web Service")
                    .onNegative(new MaterialDialog.SingleButtonCallback() {
                        @Override
                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                            MakeWebServiceApiCall();
                            dialog.dismiss();
                        }
                    })
                    .show();
//            DotInspectionModeDialogue dialogue = new DotInspectionModeDialogue();
//            dialogue.showDialog(this,mycsFile.getPath());
            try {
                Log.e("TAG", "filePATH===" + mycsFile.getPath());
                Log.e("TAG", "filePATH===" + mycsFile.getAbsolutePath());
                Log.e("TAG", "filePATH===" + mycsFile.getCanonicalPath());
                //   Log.e("TAG", "filePATHString===" + readfileintoString(mycsFile));

            }catch (Exception e)
            {
                //   Log.e("TAG", "erro" + e.printStackTrace());
            }
            //dialogue.showDialog(this, myFile.getPath());
        }*/
    }

    public void clearAllvaribales()
    {
        drivingHourDiff=0;
        totalDrivingHours = 0;
        longestDrivingHours = 0;
        totalOnDutyHours = 0;
        totalOffDutyHours = 0;
        sleeperBerthDiff=0;
        longestSleeperBerthHour = 0; breakHours = 0; longestOffDutyHour = 0; thirtyFourHourRestart = 0;
        longestOffDutyHourForSingleShift = 0; longestSleeperBerthHourForSingleShift = 0;
        TotalOnDuty = 0; TotalSleepBerth = 0; TotalThirtyMinuteBreak = 0; TotalDriving = 0; TotalOffDuty = 0;
        startingTime = null; endingTime = null;
        totalOffdutyValue="0.0"; totalondutyvalue="0.0"; totaldrivingvalue="0.0";
        totalsleeperbirthvalue="0.0";
    }

    public String GetCurrentDate()
    {
        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "dd-MM-yyyy";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try
        {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e)
        {
            e.printStackTrace();
        }



        return strNew;
    }

    public String GetCurrentTimeStringFormat()
    {
        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "HH.mm";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;

        try
        {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e)
        {
            e.printStackTrace();
        }



        return strNew;
    }

    public void UpdateData()
    {
        // create a dataset and give it a type
        ArrayList<Entry> valuesLocal = new ArrayList<Entry>();
        for (int i=0; i<values.size(); i++)
        {
            valuesLocal = values;
        }
        counter++;
        sets = new LineDataSet[1440];

        //LineDataSet set1;
        sets[counter] = new LineDataSet(valuesLocal,"");
        sets[counter].setMode(LineDataSet.Mode.STEPPED);
        sets[counter].setDrawValues(!sets[counter].isDrawValuesEnabled());
        sets[counter].setForm(Legend.LegendForm.NONE);
        sets[counter].setColor(Color.RED);
        sets[counter].setLineWidth(2.5f);
        sets[counter].setDrawFilled(true);
        sets[counter].setFormLineWidth(1f);
        sets[counter].setFormLineDashEffect(new DashPathEffect(new float[]{10f, 5f}, 0f));
        sets[counter].setFormSize(15.f);
        sets[counter].setDrawHighlightIndicators(true);

        dataSets.add(sets[counter]); // add the datasets
        values = new ArrayList<Entry>();
    }

    public void UpdateAgExData()
    {
        // create a dataset and give it a type
        counter++;
        ArrayList<Entry> valuesLocal = new ArrayList<Entry>();
        for (int i=0; i<valuesAgEx.size(); i++)
        {
            valuesLocal = valuesAgEx;
        }
        sets = new LineDataSet[1440];

        //LineDataSet set1;
        sets[counter] = new LineDataSet(valuesLocal,"");
        sets[counter].setMode(LineDataSet.Mode.STEPPED);
        sets[counter].setDrawValues(!sets[counter].isDrawValuesEnabled());
        sets[counter].setForm(Legend.LegendForm.NONE);
        sets[counter].setColor(Color.WHITE,0);
        sets[counter].setLineWidth(0f);
        sets[counter].setDrawFilled(true);
        sets[counter].setFormLineWidth(1f);
        sets[counter].setFormLineDashEffect(new DashPathEffect(new float[]{10f, 5f}, 0f));
        sets[counter].setFormSize(15.f);
        sets[counter].setDrawHighlightIndicators(true);

        dataSets.add(sets[counter]); // add the datasets
        valuesAgEx = new ArrayList<Entry>();
    }

    public void RemoveCircles(String dateSelected)
    {
        // create a data object with the datasets
        LineData data = new LineData(dataSets);
        // set data
        mChart.setData(data);
        mChart.invalidate();

        List<ILineDataSet> sets = mChart.getData().getDataSets();

        for (ILineDataSet iSet : sets)
        {
            LineDataSet set = (LineDataSet) iSet;
            if (set.isDrawFilledEnabled())
            {
                set.setDrawFilled(false);
                set.setDrawCircles(false);
            }

            else
            {
                set.setDrawFilled(true);
                set.setDrawCircles(true);
            }
        }

        dataSets = new ArrayList<ILineDataSet>();
        valuesAgEx = new ArrayList<Entry>();
        values = new ArrayList<Entry>();
        counter = 0;
        GenerateGraphs(dateSelected);
    }

    public void GenerateGraphs(final String dateSelected)
    {
        mChart.postOnAnimation(new Runnable()
        {
            @Override
            public void run()
            {
                int pos = count - 1;
                bitmapArray[pos] = mChart.getChartBitmap();
            }
        });
        count++;

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable()
        {
            @Override
            public void run()
            {
                if ("view".equals(purpose) || "emailPdf".equals(purpose) )
                {
                    RetrieveAllStatusesForGraph(context, getPreviousDate(dateSelected));
                }
                else
                {
                    RetrieveAllStatusesForCSV(context, getPreviousDate(dateSelected));
                }

                //getAllTheDataFromFormAndManner(context, getPreviousDateInDBFormat(dbFormattedDate));
            }
        }, 1000);

    }

    public void getAllTheDataFromFormAndMannerPDF(Context context, String dateSelected)
    {
        DBLogs dblogs = new DBLogs(context);

        final Cursor cursor = dblogs.getFormAndMannerData(dateSelected);
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                trailer_id = cursor.getString(cursor.getColumnIndex("trailer_id"));
                tractor_id = cursor.getString(cursor.getColumnIndex("tractor_id"));
                trailer_no = cursor.getString(cursor.getColumnIndex("trailer_no"));
                tractor_no = cursor.getString(cursor.getColumnIndex("truck_no"));

                formAndMannerRecordID=cursor.getString(cursor.getColumnIndex("_id"));
                driver_name = cursor.getString(cursor.getColumnIndex("driver_name"));
                vin_number = cursor.getString(cursor.getColumnIndex("vin_number"));
                exempt_driver_status = cursor.getString(cursor.getColumnIndex("exempt_driver_status"));
                start_engine_HRS = cursor.getString(cursor.getColumnIndex("start_engine_HRS"));
                end_engine_HRS = cursor.getString(cursor.getColumnIndex("end_engine_HRS"));
                current_location = cursor.getString(cursor.getColumnIndex("current_location"));
                us_dot = cursor.getString(cursor.getColumnIndex("us_dot"));
                driver_id = cursor.getString(cursor.getColumnIndex("driver_id"));
                driver_license = cursor.getString(cursor.getColumnIndex("driver_license"));
                license_state = cursor.getString(cursor.getColumnIndex("license_state"));
                time_zone = cursor.getString(cursor.getColumnIndex("time_zone"));
                co_driver_name = cursor.getString(cursor.getColumnIndex("co_driver_name"));
                carrier_name = cursor.getString(cursor.getColumnIndex("carrier_name"));
                start_odometer = cursor.getString(cursor.getColumnIndex("start_vehicle_distance"));
                end_odometer = cursor.getString(cursor.getColumnIndex("end_vehicle_distance"));
                miles_today = cursor.getString(cursor.getColumnIndex("total_miles"));
                co_driver_id = cursor.getString(cursor.getColumnIndex("co_driver_id"));
                origin = cursor.getString(cursor.getColumnIndex("origin"));
                signature = cursor.getString(cursor.getColumnIndex("signature"));
                eldMalfunctionId = cursor.getString(cursor.getColumnIndex("eld_malfunction_id"));
                eldId = cursor.getString(cursor.getColumnIndex("remarks"));
                trip_id = cursor.getString(cursor.getColumnIndex("trip_id"));
                String tmpStr = trip_id.substring(trip_id.indexOf("|")+1);
                trip_id = tmpStr;
                String startDate= cursor.getString(cursor.getColumnIndex("start_date"));
                trip_start_time=cursor.getString(cursor.getColumnIndex("trip_start_time"));
            }
        }

    }

    public void getAllTheDataFromFormAndMannerCSV(Context context, String dateSelected)
    {
        DBLogs dblogs = new DBLogs(context);
        //take data from unidentified logs table :
        List<UnidentifiedDbModel> unRecordList = dblogs.getUnidentifiedRecordByDateForCSV(dateSelected);
        Log.e("tag","tag"+unRecordList.toString());
        for (int i = 0; i <unRecordList.size() ; i++)
        {
            UnidentifiedDbModel udbm=unRecordList.get(i);
            Type type = new TypeToken<UnidentifiedDataModel>() {}.getType();
            UnidentifiedDataModel uDataModel = gson.fromJson(udbm.getU_record_obj(), type);
            UnidentifiedRecordModelCsv ucsv = new UnidentifiedRecordModelCsv();
            ucsv.setSequenceNo(""+udbm.getU_record_id());
            ucsv.setRecord_status("2");
            ucsv.setRecord_origin("4");
            ucsv.setEventType("1");
            ucsv.setEventCode("3");
            // date format =YYMMDD.  time =HHMMSS
            String mydate=uDataModel.getU_start_date_time(); //2018-7-27 18:30:28
            String inputPattern = "yyyy-MM-dd HH:mm:ss";
            String outputPattern = "MMddyy"; // this pattern is as per output ELD validator . In the book it is incorrect mentioned.
            String outputTimePattern ="HHmmss";
            SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
            SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
            SimpleDateFormat outputFormatfortime = new SimpleDateFormat(outputTimePattern);
            inputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            outputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            outputFormatfortime.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            Date dateConverted = null;
            String unDate = null;
            String unTime = null;

            try {
                dateConverted = inputFormat.parse(mydate);
                unDate = outputFormat.format(dateConverted);
                unTime = outputFormatfortime.format(dateConverted);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            ucsv.setRecord_time(unTime);
            ucsv.setRecord_date(unDate);
            // for accumulated v miles
            //vmiles=endodo - startodo;
            double vm=0;
            if(uDataModel.getU_odometer() !=null && uDataModel.getU_odometer()!=null) {
                double startmiles = Double.parseDouble(uDataModel.getU_odometer());
                double endtmiles = Double.parseDouble(uDataModel.getU_end_ododmeter());
                vm = endtmiles-startmiles;
                if(vm < 0){
                    vm = 0;
                }

            }else{
                vm = 0;
            }

            int vmiles = (int) vm;// v miles should be in integer miles

            if(vmiles > 9999)
            {
                vmiles = 0;
            }
            ucsv.setVehicle_miles(""+vmiles);
            double enHoursUnidentified = 0.0;



            if(uDataModel.getU_endEngineHours() == null)
            {
                enHoursUnidentified =  0.0;
                uDataModel.setU_endEngineHours(""+enHoursUnidentified);
                enHoursUnidentified = Double.parseDouble(uDataModel.getU_endEngineHours().trim()) - Double.parseDouble(uDataModel.getU_engineHours().trim());

            }else{

                enHoursUnidentified = Double.parseDouble(uDataModel.getU_endEngineHours().trim()) - Double.parseDouble(uDataModel.getU_engineHours().trim());

            }

           if(enHoursUnidentified < 0)
           {
               enHoursUnidentified =  0.0;
               ucsv.setEngine_hours_un(""+enHoursUnidentified);
           }else {
               if(enHoursUnidentified > 99.0)
               {
                   enHoursUnidentified = 0.0;
                   ucsv.setEngine_hours_un(""+enHoursUnidentified);
               }else {
                   ucsv.setEngine_hours_un(""+enHoursUnidentified);
               }

           }

            ucsv.setR_latitude(uDataModel.getU_lattmin());
            ucsv.setR_longitude(uDataModel.getU_lattmin());
            ucsv.setDistance_un("1");
            ucsv.setMalfunction_indicator_status("0");


           // String formAndMannerDateFormattedDate = getyyyyMMddFormatDate(dateSelected);
            String formAndMannerDateFormattedDate = dateSelected;
            if(hashtable.get(formAndMannerDateFormattedDate) == null)
            {
                Log.e("TAG","Hashtable contains  UnidentifiedDbModel false := "+hashtable.toString() + "  Dateselected = "+formAndMannerDateFormattedDate);
                ucsv.setOrderNo_forCMV(formAndMannerIdForSelectedDateCopy);

            }else{
                ucsv.setOrderNo_forCMV(""+hashtable.get(formAndMannerDateFormattedDate));
                formAndMannerIdForSelectedDateCopy=(""+hashtable.get(formAndMannerDateFormattedDate));
                Log.e("TAG","Hashtable UnidentifiedDbModel contains true := "+hashtable.toString() + "  Dateselected = "+formAndMannerDateFormattedDate);

            }

            unRecordListForCsv.add(ucsv);
            Log.e("unlistcsv===",ucsv.toString());
        }


// take data from login table
        List<CSVLoginLogoutDBmodel> loginrecordlist= dblogs.getLoginRecordsByDatewise(dateSelected);
        for (int i = 0; i <loginrecordlist.size() ; i++)
        {
            eldLoginLogoutAllReportList.add(loginrecordlist.get(i));
        }

// take data from engine  ///////////
        List<CSVEngineActivityDbmodel> engineEventList= dblogs.getEngineRecordsByDatewise(dateSelected);
        for (int i = 0; i <engineEventList.size() ; i++)
        {
            eldEngineAllReportList.add(engineEventList.get(i));
        }
        System.out.println("dateSelected ----> "+dateSelected);
        final Cursor cursor = dblogs.getFormAndMannerData(dateSelected);
        if (cursor != null)
        {
            while (cursor.moveToNext())
            {
                trailer_id = cursor.getString(cursor.getColumnIndex("trailer_id"));
                tractor_id = cursor.getString(cursor.getColumnIndex("tractor_id"));
                trailer_no = cursor.getString(cursor.getColumnIndex("trailer_no"));
                tractor_no = cursor.getString(cursor.getColumnIndex("truck_no"));

                formAndMannerRecordID=cursor.getString(cursor.getColumnIndex("_id"));
                driver_name = cursor.getString(cursor.getColumnIndex("driver_name"));
                vin_number = cursor.getString(cursor.getColumnIndex("vin_number"));
                exempt_driver_status = cursor.getString(cursor.getColumnIndex("exempt_driver_status"));
                start_engine_HRS = cursor.getString(cursor.getColumnIndex("start_engine_HRS"));
                end_engine_HRS = cursor.getString(cursor.getColumnIndex("end_engine_HRS"));
                current_location = cursor.getString(cursor.getColumnIndex("current_location"));
                us_dot = cursor.getString(cursor.getColumnIndex("us_dot"));
                driver_id = cursor.getString(cursor.getColumnIndex("driver_id"));
                driver_license = cursor.getString(cursor.getColumnIndex("driver_license"));
                license_state = cursor.getString(cursor.getColumnIndex("license_state"));
                time_zone = cursor.getString(cursor.getColumnIndex("time_zone"));
                co_driver_name = cursor.getString(cursor.getColumnIndex("co_driver_name"));
                carrier_name = cursor.getString(cursor.getColumnIndex("carrier_name"));
                start_odometer = cursor.getString(cursor.getColumnIndex("start_vehicle_distance"));
                end_odometer = cursor.getString(cursor.getColumnIndex("end_vehicle_distance"));
                miles_today = cursor.getString(cursor.getColumnIndex("total_miles"));
                co_driver_id = cursor.getString(cursor.getColumnIndex("co_driver_id"));
                origin = cursor.getString(cursor.getColumnIndex("origin"));
                signature = cursor.getString(cursor.getColumnIndex("signature"));
                eldMalfunctionId = cursor.getString(cursor.getColumnIndex("eld_malfunction_id"));
                eldId = cursor.getString(cursor.getColumnIndex("remarks"));
                trip_id = cursor.getString(cursor.getColumnIndex("trip_id"));

                String tmpStr = trip_id.substring(trip_id.indexOf("|")+1);
                trip_id = tmpStr.replaceAll("[-+^,#`?';@.!\\\\/]*", "");

                String startDate= cursor.getString(cursor.getColumnIndex("start_date"));
                trip_start_time=cursor.getString(cursor.getColumnIndex("trip_start_time"));
                formamnner_start_date=cursor.getString(cursor.getColumnIndex("start_date"));
                miles_today = miles_today.replaceAll("[-+^,#;?`'@!\\\\/]*", "");
                carrier_name = carrier_name.replaceAll("[-+^,#;`?'@.!\\\\/]*", "");
                vin_number = vin_number.replaceAll("[OQ]", "0");
                vin_number =  vin_number.replaceAll("[I]", "1");
                FormMannerReocrds formMannerObj = new FormMannerReocrds();
                formMannerObj.setFm_trip_id(""+trip_id);
                formMannerObj.setFm_miles_today(""+miles_today);
                formmannerRecordsList.add(formMannerObj);

                if(!formAndMannerRecordID.equals(""))
                {
                    seqVal =Integer.parseInt(formAndMannerRecordID);

                }

                String dnm= driver_name.replaceAll("\\s+"," ");
                String []dname=dnm.split(Pattern.quote(" "));
                UserListModel uml=new UserListModel();
                uml.setFirstName(dname[0]);
                uml.setLastName(dname[1]);
                uml.setEldAccountType("D");
                uml.setOrderNumber(""+sequenceCounter);
                // uml.setLineDataCheckValue("-");
                umlist.add(uml);

                String cod[];
                if(!co_driver_name.equals("0")) // add co drivers name only when when its present in column
                {
                    if (co_driver_name.equalsIgnoreCase("0") || co_driver_name == null) {
                        cod = new String[]{"00", "00"};
                    } else {
                        String codnm = co_driver_name.replaceAll("\\s+", " ");
                        cod = codnm.split(Pattern.quote(" "));
                    }
                    UserListModel uml2 = new UserListModel();
                    uml2.setFirstName(cod[0]);
                    uml2.setLastName(cod[1]);
                    uml2.setEldAccountType("D");
                    sequenceCounter=sequenceCounter+1;
                    uml2.setOrderNumber("" + sequenceCounter);
                    umlist.add(uml2);
                }


                String inputPattern = "dd-MM-yyyy";
                String outputPattern = "MMddyy";
                SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
                SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
                inputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                outputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                Date dateConverted = null;
                String logindate = null;

                try {
                    dateConverted = inputFormat.parse(startDate);
                    logindate = outputFormat.format(dateConverted);
                } catch (ParseException e) {
                    e.printStackTrace();
                }

                hashtable.put(formamnner_start_date,sequenceCounter);
                Log.e("TAG","Hashtable put := "+hashtable.toString());
                CMVlistModel cm=new CMVlistModel();
                cm.setOrderNumber(""+sequenceCounter);
                cm.setUnitNumber(""+tractor_no);

                vin_number = vin_number.replaceAll("[OQ]", "0");
                vin_number =  vin_number.replaceAll("[I]", "1");
                Pattern p = Pattern.compile("[^a-zA-Z0-9]");
                if("".equals(vin_number) || "0".equals(vin_number) || vin_number==null)
                {
                    vin_number="00000000000000000";
                }else {
                    if (p.matcher(vin_number).find() == true) {
                        vin_number.replaceAll("[^A-Za-z0-9 ]", "0");

                        vin_number.trim();
                    }


                }
                if(vin_number.length()<17){
                    vin_number=vin_number+"00000000000000000";
                    vin_number=vin_number.substring(0,17).toUpperCase();
                }

                if(vin_number.length() > 17)
                {
                    vin_number=vin_number.substring(0,17).toUpperCase();
                }

                String VinAfterCheckDigit=ConversionHelper.getVinValidationDigitCheck(vin_number);
                cm.setVinNum(""+VinAfterCheckDigit);
                cm.setLineDataCheckValue("");
                cm.setStartDateforCompare(""+logindate);//this converted format is DD mm yyyy as per logs table
                cmvlist.add(cm);
                //for login logout report list

                //  after getting time for driver login uncomment below code and set time for it
                String abc=trip_start_time.replace(".", ":");
                System.out.println("dd=="+abc);
                String inputPattern1 = "HH:mm:ss";
                String outputPattern1 = "HHmmss";
                SimpleDateFormat inputFormat1 = new SimpleDateFormat(inputPattern1);
                SimpleDateFormat outputFormat1 = new SimpleDateFormat(outputPattern1);
                inputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
                outputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));

                Date time = null;
                String formatteedtime = null;

                try {
                    time = inputFormat1.parse(abc);
                    formatteedtime = outputFormat1.format(time);
                } catch (ParseException e) {
                    e.printStackTrace();
                }


                EldLoginLogoutReport elrd= new EldLoginLogoutReport();
                elrd.setSequenceNo(""+formAndMannerRecordID);
                elrd.setEventCode("1");
                elrd.setUsername(""+driver_name);
                elrd.setRecord_date(""+logindate);
                double d = Double.parseDouble(miles_today);
                int total_v_miles= (int) d;

                elrd.setRecord_time(""+formatteedtime);// store time for drivers login //? need to verify
                elrd.setVehicle_miles(""+total_v_miles);

                elrd.setEngine_hours(""+start_engine_HRS);

                //belwo fpr engin power start and stop list
                elrd.setTrailerNo(""+trailer_no);
                elrd.setLatt(""+locmodel1.getLat());
                elrd.setLonn(""+locmodel1.getLon());
                String mystring[]=trip_id.split(Pattern.quote("|"));

                elrd.setShipping_id(""+mystring[0]);


                eldLoginLogoutReportList.add(elrd);

                //System.out.println("dateSelected --> "+dateSelected);
                //System.out.println("signature --> "+signature);

                if(authCallcounter>=0 && authCallcounter <2) {
                    String lineDatarow = dname[1] + "," + dname[0] + "," + driver_id + "," + license_state + "," + SaveSharedPreference.getLicense_no(context);
                    String lineData = String.format("%2s", ConversionHelper.getLineDataCheckValue(lineDatarow));
                    System.out.println("lineData valmm --> "+lineData);
                    authDataValue = GetAuthenticaionValueFromServer(lineData);
                    System.out.println("valmm authDataValue --> "+authDataValue);
                    Log.e("TAG", "bh call out of cursor=" + authDataValue);
                    authCallcounter++;
                }
                sequenceCounter++;
            }




        }

    }

    public void SendEmailToFMCSAserver(final String path)
    {
        UploadPdf uploadDvirData = new UploadPdf(path, TMSConstant.FMCSA_SERVER_EMAIL_ID);
        try
        {
            result = uploadDvirData.execute(UploadPdfAPI+SaveSharedPreference.getToken(PdfViewActivity.this)).get();
        }
        catch (ExecutionException | InterruptedException e)
        {
            e.printStackTrace();
        }
    }

    public void ExecuteEmailPDF(final String path)
    {
        EmailPdf emailPdf = new EmailPdf(path, TMSConstant.FMCSA_SERVER_EMAIL_ID_New);
        try
        {
            result = emailPdf.execute(UploadPdfDocumentAPI+SaveSharedPreference.getToken(PdfViewActivity.this)).get();
        }
        catch (ExecutionException | InterruptedException e)
        {
            e.printStackTrace();
        }
    }

    public class DotInspectionModeDialogue
    {
        public void showDialog(Activity activity, final String ch)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.comments_dilalog_layout);

            final EditText comments = (EditText)dialog.findViewById(R.id.editcomments);
            final ImageView cancel_button = (ImageView)dialog.findViewById(R.id.cancel_button);

            Button emailButton = (Button) dialog.findViewById(R.id.email_btn);
            Button webserviceButton = (Button) dialog.findViewById(R.id.webservice_btn);
            emailButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    //if (!comments.getText().toString().isEmpty())

                    loading = (RotateLoading)findViewById(R.id.rotateLoading);
                    loading.start();
                    EnteredComments=comments.getText().toString();
                    RetrieveAllStatusesForCSV(PdfViewActivity.this, currentDate);
                    getAllTheDataFromFormAndMannerCSV(PdfViewActivity.this, dbFormattedDate);
                    choice="email";
                    Log.e("TAG","mail comment="+EnteredComments);
                    dialog.dismiss();
                }
            });

            cancel_button.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    dialog.dismiss();
                    finish();
                }
            });
            webserviceButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    loading = (RotateLoading)findViewById(R.id.rotateLoading);
                    loading.start();
                    EnteredComments=comments.getText().toString();
                    RetrieveAllStatusesForCSV(PdfViewActivity.this, currentDate);
                    getAllTheDataFromFormAndMannerCSV(PdfViewActivity.this, dbFormattedDate);
                    Log.e("TAG","web comment="+EnteredComments);
                    choice="web";
                    // MakeWebServiceApiCall();
                    dialog.dismiss();
                }
            });
            dialog.show();



        }
    }

    public class EmailDialogue
    {
        public void showDialog(Activity activity, final String path)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_dot_inspection_mode_share);

            final EditText etEmail = (EditText)dialog.findViewById(R.id.etEmail);

            Button dialogButton = (Button) dialog.findViewById(R.id.btn_dialog);
            dialogButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    EmailPdf emailPdf = new EmailPdf(path, etEmail.getText().toString());
                    try
                    {
                        result = emailPdf.execute(UploadPdfDocumentAPI+SaveSharedPreference.getToken(PdfViewActivity.this)).get();
                    }
                    catch (ExecutionException | InterruptedException e)
                    {
                        e.printStackTrace();
                    }
                    dialog.dismiss();
                }
            });
            dialog.show();

        }
    }

    private class UploadPdf extends AsyncTask<String, Void, String>
    {
        String resp = "", url;
        String path;

        public UploadPdf(String path, String email)
        {
            this.path = path;
            this.url = email;
        }

        protected void onPreExecute()
        {
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {
            try
            {
                String sourceImageFile = path;
                File sourceFile = new File(sourceImageFile);
                String filename = sourceImageFile.substring(sourceImageFile.lastIndexOf("/")+1);

                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("to",url)
                        .addFormDataPart("driver_email", SaveSharedPreference.getDriverEmailId(PdfViewActivity.this))
                        .addFormDataPart("driver_name", SaveSharedPreference.getDriverName(PdfViewActivity.this))
                        .addFormDataPart("driver_id", SaveSharedPreference.getDriverID(PdfViewActivity.this))
                        .addFormDataPart("pdf_log", filename, RequestBody.create(MediaType.parse("text/pdf"), sourceFile))
                        .build();

                Request request = new Request.Builder().url(params[0]).post(requestBody).build();
                OkHttpClient client = new OkHttpClient();
                Response response = client.newCall(request).execute();
                if (response.isSuccessful())
                {
                    resp = response.body().string();
                }
                else
                {
                    resp = response.body().string();;
                    throw new IOException("Unexpected code" + response.toString());
                }

            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            return "";
        }

        protected void onPostExecute(String getResponse)
        {
            if (!"false".equals(resp) && !"".equals(resp))
            {
                JSONObject json = null;
                try
                {
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success"))
                    {
                        new MaterialDialog.Builder(PdfViewActivity.this)
                                .content(msg)
                                .positiveText("CSV uploaded Successfully")
                                .show();
                    }
                    else
                    {
                        new MaterialDialog.Builder(PdfViewActivity.this)
                                .content(msg)
                                .positiveText("OK")
                                .show();
                    }
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }
            }
            else
            {
                new MaterialDialog.Builder(PdfViewActivity.this)
                        .content(msg)
                        .positiveText("OK")
                        .show();
            }

        }
    }

    private class EmailPdf extends AsyncTask<String, Void, String>
    {
        String resp = "", email;
        String path;

        public EmailPdf(String path, String email)
        {
            this.path = path;
            this.email = email;
        }

        protected void onPreExecute()
        {
            super.onPreExecute();
        }

        @Override
        protected String doInBackground(String... params)
        {
            try
            {
                String sourceImageFile = path;
                File sourceFile = new File(sourceImageFile);
                String filename = sourceImageFile.substring(sourceImageFile.lastIndexOf("/")+1);

                RequestBody requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("to", email)
                        .addFormDataPart("doc", filename, RequestBody.create(MediaType.parse("text/pdf"), sourceFile))
                        .build();

                Request request = new Request.Builder().url(params[0]).post(requestBody).build();
                OkHttpClient client = new OkHttpClient();
                Response response = client.newCall(request).execute();
                if (response.isSuccessful())
                {
                    resp = response.body().string();
                }
                else
                {
                    resp = response.body().string();;
                    throw new IOException("Unexpected code" + response.toString());
                }

            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            return "";
        }

        protected void onPostExecute(String getResponse)
        {
            if (!"false".equals(resp) && !"".equals(resp))
            {
                JSONObject json = null;
                try
                {
                    json = new JSONObject(resp);
                    msg = json.getString("message");
                    if (msg.equals("success"))
                    {
                        ShowMessage(msg, context);
                    }
                    else
                    {
                        ShowMessage(msg, context);
                    }
                }
                catch (JSONException e)
                {
                    e.printStackTrace();
                }
            }
            else
            {
                ShowMessage(msg, context);
            }

        }
    }

    /* Returns Previous date from the date provided */
    private String getPreviousDate(String inputDate)
    {
        //inputDate = "15-12-2015"; // for example
        SimpleDateFormat  format = new SimpleDateFormat("dd-MM-yyyy");
        try
        {
            Date date = format.parse(inputDate);
            Calendar c = Calendar.getInstance();
            c.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            c.setTime(date);

            c.add(Calendar.DATE, -1);
            inputDate = format.format(c.getTime());
            Log.d("asd", "selected date : "+inputDate);

            System.out.println(date);
        } catch (Exception e)
        {
            e.printStackTrace();
            inputDate ="";
        }
        return inputDate;
    }

    private String getPreviousDateInDBFormat(String inputDate)
    {
        //inputDate = "15-12-2015"; // for example
        SimpleDateFormat  format = new SimpleDateFormat("yyyy-MM-dd");
        format.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        try
        {
            Date date = format.parse(inputDate);
            Calendar c = Calendar.getInstance();
            c.setTime(date);

            c.add(Calendar.DATE, -1);
            inputDate = format.format(c.getTime());
            Log.d("asd", "selected date : "+inputDate);

            System.out.println(date);
        }
        catch (Exception e)
        {
            e.printStackTrace();
            inputDate ="";
        }
        return inputDate;
    }

    public String GetGraphBitMap(Context context, String dateSelected)
    {
        //RetrieveAllStatusesForGraph(context, dateSelected);
        Bitmap bitmapOrg = graphBitMap;
        ByteArrayOutputStream bao = new ByteArrayOutputStream();
        bitmapOrg.compress(Bitmap.CompressFormat.PNG, 100, bao);
        byte [] ba = bao.toByteArray();
        String ba1=Base64.encodeBytes(ba);
        return ba1;
    }

    public String GetSignatureBitMap()
    {
        Bitmap bitmapOrg1 = BitmapFactory.decodeResource(getResources(),  R.drawable.sign);
        ByteArrayOutputStream bao1 = new ByteArrayOutputStream();
        bitmapOrg1.compress(Bitmap.CompressFormat.PNG, 100, bao1);
        byte [] ba2 = bao1.toByteArray();
        String ba3=Base64.encodeBytes(ba2);
        return ba3;
    }

    @Override
    public void onClick(View v)
    {

    }

    public String GetCurrentDateForDB()
    {
        /*Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(calendar.getTime());*/

        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "yyyy-MM-dd";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));

        Date dateNew = null;
        String strNew = null;

        try
        {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e)
        {
            e.printStackTrace();
        }

        //Date resultdate = new Date(yourmilliseconds);
        return strNew;
    }

    @Override
    public void onValueSelected(Entry e, Highlight h)
    {

    }

    @Override
    public void onNothingSelected()
    {

    }

    public void calculateHosForTotalValuesInPdf(String idValue, String status, String startDate, String endDate, String startTime, String endTime)
    {


        if (status.equals("On Duty"))
        {
            TotalOnDuty += CalculateTimeDifference(startDate, startTime, endDate, endTime);
        }
        else if (status.equals("Sleep Berth"))
        {
            sleeperBerthDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            if (sleeperBerthDiff > longestSleeperBerthHour)
            {
                longestSleeperBerthHour = sleeperBerthDiff;
                longestSleeperBerthHourForSingleShift = sleeperBerthDiff;

                if (longestSleeperBerthHour < 480) // to be fixed, this counter is always counting
                {
                    TotalSleepBerth += CalculateTimeDifference(startDate, startTime, endDate, endTime);
                }

                if (longestSleeperBerthHour > 120)
                {
                    SaveSharedPreference.MinTwoHourSleeperBerth(PdfViewActivity.this, true);
                }
            }
        }
        else if (status.equals("30 Minute Break"))
        {
            long timeDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalThirtyMinuteBreak += timeDiff;
            if (timeDiff > breakHours)
            {
                breakHours = timeDiff;
                if (breakHours >= 30)
                {
                    TotalThirtyMinuteBreak = breakHours;
                }
            }
            //totalOffDutyHours += CalculateTimeDifference(startDate, startTime, endDate,endTime);
            //TotalShiftHours += CalculateTimeDifference(startDate, startTime, endDate,endTime);
        }
        else if (status.equals("Driving"))
        {
            drivingHourDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            TotalDriving += drivingHourDiff;
            if (drivingHourDiff > longestDrivingHours)
            {
                longestDrivingHours = drivingHourDiff;
            }
        }
        else if (status.equals("Off Duty"))
        {
            TotalOffDuty += CalculateTimeDifference(startDate, startTime, endDate, endTime);
            long timeDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            if (timeDiff > longestOffDutyHour)
            {
                longestOffDutyHour = timeDiff;
                longestOffDutyHourForSingleShift = timeDiff;

                if (longestOffDutyHour > 120)
                {
                    SaveSharedPreference.MinTwoHoursOffDuty(PdfViewActivity.this, true);
                }
            }
        }

        else if (status.equals("34 HR Restart"))
        {
            long timeDiff = CalculateTimeDifference(startDate, startTime, endDate, endTime);
            if (timeDiff > thirtyFourHourRestart)
            {
                thirtyFourHourRestart = timeDiff;
            }
        }



        totalOffDutyHours =  TotalThirtyMinuteBreak + TotalOffDuty + thirtyFourHourRestart;
        //  totalOffDutyHours = 1440 -(TotalOnDuty+TotalDriving+TotalSleepBerth);
        System.out.println("bh5 TotalOffDuty="+TotalOffDuty);
        System.out.println("bh5 totalOffDutyHours="+totalOffDutyHours);
        System.out.println("bh5 TotalThirtyMinuteBreak="+TotalThirtyMinuteBreak);
        System.out.println("bh5 thirtyFourHourRestart="+thirtyFourHourRestart);
        totalOnDutyHours = TotalOnDuty ;
        totalDrivingHours = TotalDriving;



    }

    public long CalculateTimeDifference(String startDate, String startTime, String endDate, String endTime)
    {
        //int days, hours, min = 0, total_minutes = 0;
        long elapsedDays = 0, elapsedHours = 0, elapsedMinutes = 0, elapsedSeconds = 0;
        long total_minutes = 0;
        {
            String tmp;
            SimpleDateFormat sdf = new SimpleDateFormat("HH.mm dd-MM-yyyy");
            SimpleDateFormat sdfs = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date dt;
            try {
                dt = sdf.parse(startTime + " " + startDate);
                tmp = sdfs.format(dt);
                startingTime = sdfs.parse(tmp);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        {
            String tmp;
            SimpleDateFormat sdf = new SimpleDateFormat("HH.mm dd-MM-yyyy");
            SimpleDateFormat sdfs = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date dt;
            try {
                dt = sdf.parse(endTime + " " + endDate);
                tmp = sdfs.format(dt);
                endingTime = sdfs.parse(tmp);
            } catch (ParseException e) {
                e.printStackTrace();
            }

            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm dd-MM-yyyy");
            Date date1 = null;
            Date date2 = null;
            date1 = startingTime; //simpleDateFormat.parse(startingTime);
            date2 = endingTime; //simpleDateFormat.parse(endingTime);

            long difference = date2.getTime() - date1.getTime();
//                if(difference<0)
//                {
//                    Date dateMax = simpleDateFormat.parse("24:00");
//                    Date dateMin = simpleDateFormat.parse("00:00");
//                    difference=(dateMax.getTime() -date1.getTime() )+(date2.getTime()-dateMin.getTime());
//                }
//                days = (int) (difference / (1000*60*60*24));
//                hours = (int) ((difference - (1000*60*60*24*days)) / (1000*60*60));
//                min = (int) (difference - (1000*60*60*24*days) - (1000*60*60*hours)) / (1000*60);
//                Log.i("log_tag", "Days: "+days+" Hours: "+hours+", Mins: "+min);
//                //int minutesDiffrence = 60 - min;
//                total_minutes = (hours*60)+min;
//                System.out.println("total minutes --> "+total_minutes+" minutes");
            //System.out.println("difference --> "+min+" minutes");
            long secondsInMilli = 1000;
            long minutesInMilli = secondsInMilli * 60;
            long hoursInMilli = minutesInMilli * 60;
            long daysInMilli = hoursInMilli * 24;

            elapsedDays = difference / daysInMilli;
            difference = difference % daysInMilli;

            elapsedHours = difference / hoursInMilli;
            difference = difference % hoursInMilli;

            elapsedMinutes = difference / minutesInMilli;
            difference = difference % minutesInMilli;

            elapsedSeconds = difference / secondsInMilli;

                /*System.out.printf(
                        "%d days, %d hours, %d minutes, %d seconds%n",
                        elapsedDays, elapsedHours, elapsedMinutes, elapsedSeconds);*/

            total_minutes = (elapsedDays * 1440) + (elapsedHours * 60) + elapsedMinutes;
            //System.out.println("Total Minutes ----> "+total_minutes);
        }
        return total_minutes;
    }

    //for generateing specific standard file name
    public String CreateCSVfileName()
    {
        // last name 5 letter+last 2 of liscence number+sum of all numeric digits of liscence only 2 last+mmddyy+"-"+“000000000”

        String dnm = driver_name.replaceAll("\\s+", " ");
        String[] dname = dnm.split(Pattern.quote(" "));
        String lastName = dname[1];
        String lname = "";

        if (lastName.length() >= 5) {

            lname = lastName;
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append(lastName);
            int len = lastName.length();
            int count = 5 - len;
            for (int i = 0; i < count; i++) {
                sb.append("_");
            }
            lname = sb.toString().trim();

        }

        //liscen 2 digit
        String liscNo= SaveSharedPreference.getLicense_no(context);
        String last2digitoflisc="";
        if(liscNo!=null) {
            last2digitoflisc = liscNo.length() > 2 ? liscNo.substring(liscNo.length() - 2) : liscNo;
        }else{
            last2digitoflisc="00";
        }
        // sum of numbers
        int sum = 0;
        for(int i = 0; i < liscNo.length() ; i++){
            if( Character.isDigit(liscNo.charAt(i)) ){
                sum = sum + Character.getNumericValue(liscNo.charAt(i));
            }
        }
        String str=String.valueOf(sum);
        String finalSum="";
        if(str.length()>=2) {
            finalSum = str.length() > 2 ? str.substring(str.length() - 2) : str;
        }else
        {
            finalSum="0"+str;
        }
        // date val
        Date date = new Date() ;
        String d = new SimpleDateFormat("MMDDyy").format(date);
        String end="000000000";
        String finalFileNameForCSV=lname+last2digitoflisc+finalSum+d+end;


        return finalFileNameForCSV;

    }

    public void CreateAndSendCSVfileViaMail()
    {


        ArrayList lineDataCheckValueList= new ArrayList();
        final File CSVFile;

        CSVWriter writer = null;
        //  String MyFileName="MYcsvfile";
        MyFileName=CreateCSVfileName();

        CSVFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),"");
        if (!CSVFile.exists())
        {
            CSVFile.mkdir();
        }
        String endwebformat="&#13;";
        //prepare data to write in CSV
        String HeaderTitle="ELD File Header Segment";
        webbuilder.append(HeaderTitle+":"+endwebformat);
        String dnm= driver_name.replaceAll("\\s+"," ");
        String []dname=dnm.split(Pattern.quote(" "));
        CsvDataModel cdm=new CsvDataModel();
        //line 1 data
        cdm.setDriverLastName(dname[1]);
        cdm.setDriverFirstName(dname[0]);
        cdm.setEldUserName(""+driver_id);
        cdm.setdLiscenceState(""+license_state);
        cdm.setdLiscenceNumber(""+SaveSharedPreference.getLicense_no(context));
        String row1=cdm.getDriverLastName()+","+cdm.getDriverFirstName()+","+cdm.getEldUserName()+","+cdm.getdLiscenceState()+","+cdm.getdLiscenceNumber();


        String lineadtacheckROW1= String.format("%2s",ConversionHelper.getLineDataCheckValue(row1));
        Log.e("PDF","PDF  CSV row1 stirng = "+row1);
        Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW1);
        lineDataCheckValueList.add(lineadtacheckROW1);
        webbuilder.append(row1+","+lineadtacheckROW1+endwebformat);
        //line 2 data
        String cod[];
        if(co_driver_name.equalsIgnoreCase("0") || co_driver_name==null)
        {
            cod=new String[]{"",""};
            co_driver_name="";
        }else{
            String codnm= driver_name.replaceAll("\\s+"," ");
            cod=codnm.split(Pattern.quote(" "));
        }



        cdm.setCoDriverLastName(""+cod[1]);
        cdm.setCoDriverfirstName(""+cod[0]);
        cdm.setEldUsernameForCoDriver(co_driver_name);
        String row2=cdm.getCoDriverLastName()+","+cdm.getCoDriverfirstName()+","+cdm.getEldUsernameForCoDriver();
        String lineadtacheckROW2= String.format("%2s",ConversionHelper.getLineDataCheckValue(row2));
        Log.e("PDF","PDF  CSV row1 stirng = "+row2);
        Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW2);
        lineDataCheckValueList.add(lineadtacheckROW2);
        cdm.setLineDataCheck(lineadtacheckROW2);
        webbuilder.append(row2+","+lineadtacheckROW2+endwebformat);
        //line 3 data
        cdm.setCmvPowerUnitN(""+tractor_no);
        Pattern p = Pattern.compile("[^a-zA-Z0-9]");
        if("".equals(vin_number) || "0".equals(vin_number) || vin_number==null)
        {
            vin_number="00000000000000000";
        }else if(p.matcher(vin_number).find()==true)
        {
            vin_number = vin_number.replaceAll("[^A-Za-z0-9 ]", "0");
            vin_number = vin_number.trim();

        }
        if(vin_number.length()<17){
            vin_number=vin_number+"00000000000000000";
            vin_number=vin_number.substring(0,17).toUpperCase();
        }
        String VinAfterCheckDigit = ConversionHelper.getVinValidationDigitCheck(vin_number);
        cdm.setVinN(""+VinAfterCheckDigit);
        trailer_no = trailer_no.replaceAll("[-+^,#`?';@.!\\\\/]*", "");

        cdm.setTrailerNo(""+trailer_no);
        String row3 = cdm.getCmvPowerUnitN()+","+cdm.getVinN()+","+cdm.getTrailerNo();
        String lineadtacheckROW3 = String.format("%2s",ConversionHelper.getLineDataCheckValue(row3));
        Log.e("PDF","PDF  CSV row1 stirng = "+row3);
        Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW3);
        lineDataCheckValueList.add(lineadtacheckROW3);
        // cdm.setLineDataCheck(lineadtacheckROW3);
        webbuilder.append(row3+","+lineadtacheckROW3+endwebformat);
        //line 4 data
        cdm.setUsDOTno(""+us_dot);
        cdm.setCarrierName(""+carrier_name);
        cdm.setMultidayBasicUsed(""+SaveSharedPreference.getNoOfDays(context));
        //set value from form and manner after added start time column// or its trip start time ?

        String inputPattern4 = "HH:mm:ss";
        String outputPattern4 = "HHmmss";
        SimpleDateFormat inputFormat3 = new SimpleDateFormat(inputPattern4);
        SimpleDateFormat outputFormat3 = new SimpleDateFormat(outputPattern4);
        inputFormat3.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        outputFormat3.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date time = null;
        String formatteedtime2 = null;
        try {
            time = inputFormat3.parse(trip_start_time);
            formatteedtime2 = outputFormat3.format(time);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        cdm.setHr24StartingTime(""+formatteedtime2);
        String getDiverTimeZoneId = SaveSharedPreference.getTimeZoneId(context);
        if ("15".equals(getDiverTimeZoneId))
        {
            getDiverTimeZoneId = "6";
        }
        else if("11".equals(getDiverTimeZoneId))
        {
            getDiverTimeZoneId = "5";
        }
        else if("5".equals(getDiverTimeZoneId))
        {
            getDiverTimeZoneId = "8";
        }
        else if("9".equals(getDiverTimeZoneId))
        {
            getDiverTimeZoneId = "7";
        }
        else if("10".equals(getDiverTimeZoneId))
        {
            getDiverTimeZoneId = "10";
        }
        cdm.setTimeZoneOffsetFromUTC(getDiverTimeZoneId);
        String row4=cdm.getUsDOTno()+","+cdm.getCarrierName()+","+cdm.getMultidayBasicUsed()+","+cdm.getHr24StartingTime()+","+cdm.getTimeZoneOffsetFromUTC();
        String lineadtacheckROW4= String.format("%2s",ConversionHelper.getLineDataCheckValue(row4));
        Log.e("PDF","PDF  CSV row1 stirng = "+row4);
        Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW4);
        lineDataCheckValueList.add(lineadtacheckROW4);
        //  cdm.setLineDataCheck(lineadtacheckROW4);
        webbuilder.append(row4+","+lineadtacheckROW4+endwebformat);
        //line 5 data
        String mystring[]=formmannerRecordsList.get(0).getFm_trip_id().split(Pattern.quote("|"));
        cdm.setShippingDocNumber(""+mystring[0]);
        cdm.setExemptDriverConfiguration(""+exempt_driver_status);
        String row5=cdm.getShippingDocNumber()+","+cdm.getExemptDriverConfiguration();
        String lineadtacheckROW5= String.format("%2s",ConversionHelper.getLineDataCheckValue(row5));
        Log.e("PDF","PDF  CSV row1 stirng = "+row5);
        Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW5);
        lineDataCheckValueList.add(lineadtacheckROW5);
        //cdm.setLineDataCheck(lineadtacheckROW5);
        webbuilder.append(row5+","+lineadtacheckROW5+endwebformat);
        //line 6 data
        LocationInfoModel locmodel1 = SaveSharedPreference.getLocationInfoModel(context);
        String inputPattern = "yyyy-MM-dd";
        String outputPattern = "MMddyy";
        SimpleDateFormat inputFormat = new SimpleDateFormat(inputPattern);
        SimpleDateFormat outputFormat = new SimpleDateFormat(outputPattern);
        inputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        outputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateConverted = null;
        String formatedDate = null;

        try {
            dateConverted = inputFormat.parse(GetCurrentDateForDB());
            formatedDate = outputFormat.format(dateConverted);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String abc=GetCurrentTimeStringFormat().replace(".", ":");
        System.out.println("dd=="+abc);
        String inputPattern1 = "HH:mm";
        String outputPattern1 = "HHmmss";
        SimpleDateFormat inputFormat1 = new SimpleDateFormat(inputPattern1);
        SimpleDateFormat outputFormat1 = new SimpleDateFormat(outputPattern1);
        inputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        outputFormat.setTimeZone(TimeZone.getTimeZone(driverTimeZone));

        //  Date time = null;
        String formatteedtime = null;

        try {
            dateConverted = inputFormat1.parse(abc);
            formatteedtime = outputFormat1.format(dateConverted);
        } catch (ParseException e) {
            e.printStackTrace();
        }


        cdm.setDate_cureent(""+formatedDate);
        cdm.setTime_current(""+formatteedtime);
        cdm.setLattitude(""+locmodel1.getLat());
        cdm.setLongitude(""+locmodel1.getLon());

        double d = Double.parseDouble(formmannerRecordsList.get(0).getFm_miles_today());
        int total_vehicles_miles = (int) d;
        if ( total_vehicles_miles < 0 )
        {
            total_vehicles_miles = 0;
        }
        if(total_vehicles_miles > 9999999){
            total_vehicles_miles = 0;
        }

        cdm.setTotalVehicleMiles(""+total_vehicles_miles);
        cdm.setEngineHours(""+end_engine_HRS);
        String row6=cdm.getDate_cureent()+","+cdm.getTime_current()+","+cdm.getLattitude()+","+cdm.getLongitude()+","+cdm.getTotalVehicleMiles()+","+cdm.getEngineHours();
        String lineadtacheckROW6= String.format("%2s",ConversionHelper.getLineDataCheckValue(row6));
        Log.e("PDF","PDF  CSV row1 stirng = "+row6);
        Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW6);
        lineDataCheckValueList.add(lineadtacheckROW6);
        //cdm.setLineDataCheck(lineadtacheckROW6);
        webbuilder.append(row6+","+lineadtacheckROW6+endwebformat);

        //line 7 data
        cdm.setRegistrationId("000Q");
        cdm.setEldIdentifier("060215");
        System.out.println("bh call line 7 data "+authDataValue);
        cdm.setEldAuthValue(""+authDataValue);
        cdm.setOutputFileComment(""+EnteredComments);
        String row7=cdm.getRegistrationId()+","+cdm.getEldIdentifier()+","+cdm.getEldAuthValue()+","+cdm.getOutputFileComment();
        String lineadtacheckROW7= String.format("%2s",ConversionHelper.getLineDataCheckValue(row7));
        Log.e("PDF","PDF  CSV row1 stirng = "+row6);
        Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW7);
        lineDataCheckValueList.add(lineadtacheckROW7);
        webbuilder.append(row7+","+lineadtacheckROW7+endwebformat);
        // cdm.setLineDataCheck(lineadtacheckROW7);
        //? line data check value ??

/////////////////
        //Userlist data values
//        UserListModel uml=new UserListModel();
//        uml.setFirstName(dname[0]);
//        uml.setLastName(dname[1]);
//        uml.setEldAccountType("");
//        uml.setOrderNumber(""+formAndMannerRecordID);
//        uml.setLineDataCheckValue("-");
        //for co driver
        // UserListModel uml2=new UserListModel();

        File file = new File(CSVFile+"/"+MyFileName + ".csv");
        if (file.exists())
        {
            if (file.delete())
            {
                mycsFile = new File(CSVFile+"/"+MyFileName + ".csv");

                /*final Handler handler = new Handler();
                handler.postDelayed(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        mycsFile = new File(CSVFile+"/"+MyFileName + ".csv");
                    }
                }, 2000);*/

            }
            else
            {
                Toast.makeText(this, "Couldn't delete old csv file please try again", Toast.LENGTH_LONG).show();
            }
        }
        else
        {
            mycsFile = new File(CSVFile+"/"+MyFileName + ".csv");
        }



        try {
            writer = new CSVWriter(new FileWriter(mycsFile),',',writer.NO_QUOTE_CHARACTER,"\r");
            List<String[]> data = new ArrayList<String[]>();
            data.add(new String[] {HeaderTitle+":"});
            data.add(new String[] {cdm.getDriverLastName(), cdm.getDriverFirstName(),cdm.getEldUserName(),cdm.getdLiscenceState(),cdm.getdLiscenceNumber(),lineadtacheckROW1});
            data.add(new String[] {cdm.getCoDriverLastName(),cdm.getCoDriverfirstName(),cdm.getEldUsernameForCoDriver(),lineadtacheckROW2});
            data.add(new String[] {cdm.getCmvPowerUnitN(),cdm.getVinN(),cdm.getTrailerNo(),lineadtacheckROW3});
            data.add(new String[] {cdm.getUsDOTno(),cdm.getCarrierName(),cdm.getMultidayBasicUsed(),cdm.getHr24StartingTime(),cdm.getTimeZoneOffsetFromUTC(), lineadtacheckROW4});
            data.add(new String[] {cdm.getShippingDocNumber(),cdm.getExemptDriverConfiguration(),lineadtacheckROW5});
            data.add(new String[] {cdm.getDate_cureent(),cdm.getTime_current(),cdm.getLattitude(),cdm.getLongitude(),cdm.getTotalVehicleMiles(), cdm.getEngineHours(),lineadtacheckROW6});
            data.add(new String[] {cdm.getRegistrationId(),cdm.getEldIdentifier(),cdm.getEldAuthValue(),cdm.getOutputFileComment(),lineadtacheckROW7});
            //list data starts

            String userlistHeader="User List:";
            data.add(new String[] {"User List:"});
            webbuilder.append(userlistHeader+endwebformat);
            //list of drivers and co drivers that used this ELD from Form and Manner table
            //loop records with   data.add(new String[] {loop rords});
            System.out.println("csv umllist"+umlist.size());
            if(!umlist.isEmpty()) {
                for (int i =0; i <umlist.size(); i++) {
                    UserListModel umlModel=umlist.get(i);
                    String row9=umlModel.getOrderNumber()+","+umlModel.getEldAccountType()+","+umlModel.getLastName()+","+ umlModel.getFirstName();
                    String lineadtacheckROW9= String.format("%2s",ConversionHelper.getLineDataCheckValue(row9));
                    Log.e("PDF","PDF  CSV row1 stirng = "+"i="+i+"  "+row9);
                    Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW9);
                    lineDataCheckValueList.add(lineadtacheckROW9);
                    webbuilder.append(row9+","+lineadtacheckROW9+endwebformat);
                    data.add(new String[]{umlModel.getOrderNumber(), umlModel.getEldAccountType(), umlModel.getLastName(), umlModel.getFirstName(),lineadtacheckROW9});
                }
            }
            /////////////////////////////////////////////////////////////
            //loop records with   data.add(new String[] {loop rords});
            Log.e("PDF",".................CMV...List.......................... =");
            data.add(new String[] {"CMV List:"});
            String cmvlistheader="CMV List:";
            webbuilder.append(cmvlistheader+endwebformat);
            if(!cmvlist.isEmpty()) {
                for (int i =0; i <cmvlist.size(); i++) {
                    CMVlistModel cmvModel=cmvlist.get(i);
                    String row10=cmvModel.getOrderNumber()+","+cmvModel.getUnitNumber()+","+cmvModel.getVinNum();
                    String lineadtacheckROW10= String.format("%2s",ConversionHelper.getLineDataCheckValue(row10));

                    Log.e("PDF","PDF  CSV row1 stirng = "+"i="+i+"  "+row10);
                    Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW10);
                    lineDataCheckValueList.add(lineadtacheckROW10.trim());
                    webbuilder.append(row10+","+lineadtacheckROW10+endwebformat);
                    data.add(new String[]{cmvModel.getOrderNumber(), cmvModel.getUnitNumber(), cmvModel.getVinNum(),lineadtacheckROW10});
                }
            }
            ///////////////////////////////////////////////////////////
            //loop records with   data.add(new String[] {loop rords});
            Log.e("PDF",".................ELD Event List:.......................... =");
            data.add(new String[] {"ELD Event List:"});
            String eldeventlisheader="ELD Event List:";
            webbuilder.append(eldeventlisheader+endwebformat);
            if(!eldEventlist.isEmpty()) {
                for (int i =0; i <eldEventlist.size(); i++)
                {
                    ELDeventListModel eldevmodel=eldEventlist.get(i);
//                      take first driver data
                    //     EldLoginLogoutReport eml=eldLoginLogoutReportList.get(0);


//                    String eventDataRow=eldevmodel.getSequenceNo()+eldevmodel.getRecord_status()+ eldevmodel.getRecord_origin()+ eldevmodel.getEventType()+eldevmodel.getEventCode()+eldevmodel.getRecord_date()+eldevmodel.getRecord_time()+eldevmodel.getVehicle_miles()+eldevmodel.getEngine_hours()+
//                            eldevmodel.getR_latitude()+eldevmodel.getR_longitude()+eldevmodel.getDistance()+eldevmodel.getOrderNo_forCMV()+
//                            eldevmodel.getOrderNo_forOriginator()+eldevmodel.getMalfunction_indicator_status()+eldevmodel.getData_dignostics_event_indicator_status();
//
                    // as per doc
                    String eventDataRow=eldevmodel.getEventType()+","+ eldevmodel.getEventCode()+","+ eldevmodel.getRecord_date()+","+eldevmodel.getRecord_time()+","+eldevmodel.getRecord_date()+","+eldevmodel.getRecord_time()
                            +","+cdm.getTotalVehicleMiles()+","+cdm.getEngineHours()+","+cdm.getLattitude()+","+cdm.getLongitude()+","+cdm.getCmvPowerUnitN()+","+cdm.getEldUserName();

                    String eventDatacheckROW= String.format("%2s",ConversionHelper.getEventDataCheckValue(eventDataRow));

                    Log.e("PDF","PDF  CSV row1 stirng = "+"i="+i+"  "+eventDataRow);
                    Log.e("PDF","PDF  CSV row1 EVENT data check val  = "+eventDatacheckROW);

                    String row11=eldevmodel.getSequenceNo()+","+eldevmodel.getRecord_status()+","+ eldevmodel.getRecord_origin()+","+eldevmodel.getEventType()+","+eldevmodel.getEventCode()+","+eldevmodel.getRecord_date()+","+eldevmodel.getRecord_time()+","+eldevmodel.getVehicle_miles()+","+eldevmodel.getEngine_hours()+","+
                            eldevmodel.getR_latitude()+","+eldevmodel.getR_longitude()+","+eldevmodel.getDistance()+","+eldevmodel.getOrderNo_forCMV()+","+
                            eldevmodel.getOrderNo_forOriginator()+","+eldevmodel.getMalfunction_indicator_status()+","+eldevmodel.getData_dignostics_event_indicator_status()+","+eventDatacheckROW;
                    String lineadtacheckROW11= String.format("%2s",ConversionHelper.getLineDataCheckValue(row11));
                    Log.e("PDF","PDF  CSV row1 stirng = "+"i="+i+"  "+row11);
                    Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW11);
                    Log.e("PDF","-------------------------------------------- =");
                    lineDataCheckValueList.add(lineadtacheckROW11);

                    webbuilder.append(row11+","+lineadtacheckROW11+endwebformat);
                    data.add(new String[]{eldevmodel.getSequenceNo(), eldevmodel.getRecord_status(), eldevmodel.getRecord_origin(), eldevmodel.getEventType(),eldevmodel.getEventCode(),eldevmodel.getRecord_date(),eldevmodel.getRecord_time(),eldevmodel.getVehicle_miles(),eldevmodel.getEngine_hours(),
                            eldevmodel.getR_latitude(),eldevmodel.getR_longitude(),eldevmodel.getDistance(),eldevmodel.getOrderNo_forCMV(),
                            eldevmodel.getOrderNo_forOriginator(),eldevmodel.getMalfunction_indicator_status(),eldevmodel.getData_dignostics_event_indicator_status(),eventDatacheckROW,lineadtacheckROW11});
                }
            }
            /////////////////////////////////////////////////////////



            data.add(new String[] {"ELD Event Annotations or Comments:"});
            String annotaionheader="ELD Event Annotations or Comments:";
            webbuilder.append(annotaionheader+endwebformat);

            // comment and annotation list :
            if(!eldCommentsList.isEmpty()) {
                for (int i =0; i <eldCommentsList.size(); i++) {
                    ELDEventAnnotationsCommentsModel commentAnnotateModel  = eldCommentsList.get(i);
                    String row15=commentAnnotateModel.getSequenceNo()+","+commentAnnotateModel.getEldUserNameOFRecordOriginator()+","+commentAnnotateModel.getCommentOrAnnotationText()+","+commentAnnotateModel.getEvent_date()+","+commentAnnotateModel.getEvent_time()+","+commentAnnotateModel.getDriversLocationDescription();
                    String lineadtacheckROW15= String.format("%2s",ConversionHelper.getLineDataCheckValue(row15));

                    Log.e("PDF","PDF  CSV row Annotate stirng = "+"i="+i+"  "+row15);
                    Log.e("PDF","PDF  CSV row1 Annotate data check val  = "+lineadtacheckROW15);
                    lineDataCheckValueList.add(lineadtacheckROW15.trim());
                    webbuilder.append(row15+","+lineadtacheckROW15+endwebformat);
                    data.add(new String[]{commentAnnotateModel.getSequenceNo(), commentAnnotateModel.getEldUserNameOFRecordOriginator(),commentAnnotateModel.getCommentOrAnnotationText(),commentAnnotateModel.getEvent_date(),commentAnnotateModel.getEvent_time(), commentAnnotateModel.getDriversLocationDescription(),lineadtacheckROW15});
                }
            }

            //  data.add(new String[] {"-","-","-","-","-","-","-",";"});

            data.add(new String[] {"Driver's Certification/Recertification Actions:"});
            String drivrcertheader="Driver's Certification/Recertification Actions:";
            webbuilder.append(drivrcertheader+endwebformat);
            // data.add(new String[] {"-","-","-","-","-","-","-","-"});

            data.add(new String[] {"Malfunctions and Data Diagnostic Events:"});
            String malfunheader="Malfunctions and Data Diagnostic Events:";
            webbuilder.append(malfunheader+endwebformat);
            // data.add(new String[] {"-","-","-","-","-","-","-","-"});

            Log.e("PDF",".................ELD Login/Logout Report...................... =");
            data.add(new String[] {"ELD Login/Logout Report:"});
            String loginheader="ELD Login/Logout Report:";
            webbuilder.append(loginheader+endwebformat);
            if(!eldLoginLogoutAllReportList.isEmpty()) {
                for (int i =0; i <eldLoginLogoutAllReportList.size(); i++) {
                    CSVLoginLogoutDBmodel eldloginModel=eldLoginLogoutAllReportList.get(i);
                    if(eldloginModel.getTotal_engine_hours() != null)
                    {
                        if(eldloginModel.getTotal_engine_hours().equals(""))
                        {
                            eldloginModel.setTotal_engine_hours("0.0");
                        }else{

                            double enghour = Double.parseDouble(eldloginModel.getTotal_engine_hours());

                            if(enghour > 99999 )
                            {
                                eldloginModel.setTotal_engine_hours("0.0");
                                enghour=0.0;
                            }
                                String parsed_engine_hours=String.format("%.1f",enghour);

                            eldloginModel.setTotal_engine_hours(""+parsed_engine_hours);

                        }

                    }
                     String row12=eldloginModel.getSequenceNO()+","+eldloginModel.getEventCode()+","+ eldloginModel.getEld_user_name()+","+eldloginModel.getEventDate()+","+eldloginModel.getEventTime()+","+eldloginModel.getTotal_vehicle_miles()+","+eldloginModel.getTotal_engine_hours();
                    String lineadtacheckROW12= String.format("%2s",ConversionHelper.getLineDataCheckValue(row12));
                    Log.e("PDF","PDF  CSV row1 stirng = "+"i="+i+"  "+row12);
                    Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW12);
                    lineDataCheckValueList.add(lineadtacheckROW12);
                    webbuilder.append(row12+","+lineadtacheckROW12+endwebformat);
                    data.add(new String[]{eldloginModel.getSequenceNO(), eldloginModel.getEventCode(), eldloginModel.getEld_user_name(),eldloginModel.getEventDate(),eldloginModel.getEventTime(),eldloginModel.getTotal_vehicle_miles(),eldloginModel.getTotal_engine_hours(),lineadtacheckROW12});
                }
            }

//
//            if(!eldLoginLogoutReportList.isEmpty()) {
//                for (int i =0; i <eldLoginLogoutReportList.size(); i++) {
//                    EldLoginLogoutReport eldloginModel=eldLoginLogoutReportList.get(i);
//                    String row12=eldloginModel.getSequenceNo()+","+eldloginModel.getEventCode()+","+ eldloginModel.getUsername()+","+eldloginModel.getRecord_date()+","+eldloginModel.getRecord_time()+","+eldloginModel.getVehicle_miles()+","+eldloginModel.getEngine_hours();
//                    String lineadtacheckROW12= String.format("%2s",ConversionHelper.getLineDataCheckValue(row12));
//                    Log.e("PDF","PDF  CSV row1 stirng = "+"i="+i+"  "+row12);
//                    Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW12);
//                    lineDataCheckValueList.add(lineadtacheckROW12);
//                    data.add(new String[]{eldloginModel.getSequenceNo(), eldloginModel.getEventCode(), eldloginModel.getUsername(),eldloginModel.getRecord_date(),eldloginModel.getRecord_time(),eldloginModel.getVehicle_miles(),eldloginModel.getEngine_hours(),lineadtacheckROW12});
//                }
//            }
            Log.e("PDF",".................CMV Engine Power-Up and Shut Down Activity..................... =");
            data.add(new String[] {"CMV Engine Power-Up and Shut Down Activity:"});
            String enginheader="CMV Engine Power-Up and Shut Down Activity:";
            webbuilder.append(enginheader+endwebformat);

            if(!eldEngineAllReportList.isEmpty()) {
                for (int i =0; i <eldEngineAllReportList.size(); i++) {
                    CSVEngineActivityDbmodel eldEngineModel=eldEngineAllReportList.get(i);

                    if(eldEngineModel.getTotal_engine_hours() !=null)
                    {
                        if(eldEngineModel.getTotal_engine_hours().equals(""))
                        {
                            eldEngineModel.setTotal_engine_hours("0.0");
                        }else
                        {
                            double enhr = Double.parseDouble(eldEngineModel.getTotal_engine_hours());
                            if(enhr > 99999)
                            {
                                eldEngineModel.setTotal_engine_hours("0.0");
                                enhr=0.0;
                            }
                            eldEngineModel.setTotal_engine_hours(""+enhr);
                        }
                    }


                    eldEngineModel.setCMVvin(eldEngineModel.getCMVvin().trim().replaceAll("[OQ]", "0"));
                    eldEngineModel.setCMVvin(eldEngineModel.getCMVvin().trim().replaceAll("[I]", "1"));

                    if("".equals(eldEngineModel.getCMVvin()) || "0".equals(eldEngineModel.getCMVvin()) || eldEngineModel.getCMVvin()==null)
                    {
                        eldEngineModel.setCMVvin("00000000000000000");
                    }else {
                        if (p.matcher(eldEngineModel.getCMVvin()).find() == true) {
                            eldEngineModel.getCMVvin().replaceAll("[^A-Za-z0-9 ]", "0");
                            eldEngineModel.getCMVvin().trim();
                        }


                    }
                    if(eldEngineModel.getCMVvin().trim().length()<17){
                        eldEngineModel.setCMVvin(eldEngineModel.getCMVvin().trim()+"00000000000000000");
                        eldEngineModel.setCMVvin(eldEngineModel.getCMVvin().substring(0,17).toUpperCase());
                    }

                    if(eldEngineModel.getCMVvin().length() > 17)
                    {
                        eldEngineModel.setCMVvin( eldEngineModel.getCMVvin().substring(0,17).toUpperCase());
                    }



                    String row13=eldEngineModel.getSequenceNO()+","+eldEngineModel.getEventCode()+","+eldEngineModel.getEvenstDate()+","+eldEngineModel.getEventTime()+","+eldEngineModel.getTotal_vehicle_miles()+","+eldEngineModel.getTotal_engine_hours()+","+eldEngineModel.getE_lattitude()+","+eldEngineModel.getE_longitude()+","+eldEngineModel.getCMVpowerUnitNo()+","+eldEngineModel.getCMVvin()+","+eldEngineModel.getTrailerNo()+","+eldEngineModel.getShipping_doc_number();

                    String lineadtacheckROW13= String.format("%2s",ConversionHelper.getLineDataCheckValue(row13));
                    Log.e("PDF","PDF  CSV row1 stirng = "+"i="+i+"  "+row13);
                    Log.e("PDF","PDF  CSV row1 line data check val  = "+lineadtacheckROW13);
                    lineDataCheckValueList.add(lineadtacheckROW13);
                    webbuilder.append(row13+","+lineadtacheckROW13+endwebformat);
                    data.add(new String[]{eldEngineModel.getSequenceNO(),eldEngineModel.getEventCode(),eldEngineModel.getEvenstDate(),eldEngineModel.getEventTime(),eldEngineModel.getTotal_vehicle_miles(),eldEngineModel.getTotal_engine_hours(),eldEngineModel.getE_lattitude(),eldEngineModel.getE_longitude(),eldEngineModel.getCMVpowerUnitNo(),eldEngineModel.getCMVvin(),eldEngineModel.getTrailerNo(),eldEngineModel.getShipping_doc_number(),lineadtacheckROW13});
                }
            }

            data.add(new String[] {"Unidentified Driver Profile Records:"});
            String unidenfiedheader="Unidentified Driver Profile Records:";
            webbuilder.append(unidenfiedheader+endwebformat);

            // take data from unidentified logs from unidnetifed table  and make use of  start info
            Log.e("PDF","PDF  CSV row1 UNevent = "+unRecordListForCsv.toString());
            if(!unRecordListForCsv.isEmpty()) {
                for (int i =0; i < unRecordListForCsv.size(); i++) {
                    UnidentifiedRecordModelCsv eldUnRecordModel = unRecordListForCsv.get(i);

                    String eventDataRow = eldUnRecordModel.getEventType()+","+ eldUnRecordModel.getEventCode()+","+ eldUnRecordModel.getRecord_date()+","+eldUnRecordModel.getRecord_time()+","+eldUnRecordModel.getRecord_date()+","+eldUnRecordModel.getRecord_time()
                            +","+cdm.getTotalVehicleMiles()+","+cdm.getEngineHours()+","+cdm.getLattitude()+","+cdm.getLongitude()+","+cdm.getCmvPowerUnitN()+","+cdm.getEldUserName();

                    String UneventDatacheckROW = String.format("%2s", ConversionHelper.getEventDataCheckValue(eventDataRow));

                    Log.e("PDF","PDF  CSV row1 UNevent = "+"i="+i+"  "+eventDataRow);
                    Log.e("PDF","PDF  CSV row1 UNevent data check val  = "+UneventDatacheckROW);

                    String row14=eldUnRecordModel.getSequenceNo()+","+eldUnRecordModel.getRecord_status()+","+ eldUnRecordModel.getRecord_origin()+","+eldUnRecordModel.getEventType()+","+eldUnRecordModel.getEventCode()+","+eldUnRecordModel.getRecord_date()+","+eldUnRecordModel.getRecord_time()+","+eldUnRecordModel.getVehicle_miles()+","+eldUnRecordModel.getEngine_hours_un()+","+
                            eldUnRecordModel.getR_latitude()+","+eldUnRecordModel.getR_longitude()+","+eldUnRecordModel.getDistance_un()+","+eldUnRecordModel.getOrderNo_forCMV()+
                           ","+eldUnRecordModel.getMalfunction_indicator_status()+","+UneventDatacheckROW;
                    String lineadtacheckROW14= String.format("%2s", ConversionHelper.getLineDataCheckValue(row14));
                    Log.e("PDF","PDF  CSV row1 UNevent = "+"i="+i+"  "+row14);
                    Log.e("PDF","PDF  CSV row1 line data UNevent val  = "+lineadtacheckROW14);
                    Log.e("PDF","-------------------------------------------- =");
                    lineDataCheckValueList.add(lineadtacheckROW14);

                    webbuilder.append(row14+","+lineadtacheckROW14+endwebformat);
                    data.add(new String[]{eldUnRecordModel.getSequenceNo(), eldUnRecordModel.getRecord_status(), eldUnRecordModel.getRecord_origin(), eldUnRecordModel.getEventType(),eldUnRecordModel.getEventCode(),eldUnRecordModel.getRecord_date(),eldUnRecordModel.getRecord_time(),eldUnRecordModel.getVehicle_miles(),eldUnRecordModel.getEngine_hours_un(),
                            eldUnRecordModel.getR_latitude(),eldUnRecordModel.getR_longitude(),eldUnRecordModel.getDistance_un(),eldUnRecordModel.getOrderNo_forCMV(),
                           eldUnRecordModel.getMalfunction_indicator_status(),UneventDatacheckROW,lineadtacheckROW14});



                }
            }


            Log.e("TAG","data list"+lineDataCheckValueList);
            String fileDataCheckValue= ConversionHelper.FileDataCheckValue(lineDataCheckValueList);
            Log.e("TAG","fileDataCheckValue="+fileDataCheckValue);

            data.add(new String[] {"End of File:"});
            webbuilder.append("End of File:"+endwebformat);
            data.add(new String[] {fileDataCheckValue});
            webbuilder.append(fileDataCheckValue+endwebformat);
            //file data check value
            //  MakeWebServiceBodyWithData(data);
            Log.e("TAG","String to send ==="+data.toString());
            writer.writeAll(data);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }


    }

    public void MakeWebServiceApiCall()
    {

        Log.e("TAG","filebody===="+webbuilder.toString());
        Log.e("TAG","fileComment===="+"");
        Log.e("TAG","fileName===="+MyFileName);
        final MaterialDialog md= new MaterialDialog.Builder(this)
                .content("Please Wait. Processing data...")
                .progress(true, 0)
                .show();
        RequestBody body1 = new FormBody.Builder()
                .add("fileBody",  webbuilder.toString())
                .add("fileComment",EnteredComments)
                .add("fileName", MyFileName).build();

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(TMSConstant.WebServiceApitoFMCSA).post(body1).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {

                System.out.println("bh call onFailure==");
                e.printStackTrace();
                md.dismiss();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    // response fail
                    md.dismiss();
                    throw new IOException("Unexpected code " + response);

                } else {

                    String respString="";
                    //    System.out.println("bh7==="+response.body().string());
                    respString= response.body().string();
                    Log.e("TAG","bh call auth =response.body().String   respString==" + respString);
                    // String prettyJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
                    try {
                        if(respString!=null) {
                            if (!"".equals(respString)) {
                                //  JSONObject json = new JSONObject(respString);
                                Log.e("TAG", "bh call msg==:=:" + respString);
                                final String res=respString;
                                PdfViewActivity.this.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        try
                                        {
                                            new MaterialDialog.Builder(PdfViewActivity.this)
                                                    .content(res)
                                                    .positiveText("Ok")
                                                    .show();


                                        }
                                        catch (Exception e)
                                        {
                                            e.printStackTrace();
                                        }
                                    }
                                });



                            }

                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    md.dismiss();
                }


            }
        });


    }

    public String GetAuthenticaionValueFromServer(String  linedata)
    {

        //String BASE_URL_FOR_AUTH_VALUE="http://52.201.78.219/api/signature/encoded?token=";

        RequestBody body1 = new FormBody.Builder()
                .add("actualString", linedata).build();
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder().url( TMSConstant.SignatureAPI+ SaveSharedPreference.getToken(this)).post(body1).build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {

                System.out.println("bh call onFailure==");
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    // response fail
                    throw new IOException("Unexpected code " + response);
                } else {

                    String respString="";
                    //    System.out.println("bh7==="+response.body().string());
                    respString= response.body().string();
                    Log.e("TAG","bh call auth =response.body().String   respString==" + respString);
                    try {
                        if(respString!=null) {
                            if (!"".equals(respString)) {
                                JSONObject json = new JSONObject(respString);
                                Log.e("TAG", "bh call msg==:=:" + authDataValue);
                                authDataValue = json.getString("encoded_signature");
                            }

                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }


            }
        });

        return authDataValue;
    }

    public Date DateTimeFormatAsDB(String  dt)
    {
        Date dateConverted = null;
        String dbFormattedDate2 = null;
        Date nDate = null;
        try {
            String inputPattern6 = "MMddyy HHmmss";
            String outputPattern6 = "yyyy-MM-dd HH:mm:ss";
            SimpleDateFormat inputFormat6 = new SimpleDateFormat(inputPattern6);
            SimpleDateFormat outputFormat6 = new SimpleDateFormat(outputPattern6);
            inputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            outputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            dateConverted = inputFormat6.parse(dt);
            dbFormattedDate2 = outputFormat6.format(dateConverted);
            nDate=outputFormat6.parse(dbFormattedDate2);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  nDate;
    }

    public String ConvertHHMMSStimeToHH_MM(String  dateTime) throws ParseException
    {
        Date dateConverted = null;
        String mytimeString = null;
        try {
            String inputPattern6 = "HHmmss";
            String outputPattern6 = "HH.mm";
            SimpleDateFormat inputFormat6 = new SimpleDateFormat(inputPattern6);
            SimpleDateFormat outputFormat6 = new SimpleDateFormat(outputPattern6);
            //   inputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            // outputFormat6.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
            dateConverted = inputFormat6.parse(dateTime);
            mytimeString = outputFormat6.format(dateConverted);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mytimeString;
    }

    public Date ConvertStringToDate(String  dateTime) throws ParseException
    {
        DateFormat formatter ;
        Date date ;
        formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        date = formatter.parse(dateTime);
        System.out.println("bhargav converted date--> "+date);

        return date;
    }

    @Override
    public void onBackPressed()
    {
        this.finish();
    }

    public void ShowMessage(String msg, Context context)
    {
        if (!PdfViewActivity.this.isFinishing())
        {
            AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.AppCompatAlertDialogStyle);
            builder.setTitle("The Tms");
            builder.setMessage(msg);
            builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
            {
                @Override
                public void onClick(DialogInterface dialog, int which)
                {
                    dialog.dismiss();
                }
            });

            builder.show();
        }
    }

}

class Base64ImageProvider extends AbstractImageProvider
{
    @Override
    public Image retrieve(String src) {
        int pos = src.indexOf("base64,");
        try {
            if (src.startsWith("data") && pos > 0) {
                byte[] img = Base64.decode(src.substring(pos + 7));
                return Image.getInstance(img);
            }
            else {
                return Image.getInstance(src);
            }
        } catch (BadElementException ex) {
            return null;
        } catch (IOException ex) {
            return null;
        }
    }

    @Override
    public String getImageRootPath() {
        return null;
    }





}
