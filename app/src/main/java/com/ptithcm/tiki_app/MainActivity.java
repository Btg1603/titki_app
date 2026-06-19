// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/MainActivity.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.ptithcm.tiki_app.databinding.ActivityMainBinding;
import com.ptithcm.tiki_app.utils.AuthPrefs;
import com.ptithcm.tiki_app.data.network.ApiClient;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private AuthPrefs authPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authPrefs = new AuthPrefs(this);

        // Restore token if exists
        String token = authPrefs.getToken();
        if (token != null) {
            ApiClient.setToken(token);
        }

        // Setup Navigation
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
            .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            BottomNavigationView bottomNav = binding.bottomNav;
            NavigationUI.setupWithNavController(bottomNav, navController);
        }
    }
}
