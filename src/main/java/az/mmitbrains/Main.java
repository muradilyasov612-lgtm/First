package az.mmitbrains;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

public class Main extends JPanel {

    private double bloom = 0.0;
    private final long startTime = System.currentTimeMillis();
    private final Random random = new Random(18);

    private final double[] starX = new double[100];
    private final double[] starY = new double[100];
    private final double[] starSize = new double[100];
    private final double[] starPhase = new double[100];

    public Main() {
        setBackground(new Color(12, 3, 10));

        for (int i = 0; i < starX.length; i++) {
            starX[i] = random.nextDouble();
            starY[i] = random.nextDouble();
            starSize[i] = 1 + random.nextDouble() * 2.5;
            starPhase[i] = random.nextDouble() * Math.PI * 2;
        }

        Timer timer = new Timer(30, e -> {
            double elapsed =
                    (System.currentTimeMillis() - startTime) / 1000.0;

            bloom = Math.min(1.0, elapsed / 5.0);
            repaint();
        });

        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int w = getWidth();
        int h = getHeight();

        // Sirli, tünd bordo fon
        g2.setPaint(new GradientPaint(
                0, 0, new Color(8, 3, 12),
                w, h, new Color(48, 5, 24)
        ));
        g2.fillRect(0, 0, w, h);

        double time =
                (System.currentTimeMillis() - startTime) / 1000.0;

        // Xırda, parlaq ulduzlar
        for (int i = 0; i < starX.length; i++) {
            float glow = (float) (
                    0.35 + 0.65 *
                            (0.5 + 0.5 * Math.sin(time * 2.0 + starPhase[i]))
            );

            int sx = (int) (starX[i] * w);
            int sy = (int) (starY[i] * h);
            float size = (float) starSize[i];

            g2.setComposite(
                    AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER, glow
                    )
            );

            g2.setColor(new Color(255, 205, 130));
            g2.fill(new Ellipse2D.Double(
                    sx, sy, size, size
            ));

            if (i % 7 == 0) {
                g2.setStroke(new BasicStroke(0.7f));
                g2.drawLine(
                        sx - 3, sy, sx + 4, sy
                );
                g2.drawLine(
                        sx, sy - 3, sx, sy + 4
                );
            }
        }

        g2.setComposite(AlphaComposite.SrcOver);

        int cx = w / 2;
        int cy = (int) (h * 0.43);

        // Gülün ətrafında yumşaq qırmızı işıq
        float aura = (float) bloom;

        for (int r = 100; r >= 10; r -= 10) {
            g2.setColor(new Color(
                    180, 0, 35,
                    Math.max(1, (int) (2 * aura))
            ));
            g2.fillOval(
                    cx - r, cy - r, r * 2, r * 2
            );
        }

