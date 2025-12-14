import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;

class CertificateGenerator {

    
    public static File generateCertificatePNG(
            String name,
            int correct,
            int total,
            double percent,
            String medalPath,
            String logoPath
    ) {

        int width = 1200;
        int height = 850;

        BufferedImage img =
                new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        try {
            // Anti-aliasing
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Background
            g.setColor(new Color(245, 245, 250));
            g.fillRect(0, 0, width, height);

            // Border
            int margin = 40;
            g.setColor(new Color(40, 40, 40));
            Stroke oldStroke = g.getStroke();
            g.setStroke(new BasicStroke(6));
            g.drawRoundRect(
                    margin,
                    margin,
                    width - 2 * margin,
                    height - 2 * margin,
                    30,
                    30
            );
            g.setStroke(oldStroke);

            // Inner decorative border
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(
                    margin + 14,
                    margin + 14,
                    width - 2 * (margin + 14),
                    height - 2 * (margin + 14),
                    20,
                    20
            );

            if (logoPath != null) {
                try {
                    File logoFile = new File(logoPath);
                    if (logoFile.exists()) {
                        Image logo = ImageIO.read(logoFile);

                        int logoW = 150;
                        int logoH = 150;
                        Image scaledLogo =
                                logo.getScaledInstance(
                                        logoW,
                                        logoH,
                                        Image.SCALE_SMOOTH
                                );

                        int logoX = 70;
                        int logoY = 70;

                        g.drawImage(scaledLogo, logoX, logoY, null);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

           
            Font headerFont = new Font("Serif", Font.BOLD, 42);
            g.setFont(headerFont);
            g.setColor(new Color(30, 30, 80));
            drawCenteredString(
                    g,
                    "Certificate of Achievement",
                    new Rectangle(0, 190, width, 50),
                    headerFont
            );

            Font orgFont = new Font("SansSerif", Font.PLAIN, 20);
            g.setFont(orgFont);
            g.setColor(new Color(60, 60, 60));
            drawCenteredString(
                    g,
                    "Presented to",
                    new Rectangle(0, 240, width, 30),
                    orgFont
            );

            
            Font nameFont = new Font("Serif", Font.BOLD, 36);
            g.setFont(nameFont);
            g.setColor(new Color(10, 10, 40));
            drawCenteredString(
                    g,
                    name,
                    new Rectangle(0, 285, width, 50),
                    nameFont
            );

            Font detailsFont = new Font("SansSerif", Font.PLAIN, 24);
            g.setFont(detailsFont);

            String scoreLine = "Score: " + correct + " / " + total;
            String percentLine =
                    String.format("Percentage: %.2f%%", percent);

            int detailsY = 355;
            drawCenteredString(
                    g,
                    scoreLine,
                    new Rectangle(0, detailsY, width, 30),
                    detailsFont
            );
            drawCenteredString(
                    g,
                    percentLine,
                    new Rectangle(0, detailsY + 35, width, 30),
                    detailsFont
            );

           
            if (medalPath != null) {
                try {
                    File mfile = new File(medalPath);
                    if (mfile.exists()) {
                        Image medal = ImageIO.read(mfile);

                        int medalW = 220;
                        int medalH = 220;

                        Image scaled =
                                medal.getScaledInstance(
                                        medalW,
                                        medalH,
                                        Image.SCALE_SMOOTH
                                );

                        int medalX = width / 2 - medalW / 2;
                        int medalY = 430;

                        g.drawImage(scaled, medalX, medalY, null);
                    }
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }

            
            Font congratsFont =
                    new Font("SansSerif",
                            Font.ITALIC | Font.BOLD,
                            22);
            g.setFont(congratsFont);
            g.setColor(new Color(40, 40, 40));
            drawCenteredString(
                    g,
                    "Congratulations on your performance!",
                    new Rectangle(0, 670, width, 30),
                    congratsFont
            );

            Font footerFont = new Font("SansSerif", Font.PLAIN, 18);
            g.setFont(footerFont);
            String dateStr =
                    new SimpleDateFormat("dd MMMM yyyy")
                            .format(new Date());
            g.drawString("Date: " + dateStr, 100, height - 120);

            
            int sigX = width - 380;
            int sigY = height - 160;
            g.drawLine(sigX, sigY, sigX + 260, sigY);
            g.drawString("Authorized Signature", sigX + 40, sigY + 22);

            
            String safeUser =
                    name.replaceAll("[^a-zA-Z0-9_-]", "_");
            String ts =
                    new SimpleDateFormat("yyyyMMdd_HHmmss")
                            .format(new Date());
            String fname =
                    "certificate_" + safeUser + "_" + ts + ".png";

            File out = new File(fname);
            ImageIO.write(img, "png", out);

            
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(out);
                }
            } catch (Exception ignored) {
            }

            return out;

        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        } finally {
            g.dispose();
        }
    }

    
    private static void drawCenteredString(
            Graphics2D g,
            String text,
            Rectangle rect,
            Font font
    ) {
        FontMetrics metrics = g.getFontMetrics(font);
        int x =
                rect.x +
                        (rect.width - metrics.stringWidth(text)) / 2;
        int y =
                rect.y +
                        ((rect.height - metrics.getHeight()) / 2)
                        + metrics.getAscent();
        g.setFont(font);
        g.drawString(text, x, y);
    }
}