package com.darkmatter.nexora.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.darkmatter.nexora.R;
import com.darkmatter.nexora.databinding.FragmentMessageBinding;
import com.darkmatter.nexora.database.AppRepository;
import com.darkmatter.nexora.database.FavouriteEntity;
import com.darkmatter.nexora.tools.ToolCatalog;
import com.darkmatter.nexora.models.Tool;
import com.darkmatter.nexora.activities.PdfToolActivity;
import com.darkmatter.nexora.activities.ImageToolActivity;
import com.darkmatter.nexora.activities.QrScannerActivity;
import com.darkmatter.nexora.activities.ToolActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;

public class FavoritesFragment extends Fragment {
    private FragmentMessageBinding binding;
    private AppRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMessageBinding.inflate(inflater, container, false);
        repository = new AppRepository(requireContext());
        binding.messageIcon.setText("♡");
        binding.messageTitle.setText(R.string.favorites_empty_title);
        binding.messageDescription.setText(R.string.favorites_empty_description);
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavourites();
    }

    private void loadFavourites() {
        if (repository == null || binding == null) return;
        repository.getFavourites(favourites -> {
            if (binding == null) return;
            LinearLayout content = binding.messageContent;
            while (content.getChildCount() > 3) {
                content.removeViewAt(3);
            }

            int visibleCount = 0;
            for (FavouriteEntity favourite : favourites) {
                Tool tool = ToolCatalog.find(favourite.toolId);
                if (tool == null) continue;
                content.addView(createToolCard(tool));
                visibleCount++;
            }

            if (visibleCount == 0) {
                content.setGravity(android.view.Gravity.CENTER);
                binding.messageIcon.setVisibility(View.VISIBLE);
                binding.messageTitle.setText(R.string.favorites_empty_title);
                binding.messageDescription.setText(R.string.favorites_empty_description);
            } else {
                content.setGravity(android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL);
                binding.messageIcon.setVisibility(View.GONE);
                binding.messageTitle.setText("Saved utilities");
                binding.messageDescription.setText(visibleCount + " favorites · tap a tool to open it");
            }
        });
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
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.topMargin = margin;
        card.setLayoutParams(cardParams);

        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(android.view.Gravity.CENTER_VERTICAL);
        content.setPadding(margin * 2, margin, margin, margin);

        LinearLayout textContent = new LinearLayout(requireContext());
        textContent.setOrientation(LinearLayout.VERTICAL);
        textContent.setPadding(0, margin, margin, margin);
        TextView title = new TextView(requireContext());
        title.setText(tool.getTitle());
        title.setTextColor(requireContext().getColor(R.color.text_primary));
        title.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
        textContent.addView(title);
        TextView description = new TextView(requireContext());
        description.setText(tool.getDescription());
        description.setTextColor(requireContext().getColor(R.color.text_secondary));
        description.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
        textContent.addView(description);
        content.addView(textContent, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        MaterialButton remove = new MaterialButton(requireContext(), null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        remove.setText("Remove");
        remove.setAllCaps(false);
        remove.setMinWidth(0);
        remove.setPadding(margin, 0, margin, 0);
        content.addView(remove, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)));
        card.addView(content);
        card.setOnClickListener(v -> openTool(tool));
        remove.setOnClickListener(v -> {
            repository.setFavourite(tool.getId(), false);
            loadFavourites();
        });
        return card;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }

    private void openTool(Tool tool) {
        if ("PDF".equals(tool.getCategory())) {
            startActivity(new Intent(requireContext(), PdfToolActivity.class).putExtra(PdfToolActivity.EXTRA_TOOL_ID, tool.getId()));
        } else if ("Image".equals(tool.getCategory())) {
            startActivity(new Intent(requireContext(), ImageToolActivity.class).putExtra(ImageToolActivity.EXTRA_TOOL_ID, tool.getId()));
        } else if ("qr_scan".equals(tool.getId()) || "barcode_scan".equals(tool.getId())) {
            startActivity(new Intent(requireContext(), QrScannerActivity.class).putExtra(QrScannerActivity.EXTRA_TOOL_ID, tool.getId()));
        } else {
            startActivity(new Intent(requireContext(), ToolActivity.class).putExtra(ToolActivity.EXTRA_TOOL_ID, tool.getId()));
        }
    }
}
