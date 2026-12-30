package com.example.ebbatterymonitor;

import android.os.Bundle;
import android.os.BatteryManager;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // יצירת משתנים עבור רכיבי התצוגה
    TextView txtBatteryLevel;
    TextView txtChargingStatus;
    TextView txtBatteryMessage;

    // יצירת אובייקט של BatteryReceiver
    BatteryReceiver batteryReceiver;

    // משתנה שבודק האם ה-Receiver רשום
    boolean receiverRegistered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // חיבור קובץ העיצוב למסך
        setContentView(R.layout.activity_main);

        // קישור המשתנים לרכיבים שבקובץ XML
        txtBatteryLevel = findViewById(R.id.txtBatteryLevel);
        txtChargingStatus = findViewById(R.id.txtChargingStatus);
        txtBatteryMessage = findViewById(R.id.txtBatteryMessage);

        // יצירת אובייקט של המקלט
        batteryReceiver = new BatteryReceiver();

        // יצירת IntentFilter והוספת אירועי חיבור וניתוק מטען
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);

        // רישום ה-Receiver להאזנה לאירועים
        registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        receiverRegistered = true;

        // קבלת נתוני הסוללה הנוכחיים
        getBatteryInfo();
    }

    // פונקציה לקבלת אחוז הסוללה ומצב הטעינה
    private void getBatteryInfo() {

        // קבלת נתוני הסוללה ממערכת Android
        IntentFilter batteryFilter =
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED);

        Intent batteryStatus = registerReceiver(null, batteryFilter);

        // בדיקה שהתקבלו נתונים
        if (batteryStatus != null) {

            // קבלת רמת הסוללה הנוכחית
            int level = batteryStatus.getIntExtra(
                    BatteryManager.EXTRA_LEVEL, -1);

            // קבלת רמת הסוללה המקסימלית
            int scale = batteryStatus.getIntExtra(
                    BatteryManager.EXTRA_SCALE, -1);

            // חישוב אחוז הסוללה
            int batteryPercentage = (level * 100) / scale;

            // הצגת אחוז הסוללה במסך
            txtBatteryLevel.setText(
                    "Battery Level: " + batteryPercentage + "%");

            // קבלת מצב הסוללה
            int status = batteryStatus.getIntExtra(
                    BatteryManager.EXTRA_STATUS,
                    BatteryManager.BATTERY_STATUS_UNKNOWN);

            // בדיקה האם הסוללה בטעינה
            if (status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL) {

                txtChargingStatus.setText("Charging Status: Charging");

            } else {

                txtChargingStatus.setText("Charging Status: Not Charging");
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // ביטול הרישום של ה-Receiver כאשר הפעילות נסגרת
        if (receiverRegistered) {
            unregisterReceiver(batteryReceiver);
            receiverRegistered = false;
        }
    }
}
