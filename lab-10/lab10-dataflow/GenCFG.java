import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Generates a correct CFG image for bonus() function.
 */
public class GenCFG {

    static final Color NODE_FILL   = new Color(0xCC, 0xE5, 0xFF);
    static final Color NODE_BORDER = new Color(0x33, 0x66, 0x99);
    static final Color BG          = Color.WHITE;
    static final Font  LABEL_FONT  = new Font("SansSerif", Font.PLAIN, 13);
    static final Font  EDGE_FONT   = new Font("SansSerif", Font.PLAIN, 11);
    static final int   W = 1150, H = 1200;

    // Node centers (x, y), width, height, label
    static int[][] nodes; // [x, y, w, h]
    static String[] labels;
    static final int
        N31=0, N33=1, N3537=2, N38=3, N39=4,
        N4041=5, N46=6, N42=7, N43=8,
        N49=9, N50=10, N51=11, N53=12, N54=13, N56=14;

    public static void main(String[] args) throws Exception {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Fill background
        g.setColor(BG);
        g.fillRect(0, 0, W, H);

        // Define node positions: [cx, cy, w, h]
        int nw1=320, nh=38, nw2=200;
        nodes = new int[][]{
            {475, 55,  420, nh},     // N31
            {230, 120, 200, nh},     // N33
            {620, 120, 240, nh},     // N3537
            {475, 200, 240, nh},     // N38  (loop head)
            {475, 270, 120, nh},     // N39
            {320, 350, 210, 50},     // N4041
            {660, 350, 140, nh},     // N46
            {360, 435, 180, nh},     // N42
            {340, 510, 160, nh},     // N43
            {475, 650, 140, nh},     // N49
            {475, 720, 230, nh},     // N50
            {285, 795, 130, nh},     // N51
            {660, 795, 140, nh},     // N53
            {440, 870, 200, nh},     // N54
            {475, 940, 150, nh},     // N56
        };
        labels = new String[]{
            "32: attendance == null || threshold < 0?",
            "33: throw IllegalArgException",
            "35\u201337: init present=0, streak=0, best=0",
            "38: for each a (next element?)",
            "39: a > 0?",
            "40\u201341: present++\nstreak++",
            "46: streak = 0",
            "42: streak > best?",
            "43: best = streak",
            "49: score = 0",
            "50: present \u2265 threshold?",
            "51: score = 5",
            "53: best \u2265 5?",
            "54: score = score + 3",
            "56: return score",
        };

        // Draw edges first (behind nodes)
        g.setStroke(new BasicStroke(1.6f));
        g.setFont(EDGE_FONT);

        // 32 -> 33 (T, invalid input)
        drawArrow(g, cx(N31)-nw1/2, cy(N31), cx(N33)+100, cy(N33)-nh/2, "T");
        // 32 -> 35-37 (F, valid input)
        drawArrow(g, cx(N31)+60, cy(N31)+nh/2, cx(N3537)-20, cy(N3537)-nh/2, "F");
        // 3537 -> 38
        drawArrow(g, cx(N3537), cy(N3537)+nh/2, cx(N38), cy(N38)-nh/2, null);
        // 38 -> 39 (T, has next)
        drawArrow(g, cx(N38), cy(N38)+nh/2, cx(N39), cy(N39)-nh/2, "T / has next");
        // 38 -> 49 (F / loop done) — left side curved
        drawCurvedLeft(g, N38, N49, "F/loop done");
        // 39 -> 4041 (T, a>0, left)
        drawArrow(g, cx(N39)-30, cy(N39)+nh/2, cx(N4041)+60, cy(N4041)-25, "T (a>0)");
        // 39 -> 46 (F, a<=0, right)
        drawArrow(g, cx(N39)+40, cy(N39)+nh/2, cx(N46)-30, cy(N46)-nh/2, "F (a\u22640)");
        // 4041 -> 42
        drawArrow(g, cx(N4041), cy(N4041)+25, cx(N42)-10, cy(N42)-nh/2, null);
        // 42 -> 43 (T)
        drawArrow(g, cx(N42), cy(N42)+nh/2, cx(N43), cy(N43)-nh/2, "T (streak>best)");
        // 42 -> 38 (F) — right curved back-edge
        drawCurvedRight(g, N42, N38, "F");
        // 43 -> 38 — left curved back-edge (CRITICAL: 43 loops back to 38, not to 49)
        drawCurvedLeft2(g, N43, N38, "next");
        // 46 -> 38 — reset/recovery path continues at the loop head
        drawCurvedRightUp(g, N46, N38, "next");
        // 49 -> 50
        drawArrow(g, cx(N49), cy(N49)+nh/2, cx(N50), cy(N50)-nh/2, null);
        // 50 -> 51 (T, left)
        drawArrow(g, cx(N50)-80, cy(N50)+nh/2, cx(N51)+30, cy(N51)-nh/2, "T");
        // 50 -> 53 (F, right)
        drawArrow(g, cx(N50)+90, cy(N50)+nh/2, cx(N53)-30, cy(N53)-nh/2, "F");
        // 51 -> 53 (horizontal right)
        drawArrow(g, cx(N51)+65, cy(N51), cx(N53)-70, cy(N53), null);
        // 53 -> 54 (T, best>=5)
        drawArrow(g, cx(N53)-50, cy(N53)+nh/2, cx(N54)+60, cy(N54)-nh/2, "T (best\u22655)");
        // 53 -> 56 (F, right side skip)
        drawCurvedRight2(g, N53, N56, "F");
        // 54 -> 56
        drawArrow(g, cx(N54), cy(N54)+nh/2, cx(N56)+20, cy(N56)-nh/2, null);

        // Draw nodes on top
        for (int i = 0; i < nodes.length; i++) {
            drawNode(g, i);
        }

        g.setFont(EDGE_FONT);
        g.setColor(new Color(0x33, 0x33, 0x33));
        g.drawString("DU path 46->38(T)->39(T)->40->41: DU_streak_def46_use41_afterReset", 90, 1040);

        // Title
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(Color.BLACK);
        FontMetrics fm = g.getFontMetrics();
        String title = "Control Flow Graph - bonus()";
        g.drawString(title, (W - fm.stringWidth(title))/2, 25);

        g.dispose();
        ImageIO.write(img, "PNG", new File("cfg-bonus.png"));
        System.out.println("Done: cfg-bonus.png");
    }

