package com.wallmuse.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.wallmuse.R;
import com.wallmuse.adapters.WallpaperAdapter;
import com.wallmuse.database.FavoritesDatabaseHelper;
import com.wallmuse.models.Wallpaper;
import com.wallmuse.models.WallpaperItem;
import com.wallmuse.viewmodel.FavoritesViewModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class FavoritesFragment extends Fragment {

	private final List<WallpaperItem> favoriteWallpapers = new ArrayList<>();
	private RecyclerView recyclerView;
	private TextView emptyText;
	private WallpaperAdapter adapter;
	private FavoritesViewModel favoritesViewModel;

	public FavoritesFragment() {
		// Required empty public constructor
	}

	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		return inflater.inflate(R.layout.fragment_favorites, container, false);
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		initViews(view);
		setupRecyclerView();
		setupViewModel();
		fetchFavorites();
	}

	private void initViews(View view) {
		recyclerView = view.findViewById(R.id.recyclerFavorites);
		emptyText = view.findViewById(R.id.emptyText);
	}

	private void setupRecyclerView() {
		adapter = new WallpaperAdapter(requireContext(), favoriteWallpapers, item -> {
			if (item instanceof Wallpaper) {
				removeFavorite((Wallpaper) item);
			}
		});

		recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
		recyclerView.setAdapter(adapter);
	}

	private void setupViewModel() {
		favoritesViewModel = new ViewModelProvider(requireActivity()).get(FavoritesViewModel.class);
		favoritesViewModel.getRefreshLiveData().observe(getViewLifecycleOwner(), refreshed -> {
			if (Boolean.TRUE.equals(refreshed)) {
				fetchFavorites();
				favoritesViewModel.resetRefreshFlag();
			}
		});
	}

	private void removeFavorite(Wallpaper wallpaper) {
		FavoritesDatabaseHelper db = new FavoritesDatabaseHelper(requireContext());
		db.removeFromFavorites(wallpaper.getUrl());

		favoriteWallpapers.remove(wallpaper);
		adapter.notifyDataSetChanged();
		toggleEmptyMessage();
	}

	private void fetchFavorites() {
		FavoritesDatabaseHelper db = new FavoritesDatabaseHelper(requireContext());

		List<Wallpaper> rawFavorites = db.getAllFavorites();
		LinkedHashMap<String, Wallpaper> uniqueMap = new LinkedHashMap<>();

		for (Wallpaper wallpaper : rawFavorites) {
			if (!uniqueMap.containsKey(wallpaper.getUrl())) {
				uniqueMap.put(wallpaper.getUrl(), wallpaper);
			}
		}

		favoriteWallpapers.clear();
		favoriteWallpapers.addAll(uniqueMap.values());

		adapter.notifyDataSetChanged();
		toggleEmptyMessage();
		scrollToTopIfNotEmpty();
	}


	private void toggleEmptyMessage() {
		emptyText.setVisibility(favoriteWallpapers.isEmpty() ? View.VISIBLE : View.GONE);
	}

	private void scrollToTopIfNotEmpty() {
		if (!favoriteWallpapers.isEmpty()) {
			recyclerView.scrollToPosition(0);
		}
	}

	@Override
	public void onResume() {
		super.onResume();
		fetchFavorites(); // fallback refresh
	}
}
