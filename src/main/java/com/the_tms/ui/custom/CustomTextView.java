package com.the_tms.ui.custom;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.os.Build;
import android.util.AttributeSet;
import android.widget.TextView;

import com.tms.R;
import com.the_tms.utils.FontCacheUtils;

/**
 * Created by Creative Mantra
 */

public class CustomTextView extends TextView
{

    private String mFontStyle;
    private String DEFAULT_TEXT_TYPE_FACE = "MyriadPro_Regular.otf";

    public CustomTextView(Context context) {
        super(context);
        handleTypeFace(context, null);
    }

    public CustomTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        handleTypeFace(context, attrs);
    }

    public CustomTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        handleTypeFace(context, attrs);
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public CustomTextView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        handleTypeFace(context, attrs);
    }

    private void applyCustomFont(Context context) {
        Typeface customFont;
        if (mFontStyle != null && mFontStyle.length() > 0) {
            customFont = FontCacheUtils.getTypeface(getTypeFace(mFontStyle), context);
        } else {
            customFont = FontCacheUtils.getTypeface(DEFAULT_TEXT_TYPE_FACE, context);
        }
        setTypeface(customFont);
    }

    private void handleTypeFace(Context context, AttributeSet attrs) {
        if (attrs == null)
            return;
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomTextView);
        mFontStyle = typedArray.getString(R.styleable.CustomTextView_font_type_face);
        typedArray.recycle();
        applyCustomFont(context);
    }

    private String getTypeFace(String pos) {
        switch (pos) {
            case "0":
                return "digits.ttf";
            case "1":
                return "MyriadPro_Regular.otf";
            case "2":
                return "MyriadPro_Bold.otf";
            case "3":
                return "MyriadPro_It.otf";
            case "4":
                return "MyriadPro_BoldIt.otf";
            case "5":
                return "MyriadArabic_Regular.otf";
            case "6":
                return "MyriadArabic_Bold.otf";
            case "7":
                return "MyriadArabic_It.otf";
            case "8":
                return "MyriadArabic_BoldIt.otf";
            case "9":
                return "MyriadHebrew_Regular.otf";
            case "10":
                return "MyriadHebrew_Bold.otf";
            case "11":
                return "MyriadHebrew_It.otf";
            case "12":
                return "MyriadHebrew_BoldIt.otf";
            default:
                return "MyriadPro_Regular.otf";
        }
    }

}
