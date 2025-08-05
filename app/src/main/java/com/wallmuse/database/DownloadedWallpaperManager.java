package com.wallmuse.database;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.webkit.URLUtil;
import android.widget.Toast;

import java.io.File;

public class DownloadedWallpaperManager {

	private static final String WALLMUSE_FOLDER = "WallMuse";

	public static void downloadImage(Context context, String url, String fileName) {
		if (url == null || url.trim().isEmpty()) {
			Toast.makeText(context, "Invalid download URL", Toast.LENGTH_SHORT).show();
			return;
		}

		try {
			String sanitizedFileName = fileName != null && !fileName.isEmpty()
					? fileName
					: URLUtil.guessFileName(url, null, "image/jpeg");

			File directory = new File(Environment.getExternalStoragePublicDirectory(
					Environment.DIRECTORY_DOWNLOADS), WALLMUSE_FOLDER);

			if (!directory.exists() && !directory.mkdirs()) {
				Toast.makeText(context, "Failed to create download directory", Toast.LENGTH_SHORT).show();
				return;
			}

			Uri downloadUri = Uri.parse(url);
			DownloadManager.Request request = new DownloadManager.Request(downloadUri);

			request.setTitle("Downloading Wallpaper");
			request.setDescription("Saving to Downloads/" + WALLMUSE_FOLDER);
			request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
			request.setDestinationInExternalPublicDir(
					Environment.DIRECTORY_DOWNLOADS + "/" + WALLMUSE_FOLDER,
					sanitizedFileName + ".jpg"
			);
			request.setAllowedOverMetered(true);
			request.setAllowedOverRoaming(true);

			DownloadManager manager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
			if (manager != null) {
				manager.enqueue(request);
				Toast.makeText(context, "Download started", Toast.LENGTH_SHORT).show();
			} else {
				Toast.makeText(context, "DownloadManager not available", Toast.LENGTH_SHORT).show();
			}

		} catch (Exception e) {
			Toast.makeText(context, "Download failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
			e.printStackTrace();
		}
	}
}
