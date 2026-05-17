package com.example.nammakelsa;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.Status;

public class SmsBroadcastReceiver extends BroadcastReceiver {

    public SmsBroadcastReceiverListener smsBroadcastReceiverListener;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && SmsRetriever.SMS_RETRIEVED_ACTION.equals(intent.getAction())) {
            Bundle extras = intent.getExtras();
            if (extras != null) {
                Status status = (Status) extras.get(SmsRetriever.EXTRA_STATUS);
                if (status != null) {
                    switch (status.getStatusCode()) {
                        case CommonStatusCodes.SUCCESS:
                            String message = (String) extras.get(SmsRetriever.EXTRA_SMS_MESSAGE);
                            if (message != null && smsBroadcastReceiverListener != null) {
                                smsBroadcastReceiverListener.onSuccess(message);
                            }
                            break;
                        case CommonStatusCodes.TIMEOUT:
                            if (smsBroadcastReceiverListener != null) {
                                smsBroadcastReceiverListener.onFailure();
                            }
                            break;
                    }
                }
            }
        }
    }

    public interface SmsBroadcastReceiverListener {
        void onSuccess(String message);
        void onFailure();
    }
}
