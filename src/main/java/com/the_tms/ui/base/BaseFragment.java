package com.the_tms.ui.base;

import android.app.Activity;
import android.app.Dialog;
import androidx.fragment.app.Fragment;
import android.view.View;
import android.view.Window;
import android.widget.Button;

import com.tms.R;

/**
 * Created by Creative Mantra
 */

public abstract class BaseFragment extends Fragment
{


    public abstract void initView(View view);

    public abstract <T> void setDataOnView(T data);

    public class DotInspectionModeDialogue
    {

        public void showDialog(Activity activity)
        {
            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCancelable(false);
            dialog.setContentView(R.layout.dialogue_dot_inspection_mode_share);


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

}
