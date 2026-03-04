package com.the_tms.camera;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.the_tms.ui.activity.CustomApplication;
import com.the_tms.ui.activity.DriverStatusActivity;
import com.the_tms.utils.DBLogs;
import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.ui.activity.CustomApplication.offlineDateTime;
import static com.the_tms.ui.activity.DriverStatusActivity.city;
import static com.the_tms.ui.activity.DriverStatusActivity.differenceToBeUploaded;
import static com.the_tms.ui.activity.DriverStatusActivity.driver_status_changed;
import static com.the_tms.ui.activity.DriverStatusActivity.end_trip;
import static com.the_tms.ui.activity.DriverStatusActivity.fuel_type;
import static com.the_tms.ui.activity.DriverStatusActivity.getCurrentStatus;
import static com.the_tms.ui.activity.DriverStatusActivity.getEngine_speed;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_distance_travelled;
import static com.the_tms.ui.activity.DriverStatusActivity.getTotal_engine_hrs;
import static com.the_tms.ui.activity.DriverStatusActivity.odometerFinalReading;
import static com.the_tms.ui.activity.DriverStatusActivity.start_trip;
import static com.the_tms.ui.activity.DriverStatusActivity.state;
import static com.the_tms.ui.activity.DriverStatusActivity.trailer_unit_no;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_id;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_status_changed;
import static com.the_tms.ui.activity.DriverStatusActivity.trip_status_value;
import static com.the_tms.ui.activity.DriverStatusActivity.truck_unit_no;
import static com.the_tms.ui.activity.DriverStatusActivity.engine_speed;
import static com.the_tms.ui.base.BaseActivity.bluetoothConnectedStatus;
import static com.the_tms.ui.base.BaseActivity.driverTimeZone;
import static com.the_tms.ui.base.BaseActivity.exemptionSelected;
import static com.the_tms.ui.base.BaseActivity.hosErrorId;
import static com.the_tms.ui.base.BaseActivity.hoursOfDrivenTime;
import static com.the_tms.ui.base.BaseActivity.hoursOfNotDrivenTime;
import static com.the_tms.ui.activity.DriverStatusActivity.total_distance_travelled;
import static com.the_tms.ui.activity.DriverStatusActivity.total_engine_hrs;
import static com.the_tms.ui.base.BaseActivity.versionName;
import static com.the_tms.ui.base.BaseActivity.weeklyDrivenHours;
import static com.the_tms.utils.TMSConstant.UploadLogsAPI;

/**
 * Created by Amlan on 5/16/2017.
 */

