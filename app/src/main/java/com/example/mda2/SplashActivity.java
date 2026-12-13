package com.example.mda2;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // The user can skip the welcome screen by tapping the button.
        findViewById(R.id.btnContinue).setOnClickListener(v -> openHome());
    }

    private final Runnable nextPage = this::openHome;

    @Override
    protected void onResume() {
        super.onResume();
        findViewById(R.id.main).postDelayed(nextPage, 1800);
    }

    @Override
    protected void onPause() {
        // Cancel the timer if the user taps early or leaves the app.
        findViewById(R.id.main).removeCallbacks(nextPage);
        super.onPause();
    }

    private void openHome() {
        if (isFinishing()) return;
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