    static int cx(int n) { return nodes[n][0]; }
    static int cy(int n) { return nodes[n][1]; }
    static int nw(int n) { return nodes[n][2]; }
    static int nh(int n) { return nodes[n][3]; }

    static void drawNode(Graphics2D g, int n) {
        int x = nodes[n][0] - nodes[n][2]/2;
        int y = nodes[n][1] - nodes[n][3]/2;
        int w = nodes[n][2];
        int h = nodes[n][3];
        // Shadow
        g.setColor(new Color(0,0,0,30));
        g.fillRoundRect(x+3, y+3, w, h, 12, 12);
        // Fill
        g.setColor(NODE_FILL);
        g.fillRoundRect(x, y, w, h, 12, 12);
        // Border
        g.setColor(NODE_BORDER);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, w, h, 12, 12);
        // Text
        g.setColor(new Color(0x1a, 0x1a, 0x2e));
        g.setFont(LABEL_FONT);
        String lbl = labels[n];
        String[] lines = lbl.split("\n");
        FontMetrics fm = g.getFontMetrics();
        int totalH = lines.length * fm.getHeight();
        int startY = nodes[n][1] - totalH/2 + fm.getAscent();
        for (String line : lines) {
            int tw = fm.stringWidth(line);
            g.drawString(line, nodes[n][0] - tw/2, startY);
            startY += fm.getHeight();
        }
    }

    static void drawArrow(Graphics2D g, int x1, int y1, int x2, int y2, String lbl) {
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(x1, y1, x2, y2);
        drawArrowHead(g, x1, y1, x2, y2);
        if (lbl != null) {
            g.setFont(EDGE_FONT);
            g.setColor(new Color(0x33, 0x33, 0x33));
            int mx = (x1+x2)/2, my = (y1+y2)/2;
            FontMetrics fm = g.getFontMetrics();
            g.drawString(lbl, mx - fm.stringWidth(lbl)/2, my - 3);
        }
    }

    static void drawArrowHead(Graphics2D g, int x1, int y1, int x2, int y2) {
        double angle = Math.atan2(y2-y1, x2-x1);
        int al = 10;
        double da = 0.4;
        int ax1 = (int)(x2 - al*Math.cos(angle-da));
        int ay1 = (int)(y2 - al*Math.sin(angle-da));
        int ax2 = (int)(x2 - al*Math.cos(angle+da));
        int ay2 = (int)(y2 - al*Math.sin(angle+da));
        g.fillPolygon(new int[]{x2,ax1,ax2}, new int[]{y2,ay1,ay2}, 3);
    }

    // 38 -> 49: big left-side curve (loop exit, bypass entire loop body)
    static void drawCurvedLeft(Graphics2D g, int from, int to, String lbl) {
        int x1 = cx(from) - nw(from)/2;
        int y1 = cy(from);
        int x2 = cx(to) - nw(to)/2 - 5;
        int y2 = cy(to);
        int ctrlX = 85, ctrlY = (y1+y2)/2;
        QuadCurve2D curve = new QuadCurve2D.Float(x1,y1, ctrlX,ctrlY, x2,y2);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(curve);
        // arrowhead at end
        double dx = x2 - ctrlX, dy = y2 - ctrlY;
        double len = Math.sqrt(dx*dx+dy*dy);
        double ax = x2 - 10*dx/len, ay = y2 - 10*dy/len;
        double da = 0.4;
        double ang = Math.atan2(dy,dx);
        g.fillPolygon(
            new int[]{x2,(int)(ax-10*Math.cos(ang-da)),(int)(ax-10*Math.cos(ang+da))},
            new int[]{y2,(int)(ay-10*Math.sin(ang-da)),(int)(ay-10*Math.sin(ang+da))}, 3);
        if (lbl != null) {
            g.setFont(EDGE_FONT);
            g.setColor(new Color(0x33,0x33,0x33));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(lbl, ctrlX - fm.stringWidth(lbl) - 5, ctrlY);
        }
    }

    // 42 -> 38: right-side back curve (streak<=best, skip update)
    static void drawCurvedRight(Graphics2D g, int from, int to, String lbl) {
        int x1 = cx(from) + nw(from)/2;
        int y1 = cy(from);
        int x2 = cx(to) + nw(to)/2 + 5;
        int y2 = cy(to);
        int ctrlX = 870, ctrlY = (y1+y2)/2;
        QuadCurve2D curve = new QuadCurve2D.Float(x1,y1, ctrlX,ctrlY, x2,y2);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(curve);
        double dx = x2 - ctrlX, dy = y2 - ctrlY;
        double len = Math.sqrt(dx*dx+dy*dy);
        double ax = x2 - 10*dx/len, ay = y2 - 10*dy/len;
        double da=0.4, ang=Math.atan2(dy,dx);
        g.fillPolygon(
            new int[]{x2,(int)(ax-10*Math.cos(ang-da)),(int)(ax-10*Math.cos(ang+da))},
            new int[]{y2,(int)(ay-10*Math.sin(ang-da)),(int)(ay-10*Math.sin(ang+da))}, 3);
        if (lbl != null) {
            g.setFont(EDGE_FONT);
            g.setColor(new Color(0x33,0x33,0x33));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(lbl, ctrlX - fm.stringWidth(lbl) - 5, ctrlY);
        }
    }

    // 43 -> 38: left-side back curve (after best update, go back to loop head)
    static void drawCurvedLeft2(Graphics2D g, int from, int to, String lbl) {
        int x1 = cx(from) - nw(from)/2;
        int y1 = cy(from);
        int x2 = cx(to) - 30;
        int y2 = cy(to) + nh(to)/2;
        int ctrlX = 120, ctrlY = (y1+y2)/2;
        QuadCurve2D curve = new QuadCurve2D.Float(x1,y1, ctrlX,ctrlY, x2,y2);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(curve);
        double dx = x2 - ctrlX, dy = y2 - ctrlY;
        double len = Math.sqrt(dx*dx+dy*dy);
        double ax = x2 - 10*dx/len, ay = y2 - 10*dy/len;
        double da=0.4, ang=Math.atan2(dy,dx);
        g.fillPolygon(
            new int[]{x2,(int)(ax-10*Math.cos(ang-da)),(int)(ax-10*Math.cos(ang+da))},
            new int[]{y2,(int)(ay-10*Math.sin(ang-da)),(int)(ay-10*Math.sin(ang+da))}, 3);
        if (lbl != null) {
            g.setFont(EDGE_FONT);
            g.setColor(new Color(0x33,0x33,0x33));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(lbl, ctrlX - fm.stringWidth(lbl) - 5, ctrlY);
        }
    }

    // 46 -> 38: right-side back curve
    static void drawCurvedRightUp(Graphics2D g, int from, int to, String lbl) {
        int x1 = cx(from) + nw(from)/2;
        int y1 = cy(from);
        int x2 = cx(to) + nw(to)/2 + 5;
        int y2 = cy(to);
        int ctrlX = 985, ctrlY = (y1+y2)/2;
        QuadCurve2D curve = new QuadCurve2D.Float(x1,y1, ctrlX,ctrlY, x2,y2);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(curve);
        double dx = x2-ctrlX, dy = y2-ctrlY;
        double len = Math.sqrt(dx*dx+dy*dy);
        double ax = x2-10*dx/len, ay = y2-10*dy/len;
        double da=0.4, ang=Math.atan2(dy,dx);
        g.fillPolygon(
            new int[]{x2,(int)(ax-10*Math.cos(ang-da)),(int)(ax-10*Math.cos(ang+da))},
            new int[]{y2,(int)(ay-10*Math.sin(ang-da)),(int)(ay-10*Math.sin(ang+da))}, 3);
        if (lbl != null) {
            g.setFont(EDGE_FONT);
            g.setColor(new Color(0x33,0x33,0x33));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(lbl, ctrlX - fm.stringWidth(lbl) - 5, ctrlY);
        }
    }

    // 53 -> 56: right-side skip curve (F branch)
    static void drawCurvedRight2(Graphics2D g, int from, int to, String lbl) {
        int x1 = cx(from) + nw(from)/2;
        int y1 = cy(from);
        int x2 = cx(to) + 30;
        int y2 = cy(to) - nh(to)/2;
        int ctrlX = 985, ctrlY = (y1+y2)/2;
        QuadCurve2D curve = new QuadCurve2D.Float(x1,y1, ctrlX,ctrlY, x2,y2);
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(curve);
        double dx = x2-ctrlX, dy = y2-ctrlY;
        double len = Math.sqrt(dx*dx+dy*dy);
        double ax = x2-10*dx/len, ay = y2-10*dy/len;
        double da=0.4, ang=Math.atan2(dy,dx);
        g.fillPolygon(
            new int[]{x2,(int)(ax-10*Math.cos(ang-da)),(int)(ax-10*Math.cos(ang+da))},
            new int[]{y2,(int)(ay-10*Math.sin(ang-da)),(int)(ay-10*Math.sin(ang+da))}, 3);
        if (lbl != null) {
            g.setFont(EDGE_FONT);
            g.setColor(new Color(0x33,0x33,0x33));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(lbl, ctrlX - fm.stringWidth(lbl) - 5, ctrlY);
        }
    }
}
