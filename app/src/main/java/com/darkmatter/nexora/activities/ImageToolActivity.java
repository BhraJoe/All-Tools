package com.darkmatter.nexora.activities;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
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
    private ImageView imagePreview;
    private TextView imageDetails;
    private MaterialButton selectButton;
    private ActivityResultLauncher<String> picker;
    private Bitmap.CompressFormat exportFormat = Bitmap.CompressFormat.PNG;
    private String exportExtension = "png";
    private AppRepository repository;
    private boolean favourite;
    private MenuItem favoriteMenuItem;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMediaToolBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(view -> finish());

        tool = ToolCatalog.find(getIntent().getStringExtra(EXTRA_TOOL_ID));
        if (tool == null) { finish(); return; }
        binding.toolbar.setTitle(tool.getTitle());
        repository = new AppRepository(this);
        repository.addRecent(tool.getId());
        repository.isFavourite(tool.getId(), saved -> {
            if (isFinishing() || isDestroyed()) return;
            favourite = saved;
            updateFavoriteMenuItem();
        });
        TextView header = new TextView(this);
        header.setText(tool.getDescription());
        header.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyLarge);
        header.setTextColor(getColor(com.darkmatter.nexora.R.color.text_secondary));
        header.setPadding(dp(4), 0, dp(4), dp(16));
        binding.toolContent.addView(header);

        picker = registerForActivityResult(new ActivityResultContracts.GetContent(), this::loadImage);
        addSelectButton();
        buildImageWorkflow();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        favoriteMenuItem = menu.add(Menu.NONE, 1, Menu.NONE, "Add to favorites");
        favoriteMenuItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        updateFavoriteMenuItem();
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1 && tool != null) {
            item.setEnabled(false);
            repository.toggleFavourite(tool.getId(), saved -> {
                if (isFinishing() || isDestroyed()) return;
                favourite = saved;
                updateFavoriteMenuItem();
                item.setEnabled(true);
                Toast.makeText(this, favourite ? "Added to favorites" : "Removed from favorites",
                        Toast.LENGTH_SHORT).show();
            });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateFavoriteMenuItem() {
        if (favoriteMenuItem == null) return;
        String label = favourite ? "Remove from favorites" : "Add to favorites";
        favoriteMenuItem.setIcon(favourite
                ? com.darkmatter.nexora.R.drawable.ic_favorite
                : com.darkmatter.nexora.R.drawable.ic_favorite_border);
        favoriteMenuItem.setTitle(label);
        favoriteMenuItem.setContentDescription(label);
        favoriteMenuItem.setIconTintList(android.content.res.ColorStateList.valueOf(
                getColor(com.darkmatter.nexora.R.color.brand_blue)));
    }

    private void addSelectButton() {
        addSectionTitle("01  ·  Choose an image");
        selectButton = new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        selectButton.setText("Browse images");
        selectButton.setAllCaps(false);
        selectButton.setCornerRadius(dp(14));
        selectButton.setLayoutParams(fullWidth());
        selectButton.setOnClickListener(v -> picker.launch("image/*"));
        binding.toolContent.addView(selectButton);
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
        addSectionTitle("Preview");
        com.google.android.material.card.MaterialCardView previewCard =
                new com.google.android.material.card.MaterialCardView(this);
        previewCard.setRadius(dp(20));
        previewCard.setCardElevation(0f);
        previewCard.setCardBackgroundColor(getColor(com.darkmatter.nexora.R.color.surface_card));
        previewCard.setStrokeWidth(getResources().getDimensionPixelSize(com.darkmatter.nexora.R.dimen.card_stroke));
        previewCard.setStrokeColor(getColor(com.darkmatter.nexora.R.color.outline_soft));

        imagePreview = new ImageView(this);
        imagePreview.setAdjustViewBounds(true);
        imagePreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imagePreview.setMaxHeight(dp(320));
        imagePreview.setMinimumHeight(dp(180));
        imagePreview.setPadding(dp(12), dp(12), dp(12), dp(12));
        previewCard.addView(imagePreview);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewParams.bottomMargin = dp(12);
        binding.toolContent.addView(previewCard, previewParams);

        imageDetails = new TextView(this);
        imageDetails.setText("Choose an image to see its preview and details.");
        imageDetails.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium);
        imageDetails.setTextColor(getColor(com.darkmatter.nexora.R.color.text_primary));
        imageDetails.setPadding(dp(18), dp(16), dp(18), dp(16));
        imageDetails.setBackgroundResource(com.darkmatter.nexora.R.drawable.bg_icon_tile);
        binding.toolContent.addView(imageDetails);
        addSectionTitle("Adjust");

        if (tool.getId().equals("image_compress")) {
            TextView qualityLabel = new TextView(this);
            qualityLabel.setText("Quality: 75%");
            qualityLabel.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
            qualityLabel.setTextColor(getColor(com.darkmatter.nexora.R.color.text_primary));
            qualityLabel.setPadding(dp(4), dp(8), dp(4), 0);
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
                imagePreview.setImageBitmap(processed);
                int originalBytes = estimateOriginalSize();
                int resultBytes = bytes.length;
                double saved = originalBytes == 0 ? 0
                        : Math.max(0, (1 - (double) resultBytes / originalBytes) * 100);
                imageDetails.setText("Original: " + humanSize(originalBytes)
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
                    imagePreview.setImageBitmap(processed);
                    imageDetails.setText(width + " × " + height + " pixels");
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
                imagePreview.setImageBitmap(processed);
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
                imageDetails.setText("Converted to " + selected);
            });
        } else if (tool.getId().equals("image_size")) {
            addAction("Calculate image size", () -> {
                if (original == null) { toast("Select an image first."); return; }
                imageDetails.setText(original.getWidth() + " × " + original.getHeight() + " pixels"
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
                imagePreview.setImageBitmap(processed);
                imageDetails.setText(processed.getWidth() + " × " + processed.getHeight() + " pixels");
            });
        }

        addSectionTitle("Export");
        addAction("Save & share", () -> saveAndShare(processed == null ? original : processed));
    }

    private void addSectionTitle(String title) {
        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
        heading.setTextColor(getColor(com.darkmatter.nexora.R.color.text_primary));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(12);
        params.bottomMargin = dp(8);
        heading.setLayoutParams(params);
        binding.toolContent.addView(heading);
    }

    private TextInputLayout addInput(String hint) {
        TextInputLayout layout = new TextInputLayout(this);
        layout.setHint(hint);
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        layout.setBoxBackgroundColor(getColor(com.darkmatter.nexora.R.color.surface_card));
        layout.setBoxStrokeWidth(0);
        layout.setBoxStrokeWidthFocused(0);
        layout.setBoxCornerRadii(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        layout.setLayoutParams(params);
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
        button.setAllCaps(false);
        button.setCornerRadius(dp(14));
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
            imagePreview.setImageBitmap(original);
            selectButton.setText("Change image");
            imageDetails.setText(original.getWidth() + " × " + original.getHeight() + " pixels"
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
