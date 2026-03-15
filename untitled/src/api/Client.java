package api;

/**
 * Η κλαση Client αναπαριστά εναν πελατη στο συστημα ενοικιασης
 * περιλαμβάνει τα απαιτουμενα χαρακτηριστικά ενος πελατη
 */
public class Client {
    /**
     * ΑΦΜ ενος πελατη
     */
    private int taxNum;
    /**
     * ονοματεπώνυμο ενος πελατη
     */
    private String fullName;
    /**
     * τηλεφωνο πελατη
     */
    private String phone;
    /**
     * mail πελατη
     */
    private String email;

    public Client() {
    }

    /**
     * ο constructor της κλασης Client παρακατω
     * @param taxNum το αφμ
     * @param fullName το ονοματεπωνυμο
     * @param phone το τηλεφωνο
     * @param email το mail
     */
    public Client(int taxNum, String fullName, String phone, String email) {
        this.taxNum = taxNum;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
    }

    /**
     *
     * @return το ΑΦΜ
     */
    public int getTaxNum() {
        return taxNum;
    }

    /**
     * οριζω νεο ΑΦΜ
     * @param taxNum το νεο αφμ
     */
    public void setTaxNum(int taxNum) {
        this.taxNum = taxNum;
    }

    /**
     *
     * @return το ονομα
     */
    public String getFullName() {
        return fullName;
    }


    /**
     * οριζω νεο ονοματεπωνυμο
     * @param fullName το νεο ονοματεπωνυμο
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     *
     * @return το τηλεφωνο
     */
    public String getPhone() {
        return phone;
    }

    /**
     * οριζω νεο τηλεφωνο
     * @param phone το νεο τηλεφωνο
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     *
     * @return το mail
     */
    public String getEmail() {
        return email;
    }

    /**
     * οριζω νεο mail
     * @param email το νεο mail
     */
    public void setEmail(String email) {
        this.email = email;
    }
}
