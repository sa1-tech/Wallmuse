package com.wallmuse.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.wallmuse.R;
import com.wallmuse.adapters.WallpaperAdapter;
import com.wallmuse.models.Photo;
import com.wallmuse.models.PhotoResponse;
import com.wallmuse.models.WallpaperItem;
import com.wallmuse.network.APIClient;
import com.wallmuse.network.APIInterface;
import com.wallmuse.viewmodel.FavoritesViewModel;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

	private final List<WallpaperItem> wallpaperItems = new ArrayList<>();
	private RecyclerView recyclerView;
	private WallpaperAdapter adapter;
	private int currentPage = 1;
	private boolean isLoading = false;
	private FavoritesViewModel viewModel;
	private GridLayoutManager layoutManager;

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater,
	                         @Nullable ViewGroup container,
	                         @Nullable Bundle savedInstanceState) {

		View view = inflater.inflate(R.layout.fragment_home, container, false);
		initViews(view);
		initViewModel();
		setupRecyclerView();
		fetchWallpapers(currentPage);
		return view;
	}

	private void initViews(View view) {
		recyclerView = view.findViewById(R.id.recyclerView);
	}

	private void initViewModel() {
		viewModel = new ViewModelProvider(requireActivity()).get(FavoritesViewModel.class);
	}

	private void setupRecyclerView() {
		layoutManager = new GridLayoutManager(getContext(), 2);
		recyclerView.setLayoutManager(layoutManager);

		adapter = new WallpaperAdapter(getContext(), wallpaperItems, item -> {
			// ✅ Only notify FavoritesFragment to refresh
			viewModel.triggerRefresh();
		});


		recyclerView.setAdapter(adapter);

		// 🔹 Pagination
		recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
			@Override
			public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
				super.onScrolled(rv, dx, dy);
				if (dy > 0 && !isLoading && isLastItemVisible()) {
					fetchWallpapers(currentPage);
				}
			}
		});
	}

	private boolean isLastItemVisible() {
		int visibleItemCount = layoutManager.getChildCount();
		int totalItemCount = layoutManager.getItemCount();
		int pastVisibleItems = layoutManager.findFirstVisibleItemPosition();
		return (visibleItemCount + pastVisibleItems) >= totalItemCount;
	}

	private void fetchWallpapers(int page) {
		isLoading = true;

		APIInterface apiInterface = APIClient.getClient().create(APIInterface.class);
		Call<PhotoResponse> call = apiInterface.getCuratedPhotos(page, 30);

		call.enqueue(new Callback<PhotoResponse>() {
			@Override
			public void onResponse(Call<PhotoResponse> call, Response<PhotoResponse> response) {
				isLoading = false;
				if (response.isSuccessful() && response.body() != null) {
					List<Photo> newPhotos = response.body().getPhotos();

					if (newPhotos != null && !newPhotos.isEmpty()) {
						int start = wallpaperItems.size();
						wallpaperItems.addAll(newPhotos);
						adapter.notifyItemRangeInserted(start, newPhotos.size());
						currentPage++;
					} else {
						Toast.makeText(getContext(), "No more wallpapers", Toast.LENGTH_SHORT).show();
					}
				} else {
					Toast.makeText(getContext(), "Failed to load wallpapers", Toast.LENGTH_SHORT).show();
				}
			}

			@Override
			public void onFailure(Call<PhotoResponse> call, Throwable t) {
				isLoading = false;
				Toast.makeText(getContext(), "API Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
			}
		});
	}

	@Override
	public void onResume() {
		super.onResume();
		adapter.notifyDataSetChanged(); // Refresh favorites status
	}
}
