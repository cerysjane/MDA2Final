package com.example.mda2;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class TicketPriceTest {
    @Test
    public void earlyBirdEstimate() {
        int subtotal = TicketPrice.subtotal(2, 1, 0, 1);
        assertEquals(3400, subtotal);
        assertEquals(0, TicketPrice.discount(subtotal, false));
        assertEquals("£27.20", TicketPrice.money(subtotal - TicketPrice.discount(subtotal, true)));
    }

    @Test
    public void ticketTypesAndEmptyBasket() {
        assertEquals(3200, TicketPrice.subtotal(1, 1, 1, 1));
        assertEquals(0, TicketPrice.subtotal(0, 0, 0, 0));
        assertEquals("£0.05", TicketPrice.money(5));
    }
}
