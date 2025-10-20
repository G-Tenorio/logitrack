package logitrack;

import entities.screens.LoginTela;
import javax.swing.SwingUtilities;

public class LogiTrack {

    public static void main(String[] args) {      
        System.out.println("Iniciando a aplicação LogiTrack...");
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginTela tela = new LoginTela();
                tela.setVisible(true);
            }
        });
    }
}