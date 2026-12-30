package com.example.ebbatterymonitor;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BatteryReceiver extends BroadcastReceiver {

    // פעולה שמתבצעת כאשר מתקבל אירוע מהמערכת
    @Override
    public void onReceive(Context context, Intent intent) {

        // בדיקה איזה אירוע התקבל
        String action = intent.getAction();

        // בדיקה האם המטען חובר
        if (Intent.ACTION_POWER_CONNECTED.equals(action)) {

            // הצגת הודעה ב-Logcat
            Log.d("BatteryReceiver", "Power Connected!");

        }

        // בדיקה האם המטען נותק
        else if (Intent.ACTION_POWER_DISCONNECTED.equals(action)) {

            // הצגת הודעה ב-Logcat
            Log.d("BatteryReceiver", "Power Disconnected!");
        }
    }
}
