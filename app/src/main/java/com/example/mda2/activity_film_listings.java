package com.example.mda2;

import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.EditorInfo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_film_listings extends AppCompatActivity {

    // Each film keeps its own poster so filtering never mixes up the images.
    private final Film[] films = {
        new Film("The Hunger Games", "Action", "12A", "142 min",
                "Katniss volunteers in place of her sister and enters an arena with Peeta.",
                R.drawable.image3, "Now showing"),
        new Film("Catching Fire", "Adventure", "12A", "146 min",
                "A special edition of the Games forces past winners back into the arena.",
                R.drawable.image4, "Now showing"),
        new Film("Mockingjay – Part 1", "Drama", "12A", "123 min",
                "In District 13, Katniss must decide if she will speak for the rebellion.",
                R.drawable.image5, "Now showing"),
        new Film("The Ballad of Songbirds and Snakes", "Drama", "12A", "157 min",
                "A young Snow mentors Lucy Gray, a singer from District 12.",
                R.drawable.image2, "Next week"),
        new Film("Sunrise on the Reaping", "Action", "12A", "158 min",
                "Haymitch faces the second Quarter Quell, with twice as many tributes.",
                R.drawable.image1, "Next week")
    };

    // Variables used for the movie matcher.
    private LinearLayout filmCards;
    private EditText searchBox;
    private Spinner categoryBox;
    private boolean favouritesOnly;
    private String lastSearch = "";
    private String lastCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_film_listings);

        // Keep the layout clear of the phone's system bars.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    view.setPadding(bars.left, bars.top,
                            bars.right, bars.bottom);

                    return insets;
                });

        // Find the views used for the film listings.
        filmCards = findViewById(R.id.filmCards);
        searchBox = findViewById(R.id.etSearch);
        categoryBox = findViewById(R.id.spinnerCategory);

        // Save the applied filter separately from text the user is still typing.
        if (savedInstanceState != null) {
            favouritesOnly = savedInstanceState.getBoolean("savedOnly");
            lastSearch = savedInstanceState.getString("search", "");
            lastCategory = savedInstanceState.getString("category", "All");
        }

        findViewById(R.id.btnMovieMatcher).setOnClickListener(view -> {
            favouritesOnly = false;
            lastSearch = searchBox.getText().toString().trim();
            lastCategory = categoryBox.getSelectedItem().toString();
            getSystemService(InputMethodManager.class)
                    .hideSoftInputFromWindow(searchBox.getWindowToken(), 0);
            displayFilms();
        });

        // The keyboard search key does the same thing as the search button.
        searchBox.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            return findViewById(R.id.btnMovieMatcher).performClick();
        });
        findViewById(R.id.btnClearSearch).setOnClickListener(view -> resetFilters(false));
        findViewById(R.id.btnFavourites).setOnClickListener(view -> resetFilters(true));

        // Open the cinema information page.
        findViewById(R.id.navCinemaInfo)
                .setOnClickListener(view ->
                        openPage(activity_cinema_info.class));

        // Open the ticket calculator page.
        findViewById(R.id.navTicketCalculator)
                .setOnClickListener(view ->
                        openPage(activity_ticket_calculator.class));

        // Disable the current page's navigation button.
        findViewById(R.id.navFilmListings).setEnabled(false);

        // Display the help information.
        findViewById(R.id.navHelp)
                .setOnClickListener(view -> showHelp());
    }

    private void resetFilters(boolean savedOnly) {
        searchBox.setText("");
        categoryBox.setSelection(0);
        lastSearch = "";
        lastCategory = "All";
        favouritesOnly = savedOnly;
        displayFilms();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // A favourite may have changed on the details page.
        displayFilms();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("savedOnly", favouritesOnly);
        state.putString("search", lastSearch);
        state.putString("category", lastCategory);
    }

    // Create a card using the film card XML layout.
    private void addFilmCard(LinearLayout container, Film film) {

        View card = getLayoutInflater().inflate(
                R.layout.item_film_card, container, false);

        // Find the views inside the film card.
        ImageView poster = card.findViewById(R.id.ivPoster);

        TextView title = card.findViewById(R.id.tvFilmTitle);

        TextView genre = card.findViewById(R.id.tvFilmGenre);

        TextView age = card.findViewById(R.id.tvFilmAge);

        TextView runtime = card.findViewById(R.id.tvFilmRuntime);

        // Display the information for the current film.
        poster.setImageResource(film.posterId);
        poster.setContentDescription(film.title + " poster");

        TextView programme = card.findViewById(R.id.tvProgramme);
        programme.setText(film.programme + (isSaved(film) ? "  ★ Saved" : ""));
        title.setText(film.title);
        genre.setText(film.genre);
        age.setText(film.age);
        runtime.setText(film.runtime);

        // Open the correct film when its card is selected.
        card.setOnClickListener(view -> openFilm(film));

        // Add the completed card to the layout.
        container.addView(card);
    }

    private boolean isSaved(Film film) {
        return getSharedPreferences("favourites", MODE_PRIVATE).getBoolean(film.title, false);
    }

    private void displayFilms() {
        // Remove old cards first so running the same search never adds duplicates.
        filmCards.removeAllViews();
        for (Film film : films) {
            boolean matches = MovieMatcher.matches(film.title, film.genre, lastSearch, lastCategory);
            if (matches && (!favouritesOnly || isSaved(film))) {
                addFilmCard(filmCards, film);
            }
        }
        if (filmCards.getChildCount() == 0) {
            TextView message = new TextView(this);
            message.setText(favouritesOnly ? "No favourites yet. Save a film from its details page."
                    : "No films match. Try another title or genre.");
            message.setTextColor(getColor(android.R.color.white));
            message.setTextSize(17);
            filmCards.addView(message);
        }
    }

    // Send the selected film's information to the details page.
    private void openFilm(Film film) {

        Intent intent = new Intent(
                this, activity_film_details.class);

        intent.putExtra("programme", film.programme);
        intent.putExtra("filmTitle", film.title);
        intent.putExtra("filmGenre", film.genre);
        intent.putExtra("filmAge", film.age);
        intent.putExtra("filmRuntime", film.runtime);
        intent.putExtra("filmDescription", film.description);
        intent.putExtra("filmPoster", film.posterId);

        startActivity(intent);
    }

    // Open another page using the bottom navigation.
    private void openPage(Class<?> page) {

        Intent intent = new Intent(this, page);

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);
    }

    // Show instructions for using the film listings.
    private void showHelp() {
        startActivity(new Intent(this, HelpActivity.class));
    }

    // A class used to store the information for each film.
    private static class Film {

        final String title;
        final String genre;
        final String age;
        final String runtime;
        final String description;
        final int posterId;
        final String programme;

        // Constructor used when adding a new film.
        Film(String title, String genre, String age,
             String runtime, String description, int posterId, String programme) {

            this.title = title;
            this.genre = genre;
            this.age = age;
            this.runtime = runtime;
            this.description = description;
            this.posterId = posterId;
            this.programme = programme;
        }
    }
}
