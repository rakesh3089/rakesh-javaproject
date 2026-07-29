package com.airline.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Static informational panel describing the application and its features.
 */
public class AboutPanel extends JPanel {

    public AboutPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.LIGHT_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("About SkyBook");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.NAVY);
        add(heading, BorderLayout.NORTH);

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());

        String html = """
                <html><body style='font-family:Segoe UI; font-size:13px; color:#222; width:820px;'>
                <p><b>SkyBook Airline Reservation System</b> is a desktop demo application built with
                Java Swing to illustrate a complete, self-contained airline booking workflow, intended
                to be opened and run directly from Visual Studio Code.</p>

                <h3 style='color:#102A43;'>Core Features</h3>
                <ul>
                  <li><b>Dashboard:</b> Live counts of flights, active/cancelled reservations, and total revenue.</li>
                  <li><b>Search Flights:</b> Filter the schedule by origin, destination and date, with duration and
                      fare shown per flight.</li>
                  <li><b>Book a Flight:</b> A guided form for passenger details, seat class (Economy, Premium
                      Economy, Business, First), meal preference and baggage add-ons, ending in an
                      on-screen boarding pass.</li>
                  <li><b>My Reservations:</b> Look bookings up by passenger ID or email, or browse the full
                      list, and cancel a reservation (which releases the seat back to inventory).</li>
                  <li><b>Admin Panel:</b> Add new flights to the schedule, remove existing ones, and review
                      every registered passenger.</li>
                </ul>

                <h3 style='color:#102A43;'>Architecture</h3>
                <p>The project follows a simple layered design:</p>
                <ul>
                  <li><b>model</b> &mdash; Flight, Passenger, Reservation, SeatClass, ReservationStatus</li>
                  <li><b>service</b> &mdash; AirlineService, an in-memory data store and business-logic singleton</li>
                  <li><b>gui</b> &mdash; MainFrame plus one panel per feature, all built with plain Swing components</li>
                </ul>
                <p>Because everything lives in memory, all data resets each time the program restarts. This
                keeps the project dependency-free and easy to compile with nothing more than a JDK.</p>
                </body></html>
                """;

        JLabel content = new JLabel(html);
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }
}
