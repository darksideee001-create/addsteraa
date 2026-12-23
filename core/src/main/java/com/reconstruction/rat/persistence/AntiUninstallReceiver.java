package com.reconstruction.rat.persistence;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;

import com.reconstruction.rat.util.Logx;

public class AntiUninstallReceiver extends DeviceAdminReceiver {

    @Override
    public void onEnabled(Context context, Intent intent) {
        Logx.d("device admin enabled");
    }

    @Override
    public void onDisabled(Context context, Intent intent) {
        Logx.d("device admin disabled");
    }
}
