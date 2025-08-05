package com.wallmuse.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.wallmuse.R;
import com.wallmuse.fragments.DownloadsFragment;
import com.wallmuse.fragments.FavoritesFragment;
import com.wallmuse.fragments.HomeFragment;
import com.wallmuse.fragments.SettingsFragment;

public class MainActivity extends AppCompatActivity {

	private BottomNavigationView bottomNav;

	// Fragments
	private Fragment homeFragment;
	private Fragment favoritesFragment;
	private Fragment downloadsFragment;
	private Fragment settingsFragment;
	private Fragment activeFragment;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		bottomNav = findViewById(R.id.bottom_navigation);

		// Initialize fragments
		homeFragment = new HomeFragment();
		favoritesFragment = new FavoritesFragment();
		downloadsFragment = new DownloadsFragment();
		settingsFragment = new SettingsFragment();
		activeFragment = homeFragment;

		// Add fragments to fragment manager
		getSupportFragmentManager().beginTransaction()
				.add(R.id.fragment_container, settingsFragment, "Settings").hide(settingsFragment).commit();

		getSupportFragmentManager().beginTransaction()
				.add(R.id.fragment_container, downloadsFragment, "Downloads").hide(downloadsFragment).commit();

		getSupportFragmentManager().beginTransaction()
				.add(R.id.fragment_container, favoritesFragment, "Favorites").hide(favoritesFragment).commit();

		getSupportFragmentManager().beginTransaction()
				.add(R.id.fragment_container, homeFragment, "Home").commit(); // default visible

		// Set navigation logic
		bottomNav.setOnItemSelectedListener(item -> {
			int id = item.getItemId();
			if (id == R.id.nav_home) {
				switchFragment(homeFragment);
				return true;
			} else if (id == R.id.nav_favorites) {
				switchFragment(favoritesFragment);
				return true;
			} else if (id == R.id.nav_downloads) {
				switchFragment(downloadsFragment);
				return true;
			} else if (id == R.id.nav_settings) {
				switchFragment(settingsFragment);
				return true;
			}
			return false;
		});
	}

	private void switchFragment(Fragment targetFragment) {
		if (activeFragment != targetFragment) {
			FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
			transaction.hide(activeFragment).show(targetFragment).commit();
			activeFragment = targetFragment;
		}
	}
}
