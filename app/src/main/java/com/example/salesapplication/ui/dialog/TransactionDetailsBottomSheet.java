package com.example.salesapplication.ui.dialog;

import static com.example.salesapplication.domain.util.GeneralUtil.formatAmount;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.salesapplication.databinding.BottomSheetTransactionDetailsBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.text.DateFormat;
import java.util.Date;

import timber.log.Timber;

public class TransactionDetailsBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_ID = "arg_id";
    private static final String ARG_AMOUNT = "arg_amount";
    private static final String ARG_PAYMENT = "arg_payment";
    private static final String ARG_TIMESTAMP = "arg_timestamp";
    private static final String ARG_STATUS = "arg_status";
    private static final String ARG_LAT = "arg_lat";
    private static final String ARG_LON = "arg_lon";

    private BottomSheetTransactionDetailsBinding binding;

    public static TransactionDetailsBottomSheet newInstance(long id, String amount,
                                                            String paymentMethod, long timestamp,
                                                            String status, Double lat, Double lon) {
        TransactionDetailsBottomSheet f = new TransactionDetailsBottomSheet();
        Bundle b = new Bundle();
        b.putLong(ARG_ID, id);
        b.putString(ARG_AMOUNT, amount);
        b.putString(ARG_PAYMENT, paymentMethod);
        b.putLong(ARG_TIMESTAMP, timestamp);
        b.putString(ARG_STATUS, status);
        if (lat != null) b.putDouble(ARG_LAT, lat);
        if (lon != null) b.putDouble(ARG_LON, lon);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = BottomSheetTransactionDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = getArguments();
        if (args == null) return;

        long id = args.getLong(ARG_ID, 0);
        binding.transId.setText(String.valueOf(id));

        String amountStr = args.getString(ARG_AMOUNT, "0");
        String formattedAmount = formatAmount(amountStr);
        binding.detailAmount.setText(formattedAmount);
        Timber.d("Formatted amount %s", formattedAmount);


        binding.detailPayment.setText(args.getString(ARG_PAYMENT, "-"));

        long ts = args.getLong(ARG_TIMESTAMP, 0);
        if (ts != 0) {
            DateFormat df = android.text.format.DateFormat.getDateFormat(requireContext());
            DateFormat tf = android.text.format.DateFormat.getTimeFormat(requireContext());
            binding.detailTimestamp.setText(tf.format(new Date(ts)) + " • " + df.format(new Date(ts)));
        } else {
            binding.detailTimestamp.setText("-");
        }

        String status = args.getString(ARG_STATUS, "-");
        binding.detailStatus.setText(status);

        if (args.containsKey(ARG_LAT)) {
            binding.detailLat.setText(String.valueOf(args.getDouble(ARG_LAT)));
        } else binding.detailLat.setText("-");

        if (args.containsKey(ARG_LON)) {
            binding.detailLon.setText(String.valueOf(args.getDouble(ARG_LON)));
        } else binding.detailLon.setText("-");

        binding.btnClose.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
