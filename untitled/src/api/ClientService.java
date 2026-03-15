package api;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;


/**
 * η κλαση ClientService διαχειρίζεται τα χαρακτηριστικα της κλασης Client
 * και υλοποιει ιδιοτητες που χρειαζονται στην εφαρμογη, οπως η φορτωση των πελατων
 * απο αρχειο, η αποθηκευση των πελατων σε νεο αρχειο, η προσθηκη νεου πελατη με νεο
 * μοναδικο ΑΦΜ και τελος η αναζητηση πελατη βαση του ΑΦΜ.
 * Τα δεδομενα λαμβανονται και γραφονται σε CSV αρχεία
 */
public class ClientService {
    /**
     * ορισμος αρχειου στο οποιο αποθηκευονται οι πελατες
     */
    private static final String CLIENTS_FILE = "clients_data.csv";
    /**
     * Λιστα πελατων που υπαρχουν στο συστημα
     */
    private ArrayList<Client> clients;

    /**
     * constructor της κλασης ClientService
     * Δημιουργει τη λιστα πελατων και προσπαθει να αποθηκευσει
     * δεδομένα. Σε περιπτωση αποτυχίας εμφανιζει καταλληλο μηνυμα.
     */
    public ClientService() {
        clients = new ArrayList<>();
        try {
            loadFromFile();
        } catch (Exception e) {
            System.out.println("Error loading clients file");
        }
    }

    /**
     * Η μέθοδος addClient καταχωρει εναν νεο πελατη στη λιστα
     * ελεγχοντας πρωτα οτι δεν υπαρχει αλλος πελατης με ιδιο ΑΦΜ.
     * Αν υπαρχει, τοτε επιστρεφει false.
     * @param client ο πελατης που θελω να προσθεσω
     * @return true αν δεν υπαρχει αλλος με ιδιο ΑΦΜ, false αντιθετα.
     */
    public boolean addClient(Client client) {
        if (client == null) return false;

        // μοναδικο ΑΦΜ
        if (searchClientByTaxNum(client.getTaxNum()) != null) {
            return false;
        }

        clients.add(client);
        saveToFile();
        return true;
    }

