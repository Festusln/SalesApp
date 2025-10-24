package com.example.salesapplication.ui.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.salesapplication.R;
import com.example.salesapplication.databinding.ActivityMainBinding;

import java.util.HashSet;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Setup NavController
        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHostFragment.getNavController();

        // Define top-level destinations (fragments linked to BottomNavigationView)
        Set<Integer> topLevelDestinations = new HashSet<>();
        topLevelDestinations.add(R.id.homeFragment);
        topLevelDestinations.add(R.id.historyFragment);

        AppBarConfiguration appBarConfiguration =
                new AppBarConfiguration.Builder(topLevelDestinations).build();

        // Connect BottomNavigationView
        NavigationUI.setupWithNavController(binding.bottomNav, navController);

        // Connect toolbar with NavController and top-level destinations
        NavigationUI.setupWithNavController(binding.topAppBar, navController, appBarConfiguration);

        // Optional: update toolbar title dynamically
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            binding.topAppBar.setTitle(destination.getLabel());
        });
    }
}
