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
import android.widget.LinearLayout;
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
                binding.messageTitle.setText("Recently used");
                binding.messageDescription.setText(recents.size() + " tools available");
                for (RecentToolEntity recent : recents) {
                    Tool tool = ToolCatalog.find(recent.toolId);
                    if (tool == null) continue;
                    android.widget.TextView item = new android.widget.TextView(requireContext());
                    item.setText(tool.getTitle());
                    item.setTextColor(requireContext().getColor(com.darkmatter.nexora.R.color.text_primary));
                    item.setTextSize(16);
                    item.setPadding(32, 24, 32, 24);
                    ((android.widget.LinearLayout) binding.getRoot()).addView(item);
                }
            });
        });
        return binding.getRoot();
    }
}
