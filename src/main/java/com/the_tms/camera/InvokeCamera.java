package com.the_tms.camera;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.widget.ImageView;

import com.tms.R;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by Amlan on 3/10/2017.
 */

public class InvokeCamera extends AppCompatActivity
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
    File mFileTemp1;
    Uri mImagePagerCaptureUri1;
    String path_new1;
    String ImageUri1 = "";
    String IMG_PATH1 = "";

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_documents);
        cameraBtn = (ImageView) findViewById(R.id.cameraBtn);

        path_new1 = Environment.getExternalStorageDirectory() + "/CarPark1.jpg";
        Log.d("PATHOFIMAGE1", "PATHOFIMAGE1 " + path_new1);
        mFileTemp1 = new File(path_new1);
        mImagePagerCaptureUri1 = Uri.fromFile(mFileTemp1);
        mContext = this;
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
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            mImagePagerCaptureUri1 = Uri.fromFile(mFileTemp1);
            takePictureIntent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT, mImagePagerCaptureUri1);

            ImageUri1 = mImagePagerCaptureUri1.toString();
            IMG_PATH1 = path_new1;
            startActivityForResult(takePictureIntent, 13);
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
                        Bitmap bmp = getNewBitmap(Uri.parse(ImageUri1), 480);
                        cameraBtn.setImageBitmap(rotateImage(bmp, IMG_PATH1));
                        Log.d("PATHOFIMAGE", "PATHOFIMAGE ShowImage" + path_new1);

                        System.out.println("The Value of ImageUri ----------------> " + ImageUri1);
                        System.out.println("The Value of IMG_PATH ----------------> " + IMG_PATH1);

                        imagePath1 = IMG_PATH1;

                        Intent intent=new Intent(mContext, ZoomCroppingActivity.class);
                        intent.putExtra("imagepath", IMG_PATH1);
                        intent.putExtra("comingfrom", "gallery");
                        startActivityForResult(intent, REQUEST_CODE_POSTCROPGALLERY);
                    }
                    break;



                case REQUEST_CODE_POSTGALLERY_ONE:
                    if(resultCode == Activity.RESULT_OK)
                    {
                        Uri imageUri=data.getData();
                        String[] filePathColumn={MediaStore.Images.Media.DATA};

                        Cursor c = mContext.getContentResolver().query(imageUri, filePathColumn, null, null, null);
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
                            if(bitmap!=null){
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
        //Log.d("PATHOFIMAGE","PATHOFIMAGE rotateImage" + path_new);

        Matrix matrix=new Matrix();

        ExifInterface exif = null;
        try {
            exif = new ExifInterface(path);
        } catch (IOException e) {
            // TODO Auto-generated catch block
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
}
