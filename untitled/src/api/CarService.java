package api;

import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.PrintWriter;

/**
 * Η κλαση CarService διαχειριζεται ολα τα αυτοκινητα του συστηματος,
 * Παρεχει τη δυνατοτητα προσθηκης, επεξεργασιας και αναζητησης αυτοκινητου.
 * Παραλληλα αποθηκευει και φορτωνει δεδομενα απο αρχεια.
 */
public class CarService {

    /**
     * Λιστα με ολα τα αυτοκινητα του συστηματος
     */
    private ArrayList<Car> cars;

    /**
     * ο Constructor της CarService
     * Αρχικοποιει τη λιστα αυτοκινητων και φορτωνει τα δεδομενα απτο αρχειο
     */
    public CarService() {
        this.cars = new ArrayList<>();
        try{
            loadFromFile();
        } catch (Exception e) { //tester
            System.out.println("Error loading file: " + e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * Προσθετει ενα νεο αυτοκινητο στο συστημα οταν το id και η πινακιδα ειναι μοναδικα
     *
     * @param car το αυτοκινητο που θελω να προσθεσω
     * @return true αν το αυτοκινητο προσθεθηκε με επιτυχια, false αν υπαρχει ηδη αυτοκινητο με ιδιο id ή πινακιδα
     */
    public boolean addCar(Car car) {
        for (Car c : cars) {
            if (c.getId().equals(car.getId()) || c.getPlate().equals(car.getPlate())) {
                return false;
            }
        }
        cars.add(car);
        saveToFile();
        return true;
    }

    /**
     * Τροποποιει τα στοιχεια ενος αυτοκινητου με βαση το id του αυτοκινητου
     *
     * @param car το ανανεωμενο αυτοκινητο με τις αλλαγες του
     */
    public void modifyCar(Car car) {
        for (int i = 0; i < cars.size(); i++) {
            if (cars.get(i).getId().equals(car.getId())) {
                cars.set(i, car);
                saveToFile();
            }
        }
    }

    /**
     * Αναζητα αυτοκινητα με 1 ή περισσοτερα κριτηρια
     * Εαν τα στοιχεια car ειναι null ή -1 αγνοουνται
     *
     * @param car το αυτοκινητο που ψαχνει να βρει με τα κριτηρια αναζητησης του
     * @return λιστα με τα αυτοκινητα που ικανοποιηουν την αναζητηση
     */
    public ArrayList<Car> searchCar(Car car) {
        ArrayList<Car> searchedCars = new ArrayList<>();
        for (Car c : cars) {
            if ((car.getId() == null || car.getId().equals(c.getId())) &&
                    (car.getPlate() == null || car.getPlate().equals(c.getPlate())) &&
                    (car.getBrand() == null || car.getBrand().equals(c.getBrand())) &&
                    (car.getModel() == null || car.getModel().equals(c.getModel())) &&
                    (car.getType() == null || car.getType().equals(c.getType())) &&
                    (car.getColor() == null || car.getColor().equals(c.getColor())) &&
                    (car.getYear() == -1 || car.getYear() == c.getYear()) &&
                    (car.getCondition() == c.getCondition())) {
                searchedCars.add(c);
            }
        }
        return searchedCars;
    }

    /**
     * Φορτωνει στοιχεια απο το αρχειο που δινετε στην εκφωνηση, το vehicles_with_plates.csv την πρώτη φορα.
     * Οσο αποθηκεύονται νεα αυτοκινητα, κανει load το cars_data.csv, για να μη χανονται οι αλλαγες.
     * @throws Exception σε περιπτωση σφαλματος κατα το διαβασμα του αρχειου
     */
    private void loadFromFile() throws Exception {
        File File1 = new File("cars_data.csv");

        if (File1.exists()) {
            Scanner scanner = new Scanner(File1);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isEmpty()) continue;

                String[] c = line.split(",");

                String id = c[0];
                String plate = c[1];
                String brand = c[2];
                String type = c[3];
                String model = c[4];
                int year = Integer.parseInt(c[5]);
                String color = c[6];
                String status = c[7];

                boolean condition =
                        status.equalsIgnoreCase("Διαθέσιμο") ||
                                status.equalsIgnoreCase("true");

                cars.add(new Car(id, plate, brand, type, model, year, color, condition));
            }

            scanner.close();
            return;
        }

        Scanner scanner = new Scanner(new File("vehicles_with_plates.csv"));

        boolean headerLine = true;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isEmpty()) continue;

            if (headerLine) {
                headerLine = false;
                continue;
            }

            String[] c = line.split(",");

            String id = c[0];
            String plate = c[1];
            String brand = c[2];
            String type = c[3];
            String model = c[4];
            int year = Integer.parseInt(c[5]);
            String color = c[6];
            String status = c[7];

            boolean condition = status.equalsIgnoreCase("Διαθέσιμο") || status.equalsIgnoreCase("true");

            Car car = new Car(id, plate, brand, type, model, year, color, condition);
            cars.add(car);
        }

        scanner.close();
    }


    /**
     * Αποθηκευει τα αυτοκινητα τωρα, στο αρχειο cars_data.csv
     */
    private void saveToFile(){
        try {
            PrintWriter printwriter;
            printwriter = new PrintWriter("cars_data.csv");

            for (Car c : cars) {
                String line = c.getId() + "," + c.getPlate() + "," + c.getBrand() + "," +
                        c.getType() + "," + c.getModel() + "," + c.getYear() + "," +
                        c.getColor() + "," + c.getCondition();

                printwriter.println(line);
            }
            printwriter.close();
        } catch (Exception e) {
            System.out.println("Error saving file");
        }
    }
}