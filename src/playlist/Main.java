package playlist;

import playlist.player.Player;
import playlist.ui.Cli;
import playlist.ui.Gui;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;

/** Abre a interface gráfica (Swing). Use o argumento --cli para o modo terminal. */
public class Main {
    public static void main(String[] args) {
        Player player = new Player();
        boolean cli = args.length > 0 && args[0].equals("--cli");
        if (cli || GraphicsEnvironment.isHeadless()) {
            new Cli(player).run();
        } else {
            SwingUtilities.invokeLater(() -> new Gui(player).setVisible(true));
        }
    }
}
