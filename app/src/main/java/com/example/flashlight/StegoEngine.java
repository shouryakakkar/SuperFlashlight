package com.example.flashlight;

import android.graphics.Bitmap;
import android.util.Log;

public class StegoEngine {
    private static final String TAG = "STEGO";

    public static String extractPayload(Bitmap bitmap) {
        try {
            StringBuilder binary = new StringBuilder();
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();

            Log.d(TAG, "Extracting from " + width + "x" + height + " image");

            // Read LSB from blue channel
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int pixel = bitmap.getPixel(x, y);
                    int b = pixel & 0xFF;
                    binary.append(b & 1);
                }
            }

            String result = binaryToText(binary.toString());
            Log.d(TAG, "Extracted length: " + result.length());

            return result;

        } catch (Exception e) {
            Log.e(TAG, "Extraction failed: " + e.getMessage());
            return null;
        }
    }

    public static boolean embedPayload(Bitmap cover, String payload, String outputPath) {
        try {
            // For creating test images
            String binary = textToBinary("PAYLOAD:" + payload) + "0000000000000000";

            int width = cover.getWidth();
            int height = cover.getHeight();
            android.graphics.Bitmap result = cover.copy(android.graphics.Bitmap.Config.ARGB_8888, true);

            int bitIndex = 0;
            for (int y = 0; y < height && bitIndex < binary.length(); y++) {
                for (int x = 0; x < width && bitIndex < binary.length(); x++) {
                    int pixel = result.getPixel(x, y);
                    int r = (pixel >> 16) & 0xFF;
                    int g = (pixel >> 8) & 0xFF;
                    int b = pixel & 0xFF;

                    int bit = binary.charAt(bitIndex) - '0';
                    b = (b & 0xFE) | bit;

                    result.setPixel(x, y, (0xFF << 24) | (r << 16) | (g << 8) | b);
                    bitIndex++;
                }
            }

            java.io.FileOutputStream out = new java.io.FileOutputStream(outputPath);
            result.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out);
            out.close();

            Log.d(TAG, "Embedded payload into: " + outputPath);
            return true;

        } catch (Exception e) {
            Log.e(TAG, "Embed failed: " + e.getMessage());
            return false;
        }
    }

    private static String textToBinary(String text) {
        StringBuilder binary = new StringBuilder();
        for (char c : text.toCharArray()) {
            binary.append(String.format("%8s", Integer.toBinaryString(c)).replace(' ', '0'));
        }
        return binary.toString();
    }

    private static String binaryToText(String binary) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < binary.length(); i += 8) {
            if (i + 8 > binary.length()) break;
            String byteStr = binary.substring(i, i + 8);
            if (byteStr.equals("00000000")) break;
            text.append((char) Integer.parseInt(byteStr, 2));
        }
        return text.toString();
    }
}