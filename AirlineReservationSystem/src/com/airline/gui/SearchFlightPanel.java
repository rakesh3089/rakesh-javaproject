package com.airline.gui;

import com.airline.model.Flight;
import com.airline.model.SeatClass;
import com.airline.service.AirlineService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Lets the user search flights by origin, destination and date, then jump
 * straight into the booking flow for a selected flight.
 */
public class SearchFlightPanel extends JPanel {

    private final MainFrame mainFrame;
    private final AirlineService service;

    private final JComboBox<String> originBox = new JComboBox<>();
    private final JComboBox<String> destinationBox = new JComboBox<>();
    private final JTextField dateField = new JTextField();
    private DefaultTableModel resultsModel;
    private JTable resultsTable;
    private final JLabel resultsSummary = new JLabel(" ");

    public SearchFlightPanel(MainFrame mainFrame, AirlineService service) {
        this.mainFrame = mainFrame;
        this.service = service;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.LIGHT_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel heading = new JLabel("Search Flights");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.NAVY);
        add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(buildSearchForm(), BorderLayout.NORTH);
        center.add(buildResultsTable(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JComponent buildSearchForm() {
        JPanel card = UITheme.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        UITheme.styleComboBox(originBox);
        UITheme.styleComboBox(destinationBox);
        UITheme.styleTextField(dateField);
        dateField.setToolTipText("Format: yyyy-MM-dd  (leave blank for any date)");

        gc.gridx = 0; gc.gridy = 0;
        card.add(labeled("From", originBox), gc);
        gc.gridx = 1;
        card.add(labeled("To", destinationBox), gc);
        gc.gridx = 2;
        card.add(labeled("Date (yyyy-MM-dd)", dateField), gc);

        JButton searchBtn = UITheme.primaryButton("Search Flights");
        searchBtn.addActionListener(e -> performSearch());
        JButton clearBtn = UITheme.ghostButton("Clear");
        clearBtn.addActionListener(e -> {
            originBox.setSelectedIndex(0);
            destinationBox.setSelectedIndex(0);
            dateField.setText("");
            performSearch();
        });

        gc.gridx = 3; gc.gridy = 0;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(searchBtn);
        btnRow.add(clearBtn);
        card.add(btnRow, gc);

        return card;
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.NAVY);
        p.add(l, BorderLayout.NORTH);
        field.setPreferredSize(new Dimension(180, 32));
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JComponent buildResultsTable() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(UITheme.sectionHeader("Available Flights"), BorderLayout.WEST);
        resultsSummary.setFont(UITheme.FONT_BODY);
        resultsSummary.setForeground(UITheme.TEXT_MUTED);
        headerRow.add(resultsSummary, BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);

        resultsModel = new DefaultTableModel(new Object[]{
                "Flight #", "Airline", "From", "To", "Date", "Depart", "Arrive",
                "Duration", "Seats Left", "Aircraft", "From (Economy)"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        resultsTable = new JTable(resultsModel);
        resultsTable.setRowHeight(30);
        resultsTable.setFont(UITheme.FONT_BODY);
        resultsTable.getTableHeader().setFont(UITheme.FONT_LABEL);
        resultsTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        card.add(new JScrollPane(resultsTable), BorderLayout.CENTER);

        JButton bookBtn = UITheme.successButton("Book Selected Flight  \u2192");
        bookBtn.addActionListener(e -> bookSelected());
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionRow.setOpaque(false);
        actionRow.add(bookBtn);
        card.add(actionRow, BorderLayout.SOUTH);

        return card;
    }

    private void bookSelected() {
        int row = resultsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a flight from the table first.",
                    "No Flight Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String flightNumber = (String) resultsModel.getValueAt(row, 0);
        mainFrame.openBookingFor(flightNumber);
    }

    private void performSearch() {
        String origin = (String) originBox.getSelectedItem();
        String destination = (String) destinationBox.getSelectedItem();
        if ("Any".equals(origin)) origin = null;
        if ("Any".equals(destination)) destination = null;

        LocalDate date = null;
        String dateText = dateField.getText().trim();
        if (!dateText.isEmpty()) {
            try {
                date = LocalDate.parse(dateText);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date. Please use format yyyy-MM-dd.",
                        "Invalid Date", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        List<Flight> results = service.searchFlights(origin, destination, date);
        resultsModel.setRowCount(0);
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        for (Flight f : results) {
            resultsModel.addRow(new Object[]{
                    f.getFlightNumber(), f.getAirlineName(), f.getOrigin(), f.getDestination(),
                    f.getFormattedDate(), f.getFormattedDeparture(), f.getFormattedArrival(),
                    f.getDuration(), f.getAvailableSeats(), f.getAircraftType(),
                    currency.format(f.priceFor(SeatClass.ECONOMY))
            });
        }
        resultsSummary.setText(results.size() + " flight(s) found");
    }

    /** Repopulates the origin/destination dropdowns from current flight data and re-runs search. */
    public void refresh() {
        String prevOrigin = (String) originBox.getSelectedItem();
        String prevDest = (String) destinationBox.getSelectedItem();

        originBox.removeAllItems();
        destinationBox.removeAllItems();
        originBox.addItem("Any");
        destinationBox.addItem("Any");
        for (String o : service.getAllOrigins()) originBox.addItem(o);
        for (String d : service.getAllDestinations()) destinationBox.addItem(d);

        if (prevOrigin != null) originBox.setSelectedItem(prevOrigin);
        if (prevDest != null) destinationBox.setSelectedItem(prevDest);

        performSearch();
    }
}
