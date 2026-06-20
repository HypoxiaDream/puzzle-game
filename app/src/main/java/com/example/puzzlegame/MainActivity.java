package com.example.puzzlegame;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Message;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private TextView tvTime;
    private GridView gvPuzzle;
    private Button btnRestart;
    private Button btnStart;
    private Button btnSelectImg; // 选择图片按钮
    private ImageView ivRefBear;
    private PuzzleAdapter adapter;
    private List<PuzzleBean> puzzleList = new ArrayList<>();
    private int emptyPos;
    private int timeCount = 0;
    private Handler timeHandler;
    private boolean isTiming = false;
    private List<Bitmap> splitBitmaps = new ArrayList<>();
    private int singleCellWidth;

    // ====================== 你要的四张图片 ======================
    private final int[] picResArr = {
            R.drawable.bear,
            R.drawable.cat,
            R.drawable.dog,
            R.drawable.cheers
    };
    private int currentPicRes = R.drawable.bear; // 默认小熊

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initView();
        ivRefBear.post(() -> {
            calcCellSize();
            preLoadBitmap();
        });
    }

    private void initView() {
        tvTime = findViewById(R.id.tv_time);
        gvPuzzle = findViewById(R.id.gv_puzzle);
        btnRestart = findViewById(R.id.btn_restart);
        btnStart = findViewById(R.id.btn_start);
        btnSelectImg = findViewById(R.id.btn_select_img);
        ivRefBear = findViewById(R.id.iv_ref_bear);

        adapter = new PuzzleAdapter(this, puzzleList);
        gvPuzzle.setAdapter(adapter);

        // 选择图片
        btnSelectImg.setOnClickListener(v -> showSelectPicDialog());

        // 开始游戏
        btnStart.setOnClickListener(v -> {
            btnStart.setVisibility(View.GONE);
            btnRestart.setVisibility(View.VISIBLE);
            initGame();
        });

        // 重新开始
        btnRestart.setOnClickListener(v -> restartGame());

        gvPuzzle.setOnItemClickListener((parent, view, pos, id) -> checkAndSwap(pos));
    }

    // 弹出选择图片对话框
    private void showSelectPicDialog() {
        String[] names = {"小熊", "小猫", "小狗", "干杯"};

        new AlertDialog.Builder(this)
                .setTitle("选择拼图图片")
                .setItems(names, (dialog, which) -> {
                    currentPicRes = picResArr[which];
                    ivRefBear.setImageResource(currentPicRes);
                    preLoadBitmap();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 计算格子大小 + 参考图 1.5 倍
    private void calcCellSize() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int screenW = dm.widthPixels - dip2px(40);
        singleCellWidth = screenW / 3;

        // 参考图 = 单格 ×1.5
        int refSize = (int) (singleCellWidth * 1.5f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(refSize, refSize);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dip2px(20);
        ivRefBear.setLayoutParams(params);
        ivRefBear.setImageResource(currentPicRes);
    }

    // 预切割图片（不打乱、不开始）
    private void preLoadBitmap() {
        splitBitmaps.clear();
        Bitmap originBmp = getScaleBitmap(currentPicRes);

        int itemW = originBmp.getWidth() / 3;
        int itemH = originBmp.getHeight() / 3;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                Bitmap item = Bitmap.createBitmap(originBmp, j * itemW, i * itemH, itemW, itemH);
                splitBitmaps.add(item);
            }
        }

        Bitmap emptyBmp = Bitmap.createBitmap(itemW, itemH, Bitmap.Config.ARGB_8888);
        splitBitmaps.set(8, emptyBmp);
    }

    // 初始化游戏（打乱 + 计时）
    private void initGame() {
        if (timeHandler == null) initTimeHandler();

        timeCount = 0;
        tvTime.setText("时间：0");
        puzzleList.clear();

        List<Integer> indexList = new ArrayList<>();
        for (int i = 0; i < 9; i++) indexList.add(i);
        Collections.shuffle(indexList);

        for (int nowPos = 0; nowPos < 9; nowPos++) {
            int rightPos = indexList.get(nowPos);
            Bitmap bmp = splitBitmaps.get(rightPos);
            PuzzleBean bean = new PuzzleBean(bmp, rightPos, nowPos);
            puzzleList.add(bean);

            if (rightPos == 8) emptyPos = nowPos;
        }

        adapter.setItemSize(singleCellWidth);
        adapter.refreshData(puzzleList);
        startTimer();
    }

    // 计时器初始化
    private void initTimeHandler() {
        timeHandler = new Handler(getMainLooper()) {
            @Override
            public void handleMessage(Message msg) {
                super.handleMessage(msg);
                timeCount++;
                tvTime.setText("时间：" + timeCount);
                if (isTiming) {
                    timeHandler.sendEmptyMessageDelayed(1, 1000);
                }
            }
        };
    }

    private void startTimer() {
        isTiming = true;
        timeHandler.removeMessages(1);
        timeHandler.sendEmptyMessageDelayed(1, 1000);
    }

    private void stopTimer() {
        isTiming = false;
        if (timeHandler != null) timeHandler.removeMessages(1);
    }

    // 点击交换逻辑
    private void checkAndSwap(int clickPos) {
        boolean isNear = false;

        if (emptyPos == clickPos - 3) isNear = true;
        else if (emptyPos == clickPos + 3) isNear = true;
        else if (emptyPos == clickPos - 1 && clickPos % 3 != 0) isNear = true;
        else if (emptyPos == clickPos + 1 && clickPos % 3 != 2) isNear = true;

        if (isNear) {
            PuzzleBean clickBean = puzzleList.get(clickPos);
            PuzzleBean emptyBean = puzzleList.get(emptyPos);

            clickBean.setNowIndex(emptyPos);
            emptyBean.setNowIndex(clickPos);

            Collections.swap(puzzleList, clickPos, emptyPos);
            emptyPos = clickPos;

            adapter.refreshData(puzzleList);
            checkWin();
        }
    }

    // 判断是否成功
    private void checkWin() {
        boolean win = true;
        for (PuzzleBean bean : puzzleList) {
            if (bean.getNowIndex() != bean.getRightIndex()) {
                win = false;
                break;
            }
        }

        if (win) {
            stopTimer();
            new AlertDialog.Builder(this)
                    .setTitle("恭喜")
                    .setMessage("拼图成功！用时：" + timeCount + "秒")
                    .setPositiveButton("确定", null)
                    .show();
        }
    }

    // 重新开始
    private void restartGame() {
        stopTimer();
        initGame();
    }

    // dp 转 px
    private int dip2px(int dp) {
        float scale = getResources().getDisplayMetrics().density;
        return (int) (dp * scale + 0.5f);
    }

    // 图片压缩（防止闪退）
    private Bitmap getScaleBitmap(int resId) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(getResources(), resId, options);
        options.inSampleSize = 2;
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeResource(getResources(), resId, options);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        for (Bitmap b : splitBitmaps) {
            if (b != null && !b.isRecycled()) b.recycle();
        }
    }
}