package com.darkmatter.nexora.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.darkmatter.nexora.R;
import com.darkmatter.nexora.databinding.FragmentHomeBinding;
import com.darkmatter.nexora.models.Tool;
import com.darkmatter.nexora.tools.ToolCatalog;
import com.darkmatter.nexora.activities.ImageToolActivity;
import com.darkmatter.nexora.activities.PdfToolActivity;
import com.darkmatter.nexora.activities.QrScannerActivity;
import com.darkmatter.nexora.activities.ToolActivity;
import com.darkmatter.nexora.utils.CategorySearch;
import com.darkmatter.nexora.database.AppRepository;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textview.MaterialTextView;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private final List<Category> categories = new ArrayList<>();
    private AppRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        repository = new AppRepository(requireContext());
        loadCategories();
        renderCategories("");
        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderCategories(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        binding.searchInput.setOnEditorActionListener((view, actionId, event) -> {
            Editable text = binding.searchInput.getText();
            if (text != null && text.toString().trim().length() >= 2) {
                repository.addSearch(text.toString().trim());
            }
            return true;
        });
        return binding.getRoot();
    }

    private void loadCategories() {
        categories.clear();
        categories.add(new Category("All tools", "Browse every utility", "ALL"));
        categories.add(new Category("PDF", "Read, organize and transform documents", "PDF"));
        categories.add(new Category("Image", "Resize, compress and prepare images", "IMG"));
        categories.add(new Category("QR & Scanner", "Create codes and scan what matters", "QR"));
        categories.add(new Category("Text", "Quick tools for everyday writing", "TXT"));
        categories.add(new Category("Security", "Private, on-device security helpers", "SEC"));
        categories.add(new Category("Calculators", "Fast answers for practical questions", "CAL"));
        categories.add(new Category("Productivity", "Small tools to keep your day moving", "PRO"));
    }

    private void renderCategories(String query) {
        if (binding == null) return;
        binding.categoryContainer.removeAllViews();
        int matchCount = 0;
        for (Tool tool : ToolCatalog.getTools()) {
            if (CategorySearch.matches(tool.getTitle(), tool.getCategory() + " " + tool.getDescription() + " " + tool.getKeywords(), query)) {
                binding.categoryContainer.addView(createToolCard(tool));
                matchCount++;
            }
        }
        binding.emptySearch.setVisibility(matchCount == 0 ? View.VISIBLE : View.GONE);
        binding.categoryContainer.setVisibility(matchCount == 0 ? View.GONE : View.VISIBLE);
    }

    private View createCategoryCard(Category category) {
        MaterialCardView card = new MaterialCardView(requireContext());
        int margin = getResources().getDimensionPixelSize(R.dimen.spacing_small);
        card.setRadius(getResources().getDimension(R.dimen.card_radius));
        card.setCardElevation(0f);
        card.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.card_stroke));
        card.setStrokeColor(requireContext().getColor(R.color.outline_soft));
        card.setCardBackgroundColor(requireContext().getColor(R.color.surface_card));
        card.setUseCompatPadding(true);

        android.widget.LinearLayout content = new android.widget.LinearLayout(requireContext());
        content.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        content.setGravity(android.view.Gravity.CENTER_VERTICAL);
        content.setPadding(margin, margin, margin, margin);

        MaterialTextView icon = new MaterialTextView(requireContext());
        icon.setText(category.shortLabel);
        icon.setTextColor(requireContext().getColor(R.color.brand_blue));
        icon.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelLarge);
        icon.setGravity(android.view.Gravity.CENTER);
        icon.setBackgroundResource(R.drawable.bg_icon_tile);
        android.widget.LinearLayout.LayoutParams iconParams = new android.widget.LinearLayout.LayoutParams(
                getResources().getDimensionPixelSize(R.dimen.icon_tile_size),
                getResources().getDimensionPixelSize(R.dimen.icon_tile_size));
        content.addView(icon, iconParams);

        android.widget.LinearLayout texts = new android.widget.LinearLayout(requireContext());
        texts.setOrientation(android.widget.LinearLayout.VERTICAL);
        texts.setPadding(margin, 0, 0, 0);
        MaterialTextView title = new MaterialTextView(requireContext());
        title.setText(category.name);
        title.setTextColor(requireContext().getColor(R.color.text_primary));
        title.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
        MaterialTextView description = new MaterialTextView(requireContext());
        description.setText(category.description);
        description.setTextColor(requireContext().getColor(R.color.text_secondary));
        description.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
        texts.addView(title);
        texts.addView(description);
        content.addView(texts, new android.widget.LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(content);

        android.widget.LinearLayout.LayoutParams cardParams = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = margin;
        card.setLayoutParams(cardParams);
        return card;
    }

    private View createToolCard(Tool tool) {
        MaterialCardView card = new MaterialCardView(requireContext());
        int margin = getResources().getDimensionPixelSize(R.dimen.spacing_small);
        card.setRadius(getResources().getDimension(R.dimen.card_radius));
        card.setCardElevation(0f);
        card.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.card_stroke));
        card.setStrokeColor(requireContext().getColor(R.color.outline_soft));
        card.setCardBackgroundColor(requireContext().getColor(R.color.surface_card));
        card.setClickable(true);
        card.setFocusable(true);

        android.widget.LinearLayout content = new android.widget.LinearLayout(requireContext());
        content.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        content.setGravity(android.view.Gravity.CENTER_VERTICAL);
        content.setPadding(margin, margin, margin, margin);

        MaterialTextView icon = new MaterialTextView(requireContext());
        icon.setText(shortCategory(tool.getCategory()));
        icon.setTextColor(requireContext().getColor(R.color.brand_blue));
        icon.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelLarge);
        icon.setGravity(android.view.Gravity.CENTER);
        icon.setBackgroundResource(R.drawable.bg_icon_tile);
        android.widget.LinearLayout.LayoutParams iconParams = new android.widget.LinearLayout.LayoutParams(
                getResources().getDimensionPixelSize(R.dimen.icon_tile_size),
                getResources().getDimensionPixelSize(R.dimen.icon_tile_size));
        content.addView(icon, iconParams);

        android.widget.LinearLayout texts = new android.widget.LinearLayout(requireContext());
        texts.setOrientation(android.widget.LinearLayout.VERTICAL);
        texts.setPadding(margin, 0, 0, 0);
        MaterialTextView title = new MaterialTextView(requireContext());
        title.setText(tool.getTitle());
        title.setTextColor(requireContext().getColor(R.color.text_primary));
        title.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
        MaterialTextView description = new MaterialTextView(requireContext());
        description.setText(tool.getDescription());
        description.setTextColor(requireContext().getColor(R.color.text_secondary));
        description.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
        texts.addView(title);
        texts.addView(description);
        content.addView(texts, new android.widget.LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(content);

        android.widget.LinearLayout.LayoutParams cardParams = new android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = margin;
        card.setLayoutParams(cardParams);
        card.setOnClickListener(view -> openTool(tool));
        return card;
    }

    private String shortCategory(String category) {
        if ("Calculators".equals(category)) return "CAL";
        if ("Productivity".equals(category)) return "PRO";
        if ("QR & Scanner".equals(category)) return "QR";
        if ("Security".equals(category)) return "SEC";
        if ("Text".equals(category)) return "TXT";
        if ("Image".equals(category)) return "IMG";
        return "PDF";
    }

    private void openTool(Tool tool) {
        if (tool.getCategory().equals("PDF")) {
            startActivity(new Intent(requireContext(), PdfToolActivity.class)
                    .putExtra(PdfToolActivity.EXTRA_TOOL_ID, tool.getId()));
            return;
        }
        if (tool.getCategory().equals("Image")) {
            startActivity(new Intent(requireContext(), ImageToolActivity.class)
                    .putExtra(ImageToolActivity.EXTRA_TOOL_ID, tool.getId()));
            return;
        }
        if (tool.getId().equals("qr_scan") || tool.getId().equals("barcode_scan")) {
            startActivity(new Intent(requireContext(), QrScannerActivity.class)
                    .putExtra(QrScannerActivity.EXTRA_TOOL_ID, tool.getId()));
            return;
        }
        startActivity(new Intent(requireContext(), ToolActivity.class)
                .putExtra(ToolActivity.EXTRA_TOOL_ID, tool.getId()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static final class Category {
        final String name;
        final String description;
        final String shortLabel;

        Category(String name, String description, String shortLabel) {
            this.name = name;
            this.description = description;
            this.shortLabel = shortLabel;
        }
    }
}
