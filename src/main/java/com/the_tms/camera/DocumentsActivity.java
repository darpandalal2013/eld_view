package com.the_tms.camera;

import android.app.Activity;
import android.app.AlertDialog;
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
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.the_tms.ui.activity.DriverDocumentsActivity;
import com.the_tms.ui.custom.CustomEditText;
import com.the_tms.ui.custom.CustomTextView;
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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutionException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static com.the_tms.utils.TMSConstant.UploadDocumentsAPI;

/**
 * Created by Amlan on 3/10/2017.
 */

public class DocumentsActivity extends AppCompatActivity implements View.OnClickListener
{
    private ImageView cameraBtn;
    final int REQUEST_CODE_POSTGALLERY_ONE = 1;
    final int REQUEST_CODE_POSTGALLERY_TWO = 2;
    final int REQUEST_CODE_POSTGALLERY_THREE = 3;
    final int REQUEST_CODE_POSTCROPGALLERY = 10;
    final int REQUEST_CODE_POSTCROPCAMERA = 11;
    String FILE_PATH="";
    String FILE_NAME="";
    String FILE_TYPE="";
    private byte[] mByteArr = null ;
    int position = 1;
    Context mContext;
    String imagePath1 = "";
    public static File image;
    File mFileTemp1;
    public static Uri mImagePagerCaptureUri1;
    String path_new1, result = "";
    public static String ImageUri1 = "";
    String IMG_PATH1 = "";
    ImageView imagePreview;
    //TextView documentsLabel;
    LinearLayout linearLayout1;
    ScrollView scrollView;
    CustomTextView saveBtn, cancelBtn, viewPrevDocuments;
    CustomEditText edtDocType,edtRefNumber, edtDesc;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_documents);
        cameraBtn = (ImageView) findViewById(R.id.cameraBtn);
        cameraBtn.setOnClickListener(this);

        viewPrevDocuments = (CustomTextView)findViewById(R.id.viewPrevDocuments);
        viewPrevDocuments.setOnClickListener(this);

        saveBtn = (CustomTextView)findViewById(R.id.saveBtn);
        saveBtn.setOnClickListener(this);
        cancelBtn = (CustomTextView)findViewById(R.id.cancelBtn);
        cancelBtn.setOnClickListener(this);

        edtDocType = (CustomEditText)findViewById(R.id.edtDocType);
        edtRefNumber = (CustomEditText)findViewById(R.id.edtRefNumber);
        edtDesc = (CustomEditText)findViewById(R.id.edtDesc);

        imagePreview = (ImageView)findViewById(R.id.imagePreview);
        linearLayout1 = (LinearLayout)findViewById(R.id.linearLayout1);
        linearLayout1.setVisibility(View.GONE);
        scrollView = (ScrollView)findViewById(R.id.scrollView);
        scrollView.setVisibility(View.GONE);




        //documentsLabel = (TextView)findViewById(R.id.documentsLabel);

        path_new1 = Environment.getExternalStorageDirectory() + "/CarPark1.jpg";
        Log.d("PATHOFIMAGE1", "PATHOFIMAGE1 " + path_new1);
        mFileTemp1 = new File(path_new1);
        mImagePagerCaptureUri1 = Uri.fromFile(mFileTemp1);
        mContext = this;

        /*if (savedInstanceState != null)
        {

            ImageUri1 = savedInstanceState.getString("mImagePagerCaptureUri1");
            imagePath1 = savedInstanceState.getString("mImagePagerCaptureUri1");
            mImagePagerCaptureUri1 = Uri.parse(ImageUri1);

        }*/
    }

    public void showPicturePickerDialog(final int position, final Context context )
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
            new AlertDialog.Builder(DocumentsActivity.this)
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
                        Bitmap bmp = null;
                        try
                        {
                            bmp = MediaStore.Images.Media.getBitmap(this.getContentResolver(), mImagePagerCaptureUri1);
                        }
                        catch (IOException e)
                        {
                            e.printStackTrace();
                        }
                        imagePreview.setImageBitmap(rotateImage(bmp, c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA))));
                        Log.d("PATHOFIMAGE", "PATHOFIMAGE ShowImage" + path_new1);

                        //documentsLabel.setVisibility(View.GONE);
                        cameraBtn.setVisibility(View.GONE);
                        viewPrevDocuments.setVisibility(View.GONE);

                        scrollView.setVisibility(View.VISIBLE);
                        linearLayout1.setVisibility(View.VISIBLE);


                        System.out.println("The Value of ImageUri ----------------> " + ImageUri1);
                        System.out.println("The Value of IMG_PATH ----------------> " + c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)));

                        imagePath1 = c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA));

                        Intent intent=new Intent(mContext, ZoomCroppingActivity.class);
                        intent.putExtra("imagepath", c.getString(c.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)));
                        intent.putExtra("comingfrom", "gallery");
                        startActivityForResult(intent, REQUEST_CODE_POSTCROPCAMERA);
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
                            imagePreview.setImageBitmap(bmp);

                            //callImagePostingApi(2);
                        }
                        catch(Exception e)
                        {
                            Log.e("Exception", "Exception at Create broacast class");
                            e.printStackTrace();
                        }
                    }
                    break;

                case REQUEST_CODE_POSTCROPCAMERA:
                    if(resultCode == Activity.RESULT_OK)
                    {
                        FILE_TYPE="image/jpeg";
                        FILE_NAME="temp_photo.jpg";
                        FILE_PATH="/sdcard/temp_photo.jpg";

                        CameraImageSave cameraSaveImage = new CameraImageSave();

                        //String filePath = cameraSaveImage.getImagePath();

                        System.out.println("Retrieved path --> "+imagePath1);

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
                            //imagePath1 = ""+image;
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
                            imagePreview.setImageBitmap(bmp);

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

//        catch(Exception ex)
//        {
//            ex.printStackTrace();
//        }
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
            case R.id.cameraBtn:
                //showPicturePickerDialog(1,mContext);
//                new MaterialDialog.Builder(DocumentsActivity.this)
//                        .content("Choose an option")
//                        .positiveText("Gallery")
//                        .onPositive(new MaterialDialog.SingleButtonCallback()
//                        {
//                            @Override
//                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
//                            {
//                                dialog.dismiss();
//                                openGallery(1);
//                            }
//                        })
//                        .negativeText("Take Picture")
//                        .onNegative(new MaterialDialog.SingleButtonCallback() {
//                            @Override
//                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
//                            {
//                                dialog.dismiss();
//                                takePicture(1);
//                            }
//                        })
//                        .show();
                takePicture(1);
                break;

            case R.id.cancelBtn:
                //documentsLabel.setVisibility(View.VISIBLE);
                cameraBtn.setVisibility(View.VISIBLE);
                viewPrevDocuments.setVisibility(View.VISIBLE);

                scrollView.setVisibility(View.GONE);
                linearLayout1.setVisibility(View.GONE);
                break;

            case R.id.saveBtn:
                String docType = edtDocType.getText().toString();
                String refNumber = edtRefNumber.getText().toString();
                String descp = edtDesc.getText().toString();

                if (!"".equals(docType.trim()) && !docType.trim().isEmpty())
                {
                    if (!"".equals(imagePath1))
                    {
                        UploadDocumnets uploadDocumnets = new UploadDocumnets(docType, refNumber, descp);
                        try
                        {
                            result = uploadDocumnets.execute(UploadDocumentsAPI+ SaveSharedPreference.getToken(DocumentsActivity.this)).get();
                        }
                        catch (ExecutionException | InterruptedException e)
                        {
                            e.printStackTrace();
                        }
                    }
                    else
                    {
                        new MaterialDialog.Builder(DocumentsActivity.this)
                                .content("You need to capture a photo of the receipt first before trying to upload anything")
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback() {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                    {
                                        dialog.dismiss();
                                    }
                                })
                                .show();
                    }
                }
                else
                {
                    new MaterialDialog.Builder(DocumentsActivity.this)
                            .content("Please mention the type of document you trying to upload")
                            .positiveText("OK")
                            .onPositive(new MaterialDialog.SingleButtonCallback() {
                                @Override
                                public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                                {
                                    dialog.dismiss();
                                }
                            })
                            .show();
                }



                /*GetTask task = new GetTask();
                task.execute();*/
                break;

            case R.id.viewPrevDocuments:
                Intent intent = new Intent(DocumentsActivity.this, DriverDocumentsActivity.class);
                startActivity(intent);
                break;
        }
    }

    private class UploadDocumnets extends AsyncTask<String, Void, String>
    {
        final String IMGUR_CLIENT_ID = "...";
        final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");
        OkHttpClient client = new OkHttpClient();
        String docType = "", reference_number = "", description = "", image_name = "", resp = "", msg = "";
        Response response;
        File f;
        String filename = "";


        public UploadDocumnets(String docType, String reference_number, String description)
        {
            this.docType = docType;
            this.reference_number = reference_number;
            this.description = description;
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
                //if (!"".equals(imagePath1))

                String sourceImageFile = ImageUri1;
                File sourceFile = new File(sourceImageFile);

                //Compress Image
                Bitmap bmp = BitmapFactory.decodeFile(sourceFile.getAbsolutePath());
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, 12, bos);
                f = new File(Environment.getExternalStorageDirectory()+ File.separator + "test.jpg");
                //f.createNewFile();
                //write the bytes in file
                FileOutputStream fo = new FileOutputStream(f);
                fo.write(bos.toByteArray());

                // remember close de FileOutput
                fo.close();

                Log.d("TAG", "File...::::" + sourceFile + " : " + sourceFile.exists());

                /*Bitmap bmp = BitmapFactory.decodeFile(sourceFile.getAbsolutePath());
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, 70, bos);
                InputStream in = new ByteArrayInputStream(bos.toByteArray());
                ContentBody foto = new InputStreamBody(in, "image/jpeg", "filename");*/

                String path = f.getPath();
                final MediaType MEDIA_TYPE_PNG = MediaType.parse("image/*");
                filename = path.substring(path.lastIndexOf("/")+1);


                RequestBody requestBody = null;
                requestBody = new MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("type", docType)
                        .addFormDataPart("uploadfile", filename, RequestBody.create(MEDIA_TYPE_PNG, f))
                        .addFormDataPart("reference_number", reference_number)
                        .addFormDataPart("description", description)
                        .addFormDataPart("image_name", filename)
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
                    resp = "false";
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
                        new MaterialDialog.Builder(DocumentsActivity.this)
                                .content("Your document has been uploaded successfully")
                                .positiveText("OK").onPositive(new MaterialDialog.SingleButtonCallback()
                        {
                            @Override
                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which)
                            {
                                dialog.dismiss();
                                finish();
                            }
                        }).show();
                    }

                    else
                    {
                        new MaterialDialog.Builder(DocumentsActivity.this)
                                .content(msg)
                                .positiveText("OK")
                                .onPositive(new MaterialDialog.SingleButtonCallback() {
                                    @Override
                                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                        finish();
                                    }
                                })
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
                new MaterialDialog.Builder(DocumentsActivity.this)
                        .content(msg)
                        .positiveText("OK")
                        .onPositive(new MaterialDialog.SingleButtonCallback() {
                            @Override
                            public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                                finish();
                            }
                        })
                        .show();
            }
        }
    }

   /* @Override
    public void onRestoreInstanceState(Bundle savedInstanceState)
    {

        super.onRestoreInstanceState(savedInstanceState);

        // Restore UI state from the savedInstanceState.
        // This bundle has also been passed to onCreate.

        ImageUri1 = savedInstanceState.getString("mImagePagerCaptureUri1");
        imagePath1 = savedInstanceState.getString("mImagePagerCaptureUri1");
        mImagePagerCaptureUri1 = Uri.parse(ImageUri1);

        *//*boolean myBoolean = savedInstanceState.getBoolean("MyBoolean");
        double myDouble = savedInstanceState.getDouble("myDouble");
        int myInt = savedInstanceState.getInt("MyInt");
        String myString = savedInstanceState.getString("MyString");*//*
    }

    @Override
    public void onSaveInstanceState(Bundle savedInstanceState)
    {
        savedInstanceState.putString("mImagePagerCaptureUri1", mImagePagerCaptureUri1.toString());
        super.onSaveInstanceState(savedInstanceState);
    }*/
}
