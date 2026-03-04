package com.the_tms.ui.view;

import android.view.View;

/**
 * Created by Creative Mantra
 */

public interface BaseView
{

    /**
     * Initialization of View
     *
     * @param view
     */
    public void initView(View view);


    /**
     * setData
     *
     * @param data
     * @param <T>
     */
    public <T> void setDataOnView(T data);
}
