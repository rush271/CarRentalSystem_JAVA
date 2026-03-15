package api;

/**
 * Η κλάση Employee αναπααριστα τους υπαλληλους μιας εταιρειας.
 * Οι υπαλληλοι ειναι αυτοι που εχουν προσβαση στην εφαρμογη
 * με μοναδικο username και password
 */
public class Employee {

    private String name;
    private String surname;
    private String username;
    private String email;
    private String password;

    public Employee() {
    }

    /**
     * Δημιουργει νεο υπαλληλο με τα βασικα στοιχεια
     * @param name το ονομα
     * @param surname το επιθετο
     * @param username το username
     * @param email το email
     * @param password ο κωδικος
     */
    public Employee(String name, String surname, String username, String email, String password) {
        this.name = name;
        this.surname = surname;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    /**
     * Επιστρέφει το ονομα
     * @return το ονομα
     */
    public String getName() {
        return name;
    }

    /**
     * Ορίζει νεο ονομα
     * @param name το νεο ονομα
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Επιστρέφει το επιθετο
     * @return το επιθετο
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Οριζει νεο επιθετο
     * @param surname το νεο επιθετο
     */
    public void setSurname(String surname) {
        this.surname = surname;
    }

    /**
     * Επιστρεφει το username
     * @return to username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Ορίζει το νεο username
     * @param username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Επιστρεφει το email
     * @return to email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Οριζει νεο email
     * @param email το νεο email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Επιστρεφει τον κωδικο
     * @return τον κωδικο
     */
    public String getPassword() {
        return password;
    }

    /**
     * Οριζει νεο κωδικο
     * @param password ο νεος κωδικος
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
