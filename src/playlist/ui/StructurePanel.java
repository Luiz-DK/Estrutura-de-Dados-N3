package playlist.ui;

import playlist.dlist.Track;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Desenha a estrutura de dados: os nós encadeados nos dois sentidos
 * (início → fim e fim → início), com setas next/prev, nil nas pontas,
 * rótulos head/tail e o nó atual destacado.
 */
public class StructurePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int NODE_W = 150, NODE_H = 46, NIL_W = 38, GAP = 44, PAD = 14;
    private static final int LABEL_W = 110, ROW_H = 96;
    private static final Color CUR_FILL = new Color(255, 232, 150);
    private static final Color NODE_FILL = new Color(235, 242, 255);
    private static final Color LINE = new Color(60, 70, 90);

    private List<Track> forward = new ArrayList<>();
    private List<Track> backward = new ArrayList<>();
    private int currentId;

    public StructurePanel() {
        setBackground(Color.WHITE);
    }

    public void update(List<Track> fwd, List<Track> bwd, int currentId) {
        this.forward = fwd;
        this.backward = bwd;
        this.currentId = currentId;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int n = Math.max(forward.size(), 1);
        int w = PAD + LABEL_W + NIL_W + GAP + n * (NODE_W + GAP) + NIL_W + PAD;
        return new Dimension(w, PAD * 2 + ROW_H * 2);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (forward.isEmpty()) {
            g.setColor(Color.GRAY);
            g.setFont(getFont().deriveFont(Font.ITALIC, 14f));
            g.drawString("(playlist vazia: head = nil, tail = nil)", PAD + 10, 50);
            g.dispose();
            return;
        }
        drawRow(g, PAD, "Início → fim", forward, "head", "tail");
        drawRow(g, PAD + ROW_H, "Fim → início", backward, "tail", "head");
        g.dispose();
    }

    private void drawRow(Graphics2D g, int top, String label, List<Track> tracks,
                         String firstTag, String lastTag) {
        int cy = top + 40; // linha central dos nós
        g.setColor(LINE);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString(label, PAD, cy + 4);

        int x = PAD + LABEL_W;
        drawNil(g, x, cy);
        x += NIL_W;
        for (int i = 0; i < tracks.size(); i++) {
            drawArrows(g, x, x + GAP, cy);
            x += GAP;
            Track t = tracks.get(i);
            drawNode(g, x, cy, t);
            g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
            g.setColor(new Color(150, 60, 60));
            if (i == 0) g.drawString(firstTag, x + 4, cy - NODE_H / 2 - 5);
            if (i == tracks.size() - 1) {
                String tag = (tracks.size() == 1) ? firstTag + "/" + lastTag : lastTag;
                FontMetrics fm = g.getFontMetrics();
                g.drawString(tag, x + NODE_W - fm.stringWidth(tag) - 4, cy - NODE_H / 2 - 5);
            }
            x += NODE_W;
        }
        drawArrows(g, x, x + GAP, cy);
        x += GAP;
        drawNil(g, x, cy);
    }

    private void drawNil(Graphics2D g, int x, int cy) {
        g.setColor(Color.WHITE);
        g.fillRect(x, cy - 14, NIL_W, 28);
        g.setColor(Color.GRAY);
        g.setStroke(new BasicStroke(1f));
        g.drawRect(x, cy - 14, NIL_W, 28);
        g.setFont(getFont().deriveFont(Font.ITALIC, 12f));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("nil", x + (NIL_W - fm.stringWidth("nil")) / 2, cy + 4);
    }

    private void drawNode(Graphics2D g, int x, int cy, Track t) {
        boolean cur = t.getId() == currentId;
        int y = cy - NODE_H / 2;
        g.setColor(cur ? CUR_FILL : NODE_FILL);
        g.fillRoundRect(x, y, NODE_W, NODE_H, 10, 10);
        g.setColor(cur ? new Color(200, 140, 0) : LINE);
        g.setStroke(new BasicStroke(cur ? 2.5f : 1.2f));
        g.drawRoundRect(x, y, NODE_W, NODE_H, 10, 10);
        g.setColor(Color.BLACK);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        g.drawString(fit(g, t.getTitle(), NODE_W - 12), x + 8, y + 19);
        g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        g.drawString("#" + t.getId() + (cur ? "  (tocando)" : ""), x + 8, y + 36);
    }

    /** Seta para a direita (next) em cima e seta para a esquerda (prev) embaixo. */
    private void drawArrows(Graphics2D g, int x1, int x2, int cy) {
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.4f));
        int yTop = cy - 6, yBot = cy + 6;
        g.drawLine(x1 + 2, yTop, x2 - 2, yTop);
        g.fillPolygon(new int[]{x2 - 2, x2 - 9, x2 - 9}, new int[]{yTop, yTop - 4, yTop + 4}, 3);
        g.drawLine(x1 + 2, yBot, x2 - 2, yBot);
        g.fillPolygon(new int[]{x1 + 2, x1 + 9, x1 + 9}, new int[]{yBot, yBot - 4, yBot + 4}, 3);
    }

    private String fit(Graphics2D g, String s, int maxW) {
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(s) <= maxW) return s;
        String ell = "…";
        int end = s.length();
        while (end > 0 && fm.stringWidth(s.substring(0, end) + ell) > maxW) end--;
        return s.substring(0, end) + ell;
    }
}
