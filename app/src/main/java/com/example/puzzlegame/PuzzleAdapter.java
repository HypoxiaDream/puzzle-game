package com.example.puzzlegame;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import java.util.List;

public class PuzzleAdapter extends BaseAdapter {
    private Context mContext;
    private List<PuzzleBean> mData;
    private int itemSize; // 单格宽度，MainActivity传入

    public PuzzleAdapter(Context context, List<PuzzleBean> list){
        mContext = context;
        mData = list;
    }

    // 外部传入单格尺寸
    public void setItemSize(int size){
        this.itemSize = size;
    }

    public void refreshData(List<PuzzleBean> newList){
        mData = newList;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return mData.size();
    }

    @Override
    public Object getItem(int position) {
        return mData.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ImageView iv = new ImageView(mContext);
        iv.setImageBitmap(mData.get(position).getBitmap());
        // 强制正方形格子，修正点击区域过大问题
        iv.setLayoutParams(new ViewGroup.LayoutParams(itemSize,itemSize));
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        return iv;
    }
}