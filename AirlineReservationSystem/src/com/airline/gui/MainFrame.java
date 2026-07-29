package com.airline.gui;

import com.airline.service.AirlineService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * The application's main window. Hosts a left navigation rail and a
 * CardLayout content area that swaps between the different feature panels.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final AirlineService service = AirlineService.getInstance();

    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_SEARCH = "SEARCH";
    public static final String CARD_BOOK = "BOOK";
    public static final String CARD_MY_RESERVATIONS = "MY_RESERVATIONS";
    public static final String CARD_ADMIN = "ADMIN";
    public static final String CARD_ABOUT = "ABOUT";

    private DashboardPanel dashboardPanel;
    private SearchFlightPanel searchFlightPanel;
    private BookFlightPanel bookFlightPanel;
    private MyReservationsPanel myReservationsPanel;
    private AdminPanel adminPanel;
    private AboutPanel aboutPanel;

    public MainFrame() {
        super("SkyBook Airline Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 740));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildNavigationRail(), BorderLayout.WEST);
        add(buildContentArea(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        showCard(CARD_DASHBOARD);
    }

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.NAVY_DARK);
        bar.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel title = new JLabel("\u2708  SkyBook Airlines");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel tagline = new JLabel("Reservation & Flight Management Console");
        tagline.setFont(UITheme.FONT_SUBTITLE);
        tagline.setForeground(new Color(180, 195, 210));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(tagline);

        bar.add(left, BorderLayout.WEST);
        return bar;
    }

    private JComponent buildNavigationRail() {
        JPanel rail = new JPanel();
        rail.setBackground(UITheme.NAVY);
        rail.setPreferredSize(new Dimension(230, 0));
        rail.setLayout(new BoxLayout(rail, BoxLayout.Y_AXIS));
        rail.setBorder(new EmptyBorder(20, 12, 20, 12));

        rail.add(navButton("\uD83C\uDFE0  Dashboard", CARD_DASHBOARD));
        rail.add(Box.createRigidArea(new Dimension(0, 6)));
        rail.add(navButton("\uD83D\uDD0D  Search Flights", CARD_SEARCH));
        rail.add(Box.createRigidArea(new Dimension(0, 6)));
        rail.add(navButton("\uD83D\uDCDD  Book a Flight", CARD_BOOK));
        rail.add(Box.createRigidArea(new Dimension(0, 6)));
        rail.add(navButton("\uD83E\uDDF3  My Reservations", CARD_MY_RESERVATIONS));
        rail.add(Box.createRigidArea(new Dimension(0, 6)));
        rail.add(navButton("\u2699\uFE0F  Admin Panel", CARD_ADMIN));
        rail.add(Box.createRigidArea(new Dimension(0, 6)));
        rail.add(navButton("\u2139\uFE0F  About", CARD_ABOUT));

        rail.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("<html><center>v1.0<br>Java Swing Demo</center></html>");
        footer.setForeground(new Color(140, 158, 176));
        footer.setFont(UITheme.FONT_BODY);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        rail.add(footer);

        return rail;
    }

    private JButton navButton(String label, String card) {
        JButton b = new JButton(label);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(UITheme.FONT_LABEL);
        b.setForeground(Color.WHITE);
        b.setBackground(UITheme.NAVY);
        b.setBorder(new EmptyBorder(10, 14, 10, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener((ActionEvent e) -> showCard(card));
        return b;
    }

    private JComponent buildContentArea() {
        contentPanel.setBackground(UITheme.LIGHT_BG);

        dashboardPanel = new DashboardPanel(this, service);
        searchFlightPanel = new SearchFlightPanel(this, service);
        bookFlightPanel = new BookFlightPanel(this, service);
        myReservationsPanel = new MyReservationsPanel(this, service);
        adminPanel = new AdminPanel(this, service);
        aboutPanel = new AboutPanel();

        contentPanel.add(dashboardPanel, CARD_DASHBOARD);
        contentPanel.add(searchFlightPanel, CARD_SEARCH);
        contentPanel.add(bookFlightPanel, CARD_BOOK);
        contentPanel.add(myReservationsPanel, CARD_MY_RESERVATIONS);
        contentPanel.add(adminPanel, CARD_ADMIN);
        contentPanel.add(aboutPanel, CARD_ABOUT);

        return contentPanel;
    }

    private JComponent buildStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBackground(new Color(232, 236, 240));
        status.setBorder(new EmptyBorder(6, 16, 6, 16));
        JLabel label = new JLabel("Ready  |  Connected to in-memory flight database  |  " +
                service.getTotalFlightCount() + " flights loaded");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(UITheme.TEXT_MUTED);
        status.add(label, BorderLayout.WEST);
        return status;
    }

    /** Switches the visible card and refreshes it so it always shows live data. */
    public void showCard(String card) {
        cardLayout.show(contentPanel, card);
        switch (card) {
            case CARD_DASHBOARD -> dashboardPanel.refresh();
            case CARD_SEARCH -> searchFlightPanel.refresh();
            case CARD_BOOK -> bookFlightPanel.refresh();
            case CARD_MY_RESERVATIONS -> myReservationsPanel.refresh();
            case CARD_ADMIN -> adminPanel.refresh();
            default -> { }
        }
    }

    /** Allows the Search panel to hand a chosen flight number to the Book panel. */
    public void openBookingFor(String flightNumber) {
        bookFlightPanel.preselectFlight(flightNumber);
        showCard(CARD_BOOK);
    }
}
