package gui;

import api.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.lang.reflect.Field;
import java.util.ArrayList;

public class MainWindow extends JFrame {

    private final Employee employee;

    private final ClientService clientService;
    private final CarService carService;
    private final RentalService rentalService;
    private EmployeeService employeeService;

    private JTable clientsTable;
    private DefaultTableModel clientsModel;
    private ArrayList<Client> clientsList;

    private JTable carsTable;
    private DefaultTableModel carsModel;
    private ArrayList<Car> carsList;


    public MainWindow(Employee employee) {
        this.employee = employee;

        clientService = new ClientService();
        carService = new CarService();
        rentalService = new RentalService(carService);
        employeeService = new EmployeeService();
        if (employee != null) {
            employeeService.login(employee.getUsername(), employee.getPassword());
        }

        setTitle("ΕΝΟΙΚΙΑΣΗ ΑΥΤΟΚΙΝΗΤΩΝ");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());

        JButton logoutButton = new JButton("Αποσύνδεση");
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginWindow();
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(logoutButton);

        topPanel.add(right, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton clientsButton = new JButton("Πελάτες");
        JButton carsButton = new JButton("Αυτοκίνητα");
        JButton rentalsButton = new JButton("Ενοικιάσεις / Επιστροφές");
        JButton usersButton = new JButton("Users");


        menuPanel.add(clientsButton);
        menuPanel.add(carsButton);
        menuPanel.add(rentalsButton);
        menuPanel.add(usersButton);

        Dimension leftButtonSize = new Dimension(180, 120);
        clientsButton.setPreferredSize(leftButtonSize);
        carsButton.setPreferredSize(leftButtonSize);
        rentalsButton.setPreferredSize(leftButtonSize);
        usersButton.setPreferredSize(leftButtonSize);


        CardLayout cardLayout = new CardLayout();
        JPanel cards = new JPanel(cardLayout);

        cards.add(clientsPanel(), "ΠΕΛΑΤΕΣ");
        cards.add(carsPanel(), "ΑΥΤΟΚΙΝΗΤΑ");
        cards.add(rentalsPanel(), "ΕΝΟΙΚΙΑΣΕΙΣ");
        cards.add(usersPanel(), "USERS");

        clientsButton.addActionListener(e -> cardLayout.show(cards, "ΠΕΛΑΤΕΣ"));
        carsButton.addActionListener(e -> cardLayout.show(cards, "ΑΥΤΟΚΙΝΗΤΑ"));
        rentalsButton.addActionListener(e -> cardLayout.show(cards, "ΕΝΟΙΚΙΑΣΕΙΣ"));
        usersButton.addActionListener(e -> cardLayout.show(cards, "USERS"));


        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, menuPanel, cards);
        split.setDividerLocation(220);
        split.setResizeWeight(0);
        split.setDividerSize(6);

        add(split, BorderLayout.CENTER);

        refreshClientsTable(clientService.getAllClients());
        refreshCarsTable(getAllCarsFromService());