    /**
     * Η μεθοδος modifyClient τροποποιει τα στοιχεια ενος πελατη.
     * Ο πελατης εντοπιζεται μεσω του ΑΦΜ, και αν υπαρχει ενημερώνονται
     * τα στοιχεια του και αποθηκευεται ξανα στο αρχειο με τα νεα.
     * @param client ο πελάτης με τα νεα στοιχεια
     * @return true αν γινει επιτυχης τροποποιηση, false αν οχι.
     */
    public boolean modifyClient(Client client) {
        if (client == null) return false;

        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getTaxNum() == client.getTaxNum()) {
                clients.set(i, client);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    /**
     * Η μεθοδος deleteClient διαγραφει εναν πελατη απο το συστημα.
     * Ο πελάτης ανιχνευεται μεσω του ΑΦΜ του και αν βρεθει τοτε επιτυγχανεται
     * η διαγραφη.
     * @param taxNum το ΑΦΜ του πελατη προς διαγραφη.
     * @return true αν γινει σωστα η διαγραφη, false αν οχι.
     */
    public boolean deleteClient(int taxNum) {
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getTaxNum() == taxNum) {
                clients.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    /**
     * Η μέθοδος searchClientByTaxnum αναζητά εναν πελάτη μεσω του ΑΦΜ του
     * στη λίστα των πελατων.
     * @param taxNum το ΑΦΜ του πελατη που αναζητειται
     * @return τον πελάτη αν βρεθει, null αν οχι.
     */
    public Client searchClientByTaxNum(int taxNum) {
        for (Client c : clients) {
            if (c.getTaxNum() == taxNum) {
                return c;
            }
        }
        return null;
    }

    /**
     * Η μεθοδος searchClient πραγματοποιει και αυτη αναζήτηση, αλλα μεσω αλλων παραμέτρων
     * τα οποια δεχεται ως κειμενο text στα ορισματα. Ειναι τυπου ArrayList<Client>, διοτι
     * μπορει να επιστρεψει παραπανω απο εναν πελατες, καθως μπορει πχ πολλοι να εχουν ιδιο ονομα.
     * Χρησιμοποιειται παραπανω απο το GUI.
     * @param taxNumText το ΑΦΜ για την αναζητηση.
     * @param nameText το ονοματεπωνυμο για την αναζητηση.
     * @param phoneText το τηλεφωνο για την αναζητηση.
     * @return τον/τους πελατη/ες αν βρεθηκαν, null διαφορετικα.
     */
    public ArrayList<Client> searchClient(String taxNumText, String nameText, String phoneText) {
        ArrayList<Client> results = new ArrayList<>();

        String nameQ = (nameText == null) ? "" : nameText;
        String phoneQ = (phoneText == null) ? "" : phoneText;

        Integer taxQ = null;
        if (taxNumText != null && !taxNumText.isEmpty()) {
            try {
                taxQ = Integer.parseInt(taxNumText);
            } catch (Exception ignored) {
                taxQ = null;
            }
        }

        for (Client c : clients) {
            boolean xoris_sfalma = true;

            if (taxQ != null && c.getTaxNum() != taxQ) xoris_sfalma = false;

            if (!nameQ.isEmpty()) {
                String n = (c.getFullName() == null) ? "" : c.getFullName().toLowerCase();
                if (!n.contains(nameQ)) xoris_sfalma = false;
            }

            if (!phoneQ.isEmpty()) {
                String p = (c.getPhone() == null) ? "" : c.getPhone();
                if (!p.contains(phoneQ)) xoris_sfalma = false;
            }

            if (xoris_sfalma) results.add(c);
        }

        return results;
    }

    /**
     * Η παρακατω μεθοδος επιστρεφει ολους τους πελατες σε λιστα.
     * @return τους πελατες
     */
    public ArrayList<Client> getAllClients() {
        return clients;
    }

    /**
     * Η παρακατω μεθοδος φορτώνει στοιχεια πελατων απο CSV αρχειο.
     * Διααζει γραμμη γραμμη το αρχειο και αποθηκευει αυτα που διαβαζει.
     * Επιπλεον, ελεγχει σωστα γραμμες header ή κενες και τις αγνοει.
     * @throws Exception σε περιπτωση προβληματος στο ανοιγμα του αρχειου.
     */
    private void loadFromFile() throws Exception {
        File file = new File("clients_data.csv");
        if (!file.exists()) return;

        Scanner scanner = new Scanner(new File("clients_data.csv"));

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();

            String[] cl = line.split(",");

            if (cl.length < 4) continue;

            int taxNum;
            try {
                taxNum = Integer.parseInt(cl[0]);
            } catch (Exception ex) {
                continue;
            }

            String fullName = cl[1];
            String phone = cl[2];
            String email = cl[3];

            clients.add(new Client(taxNum, fullName, phone, email));
        }

        scanner.close();
    }

    /**
     * Η μεθοδος saveToFile αποθηκεύει τα στοιχεια των πελατων
     * απο τη λιστα σε νεο αρχειο CSV.
     * Σε περιπτωση σφαλματος εκτυπωνεται καταλληλο μηνυμα.
     */
    private void saveToFile() {
        try {
            PrintWriter printwriter;
            printwriter = new PrintWriter("clients_data.csv");

            for (Client c : clients) {
                String line = c.getTaxNum() + "," +
                        clean(c.getFullName()) + "," +
                        clean(c.getPhone()) + "," +
                        clean(c.getEmail());
                printwriter.println(line);
            }

            printwriter.close();
        } catch (Exception e) {
            System.out.println("Error saving file ");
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

