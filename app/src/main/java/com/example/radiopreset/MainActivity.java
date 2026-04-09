package com.example.radiopreset;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);

        Button btnKbs1fm = findViewById(R.id.btnKbs1fm);
        Button btnMbcFm4u = findViewById(R.id.btnMbcFm4u);
        Button btnSbsPower = findViewById(R.id.btnSbsPower);
        Button btnStop = findViewById(R.id.btnStop);

        btnKbs1fm.setOnClickListener(v -> play("kbs_1fm"));
        btnMbcFm4u.setOnClickListener(v -> play("mbc_fm4u"));
        btnSbsPower.setOnClickListener(v -> play("sbs_power"));
        btnStop.setOnClickListener(v -> stop());
    }

    private void play(String stationId) {
        tvStatus.setText("재생 요청: " + stationId);

        Intent i = new Intent(this, RadioService.class);
        i.setAction(RadioService.ACTION_PLAY);
        i.putExtra(RadioService.EXTRA_STATION_ID, stationId);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(i);
        } else {
            startService(i);
        }
    }

    private void stop() {
        tvStatus.setText("정지");
        Intent i = new Intent(this, RadioService.class);
        i.setAction(RadioService.ACTION_STOP);
        startService(i);
    }
}
