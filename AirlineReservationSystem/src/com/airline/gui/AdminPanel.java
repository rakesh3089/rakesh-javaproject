package com.airline.gui;

import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.service.AirlineService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

/**
 * Administrative console for airline staff: add new flights to the
 * schedule, remove existing ones, and review the registered passenger list.
 */
public class AdminPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AirlineService service;

    private final JTextField airlineField = new JTextField();
    private final JTextField originField = new JTextField();
    private final JTextField destinationField = new JTextField();
    private final JTextField dateField = new JTextField();
    private final JTextField departField = new JTextField();
    private final JTextField arriveField = new JTextField();
    private final JTextField seatsField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField aircraftField = new JTextField();
    private final JTextField gateField = new JTextField();

    public AdminPanel(MainFrame mainFrame, AirlineService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.LIGHT_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("Admin Panel");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.NAVY);
        add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_LABEL);
        tabs.addTab("Manage Flights", buildFlightsTab());
        tabs.addTab("Passengers", buildPassengersTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JTable flightsTableRef;
    private JTable passengersTableRef;

    private JComponent buildFlightsTab() {
        JPanel wrap = new JPanel(new BorderLayout(0, 14));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(14, 0, 0, 0));

        wrap.add(buildAddFlightCard(), BorderLayout.NORTH);

        JPanel listCard = UITheme.card();
        listCard.setLayout(new BorderLayout(0, 10));
        listCard.add(UITheme.sectionHeader("Current Flight Schedule"), BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new Object[]{
                "Flight #", "Airline", "From", "To", "Date", "Depart", "Seats", "Available", "Base Price", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(UITheme.FONT_BODY);
        table.getTableHeader().setFont(UITheme.FONT_LABEL);
        listCard.add(new JScrollPane(table), BorderLayout.CENTER);
        this.flightsTableRef = table;

        JButton removeBtn = UITheme.dangerButton("Remove Selected Flight");
        removeBtn.addActionListener(e -> removeSelectedFlight(table, model));
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionRow.setOpaque(false);
        actionRow.add(removeBtn);
        listCard.add(actionRow, BorderLayout.SOUTH);

        wrap.add(listCard, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent buildAddFlightCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.sectionHeader("Add New Flight"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 5, 10, 10));
        grid.setOpaque(false);

        grid.add(field("Airline", airlineField));
        grid.add(field("Origin", originField));
        grid.add(field("Destination", destinationField));
        grid.add(field("Date (yyyy-MM-dd)", dateField));
        grid.add(field("Departure (HH:mm)", departField));
        grid.add(field("Arrival (HH:mm)", arriveField));
        grid.add(field("Total Seats", seatsField));
        grid.add(field("Base Price (Economy)", priceField));
        grid.add(field("Aircraft Type", aircraftField));
        grid.add(field("Gate", gateField));

        card.add(grid, BorderLayout.CENTER);

        JButton addBtn = UITheme.successButton("Add Flight to Schedule");
        addBtn.addActionListener(e -> addFlight());
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionRow.setOpaque(false);
        actionRow.add(addBtn);
        card.add(actionRow, BorderLayout.SOUTH);

        return card;
    }

    private JComponent buildPassengersTab() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.sectionHeader("Registered Passengers"), BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(new Object[]{
                "Passenger ID", "Name", "Email", "Phone", "Passport #", "Age", "Gender"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(UITheme.FONT_BODY);
        table.getTableHeader().setFont(UITheme.FONT_LABEL);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        this.passengersTableRef = table;

        wrap.add(card, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel field(String label, JTextField tf) {
        UITheme.styleTextField(tf);
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.NAVY);
        p.add(l, BorderLayout.NORTH);
        p.add(tf, BorderLayout.CENTER);
        return p;
    }

    private void addFlight() {
        try {
            String airline = require(airlineField.getText(), "Airline");
            String origin = require(originField.getText(), "Origin");
            String destination = require(destinationField.getText(), "Destination");
            LocalDate date = LocalDate.parse(require(dateField.getText(), "Date"));
            LocalTime depart = LocalTime.parse(require(departField.getText(), "Departure time"));
            LocalTime arrive = LocalTime.parse(require(arriveField.getText(), "Arrival time"));
            int seats = Integer.parseInt(require(seatsField.getText(), "Total seats"));
            double price = Double.parseDouble(require(priceField.getText(), "Base price"));
            String aircraft = require(aircraftField.getText(), "Aircraft type");
            String gate = require(gateField.getText(), "Gate");

            if (seats <= 0) throw new IllegalArgumentException("Total seats must be greater than zero.");
            if (price <= 0) throw new IllegalArgumentException("Base price must be greater than zero.");

            Flight f = service.addFlight(airline, origin, destination, date, depart, arrive, seats, price, aircraft, gate);
            JOptionPane.showMessageDialog(this, "Flight " + f.getFlightNumber() + " added to the schedule.",
                    "Flight Added", JOptionPane.INFORMATION_MESSAGE);

            airlineField.setText(""); originField.setText(""); destinationField.setText("");
            dateField.setText(""); departField.setText(""); arriveField.setText("");
            seatsField.setText(""); priceField.setText(""); aircraftField.setText(""); gateField.setText("");

            refresh();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please check date (yyyy-MM-dd) and time (HH:mm) formats.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String require(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private void removeSelectedFlight(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a flight to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String flightNumber = (String) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove flight " + flightNumber + " from the schedule? This cannot be undone.",
                "Confirm Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            service.removeFlight(flightNumber);
            refresh();
        }
    }

    /** Reloads both the flight-schedule table and the passenger list from the service. */
    public void refresh() {
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

        DefaultTableModel fModel = (DefaultTableModel) flightsTableRef.getModel();
        fModel.setRowCount(0);
        for (Flight f : service.getAllFlights()) {
            fModel.addRow(new Object[]{
                    f.getFlightNumber(), f.getAirlineName(), f.getOrigin(), f.getDestination(),
                    f.getFormattedDate(), f.getFormattedDeparture(), f.getTotalSeats(), f.getAvailableSeats(),
                    currency.format(f.getBasePrice()), f.getStatus()
            });
        }

        DefaultTableModel pModel = (DefaultTableModel) passengersTableRef.getModel();
        pModel.setRowCount(0);
        for (Passenger p : service.getAllPassengers()) {
            pModel.addRow(new Object[]{
                    p.getPassengerId(), p.getFullName(), p.getEmail(), p.getPhone(),
                    p.getPassportNumber(), p.getAge(), p.getGender()
            });
        }
    }
}
