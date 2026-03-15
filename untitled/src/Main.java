import api.Client;
import api.ClientService;
import gui.LoginWindow;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        ClientService clientService = new ClientService();

        if (clientService.getAllClients().isEmpty()) {
            clientService.addClient(new Client(111111111, "Test Client One", "6900000001", "test1@mail.com"));
            clientService.addClient(new Client(222222222, "Test Client Two", "6900000002", "test2@mail.com"));
        }

        SwingUtilities.invokeLater(LoginWindow::new);
    }
}


