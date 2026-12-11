package parking;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

/**
 * The main window of the Parking Fee Calculator.
 *
 * <p>The frame only handles presentation and input checking. All fee
 * arithmetic is delegated to {@link ParkingCalculator}, and the answer is
 * carried back in a {@link ParkingRecord}.</p>
 */
public class ParkingFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    // A small, consistent colour palette for the whole window.
    private static final Color BACKGROUND = new Color(0xF3F5F9);
    private static final Color CARD = Color.WHITE;
    private static final Color TEXT = new Color(0x1F2933);
    private static final Color MUTED = new Color(0x64748B);
    private static final Color ACCENT = new Color(0x2563EB);
    private static final Color ERROR = new Color(0xB91C1C);
    private static final Color SUCCESS = new Color(0x15803D);
    private static final Color BORDER = new Color(0xD7DEE8);
    private static final Color RULES_BACKGROUND = new Color(0xEAF1FE);
    private static final Color RULES_BORDER = new Color(0xC7D9FB);
    private static final Color SOFT_BACKGROUND = new Color(0xF8FAFC);

    private static final String PLACEHOLDER =
            "Enter a vehicle type and a parking duration,\n"
            + "then press \"Calculate fee\" to see the full\n"
            + "breakdown here.";

    private final ButtonGroup vehicleGroup = new ButtonGroup();
    private final JTextField hoursField = new JTextField(5);
    private final JTextField minutesField = new JTextField(5);
    private final JTextArea receiptArea = new JTextArea();
    private final JTextArea statusArea = new JTextArea(2, 10);
    private final JLabel totalValue = new JLabel("--");

    public ParkingFrame() {
        super("Parking Fee Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(buildContentPane());
        setMinimumSize(new Dimension(800, 570));
        setSize(880, 630);
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------
    // Layout
    // ---------------------------------------------------------------

    private JPanel buildContentPane() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BACKGROUND);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));
        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 16, 0));
        cards.setOpaque(false);
        cards.add(buildFormCard());
        cards.add(buildResultCard());
        root.add(cards, BorderLayout.CENTER);

        root.add(buildButtonBar(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        JLabel title = new JLabel("Parking Fee Calculator");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Quick, clear parking charges for bikes, cars and trucks.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.NORTH);

        JPanel rules = new JPanel(new BorderLayout());
        rules.setBackground(RULES_BACKGROUND);
        rules.setBorder(new CompoundBorder(
                new LineBorder(RULES_BORDER, 1, true),
                new EmptyBorder(10, 14, 10, 14)));
        JLabel rulesText = new JLabel("<html><b>Billing rules:</b> every started hour is charged, "
                + "with a minimum of " + ParkingCalculator.MINIMUM_BILLABLE_HOURS
                + " hour and a daily cap of " + ParkingCalculator.DAILY_CAP_HOURS
                + " billable hours per " + ParkingCalculator.HOURS_PER_DAY + " hours."
                + "<br><b>Rates:</b> " + buildRateSummary() + "</html>");
        rulesText.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rulesText.setForeground(TEXT);
        rules.add(rulesText, BorderLayout.CENTER);
        header.add(rules, BorderLayout.CENTER);

        return header;
    }

    private static String buildRateSummary() {
        StringBuilder summary = new StringBuilder();
        for (VehicleType type : VehicleType.values()) {
            if (summary.length() > 0) {
                summary.append(" &nbsp;|&nbsp; ");
            }
            summary.append(type.getDisplayName())
                    .append(' ')
                    .append(ParkingCalculator.formatMoney(type.getHourlyRate()))
                    .append("/hour");
        }
        return summary.toString();
    }

    private JPanel buildFormCard() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(cardBorder());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = 0;
        c.insets = new Insets(0, 0, 6, 0);
        form.add(sectionLabel("Step 1  \u00B7  Vehicle type"), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 18, 0);
        form.add(buildVehicleChooser(), c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 6, 0);
        form.add(sectionLabel("Step 2  \u00B7  Parking duration"), c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 6, 0);
        form.add(buildDurationRow(), c);

        c.gridy = 4;
        c.insets = new Insets(0, 0, 10, 0);
        JLabel hint = new JLabel("Example: 1 hour 10 minutes is billed as 2 hours.");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(MUTED);
        form.add(hint, c);

        c.gridy = 5;
        c.weighty = 0.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 0);
        statusArea.setEditable(false);
        statusArea.setOpaque(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setBorder(null);
        statusArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusArea.setForeground(MUTED);
        statusArea.setText(" ");
        form.add(statusArea, c);

        c.gridy = 6;
        c.weighty = 1.0;
        c.fill = GridBagConstraints.BOTH;
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        form.add(spacer, c);

        c.gridy = 7;
        c.weighty = 0.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(12, 0, 0, 0);
        form.add(buildCapExample(), c);

        return form;
    }

    private JPanel buildVehicleChooser() {
        JPanel chooser = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        chooser.setOpaque(false);
        for (VehicleType type : VehicleType.values()) {
            JRadioButton button = new JRadioButton(type.getDisplayName() + "  "
                    + ParkingCalculator.formatMoney(type.getHourlyRate()) + "/hr");
            button.setActionCommand(type.name());
            button.setFont(new Font("SansSerif", Font.PLAIN, 12));
            button.setForeground(TEXT);
            button.setOpaque(false);
            button.setFocusPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setBorder(new EmptyBorder(0, 0, 0, 10));
            vehicleGroup.add(button);
            chooser.add(button);
        }
        return chooser;
    }

    private JPanel buildDurationRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);

        styleField(hoursField);
        styleField(minutesField);
        hoursField.setToolTipText("Whole hours, for example 1");
        minutesField.setToolTipText("Minutes from 0 to 59");

        JLabel hoursLabel = mutedLabel("hours");
        JLabel minutesLabel = mutedLabel("minutes");

        row.add(hoursField);
        row.add(hoursLabel);
        row.add(Box.createHorizontalStrut(6));
        row.add(minutesField);
        row.add(minutesLabel);
        return row;
    }

    private JPanel buildCapExample() {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setBackground(SOFT_BACKGROUND);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)));

        JLabel title = new JLabel("Daily cap example");
        title.setFont(new Font("SansSerif", Font.BOLD, 11));
        title.setForeground(TEXT);

        JLabel example = new JLabel("<html>A 30-hour stay = 8 h (day 1) + 6 h (day 2)"
                + "<br>= 14 billable hours.</html>");
        example.setFont(new Font("SansSerif", Font.PLAIN, 11));
        example.setForeground(MUTED);

        panel.add(title, BorderLayout.NORTH);
        panel.add(example, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildResultCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD);
        card.setBorder(cardBorder());
        card.add(sectionLabel("Step 3  \u00B7  Fee breakdown"), BorderLayout.NORTH);

        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setForeground(TEXT);
        receiptArea.setBackground(SOFT_BACKGROUND);
        receiptArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        receiptArea.setText(PLACEHOLDER);
        receiptArea.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(new LineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(receiptArea.getBackground());
        scroll.setPreferredSize(new Dimension(320, 280));
        card.add(scroll, BorderLayout.CENTER);

        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setOpaque(false);
        totalPanel.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(12, 2, 0, 2)));

        JLabel totalCaption = new JLabel("Total payable");
        totalCaption.setFont(new Font("SansSerif", Font.BOLD, 13));
        totalCaption.setForeground(MUTED);
        totalValue.setFont(new Font("SansSerif", Font.BOLD, 26));
        totalValue.setForeground(ACCENT);
        totalValue.setHorizontalAlignment(SwingConstants.RIGHT);

        totalPanel.add(totalCaption, BorderLayout.WEST);
        totalPanel.add(totalValue, BorderLayout.EAST);
        card.add(totalPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildButtonBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bar.setOpaque(false);

        JButton resetButton = new JButton("Reset");
        styleSecondaryButton(resetButton);
        resetButton.addActionListener(event -> resetForm());

        JButton calculateButton = new JButton("Calculate fee");
        stylePrimaryButton(calculateButton);
        calculateButton.addActionListener(event -> calculateFee());
        getRootPane().setDefaultButton(calculateButton);

        bar.add(resetButton);
        bar.add(calculateButton);
        return bar;
    }

    // ---------------------------------------------------------------
    // Actions
    // ---------------------------------------------------------------

    private void calculateFee() {
        clearFieldStyles();
        statusArea.setForeground(MUTED);

        VehicleType vehicleType = getSelectedVehicle();
        if (vehicleType == null) {
            showError("Please select a vehicle type (Bike, Car or Truck).", null);
            return;
        }

        String hoursText = hoursField.getText().trim();
        String minutesText = minutesField.getText().trim();

        if (hoursText.isEmpty() || minutesText.isEmpty()) {
            if (hoursText.isEmpty()) {
                markInvalid(hoursField);
            }
            if (minutesText.isEmpty()) {
                markInvalid(minutesField);
            }
            showError("Please fill in both duration fields. Use 0 for a part you do not need.", null);
            return;
        }

        int hours;
        int minutes;
        try {
            hours = Integer.parseInt(hoursText);
        } catch (NumberFormatException ex) {
            showError("Hours must be a whole number from 0 to "
                    + ParkingCalculator.MAX_INPUT_HOURS + ".", hoursField);
            return;
        }
        try {
            minutes = Integer.parseInt(minutesText);
        } catch (NumberFormatException ex) {
            showError("Minutes must be a whole number from 0 to 59.", minutesField);
            return;
        }

        // Check each field separately so the user can see exactly what to fix.
        // ParkingCalculator repeats these checks as the final safety net.
        if (hours < 0) {
            showError("Hours cannot be negative.", hoursField);
            return;
        }
        if (minutes < 0) {
            showError("Minutes cannot be negative.", minutesField);
            return;
        }
        if (hours > ParkingCalculator.MAX_INPUT_HOURS) {
            showError("Hours cannot be more than " + ParkingCalculator.MAX_INPUT_HOURS + ".", hoursField);
            return;
        }
        if (minutes > 59) {
            showError("Minutes must be between 0 and 59.", minutesField);
            return;
        }
        if (hours == 0 && minutes == 0) {
            showError("Parking duration must be greater than zero.", null);
            return;
        }

        try {
            ParkingRecord record = ParkingCalculator.calculate(vehicleType, hours, minutes);
            showReceipt(record);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), null);
        }
    }

    private void resetForm() {
        vehicleGroup.clearSelection();
        hoursField.setText("");
        minutesField.setText("");
        clearFieldStyles();
        receiptArea.setText(PLACEHOLDER);
        receiptArea.setCaretPosition(0);
        totalValue.setText("--");
        statusArea.setForeground(MUTED);
        statusArea.setText(" ");
        hoursField.requestFocusInWindow();
    }

    private void showReceipt(ParkingRecord record) {
        StringBuilder text = new StringBuilder();
        for (String line : record.getBreakdown()) {
            text.append(line).append('\n');
        }
        receiptArea.setText(text.toString());
        receiptArea.setCaretPosition(0);
        totalValue.setText(ParkingCalculator.formatMoney(record.getTotalFee()));
        statusArea.setForeground(SUCCESS);
        int billedHours = record.getBilledHours();
        statusArea.setText("Fee calculated for " + billedHours
                + (billedHours == 1 ? " billable hour." : " billable hours."));
    }

    private void showError(String message, JTextField offendingField) {
        statusArea.setForeground(ERROR);
        statusArea.setText(message);
        if (offendingField != null) {
            markInvalid(offendingField);
        }
    }

    private VehicleType getSelectedVehicle() {
        if (vehicleGroup.getSelection() == null) {
            return null;
        }
        String command = vehicleGroup.getSelection().getActionCommand();
        try {
            return VehicleType.valueOf(command);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    // ---------------------------------------------------------------
    // Small styling helpers
    // ---------------------------------------------------------------

    private static Border cardBorder() {
        return new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(18, 18, 18, 18));
    }

    private static Border defaultFieldBorder() {
        return new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(4, 8, 4, 8));
    }

    private static Border invalidFieldBorder() {
        return new CompoundBorder(
                new LineBorder(ERROR, 2, true),
                new EmptyBorder(3, 7, 3, 7));
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(72, 32));
        field.setBorder(defaultFieldBorder());
    }

    private void clearFieldStyles() {
        hoursField.setBorder(defaultFieldBorder());
        minutesField.setBorder(defaultFieldBorder());
    }

    private static void markInvalid(JTextField field) {
        field.setBorder(invalidFieldBorder());
    }

    private static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(TEXT);
        return label;
    }

    private static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        label.setForeground(MUTED);
        return label;
    }

    private static void stylePrimaryButton(JButton button) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new CompoundBorder(
                new LineBorder(ACCENT, 1, true),
                new EmptyBorder(9, 24, 9, 24)));
    }

    private static void styleSecondaryButton(JButton button) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(TEXT);
        button.setBackground(Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(9, 18, 9, 18)));
    }
}
