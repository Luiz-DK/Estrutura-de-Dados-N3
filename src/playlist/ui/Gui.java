package playlist.ui;

import playlist.dlist.PlaylistException;
import playlist.dlist.Track;
import playlist.player.Player;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Interface gráfica principal do reprodutor. */
public class Gui extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient Player player;
    private final StructurePanel structure = new StructurePanel();
    private final JLabel status = new JLabel("Playlist vazia");

    public Gui(Player player) {
        super("Reprodutor de Mídia");
        this.player = player;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationByPlatform(true);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        status.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        root.add(status, BorderLayout.NORTH);

        JScrollPane structureScroll = new JScrollPane(structure);
        structureScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        root.add(structureScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2, 5, 6, 6));
        addAction(actions, "Adicionar no fim", () -> addTrack(false));
        addAction(actions, "Adicionar no início", () -> addTrack(true));
        addAction(actions, "Próxima", () -> player.next());
        addAction(actions, "Anterior", () -> player.previous());
        addAction(actions, "Tocar por ID", this::selectTrack);
        addAction(actions, "Excluir", this::deleteTrack);
        addAction(actions, "Subir", this::moveUp);
        addAction(actions, "Descer", this::moveDown);
        addAction(actions, "Alternar loop", () -> player.toggleLoop());
        addAction(actions, "Atualizar", this::refresh);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        refresh();
    }

    private void addAction(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> runAction(action));
        panel.add(button);
    }

    private void runAction(Runnable action) {
        try {
            action.run();
            refresh();
        } catch (PlaylistException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addTrack(boolean atHead) {
        JTextField title = new JTextField();
        JTextField artist = new JTextField();
        JTextField seconds = new JTextField();
        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Título:"));
        form.add(title);
        form.add(new JLabel("Artista:"));
        form.add(artist);
        form.add(new JLabel("Duração (segundos):"));
        form.add(seconds);

        if (JOptionPane.showConfirmDialog(this, form, "Adicionar faixa", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        int duration;
        try {
            duration = Integer.parseInt(seconds.getText().trim());
        } catch (NumberFormatException ex) {
            throw new PlaylistException("A duração deve ser um número inteiro válido.");
        }
        player.add(title.getText(), artist.getText(), duration, atHead);
    }

    private void selectTrack() {
        Integer id = askId("ID da faixa:");
        if (id != null) player.select(id);
    }

    private void deleteTrack() {
        Integer id = askId("ID da faixa a excluir:");
        if (id != null) player.delete(id);
    }

    private void moveUp() {
        Integer id = askId("ID da faixa a subir:");
        if (id != null) player.moveUp(id);
    }

    private void moveDown() {
        Integer id = askId("ID da faixa a descer:");
        if (id != null) player.moveDown(id);
    }

    private Integer askId(String prompt) {
        String value = JOptionPane.showInputDialog(this, prompt);
        if (value == null) return null;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new PlaylistException("O ID deve ser um número inteiro válido.");
        }
    }

    private void refresh() {
        structure.update(player.forward(), player.backward(), player.currentId());
        if (player.isEmpty()) {
            status.setText("Playlist vazia | Loop: " + (player.isLoop() ? "ON" : "OFF"));
        } else {
            Track track = player.current();
            status.setText("Tocando: #" + track.getId() + " " + track.getTitle()
                    + " — " + track.getArtist() + " [" + Player.format(track.getSeconds()) + "]"
                    + " | Faixas: " + player.count() + " | Loop: " + (player.isLoop() ? "ON" : "OFF"));
        }
    }
}
