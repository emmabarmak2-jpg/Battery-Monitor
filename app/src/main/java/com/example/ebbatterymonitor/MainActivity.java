package com.example.ebbatterymonitor;

import android.os.Bundle;
import android.os.BatteryManager;
import android.os.Build;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // משתנים עבור רכיבי התצוגה
    TextView txtBatteryLevel;
    TextView txtChargingStatus;
    TextView txtBatteryMessage;

    // יצירת Receiver לזיהוי חיבור וניתוק מטען
    BatteryReceiver batteryReceiver;

    // Receiver לקבלת עדכונים על מצב הסוללה
    BroadcastReceiver batteryInfoReceiver;

    boolean receiverRegistered = false;
    boolean batteryInfoRegistered = false;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // חיבור קובץ העיצוב למסך
        setContentView(R.layout.activity_main);

        // קישור המשתנים לרכיבי התצוגה
        txtBatteryLevel = findViewById(R.id.txtBatteryLevel);
        txtChargingStatus = findViewById(R.id.txtChargingStatus);
        txtBatteryMessage = findViewById(R.id.txtBatteryMessage);

        // יצירת Receiver לחיבור וניתוק מטען
        batteryReceiver = new BatteryReceiver();

        IntentFilter powerFilter = new IntentFilter();
        powerFilter.addAction(Intent.ACTION_POWER_CONNECTED);
        powerFilter.addAction(Intent.ACTION_POWER_DISCONNECTED);

        // רישום ה-Receiver
        registerReceiver(batteryReceiver, powerFilter,
                Context.RECEIVER_NOT_EXPORTED);

        receiverRegistered = true;

        // יצירת Receiver לעדכון נתוני הסוללה בזמן אמת
        batteryInfoReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {

                // קבלת רמת הסוללה הנוכחית
                int level = intent.getIntExtra(
                        BatteryManager.EXTRA_LEVEL, -1);

                // קבלת רמת הסוללה המקסימלית
                int scale = intent.getIntExtra(
                        BatteryManager.EXTRA_SCALE, -1);

                // בדיקה שהנתונים תקינים
                if (level >= 0 && scale > 0) {

                    // חישוב אחוז הסוללה
                    int batteryPercentage = level * 100 / scale;

                    // הצגת אחוז הסוללה במסך
                    txtBatteryLevel.setText(
                            "Battery Level: " + batteryPercentage + "%");
                }

                // קבלת מצב הטעינה
                int status = intent.getIntExtra(
                        BatteryManager.EXTRA_STATUS,
                        BatteryManager.BATTERY_STATUS_UNKNOWN);

                // בדיקה האם הסוללה בטעינה
                if (status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL) {

                    txtChargingStatus.setText(
                            "Charging Status: Charging");

                    txtBatteryMessage.setText("Power Connected!");

                } else {

                    txtChargingStatus.setText(
                            "Charging Status: Not Charging");

                    txtBatteryMessage.setText("Power Disconnected!");
                }
            }
        };

        // רישום Receiver לקבלת שינויים במצב הסוללה
        IntentFilter batteryFilter =
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(batteryInfoReceiver, batteryFilter,
                    Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(batteryInfoReceiver, batteryFilter);
        }

        batteryInfoRegistered = true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // ביטול הרישום של Receiver חיבור וניתוק מטען
        if (receiverRegistered) {
            unregisterReceiver(batteryReceiver);
            receiverRegistered = false;
        }

        // ביטול הרישום של Receiver הסוללה
        if (batteryInfoRegistered) {
            unregisterReceiver(batteryInfoReceiver);
            batteryInfoRegistered = false;
        }
    }
}