        // Zərif yaşıl gövdə
        g2.setStroke(new BasicStroke(
                3.0f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setPaint(new GradientPaint(
                cx, cy + 30, new Color(100, 145, 67),
                cx + 8, h - 80, new Color(20, 65, 36)
        ));

        QuadCurve2D stem = new QuadCurve2D.Double(
                cx, cy + 20,
                cx - 10, cy + 120,
                cx + 4, h - 100
        );

        g2.draw(stem);

        // Yarpaqlar
        drawLeaf(g2, cx - 3, cy + 115, -0.75, bloom);
        drawLeaf(g2, cx + 1, cy + 165, 0.65, bloom);

        // Gül açılmağa başlayır
        double ease = 1 - Math.pow(1 - bloom, 3);

        Graphics2D rose = (Graphics2D) g2.create();
        rose.translate(cx, cy);
        rose.scale(0.12 + 0.88 * ease,
                0.12 + 0.88 * ease);

        // Arxa ləçəklər
        drawPetalLayer(rose, 11, 68, 53,
                new Color(85, 0, 20),
                new Color(190, 12, 42), 0.0);

        // Orta ləçəklər
        drawPetalLayer(rose, 9, 53, 45,
                new Color(145, 0, 28),
                new Color(235, 25, 55), 0.25);

        // İç ləçəklər
        drawPetalLayer(rose, 7, 37, 34,
                new Color(175, 0, 30),
                new Color(255, 48, 72), 0.50);

        // Qızılgülün mərkəzi
        rose.setPaint(new RadialGradientPaint(
                new Point2D.Double(0, -8),
                19,
                new float[]{0f, 0.45f, 1f},
                new Color[]{
                        new Color(255, 105, 100),
                        new Color(185, 0, 30),
                        new Color(65, 0, 17)
                }
        ));

        rose.fill(new Ellipse2D.Double(
                -17, -24, 34, 33
        ));

        // Mərkəzdə zərif qızılı parıltı
        rose.setColor(new Color(255, 211, 133, 220));
        rose.fill(new Ellipse2D.Double(
                -3, -20, 4, 4
        ));

        rose.dispose();

        // Gülün üzərində parıldayan sehrli nöqtələr
        for (int i = 0; i < 18; i++) {
            double angle = i * 2.399;
            double distance = 35 + 35 *
                    Math.abs(Math.sin(time + i));

            int sx = (int) (
                    cx + Math.cos(angle) * distance * ease
            );
            int sy = (int) (
                    cy + Math.sin(angle) * distance * ease
            );

            float alpha = (float) (
                    0.25 + 0.75 *
                            (0.5 + 0.5 * Math.sin(time * 2 + i))
            );

            g2.setComposite(
                    AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER, alpha
                    )
            );

            g2.setColor(new Color(255, 210, 140));
            g2.fillOval(sx, sy, 3, 3);
        }

        g2.setComposite(AlphaComposite.SrcOver);

        // Aşağıda incə, romantik yazı
        g2.setFont(new Font("Serif", Font.ITALIC, 20));
        g2.setColor(new Color(232, 174, 151));

        String text = "A rose born in darkness";
        FontMetrics fm = g2.getFontMetrics();

        g2.drawString(
                text,
                (w - fm.stringWidth(text)) / 2,
                h - 38
        );

        g2.dispose();
    }

    private void drawPetalLayer(
            Graphics2D g,
            int count,
            double length,
            double width,
            Color dark,
            Color light,
            double rotation
    ) {
        for (int i = 0; i < count; i++) {
            double angle =
                    2 * Math.PI * i / count + rotation;

            Graphics2D p = (Graphics2D) g.create();

            p.rotate(angle);
            p.translate(0, -length * 0.12);

            // İncə, ucu yumru qızılgül ləçəyi
            Path2D petal = new Path2D.Double();

            petal.moveTo(0, 0);
            petal.curveTo(
                    -width * 0.85, -length * 0.20,
                    -width * 0.65, -length * 0.82,
                    0, -length
            );
            petal.curveTo(
                    width * 0.65, -length * 0.82,
                    width * 0.85, -length * 0.20,
                    0, 0
            );
            petal.closePath();

            p.setPaint(new GradientPaint(
                    (float) -width / 2, (float) -length,
                    light,
                    (float) width / 2, 0,
                    dark
            ));

            p.fill(petal);

            // Ləçəyin üzərində incə işıq xətti
            p.setStroke(new BasicStroke(0.65f));
            p.setColor(new Color(255, 125, 125, 125));

            p.draw(new QuadCurve2D.Double(
                    0, -length * 0.12,
                    width * 0.10, -length * 0.48,
                    0, -length * 0.85
            ));

            p.dispose();
        }
    }

    private void drawLeaf(
            Graphics2D g,
            double x,
            double y,
            double angle,
            double progress
    ) {
        Graphics2D leaf = (Graphics2D) g.create();

        leaf.translate(x, y);
        leaf.rotate(angle);
        leaf.scale(progress, progress);

        Path2D shape = new Path2D.Double();

        shape.moveTo(0, 0);
        shape.quadTo(35, -35, 58, -5);
        shape.quadTo(35, 12, 0, 0);
        shape.closePath();

        leaf.setPaint(new GradientPaint(
                0, -15, new Color(130, 170, 80),
                35, 5, new Color(20, 70, 37)
        ));

        leaf.fill(shape);

        leaf.setColor(new Color(180, 210, 120, 160));
        leaf.setStroke(new BasicStroke(0.8f));
        leaf.draw(new QuadCurve2D.Double(
                0, 0, 30, -12, 55, -5
        ));

        leaf.dispose();git
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Crimson Rose");

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            frame.setSize(600, 750);
            frame.setMinimumSize(new Dimension(350, 500));
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new Main());
            frame.setVisible(true);
        });
    }
}