package com.tac.weathercast.utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.tac.weathercast.R;

public class LoadingDialog {

    private final AlertDialog dialog;
    private final TextView messageTextView;

    public LoadingDialog(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_loading, null);
        messageTextView = view.findViewById(R.id.loading_message);

        dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setCancelable(false)
                .create();
    }

    public LoadingDialog(Context context, int themeResId) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_loading, null);
        messageTextView = view.findViewById(R.id.loading_message);

        dialog = new AlertDialog.Builder(context, themeResId)
                .setView(view)
                .setCancelable(false)
                .create();
    }

    public void setMessage(CharSequence message) {
        if (messageTextView != null) {
            messageTextView.setText(message);
        }
    }

    public void setCancelable(Boolean message) {
        dialog.setCancelable(message);
    }

    public void setCanceledOnTouchOutside(boolean cancel) {
        dialog.setCanceledOnTouchOutside(cancel);
    }

    public void setButton(int whichButton, CharSequence text, android.content.DialogInterface.OnClickListener listener) {
        dialog.setButton(whichButton, text, listener);
    }

    public void show() {
        if (dialog != null && !dialog.isShowing()) {
            dialog.show();
        }
    }

    public void hide() {
        if (dialog != null && dialog.isShowing()) {
            dialog.hide();
        }
    }

    public void dismiss() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    public boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }
}
