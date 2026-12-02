package playlist.ui;

import playlist.dlist.Track;
import playlist.player.Player;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;

/**
 * Desenha a lista encadeada: duas linhas (início→fim e fim→início), nós com
 * título/ID, tags head/tail, caixas nil e duas setas entre vizinhos (next e prev).
 * A faixa atual fica destacada e acompanha o tema da interface.
 */
public class StructurePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int PAD = 16, LABEL_W = 108, NIL_W = 44, NIL_H = 30;
    private static final int NODE_W = 156, NODE_H = 54, GAP = 56, ROW_H = 116;

    private final transient Player player;
    private final transient PlayerPanel.Theme th;

    public StructurePanel(Player player, PlayerPanel.Theme th) {
        this.player = player;
        this.th = th;
        setOpaque(true);
        setBackground(th.card);
    }

    private int nodeX(int i) {
        return PAD + LABEL_W + NIL_W + GAP + i * (NODE_W + GAP);
    }

    /** Recalcula o tamanho (para a rolagem horizontal) e rola até a faixa atual. */
    public void refreshStructure(int currentIdx) {
        int n = player.count();
        setPreferredSize(new Dimension(Math.max(520, nodeX(n) + NIL_W + PAD), 2 * ROW_H + 12));
        revalidate();
        repaint();
        if (currentIdx >= 0) {
            Rectangle r = new Rectangle(nodeX(currentIdx) - GAP, 0, NODE_W + 2 * GAP, 10);
            SwingUtilities.invokeLater(() -> {
                if (getVisibleRect().width > 0) scrollRectToVisible(r);
            });
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        PlayerPanel.smooth(g);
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

        int nilLeft = PAD + LABEL_W;
        drawNil(g, nilLeft, cy);
        drawLinks(g, nilLeft + NIL_W, nodeX(0), cy);
        for (int i = 0; i < n; i++) {
            Track t = row.get(i);
            drawNode(g, nodeX(i), nodeTop, t, t.getId() == cur);
            drawLinks(g, nodeX(i) + NODE_W, nodeX(i + 1), cy);
        }
        drawNil(g, nodeX(n), cy);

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
        g.drawString(PlayerPanel.fit(t.getTitle(), g.getFontMetrics(), NODE_W - 20), x + 10, y + 22);
        g.setColor(current ? th.curBorder : th.dim);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g.drawString("#" + t.getId() + "  ·  " + (current ? "tocando" : Player.format(t.getSeconds())),
                x + 10, y + 40);
    }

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
