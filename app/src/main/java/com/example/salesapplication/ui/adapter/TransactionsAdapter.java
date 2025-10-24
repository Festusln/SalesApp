package com.example.salesapplication.ui.adapter;

import static com.example.salesapplication.domain.util.GeneralUtil.formatAmount;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.salesapplication.data.model.Transaction;
import com.example.salesapplication.databinding.ItemTransactionBinding;

import java.text.DateFormat;
import java.util.Date;

public class TransactionsAdapter extends ListAdapter<Transaction, TransactionsAdapter.VH> {

    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Transaction transaction);
    }

    public TransactionsAdapter(OnItemClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Transaction>() {
                @Override
                public boolean areItemsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                    return oldItem.getTimestamp() == newItem.getTimestamp()
                            && (oldItem.getAmount() == null ? newItem.getAmount() == null : oldItem.getAmount().equals(newItem.getAmount()))
                            && (oldItem.getStatus() == null ? newItem.getStatus() == null : oldItem.getStatus().equals(newItem.getStatus()));
                }
            };

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Transaction t = getItem(position);
        holder.bind(t);
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemTransactionBinding b;

        VH(@NonNull ItemTransactionBinding binding) {
            super(binding.getRoot());
            this.b = binding;

            binding.getRoot().setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    Transaction tx = getItem(pos);
                    listener.onItemClick(tx);
                }
            });
        }

        void bind(Transaction t) {
            b.tvAmount.setText(t.getAmount() != null ? formatAmount(t.getAmount()) : "₦0.00");

            DateFormat df = android.text.format.DateFormat.getDateFormat(b.getRoot().getContext());
            DateFormat tf = android.text.format.DateFormat.getTimeFormat(b.getRoot().getContext());
            String dateTime = tf.format(new Date(t.getTimestamp())) + " • " + df.format(new Date(t.getTimestamp()));
            b.tvTime.setText(dateTime);

            b.tvStatus.setText(t.getStatus() != null ? t.getStatus() : "-");
        }
    }
}
