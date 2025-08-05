package com.wallmuse.models;

import com.google.gson.annotations.SerializedName;

public class Photo implements WallpaperItem {
	@SerializedName("id")
	private int id;

	@SerializedName("url")
	private String url;

	@SerializedName("src")
	private Src src;

	public int getId() {
		return id;
	}

	@Override
	public String getUrl() {
		return url;
	}

	public Src getSrc() {
		return src;
	}

	@Override
	public String getThumbnailUrl() {
		return src != null ? src.getPortrait() : ""; // or getMedium()
	}

	@Override
	public String getOriginalUrl() {
		return src != null ? src.getOriginal() : "";
	}
}
