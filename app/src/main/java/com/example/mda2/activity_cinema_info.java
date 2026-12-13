package com.example.mda2;

import android.content.SharedPreferences;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.RatingBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_cinema_info extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cinema_info);

        // Add space so the phone's system bars don't cover the screen.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Check both inputs before showing the feedback on this device.
        EditText feedback = findViewById(R.id.etFeedback);
        RatingBar stars = findViewById(R.id.ratingBar);
        // Only the latest review is kept. An empty form should not overwrite it.
        SharedPreferences reviews = getSharedPreferences("feedback", MODE_PRIVATE);
        feedback.setText(reviews.getString("comment", ""));
        stars.setRating(reviews.getFloat("stars", 0));
        findViewById(R.id.btnClearFeedback).setOnClickListener(view -> {
            reviews.edit().clear().apply();
            feedback.setText("");
            feedback.setError(null);
            stars.setRating(0);
            showPopup("Feedback cleared", "The saved review has been removed.");
        });
        findViewById(R.id.btnSubmitFeedback).setOnClickListener(view -> {
            String comment = feedback.getText().toString().trim();
            if (comment.isEmpty()) {
                feedback.setError("Enter a comment first");
            } else if (stars.getRating() == 0) {
                showPopup("Choose a rating", "Select between one and five stars.");
            } else {
                reviews.edit().putString("comment", comment)
                        .putFloat("stars", stars.getRating()).apply();
                showPopup("Feedback saved", "Saved on this device only. Nothing was sent.");
            }
        });

        // Get the text from the hidden panels in the XML.
        TextView contactDetails = findViewById(R.id.panelContactLocation);
        TextView facilities = findViewById(R.id.panelFacilities);
        TextView policies = findViewById(R.id.panelPolicies);

        // Show the contact details when the user taps the first button.
        findViewById(R.id.btnContactLocation).setOnClickListener(view -> {
            showPopup("Contact Details & Location", contactDetails.getText());
        });

        // Show the facilities and accessibility information.
        findViewById(R.id.btnFacilities).setOnClickListener(view -> {
            showPopup("Facilities & Accessibility", facilities.getText());
        });

        // Show the cinema terms and policies.
        findViewById(R.id.btnPolicies).setOnClickListener(view -> {
            showPopup("Cinema Terms & Policies", policies.getText());
        });

        // Tell the user where to find information on this screen.
        findViewById(R.id.navHelp).setOnClickListener(view ->
                startActivity(new Intent(this, HelpActivity.class)));

        // The user is already on Cinema Info, so disable its navigation button.
        findViewById(R.id.navCinemaInfo).setEnabled(false);

        // Open Ticket Calculator from the bottom bar.
        findViewById(R.id.navTicketCalculator).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_ticket_calculator.class);
            // Return to the existing calculator if it is already open.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Open Film Listings from the bottom bar.
        findViewById(R.id.navFilmListings).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_film_listings.class);
            // Return to the existing listings if they are already open.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }

    private void showPopup(String title, CharSequence message) {
        // Use the same pop-up code for all four buttons.
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
