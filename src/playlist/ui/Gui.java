package playlist.ui;

import playlist.dlist.PlaylistException;
import playlist.dlist.Track;
import playlist.player.Player;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Janela principal do Reprodutor de Mídia (Swing, tema escuro/claro, layout de app de música).
 *
 * Toda a interface fica em {@link PlayerPanel}; esta classe só cria a janela.
 * A playlist é gerenciada pelo Player, que usa a Lista Duplamente Encadeada manual.
 *
 * Executar: java -cp out playlist.Main   (ou java -cp out playlist.ui.Gui)
 */
public class Gui extends JFrame {
    private static final long serialVersionUID = 1L;

    public Gui(Player player) {
        super("DList Player — Lista Duplamente Encadeada");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);
        // O painel cria a barra de menus e a entrega à janela (e de novo a cada troca de tema).
        setContentPane(new PlayerPanel(player, bar -> {
            setJMenuBar(bar);
            getRootPane().revalidate();
            getRootPane().repaint();
        }));
    }

    /** Aplica o Look & Feel, carrega faixas de exemplo e abre a janela. Chamar na EDT. */
    public static void launch(Player player) {
        try {
            // O L&F multiplataforma respeita as cores customizadas (inclusive no macOS).
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }

        // Faixas de demonstração (remova se quiser começar com a playlist vazia).
        if (player.isEmpty()) {
            player.add("Midnight Drive", "Neon Waves", 215, false);
            player.add("Blue Horizon", "Aurora Lane", 187, false);
            player.add("Lofi Study Session", "Chill Beats", 243, false);
            player.add("Sunset Boulevard", "Golden Hour", 198, false);
            player.add("Paper Planes", "Violet Sky", 176, false);
        }
        new Gui(player).setVisible(true);
    }

    /** Também dá para executar a GUI direto: java -cp out playlist.ui.Gui */
    public static void main(String[] args) {
        // Toda criação de componentes Swing deve ocorrer na Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> launch(new Player()));
    }
}

/**
 * Conteúdo da janela, no estilo de um app de música moderno:
 * <ul>
 *   <li>Sidebar à esquerda: logo, navegação (Início, Biblioteca, Estrutura) e tema;</li>
 *   <li>Topo: busca e botão "Adicionar";</li>
 *   <li>Centro: três telas (CardLayout) — Início (tocando agora), Biblioteca (grade de capas)
 *       e Estrutura (visualização dos nós encadeados);</li>
 *   <li>Rodapé: player com capa, controles, progresso, volume e barra de status.</li>
 * </ul>
 * A reprodução é SIMULADA com um javax.swing.Timer (1 tick = 1 segundo).
 */
class PlayerPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    // =====================================================================
    //  TEMAS
    // =====================================================================
    /** Conjunto de cores de um tema. */
    private static final class Theme {
        static final Theme DARK = new Theme("Escuro",
                0x0E1013, 0x0A0B0E, 0x13151A, 0x181B21, 0x22262E, 0x242932, 0x333945,
                0x6C63FF, 0x22C55E, 0xF1F3F5, 0x8D95A3, 0x363C47, 0x252A33,
                0x1E222A, 0x4A5262, 0x2A2560, 0x7C6BFF, 0x9AA3B2, 0x4ADE80, 0xF87171);
        static final Theme LIGHT = new Theme("Claro",
                0xF3F4F9, 0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0xEEF0F7, 0xE9EBF1, 0xDADDE6,
                0x5B4DF0, 0x16A34A, 0x161922, 0x6B7280, 0xD5D9E2, 0xE3E6EC,
                0xF4F5FA, 0xA3AAB8, 0xE6E3FF, 0x5B4DF0, 0x4B5563, 0x15803D, 0xDC2626);

        final String name;
        final Color bg, side, panel, card, cardHover, btn, btnHover, accent, accentOn, text, dim,
                track, border, nodeFill, nodeBorder, curFill, curBorder, arrow, ok, err;

        Theme(String name, int bg, int side, int panel, int card, int cardHover, int btn, int btnHover,
              int accent, int accentOn, int text, int dim, int track, int border,
              int nodeFill, int nodeBorder, int curFill, int curBorder, int arrow, int ok, int err) {
            this.name = name;
            this.bg = new Color(bg); this.side = new Color(side); this.panel = new Color(panel);
            this.card = new Color(card); this.cardHover = new Color(cardHover);
            this.btn = new Color(btn); this.btnHover = new Color(btnHover);
            this.accent = new Color(accent); this.accentOn = new Color(accentOn);
            this.text = new Color(text); this.dim = new Color(dim);
            this.track = new Color(track); this.border = new Color(border);
            this.nodeFill = new Color(nodeFill); this.nodeBorder = new Color(nodeBorder);
            this.curFill = new Color(curFill); this.curBorder = new Color(curBorder);
            this.arrow = new Color(arrow); this.ok = new Color(ok); this.err = new Color(err);
        }
    }

    // =====================================================================
    //  ESTADO
    // =====================================================================
    private final transient Player player;
    private final transient Consumer<JMenuBar> menuHost;
    private final Timer ticker;                 // simula a passagem do tempo
    private final DefaultListModel<Track> listModel = new DefaultListModel<>();

    private Theme th;
    private String view = "library";            // tela atual: home | library | structure
    private String searchText = "";             // filtro da busca
    private boolean playing = false;
    private int elapsed = 0;                    // segundos tocados da faixa atual
    private boolean mute = false;
    private int volumeLevel = 70;
    private int volumeBeforeMute = 70;
    private boolean updatingUi = false;         // evita laço entre setValue() e ChangeListener
    private boolean followCurrent = false;      // seleção da grade deve seguir a faixa atual
    private String statusMsg = "Pronto.";
    private boolean statusErr = false;

    // Componentes (recriados a cada troca de tema)
    private final CardLayout cards = new CardLayout();
    private JPanel views;
    private NavButton navHome, navLib, navStruct;
    private RoundTextField search;
    private JLabel lblLibSub, lblInfo, lblElapsed, lblTotal, lblMsg;
    private JLabel lblHeroState, lblHeroTitle, lblHeroArtist, lblHeroInfo, lblUpNext;
    private JLabel lblPTitle, lblPArtist, lblSideName, lblSideSub;
    private JSlider progress, volume;
    private JButton btnPlay, btnStop, btnPrev, btnNext, btnBack, btnFwd, btnMute, btnLoop, btnTheme, btnAdd;
    private JButton btnPlaySel, btnUp, btnDown, btnDel;
    private JList<Track> listView;
    private CoverArt heroCover, miniCover, sideCover;
    private HeroCard heroCard;
    private StructurePanel structure;

    PlayerPanel(Player player, Consumer<JMenuBar> menuHost) {
        super(new BorderLayout());
        this.player = player;
        this.menuHost = menuHost;
        this.ticker = new Timer(1000, e -> tick());
        setDark(true);
    }

    /** Troca o tema e reconstrói a interface mantendo o estado do player. */
    void setDark(boolean dark) {
        th = dark ? Theme.DARK : Theme.LIGHT;
        applyUiDefaults();
        rebuild();
        refreshAll();
    }

    private boolean isDark() { return th == Theme.DARK; }

    /** Cores globais do Swing para diálogos (JOptionPane, JFileChooser) e menus. */
    private void applyUiDefaults() {
        UIManager.put("OptionPane.background", th.panel);
        UIManager.put("Panel.background", th.panel);
        UIManager.put("OptionPane.messageForeground", th.text);
        UIManager.put("Label.foreground", th.text);
        UIManager.put("TextField.background", th.card);
        UIManager.put("TextField.foreground", th.text);
        UIManager.put("TextField.caretForeground", th.text);
        UIManager.put("ToolTip.background", th.btn);
        UIManager.put("ToolTip.foreground", th.text);
        UIManager.put("MenuItem.selectionBackground", th.accent);
        UIManager.put("MenuItem.selectionForeground", Color.WHITE);
        UIManager.put("Menu.selectionBackground", th.accent);
        UIManager.put("Menu.selectionForeground", Color.WHITE);
    }

    // =====================================================================
    //  CONSTRUÇÃO DA INTERFACE
    // =====================================================================
    private void rebuild() {
        removeAll();
        setBackground(th.bg);
        createComponents();
        wireEvents();
        menuHost.accept(buildMenuBar());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(th.bg);
        top.add(buildSidebar(), BorderLayout.WEST);     // navegação
        top.add(buildMain(), BorderLayout.CENTER);      // busca + telas
        add(top, BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);         // player + status
        cards.show(views, view);
        revalidate();
        repaint();
    }

    private void createComponents() {
        views = new JPanel(cards);
        views.setOpaque(false);

        navHome = new NavButton("Início", "home");
        navLib = new NavButton("Biblioteca", "library");
        navStruct = new NavButton("Estrutura (nós)", "structure");

        search = new RoundTextField("Buscar músicas ou artistas…");
        search.setText(searchText);

        lblLibSub = label(" ", 13, Font.PLAIN, th.dim);
        lblInfo = label(" ", 12, Font.PLAIN, th.dim);
        lblElapsed = label("00:00", 12, Font.PLAIN, th.dim);
        lblTotal = label("00:00", 12, Font.PLAIN, th.dim);
        lblMsg = label(" ", 12, Font.BOLD, th.ok);

        lblHeroState = label(" ", 12, Font.BOLD, th.accent);
        lblHeroTitle = label(" ", 38, Font.BOLD, th.text);
        lblHeroArtist = label(" ", 18, Font.PLAIN, th.dim);
        lblHeroInfo = label(" ", 13, Font.PLAIN, th.dim);
        lblUpNext = label(" ", 14, Font.PLAIN, th.text);
        lblPTitle = label(" ", 14, Font.BOLD, th.text);
        lblPArtist = label(" ", 12, Font.PLAIN, th.dim);
        lblSideName = label("Minha playlist", 13, Font.BOLD, th.text);
        lblSideSub = label(" ", 12, Font.PLAIN, th.dim);

        heroCover = new CoverArt(220, 28, false);
        miniCover = new CoverArt(56, 12, false);
        sideCover = new CoverArt(44, 10, true);
        structure = new StructurePanel();

        progress = new JSlider(0, 1, 0);
        progress.setUI(new ModernSliderUI(progress, th.accent, th.track));
        progress.setOpaque(false);
        progress.setFocusable(false);
        volume = new JSlider(0, 100, volumeLevel);
        volume.setUI(new ModernSliderUI(volume, th.accent, th.track));
        volume.setOpaque(false);
        volume.setFocusable(false);
        volume.setPreferredSize(new Dimension(110, 24));

        btnPlay = new RoundButton("►", th.accent, th.accent.brighter(), Color.WHITE, 46);
        btnPlay.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        btnPlay.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        btnPlay.setPreferredSize(new Dimension(46, 46));
        btnPlay.setToolTipText("Reproduzir / Pausar");
        btnStop = flat("■", "Parar");
        btnPrev = flat("◄◄", "Faixa anterior (prev)");
        btnNext = flat("►►", "Próxima faixa (next)");
        btnBack = flat("-10s", "Retroceder 10 segundos");
        btnFwd = flat("+10s", "Avançar 10 segundos");
        btnMute = flat(mute ? "Mudo" : "Som", "Ligar / desligar o mudo");
        btnLoop = flat("Loop: OFF", "Ligar / desligar o loop da playlist");
        btnTheme = button("Tema: " + th.name, "Alternar entre tema escuro e claro (Ctrl+T)", null);
        btnAdd = button("+  Adicionar", "Adicionar faixas à playlist", th.accent);
        btnPlaySel = button("►  Tocar", "Toca a faixa selecionada", th.accent);
        btnUp = button("Subir", "Move a faixa selecionada para cima", null);
        btnDown = button("Descer", "Move a faixa selecionada para baixo", null);
        btnDel = button("Excluir", "Remove a faixa selecionada", null);

        listView = new JList<>(listModel);
        listView.setOpaque(false);
        listView.setBackground(th.bg);
        listView.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listView.setLayoutOrientation(JList.HORIZONTAL_WRAP);   // grade que quebra linha sozinha
        listView.setVisibleRowCount(-1);
        listView.setFixedCellWidth(TrackCard.CW);
        listView.setFixedCellHeight(TrackCard.CH);
        listView.setCellRenderer(new TrackCard());
    }

    /** Barra de menus: Arquivo e Exibir (tema). */
    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(th.panel);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, th.border));

        JMenu file = menu("Arquivo");
        file.add(item("Adicionar faixa no fim...", e -> addTrackDialog(false)));
        file.add(item("Adicionar faixa no início...", e -> addTrackDialog(true)));
        file.add(item("Abrir arquivos de mídia...", e -> openFiles()));
        file.addSeparator();
        file.add(item("Sair", e -> System.exit(0)));

        JMenu viewMenu = menu("Exibir");
        viewMenu.add(item("Tema escuro", e -> SwingUtilities.invokeLater(() -> setDark(true))));
        viewMenu.add(item("Tema claro", e -> SwingUtilities.invokeLater(() -> setDark(false))));
        viewMenu.addSeparator();
        JMenuItem toggle = item("Alternar tema",
                e -> SwingUtilities.invokeLater(() -> setDark(!isDark())));
        int mask = InputEvent.CTRL_DOWN_MASK;
        try {
            mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx(); // Cmd no macOS
        } catch (HeadlessException ignored) { /* sem tela: mantém Ctrl */ }
        toggle.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, mask));
        viewMenu.add(toggle);

        bar.add(file);
        bar.add(viewMenu);
        return bar;
    }

    private JMenu menu(String text) {
        JMenu m = new JMenu(text);
        m.setOpaque(true);
        m.setBackground(th.panel);
        m.setForeground(th.text);
        m.getPopupMenu().setBackground(th.panel);
        m.getPopupMenu().setBorder(BorderFactory.createLineBorder(th.border));
        return m;
    }

    private JMenuItem item(String text, ActionListener action) {
        JMenuItem it = new JMenuItem(text);
        it.setOpaque(true);
        it.setBackground(th.panel);
        it.setForeground(th.text);
        it.addActionListener(action);
        return it;
    }

    /** Sidebar: logo, navegação, mini playlist e botão de tema. */
    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(th.side);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, th.border),
                BorderFactory.createEmptyBorder(18, 14, 16, 14)));
        side.setPreferredSize(new Dimension(224, 0));

        // logo
        JPanel logo = new JPanel(new BorderLayout(10, 0));
        logo.setOpaque(false);
        CoverArt logoArt = new CoverArt(34, 9, true);
        logo.add(logoArt, BorderLayout.WEST);
        logo.add(label("DList Player", 18, Font.BOLD, th.text), BorderLayout.CENTER);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        side.add(logo);
        side.add(Box.createVerticalStrut(22));

        for (NavButton b : new NavButton[]{navHome, navLib, navStruct}) {
            b.setAlignmentX(LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }

        side.add(Box.createVerticalStrut(18));
        JLabel sec = label("PLAYLIST", 11, Font.BOLD, th.dim);
        sec.setAlignmentX(LEFT_ALIGNMENT);
        sec.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        side.add(sec);
        side.add(Box.createVerticalStrut(8));

        JPanel mini = new JPanel(new BorderLayout(10, 0));
        mini.setOpaque(false);
        mini.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        JPanel txt = new JPanel(new GridLayout(2, 1));
        txt.setOpaque(false);
        txt.add(lblSideName);
        txt.add(lblSideSub);
        mini.add(sideCover, BorderLayout.WEST);
        mini.add(txt, BorderLayout.CENTER);
        mini.setAlignmentX(LEFT_ALIGNMENT);
        mini.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        mini.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mini.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { showView("library"); }
        });
        side.add(mini);

        side.add(Box.createVerticalGlue());
        btnTheme.setAlignmentX(LEFT_ALIGNMENT);
        btnTheme.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        side.add(btnTheme);
        return side;
    }

    /** Área principal: barra de busca no topo e as três telas. */
    private JComponent buildMain() {
        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setBackground(th.bg);
        main.setBorder(BorderFactory.createEmptyBorder(16, 26, 8, 26));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setOpaque(false);
        searchWrap.setPreferredSize(new Dimension(420, 40));
        searchWrap.add(search, BorderLayout.CENTER);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(searchWrap);
        top.add(left, BorderLayout.CENTER);
        btnAdd.setPreferredSize(new Dimension(130, 40));
        top.add(btnAdd, BorderLayout.EAST);
        main.add(top, BorderLayout.NORTH);

        views.add(buildHomeView(), "home");
        views.add(buildLibraryView(), "library");
        views.add(buildStructureView(), "structure");
        main.add(views, BorderLayout.CENTER);
        return main;
    }

    /** Início: "tocando agora" em destaque e as próximas faixas. */
    private JComponent buildHomeView() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);

        heroCard = new HeroCard(new BorderLayout(26, 0));
        heroCard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        heroCard.add(heroCover, BorderLayout.WEST);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        for (JLabel l : new JLabel[]{lblHeroState, lblHeroTitle, lblHeroArtist, lblHeroInfo}) {
            l.setAlignmentX(LEFT_ALIGNMENT);
        }
        text.add(Box.createVerticalGlue());
        text.add(lblHeroState);
        text.add(Box.createVerticalStrut(8));
        text.add(lblHeroTitle);
        text.add(Box.createVerticalStrut(6));
        text.add(lblHeroArtist);
        text.add(Box.createVerticalStrut(14));
        text.add(lblHeroInfo);
        text.add(Box.createVerticalGlue());
        heroCard.add(text, BorderLayout.CENTER);
        p.add(heroCard, BorderLayout.NORTH);

        Card next = new Card(new BorderLayout(0, 10));
        next.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        next.add(label("A seguir", 17, Font.BOLD, th.text), BorderLayout.NORTH);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(lblUpNext, BorderLayout.NORTH);
        next.add(holder, BorderLayout.CENTER);
        p.add(next, BorderLayout.CENTER);
        return p;
    }

    /** Biblioteca: título, ações e a grade de capas (JList com layout em linhas). */
    private JComponent buildLibraryView() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel title = label("Sua biblioteca", 30, Font.BOLD, th.text);
        title.setAlignmentX(LEFT_ALIGNMENT);
        lblLibSub.setAlignmentX(LEFT_ALIGNMENT);
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tools.setOpaque(false);
        tools.setAlignmentX(LEFT_ALIGNMENT);
        tools.setBorder(BorderFactory.createEmptyBorder(0, -8, 0, 0));
        btnPlaySel.setPreferredSize(new Dimension(104, 36));
        for (JButton b : new JButton[]{btnUp, btnDown, btnDel}) b.setPreferredSize(new Dimension(84, 36));
        tools.add(btnPlaySel);
        tools.add(btnUp);
        tools.add(btnDown);
        tools.add(btnDel);
        head.add(title);
        head.add(Box.createVerticalStrut(2));
        head.add(lblLibSub);
        head.add(Box.createVerticalStrut(12));
        head.add(tools);
        p.add(head, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(listView,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        styleScroll(sp, th.bg);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    /** Estrutura: nós encadeados com head, tail, nil e setas next/prev nos dois sentidos. */
    private JComponent buildStructureView() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel title = label("Estrutura da lista", 30, Font.BOLD, th.text);
        title.setAlignmentX(LEFT_ALIGNMENT);
        lblInfo.setAlignmentX(LEFT_ALIGNMENT);
        head.add(title);
        head.add(Box.createVerticalStrut(2));
        head.add(lblInfo);
        p.add(head, BorderLayout.NORTH);

        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        card.add(label("Nós encadeados   (→ next    ← prev)", 14, Font.BOLD, th.text), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(structure,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        styleScroll(sp, th.card);
        card.add(sp, BorderLayout.CENTER);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    /** Rodapé: player (capa + controles + volume) e barra de status. */
    private JComponent buildBottom() {
        JPanel bar = new JPanel(new GridBagLayout());
        bar.setBackground(th.panel);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, th.border),
                BorderFactory.createEmptyBorder(10, 20, 6, 20)));

        // esquerda: capa mini + título/artista
        JPanel left = new JPanel(new BorderLayout(12, 0));
        left.setOpaque(false);
        JPanel lt = new JPanel(new GridLayout(2, 1));
        lt.setOpaque(false);
        lt.add(lblPTitle);
        lt.add(lblPArtist);
        left.add(miniCover, BorderLayout.WEST);
        left.add(lt, BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(300, 58));

        // centro: botões + progresso
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        buttons.setOpaque(false);
        buttons.add(btnPrev);
        buttons.add(btnBack);
        buttons.add(btnPlay);
        buttons.add(btnFwd);
        buttons.add(btnNext);
        buttons.add(btnStop);
        JPanel prog = new JPanel(new BorderLayout(10, 0));
        prog.setOpaque(false);
        prog.add(lblElapsed, BorderLayout.WEST);
        prog.add(progress, BorderLayout.CENTER);
        prog.add(lblTotal, BorderLayout.EAST);
        JPanel center = new JPanel(new BorderLayout(0, 4));
        center.setOpaque(false);
        center.add(buttons, BorderLayout.CENTER);
        center.add(prog, BorderLayout.SOUTH);
        center.setPreferredSize(new Dimension(520, 70));

        // direita: loop, mudo, volume
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        right.setOpaque(false);
        right.add(btnLoop);
        right.add(btnMute);
        right.add(volume);
        right.setPreferredSize(new Dimension(300, 58));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0; c.weightx = 0.28; bar.add(left, c);
        c.gridx = 1; c.weightx = 0.44; bar.add(center, c);
        c.gridx = 2; c.weightx = 0.28; bar.add(right, c);

        JPanel statusStrip = new JPanel(new BorderLayout());
        statusStrip.setBackground(th.side);
        statusStrip.setBorder(BorderFactory.createEmptyBorder(4, 20, 4, 20));
        statusStrip.add(lblMsg, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.add(bar, BorderLayout.CENTER);
        south.add(statusStrip, BorderLayout.SOUTH);
        return south;
    }

    // =====================================================================
    //  EVENTOS (como ligar cliques e mudanças aos componentes)
    // =====================================================================
    private void wireEvents() {
        // Cada botão recebe um ActionListener (lambda). Ex.: clique em Play chama togglePlay().
        btnPlay.addActionListener(e -> togglePlay());
        btnStop.addActionListener(e -> stopPlayback());
        btnNext.addActionListener(e -> skip(true));
        btnPrev.addActionListener(e -> skip(false));
        btnBack.addActionListener(e -> seek(elapsed - 10));
        btnFwd.addActionListener(e -> seek(elapsed + 10));
        btnMute.addActionListener(e -> toggleMute());
        btnLoop.addActionListener(e -> {
            player.toggleLoop();
            setStatus("Loop " + (player.isLoop() ? "ligado." : "desligado."), false);
            refreshAll();
        });
        // Troca de tema reconstrói os componentes; adiar evita remover o botão durante o próprio clique.
        btnTheme.addActionListener(e -> SwingUtilities.invokeLater(() -> setDark(!isDark())));

        btnAdd.addActionListener(e -> showAddMenu());
        btnPlaySel.addActionListener(e -> playSelected());
        btnUp.addActionListener(e -> withSelected(id -> {
            player.moveUp(id);
            setStatus("Faixa movida para cima.", false);
        }));
        btnDown.addActionListener(e -> withSelected(id -> {
            player.moveDown(id);
            setStatus("Faixa movida para baixo.", false);
        }));
        btnDel.addActionListener(e -> withSelected(this::deleteTrack));

        // Busca: filtra a grade da biblioteca enquanto o usuário digita
        search.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                searchText = search.getText();
                if (!searchText.trim().isEmpty() && !"library".equals(view)) showView("library");
                refreshList();
                lblLibSub.setText(librarySubtitle());
            }
            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }
        });

        // JSlider de progresso: só reage quando o usuário arrasta (não quando o timer atualiza)
        progress.addChangeListener(e -> {
            if (!updatingUi && !player.isEmpty()) {
                elapsed = progress.getValue();
                updateTime();
            }
        });

        volume.addChangeListener(e -> {
            if (!updatingUi) {
                volumeLevel = volume.getValue();
                mute = volumeLevel == 0;
                btnMute.setText(mute ? "Mudo" : "Som");
                applyVolume();
            }
        });

        // Duplo clique em um card toca a faixa (Player.select -> find(id) na lista encadeada)
        listView.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) playSelected();
            }
        });
    }

    private void showAddMenu() {
        JPopupMenu pm = new JPopupMenu();
        pm.setBackground(th.panel);
        pm.setBorder(BorderFactory.createLineBorder(th.border));
        pm.add(item("Inserir no fim (insertTail)...", e -> addTrackDialog(false)));
        pm.add(item("Inserir no início (insertHead)...", e -> addTrackDialog(true)));
        pm.addSeparator();
        pm.add(item("Abrir arquivos de mídia...", e -> openFiles()));
        pm.show(btnAdd, 0, btnAdd.getHeight() + 4);
    }

    /** Troca a tela exibida (Início / Biblioteca / Estrutura). */
    void showView(String key) {
        view = key;
        cards.show(views, key);
        for (NavButton b : new NavButton[]{navHome, navLib, navStruct}) b.repaint();
        if ("structure".equals(key)) SwingUtilities.invokeLater(() -> structure.refreshStructure());
    }

    // =====================================================================
    //  LÓGICA DE REPRODUÇÃO
    // =====================================================================
    private void togglePlay() {
        if (player.isEmpty()) {
            setStatus("A playlist está vazia. Adicione uma faixa.", true);
            return;
        }
        playing = !playing;
        if (playing) ticker.start(); else ticker.stop();
        setStatus((playing ? "Reproduzindo: " : "Pausado: ") + describe(player.current()), false);
        refreshAll();
    }

    private void stopPlayback() {
        playing = false;
        ticker.stop();
        elapsed = 0;
        setStatus("Parado.", false);
        refreshAll();
    }

    /** Próxima/Anterior: usa next()/previous() do Player (ponteiros dos nós). */
    private void skip(boolean forward) {
        guard(() -> {
            if (forward) player.next(); else player.previous();
            startCurrent(playing);
        });
    }

    private void playSelected() {
        Track t = listView.getSelectedValue();
        if (t == null) {
            setStatus("Selecione uma faixa na biblioteca.", true);
            return;
        }
        guard(() -> {
            player.select(t.getId());
            startCurrent(true);
        });
    }

    private void seek(int seconds) {
        if (player.isEmpty()) return;
        elapsed = Math.max(0, Math.min(seconds, player.current().getSeconds()));
        refreshAll();
    }

    /** Reinicia a faixa atual; play = true inicia/mantém a reprodução. */
    private void startCurrent(boolean play) {
        elapsed = 0;
        playing = play;
        followCurrent = true;
        if (play) ticker.restart(); else ticker.stop();
        setStatus("Tocando: " + describe(player.current()), false);
        refreshAll();
    }

    /** Chamado a cada segundo pelo Timer. */
    private void tick() {
        if (player.isEmpty()) { stopPlayback(); return; }
        elapsed++;
        if (elapsed >= player.current().getSeconds()) {
            // Fim da faixa: avança sozinho. Sem loop e no fim da lista -> para.
            try {
                player.next();
                startCurrent(true);
            } catch (PlaylistException ex) {
                playing = false;
                ticker.stop();
                elapsed = 0;
                setStatus("Fim da playlist (ative o loop para recomeçar).", false);
                refreshAll();
            }
            return;
        }
        updateProgressOnly();
    }

    private void toggleMute() {
        if (mute) {
            mute = false;
            setVolumeSilently(volumeBeforeMute > 0 ? volumeBeforeMute : 70);
        } else {
            mute = true;
            volumeBeforeMute = volume.getValue();
            setVolumeSilently(0);
        }
        btnMute.setText(mute ? "Mudo" : "Som");
        applyVolume();
    }

    private void setVolumeSilently(int v) {
        updatingUi = true;
        volume.setValue(v);
        volumeLevel = v;
        updatingUi = false;
    }

    /**
     * GANCHO DE ÁUDIO: aqui você aplicaria volumeLevel ao áudio real
     * (ex.: FloatControl MASTER_GAIN de um javax.sound.sampled.Clip).
     * Na versão simulada não há som, então o método não faz nada.
     */
    private void applyVolume() { }

    // =====================================================================
    //  AÇÕES DE PLAYLIST
    // =====================================================================
    private void addTrackDialog(boolean atHead) {
        JTextField title = new JTextField(20);
        JTextField artist = new JTextField(20);
        JTextField secs = new JTextField("180", 6);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.add(new JLabel("Título:"));             form.add(title);
        form.add(new JLabel("Artista:"));            form.add(artist);
        form.add(new JLabel("Duração (segundos):")); form.add(secs);

        int r = JOptionPane.showConfirmDialog(this, form,
                atHead ? "Adicionar no início (insertHead)" : "Adicionar no fim (insertTail)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;

        guard(() -> {
            int s;
            try {
                s = Integer.parseInt(secs.getText().trim());
            } catch (NumberFormatException ex) {
                throw new PlaylistException("A duração deve ser um número inteiro de segundos.");
            }
            int id = player.add(title.getText(), artist.getText(), s, atHead);
            followCurrent = false;
            setStatus("Faixa #" + id + " adicionada " + (atHead ? "no início." : "no fim."), false);
            refreshAll();
        });
    }

    /** Abre arquivos do disco e os adiciona ao fim da playlist (nome do arquivo = título). */
    private void openFiles() {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        fc.setDialogTitle("Abrir arquivos de mídia");
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        guard(() -> {
            int n = 0;
            for (File f : fc.getSelectedFiles()) {
                String name = f.getName().replaceFirst("\\.[^.]+$", "");
                player.add(name, "Arquivo local", durationOf(f), false);
                n++;
            }
            setStatus(n + " arquivo(s) adicionado(s) ao fim da playlist.", false);
            refreshAll();
        });
    }

    /** Lê a duração real de WAV/AU/AIFF; para outros formatos usa 180 s. */
    private int durationOf(File f) {
        try {
            AudioFileFormat fmt = AudioSystem.getAudioFileFormat(f);
            if (fmt.getFrameLength() > 0 && fmt.getFormat().getFrameRate() > 0) {
                return Math.max(1, Math.round(fmt.getFrameLength() / fmt.getFormat().getFrameRate()));
            }
        } catch (Exception ignored) { /* formato não suportado -> padrão */ }
        return 180;
    }

    private void deleteTrack(int id) {
        boolean wasCurrent = (!player.isEmpty() && id == player.currentId());
        player.delete(id); // o Player reposiciona o cursor antes de desligar o nó (unlink)
        if (wasCurrent) {
            elapsed = 0;
            followCurrent = true;
            if (player.isEmpty()) { playing = false; ticker.stop(); }
        }
        setStatus("Faixa excluída.", false);
    }

    /** Executa uma ação sobre a faixa selecionada na grade (ou avisa se não houver). */
    private void withSelected(IntConsumer action) {
        Track t = listView.getSelectedValue();
        if (t == null) {
            setStatus("Selecione uma faixa na biblioteca.", true);
            return;
        }
        guard(() -> {
            action.accept(t.getId());
            refreshAll();
        });
    }

    // =====================================================================
    //  ATUALIZAÇÃO DA TELA
    // =====================================================================
    private void refreshAll() {
        refreshList();
        refreshHero();
        refreshPlayerBar();
        refreshInfo();
        btnLoop.setText(player.isLoop() ? "Loop: ON" : "Loop: OFF");
        btnLoop.setForeground(player.isLoop() ? th.accentOn : th.text);
        btnPlay.setText(playing ? "❚❚" : "►");
        updateProgressOnly();
        structure.refreshStructure();
        setStatus(statusMsg, statusErr);
    }

    /** Reconstrói o modelo da grade percorrendo a lista encadeada (forward), aplicando a busca. */
    private void refreshList() {
        Track sel = listView.getSelectedValue();
        int keep = (followCurrent || sel == null)
                ? (player.isEmpty() ? 0 : player.currentId())
                : sel.getId();
        followCurrent = false;

        String q = searchText.trim().toLowerCase();
        listModel.clear();
        int selIdx = -1, i = 0, curIdx = -1;
        int cur = player.isEmpty() ? 0 : player.currentId();
        for (Track t : player.forward()) {
            if (!q.isEmpty() && !t.getTitle().toLowerCase().contains(q)
                    && !t.getArtist().toLowerCase().contains(q)) continue;
            listModel.addElement(t);
            if (t.getId() == keep) selIdx = i;
            if (t.getId() == cur) curIdx = i;
            i++;
        }
        if (selIdx < 0) selIdx = curIdx;
        if (selIdx >= 0) {
            listView.setSelectedIndex(selIdx);
            final int idx = selIdx;
            SwingUtilities.invokeLater(() -> {
                // só rola depois que a grade já tem tamanho (evita rolar com layout de 1 coluna)
                if (listView.getVisibleRect().height > 0) listView.ensureIndexIsVisible(idx);
            });
        }
        lblLibSub.setText(librarySubtitle());
    }

    private String librarySubtitle() {
        String q = searchText.trim();
        int n = player.count();
        if (q.isEmpty()) return n + (n == 1 ? " faixa" : " faixas") + "  ·  na ordem da lista encadeada";
        return listModel.size() + " de " + n + " faixas para “" + q + "”";
    }

    private void refreshHero() {
        List<Track> f = player.forward();
        if (player.isEmpty()) {
            lblHeroState.setText("PARADO");
            lblHeroTitle.setText("Nenhuma mídia carregada");
            lblHeroArtist.setText("Use “+ Adicionar” para criar a playlist");
            lblHeroInfo.setText(" ");
            lblPTitle.setText("Nenhuma mídia carregada");
            lblPArtist.setText(" ");
            lblUpNext.setText(" ");
        } else {
            Track t = player.current();
            int idx = currentIndex();
            String st = playing ? "REPRODUZINDO" : (elapsed > 0 ? "PAUSADO" : "PARADO");
            lblHeroState.setText(st);
            lblHeroTitle.setText(t.getTitle());
            lblHeroArtist.setText(t.getArtist());
            lblHeroInfo.setText("Faixa " + (idx + 1) + " de " + f.size() + "   ·   "
                    + Player.format(t.getSeconds()) + "   ·   #" + t.getId());
            lblPTitle.setText(t.getTitle());
            lblPArtist.setText(t.getArtist());

            StringBuilder sb = new StringBuilder("<html>");
            int shown = 0;
            for (int k = idx + 1; k < f.size() && shown < 6; k++, shown++) {
                Track n = f.get(k);
                sb.append("<div style='margin:3px 0'><b>").append(shown + 1).append(".</b>&nbsp; ")
                        .append(esc(n.getTitle())).append(" <font color='").append(hex(th.dim)).append("'>— ")
                        .append(esc(n.getArtist())).append(" · ").append(Player.format(n.getSeconds()))
                        .append("</font></div>");
            }
            if (shown == 0) {
                sb.append("<font color='").append(hex(th.dim)).append("'>")
                        .append(player.isLoop() ? "Depois da última faixa, volta ao início (loop)."
                                : "Esta é a última faixa. Ative o loop para recomeçar.")
                        .append("</font>");
            }
            lblUpNext.setText(sb.append("</html>").toString());
        }
        heroCover.repaint();
        miniCover.repaint();
        heroCard.repaint();
    }

    private void refreshPlayerBar() {
        int n = player.count();
        lblSideSub.setText(n + (n == 1 ? " faixa" : " faixas"));
    }

    private void refreshInfo() {
        List<Track> f = player.forward();
        String loop = "Loop: " + (player.isLoop() ? "ON" : "OFF");
        if (f.isEmpty()) {
            lblInfo.setText("Faixas: 0   ·   head = nil   ·   tail = nil   ·   " + loop);
        } else {
            lblInfo.setText("Faixas: " + f.size() + "   ·   head: #" + f.get(0).getId()
                    + "   ·   tail: #" + f.get(f.size() - 1).getId() + "   ·   " + loop);
        }
    }

    private void updateProgressOnly() {
        updatingUi = true;
        int dur = player.isEmpty() ? 0 : player.current().getSeconds();
        progress.setMaximum(Math.max(1, dur));
        progress.setValue(Math.min(elapsed, Math.max(1, dur)));
        progress.setEnabled(dur > 0);
        updatingUi = false;
        updateTime();
    }

    private void updateTime() {
        int dur = player.isEmpty() ? 0 : player.current().getSeconds();
        lblElapsed.setText(Player.format(elapsed));
        lblTotal.setText(Player.format(dur));
    }

    /** Mensagem de confirmação (verde) ou erro (vermelho) na barra de status. */
    private void setStatus(String msg, boolean err) {
        statusMsg = msg;
        statusErr = err;
        lblMsg.setForeground(err ? th.err : th.ok);
        lblMsg.setText((err ? "ERRO: " : "OK: ") + msg);
    }

    // =====================================================================
    //  UTILITÁRIOS
    // =====================================================================
    /** Executa e mostra erro de regra de negócio na barra de status (nunca derruba a GUI). */
    private void guard(Runnable r) {
        try {
            r.run();
        } catch (PlaylistException ex) {
            setStatus(ex.getMessage(), true);
        }
    }

    private int currentIndex() {
        if (player.isEmpty()) return -1;
        int id = player.currentId(), i = 0;
        for (Track t : player.forward()) {
            if (t.getId() == id) return i;
            i++;
        }
        return -1;
    }

    private static String describe(Track t) {
        return t.getTitle() + " — " + t.getArtist();
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(Font.SANS_SERIF, style, size));
        l.setForeground(color);
        return l;
    }

    /** Corta o texto com reticências para caber em maxW pixels. */
    private static String fit(String s, FontMetrics fm, int maxW) {
        if (fm.stringWidth(s) <= maxW) return s;
        while (s.length() > 1 && fm.stringWidth(s + "…") > maxW) s = s.substring(0, s.length() - 1);
        return s + "…";
    }

    /** Cores do gradiente da capa de uma faixa (determinístico pelo ID). */
    private static Color[] coverColors(int id) {
        float hue = (id * 0.61803f) % 1f;
        return new Color[]{
                Color.getHSBColor(hue, 0.62f, 0.88f),
                Color.getHSBColor((hue + 0.13f) % 1f, 0.75f, 0.58f)};
    }

    /** accent != null pinta o botão com essa cor (texto branco); null usa o botão neutro do tema. */
    private JButton button(String text, String tooltip, Color accent) {
        Color base = accent != null ? accent : th.btn;
        Color hover = accent != null ? accent.brighter() : th.btnHover;
        RoundButton b = new RoundButton(text, base, hover, accent != null ? Color.WHITE : th.text, 12);
        b.setToolTipText(tooltip);
        return b;
    }

    /** Botão "chapado" (sem fundo até o hover), usado no player. */
    private JButton flat(String text, String tooltip) {
        RoundButton b = new RoundButton(text, new Color(0, 0, 0, 0), th.btn, th.text, 12);
        b.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
        b.setToolTipText(tooltip);
        return b;
    }

    private void styleScroll(JScrollPane sp, Color bg) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setBackground(bg);
        if (bg == th.card) sp.getViewport().setOpaque(true);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI(bg));
        sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI(bg));
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        sp.getVerticalScrollBar().setUnitIncrement(24);
    }

    // =====================================================================
    //  COMPONENTES CUSTOMIZADOS
    // =====================================================================
    private static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** Desenha uma capa quadrada com gradiente, círculos decorativos e nota musical. */
    private void paintCover(Graphics2D g, int x, int y, int size, int arc, Track t, boolean playlistIcon) {
        Color c1, c2;
        if (playlistIcon) {
            c1 = th.accent;
            c2 = new Color(0x9B5CFF);
        } else if (t == null) {
            c1 = th.btn;
            c2 = th.track;
        } else {
            Color[] cs = coverColors(t.getId());
            c1 = cs[0];
            c2 = cs[1];
        }
        Shape old = g.getClip();
        g.clip(new RoundRectangle2D.Float(x, y, size, size, arc, arc));
        g.setPaint(new GradientPaint(x, y, c1, x + size, y + size, c2));
        g.fillRect(x, y, size, size);
        g.setColor(new Color(255, 255, 255, 38));
        g.fillOval(x + size / 2, y - size / 3, size, size);
        g.setColor(new Color(0, 0, 0, 36));
        g.fillOval(x - size / 3, y + size / 2, size, size);
        g.setClip(old);

        g.setColor(new Color(255, 255, 255, 230));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(12, size * 2 / 5)));
        FontMetrics fm = g.getFontMetrics();
        String s = "♪";
        g.drawString(s, x + (size - fm.stringWidth(s)) / 2, y + (size - fm.getHeight()) / 2 + fm.getAscent());
    }

    /** Painel com fundo arredondado e borda sutil (estilo "card"). */
    private class Card extends JPanel {
        private static final long serialVersionUID = 1L;

        Card(LayoutManager lm) {
            super(lm);
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            smooth(g);
            g.setColor(th.card);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g.setColor(th.border);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** Card de destaque: ganha um brilho com a cor da capa da faixa atual. */
    private class HeroCard extends Card {
        private static final long serialVersionUID = 1L;

        HeroCard(LayoutManager lm) { super(lm); }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            smooth(g);
            Color base = player.isEmpty() ? th.accent : coverColors(player.currentId())[0];
            g.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
            g.setPaint(new GradientPaint(0, 0, new Color(base.getRed(), base.getGreen(), base.getBlue(),
                    isDark() ? 105 : 80), getWidth() * 0.85f, 0,
                    new Color(base.getRed(), base.getGreen(), base.getBlue(), 0)));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.dispose();
        }
    }

    /** Capa da faixa atual (ou ícone da playlist quando playlistIcon = true). */
    private class CoverArt extends JComponent {
        private static final long serialVersionUID = 1L;
        private final int size, arc;
        private final boolean playlistIcon;

        CoverArt(int size, int arc, boolean playlistIcon) {
            this.size = size;
            this.arc = arc;
            this.playlistIcon = playlistIcon;
            Dimension d = new Dimension(size, size);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            smooth(g);
            paintCover(g, 0, 0, size, arc, player.isEmpty() ? null : player.current(), playlistIcon);
            g.dispose();
        }
    }

    /** Card de uma faixa na grade da biblioteca (usado como renderer da JList). */
    private class TrackCard extends JComponent implements ListCellRenderer<Track> {
        private static final long serialVersionUID = 1L;
        static final int CW = 188, CH = 240;
        private transient Track t;
        private boolean sel, cur;

        TrackCard() { setOpaque(false); }

        @Override
        public Component getListCellRendererComponent(JList<? extends Track> list, Track value,
                                                      int index, boolean isSelected, boolean focus) {
            t = value;
            sel = isSelected;
            cur = !player.isEmpty() && value.getId() == player.currentId();
            return this;
        }

        @Override public Dimension getPreferredSize() { return new Dimension(CW, CH); }

        @Override protected void paintComponent(Graphics g0) {
            if (t == null) return;
            Graphics2D g = (Graphics2D) g0.create();
            smooth(g);
            int m = 5, w = getWidth() - 2 * m, h = getHeight() - 2 * m;
            g.setColor(sel ? th.cardHover : th.card);
            g.fillRoundRect(m, m, w, h, 20, 20);
            if (sel) {
                g.setColor(th.accent);
                g.setStroke(new BasicStroke(2f));
                g.drawRoundRect(m + 1, m + 1, w - 2, h - 2, 20, 20);
            } else {
                g.setColor(th.border);
                g.drawRoundRect(m, m, w - 1, h - 1, 20, 20);
            }
            int pad = 12, size = w - 2 * pad, cx = m + pad, cy = m + pad;
            paintCover(g, cx, cy, size, 14, t, false);

            // chip com o ID da faixa
            g.setColor(new Color(0, 0, 0, 120));
            g.fillRoundRect(cx + 8, cy + 8, 40, 20, 10, 10);
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            g.drawString("#" + t.getId(), cx + 8 + (40 - g.getFontMetrics().stringWidth("#" + t.getId())) / 2,
                    cy + 22);

            // selo da faixa atual (tocando / pausada)
            if (cur) {
                int d = 36, bx = cx + size - d - 8, by = cy + size - d - 8;
                g.setColor(th.accentOn);
                g.fillOval(bx, by, d, d);
                g.setColor(Color.WHITE);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                String s = playing ? "❚❚" : "►";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(s, bx + (d - fm.stringWidth(s)) / 2, by + (d + fm.getAscent()) / 2 - 2);
            }

            g.setColor(cur ? th.accentOn : th.text);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            g.drawString(fit(t.getTitle(), g.getFontMetrics(), size), cx, cy + size + 26);
            g.setColor(th.dim);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            g.drawString(fit(t.getArtist() + " · " + Player.format(t.getSeconds()), g.getFontMetrics(), size),
                    cx, cy + size + 45);
            g.dispose();
        }
    }

    /** Item de navegação da sidebar. */
    private class NavButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final String key;

        NavButton(String text, String key) {
            super(text);
            this.key = key;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> showView(key));
        }

        @Override protected void paintComponent(Graphics g0) {
            boolean selected = key.equals(view);
            Graphics2D g = (Graphics2D) g0.create();
            smooth(g);
            if (selected || getModel().isRollover()) {
                g.setColor(selected ? th.cardHover
                        : new Color(th.cardHover.getRed(), th.cardHover.getGreen(), th.cardHover.getBlue(), 150));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            if (selected) {
                g.setColor(th.accent);
                g.fillRoundRect(0, getHeight() / 2 - 10, 4, 20, 4, 4);
            }
            g.dispose();
            setForeground(selected ? th.text : th.dim);
            super.paintComponent(g0);
        }
    }

    /** Botão arredondado com hover (arc grande = botão circular). */
    private static class RoundButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color base, hover;
        private final int arc;

        RoundButton(String text, Color base, Color hover, Color fg, int arc) {
            super(text);
            this.base = base;
            this.hover = hover;
            this.arc = arc;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setForeground(fg);
            setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            smooth(g);
            g.setColor(getModel().isRollover() || getModel().isArmed() ? hover : base);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** Campo de busca arredondado com texto de dica. */
    private class RoundTextField extends JTextField {
        private static final long serialVersionUID = 1L;
        private final String hint;

        RoundTextField(String hint) {
            this.hint = hint;
            setOpaque(false);
            setForeground(th.text);
            setCaretColor(th.text);
            setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            smooth(g);
            g.setColor(th.card);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g.setColor(isFocusOwner() ? th.accent : th.border);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            if (getText().isEmpty()) {
                g.setColor(th.dim);
                g.setFont(getFont());
                g.drawString(hint, getInsets().left, (getHeight() + g.getFontMetrics().getAscent()) / 2 - 2);
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /**
     * Desenha a lista encadeada: duas linhas (início→fim e fim→início), nós com
     * título/ID, tags head/tail, caixas nil e duas setas entre vizinhos (next e prev).
     * A faixa atual fica destacada.
     */
    private class StructurePanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int PAD = 16, LABEL_W = 108, NIL_W = 44, NIL_H = 30;
        private static final int NODE_W = 156, NODE_H = 54, GAP = 56, ROW_H = 116;

        StructurePanel() {
            setOpaque(true);
            setBackground(th.card);
        }

        private int nodeX(int i) { return PAD + LABEL_W + NIL_W + GAP + i * (NODE_W + GAP); }

        /** Recalcula o tamanho (para a rolagem horizontal) e rola até a faixa atual. */
        void refreshStructure() {
            int n = player.count();
            setPreferredSize(new Dimension(Math.max(520, nodeX(n) + NIL_W + PAD), 2 * ROW_H + 12));
            revalidate();
            repaint();
            int idx = currentIndex();
            if (idx >= 0) {
                Rectangle r = new Rectangle(nodeX(idx) - GAP, 0, NODE_W + 2 * GAP, 10);
                SwingUtilities.invokeLater(() -> {
                    if (getVisibleRect().width > 0) scrollRectToVisible(r); // só após o layout
                });
            }
        }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            smooth(g);
            List<Track> fwd = player.forward();
            if (fwd.isEmpty()) {
                g.setColor(th.dim);
                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
                g.drawString("Lista vazia:  head = nil,  tail = nil.", PAD, 50);
                g.dispose();
                return;
            }
            int cur = player.currentId();
            drawRow(g, 4, "Início → fim", "percorre next", fwd, cur, false);
            drawRow(g, 4 + ROW_H, "Fim → início", "percorre prev", player.backward(), cur, true);
            g.dispose();
        }

        private void drawRow(Graphics2D g, int y0, String title, String sub,
                             List<Track> row, int cur, boolean reverse) {
            int n = row.size();
            int nodeTop = y0 + 28;
            int cy = nodeTop + NODE_H / 2;

            // nil à esquerda, nós, nil à direita; setas entre cada par
            int nilLeft = PAD + LABEL_W;
            drawNil(g, nilLeft, cy);
            drawLinks(g, nilLeft + NIL_W, nodeX(0), cy);
            for (int i = 0; i < n; i++) {
                Track t = row.get(i);
                drawNode(g, nodeX(i), nodeTop, t, t.getId() == cur);
                drawLinks(g, nodeX(i) + NODE_W, nodeX(i + 1), cy);
            }
            drawNil(g, nodeX(n), cy);

            // tags head/tail (desenhadas antes do rótulo fixo para ele ficar por cima)
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
            g.setColor(th.accent);
            FontMetrics fm = g.getFontMetrics();
            int ty = nodeTop - 7;
            if (n == 1) {
                String s = "head / tail";
                g.drawString(s, nodeX(0) + (NODE_W - fm.stringWidth(s)) / 2, ty);
            } else {
                String first = reverse ? "tail" : "head";
                String last = reverse ? "head" : "tail";
                g.drawString(first, nodeX(0) + 4, ty);
                g.drawString(last, nodeX(n - 1) + NODE_W - 4 - fm.stringWidth(last), ty);
            }

            // rótulo da linha: fica fixo na borda esquerda mesmo com a rolagem horizontal
            int vx = Math.max(0, getVisibleRect().x);
            g.setColor(th.card);
            g.fillRect(vx, y0, PAD + LABEL_W - 4, ROW_H - 8);
            g.setColor(th.text);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g.drawString(title, vx + PAD, cy - 2);
            g.setColor(th.dim);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g.drawString(sub, vx + PAD, cy + 14);
        }

        private void drawNil(Graphics2D g, int x, int cy) {
            g.setColor(th.card);
            g.fillRoundRect(x, cy - NIL_H / 2, NIL_W, NIL_H, 8, 8);
            g.setColor(th.nodeBorder);
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                    new float[]{3f, 3f}, 0f));
            g.drawRoundRect(x, cy - NIL_H / 2, NIL_W, NIL_H, 8, 8);
            g.setStroke(new BasicStroke(1f));
            g.setColor(th.dim);
            g.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("nil", x + (NIL_W - fm.stringWidth("nil")) / 2, cy + 4);
        }

        private void drawNode(Graphics2D g, int x, int y, Track t, boolean current) {
            g.setColor(current ? th.curFill : th.nodeFill);
            g.fillRoundRect(x, y, NODE_W, NODE_H, 14, 14);
            g.setColor(current ? th.curBorder : th.nodeBorder);
            g.setStroke(new BasicStroke(current ? 2.2f : 1.2f));
            g.drawRoundRect(x, y, NODE_W, NODE_H, 14, 14);
            g.setStroke(new BasicStroke(1f));

            g.setColor(th.text);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            g.drawString(fit(t.getTitle(), g.getFontMetrics(), NODE_W - 20), x + 10, y + 22);
            g.setColor(current ? th.curBorder : th.dim);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g.drawString("#" + t.getId() + "  ·  " + (current ? "tocando" : Player.format(t.getSeconds())),
                    x + 10, y + 40);
        }

        /** Duas setas entre dois nós: superior aponta para a direita, inferior para a esquerda. */
        private void drawLinks(Graphics2D g, int x1, int x2, int cy) {
            g.setColor(th.arrow);
            g.setStroke(new BasicStroke(1.5f));
            arrow(g, x1 + 3, x2 - 3, cy - 7);
            arrow(g, x2 - 3, x1 + 3, cy + 7);
            g.setStroke(new BasicStroke(1f));
        }

        private void arrow(Graphics2D g, int xFrom, int xTo, int y) {
            g.drawLine(xFrom, y, xTo, y);
            int d = xTo > xFrom ? -1 : 1;
            g.fillPolygon(new int[]{xTo, xTo + d * 7, xTo + d * 7}, new int[]{y, y - 4, y + 4}, 3);
        }
    }

    /** JSlider horizontal moderno: trilho fino arredondado + bolinha. */
    private static class ModernSliderUI extends BasicSliderUI {
        private final Color accent, trackColor;

        ModernSliderUI(JSlider s, Color accent, Color trackColor) {
            super(s);
            this.accent = accent;
            this.trackColor = trackColor;
        }

        @Override protected Dimension getThumbSize() { return new Dimension(14, 14); }

        @Override public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            int h = 5, y = trackRect.y + trackRect.height / 2 - h / 2;
            g2.setColor(trackColor);
            g2.fillRoundRect(trackRect.x, y, trackRect.width, h, h, h);
            int fill = thumbRect.x + thumbRect.width / 2 - trackRect.x;
            g2.setColor(slider.isEnabled() ? accent : trackColor);
            g2.fillRoundRect(trackRect.x, y, Math.max(0, fill), h, h, h);
            g2.dispose();
        }

        @Override public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            g2.setColor(slider.isEnabled() ? Color.WHITE : new Color(0x9AA3B2));
            g2.fillOval(thumbRect.x, thumbRect.y, 14, 14);
            g2.setColor(new Color(0, 0, 0, 40));
            g2.drawOval(thumbRect.x, thumbRect.y, 14, 14);
            g2.dispose();
        }

        @Override public void paintFocus(Graphics g) { /* sem contorno de foco */ }
        @Override public void paintTicks(Graphics g) { /* sem marcas */ }
    }

    /** Barra de rolagem fina, sem setas. */
    private class SlimScrollBarUI extends BasicScrollBarUI {
        private final Color trackBg;

        SlimScrollBarUI(Color trackBg) { this.trackBg = trackBg; }

        @Override protected void configureScrollBarColors() {
            thumbColor = th.track;
            trackColor = trackBg;
        }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            smooth(g2);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
            g2.dispose();
        }
    }
}
