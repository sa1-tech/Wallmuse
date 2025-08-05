package com.wallmuse.activities;

import android.app.WallpaperManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.wallmuse.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class WallpaperDetailActivity extends AppCompatActivity {

	private final CustomTarget<Bitmap> downloadTarget = new CustomTarget<Bitmap>() {
		@Override
		public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
			saveImageToGallery(resource);
		}

		@Override
		public void onLoadCleared(@Nullable Drawable placeholder) {
		}
	};
	private final CustomTarget<Bitmap> wallpaperTarget = new CustomTarget<Bitmap>() {
		@Override
		public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
			setWallpaperBitmap(resource);
		}

		@Override
		public void onLoadCleared(@Nullable Drawable placeholder) {
		}
	};
	private ImageView wallpaperView;
	private Button btnApply, btnDownload;
	private String wallpaperUrl;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_wallpaper_detail);

		wallpaperView = findViewById(R.id.wallpaperView);
		btnApply = findViewById(R.id.btnApply);
		btnDownload = findViewById(R.id.btnDownload);

		wallpaperUrl = getIntent().getStringExtra("WALLPAPER_URL");

		if (wallpaperUrl != null && !wallpaperUrl.isEmpty()) {
			Glide.with(this).load(wallpaperUrl).into(wallpaperView);
		} else {
			Toast.makeText(this, "Wallpaper URL not found", Toast.LENGTH_SHORT).show();
			finish();
		}

		btnApply.setOnClickListener(v -> Glide.with(this).asBitmap().load(wallpaperUrl).into(wallpaperTarget));

		btnDownload.setOnClickListener(v -> Glide.with(this).asBitmap().load(wallpaperUrl).into(downloadTarget));
	}

	private void setWallpaperBitmap(Bitmap bitmap) {
		try {
			WallpaperManager manager = WallpaperManager.getInstance(this);
			manager.setBitmap(bitmap);
			Toast.makeText(this, "Wallpaper set successfully!", Toast.LENGTH_SHORT).show();
		} catch (IOException e) {
			e.printStackTrace();
			Toast.makeText(this, "Failed to set wallpaper.", Toast.LENGTH_SHORT).show();
		}
	}

	private void saveImageToGallery(Bitmap bitmap) {
		String filename = "wallmuse_" + System.currentTimeMillis() + ".jpg";
		OutputStream fos = null;

		try {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
				ContentResolver resolver = getContentResolver();
				ContentValues values = new ContentValues();
				values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
				values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
				values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/WallMuse");

				Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
				if (imageUri == null) throw new IOException("Failed to create MediaStore record");

				fos = resolver.openOutputStream(imageUri);
			} else {
				File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "WallMuse");
				if (!dir.exists()) dir.mkdirs();

				File file = new File(dir, filename);
				fos = new FileOutputStream(file);
				MediaScannerConnection.scanFile(this, new String[]{file.getAbsolutePath()}, null, null);
			}

			if (fos != null) {
				bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
				fos.flush();
				fos.close();
				Toast.makeText(this, "Saved to Pictures/WallMuse", Toast.LENGTH_SHORT).show();
			} else {
				throw new IOException("OutputStream is null");
			}
		} catch (IOException e) {
			e.printStackTrace();
			Toast.makeText(this, "Download failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
		}
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
	}
}
