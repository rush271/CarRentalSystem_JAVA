package api;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Η κλάση EmployeeService διαχειρίζεται τα στοιχεια των πελατών.
 * Περιλαμβανει το login/logout κλαδο λαμβάνοντας δεδομενα απο τα
 * users.csv ή το users_data.csv αρχεία.
 *
 */
public class EmployeeService {

    private ArrayList<Employee> employees;
    private Employee loggedInEmployee;

    private static final String USERS_FILE = "users.csv";

    /**
     *Η παρακάτω μεθοδος προσπαθει να φορτωσει users απο ενα αρχειο
     * Σε περιπτωση αποτυχίας εκτυπωνει καταλληλο μηνυμα
     */
    public EmployeeService() {
        employees = new ArrayList<>();
        loggedInEmployee = null;

        try {
            loadFromFile();
        } catch (Exception e) {
            System.out.println("Error loading users file");
        }
    }

    /**
     * Η παρακατω μεθοδος υλοποιει τη login διαδικασια
     * με username και password.
     * Αν ειναι σωστά τα στοιχεια ορίζεται και ο συνδεδεμενος υπαλληλος.
     * @param username το username
     * @param password το password
     * @return τον υπαλληλο αν πετυχει, αλλιως null
     */
    public Employee login(String username, String password) {
        for (Employee e : employees) {
            if (e.getUsername().equals(username) &&
                    e.getPassword().equals(password)) {

                loggedInEmployee = e;
                return e;
            }
        }
        return null;
    }

    /**
     * Η παρακατω μεθοδος υλοποιει τη διαδικασια logout
     * Οριζεται ο συνδεδεμενος υπαλληλος ως null
     */
    public void logout() {
        loggedInEmployee = null;
    }

    /**
     * Επιστρέφει τον συνδεδεμενο υπαλληλο
     * @return τον υπαλληλο
     */
    public Employee getLoggedInEmployee() {
        return loggedInEmployee;
    }

    /**
     * Η παρακάτω μεθοδος πραγματοποιεί προσθήκη υπαλληλου στα στοιχεια σύνδεσης (users_data.csv)
     * @param employee o υπάλληλος που προστιθεται
     * @return true αν ηταν επιτυχης προσθηκη, αλλιως false
     */
    public boolean addEmployee(Employee employee) {
        if (employee == null) return false;

        // μοναδικό username & email
        for (Employee e : employees) {
            if (e.getUsername().equals(employee.getUsername()) ||
                    e.getEmail().equals(employee.getEmail())) {
                return false;
            }
        }

        employees.add(employee);
        saveToFile();
        return true;
    }

    /**
     * Η παρακάτω μέθοδος πραγματοποιει διαγραφή ενος υπαλληλου απο το σύστημα(users_data.csv)
     * @param username ο υπαλληλος προς διαγραφη
     * @return true αν ηταν επιτυχης διαγραφη, false αλλιως
     */
    public boolean deleteEmployee(String username) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getUsername().equals(username)) {

                if (loggedInEmployee != null &&
                        loggedInEmployee.getUsername().equals(username)) {
                    return false;
                }

                employees.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    /**
     * Η παρακάτω μέθοδος κανει αναζήτηση υπαλλήλου μέσω username
     * @param username το username του υπαλληλου που ψαχνουμε
     * @return τον υπάλληλο, αν υπαρχει, null διαφορετικα
     */
    public Employee findByUsername(String username) {
        for (Employee e : employees) {
            if (e.getUsername().equals(username)) {
                return e;
            }
        }
        return null;
    }

    /**
     * Η παρακάτω μέθοδος επιστρέφει ολους τους υπαλλήλους
     * @return τους υπαλλήλους
     */
    public ArrayList<Employee> getAllEmployees() {
        return employees;
    }

    /**
     * Η παρακάτω μέθδος φορτωνει στοιχεια απο το αρχειο users.csv στην αρχη
     * αν υπαρχει users_data.csv στη συνεχεια φορτωνει απο εκει.
     * @throws Exception αν παει κατι λαθος στην εκτελεση
     */
    private void loadFromFile() throws Exception {
        File dataFile = new File("users_data.csv");
        if (dataFile.exists()) {
            loadFromSpecificFile(dataFile);
            return;
        }

        File file = new File(USERS_FILE);
        if (!file.exists()) return;

        Scanner scanner = new Scanner(file);

        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            String[] u = line.split(",");

            if (u.length < 5) continue;

            Employee employee = new Employee(u[0], u[1], u[2], u[3], u[4]);

            employees.add(employee);
        }

        scanner.close();
    }

    /**
     * Η παρακατω μεθοδος φορτωνει απο συγκεκριμενο αρχειο .csv
     * Κυριως για το users_data.csv
     * @param file το συγκεκριμενο αρχειο
     * @throws Exception αν παει κατι στραβα στην εκτελεση
     */
    private void loadFromSpecificFile(File file) throws Exception {

        Scanner sc = new Scanner(file);

        if (sc.hasNextLine()) {
            sc.nextLine();
        }

        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            String[] u = line.split(",");

            if (u.length < 5) continue;

            Employee e = new Employee(u[0], u[1], u[2], u[3], u[4]);

            employees.add(e);
        }

        sc.close();
    }

    /**
     * Η παρακατω μέθοδος αποθηκευει τα στοιχεια στο users_data.csv
     * Προσθέτει header στο αρχειο που δημιουργει
     */
    private void saveToFile() {
        try {
            PrintWriter pw = new PrintWriter("users_data.csv");

            pw.println("name,surname,username,email,password");

            for (Employee e : employees) {
                String line =
                        clean(e.getName()) + "," +
                                clean(e.getSurname()) + "," +
                                clean(e.getUsername()) + "," +
                                clean(e.getEmail()) + "," +
                                clean(e.getPassword());

                pw.println(line);
            }

            pw.close();
        } catch (Exception e) {
            System.out.println("Error saving users file");
        }
    }

    /**
     * Βοηθητικη συναρτηση που καθαριζει το String
     * @param s to string
     * @return επιστρεφει το νεο <<καθαρο>>
     */
    private String clean(String s) {
        if (s == null) return "";
        return s.replace(",", " ");
    }
}
