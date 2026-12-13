package com.example.mda2;

import android.widget.TextView;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.carousel.CarouselLayoutManager;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Variables used for the movie carousel.
    private RecyclerView carouselRecyclerView;
    private CarouselAdapter adapter;

    private int currentIndex = 0;

    // Change the carousel image every 3 seconds.
    private static final int AUTO_SCROLL_INTERVAL = 3000;

    private final Handler autoScrollHandler =
            new Handler(Looper.getMainLooper());

    // Moves the carousel to the next movie image.
    private final Runnable autoScrollRunnable = new Runnable() {
        @Override
        public void run() {

            if (adapter == null || adapter.getItemCount() == 0) {
                return;
            }

            // Go back to the first image after the last image.
            currentIndex = (currentIndex + 1)
                    % adapter.getItemCount();

            carouselRecyclerView.smoothScrollToPosition(currentIndex);

            autoScrollHandler.postDelayed(this, AUTO_SCROLL_INTERVAL);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        TextView offer = findViewById(R.id.tvOffer);
        offer.setText(getString(R.string.offer, TicketPrice.EARLY_PERCENT));

        // Make sure the phone's system bars don't cover the layout.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    view.setPadding(bars.left, bars.top,
                            bars.right, bars.bottom);

                    return insets;
                });

        // Find the carousel in the XML layout.
        carouselRecyclerView = findViewById(R.id.RecyclerView);

        CarouselLayoutManager layoutManager =
                new CarouselLayoutManager();

        carouselRecyclerView.setLayoutManager(layoutManager);

        // Store the five movie images in a list.
        List<Integer> images = Arrays.asList(
                R.drawable.image1,
                R.drawable.image2,
                R.drawable.image3,
                R.drawable.image4,
                R.drawable.image5
        );

        // Connect the images to the carousel.
        adapter = new CarouselAdapter(images);
        carouselRecyclerView.setAdapter(adapter);

        // Pause automatic scrolling when the user swipes.
        carouselRecyclerView.addOnScrollListener(
                new RecyclerView.OnScrollListener() {

                    @Override
                    public void onScrollStateChanged(
                            RecyclerView recyclerView, int newState) {

                        super.onScrollStateChanged(recyclerView, newState);

                        if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                            stopAutoScroll();
                        }

                        if (newState == RecyclerView.SCROLL_STATE_IDLE) {

                            // Find the image closest to the middle.
                            int closestDistance = Integer.MAX_VALUE;

                            int centre = recyclerView.getWidth() / 2;

                            for (int i = 0;
                                 i < recyclerView.getChildCount(); i++) {

                                android.view.View child =
                                        recyclerView.getChildAt(i);

                                int childCentre =
                                        (child.getLeft() + child.getRight()) / 2;

                                int distance =
                                        Math.abs(centre - childCentre);

                                int position =
                                        recyclerView.getChildAdapterPosition(child);

                                if (distance < closestDistance
                                        && position != RecyclerView.NO_POSITION) {

                                    closestDistance = distance;
                                    currentIndex = position;
                                }
                            }

                            if (hasWindowFocus()) {
                                startAutoScroll();
                            }
                        }
                    }
                });

        // Main navigation buttons.
        findViewById(R.id.btnFL).setOnClickListener(view ->
                openPage(activity_film_listings.class));

        findViewById(R.id.btnTPC).setOnClickListener(view ->
                openPage(activity_ticket_calculator.class));

        findViewById(R.id.btnCI).setOnClickListener(view ->
                openPage(activity_cinema_info.class));

        // Bottom navigation buttons.
        findViewById(R.id.navInfoHome).setOnClickListener(view ->
                openPage(activity_cinema_info.class));

        findViewById(R.id.navCalculatorHome).setOnClickListener(view ->
                openPage(activity_ticket_calculator.class));

        findViewById(R.id.navListingsHome).setOnClickListener(view ->
                openPage(activity_film_listings.class));

        // Open the same Help screen from every navigation bar.
        findViewById(R.id.btnNavHelp).setOnClickListener(view ->
                showHelp());
    }

    // This method opens the page selected by the user.
    private void openPage(Class<?> page) {

        Intent intent = new Intent(this, page);

        // Avoid opening unnecessary copies of the same page.
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);
    }

    // Display information about how to use the app.
    private void showHelp() {
        startActivity(new Intent(this, HelpActivity.class));
    }

    // Start moving through the carousel images.
    private void startAutoScroll() {

        stopAutoScroll();

        if (adapter != null && adapter.getItemCount() > 1) {

            autoScrollHandler.postDelayed(
                    autoScrollRunnable, AUTO_SCROLL_INTERVAL);
        }
    }

    // Stop the carousel timer.
    private void stopAutoScroll() {

        autoScrollHandler.removeCallbacks(autoScrollRunnable);
    }

    // Restart the carousel when the user returns to the home page.
    @Override
    protected void onResume() {

        super.onResume();
        startAutoScroll();
    }

    // Stop scrolling when the user leaves the page.
    @Override
    protected void onPause() {

        super.onPause();
        stopAutoScroll();
    }

    // Remove the timer when the activity closes.
    @Override
    protected void onDestroy() {

        super.onDestroy();
        stopAutoScroll();
    }
}
