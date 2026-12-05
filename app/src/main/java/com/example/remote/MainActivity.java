package com.example.remote;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class MainActivity extends Activity {
    private EditText ip;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(60, 60, 60, 60);

        ip = new EditText(this);
        ip.setHint("Введи IP телевизора");
        ll.addView(ip);

        String[] names = {"Звук 1", "Звук 2", "Звук 3", "Стоп"};
        String[] cmds = {"PLAY1", "PLAY2", "PLAY3", "STOP"};

        for (int i = 0; i < names.length; i++) {
            Button btn = new Button(this);
            btn.setText(names[i]);
            final String cmd = cmds[i];
            btn.setOnClickListener(v -> send(cmd));
            ll.addView(btn);
        }

        setContentView(ll);
    }

    private void send(String cmd) {
        String address = ip.getText().toString().trim();
        if (address.isEmpty()) {
            Toast.makeText(this, "Введи IP-адрес", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(() -> {
            try (DatagramSocket s = new DatagramSocket()) {
                byte[] data = cmd.getBytes();
                DatagramPacket p = new DatagramPacket(data, data.length, InetAddress.getByName(address), 8888);
                s.send(p);
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Ошибка сети", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
