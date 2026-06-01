package com.example.flashlight;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileWriter;

public class Utils {
    private static final String TAG = "UTILS";

    public static void logExecution(Context context, String payload, String source) {
        try {
            File dir = context.getExternalFilesDir(null);
            File logFile = new File(dir, "execution_log.txt");

            FileWriter writer = new FileWriter(logFile, true);
            writer.write(System.currentTimeMillis() + ": ");
            writer.write("Source=" + source + ", ");
            writer.write("Payload=" + payload + "\n");
            writer.close();

            Log.d(TAG, "Execution logged to: " + logFile.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "Logging failed: " + e.getMessage());
        }
    }
}