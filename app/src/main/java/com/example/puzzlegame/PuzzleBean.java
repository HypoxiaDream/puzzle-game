package com.example.puzzlegame;

import android.graphics.Bitmap;
public class PuzzleBean {
    // 拼图图片
    private Bitmap bitmap;
    // 拼图正确位置（0~8，3*3下标）
    private int rightIndex;
    // 当前所在位置
    private int nowIndex;

    public PuzzleBean(Bitmap bitmap, int rightIndex, int nowIndex) {
        this.bitmap = bitmap;
        this.rightIndex = rightIndex;
        this.nowIndex = nowIndex;
    }

    // getter&setter
    public Bitmap getBitmap() { return bitmap; }
    public int getRightIndex() { return rightIndex; }
    public int getNowIndex() { return nowIndex; }
    public void setNowIndex(int nowIndex) { this.nowIndex = nowIndex; }
}
