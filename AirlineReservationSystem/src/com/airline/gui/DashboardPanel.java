package com.airline.gui;

import com.airline.model.Flight;
import com.airline.service.AirlineService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Landing page showing key metrics and a quick preview of upcoming flights.
 */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AirlineService service;
    private final JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
    private final DefaultTableModel upcomingModel;
    private final JTable upcomingTable;

    public DashboardPanel(MainFrame mainFrame, AirlineService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.LIGHT_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("Welcome back, Administrator");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.NAVY);

        JLabel subheading = new JLabel("Here's what's happening across the SkyBook network today.");
        subheading.setFont(UITheme.FONT_SUBTITLE);
        subheading.setForeground(UITheme.TEXT_MUTED);

        JPanel headerBox = new JPanel();
        headerBox.setOpaque(false);
        headerBox.setLayout(new BoxLayout(headerBox, BoxLayout.Y_AXIS));
        headerBox.add(heading);
        headerBox.add(subheading);

        statsRow.setOpaque(false);
        statsRow.setPreferredSize(new Dimension(10, 120));

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(headerBox, BorderLayout.NORTH);
        top.add(statsRow, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        upcomingModel = new DefaultTableModel(new Object[]{
                "Flight #", "Airline", "Route", "Date", "Depart", "Seats Left", "Price (Economy)"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        upcomingTable = new JTable(upcomingModel);
        upcomingTable.setRowHeight(28);
        upcomingTable.setFont(UITheme.FONT_BODY);
        upcomingTable.getTableHeader().setFont(UITheme.FONT_LABEL);
        upcomingTable.setFillsViewportHeight(true);

        JPanel tableCard = UITheme.card();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tableTitle = UITheme.sectionHeader("Upcoming Departures");
        tableCard.add(tableTitle, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(upcomingTable), BorderLayout.CENTER);

        JButton goSearch = UITheme.primaryButton("Search & Book a Flight  \u2192");
        goSearch.addActionListener(e -> mainFrame.showCard(MainFrame.CARD_SEARCH));
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionRow.setOpaque(false);
        actionRow.add(goSearch);
        tableCard.add(actionRow, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    private JPanel statCard(String label, String value, Color accent) {
        JPanel p = UITheme.card();
        p.setLayout(new BorderLayout());
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accent);
        JLabel textLabel = new JLabel(label);
        textLabel.setFont(UITheme.FONT_BODY);
        textLabel.setForeground(UITheme.TEXT_MUTED);

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.add(valueLabel);
        inner.add(textLabel);
        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    /** Recomputes all live statistics and reloads the upcoming-flights table. */
    public void refresh() {
        statsRow.removeAll();
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

        statsRow.add(statCard("Total Flights", String.valueOf(service.getTotalFlightCount()), UITheme.SKY_BLUE));
        statsRow.add(statCard("Active Reservations", String.valueOf(service.getActiveReservationCount()), UITheme.SUCCESS));
        statsRow.add(statCard("Cancelled Bookings", String.valueOf(service.getCancelledReservationCount()), UITheme.DANGER));
        statsRow.add(statCard("Total Revenue", currency.format(service.getTotalRevenue()), UITheme.ACCENT_GOLD));

        upcomingModel.setRowCount(0);
        List<Flight> flights = service.getAllFlights();
        for (Flight f : flights) {
            upcomingModel.addRow(new Object[]{
                    f.getFlightNumber(), f.getAirlineName(), f.getOrigin() + " \u2192 " + f.getDestination(),
                    f.getFormattedDate(), f.getFormattedDeparture(), f.getAvailableSeats(),
                    currency.format(f.priceFor(com.airline.model.SeatClass.ECONOMY))
            });
        }

        revalidate();
        repaint();
    }
}
