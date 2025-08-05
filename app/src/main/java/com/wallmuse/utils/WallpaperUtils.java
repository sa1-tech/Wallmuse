package com.wallmuse.utils;

import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class WallpaperUtils {

	public static void setWallpaperFromURL(Context context, String imageUrl, boolean isLockScreen) {
		new Thread(() -> {
			HttpURLConnection connection = null;
			try {
				URL url = new URL(imageUrl);
				connection = (HttpURLConnection) url.openConnection();
				connection.setConnectTimeout(8000);
				connection.setReadTimeout(10000);
				connection.setInstanceFollowRedirects(true);
				connection.connect();

				int responseCode = connection.getResponseCode();
				if (responseCode != HttpURLConnection.HTTP_OK) {
					showToast(context, "Failed to load image. Code: " + responseCode);
					return;
				}

				try (InputStream inputStream = connection.getInputStream()) {
					Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

					if (bitmap == null) {
						showToast(context, "Failed to decode image.");
						return;
					}

					WallpaperManager manager = WallpaperManager.getInstance(context);

					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isLockScreen) {
						manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK);
					} else {
						manager.setBitmap(bitmap);
					}

					showToast(context, "Wallpaper applied successfully.");
				}

			} catch (Exception e) {
				e.printStackTrace();
				showToast(context, "Error applying wallpaper.");
			} finally {
				if (connection != null) {
					connection.disconnect();
				}
			}
		}).start();
	}

	private static void showToast(Context context, String message) {
		new Handler(Looper.getMainLooper()).post(() ->
				Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_SHORT).show()
		);
	}
}
