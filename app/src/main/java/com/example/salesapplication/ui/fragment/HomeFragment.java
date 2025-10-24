package com.example.salesapplication.ui.fragment;

import static com.example.salesapplication.domain.util.GeneralUtil.isNetworkAvailable;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.example.salesapplication.R;
import com.example.salesapplication.data.model.Transaction;
import com.example.salesapplication.databinding.FragmentHomeBinding;
import com.example.salesapplication.domain.util.LocationHelper;
import com.example.salesapplication.ui.dialog.TransactionDetailsBottomSheet;
import com.example.salesapplication.ui.viewmodel.TransactionViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.concurrent.Executors;

import dagger.hilt.android.AndroidEntryPoint;
import timber.log.Timber;

@AndroidEntryPoint
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private TransactionViewModel transactionViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        NavController navController = NavHostFragment.findNavController(this);

        // FragmentResultListener for payment result
        getParentFragmentManager().setFragmentResultListener(
                "payment_result",
                getViewLifecycleOwner(),
                (requestKey, bundle) -> {
                    if (bundle == null) return;

                    String amount = bundle.getString("amount");
                    String paymentMethod = bundle.getString("paymentMethod");

                    double latitude = transactionViewModel.getLatitude();
                    double longitude = transactionViewModel.getLongitude();

                    long currentTimeMillis = System.currentTimeMillis(); // milliseconds since epoch
                    Timber.tag("Payment Data").d(
                            "Payment result received: amount=%s, method=%s, lat=%f, lng=%f, time=%d",
                            amount, paymentMethod, latitude, longitude, currentTimeMillis
                    );

                    Transaction transaction = new Transaction(
                            amount,
                            paymentMethod,
                            currentTimeMillis,
                            "pending",
                            latitude,
                            longitude
                    );

                    transactionViewModel.saveTransaction(transaction);

                    // Display transaction receipt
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
        );

        // Handle Sales Transaction button
        binding.salesTransactionButton.setOnClickListener(v ->
                LocationHelper.getCurrentLocation(requireActivity(), new LocationHelper.LocationCallbackInterface() {
                    @Override
                    public void onLocationReceived(double latitude, double longitude) {
                        Timber.tag("LOCATION").d("Lat=%f, Lng=%f", latitude, longitude);
                        transactionViewModel.setLocation(latitude, longitude);

                        // Only navigate if still on HomeFragment
                        if (navController.getCurrentDestination() != null &&
                                navController.getCurrentDestination().getId() == R.id.homeFragment) {

                            Bundle args = new Bundle();
                            args.putDouble("latitude", latitude);
                            args.putDouble("longitude", longitude);

                            navController.navigate(R.id.action_homeFragment_to_paymentFragment, args);
                        } else {
                            Timber.w("Skipped navigation: not on HomeFragment");
                        }
                    }

                    @Override
                    public void onLocationError(String message) {
                        Timber.tag("LOCATION").e(message);
                        Toast.makeText(requireContext(), "Location required: " + message, Toast.LENGTH_SHORT).show();
                    }
                })
        );

        // Handle History button
        binding.historyCard.setOnClickListener(v -> {
            navController.popBackStack(R.id.historyFragment, false);
            BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottomNav);
            bottomNav.setSelectedItemId(R.id.historyFragment);
        });

        // Handle Sync Card button
        binding.syncCard.setOnClickListener(v -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                // Synchronously read unsynced transactions
                List<Transaction> unsynced = transactionViewModel.getPendingTransactionsList();

                requireActivity().runOnUiThread(() -> {
                    if (unsynced == null || unsynced.isEmpty()) {
                        Toast.makeText(requireContext(), "No unsynced transactions", Toast.LENGTH_SHORT).show();
                    } else if (!isNetworkAvailable(requireContext())) {
                        Toast.makeText(requireContext(), "No network available", Toast.LENGTH_SHORT).show();
                    } else {
                        // Check if WorkManager has pending sync work
                        WorkManager.getInstance(requireContext())
                                .getWorkInfosForUniqueWork("ImmediateSyncWork")
                                .addListener(() -> {
                                    try {
                                        List<WorkInfo> workInfos = WorkManager.getInstance(requireContext())
                                                .getWorkInfosForUniqueWork("ImmediateSyncWork")
                                                .get();

                                        requireActivity().runOnUiThread(() -> {
                                            if (workInfos == null || workInfos.isEmpty()) {
                                                Toast.makeText(requireContext(), "Transaction(s) synced", Toast.LENGTH_SHORT).show();
                                            } else {
                                                // Show progress overlay
                                                binding.progressOverlay.setVisibility(View.VISIBLE);

                                                // Observe the work status
                                                WorkManager.getInstance(requireContext())
                                                        .getWorkInfosByTagLiveData("ImmediateSyncWork")
                                                        .observe(getViewLifecycleOwner(), liveWorkInfos -> {
                                                            if (liveWorkInfos == null || liveWorkInfos.isEmpty()){
                                                                binding.progressOverlay.setVisibility(View.GONE);
                                                                Toast.makeText(requireContext(), "Transaction(s) synced", Toast.LENGTH_SHORT).show();
                                                                return;
                                                            }

                                                            WorkInfo info = liveWorkInfos.get(0);
                                                            if (info.getState().isFinished()) {
                                                                binding.progressOverlay.setVisibility(View.GONE);

                                                                if (info.getState() == WorkInfo.State.SUCCEEDED) {
                                                                    Toast.makeText(requireContext(), "Transactions synced successfully", Toast.LENGTH_SHORT).show();
                                                                } else {
                                                                    Toast.makeText(requireContext(), "Sync failed", Toast.LENGTH_SHORT).show();
                                                                }
                                                            }
                                                        });
                                            }
                                        });
                                    } catch (Exception e) {
                                        Timber.e(e);
                                    }
                                }, Executors.newSingleThreadExecutor());

                        // Enqueue immediate sync work if not already enqueued
                        transactionViewModel.enqueueImmediateSyncWork();
                    }
                });
            });
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Prevent memory leaks
    }
}
