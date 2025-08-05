package com.wallmuse.fragments;

import android.content.Intent;
import android.database.ContentObserver;
import android.database.Cursor;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.wallmuse.R;

import java.io.File;

public class SettingsFragment extends Fragment {

	private final Uri MEDIA_URI = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
	private TextView textStorageUsed, textVersion;
	private Button btnClearDownloads, btnRate, btnFeedback;
	private ContentObserver mediaObserver;

	@Nullable
	@Override
	public View onCreateView(@NonNull LayoutInflater inflater,
	                         ViewGroup container,
	                         Bundle savedInstanceState) {
		return inflater.inflate(R.layout.fragment_settings, container, false);
	}

	@Override
	public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
		bindViews(view);
		setupListeners();
		setupMediaObserver();
		updateStorageUsage();
		textVersion.setText("WallMuse v1.0");
	}

	@Override
	public void onResume() {
		super.onResume();
		refreshMediaStore();
		updateStorageUsage();
	}

	@Override
	public void onDestroyView() {
		super.onDestroyView();
		if (mediaObserver != null) {
			requireContext().getContentResolver().unregisterContentObserver(mediaObserver);
		}
	}

	/**
	 * ✅ Bind all views
	 */
	private void bindViews(View view) {
		textStorageUsed = view.findViewById(R.id.textStorageUsed);
		textVersion = view.findViewById(R.id.textVersion);
		btnClearDownloads = view.findViewById(R.id.btnClearDownloads);
		btnRate = view.findViewById(R.id.btnRate);
		btnFeedback = view.findViewById(R.id.btnFeedback);
	}

	/**
	 * ✅ Setup all button listeners
	 */
	private void setupListeners() {
		// Clear Downloads
		btnClearDownloads.setOnClickListener(v -> {
			int deleted = deleteWallpapersFromMediaStore();
			Toast.makeText(getContext(), "Deleted " + deleted + " wallpapers", Toast.LENGTH_SHORT).show();
			updateStorageUsage();      // Instant update
			refreshMediaStore();       // Refresh gallery

			// Notify DownloadsFragment
			Intent intent = new Intent("com.wallmuse.DOWNLOADS_CLEARED");
			LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent);
		});

		// Rate App
		btnRate.setOnClickListener(v -> {
			String pkg = requireContext().getPackageName();
			Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + pkg));
			if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
				startActivity(intent);
			} else {
				startActivity(new Intent(Intent.ACTION_VIEW,
						Uri.parse("https://play.google.com/store/apps/details?id=" + pkg)));
			}
		});

		// Feedback Email
		btnFeedback.setOnClickListener(v -> {
			Intent intent = new Intent(Intent.ACTION_SENDTO);
			intent.setData(Uri.parse("mailto:support@wallmuse.app"));
			intent.putExtra(Intent.EXTRA_SUBJECT, "Feedback for WallMuse");
			startActivity(Intent.createChooser(intent, "Send Email"));
		});
	}

	/**
	 * ✅ Monitor MediaStore changes to auto-update UI
	 */
	private void setupMediaObserver() {
		mediaObserver = new ContentObserver(new Handler(Looper.getMainLooper())) {
			@Override
			public void onChange(boolean selfChange) {
				super.onChange(selfChange);
				updateStorageUsage(); // Auto refresh when MediaStore changes
			}
		};
		requireContext().getContentResolver().registerContentObserver(
				MEDIA_URI, true, mediaObserver
		);
	}

	/**
	 * ✅ Update storage usage text
	 */
	private void updateStorageUsage() {
		new Thread(() -> {
			long size = calculateWallMuseMediaSize();
			requireActivity().runOnUiThread(() ->
					textStorageUsed.setText("Downloads used: " + formatFileSize(size))
			);
		}).start();
	}

	/**
	 * ✅ Calculate total storage used by WallMuse images
	 */
	private long calculateWallMuseMediaSize() {
		long size = 0;
		Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
		String[] projection = {MediaStore.Images.Media.SIZE};
		String selection = MediaStore.Images.Media.RELATIVE_PATH + " LIKE ?";
		String[] args = {"%Pictures/WallMuse%"};

		try (Cursor cursor = requireContext().getContentResolver()
				.query(collection, projection, selection, args, null)) {
			if (cursor != null) {
				int sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE);
				while (cursor.moveToNext()) {
					size += cursor.getLong(sizeIndex);
				}
			}
		}
		return size;
	}

	/**
	 * ✅ Delete all WallMuse wallpapers
	 */
	private int deleteWallpapersFromMediaStore() {
		Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
		String selection = MediaStore.Images.Media.RELATIVE_PATH + " LIKE ?";
		String[] args = {"%Pictures/WallMuse%"};
		return requireContext().getContentResolver().delete(collection, selection, args);
	}

	/**
	 * ✅ Scan the shared Pictures folder and update UI
	 */
	private void refreshMediaStore() {
		File picturesDir = new File(Environment
				.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
				"WallMuse");

		if (picturesDir.exists()) {
			File[] files = picturesDir.listFiles();
			if (files != null && files.length > 0) {
				String[] paths = new String[files.length];
				for (int i = 0; i < files.length; i++) {
					paths[i] = files[i].getAbsolutePath();
				}
				MediaScannerConnection.scanFile(requireContext(), paths, null,
						(path, uri) -> requireActivity().runOnUiThread(this::updateStorageUsage));
			} else {
				updateStorageUsage();
			}
		} else {
			updateStorageUsage();
		}
	}

	/**
	 * ✅ Format file size nicely
	 */
	private String formatFileSize(long size) {
		float kb = size / 1024f;
		float mb = kb / 1024f;
		return mb >= 1 ? String.format("%.2f MB", mb) : String.format("%.2f KB", kb);
	}
}