public class InvokeCameraDialogue extends AppCompatActivity implements View.OnClickListener
{
    private ImageView cameraBtn;
    final int REQUEST_CODE_POSTGALLERY_ONE = 1;
    final int REQUEST_CODE_POSTGALLERY_TWO = 2;
    final int REQUEST_CODE_POSTGALLERY_THREE = 3;
    final int REQUEST_CODE_POSTCROPGALLERY = 10;
    String FILE_PATH="";
    String FILE_NAME="";
    String FILE_TYPE="";
    private byte[] mByteArr = null ;
    int position = 1;
    Context mContext;
    String imagePath1 = "";
    public static File image;
    //File mFileTemp1;
    Uri mImagePagerCaptureUri1;
    String path_new1, result;
    String ImageUri1 = "";
    //String IMG_PATH1 = "";
    TextView locationTv, fuelTypeTv;
    EditText pumpAddress, gallons_purchased, pricePerGallon;
    Context context;
    DBLogs dbLogs;
    String filename;
    File f;
static InvokeCameraDialogue invokeCameraDialogue;
    Button btn_complete;
    String[] fuelTypes = {"Gasoline", "SpecialDiesel", "Gasohol", "Propane",  "LNG", "CNG", "Ethanol",  "Methanol","E-85",  "M-85",  "A55", "Biodiesel", "Diesel"};
    //com.victor.loading.rotate.RotateLoading rotateLoading;
    ProgressDialog progressDialog;
    String resp = "", msg = "";

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialogue_fueling);
        context = this;
        invokeCameraDialogue=this;
        dbLogs = new DBLogs(InvokeCameraDialogue.this);
        cameraBtn = (ImageView) findViewById(R.id.cameraBtn);
        //rotateLoading = (com.victor.loading.rotate.RotateLoading)findViewById(R.id.rotateLoading);

        path_new1 = Environment.getExternalStorageDirectory().getName() + File.separatorChar + "Android/data/" + InvokeCameraDialogue.this.getPackageName() + "/files/" + ".jpg";
        Log.d("PATHOFIMAGE1", "PATHOFIMAGE1 " + path_new1);

        //String path = Environment.getExternalStorageDirectory().getName() + File.separatorChar + "Android/data/" + MainActivity.this.getPackageName() + "/files/" + md5(upc) + ".jpg";
        //_photoFile = new File(path);

        /*mFileTemp1 = new File(path_new1);
        try
        {
            if(!mFileTemp1.exists())
            {
                mFileTemp1.getParentFile().mkdirs();
                mFileTemp1.createNewFile();
            }

        } catch (IOException e) {
            Log.e("Err", "Could not create file.", e);
        }
        Log.i("Err", path_new1);*/


        //mImagePagerCaptureUri1 = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new ContentValues());
        mContext = this;

        locationTv = (TextView)findViewById(R.id.locationTv);
        locationTv.setText(DriverStatusActivity.city+", "+ DriverStatusActivity.state);
        fuelTypeTv = (TextView)findViewById(R.id.fuelTypeTv);
        fuelTypeTv.setOnClickListener(this);

        pumpAddress = (EditText)findViewById(R.id.pumpAddress);
        gallons_purchased = (EditText)findViewById(R.id.gallons_purchased);
        pricePerGallon = (EditText)findViewById(R.id.pricePerGallon);

        btn_complete = (Button)findViewById(R.id.btn_complete);
        btn_complete.setOnClickListener(this);

        cameraBtn.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                showPicturePickerDialog(1,mContext);
            }
        });

    }

    public static InvokeCameraDialogue getInstance()
    {
        return   invokeCameraDialogue;
    }

    public void showPicturePickerDialog(final int position, final Context context)
    {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);

        // set title
        alertDialogBuilder.setTitle("The TMS");

        // set dialog message
        alertDialogBuilder
                .setMessage("Choose an option")
                .setCancelable(true)
                .setPositiveButton("Take Picture",new DialogInterface.OnClickListener()
                {
                    public void onClick(DialogInterface dialog,int id)
                    {
                        takePicture(position);
                    }
                })
                .setNegativeButton("Gallery",new DialogInterface.OnClickListener()
                {
                    public void onClick(DialogInterface dialog,int id)
                    {
                        openGallery(position);
                    }
                });

        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();
    }

    public void takePicture(int imgPos)
    {
        if(imgPos == 1)
        {
            //mImagePagerCaptureUri1 = Uri.fromFile(mFileTemp1);
            mImagePagerCaptureUri1 = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new ContentValues());
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, mImagePagerCaptureUri1);

            ImageUri1 = mImagePagerCaptureUri1.toString();
            //IMG_PATH1 = path_new1;
            startActivityForResult(takePictureIntent, 13);
        }
        else
        {
            new AlertDialog.Builder(InvokeCameraDialogue.this)
                    .setMessage("External Storeage (SD Card) is required" )
                    .setCancelable(true).create().show();
        }

    }

    public void openGallery(int imgPos)
    {
        Intent photoPickerIntent = new Intent(Intent.ACTION_PICK);
        photoPickerIntent.setType("image/*");

        if(imgPos == 1)
        {
            startActivityForResult(photoPickerIntent, REQUEST_CODE_POSTGALLERY_ONE);
        }
        else if(imgPos == 2)
        {
            startActivityForResult(photoPickerIntent, REQUEST_CODE_POSTGALLERY_TWO);
        }
        else if(imgPos == 3)
        {
            startActivityForResult(photoPickerIntent, REQUEST_CODE_POSTGALLERY_THREE);
        }
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);
        try
        {
            switch (requestCode)
            {
                case 13:
                    if(resultCode == Activity.RESULT_OK)
                    {
                        String[] projection = {
                                MediaStore.MediaColumns._ID,
                                MediaStore.Images.ImageColumns.ORIENTATION,
                                MediaStore.Images.Media.DATA
                        };
                        Cursor c = getContentResolver().query(mImagePagerCaptureUri1, projection, null, null, null);
                        c.moveToFirst();

                        //Bitmap bmp = getNewBitmap(Uri.parse(c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA))), 480);
                        Bitmap bmp = MediaStore.Images.Media.getBitmap(this.getContentResolver(), mImagePagerCaptureUri1);
                        cameraBtn.setImageBitmap(rotateImage(bmp, c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA))));
                        Log.d("PATHOFIMAGE", "PATHOFIMAGE ShowImage" + path_new1);

                        System.out.println("The Value of ImageUri ----------------> " + ImageUri1);
                        System.out.println("The Value of IMG_PATH ----------------> " + c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)));

                        imagePath1 = c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA));

                        Intent intent=new Intent(mContext, ZoomCroppingActivity.class);
                        intent.putExtra("imagepath", c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)));
                        intent.putExtra("comingfrom", "gallery");
                        startActivityForResult(intent, REQUEST_CODE_POSTCROPGALLERY);
                    }
                    break;





                case REQUEST_CODE_POSTGALLERY_ONE:
                    if(resultCode == Activity.RESULT_OK)
                    {
                        Uri imageUri=data.getData();
                        String[] filePathColumn={MediaStore.Images.Media.DATA};

                        Cursor c=getContentResolver().query(imageUri, filePathColumn, null, null, null);
                        c.moveToFirst();

                        int columnIndex=c.getColumnIndex(filePathColumn[0]);
                        String picturePath=c.getString(columnIndex);

                        c.close();

                        Intent intent=new Intent(mContext, ZoomCroppingActivity.class);
                        intent.putExtra("imagepath", picturePath);
                        intent.putExtra("comingfrom", "gallery");
                        startActivityForResult(intent, REQUEST_CODE_POSTCROPGALLERY);
                    }
                    break;

                case REQUEST_CODE_POSTCROPGALLERY:
                    if(resultCode == Activity.RESULT_OK)
                    {
                        FILE_TYPE="image/jpeg";
                        FILE_NAME="temp_photo.jpg";
                        FILE_PATH="/sdcard/temp_photo.jpg";

                        CameraImageSave cameraSaveImage = new CameraImageSave();

                        String filePath = cameraSaveImage.getImagePath();

                        try
                        {
                            Bitmap bitmap = cameraSaveImage.getBitmapFromFile(720);

                            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
                            File imagesFolder = new File(Environment.getExternalStorageDirectory(), "MyImages");
                            imagesFolder.mkdirs();
                            image = new File(imagesFolder, "IMG_" + timeStamp + ".jpg");
                            if (image.exists ()) image.delete ();
                            try
                            {
                                FileOutputStream out = new FileOutputStream(image);
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                                out.flush();
                                out.close();
                            }
                            catch (Exception e)
                            {
                                e.printStackTrace();
                            }
                            imagePath1 = ""+image;
                            System.out.println("ShopimageSelection class Message, Value of imagePath is ------------> "+imagePath1);
                            //IMG_PATH1 = imagePath1;
                            if(bitmap!=null)
                            {
                                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, stream);
                                cameraSaveImage.deleteFromFile();
                                mByteArr = stream.toByteArray();
                                bitmap = null;
                                cameraSaveImage = null;
                            }
                            Bitmap bmp = BitmapFactory.decodeByteArray(mByteArr, 0, mByteArr.length);
                            cameraBtn.setImageBitmap(bmp);

                            //callImagePostingApi(2);
                        }
                        catch(Exception e)
                        {
                            Log.e("Exception", "Exception at Create broacast class");
                            e.printStackTrace();
                        }
                    }
                    break;

            }
        }
        catch(NullPointerException npe)
        {
            npe.printStackTrace();
        }

        catch(Exception ex)
        {
            ex.printStackTrace();
        }
    }

    private Bitmap rotateImage(Bitmap bmp, String path)
    {
        Matrix matrix=new Matrix();

        ExifInterface exif = null;
        try
        {
            exif = new ExifInterface(path);
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        String orientstring = exif.getAttribute(ExifInterface.TAG_ORIENTATION);
        int orientation = orientstring != null ? Integer.parseInt(orientstring) : ExifInterface.ORIENTATION_NORMAL;
        int rotateangle = 0;
        if(orientation == ExifInterface.ORIENTATION_ROTATE_90)
            rotateangle = 90;
        if(orientation == ExifInterface.ORIENTATION_ROTATE_180)
            rotateangle = 180;
        if(orientation == ExifInterface.ORIENTATION_ROTATE_270)
            rotateangle = 270;

        matrix.setRotate(rotateangle);

        Bitmap newBit = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), matrix, true);

        return newBit;
    }

    public Bitmap getNewBitmap(Uri uri,int dimensions) throws FileNotFoundException, IOException
    {

        InputStream input = mContext.getContentResolver().openInputStream(uri);

        BitmapFactory.Options onlyBoundsOptions = new BitmapFactory.Options();
        onlyBoundsOptions.inJustDecodeBounds = true;
        onlyBoundsOptions.inDither=true;//optional
        onlyBoundsOptions.inPreferredConfig= Bitmap.Config.RGB_565;//optional
        BitmapFactory.decodeStream(input, null, onlyBoundsOptions);
        input.close();
        if ((onlyBoundsOptions.outWidth == -1) || (onlyBoundsOptions.outHeight == -1))
            return null;

        int originalSize = (onlyBoundsOptions.outHeight > onlyBoundsOptions.outWidth) ? onlyBoundsOptions.outHeight : onlyBoundsOptions.outWidth;

        double ratio = (originalSize > dimensions) ? (originalSize / dimensions) : 1.0;

        BitmapFactory.Options bitmapOptions = new BitmapFactory.Options();
        bitmapOptions.inSampleSize = getPowerOfTwoForSampleRatio(ratio);
        bitmapOptions.inDither=true;//optional
        bitmapOptions.inPreferredConfig= Bitmap.Config.RGB_565;//optional


        input = mContext.getContentResolver().openInputStream(uri);
        Bitmap bitmap = BitmapFactory.decodeStream(input, null, bitmapOptions);


        input.close();
        return bitmap;
    }

    private static int getPowerOfTwoForSampleRatio(double ratio)
    {
        int k = Integer.highestOneBit((int) Math.floor(ratio));
        if(k==0) return 2;
        else return k;
    }

    @Override
    public void onClick(View v)
    {
        switch (v.getId())
        {
            case R.id.btn_complete:
                String location = locationTv.getText().toString();
                String pumpadd =  pumpAddress.getText().toString();
                String typeOfFuel = fuelTypeTv.getText().toString();
                String puchasedGallons = gallons_purchased.getText().toString();
                String pricePerGallons = pricePerGallon.getText().toString();
                if (!"".equals(puchasedGallons.trim()) && !puchasedGallons.isEmpty() && !"".equals(pricePerGallons))
                {
                    UploadFuelingDataOntoServer(location, pumpadd, typeOfFuel, puchasedGallons, pricePerGallons);
                }
                else
                {
                    Toast.makeText(mContext, "Please fill in all the details", Toast.LENGTH_LONG).show();
                }

                /*UploadFuelingData formAndManner = new UploadFuelingData(location, pumpadd, typeOfFuel, puchasedGallons, pricePerGallons);
                try
                {
                    result = formAndManner.execute(UploadLogsAPI+ SaveSharedPreference.getToken(InvokeCameraDialogue.this)).get();
                   // result = formAndManner.execute("http://52.201.78.219/api/test/s3/add").get();
                }
                catch (ExecutionException e)
                {
                    e.printStackTrace();
                }
                catch (InterruptedException e)
                {
                    e.printStackTrace();
                }*/
                break;

            case R.id.fuelTypeTv:
                new MaterialDialog.Builder(this)
                        .title("Select fuel type")
                        .items(fuelTypes)
                        .itemsCallback(new MaterialDialog.ListCallback()
                        {
                            @Override
                            public void onSelection(MaterialDialog dialog, View view, int which, CharSequence text)
                            {
                                fuelTypeTv.setText(text);
                            }
                        })
                        .positiveText("Ok")
                        .onPositive(new MaterialDialog.SingleButtonCallback() {
                            @Override
                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                            {
                                dialog.dismiss();
                            }
                        })
                        .show();
                break;
        }
    }

    public void UploadFuelingDataOntoServer(String location, String pumpadd, String typeOfFuel, String puchasedGallons, String pricePerGallons)
    {
        final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");
        OkHttpClient client = new OkHttpClient();
        resp = "";
        msg = "";
        InvokeCameraDialogue.this.runOnUiThread(new Runnable()
        {
            @Override
            public void run()

            {
                progressDialog = new ProgressDialog(InvokeCameraDialogue.this);
                progressDialog.setCancelable(false);
                progressDialog.setMessage("Uploading fueling info. please wait...");
                progressDialog.show();
            }
        });

        hoursOfDrivenTime = DriverStatusActivity.txtDriving.getText().toString();
        hoursOfNotDrivenTime = DriverStatusActivity.txtDriverShift.getText().toString();
        weeklyDrivenHours = DriverStatusActivity.txtCycleStatus.getText().toString();

        try
        {
            if (!"".equals(imagePath1))
            {
                String sourceImageFile = imagePath1;
                File sourceFile = new File(sourceImageFile);

                //Compress Image
                Bitmap bmp = BitmapFactory.decodeFile(sourceFile.getAbsolutePath());
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, 10, bos);

                //ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                //_bitmapScaled.compress(Bitmap.CompressFormat.JPEG, 40, bytes);

                //you can create a new file name "test.jpg" in sdcard folder.
                f = new File(Environment.getExternalStorageDirectory()+ File.separator + "test.jpg");
                f.createNewFile();
                //write the bytes in file
                FileOutputStream fo = new FileOutputStream(f);
                fo.write(bos.toByteArray());

                // remember close de FileOutput
                fo.close();

                Log.d("TAG", "File...::::" + sourceFile + " : " + sourceFile.exists());

                String path = f.getPath();
                //final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/*");
                filename = path.substring(path.lastIndexOf("/")+1);
            }

            getEngine_speed = engine_speed;
            getTotal_distance_travelled = total_distance_travelled;
            getTotal_engine_hrs = total_engine_hrs;

            if (trip_id == null || trip_id.isEmpty()) {
                trip_id = "0";
            }

            String company_id = SaveSharedPreference.getCompanyID(context);
            if (company_id == null || company_id.isEmpty()) {
                company_id = "0";
            }

            String truck_id = SaveSharedPreference.getTractorID(context);
            if (truck_id == null || truck_id.isEmpty()) {
                truck_id = "0";
            }

            String trailer_id = SaveSharedPreference.getSelectedTrailer(context);
            if (trailer_id == null || trailer_id.isEmpty()) {
                trailer_id = "0";
            }

            String co_driver_id = SaveSharedPreference.getCoDriverId(context);
            if (co_driver_id == null || co_driver_id.isEmpty()) {
                co_driver_id = "0";
            }

            if (trailer_unit_no == null || trailer_unit_no.isEmpty()) {
                trailer_unit_no = "0";
            }

            if (fuel_type == null || fuel_type.isEmpty()) {
                fuel_type = "0";
            }

            String driver_id = SaveSharedPreference.getDriverID(context);
            if (driver_id == null || driver_id.isEmpty())
            {
                driver_id = "0";
            }

            String driver_no = SaveSharedPreference.getDriverNo(context);
            if (driver_no == null || driver_no.isEmpty())
            {
                driver_no = "0";
            }

            String driver_name = SaveSharedPreference.getDriverName(context);
            if (driver_name == null || driver_name.isEmpty())
            {
                driver_name = "0";
            }

            String timezone_id = SaveSharedPreference.getTimeZobeID(context);
            if (timezone_id == null || timezone_id.isEmpty())
            {
                timezone_id = "0";
            }

            if (getTotal_distance_travelled == null || getTotal_distance_travelled.isEmpty()) {
                getTotal_distance_travelled = "0";
            }

            if (start_trip == null || start_trip.isEmpty()) {
                start_trip = "0";
            }

            if (end_trip == null || end_trip.isEmpty()) {
                end_trip = "0";
            }

            if (getCurrentStatus == null || getCurrentStatus.isEmpty()) {
                getCurrentStatus = "1";
            }

            if (driver_status_changed == null || driver_status_changed.isEmpty()) {
                driver_status_changed = "0";
            }

            if (trip_status_value == null || trip_status_value.isEmpty()) {
                trip_status_value = "0";
            }

            if (trip_status_changed == null || trip_status_changed.isEmpty()) {
                trip_status_changed = "0";
            }

            if (getTotal_engine_hrs == null || getTotal_engine_hrs.isEmpty() ) {
                getTotal_engine_hrs = "0";
            }

            if (getEngine_speed == null || getEngine_speed.isEmpty()) {
                getEngine_speed = "0";
            }

            if (city == null || city.isEmpty())
            {
                city = "-";
            }

            if (state == null || state.isEmpty())
            {
                state = "-";
            }

            if (Float.valueOf(odometerFinalReading) <= 0.0 )
            {
                final Cursor cursor = dbLogs.getOdometerValuaFromDB();
                if (cursor != null)
                {
                    while (cursor.moveToNext())
                    {
                        odometerFinalReading = cursor.getString(cursor.getColumnIndex("current_odometer_reading"));
                    }
                    cursor.close();
                }
            }
            else
            {
                dbLogs.updateOdometerReading(1, odometerFinalReading);
            }

            if (hosErrorId == null || hosErrorId.isEmpty())
            {
                hosErrorId = "0";
            }

            System.out.println("From Base Activity --> hosErrorId " + hosErrorId);

            List<String> list = Arrays.asList(hosErrorId.split(","));
            if (list.contains("1") && (!SaveSharedPreference.getFourteenSixteenHoursErrorStatus(context)))
            {
                //hosErrorId = "1";
                System.out.println("From Base Activity --> hosErrorId = 1 " + hosErrorId);
            }
            else if (list.contains("2") && (!SaveSharedPreference.getSixtySevntyHourError(context)))
            {
                //hosErrorId = "2";
                System.out.println("From Base Activity --> hosErrorId = 2 " + hosErrorId);
            }
            else if (list.contains("3") && (!SaveSharedPreference.getSevenEightDaysError(context)))
            {
                //hosErrorId = "3";
                System.out.println("From Base Activity --> hosErrorId = 3 " + hosErrorId);
            }
            else if (list.contains("4") && (!SaveSharedPreference.getThirtyMinuteBreakError(context)))
            {
                //hosErrorId = "4";
                System.out.println("From Base Activity --> hosErrorId = 4 " + hosErrorId);
            }
            else if (list.contains("5") && (!SaveSharedPreference.getDrivingOverElevenHours(context)))
            {
                //hosErrorId = "5";
                System.out.println("From Base Activity --> hosErrorId = 5 " + hosErrorId);
            }
            else
            {
                hosErrorId = "0";
                System.out.println("From Base Activity --->made hosErrorId 0");
            }

            RequestBody requestBody = null;
            if (!"".equals(imagePath1))
            {
                requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("trip_id[]", trip_id)
                        .addFormDataPart("company_id[]", company_id)
                        .addFormDataPart("truck_id[]", truck_id)
                        .addFormDataPart("truck_unit_no[]",SaveSharedPreference.getTruckUnitNo(InvokeCameraDialogue.this))
                        .addFormDataPart("trailer_id[]", trailer_id)
                        .addFormDataPart("trailer_unit_no[]", trailer_unit_no)
                        .addFormDataPart("fuel_type[]",fuel_type)
                        .addFormDataPart("driver_id[]", driver_id)
                        .addFormDataPart("driver_no[]", driver_no)
                        .addFormDataPart("driver_name[]", driver_name)
                        .addFormDataPart("hos_errors_id[]", hosErrorId)
                        .addFormDataPart("timezone_id[]", timezone_id)
                        .addFormDataPart("co_driver_id[]", co_driver_id)
                        .addFormDataPart("time[]", GetCurrentDateForDB()+" "+GetCurrentTimeStringFormatForDB()+":00")
                        .addFormDataPart("latitude[]", ""+ CustomApplication.getInstance().getLatitude())
                        .addFormDataPart("longitude[]", ""+CustomApplication.getInstance().getLogitude())
                        .addFormDataPart("odometer_reading[]", odometerFinalReading)
                        .addFormDataPart("distance[]", ""+String.format("%.2f", differenceToBeUploaded))//only difference between prev dist and current dist
                        .addFormDataPart("trip_miles[]", "0")
                        .addFormDataPart("miles_today[]", "0")
                        .addFormDataPart("city[]", city)
                        .addFormDataPart("state[]", state)
                        .addFormDataPart("start_trip[]", start_trip)
                        .addFormDataPart("end_trip[]", end_trip)
                        .addFormDataPart("driver_status[]", getCurrentStatus)//driver_status_shipper_reciever[]*:{0} // Sandeep
                        .addFormDataPart("driver_status_changed[]",driver_status_changed)//by default zero only 1 when driver status changes
                        .addFormDataPart("trip_status[]", trip_status_value)// acc to pic on evernote
                        .addFormDataPart("trip_status_changed[]",trip_status_changed)// by default zero only 1 when activity changes
                        //.add("co_driver_id[]","0")// to added co_driver_id[]: {2}(Co driver id from driver details page)
                        .addFormDataPart("malfunction_diagnostics_code_id[]", "2")// from eld
                        .addFormDataPart("start_time_hr[]", "17:21") //started trip
                        .addFormDataPart("unidentified_record[]", "0")
                        .addFormDataPart("eld_malfunction[]", "0")// by default zero if any malfunction in eld it will be 1
                        .addFormDataPart("exempt_driver_status[]", exemptionSelected)//exemption by driver
                        .addFormDataPart("engine_hrs[]", getTotal_engine_hrs)
                        .addFormDataPart("speed[]", getEngine_speed)
                        //.add("hos_d[]", "" + DriverStatusActivity.hoursOfDrivingInHours + ":" + DriverStatusActivity.hoursOfDrivingInMinutes)// hours of driving status in hours
                        .addFormDataPart("hos_d[]", hoursOfDrivenTime)
                        //.add("hos_nd[]", DriverStatusActivity.hoursOfNotDrivingInHours + ":" + DriverStatusActivity.hoursOfNotDrivingInMinutes)//any other status other than driving in hours
                        .addFormDataPart("hos_nd[]", hoursOfNotDrivenTime)
                        .addFormDataPart("hos_remaining[]", "0")
                        .addFormDataPart("hos_w[]", weeklyDrivenHours)
                        .addFormDataPart("eld_device_number[]", SaveSharedPreference.getDeviceEldId(context))
                        .addFormDataPart("mobile_device_name[]", "Fueling")
                        .addFormDataPart("mobile_device_version[]", versionName)
                        .addFormDataPart("bt_connected[]", bluetoothConnectedStatus)
                        .addFormDataPart("fuel_seller[]", "Petro")
                        .addFormDataPart("fueling_location[]", location)
                        .addFormDataPart("gallons_purchased[]", puchasedGallons)
                        //.addFormDataPart("fuel_type[]", typeOfFuel)
                        .addFormDataPart("equipment_fueled[]", "Vehicle")
                        .addFormDataPart("price_per_gallon[]", pricePerGallons)
                        .addFormDataPart("uploadfile[]", filename, RequestBody.create(MEDIA_TYPE_PNG, f))
                        .build();
            }
            else
            {
                requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("trip_id[]", trip_id)
                        .addFormDataPart("company_id[]", company_id)
                        .addFormDataPart("truck_id[]", truck_id)
                        .addFormDataPart("truck_unit_no[]",SaveSharedPreference.getTruckUnitNo(InvokeCameraDialogue.this))
                        .addFormDataPart("trailer_id[]", trailer_id)
                        .addFormDataPart("trailer_unit_no[]", trailer_unit_no)
                        .addFormDataPart("fuel_type[]",fuel_type)
                        .addFormDataPart("driver_id[]", driver_id)
                        .addFormDataPart("driver_no[]", driver_no)
                        .addFormDataPart("driver_name[]", driver_name)
                        .addFormDataPart("hos_errors_id[]", hosErrorId)
                        .addFormDataPart("timezone_id[]", timezone_id)
                        .addFormDataPart("co_driver_id[]", co_driver_id)
                        .addFormDataPart("time[]", GetCurrentDateForDB()+" "+GetCurrentTimeStringFormatForDB()+":00")
                        .addFormDataPart("latitude[]", ""+ CustomApplication.getInstance().getLatitude())
                        .addFormDataPart("longitude[]", ""+ CustomApplication.getInstance().getLogitude())
                        .addFormDataPart("odometer_reading[]", odometerFinalReading)
                        .addFormDataPart("distance[]", ""+String.format("%.2f", differenceToBeUploaded))//only difference between prev dist and current dist
                        .addFormDataPart("trip_miles[]", "0")
                        .addFormDataPart("miles_today[]", "0")
                        .addFormDataPart("city[]", city)
                        .addFormDataPart("state[]", state)
                        .addFormDataPart("start_trip[]", start_trip)
                        .addFormDataPart("end_trip[]", end_trip)
                        .addFormDataPart("driver_status[]", getCurrentStatus)//driver_status_shipper_reciever[]*:{0} // Sandeep
                        .addFormDataPart("driver_status_changed[]",driver_status_changed)//by default zero only 1 when driver status changes
                        .addFormDataPart("trip_status[]", trip_status_value)// acc to pic on evernote
                        .addFormDataPart("trip_status_changed[]",trip_status_changed)// by default zero only 1 when activity changes
                        //.add("co_driver_id[]","0")// to added co_driver_id[]: {2}(Co driver id from driver details page)
                        .addFormDataPart("malfunction_diagnostics_code_id[]", "2")// from eld
                        .addFormDataPart("start_time_hr[]", "17:21") //started trip
                        .addFormDataPart("unidentified_record[]", "0")
                        .addFormDataPart("eld_malfunction[]", "0")// by default zero if any malfunction in eld it will be 1
                        .addFormDataPart("exempt_driver_status[]", exemptionSelected)//exemption by driver
                        .addFormDataPart("engine_hrs[]", getTotal_engine_hrs)
                        .addFormDataPart("speed[]", getEngine_speed)
                        .addFormDataPart("hos_d[]", hoursOfDrivenTime)// hours of driving status in hours
                        .addFormDataPart("hos_nd[]", hoursOfNotDrivenTime)//any other status other than driving in hours
                        .addFormDataPart("hos_remaining[]", "0")
                        .addFormDataPart("hos_w[]", weeklyDrivenHours)
                        .addFormDataPart("eld_device_number[]", SaveSharedPreference.getDeviceEldId(context))
                        .addFormDataPart("mobile_device_name[]", "Fueling")
                        .addFormDataPart("mobile_device_version[]", versionName)
                        .addFormDataPart("bt_connected[]", bluetoothConnectedStatus)
                        .addFormDataPart("fuel_seller[]", "Petro")
                        .addFormDataPart("fueling_location[]", location)
                        .addFormDataPart("gallons_purchased[]", puchasedGallons)
                        //.addFormDataPart("fuel_type[]", typeOfFuel)
                        .addFormDataPart("equipment_fueled[]", "Vehicle")
                        .addFormDataPart("price_per_gallon[]", pricePerGallons)
                        .addFormDataPart("uploadfile[]", "")
                        .build();
            }

            Request request = new Request.Builder().url(UploadLogsAPI+ SaveSharedPreference.getToken(InvokeCameraDialogue.this)).post(requestBody).build();
            client = new OkHttpClient();
            client.newCall(request).enqueue(new Callback()
            {
                @Override
                public void onFailure(Call call, final IOException e)
                {
                    InvokeCameraDialogue.this.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            if (progressDialog.isShowing())
                            {
                                progressDialog.dismiss();
                                AlertDialog alertDialog = new AlertDialog.Builder(InvokeCameraDialogue.this).create();
                                alertDialog.setTitle("Alert");
                                alertDialog.setIcon(R.drawable.ic_error_outline_black_24dp);
                                alertDialog.setMessage("Failed : Couldn't connect to the server, please try again."+ e.toString());
                                alertDialog.setButton(AlertDialog.BUTTON_NEGATIVE, "Retry",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog, int which) {
                                                btn_complete.callOnClick();
                                                 dialog.dismiss();
                                            }
                                        });
                                alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "Cancel", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        ///Toast.makeText(getApplicationContext(), "You clicked on OK", Toast.LENGTH_SHORT).show();
                                    }
                                });
                                alertDialog.show();
                               // Toast.makeText(mContext, "Couldn't connect to the server, please try again", Toast.LENGTH_LONG).show();
                            }
                        }
                    });

                }

                @Override
                public void onResponse(Call call, Response response) throws IOException
                {
                    InvokeCameraDialogue.this.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            if (progressDialog.isShowing())
                            {
                                progressDialog.dismiss();
                            }
                        }
                    });

                    if (!response.isSuccessful())
                    {
                        InvokeCameraDialogue.this.runOnUiThread(new Runnable()
                        {
                            @Override
                            public void run()
                            {
                                AlertDialog alertDialog = new AlertDialog.Builder(InvokeCameraDialogue.this).create();
                                alertDialog.setTitle("Alert");
                                alertDialog.setIcon(R.drawable.ic_error_outline_black_24dp);
                                alertDialog.setMessage("Failed : Couldn't connect to the server, please try again." );
                                alertDialog.setButton(AlertDialog.BUTTON_NEGATIVE, "Retry",
                                        new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface dialog, int which) {
                                                btn_complete.callOnClick();
                                                dialog.dismiss();
                                            }
                                        });
                                alertDialog.setButton(AlertDialog.BUTTON_NEUTRAL, "Cancel", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                    }
                                });
                                alertDialog.show();
                               // Toast.makeText(mContext, "Couldn't connect to the server, please try again", Toast.LENGTH_LONG).show();
                            }
                        });
                        resp = response.body().string();
                        throw new IOException("Unexpected code" + response.toString());
                    }
                    else
                    {
                        resp = response.body().string();
                    }

                    if (!"".equals(resp))
                    {
                        JSONObject json = null;
                        try
                        {
                            json = new JSONObject(resp);
                            msg = json.getString("message");
                            if (msg.equals("success"))
                            {
                                InvokeCameraDialogue.this.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run()
                                    {
                                        new MaterialDialog.Builder(InvokeCameraDialogue.this)
                                                .content("Fueling data uploaded successfully")
                                                .cancelable(false)
                                                .positiveText("OK").onPositive(new MaterialDialog.SingleButtonCallback()
                                        {
                                            @Override
                                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                            {
                                                InvokeCameraDialogue.getInstance().finish();
                                            }
                                        }).show();
                                    }
                                });

                            }

                            else
                            {
                                InvokeCameraDialogue.this.runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        new MaterialDialog.Builder(InvokeCameraDialogue.this)
                                                .content(msg)
                                                .positiveText("OK")
                                                .show();
                                    }
                                });
                            }
                        }
                        catch (JSONException e)
                        {
                            e.printStackTrace();
                        }

                    }
                    else
                    {
                        new MaterialDialog.Builder(InvokeCameraDialogue.this)
                                .content(msg)
                                .positiveText("OK")
                                .show();
                    }
                }
            });


        }
        catch (Exception e)
        {
            e.printStackTrace();
        }


    }

    private class UploadFuelingData extends AsyncTask<String, Void, String>
    {
        final String IMGUR_CLIENT_ID = "...";
        final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");
        OkHttpClient client = new OkHttpClient();
        String location, pumpadd, typeOfFuel, puchasedGallons, pricePerGallons, resp = "", msg = "";
        Response response;


        public UploadFuelingData(String location, String pumpadd, String typeOfFuel, String puchasedGallons, String pricePerGallons)
        {
            this.location = location;
            this.pumpadd = pumpadd;
            this.typeOfFuel = typeOfFuel;
            this.puchasedGallons = puchasedGallons;
            this.pricePerGallons = pricePerGallons;
        }

        protected void onPreExecute()
        {
            //rotateLoading.start();
            super.onPreExecute();
            hoursOfDrivenTime = DriverStatusActivity.txtDriving.getText().toString();
            hoursOfNotDrivenTime = DriverStatusActivity.txtDriverShift.getText().toString();
            weeklyDrivenHours = DriverStatusActivity.txtCycleStatus.getText().toString();
        }

        @Override
        protected String doInBackground(String... params)
        {
            try
            {
                if (!"".equals(imagePath1))
                {
                    String sourceImageFile = imagePath1;
                    File sourceFile = new File(sourceImageFile);

                    //Compress Image
                    Bitmap bmp = BitmapFactory.decodeFile(sourceFile.getAbsolutePath());
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    bmp.compress(Bitmap.CompressFormat.JPEG, 10, bos);

                    //ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                    //_bitmapScaled.compress(Bitmap.CompressFormat.JPEG, 40, bytes);

                    //you can create a new file name "test.jpg" in sdcard folder.
                    f = new File(Environment.getExternalStorageDirectory()+ File.separator + "test.jpg");
                    f.createNewFile();
                    //write the bytes in file
                    FileOutputStream fo = new FileOutputStream(f);
                    fo.write(bos.toByteArray());

                    // remember close de FileOutput
                    fo.close();

                    Log.d("TAG", "File...::::" + sourceFile + " : " + sourceFile.exists());

                    String path = f.getPath();
                    final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/*");
                    filename = path.substring(path.lastIndexOf("/")+1);
                }

                getEngine_speed = engine_speed;
                getTotal_distance_travelled = total_distance_travelled;
                getTotal_engine_hrs = total_engine_hrs;

                if (trip_id == null || trip_id.isEmpty()) {
                    trip_id = "0";
                }

                String company_id = SaveSharedPreference.getCompanyID(context);
                if (company_id == null || company_id.isEmpty()) {
                    company_id = "0";
                }

                String truck_id = SaveSharedPreference.getTractorID(context);
                if (truck_id == null || truck_id.isEmpty()) {
                    truck_id = "0";
                }

                String trailer_id = SaveSharedPreference.getSelectedTrailer(context);
                if (trailer_id == null || trailer_id.isEmpty()) {
                    trailer_id = "0";
                }

                String co_driver_id = SaveSharedPreference.getCoDriverId(context);
                if (co_driver_id == null || co_driver_id.isEmpty()) {
                    co_driver_id = "0";
                }

                if (trailer_unit_no == null || trailer_unit_no.isEmpty()) {
                    trailer_unit_no = "0";
                }

                if (fuel_type == null || fuel_type.isEmpty()) {
                    fuel_type = "0";
                }

                String driver_id = SaveSharedPreference.getDriverID(context);
                if (driver_id == null || driver_id.isEmpty())
                {
                    driver_id = "0";
                }

                String driver_no = SaveSharedPreference.getDriverNo(context);
                if (driver_no == null || driver_no.isEmpty())
                {
                    driver_no = "0";
                }

                String driver_name = SaveSharedPreference.getDriverName(context);
                if (driver_name == null || driver_name.isEmpty())
                {
                    driver_name = "0";
                }

                String timezone_id = SaveSharedPreference.getTimeZobeID(context);
                if (timezone_id == null || timezone_id.isEmpty())
                {
                    timezone_id = "0";
                }

                if (getTotal_distance_travelled == null || getTotal_distance_travelled.isEmpty()) {
                    getTotal_distance_travelled = "0";
                }

                if (start_trip == null || start_trip.isEmpty()) {
                    start_trip = "0";
                }

                if (end_trip == null || end_trip.isEmpty()) {
                    end_trip = "0";
                }

                if (getCurrentStatus == null || getCurrentStatus.isEmpty()) {
                    getCurrentStatus = "1";
                }

                if (driver_status_changed == null || driver_status_changed.isEmpty()) {
                    driver_status_changed = "0";
                }

                if (trip_status_value == null || trip_status_value.isEmpty()) {
                    trip_status_value = "0";
                }

                if (trip_status_changed == null || trip_status_changed.isEmpty()) {
                    trip_status_changed = "0";
                }

                if (getTotal_engine_hrs == null || getTotal_engine_hrs.isEmpty() ) {
                    getTotal_engine_hrs = "0";
                }

                if (getEngine_speed == null || getEngine_speed.isEmpty()) {
                    getEngine_speed = "0";
                }

                if (city == null || city.isEmpty())
                {
                    city = "-";
                }

                if (state == null || state.isEmpty())
                {
                    state = "-";
                }

                if (Float.valueOf(odometerFinalReading) <= 0.0 )
                {
                    final Cursor cursor = dbLogs.getOdometerValuaFromDB();
                    if (cursor != null)
                    {
                        while (cursor.moveToNext())
                        {
                            odometerFinalReading = cursor.getString(cursor.getColumnIndex("current_odometer_reading"));
                        }
                        cursor.close();
                    }
                }
                else
                {
                    dbLogs.updateOdometerReading(1, odometerFinalReading);
                }

                if (hosErrorId == null || hosErrorId.isEmpty())
                {
                    hosErrorId = "0";
                }

                System.out.println("From Base Activity --> hosErrorId " + hosErrorId);

                List<String> list = Arrays.asList(hosErrorId.split(","));
                if (list.contains("1") && (!SaveSharedPreference.getFourteenSixteenHoursErrorStatus(context)))
                {
                    //hosErrorId = "1";
                    System.out.println("From Base Activity --> hosErrorId = 1 " + hosErrorId);
                }
                else if (list.contains("2") && (!SaveSharedPreference.getSixtySevntyHourError(context)))
                {
                    //hosErrorId = "2";
                    System.out.println("From Base Activity --> hosErrorId = 2 " + hosErrorId);
                }
                else if (list.contains("3") && (!SaveSharedPreference.getSevenEightDaysError(context)))
                {
                    //hosErrorId = "3";
                    System.out.println("From Base Activity --> hosErrorId = 3 " + hosErrorId);
                }
                else if (list.contains("4") && (!SaveSharedPreference.getThirtyMinuteBreakError(context)))
                {
                    //hosErrorId = "4";
                    System.out.println("From Base Activity --> hosErrorId = 4 " + hosErrorId);
                }
                else if (list.contains("5") && (!SaveSharedPreference.getDrivingOverElevenHours(context)))
                {
                    //hosErrorId = "5";
                    System.out.println("From Base Activity --> hosErrorId = 5 " + hosErrorId);
                }
                else
                {
                    hosErrorId = "0";
                    System.out.println("From Base Activity --->made hosErrorId 0");
                }

                RequestBody requestBody = null;
                if (!"".equals(imagePath1))
                {
                    requestBody = new MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("trip_id[]", trip_id)
                            .addFormDataPart("company_id[]", company_id)
                            .addFormDataPart("truck_id[]", truck_id)
                            .addFormDataPart("truck_unit_no[]",truck_unit_no)
                            .addFormDataPart("trailer_id[]", trailer_id)
                            .addFormDataPart("trailer_unit_no[]", trailer_unit_no)
                            .addFormDataPart("fuel_type[]",fuel_type)
                            .addFormDataPart("driver_id[]", driver_id)
                            .addFormDataPart("driver_no[]", driver_no)
                            .addFormDataPart("driver_name[]", driver_name)
                            .addFormDataPart("hos_errors_id[]", hosErrorId)
                            .addFormDataPart("timezone_id[]", timezone_id)
                            .addFormDataPart("co_driver_id[]", co_driver_id)
                            .addFormDataPart("time[]", GetCurrentDateForDB()+" "+GetCurrentTimeStringFormatForDB()+":00")
                            .addFormDataPart("latitude[]", ""+ CustomApplication.getInstance().getLatitude())
                            .addFormDataPart("longitude[]", ""+CustomApplication.getInstance().getLogitude())
                            .addFormDataPart("odometer_reading[]", odometerFinalReading)
                            .addFormDataPart("distance[]", ""+String.format("%.2f", differenceToBeUploaded))//only difference between prev dist and current dist
                            .addFormDataPart("trip_miles[]", "0")
                            .addFormDataPart("miles_today[]", "0")
                            .addFormDataPart("city[]", city)
                            .addFormDataPart("state[]", state)
                            .addFormDataPart("start_trip[]", start_trip)
                            .addFormDataPart("end_trip[]", end_trip)
                            .addFormDataPart("driver_status[]", getCurrentStatus)//driver_status_shipper_reciever[]*:{0} // Sandeep
                            .addFormDataPart("driver_status_changed[]",driver_status_changed)//by default zero only 1 when driver status changes
                            .addFormDataPart("trip_status[]", trip_status_value)// acc to pic on evernote
                            .addFormDataPart("trip_status_changed[]",trip_status_changed)// by default zero only 1 when activity changes
                            //.add("co_driver_id[]","0")// to added co_driver_id[]: {2}(Co driver id from driver details page)
                            .addFormDataPart("malfunction_diagnostics_code_id[]", "2")// from eld
                            .addFormDataPart("start_time_hr[]", "17:21") //started trip
                            .addFormDataPart("unidentified_record[]", "0")
                            .addFormDataPart("eld_malfunction[]", "0")// by default zero if any malfunction in eld it will be 1
                            .addFormDataPart("exempt_driver_status[]", exemptionSelected)//exemption by driver
                            .addFormDataPart("engine_hrs[]", getTotal_engine_hrs)
                            .addFormDataPart("speed[]", getEngine_speed)
                            //.add("hos_d[]", "" + DriverStatusActivity.hoursOfDrivingInHours + ":" + DriverStatusActivity.hoursOfDrivingInMinutes)// hours of driving status in hours
                            .addFormDataPart("hos_d[]", hoursOfDrivenTime)
                            //.add("hos_nd[]", DriverStatusActivity.hoursOfNotDrivingInHours + ":" + DriverStatusActivity.hoursOfNotDrivingInMinutes)//any other status other than driving in hours
                            .addFormDataPart("hos_nd[]", hoursOfNotDrivenTime)
                            .addFormDataPart("hos_remaining[]", "0")
                            .addFormDataPart("hos_w[]", weeklyDrivenHours)
                            .addFormDataPart("eld_device_number[]", SaveSharedPreference.getDeviceEldId(context))
                            .addFormDataPart("mobile_device_name[]", "Android")
                            .addFormDataPart("mobile_device_version[]", versionName)
                            .addFormDataPart("fuel_seller[]", "Petro")
                            .addFormDataPart("fueling_location[]", location)
                            .addFormDataPart("gallons_purchased[]", puchasedGallons)
                            //.addFormDataPart("fuel_type[]", typeOfFuel)
                            .addFormDataPart("equipment_fueled[]", "Vehicle")
                            .addFormDataPart("price_per_gallon[]", pricePerGallons)
                            .addFormDataPart("uploadfile[]", filename, RequestBody.create(MEDIA_TYPE_PNG, f))
                            .build();
                }
                else
                {
                    requestBody = new MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("trip_id[]", trip_id)
                            .addFormDataPart("company_id[]", company_id)
                            .addFormDataPart("truck_id[]", truck_id)
                            .addFormDataPart("truck_unit_no[]",truck_unit_no)
                            .addFormDataPart("trailer_id[]", trailer_id)
                            .addFormDataPart("trailer_unit_no[]", trailer_unit_no)
                            .addFormDataPart("fuel_type[]",fuel_type)
                            .addFormDataPart("driver_id[]", driver_id)
                            .addFormDataPart("driver_no[]", driver_no)
                            .addFormDataPart("driver_name[]", driver_name)
                            .addFormDataPart("hos_errors_id[]", hosErrorId)
                            .addFormDataPart("timezone_id[]", timezone_id)
                            .addFormDataPart("co_driver_id[]", co_driver_id)
                            .addFormDataPart("time[]", GetCurrentDateForDB()+" "+GetCurrentTimeStringFormatForDB()+":00")
                            .addFormDataPart("latitude[]", ""+ CustomApplication.getInstance().getLatitude())
                            .addFormDataPart("longitude[]", ""+ CustomApplication.getInstance().getLogitude())
                            .addFormDataPart("odometer_reading[]", odometerFinalReading)
                            .addFormDataPart("distance[]", ""+String.format("%.2f", differenceToBeUploaded))//only difference between prev dist and current dist
                            .addFormDataPart("trip_miles[]", "0")
                            .addFormDataPart("miles_today[]", "0")
                            .addFormDataPart("city[]", city)
                            .addFormDataPart("state[]", state)
                            .addFormDataPart("start_trip[]", start_trip)
                            .addFormDataPart("end_trip[]", end_trip)
                            .addFormDataPart("driver_status[]", getCurrentStatus)//driver_status_shipper_reciever[]*:{0} // Sandeep
                            .addFormDataPart("driver_status_changed[]",driver_status_changed)//by default zero only 1 when driver status changes
                            .addFormDataPart("trip_status[]", trip_status_value)// acc to pic on evernote
                            .addFormDataPart("trip_status_changed[]",trip_status_changed)// by default zero only 1 when activity changes
                            //.add("co_driver_id[]","0")// to added co_driver_id[]: {2}(Co driver id from driver details page)
                            .addFormDataPart("malfunction_diagnostics_code_id[]", "2")// from eld
                            .addFormDataPart("start_time_hr[]", "17:21") //started trip
                            .addFormDataPart("unidentified_record[]", "0")
                            .addFormDataPart("eld_malfunction[]", "0")// by default zero if any malfunction in eld it will be 1
                            .addFormDataPart("exempt_driver_status[]", exemptionSelected)//exemption by driver
                            .addFormDataPart("engine_hrs[]", getTotal_engine_hrs)
                            .addFormDataPart("speed[]", getEngine_speed)
                            .addFormDataPart("hos_d[]", ""+DriverStatusActivity.hoursOfDrivingInHours + ":" +DriverStatusActivity.hoursOfDrivingInMinutes)// hours of driving status in hours
                            .addFormDataPart("hos_nd[]", ""+DriverStatusActivity.hoursOfNotDrivingInHours + ":" +DriverStatusActivity.hoursOfNotDrivingInMinutes)//any other status other than driving in hours
                            .addFormDataPart("hos_remaining[]", "0")
                            .addFormDataPart("hos_w[]", "0")
                            .addFormDataPart("eld_device_number[]", SaveSharedPreference.getDeviceEldId(context))
                            .addFormDataPart("mobile_device_name[]", "Android")
                            .addFormDataPart("mobile_device_version[]", versionName)
                            .addFormDataPart("fuel_seller[]", "Petro")
                            .addFormDataPart("fueling_location[]", location)
                            .addFormDataPart("gallons_purchased[]", puchasedGallons)
                            //.addFormDataPart("fuel_type[]", typeOfFuel)
                            .addFormDataPart("equipment_fueled[]", "Vehicle")
                            .addFormDataPart("price_per_gallon[]", pricePerGallons)
                            .addFormDataPart("uploadfile[]", "")
                            .build();
                }


//                requestBody = new MultipartBody.Builder()
//                        .setType(MultipartBody.FORM)
//                        .addFormDataPart("uploadfile", filename, RequestBody.create(MEDIA_TYPE_PNG, f))
//                        .build();
                Request request = new Request.Builder().url(params[0]).post(requestBody).build();
                //Request request = new Request.Builder().url(URL_UPLOAD_IMAGE).post(requestBody).build();
                OkHttpClient client = new OkHttpClient();
                Response response = client.newCall(request).execute();

                if (response.isSuccessful())
                {
                    resp = response.body().string();
                }
                else
                {
                    resp = "false";
                    throw new IOException("Unexpected code" + response.toString());
                }

//                String res = response.body().string();
//                Log.e("TAG", "Error: " + res);
//                //return new JSONObject(res);
//
//                response = client.newCall(request).execute();
//                if (!response.isSuccessful())
//                {
//                    resp = response.body().string();
//                    throw new IOException("Unexpected code" + response.toString());
//                }
//                resp = response.body().string();
                //return response.body().string();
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
                        new MaterialDialog.Builder(InvokeCameraDialogue.this)
                                .content("Fueling data uploaded successfully")
                                .positiveText("OK").onPositive(new MaterialDialog.SingleButtonCallback()
                        {
                            @Override
                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                            {
                                InvokeCameraDialogue.getInstance().finish();
                            }
                        }).show();
                    }

                    else
                    {
                        new MaterialDialog.Builder(InvokeCameraDialogue.this)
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
                new MaterialDialog.Builder(InvokeCameraDialogue.this)
                        .content(msg)
                        .positiveText("OK")
                        .show();
            }

            //rotateLoading.stop();
            //finish();
        }
    }

    public class ViewDialog
    {
        public void showDialog(Activity activity, String msg)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_design);

            TextView text = (TextView) dialog.findViewById(R.id.text_dialog);
            text.setText(msg);

            Button dialogButton = (Button) dialog.findViewById(R.id.btn_dialog);
            dialogButton.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View v)
                {
                    dialog.dismiss();
                    //mContext.recreate();
                }
            });
            dialog.show();
        }
    }

    public static String GetCurrentDateForDB()
    {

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
        }
        catch (ParseException e)
        {
            e.printStackTrace();
        }
        return strNew;
    }

    public String GetCurrentTimeStringFormatForDB()
    {
        String inputPatternNew = "dd-MM-yyyy HH:mm:ss";
        String outputPatternNew = "HH:mm";
        SimpleDateFormat inputFormatNew = new SimpleDateFormat(inputPatternNew);
        SimpleDateFormat outputFormatNew = new SimpleDateFormat(outputPatternNew);
        outputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        inputFormatNew.setTimeZone(TimeZone.getTimeZone(driverTimeZone));
        Date dateNew = null;
        String strNew = null;
        String strNew2 = null;
        try {
            dateNew = inputFormatNew.parse(offlineDateTime);
            strNew = outputFormatNew.format(dateNew);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return strNew;
    }

    public void GetError()
    {
        String s = "2000,3000,1000,4000";
        List<String> ints = new ArrayList<String>(Arrays.asList(s.split(",")));
        System.out.println("before"+ints);
        if (ints.contains("2000"))
        {
            while (ints.remove("2000"));
        }

        StringBuilder csvList = new StringBuilder();
        for(String s1 : ints)
        {
            csvList.append(s1);
            csvList.append(",");
        }
        String s2 = csvList.toString();
        System.out.println(s2);

        if (s2.length() > 1)
        {
            s2=s2.substring(0,s2.length()-1);
            System.out.println(s2);
        }
        else
        {
            System.out.println("empty "+s2);
        }
    }
}