package com.example.salesapplication.ui.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.salesapplication.R;
import com.example.salesapplication.databinding.FragmentPaymentBinding;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PaymentFragment extends Fragment {

    private FragmentPaymentBinding binding;
    private final StringBuilder amountDigits = new StringBuilder("0");

    private final NumberFormat groupingFormatter = NumberFormat.getInstance(Locale.US);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPaymentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.paymentToolbar.setTitle("Sales Transaction");
        binding.paymentToolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.paymentToolbar.setNavigationOnClickListener(v ->
                NavHostFragment.findNavController(PaymentFragment.this).navigateUp()
        );

        binding.amountEditText.setShowSoftInputOnFocus(false);
        setupKeypadListeners();
        binding.paymentMethodRadioGroup.setOnCheckedChangeListener((g,i) -> updateCompleteButtonState());
        binding.completePaymentButton.setOnClickListener(v -> handleComplete());

        updateAmountDisplay();
        updateCompleteButtonState();
    }

    private void setupKeypadListeners() {
        View root = binding.getRoot();

        View.OnClickListener digitListener = v -> {
            String key = ((MaterialButton) v).getText().toString();
            handleDigit(key);
        };

        root.findViewById(R.id.key1).setOnClickListener(digitListener);
        root.findViewById(R.id.key2).setOnClickListener(digitListener);
        root.findViewById(R.id.key3).setOnClickListener(digitListener);
        root.findViewById(R.id.key4).setOnClickListener(digitListener);
        root.findViewById(R.id.key5).setOnClickListener(digitListener);
        root.findViewById(R.id.key6).setOnClickListener(digitListener);
        root.findViewById(R.id.key7).setOnClickListener(digitListener);
        root.findViewById(R.id.key8).setOnClickListener(digitListener);
        root.findViewById(R.id.key9).setOnClickListener(digitListener);
        root.findViewById(R.id.key0).setOnClickListener(digitListener);

        root.findViewById(R.id.keyBack).setOnClickListener(v -> {
            if (amountDigits.length() <= 1) {
                amountDigits.setLength(0);
                amountDigits.append("0");
            } else {
                amountDigits.deleteCharAt(amountDigits.length() - 1);
            }
            updateAmountDisplay();
            updateCompleteButtonState();
        });
    }

    private void handleDigit(String digit) {
        if (TextUtils.isEmpty(digit) || !digit.matches("\\d")) return;

        // prevent too long amount
        if (amountDigits.length() >= 12) {
            Toast.makeText(getContext(), "Maximum amount reached", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amountDigits.length() == 1 && amountDigits.charAt(0) == '0') {
            amountDigits.setLength(0);
        }
        amountDigits.append(digit);

        updateAmountDisplay();
        updateCompleteButtonState();
    }

    private void updateAmountDisplay() {
        try {
            long kobo = Long.parseLong(amountDigits.toString());
            long naira = kobo / 100;
            long decimal = kobo % 100;

            String formatted = groupingFormatter.format(naira) + "." +
                    String.format(Locale.US, "%02d", decimal);

            binding.amountEditText.setText(formatted);
        } catch (Exception e) {
            binding.amountEditText.setText("0.00");
        }
    }

    private boolean isAmountValid() {
        try {
            long kobo = Long.parseLong(amountDigits.toString());
            return kobo > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isPaymentMethodSelected() {
        return binding.paymentMethodRadioGroup.getCheckedRadioButtonId() != -1;
    }

    private void updateCompleteButtonState() {
        boolean enabled = isAmountValid() && isPaymentMethodSelected();
        binding.completePaymentButton.setEnabled(enabled);
        binding.completePaymentButton.setAlpha(enabled ? 1f : 0.6f);
    }

    private void handleComplete() {
        if (!isAmountValid()) {
            Toast.makeText(getContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedId = binding.paymentMethodRadioGroup.getCheckedRadioButtonId();
        RadioButton rb = binding.getRoot().findViewById(checkedId);
        String method = (rb != null) ? rb.getText().toString().toLowerCase(Locale.ROOT) : "cash";

        // internal stored is already KOBO, just pass as string
        String amountResult = amountDigits.toString();

        Bundle result = new Bundle();
        result.putString("amount", amountResult);
        result.putString("paymentMethod", method);

        getParentFragmentManager().setFragmentResult("payment_result", result);
        NavHostFragment.findNavController(PaymentFragment.this).navigateUp();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
