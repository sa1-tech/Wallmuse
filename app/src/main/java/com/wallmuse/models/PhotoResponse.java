package com.wallmuse.models;

import java.util.List;

public class PhotoResponse {
	private int page;
	private int per_page;
	private List<Photo> photos;

	public int getPage() {
		return page;
	}

	public int getPerPage() {
		return per_page;
	}

	public List<Photo> getPhotos() {
		return photos;
	}
}
