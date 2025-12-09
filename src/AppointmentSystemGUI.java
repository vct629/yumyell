import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class AppointmentSystemGUI extends JFrame {
    private AppointmentManager manager;
    private DefaultListModel<Appointment> listModel;
    private JList<Appointment> apptList;

    private JTextField txtClient;
    private JComboBox<String> monthBox;
    private JComboBox<Integer> dayBox;
    private JComboBox<Integer> yearBox;
    private JComboBox<String> timeBox;
    private JComboBox<Service> serviceBox;
    private JComboBox<Barber> barberBox;
    private JTextField txtDetails;
    private JTextField txtTip;

    private boolean editing = false;
    private Appointment editingAppointment = null;

    private String[] timeSlots = {"09:00","09:30","10:00","10:30","11:00","11:30","12:00","12:30","13:00",
            "13:30","14:00","14:30","15:00","15:30","16:00","16:30","17:00","17:30","18:00"};

    public AppointmentSystemGUI() {
        // Set application icon
        try {
            ImageIcon icon = new ImageIcon("app.ico");
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // If icon loading fails, continue without it
            System.out.println("Warning: Could not load application icon");
        }
        
        manager = new AppointmentManager();
        setTitle("Ungrateful Barbers Appointment");
        setSize(1000, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(28,28,28));

        // Banner
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(28,28,28));
        JLabel title = new JLabel("UNGRATEFUL BARBERS", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 54));
        title.setForeground(new Color(235,235,235));
        banner.add(title, BorderLayout.CENTER);
        JLabel subtitle = new JLabel("'Book ya shit up with a style'", SwingConstants.CENTER);
        subtitle.setFont(new Font("Dialog", Font.PLAIN, 28));
        subtitle.setForeground(new Color(235,235,235));
        banner.add(subtitle, BorderLayout.SOUTH);
        add(banner, BorderLayout.NORTH);

        // Left booking card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBorder(new EmptyBorder(18,18,18,18));
        card.setBackground(new Color(245,240,232));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,8,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtClient = new JTextField(16);
        monthBox = new JComboBox<>(MonthNames());
        dayBox = new JComboBox<>();
        yearBox = new JComboBox<>(new Integer[] { LocalDate.now().getYear(), LocalDate.now().getYear() + 1 });
        timeBox = new JComboBox<>(timeSlots);
        serviceBox = new JComboBox<>(Service.values());
        barberBox = new JComboBox<>(Barber.values());
        txtDetails = new JTextField(15);
        txtTip = new JTextField(10);

        updateDayBox();

        monthBox.addActionListener(e -> updateDayBox());
        yearBox.addActionListener(e -> updateDayBox());

        int row = 0;
        addLabeled(card, "NAME", txtClient, gbc, row++);
        addLabeled(card, "MONTH", monthBox, gbc, row++);
        addLabeled(card, "DAY", dayBox, gbc, row++);
        addLabeled(card, "YEAR", yearBox, gbc, row++);
        addLabeled(card, "TIME", timeBox, gbc, row++);
        addLabeled(card, "SERVICE", serviceBox, gbc, row++);
        addLabeled(card, "BARBER", barberBox, gbc, row++);
        addLabeled(card, "NOTES", txtDetails, gbc, row++);
        addLabeled(card, "TIP (\u20B1)", txtTip, gbc, row++);

        JButton btnAdd = new JButton("BOOK NOW");
        btnAdd.setFont(new Font("Dialog", Font.BOLD, 20));
        btnAdd.setBackground(Color.BLACK);
        btnAdd.setForeground(new Color(245,240,232));
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        card.add(btnAdd, gbc);

        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setOpaque(false);
        leftPanel.add(card);
        add(leftPanel, BorderLayout.CENTER);

        // Right appointments list
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(new EmptyBorder(12,12,12,12));
        right.setBackground(new Color(28,28,28));
        JLabel apptTitle = new JLabel("YOUR APPOINTMENTS");
        apptTitle.setForeground(Color.WHITE);
        apptTitle.setFont(new Font("Dialog", Font.BOLD, 20));
        right.add(apptTitle, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        apptList = new JList<>(listModel);
        apptList.setCellRenderer(new TextAreaRenderer());
        apptList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(apptList);
        sp.setPreferredSize(new Dimension(360, 420));
        right.add(sp, BorderLayout.CENTER);

        JPanel rp = new JPanel();
        rp.setOpaque(false);
        JButton btnCancel = new JButton("Cancel Appointment");
        JButton btnRefresh = new JButton("Refresh List");
        rp.add(btnCancel);
        rp.add(btnRefresh);
        right.add(rp, BorderLayout.SOUTH);

        add(right, BorderLayout.LINE_END);

        // Events
        btnAdd.addActionListener(e -> {
            handleBookOrSave(btnAdd);
        });

        btnRefresh.addActionListener(e -> refreshListModel());

        btnCancel.addActionListener(e -> {
            Appointment selected = apptList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select an appointment to cancel.", "No selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int res = JOptionPane.showConfirmDialog(this, "Cancel selected appointment?\n" + selected.toString(), "Confirm Cancel", JOptionPane.YES_NO_OPTION);
            if (res == JOptionPane.YES_OPTION) {
                manager.removeAppointment(selected);
                manager.saveAppointments();
                refreshListModel();
            }
        });

        apptList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // load into form for quick edit
                    Appointment sel = apptList.getSelectedValue();
                    if (sel != null) {
                        loadAppointmentIntoForm(sel);
                        editing = true;
                        editingAppointment = sel;
                        btnAdd.setText("SAVE CHANGES");
                    }
                }
            }
        });

        refreshListModel();
        setVisible(true);
    }

    private void handleBookOrSave(JButton btnAdd) {
        String client = txtClient.getText().trim();
        String details = txtDetails.getText().trim();
        String tipText = txtTip.getText().trim();

        if (client.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter client name.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int monthIdx = monthBox.getSelectedIndex() + 1;
        int day = (Integer) dayBox.getSelectedItem();
        int year = (Integer) yearBox.getSelectedItem();
        LocalDate date;
        try {
            date = LocalDate.of(year, monthIdx, day);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date selection.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (date.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Cannot book past dates.", "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String timeStr = (String) timeBox.getSelectedItem();
        if (timeStr == null) {
            JOptionPane.showMessageDialog(this, "Please select a time.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LocalTime time = LocalTime.parse(timeStr);

        Service service = (Service) serviceBox.getSelectedItem();
        Barber barber = (Barber) barberBox.getSelectedItem();
        if (service == null || barber == null) {
            JOptionPane.showMessageDialog(this, "Please pick a service and barber.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double tipValue = 0;
        if (!tipText.isEmpty()) {
            try {
                tipValue = Double.parseDouble(tipText);
                if (tipValue < 0) tipValue = 0;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid tip value. Using 0.", "Tip Warning", JOptionPane.WARNING_MESSAGE);
                tipValue = 0;
            }
        }

        // compute price (premium barber multiplier)
        double base = service.getPrice();
        double price = barber.isPremium() ? base * 1.5 : base;
        int duration = service.getDurationMinutes();

        // conflict check
        Appointment ignore = editing ? editingAppointment : null;
        if (manager.hasIntervalConflict(date, time, duration, barber, ignore)) {
            JOptionPane.showMessageDialog(this, "This barber is booked within the selected time window. Choose another time or barber.", "Booking Conflict", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (editing && editingAppointment != null) {
            // update
            editingAppointment.setClientName(client);
            editingAppointment.setDate(date);
            editingAppointment.setTime(time);
            editingAppointment.setService(service);
            editingAppointment.setBarber(barber);
            editingAppointment.setDetails(details + " | Price: \u20B1" + String.format("%.2f", price));
            editingAppointment.setPrice(price);
            editingAppointment.setTip(tipValue);
            editingAppointment.setDurationMinutes(duration);
            editing = false;
            editingAppointment = null;
            btnAdd.setText("BOOK NOW");
        } else {
            Appointment appt = new Appointment(client, date, time, service, barber, details + " | Price: \u20B1" + String.format("%.2f", price), price, tipValue, duration);
            manager.addAppointment(appt);
        }

        manager.saveAppointments();
        clearForm();
        refreshListModel();
        JOptionPane.showMessageDialog(this, "Appointment saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadAppointmentIntoForm(Appointment a) {
        txtClient.setText(a.getClientName());
        monthBox.setSelectedIndex(a.getDate().getMonthValue() - 1);
        updateDayBox();
        dayBox.setSelectedItem(a.getDate().getDayOfMonth());
        yearBox.setSelectedItem(a.getDate().getYear());
        timeBox.setSelectedItem(a.getTime().toString());
        serviceBox.setSelectedItem(a.getService());
        barberBox.setSelectedItem(a.getBarber());
        txtDetails.setText(a.getDetails());
        txtTip.setText(String.valueOf(a.getTip()));
    }

    private void clearForm() {
        txtClient.setText("");
        txtDetails.setText("");
        txtTip.setText("");
        serviceBox.setSelectedIndex(0);
        barberBox.setSelectedIndex(0);
        monthBox.setSelectedIndex(0);
        yearBox.setSelectedIndex(0);
        updateDayBox();
    }

    private void refreshListModel() {
        listModel.clear();
        List<Appointment> list = manager.getAppointments();
        Collections.sort(list);
        for (Appointment a : list) listModel.addElement(a);
    }

    private void updateDayBox() {
        int month = monthBox.getSelectedIndex() + 1;
        int year = (Integer) yearBox.getSelectedItem();
        YearMonth ym = YearMonth.of(year, month);
        int len = ym.lengthOfMonth();
        Integer current = dayBox.getItemCount() > 0 ? (Integer) dayBox.getSelectedItem() : 1;
        dayBox.removeAllItems();
        for (int i=1;i<=len;i++) dayBox.addItem(i);
        if (current != null && current <= len) dayBox.setSelectedItem(current);
    }

    private void addLabeled(JPanel panel, String label, JComponent comp, GridBagConstraints gbc, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        JLabel lb = new JLabel(label + ":");
        lb.setFont(new Font("Dialog", Font.BOLD, 14));
        panel.add(lb, gbc);
        gbc.gridx = 1;
        comp.setPreferredSize(new Dimension(260, 30));
        panel.add(comp, gbc);
    }

    private String[] MonthNames() {
        Month[] ms = Month.values();
        String[] s = new String[ms.length];
        for (int i=0;i<ms.length;i++) s[i] = ms[i].name().substring(0,1).toUpperCase() + ms[i].name().substring(1).toLowerCase();
        return s;
    }

    // A ListCellRenderer using a JTextArea for wrapped multi-line display
    static class TextAreaRenderer extends JTextArea implements ListCellRenderer<Appointment> {
        public TextAreaRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(new Font("Dialog", Font.PLAIN, 13));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Appointment> list, Appointment value, int index, boolean isSelected, boolean cellHasFocus) {
            setText(value == null ? "" : value.toString());
            setBackground(isSelected ? new Color(60,60,60) : new Color(28,28,28));
            setForeground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(6,6,6,6));
            return this;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppointmentSystemGUI());
    }
}