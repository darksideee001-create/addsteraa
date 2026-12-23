package com.reconstruction.rat.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.reconstruction.rat.nativebridge.NativeBridge;
import com.reconstruction.rat.util.Logx;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (action == null) {
            return;
        }
        switch (action) {
            case Intent.ACTION_BOOT_COMPLETED:
            case Intent.ACTION_LOCKED_BOOT_COMPLETED:
            case "android.intent.action.QUICKBOOT_POWERON":
            case "com.htc.intent.action.QUICKBOOT_POWERON":
            case Intent.ACTION_MY_PACKAGE_REPLACED:
                Logx.d("boot receiver: " + action);
                NativeBridge.onBoot();
                CommandService.start(context);
                break;
            default:
                break;
        }
    }
}
