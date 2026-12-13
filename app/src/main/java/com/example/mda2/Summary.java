package com.example.mda2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Summary extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_summary);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        TextView film = findViewById(R.id.tvFilm);
        TextView time = findViewById(R.id.tvTime);
        TextView tickets = findViewById(R.id.tvTickets);
        TextView breakdown = findViewById(R.id.tvBreakdown);
        TextView total = findViewById(R.id.tvTotal);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnHome = findViewById(R.id.btnHome);

        // The names and data types need to match the extras in reviewEstimate().
        Intent intent = getIntent();
        film.setText(intent.getStringExtra("filmTitle"));
        time.setText(intent.getStringExtra("time"));
        int adults = intent.getIntExtra("adults", 0);
        int students = intent.getIntExtra("students", 0);
        int seniors = intent.getIntExtra("seniors", 0);
        int children = intent.getIntExtra("children", 0);
        int subtotal = intent.getIntExtra("subtotal", 0);
        int saving = intent.getIntExtra("saving", 0);

        tickets.setText("Adults: " + adults + "\nStudents: " + students
                + "\nSeniors: " + seniors + "\nChildren: " + children);
        breakdown.setText("Subtotal: " + TicketPrice.money(subtotal)
                + "\nEarly Bird saving: " + TicketPrice.money(saving));
        total.setText("Total: " + TicketPrice.money(subtotal - saving));

        // Closing only this page takes me back to the quantities I already chose.
        btnBack.setOnClickListener(v -> finish());
        // This is an estimate only. Returning home does not reserve any tickets.
        btnHome.setOnClickListener(v -> {
            Intent home = new Intent(this, MainActivity.class);
            home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(home);
        });
    }
}
