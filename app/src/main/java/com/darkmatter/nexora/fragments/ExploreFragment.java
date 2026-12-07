package com.darkmatter.nexora.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.darkmatter.nexora.R;
import com.darkmatter.nexora.databinding.FragmentMessageBinding;
import com.darkmatter.nexora.models.Tool;
import com.darkmatter.nexora.tools.ToolCatalog;
import com.darkmatter.nexora.activities.PdfToolActivity;
import com.darkmatter.nexora.activities.ImageToolActivity;
import com.darkmatter.nexora.activities.QrScannerActivity;
import com.darkmatter.nexora.activities.ToolActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import androidx.gridlayout.widget.GridLayout;

public class ExploreFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(requireContext());
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        int page = getResources().getDimensionPixelSize(R.dimen.spacing_page);
        root.setPadding(page, page, page, page);
        scroll.addView(root);

        TextView heading = new TextView(requireContext());
        heading.setText("Every utility");
        heading.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_HeadlineSmall);
        heading.setTextColor(requireContext().getColor(R.color.text_primary));
        root.addView(heading);

        TextView subtitle = new TextView(requireContext());
        subtitle.setText(ToolCatalog.getTools().size() + " tools, organized for quick discovery");
        subtitle.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium);
        subtitle.setTextColor(requireContext().getColor(R.color.text_secondary));
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = getResources().getDimensionPixelSize(R.dimen.spacing_xsmall);
        root.addView(subtitle, subtitleParams);

        TextInputLayout search = new TextInputLayout(requireContext());
        search.setHint("Search all tools");
        search.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        search.setBoxBackgroundColor(requireContext().getColor(R.color.surface_card));
        search.setBoxStrokeWidth(0);
        search.setBoxStrokeWidthFocused(0);
        search.setStartIconDrawable(R.drawable.ic_search);
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchParams.topMargin = getResources().getDimensionPixelSize(R.dimen.spacing_large);
        root.addView(search, searchParams);
        TextInputEditText input = new TextInputEditText(search.getContext());
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        search.addView(input);

        GridLayout grid = new GridLayout(requireContext());
        grid.setColumnCount(2);
        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gridParams.topMargin = getResources().getDimensionPixelSize(R.dimen.spacing_medium);
        root.addView(grid, gridParams);

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                render(grid, s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        render(grid, "");
        return scroll;
    }

    private void render(GridLayout grid, String query) {
        grid.removeAllViews();
        String normalized = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        for (Tool tool : ToolCatalog.getTools()) {
            String haystack = (tool.getTitle() + " " + tool.getCategory() + " "
                    + tool.getDescription() + " " + tool.getKeywords()).toLowerCase(java.util.Locale.ROOT);
            if (normalized.isEmpty() || haystack.contains(normalized)) grid.addView(createCard(tool));
        }
    }

    private View createCard(Tool tool) {
        MaterialCardView card = new MaterialCardView(requireContext());
        int margin = getResources().getDimensionPixelSize(R.dimen.spacing_small);
        card.setRadius(getResources().getDimension(R.dimen.card_radius));
        card.setCardElevation(0f);
        card.setStrokeWidth(getResources().getDimensionPixelSize(R.dimen.card_stroke));
        card.setStrokeColor(requireContext().getColor(R.color.outline_soft));
        card.setCardBackgroundColor(requireContext().getColor(R.color.surface_card));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(margin * 2, margin * 2, margin * 2, margin * 2);

        TextView icon = new TextView(requireContext());
        icon.setText(shortCategory(tool.getCategory()));
        icon.setTextColor(requireContext().getColor(R.color.brand_blue));
        icon.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelLarge);
        icon.setGravity(android.view.Gravity.CENTER);
        icon.setBackgroundResource(R.drawable.bg_icon_tile);
        content.addView(icon, new LinearLayout.LayoutParams(
                getResources().getDimensionPixelSize(R.dimen.icon_tile_size),
                getResources().getDimensionPixelSize(R.dimen.icon_tile_size)));

        TextView title = new TextView(requireContext());
        title.setText(tool.getTitle());
        title.setTextColor(requireContext().getColor(R.color.text_primary));
        title.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
        title.setPadding(0, margin, 0, 0);
        content.addView(title);
        TextView description = new TextView(requireContext());
        description.setText(tool.getDescription());
        description.setTextColor(requireContext().getColor(R.color.text_secondary));
        description.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
        description.setMaxLines(2);
        content.addView(description);
        card.addView(content);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(margin / 2, margin / 2, margin / 2, margin / 2);
        card.setLayoutParams(params);
        card.setOnClickListener(v -> openTool(tool));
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
        if ("PDF".equals(tool.getCategory())) {
            startActivity(new Intent(requireContext(), PdfToolActivity.class)
                    .putExtra(PdfToolActivity.EXTRA_TOOL_ID, tool.getId()));
        } else if ("Image".equals(tool.getCategory())) {
            startActivity(new Intent(requireContext(), ImageToolActivity.class)
                    .putExtra(ImageToolActivity.EXTRA_TOOL_ID, tool.getId()));
        } else if ("qr_scan".equals(tool.getId()) || "barcode_scan".equals(tool.getId())) {
            startActivity(new Intent(requireContext(), QrScannerActivity.class)
                    .putExtra(QrScannerActivity.EXTRA_TOOL_ID, tool.getId()));
        } else {
            startActivity(new Intent(requireContext(), ToolActivity.class)
                    .putExtra(ToolActivity.EXTRA_TOOL_ID, tool.getId()));
        }
    }
}
