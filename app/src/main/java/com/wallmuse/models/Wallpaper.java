package com.wallmuse.models;

import androidx.annotation.NonNull;

import java.util.Arrays;

public class Wallpaper implements WallpaperItem {
	private final String id;           // Unique ID
	private final String category;     // Wallpaper category
	private final String uploader;     // Uploader name
	private final long uploadTime;     // Timestamp
	private final String[] tags;       // Optional tags

	private String url;                // Original/full image URL
	private String thumbnailUrl;       // ✅ NEW: separate thumbnail URL

	// 🔹 Default constructor
	public Wallpaper() {
		this.id = "";
		this.url = "";
		this.thumbnailUrl = "";
		this.category = "";
		this.uploader = "";
		this.uploadTime = System.currentTimeMillis();
		this.tags = new String[0];
	}

	// 🔹 Constructor with thumbnail support
	public Wallpaper(String id, String url, String thumbnailUrl,
	                 String category, String uploader,
	                 long uploadTime, String[] tags) {
		this.id = id != null ? id : "";
		this.url = url != null ? url : "";
		this.thumbnailUrl = (thumbnailUrl != null && !thumbnailUrl.isEmpty()) ? thumbnailUrl : this.url;
		this.category = category != null ? category : "";
		this.uploader = uploader != null ? uploader : "";
		this.uploadTime = uploadTime > 0 ? uploadTime : System.currentTimeMillis();
		this.tags = tags != null ? tags : new String[0];
	}

	// 🔹 Getters and Setters
	public String getId() {
		return id;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(@NonNull String url) {
		this.url = url;
	}

	public String getThumbnailUrl() {
		return (thumbnailUrl != null && !thumbnailUrl.isEmpty()) ? thumbnailUrl : url;
	}

	public void setThumbnailUrl(String thumbnailUrl) {
		this.thumbnailUrl = (thumbnailUrl != null && !thumbnailUrl.isEmpty()) ? thumbnailUrl : this.url;
	}

	public String getCategory() {
		return category;
	}

	public String getUploader() {
		return uploader;
	}

	public long getUploadTime() {
		return uploadTime;
	}

	public String[] getTags() {
		return tags;
	}

	@Override
	public String getOriginalUrl() {
		return url;
	}

	// 🔹 Equality check based on URL (unique wallpaper)
	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Wallpaper)) return false;
		Wallpaper that = (Wallpaper) o;
		return url != null && url.equals(that.getUrl());
	}

	@Override
	public int hashCode() {
		return url != null ? url.hashCode() : 0;
	}

	@NonNull
	@Override
	public String toString() {
		return "Wallpaper{" +
				"id='" + id + '\'' +
				", url='" + url + '\'' +
				", thumbnailUrl='" + thumbnailUrl + '\'' +
				", category='" + category + '\'' +
				", uploader='" + uploader + '\'' +
				", uploadTime=" + uploadTime +
				", tags=" + Arrays.toString(tags) +
				'}';
	}
}
