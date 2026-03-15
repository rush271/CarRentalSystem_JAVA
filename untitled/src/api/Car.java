package api;

/**
 * Η κλαση Car αναπαριστα ενα αυτοκινητο στην εφαρμογη ενοικιασης.
 * Περιεχει ολα τα στοιχεια τα οποια ζηταει η εκφωνηση.
 */


public class Car {

    /** ο μοναδικος κωδικος αυτοκινητου */
    private String id;

    /** η πινακιδα του αυτοκινητου */
    private String plate;

    /** η μαρκα του αυτοκινητου */
    private String brand;

    /** το μοντελο του αυτοκινητου */
    private String model;

    /** ο τυπος του αυτοκινητου */
    private String type;

    /** το χρωμα του αυτοκινητου */
    private String color;

    /** η κατασταση διαθεσιμότητας του αυτοκινητου */
    private boolean condition;

    /** το ετος που δημιουργηθηκε το αυτοκινητο */
    private int year;

    /**
     * ο Constructor της κλάσης Car
     *
     * @param id ο μοναδικος κωδικος αυτοκινητου
     * @param plate η πινακιδα του αυτοκινητου
     * @param brand η μαρκα του αυτοκινητου
     * @param type ο τυπος του αυτοκινητου
     * @param model το μοντελο του αυτοκινητου
     * @param year το ετος που δημιουργηθηκε το αυτοκινητο
     * @param color το χρωμα του αυτοκινητου
     * @param condition η κατασταση διαθεσιμότητας του αυτοκινητου
     */

    public Car(String id, String plate, String brand, String type, String model, int year, String color, boolean condition) {
        this.id = id;
        this.plate = plate;
        this.brand = brand;
        this.model = model;
        this.type = type;
        this.color = color;
        this.condition = condition;
        this.year = year;
    }

    /**
     *
     * @return μοναδικο κωδικο αυτοκινητου
     */
    public String getId(){ return id; }

    /**
     *
     * @return τη πινακιδα
     */
    public String getPlate(){ return plate; }

    /**
     *
     * @return τη μαρκα
     */
    public String getBrand(){ return brand; }

    /**
     *
     * @return το μοντελο
     */
    public String getModel(){ return model; }

    /**
     *
     * @return το τυπο του αυτοκινητου
     */
    public String getType(){ return type; }

    /**
     *
     * @return το χρωμα
     */
    public String getColor(){ return color; }

    /**
     *
     * @return false αν ειναι ενοικιασμενο, true αν οχι
     */
    public boolean getCondition(){ return condition; }

    /**
     *
     * @return το ετος κατασκευης
     */
    public int getYear(){ return year; }



    /**
     * Θετω νεο μοναδικο κωδικο αυτοκινητου
     * @param id ο νεος κωδικος
     */
    public void setId(String id){
        this.id = id;
    }

    /**
     * θετω νεα πινακίδα στο αυτοκινητο
     * @param plate η νεα πινακιδα
     */
    public void setPlate(String plate){
        this.plate = plate;
    }

    /**
     * θετω νεα μάρκα στο αυτοκινητο
     * @param brand η νεα μαρκα
     */
    public void setBrand(String brand){
        this.brand = brand;
    }

    /**
     * θετω νεο μοντελο στο αυτοκινητο
     * @param model το νεο μοντελο
     */
    public void setModel(String model){
        this.model = model;
    }

    /**
     * θετω νεο τυπο στο αυτοκινητο
     * @param type ο νεος τυπος
     */
    public void setType(String type){
        this.type = type;
    }

    /**
     * θετω νεο χρωμα για το αυτοκινητο
     * @param color το νεο χρωμα του αυτοκινητο
     */
    public void setColor(String color){
        this.color = color;
    }

    /**
     * θετω την νεα κατασταση διαθεσιμότητας του αυτοκινητου
     * @param condition false αν ειναι ενοικιασμενο, true αν οχι
     */
    public void setCondition(boolean condition) {
        this.condition = condition;
    }

    /**
     * θετω το νεο ετος κατασκευης του αυτοκινητου
     * @param year το νεο ετος
     */
    public void setYear(int year) {
        this.year = year;
    }

}