package com.the_tms.ui.base;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;

/**
 * Created by Creative Mantra
 */

public abstract class BaseRecyclerAdapter extends RecyclerView.Adapter<BaseRecyclerAdapter.ViewHolder>
{
    private static String TAG = BaseRecyclerAdapter.class.getSimpleName();
    private Filter mItemFilter;

    @Override
    public BaseRecyclerAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType)
    {
        ViewHolder vh = new ViewHolder(addRowLayout(parent));
        return vh;
    }

    @Override
    public void onBindViewHolder(BaseRecyclerAdapter.ViewHolder holder, int position)
    {
        holder.setData(position, getItemAt(position));
        holder.setItemClickEvent(position, getItemAt(position));
    }

    @Override
    public int getItemCount() {
        return getListCount();
    }

    public class ViewHolder extends RecyclerView.ViewHolder
    {

        public ViewHolder(View itemView)
        {
            super(itemView);
            initView(itemView);
        }

        private <T> void setData(int pos, T data)
        {
            setUpData(pos, data);
        }

        private <T> void setItemClickEvent(int pos, T data)
        {
            itemView.setTag(pos);
            itemView.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View view)
                {
                    int pos = (int) view.getTag();
                    T data = getItemAt(pos);
                    onItemClickEvent(pos, data);
                }
            });
        }

    }

    /**
     * apply View it is responsible for added item view layout for recycler view
     *
     * @param parent
     * @return
     */
    public abstract View addRowLayout(ViewGroup parent);

    /**
     * init view it will use for initialization for child view which is placed in item view
     *
     * @param view
     */
    public abstract void initView(View view);

    /**
     * it will be use for set data into view
     *
     * @param pos  get position
     * @param data get object
     * @param <T>
     */
    public abstract <T> void setUpData(int pos, T data);

    /**
     * it will use for get list count in
     *
     * @return int count
     */
    public abstract int getListCount();

    /**
     * for get current list Item at position
     *
     * @param pos
     * @param <T>
     * @return
     */
    public abstract <T> T getItemAt(int pos);


    public abstract <T> void onItemClickEvent(int pos, T data);
}
