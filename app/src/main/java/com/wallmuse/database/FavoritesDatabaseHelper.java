package com.wallmuse.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.wallmuse.models.Wallpaper;

import java.util.ArrayList;
import java.util.List;

public class FavoritesDatabaseHelper extends SQLiteOpenHelper {
	private static final String DATABASE_NAME = "favorites.db";
	private static final int DATABASE_VERSION = 5; // Incremented to force schema refresh

	private static final String TABLE_NAME = "favorites";
	private static final String COLUMN_URL = "url";
	private static final String COLUMN_THUMBNAIL = "thumbnail";

	public FavoritesDatabaseHelper(Context context) {
		super(context, DATABASE_NAME, null, DATABASE_VERSION);
	}

	@Override
	public void onCreate(SQLiteDatabase db) {
		// ✅ Consistent column names
		String createQuery = "CREATE TABLE " + TABLE_NAME + " (" +
				COLUMN_URL + " TEXT PRIMARY KEY, " +
				COLUMN_THUMBNAIL + " TEXT)";
		db.execSQL(createQuery);
	}

	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
		// Force schema reset if mismatched
		db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
		onCreate(db);
	}

	/**
	 * ✅ Add wallpaper to favorites safely
	 */
	public boolean addToFavorites(Wallpaper wallpaper) {
		if (wallpaper == null || wallpaper.getUrl() == null) return false;

		ContentValues values = new ContentValues();
		values.put(COLUMN_URL, wallpaper.getUrl());
		values.put(COLUMN_THUMBNAIL, wallpaper.getThumbnailUrl());

		try (SQLiteDatabase db = this.getWritableDatabase()) {
			long result = db.insertWithOnConflict(
					TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_IGNORE
			);
			return result != -1;
		}
	}

	/**
	 * ✅ Get all favorites (newest first)
	 */
	public List<Wallpaper> getAllFavorites() {
		List<Wallpaper> favorites = new ArrayList<>();
		String query = "SELECT " + COLUMN_URL + ", " + COLUMN_THUMBNAIL +
				" FROM " + TABLE_NAME + " ORDER BY ROWID DESC";

		try (SQLiteDatabase db = this.getReadableDatabase();
		     Cursor cursor = db.rawQuery(query, null)) {

			int urlIndex = cursor.getColumnIndexOrThrow(COLUMN_URL);
			int thumbIndex = cursor.getColumnIndexOrThrow(COLUMN_THUMBNAIL);

			while (cursor.moveToNext()) {
				Wallpaper wallpaper = new Wallpaper();
				wallpaper.setUrl(cursor.getString(urlIndex));
				wallpaper.setThumbnailUrl(cursor.getString(thumbIndex));
				favorites.add(wallpaper);
			}
		}
		return favorites;
	}

	/**
	 * ✅ Check if wallpaper exists
	 */
	public boolean isFavorite(String url) {
		if (url == null) return false;
		String query = "SELECT 1 FROM " + TABLE_NAME + " WHERE " + COLUMN_URL + " = ? LIMIT 1";

		try (SQLiteDatabase db = this.getReadableDatabase();
		     Cursor cursor = db.rawQuery(query, new String[]{url})) {
			return cursor.moveToFirst();
		}
	}

	/**
	 * ✅ Remove wallpaper
	 */
	public void removeFromFavorites(String url) {
		if (url == null) return;
		try (SQLiteDatabase db = this.getWritableDatabase()) {
			db.delete(TABLE_NAME, COLUMN_URL + " = ?", new String[]{url});
		}
	}

	/**
	 * ✅ Clear all favorites
	 */
	public void clearFavorites() {
		try (SQLiteDatabase db = this.getWritableDatabase()) {
			db.delete(TABLE_NAME, null, null);
		}
	}
}
