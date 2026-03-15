package api;

/**
 * Η κλαση Rental αναπαριστα μια ενοικιαση αυτοκινητου στο συστημα
 * Η οποια ενοικιαση περιλαμβανει πληροφοριες για το αυτοκινητο που ενοικιαζεται,
 * δηλαδη το μοναδικο κωδικο ενοικιασης του, την ημερομηνια εναρξης και επιστροφης του,
 * τον υπαλληλο που πραγματοποιει την ενοικιαση καθως και τον πελατη
 */
public class Rental {

    /** ο μοναδικος κωδικος ενοικιασης */
    private String rentalCode;

    /** το αυτοκινητο που ενοικιαζεται */
    private Car car;

    /** ο πελατης που ενοικιαζεται το αυτοκινητο */
    private Client client;

    /** η ημερομηνια εναρξης της ενοικιασης */
    private String startDate;

    /** η ημερομηνια επιστροφης της ενοικιασης */
    private String endDate;

    /** ο υπαλληλος που πραγματοποιει την ενοικιαση */
    private Employee employee;

    /**
     * Constructor της κλασης Rental
     *
     * @param rentalCode ο μοναδικος κωδικος ενοικιασης
     * @param car το αυτοκινητο που ενοικιαζεται
     * @param client ο πελατης που κανει την ενοικιαση
     * @param startDate ημερομηνια εναρξης ενοικιασης
     * @param endDate ημερομηνια ληξης ενοικιασης
     * @param employee υπαλληλος που πραγματοποιει την ενοικιαση
     */
    public Rental(String rentalCode, Car car, Client client, String startDate, String endDate, Employee employee) {
        this.rentalCode = rentalCode;
        this.car = car;
        this.client = client;
        this.startDate = startDate;
        this.endDate = endDate;
        this.employee = employee;
    }

    /**
     * @return το μοναδικο κωδικο ενοικιασης
     */
    public String getRentalCode() { return rentalCode; }

    /**
     * @return το αυτοκινητο
     */
    public Car getCar() { return car; }

    /**
     * @return το πελατη
     */
    public Client getClient() { return client; }

    /**
     * @return την ημερομηνια εναρξης
     */
    public String getStartDate() { return startDate; }

    /**
     * @return την ημερομηνια ληξης
     */
    public String getEndDate() { return endDate; }

    /**
     * @return τον υπαλληλο
     */
    public Employee getEmployee()  { return employee; }

    /**
     * Θετει νεο μοναδικο κωδικο ενοικιασης
     * @param rentalCode ο νεος κωδικος
     */
    public void setRentalCode(String rentalCode) { this.rentalCode = rentalCode; }

    /**
     * θετει νεο αυτοκινητο στην ενοικιαση
     * @param car το νεο αυτοκινητο
     */
    public void setCar(Car car) { this.car = car; }

    /**
     * Θετει νεο πελατη στην ενοικιαση
     * @param client ο πελατης
     */
    public void setClient(Client client) { this.client = client; }

    /**
     * θετει την νεα ημερομηνια εναρξης ενοικιασης
     * @param startDate η ημερομηνια εναρξης
     */
    public void setStartDate(String startDate) { this.startDate = startDate; }

    /**
     * θετει την νεα ημερομηνια επιστροφης
     * @param endDate η ημερομηνια επιστροφης
     */
    public void setEndDate(String endDate) { this.endDate = endDate; }

    /**
     * θετει τον νεο υπαλληλο
     * @param employee ο υπαλληλος
     */
    public void setEmployee(Employee employee) { this.employee = employee; }

}
