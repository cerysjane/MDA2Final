package com.example.mda2;

// Keeping the maths separate means I can test it without opening the app.
class TicketPrice {
    // Demo rate. Change this one value if the cinema changes its offer.
    static final int EARLY_PERCENT = 20;

    static int subtotal(int adults, int students, int seniors, int children) {
        // I use pence so I only need to deal with whole numbers.
        return adults * 1000 + students * 800 + seniors * 800 + children * 600;
    }

    static int discount(int subtotal, boolean early) {
        if (early) {
            return subtotal * EARLY_PERCENT / 100;
        }
        return 0;
    }

    static String money(int pence) {
        // Division gives the pounds and the remainder gives the pence.
        return String.format(java.util.Locale.UK, "£%d.%02d", pence / 100, pence % 100);
    }
}
