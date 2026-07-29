package com.airline.gui;

import com.airline.model.*;
import com.airline.service.AirlineService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Booking workflow: choose a flight, enter passenger details, pick a seat
 * class and add-ons, then confirm to generate a reservation and a
 * printable-style boarding pass dialog.
 */
public class BookFlightPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AirlineService service;

    private final JComboBox<Flight> flightBox = new JComboBox<>();
    private final JLabel flightInfoLabel = new JLabel(" ");
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField passportField = new JTextField();
    private final JTextField ageField = new JTextField();
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other", "Prefer not to say"});
    private final JComboBox<SeatClass> seatClassBox = new JComboBox<>(SeatClass.values());
    private final JComboBox<String> mealBox = new JComboBox<>(new String[]{"None", "Vegetarian", "Vegan", "Halal", "Kosher", "Standard"});
    private final JCheckBox baggageCheck = new JCheckBox("Add checked baggage (+$40.00)");
    private final JLabel priceLabel = new JLabel("Total: $0.00");

    public BookFlightPanel(MainFrame mainFrame, AirlineService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.LIGHT_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("Book a Flight");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.NAVY);
        add(heading, BorderLayout.NORTH);

        JPanel formWrap = new JPanel();
        formWrap.setOpaque(false);
        formWrap.setLayout(new BoxLayout(formWrap, BoxLayout.Y_AXIS));
        formWrap.add(buildFlightSelectionCard());
        formWrap.add(Box.createRigidArea(new Dimension(0, 14)));
        formWrap.add(buildPassengerCard());
        formWrap.add(Box.createRigidArea(new Dimension(0, 14)));
        formWrap.add(buildFareCard());

        JScrollPane scroll = new JScrollPane(formWrap);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        flightBox.addActionListener(e -> updateFlightInfoAndPrice());
        seatClassBox.addActionListener(e -> updateFlightInfoAndPrice());
        baggageCheck.addActionListener(e -> updateFlightInfoAndPrice());
    }

    private JComponent buildFlightSelectionCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.sectionHeader("1. Select Flight"), BorderLayout.NORTH);

        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        UITheme.styleComboBox(flightBox);
        flightBox.setPreferredSize(new Dimension(200, 32));
        row.add(flightBox, BorderLayout.WEST);

        flightInfoLabel.setFont(UITheme.FONT_BODY);
        flightInfoLabel.setForeground(UITheme.TEXT_MUTED);
        row.add(flightInfoLabel, BorderLayout.CENTER);

        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildPassengerCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.sectionHeader("2. Passenger Details"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 4, 12, 10));
        grid.setOpaque(false);

        grid.add(field("Full Name", nameField));
        grid.add(field("Email", emailField));
        grid.add(field("Phone", phoneField));
        grid.add(field("Passport Number", passportField));
        grid.add(field("Age", ageField));
        grid.add(fieldComponent("Gender", genderBox));
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildFareCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.sectionHeader("3. Class & Add-ons"), BorderLayout.NORTH);

        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);
        UITheme.styleComboBox(seatClassBox);
        UITheme.styleComboBox(mealBox);
        row.add(fieldComponent("Seat Class", seatClassBox));
        row.add(fieldComponent("Meal Preference", mealBox));

        JPanel baggageWrap = new JPanel(new BorderLayout());
        baggageWrap.setOpaque(false);
        baggageCheck.setOpaque(false);
        baggageCheck.setFont(UITheme.FONT_BODY);
        baggageWrap.add(baggageCheck, BorderLayout.SOUTH);
        row.add(baggageWrap);

        card.add(row, BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        priceLabel.setForeground(UITheme.NAVY);
        bottomRow.add(priceLabel, BorderLayout.WEST);

        JButton confirmBtn = UITheme.successButton("Confirm Booking  \u2713");
        confirmBtn.addActionListener(e -> confirmBooking());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnWrap.setOpaque(false);
        btnWrap.add(confirmBtn);
        bottomRow.add(btnWrap, BorderLayout.EAST);

        card.add(bottomRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel field(String label, JTextField tf) {
        UITheme.styleTextField(tf);
        return fieldComponent(label, tf);
    }

    private JPanel fieldComponent(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.NAVY);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void updateFlightInfoAndPrice() {
        Flight f = (Flight) flightBox.getSelectedItem();
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        if (f == null) {
            flightInfoLabel.setText("No flights available.");
            priceLabel.setText("Total: $0.00");
            return;
        }
        flightInfoLabel.setText(String.format(
                "<html>%s &rarr; %s &nbsp;|&nbsp; %s &nbsp;|&nbsp; Departs %s, Arrives %s &nbsp;|&nbsp; %s &nbsp;|&nbsp; %d seats left</html>",
                f.getOrigin(), f.getDestination(), f.getFormattedDate(), f.getFormattedDeparture(),
                f.getFormattedArrival(), f.getAircraftType(), f.getAvailableSeats()));

        SeatClass sc = (SeatClass) seatClassBox.getSelectedItem();
        double total = f.priceFor(sc) + (baggageCheck.isSelected() ? 40.0 : 0.0);
        priceLabel.setText("Total: " + currency.format(total));
    }

    private void confirmBooking() {
        Flight flight = (Flight) flightBox.getSelectedItem();
        if (flight == null) {
            JOptionPane.showMessageDialog(this, "No flight selected.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!flight.hasAvailability()) {
            JOptionPane.showMessageDialog(this, "Sorry, this flight is fully booked.", "Sold Out", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String passport = passportField.getText().trim();
        String ageText = ageField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || passport.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all passenger fields.", "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a number.", "Invalid Age", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Passenger passenger = service.registerPassenger(name, email, phone, passport, age,
                (String) genderBox.getSelectedItem());
        SeatClass seatClass = (SeatClass) seatClassBox.getSelectedItem();
        String meal = (String) mealBox.getSelectedItem();
        boolean baggage = baggageCheck.isSelected();

        Reservation reservation;
        try {
            reservation = service.bookReservation(passenger, flight, seatClass, meal, baggage);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        showBoardingPass(reservation);
        resetForm();
        refresh();
        mainFrame.showCard(MainFrame.CARD_MY_RESERVATIONS);
    }

    private void showBoardingPass(Reservation r) {
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        Flight f = r.getFlight();
        String html = String.format("""
                <html><body style='font-family:Consolas; font-size:12px; width:360px;'>
                <h2 style='color:#102A43;'>\u2708 Boarding Pass</h2>
                <hr>
                <b>Reservation ID:</b> %s<br>
                <b>Passenger:</b> %s<br>
                <b>Flight:</b> %s (%s)<br>
                <b>Route:</b> %s &rarr; %s<br>
                <b>Date:</b> %s &nbsp; <b>Departs:</b> %s &nbsp; <b>Arrives:</b> %s<br>
                <b>Seat:</b> %s &nbsp; <b>Class:</b> %s<br>
                <b>Meal:</b> %s &nbsp; <b>Baggage:</b> %s<br>
                <b>Gate:</b> %s<br>
                <hr>
                <b>Total Paid:</b> %s<br>
                <b>Status:</b> %s<br>
                <br><i>Thank you for flying with SkyBook Airlines. Please arrive
                at the gate at least 45 minutes before departure.</i>
                </body></html>
                """,
                r.getReservationId(), r.getPassenger().getFullName(), f.getFlightNumber(), f.getAirlineName(),
                f.getOrigin(), f.getDestination(), f.getFormattedDate(), f.getFormattedDeparture(),
                f.getFormattedArrival(), r.getSeatNumber(), r.getSeatClass().getDisplayName(),
                r.getMealPreference(), r.isBaggageAdded() ? "Yes (1 bag)" : "No",
                f.getGate(), currency.format(r.getTotalPrice()), r.getStatus().getDisplayName());

        JLabel content = new JLabel(html);
        content.setBorder(new EmptyBorder(10, 10, 10, 10));
        JOptionPane.showMessageDialog(this, content, "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetForm() {
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        passportField.setText("");
        ageField.setText("");
        genderBox.setSelectedIndex(0);
        seatClassBox.setSelectedIndex(0);
        mealBox.setSelectedIndex(0);
        baggageCheck.setSelected(false);
    }

    /** Allows another panel to pre-select a specific flight before navigating here. */
    public void preselectFlight(String flightNumber) {
        for (int i = 0; i < flightBox.getItemCount(); i++) {
            Flight f = flightBox.getItemAt(i);
            if (f.getFlightNumber().equals(flightNumber)) {
                flightBox.setSelectedIndex(i);
                break;
            }
        }
    }

    /** Reloads the flight dropdown with the latest flight list and available seats. */
    public void refresh() {
        Flight previous = (Flight) flightBox.getSelectedItem();
        flightBox.removeAllItems();
        List<Flight> flights = service.getAllFlights();
        for (Flight f : flights) {
            flightBox.addItem(f);
        }
        if (previous != null) {
            for (int i = 0; i < flightBox.getItemCount(); i++) {
                if (flightBox.getItemAt(i).getFlightNumber().equals(previous.getFlightNumber())) {
                    flightBox.setSelectedIndex(i);
                }
            }
        }
        updateFlightInfoAndPrice();
    }
}
