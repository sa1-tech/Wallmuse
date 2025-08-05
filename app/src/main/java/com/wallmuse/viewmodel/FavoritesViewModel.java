package com.wallmuse.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class FavoritesViewModel extends ViewModel {

	private final MutableLiveData<Boolean> refreshFavorites = new MutableLiveData<>(false);

	// Trigger refresh event
	public void triggerRefresh() {
		refreshFavorites.setValue(true);
	}

	// Observe this LiveData from Fragment
	public LiveData<Boolean> getRefreshLiveData() {
		return refreshFavorites;
	}

	// Optionally reset after refresh is handled
	public void resetRefreshFlag() {
		refreshFavorites.setValue(false);
	}
}
