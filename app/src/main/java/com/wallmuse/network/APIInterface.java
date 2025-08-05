package com.wallmuse.network;

import com.wallmuse.models.PhotoResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Query;

public interface APIInterface {

	@Headers("Authorization: VnHIXSG3ifVRryttWSWcZkpzJ3TFs6vcKMZ3Eht0fTb8FOdAbo0C1YJK")
	@GET("curated")
	Call<PhotoResponse> getCuratedPhotos(@Query("page") int page, @Query("per_page") int perPage);
}
