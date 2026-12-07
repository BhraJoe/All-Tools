package com.darkmatter.nexora.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.darkmatter.nexora.R;
import com.darkmatter.nexora.databinding.FragmentMessageBinding;
import com.darkmatter.nexora.database.AllToolsDatabase;
import com.darkmatter.nexora.database.RecentToolEntity;
import com.darkmatter.nexora.tools.ToolCatalog;
import com.darkmatter.nexora.models.Tool;
import com.darkmatter.nexora.activities.PdfToolActivity;
import com.darkmatter.nexora.activities.ImageToolActivity;
import com.darkmatter.nexora.activities.QrScannerActivity;
import com.darkmatter.nexora.activities.ToolActivity;
import com.google.android.material.card.MaterialCardView;
import android.widget.LinearLayout;
import android.content.Intent;
import android.view.Gravity;
import android.widget.TextView;
import java.util.List;
import java.util.concurrent.Executors;

public class HistoryFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        FragmentMessageBinding binding = FragmentMessageBinding.inflate(inflater, container, false);
        binding.messageIcon.setText("◷");
        binding.messageTitle.setText(R.string.history_empty_title);
        binding.messageDescription.setText(R.string.history_empty_description);
        Executors.newSingleThreadExecutor().execute(() -> {
            List<RecentToolEntity> recents = AllToolsDatabase.getInstance(requireContext())
                    .appDao().getRecents();
            requireActivity().runOnUiThread(() -> {
                if (recents.isEmpty()) return;
                binding.messageTitle.setText("Recent utilities");
                binding.messageDescription.setText(recents.size() + " tools opened");
                binding.messageIcon.setText("◷");
                LinearLayout root = (LinearLayout) binding.getRoot();
                root.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                for (RecentToolEntity recent : recents) {
                    Tool tool = ToolCatalog.find(recent.toolId);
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
