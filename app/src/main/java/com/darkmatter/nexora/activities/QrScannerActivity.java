package com.darkmatter.nexora.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.darkmatter.nexora.database.AppRepository;
import com.google.zxing.client.android.Intents;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class QrScannerActivity extends AppCompatActivity {
    public static final String EXTRA_TOOL_ID = "tool_id";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String toolId = getIntent().getStringExtra(EXTRA_TOOL_ID);
        new AppRepository(this).addRecent(toolId == null ? "qr_scan" : toolId);
        ScanOptions options = new ScanOptions();
        if (toolId != null && toolId.equals("barcode_scan")) {
            options.setDesiredBarcodeFormats("EAN_13", "EAN_8", "UPC_A", "UPC_E", "CODE_128", "CODE_39");
        } else {
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        }
        options
                .setPrompt(toolId != null && toolId.equals("barcode_scan")
                        ? "Align the barcode inside the frame"
                        : "Align the QR code inside the frame")
                .setBeepEnabled(true)
                .setOrientationLocked(false)
                .setCameraId(0);
        registerForActivityResult(new ScanContract(), result -> {
            if (result.getContents() == null) {
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
            } else {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                clipboard.setPrimaryClip(ClipData.newPlainText("Scanned code", result.getContents()));
                Intent intent = new Intent(Intent.ACTION_VIEW,
                        android.net.Uri.parse(result.getContents()));
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Scanned: " + result.getContents()
                            + " (copied)", Toast.LENGTH_LONG).show();
                }
            }
            finish();
        }).launch(options);
    }
}
