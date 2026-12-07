package com.darkmatter.nexora.activities;

import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.Menu;
import android.view.MenuItem;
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

import com.darkmatter.nexora.databinding.ActivityPdfToolBinding;
import com.darkmatter.nexora.database.AppRepository;
import com.darkmatter.nexora.models.Tool;
import com.darkmatter.nexora.tools.ToolCatalog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.io.MemoryUsageSetting;
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.pdmodel.PDPage;
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream;
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle;
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class PdfToolActivity extends AppCompatActivity {
    public static final String EXTRA_TOOL_ID = "tool_id";

    private ActivityPdfToolBinding binding;
    private Tool tool;
    private Uri selectedPdf;
    private final List<Uri> selectedPdfs = new ArrayList<>();
    private final List<Uri> selectedImages = new ArrayList<>();
    private TextView status;
    private ImageView preview;
    private ActivityResultLauncher<String> pdfPicker;
    private ActivityResultLauncher<String[]> pdfMultiPicker;
    private ActivityResultLauncher<String[]> imageMultiPicker;
    private AppRepository repository;
    private boolean favourite;
    private MenuItem favoriteMenuItem;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPdfToolBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        PDFBoxResourceLoader.init(this);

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

        pdfPicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                selectedPdf = uri;
                status.setText("Selected: " + safeName(uri));
            }
        });
        pdfMultiPicker = registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
            selectedPdfs.clear();
            if (uris != null) selectedPdfs.addAll(uris);
            status.setText(selectedPdfs.isEmpty()
                    ? "No PDF files selected"
                    : selectedPdfs.size() + " PDF files selected");
        });
        imageMultiPicker = registerForActivityResult(new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
            selectedImages.clear();
            if (uris != null) selectedImages.addAll(uris);
            status.setText(selectedImages.isEmpty()
                    ? "No images selected"
                    : selectedImages.size() + " images selected");
        });

        status = new TextView(this);
        status.setText("No file selected");
        status.setPadding(dp(18), dp(18), dp(18), dp(18));
        status.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
        status.setTextColor(getColor(com.darkmatter.nexora.R.color.text_primary));
        status.setBackgroundResource(com.darkmatter.nexora.R.drawable.bg_icon_tile);
        binding.toolContent.addView(status);
        buildWorkflow();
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

    private void buildWorkflow() {
        addSectionTitle("01  ·  Select your files");
        if ("pdf_reader".equals(tool.getId())) {
            addButton("Choose PDF document", () -> pdfPicker.launch("application/pdf"), false);
            addSectionTitle("02  ·  Preview");
            addButton("Open first page", this::previewPdf, true);
        } else if ("pdf_merge".equals(tool.getId())) {
            addButton("Choose PDF documents", () -> pdfMultiPicker.launch(new String[]{"application/pdf"}), false);
            addSectionTitle("02  ·  Combine documents");
            addButton("Merge PDFs", this::mergePdfs, true);
        } else if ("pdf_split".equals(tool.getId())) {
            addButton("Choose PDF document", () -> pdfPicker.launch("application/pdf"), false);
            addSectionTitle("02  ·  Split");
            addButton("Split into pages", this::splitPdf, true);
        } else if ("pdf_extract".equals(tool.getId())) {
            addButton("Choose PDF document", () -> pdfPicker.launch("application/pdf"), false);
            addSectionTitle("02  ·  Choose pages");
            TextInputLayout pages = addInput("Pages, for example 1,3-5");
            addSectionTitle("03  ·  Export");
            addButton("Extract selected pages", () -> extractPages(pages), true);
        } else if ("pdf_to_images".equals(tool.getId())) {
            addButton("Choose PDF document", () -> pdfPicker.launch("application/pdf"), false);
            addSectionTitle("02  ·  Convert");
            addButton("Convert pages to PNG", this::pdfToImages, true);
        } else if ("images_to_pdf".equals(tool.getId())) {
            addButton("Choose images", () -> imageMultiPicker.launch(new String[]{"image/*"}), false);
            addSectionTitle("02  ·  Export");
            addButton("Create PDF", this::imagesToPdf, true);
        } else {
            addButton("Choose PDF document", () -> pdfPicker.launch("application/pdf"), false);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void addButton(String name, Runnable action, boolean primary) {
        MaterialButton button = primary
                ? new MaterialButton(this)
                : new MaterialButton(this, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setText(name);
        button.setAllCaps(false);
        button.setCornerRadius(dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        params.bottomMargin = dp(8);
        button.setLayoutParams(params);
        button.setOnClickListener(v -> action.run());
        binding.toolContent.addView(button);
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
        layout.addView(new TextInputEditText(layout.getContext()));
        return layout;
    }

    private String text(TextInputLayout layout) {
        TextInputEditText edit = (TextInputEditText) layout.getEditText();
        return edit == null || edit.getText() == null ? "" : edit.getText().toString().trim();
    }

    private String safeName(Uri uri) {
        String name = uri.getLastPathSegment();
        return name == null ? "document" : name;
    }

    private void previewPdf() {
        if (selectedPdf == null) { toast("Select a PDF first."); return; }
        try {
            File file = copyUri(selectedPdf, "preview.pdf");
            ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            PdfRenderer renderer = new PdfRenderer(descriptor);
            if (renderer.getPageCount() == 0) throw new IllegalArgumentException();
            PdfRenderer.Page page = renderer.openPage(0);
            Bitmap bitmap = Bitmap.createBitmap(page.getWidth() * 2, page.getHeight() * 2,
                    Bitmap.Config.ARGB_8888);
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            page.close();
            renderer.close();
            descriptor.close();
            preview = new ImageView(this);
            preview.setAdjustViewBounds(true);
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            preview.setPadding(dp(12), dp(12), dp(12), dp(12));
            preview.setBackgroundResource(com.darkmatter.nexora.R.drawable.bg_icon_tile);
            preview.setImageBitmap(bitmap);
            binding.toolContent.addView(preview);
            status.setText("Preview: page 1 of " + countPdfPages(file));
        } catch (Exception e) {
            toast("This file is not a readable PDF.");
        }
    }

    private int countPdfPages(File file) {
        try (PDDocument document = PDDocument.load(file)) {
            return document.getNumberOfPages();
        } catch (Exception e) {
            return 0;
        }
    }

    private void mergePdfs() {
        if (selectedPdfs.size() < 2) { toast("Select at least two PDF files."); return; }
        try {
            PDFMergerUtility merger = new PDFMergerUtility();
            File output = new File(getCacheDir(), "merged-" + System.currentTimeMillis() + ".pdf");
            merger.setDestinationFileName(output.getAbsolutePath());
            for (Uri uri : selectedPdfs) merger.addSource(copyUri(uri, "merge-" + System.currentTimeMillis() + ".pdf"));
            merger.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly());
            status.setText("Merged PDF ready");
            shareFile(output, "application/pdf");
        } catch (Exception e) {
            toast("Could not merge these PDF files.");
        }
    }

    private void splitPdf() {
        if (selectedPdf == null) { toast("Select a PDF first."); return; }
        try {
            File source = copyUri(selectedPdf, "split-source.pdf");
            PDDocument sourceDocument = PDDocument.load(source);
            int pages = sourceDocument.getNumberOfPages();
            for (int i = 0; i < pages; i++) {
                PDDocument outputDocument = new PDDocument();
                outputDocument.importPage(sourceDocument.getPage(i));
                File output = new File(getCacheDir(), "page-" + (i + 1) + ".pdf");
                outputDocument.save(output);
                outputDocument.close();
            }
            sourceDocument.close();
            status.setText(pages + " PDF pages created");
            toast("Separate PDFs saved in app cache");
        } catch (Exception e) {
            toast("Could not split this PDF.");
        }
    }

    private void extractPages(TextInputLayout pagesLayout) {
        if (selectedPdf == null) { toast("Select a PDF first."); return; }
        try {
            String pageText = text(pagesLayout);
            if (pageText.isEmpty()) throw new IllegalArgumentException();
            List<Integer> pages = parsePages(pageText);
            File source = copyUri(selectedPdf, "extract-source.pdf");
            PDDocument sourceDocument = PDDocument.load(source);
            PDDocument outputDocument = new PDDocument();
            for (int page : pages) {
                if (page >= 1 && page <= sourceDocument.getNumberOfPages()) {
                    outputDocument.importPage(sourceDocument.getPage(page - 1));
                }
            }
            if (outputDocument.getNumberOfPages() == 0) throw new IllegalArgumentException();
            File output = new File(getCacheDir(), "extracted-" + System.currentTimeMillis() + ".pdf");
            outputDocument.save(output);
            outputDocument.close();
            sourceDocument.close();
            status.setText("Extracted PDF ready");
            shareFile(output, "application/pdf");
        } catch (Exception e) {
            toast("Enter a valid page range such as 1,3-5.");
        }
    }

    private List<Integer> parsePages(String input) {
        List<Integer> pages = new ArrayList<>();
        for (String item : input.split(",")) {
            String trimmed = item.trim();
            if (trimmed.contains("-")) {
                String[] range = trimmed.split("-", -1);
                int start = Integer.parseInt(range[0].trim());
                int end = Integer.parseInt(range[1].trim());
                if (start > end) throw new IllegalArgumentException();
                for (int i = start; i <= end; i++) pages.add(i);
            } else {
                pages.add(Integer.parseInt(trimmed));
            }
        }
        return pages;
    }

    private void pdfToImages() {
        if (selectedPdf == null) { toast("Select a PDF first."); return; }
        try {
            File source = copyUri(selectedPdf, "images-source.pdf");
            ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(source, ParcelFileDescriptor.MODE_READ_ONLY);
            PdfRenderer renderer = new PdfRenderer(descriptor);
            ArrayList<Uri> uris = new ArrayList<>();
            for (int i = 0; i < renderer.getPageCount(); i++) {
                PdfRenderer.Page page = renderer.openPage(i);
                Bitmap bitmap = Bitmap.createBitmap(page.getWidth() * 2, page.getHeight() * 2,
                        Bitmap.Config.ARGB_8888);
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                page.close();
                File file = new File(getCacheDir(), "pdf-page-" + (i + 1) + ".png");
                try (FileOutputStream stream = new FileOutputStream(file)) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                }
                uris.add(FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file));
            }
            renderer.close();
            descriptor.close();
            status.setText(rendererCount(uris.size()) + " PNG images ready");
            Intent share = new Intent(Intent.ACTION_SEND_MULTIPLE);
            share.setType("image/png");
            share.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(share, "Share PDF pages"));
        } catch (Exception e) {
            toast("Could not convert this PDF.");
        }
    }

    private String rendererCount(int count) {
        return String.valueOf(count);
    }

    private void imagesToPdf() {
        if (selectedImages.isEmpty()) { toast("Select at least one image."); return; }
        try (PDDocument document = new PDDocument()) {
            for (Uri uri : selectedImages) {
                File imageFile = copyUri(uri, "image-" + System.currentTimeMillis() + ".jpg");
                PDImageXObject image = PDImageXObject.createFromFileByContent(imageFile, document);
                PDPage page = new PDPage(new PDRectangle(image.getWidth(), image.getHeight()));
                document.addPage(page);
                try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                    stream.drawImage(image, 0, 0, image.getWidth(), image.getHeight());
                }
            }
            File output = new File(getCacheDir(), "images-" + System.currentTimeMillis() + ".pdf");
            document.save(output);
            status.setText("PDF ready");
            shareFile(output, "application/pdf");
        } catch (Exception e) {
            toast("Could not create a PDF from these images.");
        }
    }

    private File copyUri(Uri uri, String name) throws Exception {
        File file = new File(getCacheDir(), name);
        try (InputStream input = getContentResolver().openInputStream(uri);
             FileOutputStream output = new FileOutputStream(file)) {
            if (input == null) throw new IllegalArgumentException();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) > 0) {
                output.write(buffer, 0, count);
            }
        }
        return file;
    }

    private void shareFile(File file, String type) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(type);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, "Share result"));
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
