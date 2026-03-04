package com.the_tms.ui.viewmodel;

import com.the_tms.ui.base.BaseActivity;

/**
 * Created by Creative Mantra
 */
public class BaseViewModel {
    private static final String TAG = BaseViewModel.class.getSimpleName();
    private BaseActivity mActivity;

    public BaseViewModel(BaseActivity activity) {
        mActivity = activity;
    }

    /**
     * on Drawer Item Click Event
     *
     * @param pos
     */
    public void onDrawerItemClickEvent(int pos) {
        mActivity.toggle();
        switch (pos) {
            case 0:
                break;
            case 1:
                break;
        }
    }
}
