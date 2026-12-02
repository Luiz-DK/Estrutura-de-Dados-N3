package playlist.ui;

import playlist.dlist.PlaylistException;
import playlist.dlist.Track;
import playlist.player.Player;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.UIManager;

/** Interface gráfica desktop (Java Swing) do reprodutor de mídia. */
public class Gui extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color OK_COLOR = new Color(0, 120, 0);
    private static final Color ERR_COLOR = new Color(180, 0, 0);

    private final Player player;
    private final DefaultListModel<Track> model = new DefaultListModel<>();
    private final JList<Track> list = new JList<>(model);
    private final StructurePanel structure = new StructurePanel();
    private final JLabel nowPlaying = new JLabel();
    private final JLabel countLabel = new JLabel();
    private final JLabel status = new JLabel(" ");
    private final JCheckBox loopBox = new JCheckBox("Loop (repetir playlist)");

    public Gui(Player player) {
        super("Reprodutor de Mídia — Lista Duplamente Encadeada");
        this.player = player;
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // mantém o visual padrão
        }
        buildUi();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        refresh(0);
    }

    // ------------------------------------------------------------------ layout

    private void buildUi() {
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // topo: faixa atual + contagem
        nowPlaying.setFont(nowPlaying.getFont().deriveFont(Font.BOLD, 18f));
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createTitledBorder("Tocando agora"));
        top.add(nowPlaying, BorderLayout.CENTER);
        top.add(countLabel, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // centro: lista + visualização da estrutura
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new TrackRenderer());
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) guard(() -> play());
            }
        });
        JScrollPane listScroll = new JScrollPane(list);
        listScroll.setBorder(BorderFactory.createTitledBorder("Playlist (duplo clique para tocar)"));

        JScrollPane structScroll = new JScrollPane(structure,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        structScroll.setBorder(BorderFactory.createTitledBorder("Estrutura: nós encadeados (setas next → e prev ←)"));
        structScroll.setPreferredSize(new Dimension(300, 250));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, listScroll, structScroll);
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);

        // direita: botões
        add(buildButtons(), BorderLayout.EAST);

        // rodapé: mensagens de confirmação/erro
        status.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        add(status, BorderLayout.SOUTH);
    }

    private JPanel buildButtons() {
        JPanel play = new JPanel(new GridLayout(0, 1, 6, 6));
        play.setBorder(BorderFactory.createTitledBorder("Reprodução"));
        play.add(button("« Anterior", () -> go(false)));
        play.add(button("Próxima »", () -> go(true)));
        play.add(button("Tocar selecionada", this::play));
        loopBox.addActionListener(e -> {
            player.toggleLoop();
            say("Loop " + (player.isLoop() ? "ligado." : "desligado."), true);
        });
        play.add(loopBox);

        JPanel edit = new JPanel(new GridLayout(0, 1, 6, 6));
        edit.setBorder(BorderFactory.createTitledBorder("Playlist"));
        edit.add(button("Adicionar no fim", () -> add(false)));
        edit.add(button("Adicionar no início", () -> add(true)));
        edit.add(button("Subir faixa", () -> move(true)));
        edit.add(button("Descer faixa", () -> move(false)));
        edit.add(button("Excluir faixa", this::delete));

        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(play);
        col.add(Box.createVerticalStrut(8));
        col.add(edit);
        col.add(Box.createVerticalGlue());
        col.setPreferredSize(new Dimension(190, 400));
        return col;
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> guard(action));
        return b;
    }

    // ----------------------------------------------------------------- ações

    /** Executa uma ação; erros de regra viram mensagem vermelha, nunca exceção. */
    private void guard(Runnable action) {
        try {
            action.run();
        } catch (PlaylistException ex) {
            say(ex.getMessage(), false);
        }
    }

    private Track selected() {
        Track t = list.getSelectedValue();
        if (t == null) throw new PlaylistException("Selecione uma faixa na lista primeiro.");
        return t;
    }

    private void go(boolean forward) {
        Track t = forward ? player.next() : player.previous();
        refresh(t.getId());
        say("Tocando: " + t.getTitle() + " — " + t.getArtist(), true);
    }

    private void play() {
        Track t = player.select(selected().getId());
        refresh(t.getId());
        say("Tocando: " + t.getTitle() + " — " + t.getArtist(), true);
    }

    private void move(boolean up) {
        int id = selected().getId();
        if (up) player.moveUp(id); else player.moveDown(id);
        refresh(id);
        say("Faixa movida para " + (up ? "cima." : "baixo."), true);
    }

    private void delete() {
        Track t = selected();
        int r = JOptionPane.showConfirmDialog(this,
                "Excluir \"" + t.getTitle() + "\" da playlist?", "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        player.delete(t.getId());
        refresh(player.currentId());
        say("Faixa excluída.", true);
    }

    private void add(boolean atHead) {
        JTextField title = new JTextField(22);
        JTextField artist = new JTextField(22);
        JSpinner min = new JSpinner(new SpinnerNumberModel(3, 0, 999, 1));
        JSpinner sec = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Título:"));
        form.add(title);
        form.add(new JLabel("Artista:"));
        form.add(artist);
        form.add(new JLabel("Duração (min):"));
        form.add(min);
        form.add(new JLabel("Duração (seg):"));
        form.add(sec);

        while (true) {
            int r = JOptionPane.showConfirmDialog(this, form,
                    atHead ? "Adicionar no início" : "Adicionar no fim",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;
            try {
                int total = (Integer) min.getValue() * 60 + (Integer) sec.getValue();
                int id = player.add(title.getText(), artist.getText(), total, atHead);
                refresh(id);
                say("Faixa #" + id + " adicionada " + (atHead ? "no início." : "no fim."), true);
                return;
            } catch (PlaylistException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ------------------------------------------------------------ atualização

    private void say(String msg, boolean ok) {
        status.setForeground(ok ? OK_COLOR : ERR_COLOR);
        status.setText((ok ? "OK: " : "ERRO: ") + msg);
    }

    /** Redesenha lista, estrutura e cabeçalho; seleciona a faixa de id dado (se existir). */
    public void refresh(int selectId) {
        model.clear();
        List<Track> tracks = player.forward();
        int selIndex = -1;
        for (int i = 0; i < tracks.size(); i++) {
            model.addElement(tracks.get(i));
            if (tracks.get(i).getId() == selectId) selIndex = i;
        }
        if (selIndex >= 0) list.setSelectedIndex(selIndex);

        structure.update(tracks, player.backward(), player.currentId());
        loopBox.setSelected(player.isLoop());
        countLabel.setText("Faixas: " + player.count() + "   ");
        if (player.isEmpty()) {
            nowPlaying.setText("(playlist vazia)");
        } else {
            Track t = player.current();
            nowPlaying.setText(t.getTitle() + " — " + t.getArtist()
                    + "  [" + Player.format(t.getSeconds()) + "]");
        }
    }

    /** Item da lista: marca a faixa atual com ▶ e fundo amarelo. */
    private class TrackRenderer extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                      boolean isSelected, boolean hasFocus) {
            super.getListCellRendererComponent(l, value, index, isSelected, hasFocus);
            Track t = (Track) value;
            boolean cur = t.getId() == player.currentId();
            setText((cur ? "▶  " : "     ") + (index + 1) + ". " + t.getTitle() + " — "
                    + t.getArtist() + "   [" + Player.format(t.getSeconds()) + "]   (#" + t.getId() + ")");
            setFont(getFont().deriveFont(cur ? Font.BOLD : Font.PLAIN));
            if (cur && !isSelected) setBackground(new Color(255, 240, 180));
            setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            return this;
        }
    }
}
