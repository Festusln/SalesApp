package com.example.salesapplication.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.salesapplication.databinding.FragmentHistoryBinding;
import com.example.salesapplication.ui.adapter.TransactionsPagerAdapter;
import com.google.android.material.tabs.TabLayoutMediator;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class HistoryFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private static final String[] TAB_TITLES = {"All", "Synced", "Unsynced"};

    public HistoryFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TransactionsPagerAdapter adapter = new TransactionsPagerAdapter(this);
        binding.historyViewPager.setAdapter(adapter);

        new TabLayoutMediator(binding.historyTabLayout, binding.historyViewPager,
                (tab, position) -> tab.setText(TAB_TITLES[position])
        ).attach();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
