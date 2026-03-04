package com.the_tms.ui.adapter;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.the_tms.ui.fragment.FragmentA;
import com.the_tms.ui.fragment.FragmentB;

/**
 * Created by AMlan on 21-08-2015.
 */
public class ViewPagerAdapter extends FragmentPagerAdapter {
public String listData;

    public ViewPagerAdapter(FragmentManager fm ,String localList) {
        super(fm);
        this.listData=localList;

    }

    @Override
    public Fragment getItem(int position) {
        Fragment fragment = null;
        if (position == 0)
        {
            fragment = new FragmentA();
            Bundle args = new Bundle();
            args.putString( "UNLIST",listData);
            fragment.setArguments(args);
        }
        else if (position == 1)
        {
            fragment = new FragmentB();
//            Bundle args = new Bundle();
//            args.putString( "UNLIST",apilist);
//            fragment.setArguments(args);
        }
        return fragment;
    }

    @Override
    public int getCount() {
        return 2;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        String title = null;
        if (position == 0)
        {
            title = "Device logs";
        }
        else if (position == 1)
        {
            title = "Assigned by admin";
        }
        return title;
    }
}
