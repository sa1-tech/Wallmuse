package com.wallmuse.adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.wallmuse.R;
import com.wallmuse.activities.WallpaperDetailActivity;
import com.wallmuse.database.FavoritesDatabaseHelper;
import com.wallmuse.models.Wallpaper;
import com.wallmuse.models.WallpaperItem;

import java.util.List;

public class WallpaperAdapter extends RecyclerView.Adapter<WallpaperAdapter.WallpaperViewHolder> {

	private final Context context;
	private final List<WallpaperItem> wallpaperList;
	private final OnFavoriteClickListener favoriteClickListener;
	private final FavoritesDatabaseHelper dbHelper;

	public WallpaperAdapter(Context context, List<WallpaperItem> wallpaperList, OnFavoriteClickListener listener) {
		this.context = context;
		this.wallpaperList = wallpaperList;
		this.favoriteClickListener = listener;
		this.dbHelper = new FavoritesDatabaseHelper(context.getApplicationContext());
	}

	@NonNull
	@Override
	public WallpaperViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		View view = LayoutInflater.from(context).inflate(R.layout.item_wallpaper, parent, false);
		return new WallpaperViewHolder(view);
	}

	@Override
	public void onBindViewHolder(@NonNull WallpaperViewHolder holder, int position) {
		WallpaperItem item = wallpaperList.get(position);
		String originalUrl = item.getOriginalUrl();
		String thumbnailUrl = item.getThumbnailUrl();

		Log.d("WallpaperAdapter", "Original URL: " + originalUrl);
		Log.d("WallpaperAdapter", "Thumbnail URL: " + thumbnailUrl);

		// ✅ Choose thumbnail if available, else original URL
		String imageUrl = (thumbnailUrl != null && thumbnailUrl.startsWith("http"))
				? thumbnailUrl
				: originalUrl;

		// ✅ Load image
		if (imageUrl != null && imageUrl.startsWith("http")) {
			Glide.with(context)
					.load(imageUrl)
					.diskCacheStrategy(DiskCacheStrategy.ALL)
					.placeholder(R.drawable.down)
					.error(R.drawable.sear)
					.into(holder.imgWallpaper);
		} else {
			holder.imgWallpaper.setImageResource(R.drawable.sear);
			Log.w("WallpaperAdapter", "Invalid image URL, showing fallback.");
		}

		// 🔹 Set initial favorite icon based on DB
		boolean isFavorite = dbHelper.isFavorite(originalUrl);
		holder.iconFavorite.setImageResource(isFavorite ? R.drawable.sv2 : R.drawable.sv21);

		// 🔍 Open wallpaper in detail activity
		holder.imgWallpaper.setOnClickListener(v -> {
			Intent intent = new Intent(context, WallpaperDetailActivity.class);
			intent.putExtra("WALLPAPER_URL", originalUrl);
			context.startActivity(intent);
		});

		// ❤️ Toggle favorite on click
		holder.iconFavorite.setOnClickListener(v -> {
			boolean currentlyFavorite = dbHelper.isFavorite(originalUrl);
			if (currentlyFavorite) {
				// 🔻 Remove from favorites
				dbHelper.removeFromFavorites(originalUrl);
				holder.iconFavorite.setImageResource(R.drawable.sv21);
				Toast.makeText(context, "Removed from Favorites", Toast.LENGTH_SHORT).show();
			} else {
				// 🔺 Add to favorites
				Wallpaper w = new Wallpaper();
				w.setUrl(originalUrl);
				w.setThumbnailUrl(thumbnailUrl);
				dbHelper.addToFavorites(w);
				holder.iconFavorite.setImageResource(R.drawable.sv2);
				Toast.makeText(context, "Added to Favorites", Toast.LENGTH_SHORT).show();
			}

			// Notify listener (e.g., for FavoritesFragment refresh)
			if (favoriteClickListener != null) {
				favoriteClickListener.onFavoriteClicked(item);
			}
		});
	}

	@Override
	public int getItemCount() {
		return wallpaperList != null ? wallpaperList.size() : 0;
	}

	public void refreshFavorites() {
		notifyDataSetChanged();
	}

	public interface OnFavoriteClickListener {
		void onFavoriteClicked(WallpaperItem item);
	}

	public static class WallpaperViewHolder extends RecyclerView.ViewHolder {
		ImageView imgWallpaper;
		ImageButton iconFavorite;

		public WallpaperViewHolder(@NonNull View itemView) {
			super(itemView);
			imgWallpaper = itemView.findViewById(R.id.imgWallpaper);
			iconFavorite = itemView.findViewById(R.id.iconFavorite);
		}
	}
}
