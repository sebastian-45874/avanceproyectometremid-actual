import javax.swing.*;
import java.awt.*;

public class PanelGraficoKPIs extends JPanel {

    private int tomados;
    private int omitidos;
    private int pospuestos;

    public PanelGraficoKPIs() {
        this.tomados = 0;
        this.omitidos = 0;
        this.pospuestos = 0;
    }

    public void setDatos(int tomados, int omitidos, int pospuestos) {
        this.tomados = Math.max(0, tomados);
        this.omitidos = Math.max(0, omitidos);
        this.pospuestos = Math.max(0, pospuestos);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int w = getWidth();
        int h = getHeight();

        int max = Math.max(1, Math.max(tomados, Math.max(omitidos, pospuestos)));

        int margin = 20;
        int baseY = h - margin;
        int chartH = h - 2 * margin;

        int barW = (w - 2 * margin) / 6;
        int gap = barW;

        int x1 = margin;
        int x2 = margin + barW + gap;
        int x3 = margin + 2 * (barW + gap);

        int ht = (int) ((tomados / (double) max) * chartH);
        int ho = (int) ((omitidos / (double) max) * chartH);
        int hp = (int) ((pospuestos / (double) max) * chartH);

        g.drawRect(margin, margin, w - 2 * margin, h - 2 * margin);

        g.fillRect(x1, baseY - ht, barW, ht);
        g.drawString("Tomado: " + tomados, x1, baseY + 15);

        g.fillRect(x2, baseY - ho, barW, ho);
        g.drawString("Omitido: " + omitidos, x2, baseY + 15);

        g.fillRect(x3, baseY - hp, barW, hp);
        g.drawString("Posp.: " + pospuestos, x3, baseY + 15);
    }
}