        cardLayout.show(cards, "ΠΕΛΑΤΕΣ");
    }

    private JPanel clientsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton searchButton = new JButton("Αναζήτηση");
        JButton showAllButton = new JButton("Εμφάνιση όλων");
        JButton addButton = new JButton("Προσθήκη");
        JButton editButton = new JButton("Επεξεργασία");
        JButton deleteButton = new JButton("Διαγραφή");

        top.add(searchButton);
        top.add(showAllButton);
        top.add(addButton);
        top.add(editButton);
        top.add(deleteButton);

        panel.add(top, BorderLayout.NORTH);

        clientsModel = new DefaultTableModel(new Object[]{"ΑΦΜ", "Ονοματεπώνυμο", "Τηλ.", "Email"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        clientsTable = new JTable(clientsModel);
        panel.add(new JScrollPane(clientsTable), BorderLayout.CENTER);

        searchButton.addActionListener(e -> doSearchClientsPopup());
        showAllButton.addActionListener(e -> refreshClientsTable(clientService.getAllClients()));
        addButton.addActionListener(e -> doAddClient());
        editButton.addActionListener(e -> doEditClient());
        deleteButton.addActionListener(e -> doDeleteClient());

        return panel;
    }

    private void doSearchClientsPopup() {
        JTextField afm = new JTextField(12);
        JTextField name = new JTextField(12);
        JTextField phone = new JTextField(12);
        JTextField email = new JTextField(12);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("AΦM:")); form.add(afm);
        form.add(new JLabel("Όνομα:")); form.add(name);
        form.add(new JLabel("Τήλ.:")); form.add(phone);
        form.add(new JLabel("Email:")); form.add(email);

        int ans = JOptionPane.showConfirmDialog(this, form, "Αναζήτηση Πελάτη", JOptionPane.OK_CANCEL_OPTION);
        if (ans != JOptionPane.OK_OPTION) return;

        ArrayList<Client> foundClients = clientService.searchClient(afm.getText(), name.getText(), phone.getText());

        String emailQ = email.getText() == null ? "" : email.getText();
        if (!emailQ.isEmpty()) {
            ArrayList<Client> filtered = new ArrayList<>();
            for (Client c : foundClients) {
                String em = (c.getEmail() == null) ? "" : c.getEmail();
                if (em.contains(emailQ)) filtered.add(c);
            }
            foundClients = filtered;
        }

        refreshClientsTable(foundClients);
    }

    private void doAddClient() {
        String afm = JOptionPane.showInputDialog(this, "AΦM:");
        if (afm == null) return;

        int afm2;
        try {
            afm2 = Integer.parseInt(afm);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Λάθος AΦM");
            return;
        }

        String fullName = JOptionPane.showInputDialog(this, "Ονοματεπώνυμο:");
        if (fullName == null) return;

        String phone = JOptionPane.showInputDialog(this, "Τήλ.:");
        if (phone == null) return;

        String email = JOptionPane.showInputDialog(this, "Email:");
        if (email == null) return;

        boolean xoris_sfalma = clientService.addClient(new Client(afm2, fullName, phone, email));
        if (!xoris_sfalma) {
            JOptionPane.showMessageDialog(this, "Αποτυχία (υπάρχει ίδιο AΦM)");
            return;
        }

        refreshClientsTable(clientService.getAllClients());
    }

    private void doEditClient() {
        int seira = clientsTable.getSelectedRow();
        if (clientsList == null) {
            JOptionPane.showMessageDialog(this, "Διάλεξε πελάτη");
            return;
        }

        Client palios = clientsList.get(seira);

        String fullName = JOptionPane.showInputDialog(this, "Ονοματεπώνυμο:", palios.getFullName());
        if (fullName == null) return;

        String phone = JOptionPane.showInputDialog(this, "Τήλ.:", palios.getPhone());
        if (phone == null) return;

        String email = JOptionPane.showInputDialog(this, "Email:", palios.getEmail());
        if (email == null) return;

        boolean xoris_sfalma = clientService.modifyClient(new Client(palios.getTaxNum(), fullName, phone, email));
        if (!xoris_sfalma) {
            JOptionPane.showMessageDialog(this, "Δεν έγινε αλλαγή");
            return;
        }

        refreshClientsTable(clientService.getAllClients());
    }

    private void doDeleteClient() {
        int seira = clientsTable.getSelectedRow();
        if (clientsList == null) {
            JOptionPane.showMessageDialog(this, "Διάλεξε πελάτη");
            return;
        }

        Client c = clientsList.get(seira);

        int apantisi = JOptionPane.showConfirmDialog(
                this,
                "Να διαγραφεί ο πελάτης με AΦM " + c.getTaxNum() + ";",
                "Διαγραφή",
                JOptionPane.YES_NO_OPTION
        );
        if (apantisi != JOptionPane.YES_OPTION) return;

        boolean xoris_sfalma = clientService.deleteClient(c.getTaxNum());
        if (!xoris_sfalma) {
            JOptionPane.showMessageDialog(this, "Δεν διαγράφηκε");
            return;
        }

        refreshClientsTable(clientService.getAllClients());
    }

    private void refreshClientsTable(ArrayList<Client> list) {
        clientsList = list;
        clientsModel.setRowCount(0);

        for (Client c : list) {
            clientsModel.addRow(new Object[]{c.getTaxNum(), c.getFullName(), c.getPhone(), c.getEmail()});
        }
    }

    private JPanel carsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Επαναφόρτωση");
        JButton addCarButton = new JButton("Προσθήκη");
        JButton editCarButton = new JButton("Επεξεργασία");
        JButton rentButton = new JButton("Νοίκιασε");
        JButton searchCarButton = new JButton("Αναζήτηση");

        buttonsPanel.add(refreshButton);
        buttonsPanel.add(addCarButton);
        buttonsPanel.add(editCarButton);
        buttonsPanel.add(rentButton);
        buttonsPanel.add(searchCarButton);

        panel.add(buttonsPanel, BorderLayout.NORTH);

        carsModel = new DefaultTableModel(new Object[]{"ID", "Πινακίδα", "Μάρκα", "Μοντέλο", "Τύπος", "Έτος", "Χρώμα", "Κατάσταση"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        carsTable = new JTable(carsModel);
        panel.add(new JScrollPane(carsTable), BorderLayout.CENTER);

        refreshButton.addActionListener(e -> refreshCarsTable(getAllCarsFromService()));
        rentButton.addActionListener(e -> doRentSelectedCar());
        addCarButton.addActionListener(e -> doAddCar());
        editCarButton.addActionListener(e -> doEditCar());
        searchCarButton.addActionListener(e -> doSearchCarsPopup());

        return panel;
    }

    private ArrayList<Car> getAllCarsFromService() {
        ArrayList<Car> all = new ArrayList<>();
        all.addAll(carService.searchCar(new Car(null, null, null, null, null, -1, null, true)));
        all.addAll(carService.searchCar(new Car(null, null, null, null, null, -1, null, false)));
        return all;
    }

    private void refreshCarsTable(ArrayList<Car> list) {
        carsList = list;
        carsModel.setRowCount(0);

        for (Car c : list) {
            carsModel.addRow(new Object[]{
                    c.getId(),
                    c.getPlate(),
                    c.getBrand(),
                    c.getModel(),
                    c.getType(),
                    c.getYear(),
                    c.getColor(),
                    c.getCondition() ? "ΝΑΙ" : "ΟΧΙ"
            });
        }
    }

    private void doRentSelectedCar() {
        int seira = carsTable.getSelectedRow();
        if (carsList == null) {
            JOptionPane.showMessageDialog(this, "Διάλεξε αυτοκίνητο");
            return;
        }

        Car car = carsList.get(seira);
        if (!car.getCondition()) {
            JOptionPane.showMessageDialog(this, "Δεν είναι διαθέσιμο");
            return;
        }

        String afm = JOptionPane.showInputDialog(this, "AΦM πελάτη:");
        if (afm == null) return;

        int afm2;
        try {
            afm2 = Integer.parseInt(afm);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Λάθος AΦM");
            return;
        }

        Client client = clientService.searchClientByTaxNum(afm2);
        if (client == null) {
            JOptionPane.showMessageDialog(this, "Δεν βρέθηκε πελάτης με αυτό το AΦM");
            return;
        }

        String startDate = JOptionPane.showInputDialog(this, "Έναρξη (EEEE-MM-HH):");
        if (startDate == null) return;

        String endDate = JOptionPane.showInputDialog(this, "Λήξη (ΕΕΕΕ-ΜΜ-ΗΗ):");
        if (endDate == null) return;

        boolean xoris_sfalma = rentalService.addRental(car, client, startDate, endDate, employee);
        if (!xoris_sfalma) {
            JOptionPane.showMessageDialog(this, "Δεν έγινε η ενοικίαση");
            return;
        }

        JOptionPane.showMessageDialog(this, "Επιτυχής ενοικίαση");
        refreshCarsTable(getAllCarsFromService());
    }

    private void doAddCar() {
        JTextField id = new JTextField(10);
        JTextField plate = new JTextField(10);
        JTextField brand = new JTextField(10);
        JTextField model = new JTextField(10);
        JTextField type = new JTextField(10);
        JTextField year = new JTextField(6);
        JTextField color = new JTextField(10);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("ID:")); form.add(id);
        form.add(new JLabel("Πινακίδα:")); form.add(plate);
        form.add(new JLabel("Μάρκα:")); form.add(brand);
        form.add(new JLabel("Μοντέλο:")); form.add(model);
        form.add(new JLabel("Τύπος:")); form.add(type);
        form.add(new JLabel("Έτος:")); form.add(year);
        form.add(new JLabel("Χρώμα:")); form.add(color);

        int ans = JOptionPane.showConfirmDialog(this, form, "Προσθήκη", JOptionPane.OK_CANCEL_OPTION);
        if (ans != JOptionPane.OK_OPTION) return;

        if (id.getText().isEmpty() || plate.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID και Πινακίδα είναι υποχρεωτικά");
            return;
        }


        Car car = new Car(id.getText(), plate.getText(), brand.getText(), type.getText(), model.getText(), Integer.parseInt(year.getText()), color.getText(), true);

        boolean xoris_sfalma = carService.addCar(car);
        if (!xoris_sfalma) {
            JOptionPane.showMessageDialog(this, "Υπάρχει ήδη ίδιο ID ή ίδια πινακίδα");
            return;
        }

        refreshCarsTable(getAllCarsFromService());
    }

    private void doEditCar() {
        int seira = carsTable.getSelectedRow();
        if (carsList == null) {
            JOptionPane.showMessageDialog(this, "Διάλεξε αυτοκίνητο");
            return;
        }

        Car palio = carsList.get(seira);

        JTextField brand = new JTextField(palio.getBrand(), 10);
        JTextField model = new JTextField(palio.getModel(), 10);
        JTextField type = new JTextField(palio.getType(), 10);
        JTextField year = new JTextField(String.valueOf(palio.getYear()), 6);
        JTextField color = new JTextField(palio.getColor(), 10);

        JLabel status = new JLabel(
                palio.getCondition() ? "AVAILABLE" : "RENTED"
        );


        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("ID:")); form.add(new JLabel(palio.getId()));
        form.add(new JLabel("Πινακίδα:")); form.add(new JLabel(palio.getPlate()));
        form.add(new JLabel("Μάρκα:")); form.add(brand);
        form.add(new JLabel("Μοντέλο:")); form.add(model);
        form.add(new JLabel("Τύπος:")); form.add(type);
        form.add(new JLabel("Ετος:")); form.add(year);
        form.add(new JLabel("Χρώμα:")); form.add(color);
        form.add(new JLabel("Κατάσταση:")); form.add(status);

        int ans = JOptionPane.showConfirmDialog(this, form, "Επεξεργασία", JOptionPane.OK_CANCEL_OPTION);
        if (ans != JOptionPane.OK_OPTION) return;


        boolean cond = palio.getCondition();

        
        Car updated = new Car(palio.getId(), palio.getPlate(), brand.getText(), type.getText(), model.getText(), Integer.parseInt(year.getText()), color.getText(), cond);

        carService.modifyCar(updated);
        refreshCarsTable(getAllCarsFromService());
    }

    private void doSearchCarsPopup() {
        JTextField plate = new JTextField(10);
        JTextField brand = new JTextField(10);
        JTextField model = new JTextField(10);
        JTextField type = new JTextField(10);
        JTextField year = new JTextField(6);
        JTextField color = new JTextField(10);
        JComboBox<String> status = new JComboBox<>(new String[]{"Ολα", "Διαθέσιμο", "Νοικιασμένο"});

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Πινακίδα:")); form.add(plate);
        form.add(new JLabel("Μάρκα:")); form.add(brand);
        form.add(new JLabel("Μοντέλο:")); form.add(model);
        form.add(new JLabel("Τύπος:")); form.add(type);
        form.add(new JLabel("Ετος:")); form.add(year);
        form.add(new JLabel("Χρώμα:")); form.add(color);
        form.add(new JLabel("Κατάσταση:")); form.add(status);

        int ans = JOptionPane.showConfirmDialog(this, form, "Αναζήτηση", JOptionPane.OK_CANCEL_OPTION);
        if (ans != JOptionPane.OK_OPTION) return;

        String plateQ = plate.getText();
        String brandQ = brand.getText();
        String modelQ = model.getText();
        String typeQ = type.getText();
        String colorQ = color.getText();

        int yearQ = -1;
        String yearText = year.getText();
        if (!yearText.isEmpty()) {
            try {
                yearQ = Integer.parseInt(yearText);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Λάθος Ετος");
                return;
            }
        }

        String st = (String) status.getSelectedItem();
        ArrayList<Car> results = new ArrayList<>();

        if ("ALL".equals(st)) {
            Car c1 = new Car(null,
                    plateQ.isEmpty() ? null : plateQ,
                    brandQ.isEmpty() ? null : brandQ,
                    typeQ.isEmpty() ? null : typeQ,
                    modelQ.isEmpty() ? null : modelQ,
                    yearQ,
                    colorQ.isEmpty() ? null : colorQ,
                    true
            );
            Car c2 = new Car(null,
                    plateQ.isEmpty() ? null : plateQ,
                    brandQ.isEmpty() ? null : brandQ,
                    typeQ.isEmpty() ? null : typeQ,
                    modelQ.isEmpty() ? null : modelQ,
                    yearQ,
                    colorQ.isEmpty() ? null : colorQ,
                    false
            );
            results.addAll(carService.searchCar(c1));
            results.addAll(carService.searchCar(c2));
        } else {
            boolean cond = "Διαθέσιμο".equals(st);
            Car criteria = new Car(null,
                    plateQ.isEmpty() ? null : plateQ,
                    brandQ.isEmpty() ? null : brandQ,
                    typeQ.isEmpty() ? null : typeQ,
                    modelQ.isEmpty() ? null : modelQ,
                    yearQ,
                    colorQ.isEmpty() ? null : colorQ,
                    cond
            );
            results = carService.searchCar(criteria);
        }

        refreshCarsTable(results);
    }

