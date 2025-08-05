package com.wallmuse.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.wallmuse.R;

public class SplashActivity extends AppCompatActivity {

	private static final int SPLASH_TIME = 1000; // 2.5 seconds

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_splash);

		ImageView logo = findViewById(R.id.logo);
		Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
		logo.startAnimation(fadeIn);

		new Handler().postDelayed(() -> {
			Intent intent = new Intent(SplashActivity.this, MainActivity.class);
			startActivity(intent);
			finish();
		}, SPLASH_TIME);
	}
}
