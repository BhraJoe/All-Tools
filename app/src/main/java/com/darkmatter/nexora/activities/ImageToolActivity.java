package com.darkmatter.nexora.activities;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.darkmatter.nexora.databinding.ActivityMediaToolBinding;
import com.darkmatter.nexora.database.AppRepository;
import com.darkmatter.nexora.models.Tool;
import com.darkmatter.nexora.tools.ToolCatalog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ImageToolActivity extends AppCompatActivity {
    public static final String EXTRA_TOOL_ID = "tool_id";

    private ActivityMediaToolBinding binding;
    private Bitmap original;
    private Bitmap processed;
    private Uri originalUri;
    private Tool tool;
    private ActivityResultLauncher<String> picker;
    private Bitmap.CompressFormat exportFormat = Bitmap.CompressFormat.PNG;
    private String exportExtension = "png";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMediaToolBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(view -> finish());

        tool = ToolCatalog.find(getIntent().getStringExtra(EXTRA_TOOL_ID));
        if (tool == null) { finish(); return; }
        binding.toolbar.setTitle(tool.getTitle());
        new AppRepository(this).addRecent(tool.getId());

        picker = registerForActivityResult(new ActivityResultContracts.GetContent(), this::loadImage);
        addSelectButton();
        buildImageWorkflow();
    }

    private void addSelectButton() {
        MaterialButton select = new MaterialButton(this);
        select.setText("Select image");
        select.setLayoutParams(fullWidth());
        select.setOnClickListener(v -> picker.launch("image/*"));
        binding.toolContent.addView(select);
    }

    private LinearLayout.LayoutParams fullWidth() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        params.bottomMargin = dp(8);
        return params;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void buildImageWorkflow() {
        ImageView preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setMaxHeight(dp(360));
        preview.setLayoutParams(fullWidth());
        binding.toolContent.addView(preview);

        TextView details = new TextView(this);
        details.setText("Select an image to begin");
        binding.toolContent.addView(details);

        if (tool.getId().equals("image_compress")) {
            TextView qualityLabel = new TextView(this);
            qualityLabel.setText("Quality: 75%");
            binding.toolContent.addView(qualityLabel);
            Slider quality = new Slider(this);
            quality.setValueFrom(10);
            quality.setValueTo(100);
            quality.setValue(75);
            binding.toolContent.addView(quality);
            quality.addOnChangeListener((slider, value, fromUser) ->
                    qualityLabel.setText("Quality: " + (int) value + "%"));
            addAction("Compress image", () -> {
                if (original == null) { toast("Select an image first."); return; }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                Bitmap.CompressFormat format = originalUri != null
                        && originalUri.toString().toLowerCase().endsWith(".png")
                        ? Bitmap.CompressFormat.PNG : Bitmap.CompressFormat.JPEG;
                original.compress(format, (int) quality.getValue(), output);
                byte[] bytes = output.toByteArray();
                processed = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                preview.setImageBitmap(processed);
                int originalBytes = estimateOriginalSize();
                int resultBytes = bytes.length;
                double saved = originalBytes == 0 ? 0
                        : Math.max(0, (1 - (double) resultBytes / originalBytes) * 100);
                details.setText("Original: " + humanSize(originalBytes)
                        + "\nResult: " + humanSize(resultBytes)
                        + "\nReduced: " + String.format(java.util.Locale.US, "%.1f%%", saved));
            });
        } else if (tool.getId().equals("image_resize")) {
            TextInputLayout widthLayout = addInput("Width in pixels");
            TextInputLayout heightLayout = addInput("Height in pixels");
            addAction("Resize image", () -> {
                if (original == null) { toast("Select an image first."); return; }
                try {
                    int width = Integer.parseInt(text(widthLayout));
                    int height = Integer.parseInt(text(heightLayout));
                    if (width <= 0 || height <= 0 || width > 10000 || height > 10000) throw new IllegalArgumentException();
                    processed = Bitmap.createScaledBitmap(original, width, height, true);
                    preview.setImageBitmap(processed);
                    details.setText(width + " × " + height + " pixels");
                } catch (Exception e) { toast("Enter valid dimensions."); }
            });
        } else if (tool.getId().equals("image_format")) {
            String[] formats = {"PNG", "JPEG", "WEBP"};
            android.widget.Spinner format = new android.widget.Spinner(this);
            format.setAdapter(new android.widget.ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, formats));
            binding.toolContent.addView(format);
            addAction("Convert format", () -> {
                if (original == null) { toast("Select an image first."); return; }
                processed = original.copy(original.getConfig() == null
                        ? Bitmap.Config.ARGB_8888 : original.getConfig(), true);
                preview.setImageBitmap(processed);
                String selected = String.valueOf(format.getSelectedItem());
                if ("JPEG".equals(selected)) {
                    exportFormat = Bitmap.CompressFormat.JPEG;
                    exportExtension = "jpg";
                } else if ("WEBP".equals(selected)) {
                    exportFormat = Bitmap.CompressFormat.WEBP;
                    exportExtension = "webp";
                } else {
                    exportFormat = Bitmap.CompressFormat.PNG;
                    exportExtension = "png";
                }
                details.setText("Converted to " + selected);
            });
        } else if (tool.getId().equals("image_size")) {
            addAction("Calculate image size", () -> {
                if (original == null) { toast("Select an image first."); return; }
                details.setText(original.getWidth() + " × " + original.getHeight() + " pixels"
                        + "\nEstimated data: " + humanSize(original.getWidth() * original.getHeight() * 4));
            });
        } else {
            addAction(tool.getId().equals("image_crop") ? "Prepare centered crop" : "Process image", () -> {
                if (original == null) { toast("Select an image first."); return; }
                int size = Math.min(original.getWidth(), original.getHeight());
                if (tool.getId().equals("image_crop")) {
                    processed = Bitmap.createBitmap(original,
                            (original.getWidth() - size) / 2,
                            (original.getHeight() - size) / 2, size, size);
                } else {
                    processed = original.copy(original.getConfig() == null
                            ? Bitmap.Config.ARGB_8888 : original.getConfig(), true);
                }
                preview.setImageBitmap(processed);
                details.setText(processed.getWidth() + " × " + processed.getHeight() + " pixels");
            });
        }

        addAction("Save & share", () -> saveAndShare(processed == null ? original : processed));
    }

    private TextInputLayout addInput(String hint) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(hint);
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        binding.toolContent.addView(layout);
        TextInputEditText input = new TextInputEditText(layout.getContext());
        layout.addView(input);
        return layout;
    }

    private String text(TextInputLayout layout) {
        TextInputEditText input = (TextInputEditText) layout.getEditText();
        return input == null || input.getText() == null ? "" : input.getText().toString().trim();
    }

    private void addAction(String name, Runnable action) {
        MaterialButton button = new MaterialButton(this);
        button.setText(name);
        button.setLayoutParams(fullWidth());
        button.setOnClickListener(v -> action.run());
        binding.toolContent.addView(button);
    }

    private void loadImage(Uri uri) {
        if (uri == null) return;
        try {
            originalUri = uri;
            getContentResolver().takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) { }
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            original = BitmapFactory.decodeStream(stream, null, options);
            processed = original;
            if (original == null) throw new IllegalArgumentException();
            ((ImageView) binding.toolContent.getChildAt(1)).setImageBitmap(original);
            TextView details = (TextView) binding.toolContent.getChildAt(2);
            details.setText(original.getWidth() + " × " + original.getHeight() + " pixels"
                    + "\nOriginal: " + humanSize(estimateOriginalSize()));
        } catch (Exception e) {
            toast("Could not open this image.");
        }
    }

    private int estimateOriginalSize() {
        if (original == null) return 0;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        original.compress(Bitmap.CompressFormat.JPEG, 100, output);
        return output.size();
    }

    private String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(java.util.Locale.US, "%.2f MB", bytes / 1048576.0);
    }

    private void saveAndShare(Bitmap bitmap) {
        if (bitmap == null) { toast("Select an image first."); return; }
        try {
            File file = new File(getCacheDir(),
                    "all-tools-image-" + System.currentTimeMillis() + "." + exportExtension);
            try (FileOutputStream stream = new FileOutputStream(file)) {
                bitmap.compress(exportFormat, 100, stream);
            }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("image/" + ("jpg".equals(exportExtension) ? "jpeg" : exportExtension));
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Share image"));
        } catch (Exception e) {
            toast("Could not share this image.");
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
