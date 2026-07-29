package com.airline.gui;

import com.airline.model.Reservation;
import com.airline.model.ReservationStatus;
import com.airline.service.AirlineService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Lets a user look up their bookings (by Passenger ID or email) and cancel
 * a reservation if needed. Also usable by staff as a full reservation list.
 */
public class MyReservationsPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AirlineService service;

    private final JTextField lookupField = new JTextField();
    private DefaultTableModel tableModel;
    private JTable table;
    private final JLabel summaryLabel = new JLabel(" ");

    public MyReservationsPanel(MainFrame mainFrame, AirlineService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.LIGHT_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("My Reservations");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.NAVY);
        add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(buildLookupBar(), BorderLayout.NORTH);
        center.add(buildTable(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JComponent buildLookupBar() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(10, 0));

        JLabel label = new JLabel("Passenger ID or Email:");
        label.setFont(UITheme.FONT_LABEL);
        label.setForeground(UITheme.NAVY);

        UITheme.styleTextField(lookupField);
        lookupField.setPreferredSize(new Dimension(260, 32));

        JButton lookupBtn = UITheme.primaryButton("Find My Bookings");
        lookupBtn.addActionListener(e -> lookupReservations());

        JButton showAllBtn = UITheme.ghostButton("Show All (Staff View)");
        showAllBtn.addActionListener(e -> loadAll());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(label);
        left.add(lookupField);
        left.add(lookupBtn);
        left.add(showAllBtn);

        card.add(left, BorderLayout.WEST);
        return card;
    }

    private JComponent buildTable() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(UITheme.sectionHeader("Bookings"), BorderLayout.WEST);
        summaryLabel.setFont(UITheme.FONT_BODY);
        summaryLabel.setForeground(UITheme.TEXT_MUTED);
        headerRow.add(summaryLabel, BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{
                "Reservation ID", "Passenger", "Flight #", "Route", "Date", "Seat",
                "Class", "Total Paid", "Status", "Booked On"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(UITheme.FONT_BODY);
        table.getTableHeader().setFont(UITheme.FONT_LABEL);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton cancelBtn = UITheme.dangerButton("Cancel Selected Reservation");
        cancelBtn.addActionListener(e -> cancelSelected());
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionRow.setOpaque(false);
        actionRow.add(cancelBtn);
        card.add(actionRow, BorderLayout.SOUTH);

        return card;
    }

    private void lookupReservations() {
        String query = lookupField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Passenger ID or email address.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        populateTable(service.getReservationsForPassenger(query));
    }

    private void loadAll() {
        populateTable(service.getAllReservations());
    }

    private void populateTable(List<Reservation> reservations) {
        tableModel.setRowCount(0);
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        for (Reservation r : reservations) {
            tableModel.addRow(new Object[]{
                    r.getReservationId(), r.getPassenger().getFullName(), r.getFlight().getFlightNumber(),
                    r.getFlight().getOrigin() + " \u2192 " + r.getFlight().getDestination(),
                    r.getFlight().getFormattedDate(), r.getSeatNumber(), r.getSeatClass().getDisplayName(),
                    currency.format(r.getTotalPrice()), r.getStatus().getDisplayName(), r.getFormattedBookingTime()
            });
        }
        summaryLabel.setText(reservations.size() + " reservation(s)");
    }

    private void cancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a reservation to cancel.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String reservationId = (String) tableModel.getValueAt(row, 0);
        Reservation r = service.getReservation(reservationId);
        if (r != null && r.getStatus() == ReservationStatus.CANCELLED) {
            JOptionPane.showMessageDialog(this, "This reservation is already cancelled.",
                    "Already Cancelled", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel reservation " + reservationId + "? This will release the seat back to inventory.",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = service.cancelReservation(reservationId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Reservation cancelled successfully.",
                        "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                tableModel.setValueAt(ReservationStatus.CANCELLED.getDisplayName(), row, 8);
            }
        }
    }

    /** Reloads the currently visible reservation list, if any lookup has been performed. */
    public void refresh() {
        if (!lookupField.getText().trim().isEmpty()) {
            lookupReservations();
        }
    }
}
