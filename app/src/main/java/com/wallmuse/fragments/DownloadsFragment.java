package com.wallmuse.fragments;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.wallmuse.R;
import com.wallmuse.adapters.LocalWallpaperAdapter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DownloadsFragment extends Fragment {

	private static final String WALLMUSE_FOLDER = "Pictures/WallMuse";
	private final List<Uri> wallpaperList = new ArrayList<>();
	private RecyclerView recyclerView;
	private TextView emptyText;
	private LocalWallpaperAdapter adapter;

	public DownloadsFragment() {
		// Required empty public constructor
	}

	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		return inflater.inflate(R.layout.fragment_downloads, container, false);
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		recyclerView = view.findViewById(R.id.recyclerDownloads);
		emptyText = view.findViewById(R.id.emptyText);

		recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
		adapter = new LocalWallpaperAdapter(requireContext(), wallpaperList, uri -> {
			// ✅ When an image is deleted from adapter, update MediaStore
			deleteImageFromMediaStore(uri);
			refreshMediaStore();
			loadWallpapers(); // refresh list instantly
		});
		recyclerView.setAdapter(adapter);
	}

	@Override
	public void onResume() {
		super.onResume();
		refreshMediaStore();
		loadWallpapers();
	}

	private void loadWallpapers() {
		wallpaperList.clear();
		wallpaperList.addAll(fetchWallpapersFromMediaStore(requireContext()));
		adapter.notifyDataSetChanged();
		toggleEmptyState();
	}

	private void toggleEmptyState() {
		boolean isEmpty = wallpaperList.isEmpty();
		emptyText.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
		recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
	}

	/**
	 * ✅ Fetch wallpapers stored in MediaStore under WallMuse folder
	 */
	private List<Uri> fetchWallpapersFromMediaStore(Context context) {
		List<Uri> result = new ArrayList<>();
		Uri collectionUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

		String[] projection = {
				MediaStore.Images.Media._ID,
				MediaStore.Images.Media.RELATIVE_PATH
		};

		String selection = MediaStore.Images.Media.RELATIVE_PATH + " LIKE ?";
		String[] selectionArgs = new String[]{"%" + WALLMUSE_FOLDER + "%"};
		String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";

		try (Cursor cursor = context.getContentResolver().query(
				collectionUri, projection, selection, selectionArgs, sortOrder
		)) {
			if (cursor != null) {
				int idIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
				while (cursor.moveToNext()) {
					long id = cursor.getLong(idIndex);
					Uri uri = ContentUris.withAppendedId(collectionUri, id);
					result.add(uri);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return result;
	}

	/**
	 * ✅ Delete an image and notify MediaStore instantly
	 */
	private void deleteImageFromMediaStore(Uri uri) {
		try {
			requireContext().getContentResolver().delete(uri, null, null);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * ✅ Force MediaStore to refresh for instant updates
	 */
	private void refreshMediaStore() {
		File picturesDir = new File(
				requireContext().getExternalFilesDir(null)
						.getParentFile()
						.getParentFile(),
				"Pictures/WallMuse"
		);

		if (picturesDir.exists()) {
			File[] files = picturesDir.listFiles();
			if (files != null && files.length > 0) {
				String[] paths = new String[files.length];
				for (int i = 0; i < files.length; i++) {
					paths[i] = files[i].getAbsolutePath();
				}
				MediaScannerConnection.scanFile(requireContext(), paths, null, null);
			}
		}
	}
}
