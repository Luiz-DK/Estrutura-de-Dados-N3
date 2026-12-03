package playlist.ui;

import playlist.dlist.Track;
import playlist.player.Player;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.List;

/**
 * Painel que desenha a Lista Duplamente Encadeada: duas linhas (início → fim e
 * fim → início), nós com título/ID, tags head/tail, caixas nil e duas setas entre
 * vizinhos (next e prev). A faixa atual fica destacada.
 *
 * É independente do tema da janela: recebe o {@link Player} (fonte dos dados) e um
 * {@link Colors} (paleta) pelo construtor. Chame {@link #refreshStructure()} sempre
 * que a lista ou a faixa atual mudar.
 */
public class StructurePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    /** Paleta usada no desenho. */
    public static final class Colors {
        final Color background, text, dim, accent, nodeFill, nodeBorder, curFill, curBorder, arrow;

        public Colors(Color background, Color text, Color dim, Color accent, Color nodeFill,
                      Color nodeBorder, Color curFill, Color curBorder, Color arrow) {
            this.background = background;
            this.text = text;
            this.dim = dim;
            this.accent = accent;
            this.nodeFill = nodeFill;
            this.nodeBorder = nodeBorder;
            this.curFill = curFill;
            this.curBorder = curBorder;
            this.arrow = arrow;
        }
    }

    private static final int PAD = 16, LABEL_W = 108, NIL_W = 44, NIL_H = 30;
    private static final int NODE_W = 156, NODE_H = 54, GAP = 56, ROW_H = 116;

    private final transient Player player;
    private final transient Colors c;

    public StructurePanel(Player player, Colors colors) {
        this.player = player;
        this.c = colors;
        setOpaque(true);
        setBackground(colors.background);
    }

    private int nodeX(int i) { return PAD + LABEL_W + NIL_W + GAP + i * (NODE_W + GAP); }

    /** Índice (base 0) da faixa atual na lista, ou -1 se a playlist estiver vazia. */
    private int currentIndex() {
        if (player.isEmpty()) return -1;
        int id = player.currentId(), i = 0;
        for (Track t : player.forward()) {
            if (t.getId() == id) return i;
            i++;
        }
        return -1;
    }

    /** Recalcula o tamanho (para a rolagem horizontal), redesenha e rola até a faixa atual. */
    public void refreshStructure() {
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
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        List<Track> fwd = player.forward();
        if (fwd.isEmpty()) {
            g.setColor(c.dim);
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
        g.setColor(c.accent);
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
        g.setColor(c.background);
        g.fillRect(vx, y0, PAD + LABEL_W - 4, ROW_H - 8);
        g.setColor(c.text);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g.drawString(title, vx + PAD, cy - 2);
        g.setColor(c.dim);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g.drawString(sub, vx + PAD, cy + 14);
    }

    private void drawNil(Graphics2D g, int x, int cy) {
        g.setColor(c.background);
        g.fillRoundRect(x, cy - NIL_H / 2, NIL_W, NIL_H, 8, 8);
        g.setColor(c.nodeBorder);
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[]{3f, 3f}, 0f));
        g.drawRoundRect(x, cy - NIL_H / 2, NIL_W, NIL_H, 8, 8);
        g.setStroke(new BasicStroke(1f));
        g.setColor(c.dim);
        g.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("nil", x + (NIL_W - fm.stringWidth("nil")) / 2, cy + 4);
    }

    private void drawNode(Graphics2D g, int x, int y, Track t, boolean current) {
        g.setColor(current ? c.curFill : c.nodeFill);
        g.fillRoundRect(x, y, NODE_W, NODE_H, 14, 14);
        g.setColor(current ? c.curBorder : c.nodeBorder);
        g.setStroke(new BasicStroke(current ? 2.2f : 1.2f));
        g.drawRoundRect(x, y, NODE_W, NODE_H, 14, 14);
        g.setStroke(new BasicStroke(1f));

        g.setColor(c.text);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g.drawString(fit(t.getTitle(), g.getFontMetrics(), NODE_W - 20), x + 10, y + 22);
        g.setColor(current ? c.curBorder : c.dim);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g.drawString("#" + t.getId() + "  ·  " + (current ? "tocando" : Player.format(t.getSeconds())),
                x + 10, y + 40);
    }

    /** Duas setas entre dois nós: superior aponta para a direita, inferior para a esquerda. */
    private void drawLinks(Graphics2D g, int x1, int x2, int cy) {
        g.setColor(c.arrow);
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

    /** Corta o texto com reticências para caber em maxW pixels. */
    private static String fit(String s, FontMetrics fm, int maxW) {
        if (fm.stringWidth(s) <= maxW) return s;
        while (s.length() > 1 && fm.stringWidth(s + "…") > maxW) s = s.substring(0, s.length() - 1);
        return s + "…";
    }
}
