package com.wallmuse.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.wallmuse.R;

import java.util.List;

public class LocalWallpaperAdapter extends RecyclerView.Adapter<LocalWallpaperAdapter.ViewHolder> {

	private final Context context;
	private final List<Uri> wallpaperList;
	private final OnDeleteClickListener deleteClickListener;
	// ✅ New constructor with callback
	public LocalWallpaperAdapter(Context context, List<Uri> wallpaperList, OnDeleteClickListener deleteClickListener) {
		this.context = context;
		this.wallpaperList = wallpaperList;
		this.deleteClickListener = deleteClickListener;
	}

	@NonNull
	@Override
	public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		View view = LayoutInflater.from(context).inflate(R.layout.item_local_wallpaper, parent, false);
		return new ViewHolder(view);
	}

	@Override
	public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
		Uri uri = wallpaperList.get(position);

		// ✅ Load local image with Glide
		Glide.with(context)
				.load(uri)
				.placeholder(R.drawable.down)
				.error(R.drawable.sear)
				.into(holder.imageView);

		// ✅ Handle delete button
		holder.btnDelete.setOnClickListener(v -> {
			if (deleteClickListener != null) {
				deleteClickListener.onDeleteClick(uri);
			}
		});
	}

	@Override
	public int getItemCount() {
		return wallpaperList.size();
	}

	public interface OnDeleteClickListener {
		void onDeleteClick(Uri uri);
	}

	public static class ViewHolder extends RecyclerView.ViewHolder {
		ImageView imageView;
		ImageButton btnDelete;

		public ViewHolder(@NonNull View itemView) {
			super(itemView);
			imageView = itemView.findViewById(R.id.imgLocalWallpaper);
			btnDelete = itemView.findViewById(R.id.btnDelete); // ✅ Add delete button in your layout
		}
	}
}
