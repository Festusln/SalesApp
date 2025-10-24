package com.example.salesapplication.ui.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.salesapplication.ui.fragment.TransactionsListFragment;

public class TransactionsPagerAdapter extends FragmentStateAdapter {

    public TransactionsPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return TransactionsListFragment.newInstance(position);
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