private JPanel rentalsPanel() {
    JPanel panel = new JPanel(new BorderLayout());

    JPanel box = new JPanel();
    box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
    box.setBorder(BorderFactory.createEmptyBorder(40, 120, 40, 120));

    JButton historyClientButton = new JButton("Ιστορικό Πελάτη");
    JButton historyCarButton = new JButton("Ιστορικό Αυτοκινήτου");
    JButton returnButton = new JButton("Επιστροφή Ενοικίασης");
    JButton allButton = new JButton("Όλες οι Ενοικιάσεις");

    Dimension buttonSize = new Dimension(260, 40);

    historyClientButton.setMaximumSize(buttonSize);
    historyCarButton.setMaximumSize(buttonSize);
    returnButton.setMaximumSize(buttonSize);
    allButton.setMaximumSize(buttonSize);

    historyClientButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    historyCarButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    returnButton.setAlignmentX(Component.CENTER_ALIGNMENT);
    allButton.setAlignmentX(Component.CENTER_ALIGNMENT);

    box.add(historyClientButton);
    box.add(Box.createVerticalStrut(15));
    box.add(historyCarButton);
    box.add(Box.createVerticalStrut(15));
    box.add(returnButton);
    box.add(Box.createVerticalStrut(15));
    box.add(allButton);

    panel.add(box, BorderLayout.CENTER);

    historyClientButton.addActionListener(e -> showClientHistoryPopup());
    historyCarButton.addActionListener(e -> showCarHistoryPopup());
    returnButton.addActionListener(e -> doReturnRentalPopup());
    allButton.addActionListener(e -> showAllRentalsPopup());

    return panel;
}

    private void doReturnRentalPopup() {
        JTextField code = new JTextField();
        JTextField date = new JTextField();

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Κωδικός Ενοικίασης:"));
        p.add(code);
        p.add(new JLabel("Λήξη (ΕΕΕΕ-ΜΜ-ΗΗ):"));
        p.add(date);

        int ans = JOptionPane.showConfirmDialog(this, p, "Επιστροφή", JOptionPane.OK_CANCEL_OPTION);
        if (ans != JOptionPane.OK_OPTION) return;

        String c = code.getText();
        String d = date.getText();

        if (c.isEmpty() || d.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Συμπλήρωσε κωδικό και λήξη");
            return;
        }

        boolean xoris_sfalma = rentalService.endRental(c, d);

        if (xoris_sfalma) {
            JOptionPane.showMessageDialog(this, "Επιτυψής επιστροφή");
            refreshCarsTable(getAllCarsFromService());
        } else {
            JOptionPane.showMessageDialog(this, "Δεν βρέθηκε ενοικίαση με αυτόν τον κωδικό");
        }
    }



    private void showClientHistoryPopup() {
        String afm = JOptionPane.showInputDialog(this, "AΦM:");
        if (afm == null) return;

        int afm2;
        try {
            afm2 = Integer.parseInt(afm);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Λάθος AΦM");
            return;
        }

        DefaultTableModel model = new DefaultTableModel(new Object[]{"Κωδικός", "Πινακίδα", "AΦM", "Εναρξη", "Λήξη"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Rental r : getRentalsFromService()) {
            if (r.getClient() != null && r.getClient().getTaxNum() == afm2) {
                model.addRow(new Object[]{
                        r.getRentalCode(),
                        r.getCar() != null ? r.getCar().getPlate() : "-",
                        afm2,
                        r.getStartDate(),
                        r.getEndDate()
                });
            }
        }

        JTable t = new JTable(model);
        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new Dimension(700, 300));
        JOptionPane.showMessageDialog(this, sp, "Ιστορικό Πελάτη", JOptionPane.PLAIN_MESSAGE);
    }

    private void showCarHistoryPopup() {
        String plate = JOptionPane.showInputDialog(this, "Πινακίδα:");
        if (plate == null || plate.isEmpty()) return;

        String p = plate;

        DefaultTableModel model = new DefaultTableModel(new Object[]{"Κωδικός", "Πινακίδα", "AΦM", "Εναρξη", "Λήξη"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Rental r : getRentalsFromService()) {
            if (r.getCar() != null && r.getCar().getPlate() != null && r.getCar().getPlate().equalsIgnoreCase(p)) {
                model.addRow(new Object[]{r.getRentalCode(), p, r.getClient() != null ? r.getClient().getTaxNum() : "-", r.getStartDate(), r.getEndDate()});
            }
        }

        JTable t = new JTable(model);
        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new Dimension(700, 300));
        JOptionPane.showMessageDialog(this, sp, "Ιστορικό Αυτοκινήτου", JOptionPane.PLAIN_MESSAGE);
    }

    private void showAllRentalsPopup() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Κωδικός", "Πινακίδα", "AΦM", "Εναρξη", "Λήξη"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Rental r : getRentalsFromService()) {
            model.addRow(new Object[]{r.getRentalCode(), r.getCar() != null ? r.getCar().getPlate() : "-", r.getClient() != null ? r.getClient().getTaxNum() : "-", r.getStartDate(), r.getEndDate()});
        }

        JTable t = new JTable(model);
        JScrollPane sp = new JScrollPane(t);
        sp.setPreferredSize(new Dimension(700, 300));
        JOptionPane.showMessageDialog(this, sp, "Όλες οι Ενοικιάσεις", JOptionPane.PLAIN_MESSAGE);
    }

    private Car findCarByPlateGUI(String plate) {
        if (plate == null) return null;
        String p = plate;
        if (p.isEmpty()) return null;

        ArrayList<Car> a = carService.searchCar(new Car(null, p, null, null, null, -1, null, true));
        if (!a.isEmpty()) return a.get(0);

        ArrayList<Car> b = carService.searchCar(new Car(null, p, null, null, null, -1, null, false));
        if (!b.isEmpty()) return b.get(0);

        return null;
    }

    @SuppressWarnings("κενό")
    private ArrayList<Rental> getRentalsFromService() {
        try {
            Field f = RentalService.class.getDeclaredField("ενοικιάσεις");
            f.setAccessible(true);
            Object obj = f.get(rentalService);
            if (obj instanceof ArrayList) {
                return new ArrayList<>((ArrayList<Rental>) obj);
            }
        } catch (Exception ignored) { }
        return new ArrayList<>();
    }

    private JTable usersTable;
    private DefaultTableModel usersModel;
    private ArrayList<Employee> usersList;

    private JPanel usersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Προσθήκη");
        JButton delButton = new JButton("Διαγραφή");

        top.add(addButton);
        top.add(delButton);

        panel.add(top, BorderLayout.NORTH);

        usersModel = new DefaultTableModel(new Object[]{"Όνομα","Επίθετο","Username","Email","Password"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        usersTable = new JTable(usersModel);
        panel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> {
            JTextField name = new JTextField(12);
            JTextField surname = new JTextField(12);
            JTextField username = new JTextField(12);
            JTextField email = new JTextField(12);
            JPasswordField password = new JPasswordField(12);

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Όνομα:")); form.add(name);
            form.add(new JLabel("Επίθετο:")); form.add(surname);
            form.add(new JLabel("Username:")); form.add(username);
            form.add(new JLabel("Email:")); form.add(email);
            form.add(new JLabel("Password:")); form.add(password);

            int ans = JOptionPane.showConfirmDialog(
                    this, form, "Προσθήκη",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );
            if (ans != JOptionPane.OK_OPTION) return;

            String n = name.getText();
            String s = surname.getText();
            String u = username.getText();
            String em = email.getText();
            String pw = new String(password.getPassword());

            if (n.isEmpty() || s.isEmpty() || u.isEmpty() || em.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Συμπλήρωσε όλα τα πεδία");
                return;
            }

            boolean xoris_sfalma = employeeService.addEmployee(new Employee(n, s, u, em, pw));
            if (!xoris_sfalma) {
                JOptionPane.showMessageDialog(this, "Δεν προστέθηκε (υπάρχει ίδιο username ή email)");
                return;
            }

            refreshUsersTable();
        });

        delButton.addActionListener(e -> {
            int seira = usersTable.getSelectedRow();
            if (usersList == null) {
                JOptionPane.showMessageDialog(this, "Διάλεξε χρήστη");
                return;
            }

            Employee sel = usersList.get(seira);

            int apantisi = JOptionPane.showConfirmDialog(
                    this,
                    "Να διαγραφεί ο χρήστης: " + sel.getUsername() + " ;",
                    "Διαγραφή",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );
            if (apantisi != JOptionPane.YES_OPTION) return;

            boolean xoris_sfalma = employeeService.deleteEmployee(sel.getUsername());
            if (!xoris_sfalma) {
                JOptionPane.showMessageDialog(this, "Δεν διαγράφηκε (ίσως είναι ο logged-in χρήστης)");
                return;
            }

            refreshUsersTable();
        });

        refreshUsersTable();
        return panel;
    }

    private void refreshUsersTable() {
        usersList = new ArrayList<>(employeeService.getAllEmployees());

        usersModel.setRowCount(0);
        for (Employee e : usersList) {
            usersModel.addRow(new Object[]{e.getName(), e.getSurname(), e.getUsername(), e.getEmail(), e.getPassword()});
        }
    }

}
