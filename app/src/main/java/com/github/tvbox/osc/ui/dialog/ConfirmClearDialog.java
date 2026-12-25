package com.github.tvbox.osc.ui.dialog;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.github.tvbox.osc.R;
import com.github.tvbox.osc.cache.RoomDataManger;
import com.github.tvbox.osc.cache.VodCollect;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ConfirmClearDialog extends BaseDialog {
    private final TextView tvYes;
    private final TextView tvNo;

    public ConfirmClearDialog(@NonNull @NotNull Context context, String type) {
        this(context, type, null);
    }

    /**
     * 通用确认清空弹窗：onConfirm 非空时，点「确定」执行自定义清空逻辑
     * （供 KTV 已点列表等模块复用）
     */
    public ConfirmClearDialog(@NonNull @NotNull Context context, String type, final Runnable onConfirm) {
        super(context);
        setContentView(R.layout.dialog_confirm);
        setCanceledOnTouchOutside(true);
        tvYes = findViewById(R.id.btnConfirm);
        tvNo = findViewById(R.id.btnCancel);

        tvYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 旧版 Collect/History 清空分支已随对应页面移除（KTV 只走自定义 onConfirm 回调）
                if (type == "Collect") {
                    RoomDataManger.deleteVodCollectAll();
                } else if (type == "History") {
                    RoomDataManger.deleteVodRecordAll();
                }
                if (onConfirm != null) {
                    onConfirm.run();
                }

                ConfirmClearDialog.this.dismiss();
            }
        });
        tvNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ConfirmClearDialog.this.dismiss();
            }
        });
    }

}