package com.example.salesapplication.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.salesapplication.ui.adapter.TransactionsAdapter;
import com.example.salesapplication.ui.dialog.TransactionDetailsBottomSheet;

import com.example.salesapplication.data.model.Transaction;
import com.example.salesapplication.databinding.FragmentTransactionsListBinding;
import com.example.salesapplication.ui.viewmodel.TransactionViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
import timber.log.Timber;

@AndroidEntryPoint
public class TransactionsListFragment extends Fragment implements TransactionsAdapter.OnItemClickListener {

    private static final String ARG_TAB = "arg_tab";
    public static final int TAB_ALL = 0;
    public static final int TAB_SYNCED = 1;
    public static final int TAB_UNSYNCED = 2;

    private int tabType = TAB_ALL;

    private FragmentTransactionsListBinding binding;
    private TransactionViewModel viewModel;
    private TransactionsAdapter adapter;

    public static TransactionsListFragment newInstance(int tabType) {
        TransactionsListFragment f = new TransactionsListFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_TAB, tabType);
        f.setArguments(b);
        return f;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentTransactionsListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        if (getArguments() != null) {
            tabType = getArguments().getInt(ARG_TAB, TAB_ALL);
        }

        viewModel = new ViewModelProvider(requireParentFragment()).get(TransactionViewModel.class);
        adapter = new TransactionsAdapter(this);

        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTransactions.setAdapter(adapter);

        observeData();
    }

    private void observeData() {
        Observer<List<Transaction>> observer = transactions -> {
            if (transactions != null && !transactions.isEmpty()) {
                for (int i = 0; i < transactions.size(); i++) {
                    Transaction t = transactions.get(i);
                    Timber.tag("TX_DEBUG").d("item[" + i + "] id=" + t.getId() + " amount=" + t.getAmount() + " status=" + t.getStatus());
                }
                adapter.submitList(new ArrayList<>(transactions));
                binding.emptyStateContainer.setVisibility(View.GONE);
            } else {
                Timber.d("Transaction is null");
                adapter.submitList(Collections.emptyList());
                binding.emptyStateContainer.setVisibility(View.VISIBLE);
            }
        };

        switch (tabType) {
            case TAB_SYNCED:
                viewModel.getSyncedTransactions().observe(getViewLifecycleOwner(), observer);
                break;
            case TAB_UNSYNCED:
                viewModel.getUnsyncedTransactions().observe(getViewLifecycleOwner(), observer);
                break;
            case TAB_ALL:
            default:
                viewModel.getAllTransactions().observe(getViewLifecycleOwner(), observer);
                break;
        }
    }

    @Override
    public void onItemClick(Transaction transaction) {
        TransactionDetailsBottomSheet sheet = TransactionDetailsBottomSheet.newInstance(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getPaymentMethod(),
                transaction.getTimestamp(),
                transaction.getStatus(),
                transaction.getLatitude(),
                transaction.getLongitude()
        );
        sheet.show(getParentFragmentManager(), "transaction_details");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
