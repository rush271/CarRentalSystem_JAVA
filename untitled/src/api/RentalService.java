package api;

import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.PrintWriter;

/**
 * Η κλαση RentalService διαχειριζεται τις ενοικιασεις αυτοκινητων του συστηματος,
 * Παρεχει τη δυνατοτητα για καταχωρηση νεας ενοικιασης και την επιστροφη μιας ενοικιασης.
 * Παραλληλα αποθηκευει και φορτωνει δεδομενα απο αρχεια.
 */
public class RentalService {

    /** Λιστα με ολες τις ενοικιασεις του συστηματος */
    private ArrayList<Rental> rentals;

    /** Counter για τη δημιουργεια μοναδικου κωδικου ενοικιασης */
    private int rentalCounter=1;

    /** CarService για την ενημερωση της καταστασης των αυτοκινητων */
    private CarService carService;

    /**
     * Constructor της RentalService
     * Αρχικοποιει τη λιστα ενοικιασεων και φορτωνει τα δεδομενα απτο αρχειο
     *
     * @param carService το carService που χρησιμοποιειται για την ενημερωση της διαθεσιμοτητας των αυτοκινητων
     */
    public RentalService(CarService carService) {
        this.rentals = new ArrayList<>();
        this.carService = carService;
        try{
            loadFromFile();
        } catch (Exception e){
            System.out.println("Error loading file");
        }
    }

    /**
     * Καταχωρει μια νεα ενοικιαση αυτοκινητου, ελεγχωντας αρχικα αν το αυτοκινητο ειναι διαθεσιμο
     * Δημιουργειται παραλληλα ο μοναδικος κωδικος ενοικιασης με ενα rentalCounter που αυξανετε καθε φορα
     * Μετα απο μια ενοικιαση, το αυτοκινητο γινετε μη διαθεσιμο
     *
     * @param car το αυτοκινητο που ενοικιαζεται
     * @param client ο πελατης που ενοικιαζει
     * @param startDate η ημερομηνια εναρξης της ενοικιασης
     * @param endDate η ημερομηνια επιστροφης
     * @param employee ο υπαλληλος που πραγματοποιει την ενοικιαση
     * @return true αν η ενοικιαση πραγματοποιηθει, false αν το αυτοκινητο δεν ειναι διαθεσιμο
     */
    public boolean addRental(Car car, Client client, String startDate, String endDate, Employee employee){
        if (!car.getCondition()){
            return false;
        }

        String rentalCode = "Rental" + rentalCounter++;
        Rental rental = new Rental(rentalCode, car, client, startDate, endDate, employee);
        rentals.add(rental);

        rental.getCar().setCondition(false);
        carService.modifyCar(rental.getCar());

        saveToFile();
        return true;
    }

    /**
     * Ολοκληρωνει την ενοικιαση με βαση τον μοναδικο κωδικο ενοικιασης.
     * Θετω την ημερομηνια επιστροφης ετσι ωστε να γινει ξανα διαθεσιμο το αυτοκινητο
     *
     * @param rentalCode ο μοναδικος κωδικος ενοικιασης
     * @param endDate η ημερομηνια επιστροφης
     * @return true αν η ενοικιαση ολοκληρωθει με επιτυχια, false αν δεν βρεθει η αν δεν υπαρχει το αυτοκινητο
     */
    public boolean endRental(String rentalCode, String endDate){
        for (Rental rental : rentals){
            if (rental.getRentalCode().equals(rentalCode)){
                rental.setEndDate(endDate);

                Car car = rental.getCar();

                if (car == null) {
                    System.out.println("endrental failure");
                    return false;
                }

                car.setCondition(true);
                carService.modifyCar(car);

                saveToFile();
                return true;
            }
        }
        return false;
    }

    /**
     * Φορτωνει τις ενοικιασεις απο το αρχειο
     * @throws Exception σε περιπτωση σφαλματος κατα το διαβασμα του αρχειου
     */
    private void loadFromFile() throws Exception {
        File file = new File("rentals_data.csv");
        if (!file.exists()) {
            return;
        }

        Scanner scanner;
        scanner = new Scanner(new File("rentals_data.csv"));

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            String[] r = line.split(",");
            Rental rental;
            rental = new Rental(r[0], null, null, r[1], r[2], null);

            rentals.add(rental);
            rentalCounter++;
        }
        scanner.close();
    }

    /**
     * Αποθηκευει τις ενοικιασεις στο αρχειο rentals_data.csv
     */
    private void saveToFile() {
        try {
            PrintWriter printwriter;
            printwriter = new PrintWriter("rentals_data.csv");

            for (Rental r : rentals) {
                String line = r.getRentalCode() + "," + r.getStartDate() + "," + r.getEndDate();

                printwriter.println(line);
            }
            printwriter.close();
        } catch (Exception e) {
            System.out.println("Error saving file");
        }
    }

    /**
     * Επιστρεφει λιστα με ολες τις ενοικιασεις
     * @return τις ενικοιασεις
     */
    public ArrayList<Rental> getAllRentals() {
        return new ArrayList<>(rentals);
    }

}