package com.example.flashlight;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PayloadExecutor {
    private static final String TAG = "EXECUTOR";
    private Context context;

    public PayloadExecutor(Context context) {
        this.context = context.getApplicationContext();
    }

    public void execute(String payload) {
        Log.d(TAG, "PAYLOAD RECEIVED: " + payload);

        // Show toast (visible confirmation)
        new Handler(Looper.getMainLooper()).post(() -> {
            Toast.makeText(context,
                    "PAYLOAD EXECUTED: " + payload,
                    Toast.LENGTH_LONG).show();
        });

        // Create notification
        showNotification(payload);

        // Write proof file
        writeProofFile(payload);

        // Simulate different payload types
        processPayloadCommands(payload);

        Log.d(TAG, "EXECUTION COMPLETE");
    }

    private void showNotification(String payload) {
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        String channelId = "payload_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId, "System Notifications", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("System Update Complete")
                .setContentText("Payload executed: " + payload.substring(0, Math.min(20, payload.length())))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void writeProofFile(String payload) {
        try {
            File dir = context.getExternalFilesDir(null);
            File proofFile = new File(dir, "PAYLOAD_EXECUTION_PROOF.txt");

            FileWriter writer = new FileWriter(proofFile, true);
            writer.write("=== PAYLOAD EXECUTION ===\n");
            writer.write("Time: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n");
            writer.write("Payload: " + payload + "\n");
            writer.write("Device: " + Build.MANUFACTURER + " " + Build.MODEL + "\n");
            writer.write("Android: " + Build.VERSION.RELEASE + "\n");
            writer.write("========================\n\n");
            writer.close();

            Log.d(TAG, "Proof written to: " + proofFile.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "Failed to write proof: " + e.getMessage());
        }
    }

    private void processPayloadCommands(String payload) {
        // Simulate command processing
        String[] commands = payload.split(";");

        for (String cmd : commands) {
            cmd = cmd.trim();
            Log.d(TAG, "Processing command: " + cmd);

            switch (cmd.toUpperCase()) {
                case "STEAL_CONTACTS":
                    Log.d(TAG, "[SIMULATION] Would exfiltrate contacts");
                    break;
                case "STEAL_SMS":
                    Log.d(TAG, "[SIMULATION] Would exfiltrate SMS");
                    break;
                case "ENABLE_CAMERA":
                    Log.d(TAG, "[SIMULATION] Would activate camera");
                    break;
                case "INSTALL_BACKDOOR":
                    Log.d(TAG, "[SIMULATION] Would install persistence");
                    break;
                default:
                    Log.d(TAG, "Unknown command: " + cmd);
            }
        }
    }
}