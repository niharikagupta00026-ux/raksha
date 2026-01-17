package com.rakshanet.app;

import android.content.Intent;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.bridge.ReactContextBaseJavaModule;
import com.facebook.react.bridge.ReactMethod;
import com.facebook.react.modules.core.DeviceEventManagerModule;

public class SosModule extends ReactContextBaseJavaModule {
    private static ReactApplicationContext reactContext;

    SosModule(ReactApplicationContext context) {
        super(context);
        reactContext = context;
    }

    @Override
    public String getName() {
        return "SosModule";
    }

    public static void triggerSOS() {
        if (reactContext != null) {
            reactContext
                .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter.class)
                .emit("SOS_TRIGGER", null);
        }
    }

    @ReactMethod
    public void startVolumeService() {
        Intent serviceIntent = new Intent(reactContext, VolumeButtonService.class);
        reactContext.startService(serviceIntent);
    }

    @ReactMethod
    public void stopVolumeService() {
        Intent serviceIntent = new Intent(reactContext, VolumeButtonService.class);
        reactContext.stopService(serviceIntent);
    }
}