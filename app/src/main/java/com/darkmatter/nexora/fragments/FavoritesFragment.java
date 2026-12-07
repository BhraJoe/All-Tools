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
import com.darkmatter.nexora.database.AllToolsDatabase;
import com.darkmatter.nexora.database.FavouriteEntity;
import com.darkmatter.nexora.tools.ToolCatalog;
import com.darkmatter.nexora.models.Tool;
import com.darkmatter.nexora.activities.PdfToolActivity;
import com.darkmatter.nexora.activities.ImageToolActivity;
import com.darkmatter.nexora.activities.QrScannerActivity;
import com.darkmatter.nexora.activities.ToolActivity;
import com.google.android.material.card.MaterialCardView;
import java.util.List;
import java.util.concurrent.Executors;

public class FavoritesFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        FragmentMessageBinding binding = FragmentMessageBinding.inflate(inflater, container, false);
        binding.messageIcon.setText("♡");
        binding.messageTitle.setText(R.string.favorites_empty_title);
        binding.messageDescription.setText(R.string.favorites_empty_description);
        Executors.newSingleThreadExecutor().execute(() -> {
            List<FavouriteEntity> favourites = AllToolsDatabase.getInstance(requireContext())
                    .appDao().getFavourites();
            requireActivity().runOnUiThread(() -> {
                if (favourites.isEmpty()) return;
                binding.messageTitle.setText("Saved utilities");
                binding.messageDescription.setText(favourites.size() + " favorites");
                binding.messageIcon.setText("♡");
                LinearLayout root = (LinearLayout) binding.getRoot();
                root.setGravity(android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL);
                for (FavouriteEntity favourite : favourites) {
                    Tool tool = ToolCatalog.find(favourite.toolId);
                    if (tool == null) continue;
                    root.addView(createToolCard(tool));
                }
            });
        });
        return binding.getRoot();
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
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(margin * 2, margin * 2, margin * 2, margin * 2);
        TextView title = new TextView(requireContext());
        title.setText(tool.getTitle());
        title.setTextColor(requireContext().getColor(R.color.text_primary));
        title.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleSmall);
        content.addView(title);
        TextView description = new TextView(requireContext());
        description.setText(tool.getDescription());
        description.setTextColor(requireContext().getColor(R.color.text_secondary));
        description.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall);
        content.addView(description);
        card.addView(content);
        card.setOnClickListener(v -> openTool(tool));
        return card;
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
