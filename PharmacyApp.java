import com.mongodb.client.*;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.print.*;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

// ════════════════════════════════════════════════════════════
//  ENTRY POINT
// ════════════════════════════════════════════════════════════
public class PharmacyApp {

    static MongoClient   client;
    static MongoDatabase db;
    static MongoCollection<Document> users, medicines, sales, suppliers, purchases;

    public static void main(String[] args) {
        try {
            client     = MongoClients.create("mongodb+srv://atharva:admin123@cluster0.ridvzg3.mongodb.net/pharmacyDB?retryWrites=true&w=majority");
            db         = client.getDatabase("pharmacyDB");
            users      = db.getCollection("users");
            medicines  = db.getCollection("medicines");
            sales      = db.getCollection("sales");
            suppliers  = db.getCollection("suppliers");
            purchases  = db.getCollection("purchases");

            // Re-hash any plain-text passwords that are not yet SHA-256 hashed
            for (Document u : users.find()) {
                String pwd = u.getString("password");
                if (pwd != null && pwd.length() != 64) {
                    users.updateOne(eq("_id", u.getObjectId("_id")),
                        set("password", hashPassword(pwd)));
                    System.out.println("Re-hashed password for user: " + u.getString("username"));
                }
            }

            // Seed default admin only if no users exist
            if (users.countDocuments() == 0) {
                users.insertOne(new Document("username", "atharva")
                    .append("password", hashPassword("atharva123456"))
                    .append("role",     "Admin")
                    .append("fullName", "Administrator"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "MongoDB connection failed:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(LoginPage::new);
    }

    /** SHA-256 password hashing utility */
    static String hashPassword(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(plain.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return plain;
        }
    }
}

// ════════════════════════════════════════════════════════════
//  ROUND LINE BORDER
// ════════════════════════════════════════════════════════════
class RoundLineBorder extends AbstractBorder {
    private final Color color;
    private final int thickness, radius;
    RoundLineBorder(Color c, int t, int r) { color = c; thickness = t; radius = r; }
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));
        g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
        g2.dispose();
    }
    public Insets getBorderInsets(Component c)                { return new Insets(thickness + 2, thickness + 2, thickness + 2, thickness + 2); }
    public Insets getBorderInsets(Component c, Insets insets) { insets.set(thickness + 2, thickness + 2, thickness + 2, thickness + 2); return insets; }
}

// ════════════════════════════════════════════════════════════
//  SLIM SCROLL BAR UI
// ════════════════════════════════════════════════════════════
class SlimScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
    protected void configureScrollBarColors() {
        thumbColor = new Color(UI.GOLD_DIM.getRed(), UI.GOLD_DIM.getGreen(), UI.GOLD_DIM.getBlue(), 110);
        trackColor = UI.SURFACE;
    }
    protected JButton createDecreaseButton(int o) { return zeroBtn(); }
    protected JButton createIncreaseButton(int o) { return zeroBtn(); }
    private JButton zeroBtn() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(thumbColor);
        g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
        g2.dispose();
    }
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        g.setColor(trackColor);
        g.fillRect(r.x, r.y, r.width, r.height);
    }
}

// ════════════════════════════════════════════════════════════
//  DESIGN SYSTEM
// ════════════════════════════════════════════════════════════
class UI {

    static final Color BG       = new Color(8,   10,  22);
    static final Color SURFACE  = new Color(13,  17,  36);
    static final Color CARD     = new Color(18,  24,  48);
    static final Color CARD2    = new Color(24,  32,  60);
    static final Color INPUT_BG = new Color(11,  15,  30);

    static final Color GOLD     = new Color(218, 180, 104);
    static final Color GOLD_DIM = new Color(140, 112,  58);
    static final Color GOLD_BG  = new Color(218, 180, 104, 18);
    static final Color TEAL     = new Color( 48, 205, 182);
    static final Color VIOLET   = new Color(138, 116, 240);

    static final Color SUCCESS  = new Color( 52, 211, 120);
    static final Color DANGER   = new Color(240,  82,  82);
    static final Color WARNING  = new Color(246, 190,  55);
    static final Color INFO     = new Color( 96, 180, 240);

    static final Color TEXT     = new Color(232, 238, 252);
    static final Color TEXT2    = new Color(158, 170, 202);
    static final Color MUTED    = new Color( 88, 100, 138);
    static final Color BORDER   = new Color( 34,  46,  84);
    static final Color BORDER2  = new Color( 54,  70, 112);

    static final Font F_DISPLAY = new Font("Georgia",   Font.BOLD,  26);
    static final Font F_HEADING = new Font("Georgia",   Font.BOLD,  20);
    static final Font F_TITLE   = new Font("Segoe UI",  Font.BOLD,  14);
    static final Font F_BODY    = new Font("Segoe UI",  Font.PLAIN, 13);
    static final Font F_SMALL   = new Font("Segoe UI",  Font.PLAIN, 11);
    static final Font F_MONO    = new Font("Consolas",  Font.PLAIN, 13);
    static final Font F_TAG     = new Font("Segoe UI",  Font.BOLD,  10);

    static JLabel label(String t, Font f, Color c) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l;
    }

    static JTextField field() {
        JTextField f = new JTextField() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(F_BODY); f.setOpaque(false);
        f.setBackground(INPUT_BG); f.setForeground(TEXT); f.setCaretColor(GOLD);
        f.setBorder(new CompoundBorder(new RoundLineBorder(BORDER, 1, 8), new EmptyBorder(6, 11, 6, 11)));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(new RoundLineBorder(GOLD_DIM, 1, 8), new EmptyBorder(6, 11, 6, 11)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(new RoundLineBorder(BORDER, 1, 8), new EmptyBorder(6, 11, 6, 11)));
            }
        });
        return f;
    }

    static JPasswordField passField() {
        JPasswordField f = new JPasswordField() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(F_BODY); f.setOpaque(false);
        f.setBackground(INPUT_BG); f.setForeground(TEXT); f.setCaretColor(GOLD);
        f.setBorder(new CompoundBorder(new RoundLineBorder(BORDER, 1, 8), new EmptyBorder(6, 11, 6, 11)));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(new RoundLineBorder(GOLD_DIM, 1, 8), new EmptyBorder(6, 11, 6, 11)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(new RoundLineBorder(BORDER, 1, 8), new EmptyBorder(6, 11, 6, 11)));
            }
        });
        return f;
    }

    static JTextArea textArea(int rows, int cols) {
        JTextArea ta = new JTextArea(rows, cols);
        ta.setFont(F_BODY); ta.setBackground(INPUT_BG);
        ta.setForeground(TEXT); ta.setCaretColor(GOLD);
        ta.setBorder(new EmptyBorder(6, 11, 6, 11));
        ta.setLineWrap(true); ta.setWrapStyleWord(true);
        return ta;
    }

    static JComboBox<String> combo(String... items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(F_BODY);
        c.setBackground(INPUT_BG);
        c.setForeground(TEXT);
        c.setBorder(new RoundLineBorder(BORDER, 1, 8));
        styleCombo(c);
        return c;
    }

    static void styleCombo(JComboBox<String> c) {
        c.setBackground(INPUT_BG);
        c.setForeground(TEXT);
        c.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? CARD2 : INPUT_BG);
                setForeground(isSelected ? GOLD : TEXT);
                setBorder(new EmptyBorder(5, 10, 5, 10));
                setFont(F_BODY);
                return this;
            }
        });
        c.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                JList<?> list = getComboList(c);
                if (list != null) {
                    list.setBackground(CARD);
                    list.setForeground(TEXT);
                    list.setSelectionBackground(CARD2);
                    list.setSelectionForeground(GOLD);
                }
            }
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });
    }

    static JList<?> getComboList(JComboBox<?> combo) {
        try {
            Object popup = ((javax.swing.plaf.basic.BasicComboBoxUI) combo.getUI())
                .getAccessibleChild(combo, 0);
            java.lang.reflect.Field f = popup.getClass().getDeclaredField("list");
            f.setAccessible(true);
            return (JList<?>) f.get(popup);
        } catch (Exception ex) { return null; }
    }

    static JButton button(String lbl, Color bg, Color fg) {
        JButton b = new JButton(lbl) {
            Color cur = bg;
            {
                setOpaque(false); setContentAreaFilled(false);
                setBorderPainted(false); setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e)  { cur = bg.brighter(); repaint(); }
                    public void mouseExited (MouseEvent e)  { cur = bg;            repaint(); }
                    public void mousePressed(MouseEvent e)  { cur = bg.darker();   repaint(); }
                    public void mouseReleased(MouseEvent e) { cur = bg.brighter(); repaint(); }
                });
            }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cur.darker().darker());
                g2.fillRoundRect(1, 2, getWidth() - 2, getHeight() - 1, 10, 10);
                GradientPaint gp = new GradientPaint(0, 0, cur.brighter(), 0, getHeight(), cur);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - 1, 10, 10);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(2, 1, getWidth() - 4, getHeight() / 2, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(fg);
        b.setPreferredSize(new Dimension(120, 34));
        return b;
    }

    static JButton ghostButton(String lbl, Color accent) {
        JButton b = new JButton(lbl) {
            boolean hov = false;
            {
                setOpaque(false); setContentAreaFilled(false);
                setBorderPainted(false); setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hov = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { hov = false; repaint(); }
                });
            }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hov) {
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 22));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.setColor(hov ? accent : BORDER2);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(accent);
        b.setPreferredSize(new Dimension(120, 34));
        return b;
    }

    static void styleTable(JTable t) {
        t.setFont(F_BODY);
        t.setBackground(SURFACE);
        t.setForeground(TEXT);
        t.setRowHeight(33);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(30, 40, 72));
        t.setSelectionBackground(new Color(218, 180, 104, 45));
        t.setSelectionForeground(GOLD);
        t.setFillsViewportHeight(true);
        t.setFocusable(false);
        t.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 11));
        h.setBackground(new Color(10, 14, 30));
        h.setForeground(GOLD);
        h.setReorderingAllowed(false);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GOLD_DIM));
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 38));

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable tbl, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, v, sel, foc, row, col);
                setBackground(sel
                    ? new Color(218, 180, 104, 40)
                    : row % 2 == 0 ? SURFACE : new Color(16, 22, 44));
                setForeground(sel ? GOLD : TEXT2);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
    }

    static void addFormRow(JPanel p, String lbl, JComponent field) {
        JLabel l = label(lbl.toUpperCase(), F_TAG, MUTED);
        l.setBorder(new EmptyBorder(0, 2, 0, 0));
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        p.add(field);
        p.add(Box.createVerticalStrut(12));
    }

    static void addFormRowTall(JPanel p, String lbl, JComponent field, int height) {
        JLabel l = label(lbl.toUpperCase(), F_TAG, MUTED);
        l.setBorder(new EmptyBorder(0, 2, 0, 0));
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        p.add(field);
        p.add(Box.createVerticalStrut(12));
    }

    static JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setBackground(BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    static JScrollPane scrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.getViewport().setBackground(SURFACE);
        sp.setBorder(new RoundLineBorder(BORDER, 1, 10));
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 6));
        return sp;
    }

    static JPanel statCard(String icon, String title, String value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 6)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                GradientPaint bar = new GradientPaint(0, 0, accent, 0, getHeight(),
                    new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0));
                g2.setPaint(bar);
                g2.fillRoundRect(0, 0, 3, getHeight(), 3, 3);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18));
                g2.fillOval(getWidth() - 64, -22, 90, 90);
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 20, 16, 16));

        JLabel iconLbl  = label(icon,  new Font("Segoe UI Emoji", Font.PLAIN, 18), accent);
        JLabel titleLbl = label(title, new Font("Segoe UI", Font.PLAIN, 11), TEXT2);
        JLabel valueLbl = label(value, new Font("Georgia", Font.BOLD, 24), accent);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleLbl, BorderLayout.CENTER);
        top.add(iconLbl,  BorderLayout.EAST);

        p.add(top,      BorderLayout.NORTH);
        p.add(valueLbl, BorderLayout.CENTER);
        return p;
    }

    static JPanel formCard() {
        JPanel p = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                GradientPaint gp = new GradientPaint(
                    getWidth() / 2f - 40, 0, GOLD_DIM,
                    getWidth() / 2f + 40, 0, new Color(GOLD_DIM.getRed(), GOLD_DIM.getGreen(), GOLD_DIM.getBlue(), 0));
                g2.setPaint(gp);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(getWidth() / 2 - 40, 0, getWidth() / 2 + 40, 0);
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }
}

// ════════════════════════════════════════════════════════════
//  LOGIN PAGE
// ════════════════════════════════════════════════════════════
class LoginPage extends JFrame {

    JTextField     tfUser;
    JPasswordField tfPass;
    JLabel         lblStatus;

    LoginPage() {
        setTitle("PharmaCare — Login");
        setSize(440, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UI.BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                RadialGradientPaint rg1 = new RadialGradientPaint(
                    new Point2D.Float(80, 80), 200,
                    new float[]{0f, 1f},
                    new Color[]{new Color(218, 180, 104, 18), new Color(218, 180, 104, 0)});
                g2.setPaint(rg1); g2.fillRect(0, 0, getWidth(), getHeight());
                RadialGradientPaint rg2 = new RadialGradientPaint(
                    new Point2D.Float(getWidth() - 50, getHeight() - 50), 180,
                    new float[]{0f, 1f},
                    new Color[]{new Color(48, 205, 182, 12), new Color(48, 205, 182, 0)});
                g2.setPaint(rg2); g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(218, 180, 104, 7));
                for (int x = 0; x < getWidth(); x += 22)
                    for (int y = 0; y < getHeight(); y += 22)
                        g2.fillOval(x, y, 2, 2);
                g2.dispose();
            }
        };
        setContentPane(root);

        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UI.CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(UI.GOLD);
                g2.setStroke(new BasicStroke(2f));
                int cx = getWidth() / 2;
                g2.drawLine(cx - 50, 0, cx + 50, 0);
                g2.setColor(new Color(UI.GOLD.getRed(), UI.GOLD.getGreen(), UI.GOLD.getBlue(), 55));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(42, 46, 42, 46));
        card.setPreferredSize(new Dimension(360, 490));

        tfUser = UI.field();
        tfPass = UI.passField();

        JLabel crossLbl = UI.label("✚", new Font("Segoe UI Emoji", Font.BOLD, 34), UI.GOLD);
        JLabel nameLbl  = UI.label("PharmaCare", new Font("Georgia", Font.BOLD, 28), UI.TEXT);
        JLabel tagLbl   = UI.label("Pharmacy Management System", UI.F_SMALL, UI.MUTED);
        lblStatus       = UI.label(" ", UI.F_SMALL, UI.DANGER);

        JButton btnLogin = UI.button("Sign In", UI.GOLD, UI.BG);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);

        for (JComponent c : new JComponent[]{crossLbl, nameLbl, tagLbl, btnLogin})
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(crossLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(nameLbl);
        card.add(tagLbl);
        card.add(Box.createVerticalStrut(36));
        UI.addFormRow(card, "Username", tfUser);
        UI.addFormRow(card, "Password", tfPass);
        card.add(Box.createVerticalStrut(6));
        card.add(lblStatus);
        card.add(Box.createVerticalStrut(16));
        card.add(btnLogin);

        root.add(card);
        setVisible(true);
    }

    void login() {
        String user = tfUser.getText().trim();
        String pass = new String(tfPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            lblStatus.setText("Please fill in all fields.");
            return;
        }

        // Debug output to console to help diagnose mismatches
        String hashed = PharmacyApp.hashPassword(pass);
        System.out.println("[LOGIN] Username entered : '" + user + "'");
        System.out.println("[LOGIN] Hash of input    : " + hashed);
        Document found = PharmacyApp.users.find(eq("username", user)).first();
        System.out.println("[LOGIN] User doc in DB   : " + found);

        Document d = PharmacyApp.users.find(
            and(eq("username", user), eq("password", hashed))).first();

        if (d != null) {
            new MainDashboard(d);
            dispose();
        } else {
            lblStatus.setText("Invalid username or password.");
        }
    }
}

// ════════════════════════════════════════════════════════════
//  MAIN DASHBOARD
// ════════════════════════════════════════════════════════════
class MainDashboard extends JFrame {

    JLabel lblClock;
    Document currentUser;

    MainDashboard(Document user) {
        this.currentUser = user;
        setTitle("PharmaCare");
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 640));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                g.setColor(UI.BG); g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setOpaque(true);
        setContentPane(root);
        root.add(topBar(user), BorderLayout.NORTH);
        root.add(buildSideTabs(user), BorderLayout.CENTER);

        javax.swing.Timer clock = new javax.swing.Timer(1000, e ->
            lblClock.setText(new SimpleDateFormat("EEE, dd MMM yyyy  •  HH:mm:ss").format(new Date())));
        clock.start();
        setVisible(true);
    }

    JPanel topBar(Document user) {
        JPanel bar = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UI.SURFACE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                GradientPaint gp = new GradientPaint(0, getHeight() - 1, UI.GOLD_DIM,
                    getWidth() / 3f, getHeight() - 1, new Color(UI.GOLD_DIM.getRed(), UI.GOLD_DIM.getGreen(), UI.GOLD_DIM.getBlue(), 0));
                g2.setPaint(gp);
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 24, 0, 24));
        bar.setPreferredSize(new Dimension(0, 56));

        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logo.setOpaque(false);
        logo.add(UI.label("✚", new Font("Segoe UI Emoji", Font.BOLD, 20), UI.GOLD));
        logo.add(UI.label("PharmaCare", new Font("Georgia", Font.BOLD, 18), UI.TEXT));
        bar.add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        lblClock = UI.label("", UI.F_SMALL, UI.MUTED);

        JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UI.CARD2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(UI.BORDER2);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(4, 14, 4, 14));
        String role = user.getString("role");
        Color roleColor = "Admin".equals(role) ? UI.GOLD : "Pharmacist".equals(role) ? UI.TEAL : UI.VIOLET;
        badge.add(UI.label(user.getString("fullName"), UI.F_BODY, UI.TEXT));
        badge.add(UI.label("  " + role, UI.F_TAG, roleColor));

        JButton btnOut = UI.ghostButton("Sign Out", UI.DANGER);
        btnOut.setPreferredSize(new Dimension(90, 30));
        btnOut.addActionListener(e -> { new LoginPage(); dispose(); });

        right.add(lblClock);
        right.add(badge);
        right.add(btnOut);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    JSplitPane buildSideTabs(Document user) {
        JPanel sidebar = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UI.SURFACE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UI.BORDER);
                g2.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(204, 0));
        sidebar.setBorder(new EmptyBorder(18, 0, 18, 0));

        JPanel contentHost = new JPanel(new CardLayout());
        contentHost.setBackground(UI.BG);

        String[][] tabs = {
            {"📊", "Overview"}, {"💊", "Medicines"}, {"🛒", "Billing"},
            {"📦", "Suppliers"}, {"🔄", "Purchases"}, {"📋", "Sales Log"},
            {"🔔", "Low Stock"}, {"📅", "Expiry"},
        };
        String[][] adminTabs = {{"📈", "Reports"}, {"👤", "Users"}};

        JPanel[] contentPanels = {
            new OverviewPanel(), new MedicinePanel(), new BillingPanel(),
            new SupplierPanel(), new PurchasePanel(), new SalesPanel(),
            new LowStockPanel(), new ExpiryPanel()
        };
        JPanel[] adminPanels = {new ReportsPanel(), new UserPanel()};

        ButtonGroup group = new ButtonGroup();
        int adminCount = "Admin".equals(user.getString("role")) ? adminTabs.length : 0;
        JToggleButton[] navBtns = new JToggleButton[tabs.length + adminCount];

        for (JPanel cp : contentPanels) contentHost.add(cp, cp.getClass().getSimpleName());
        if ("Admin".equals(user.getString("role")))
            for (JPanel cp : adminPanels) contentHost.add(cp, cp.getClass().getSimpleName());

        JLabel sectionLbl = UI.label("  MAIN MENU", UI.F_TAG,
            new Color(UI.MUTED.getRed(), UI.MUTED.getGreen(), UI.MUTED.getBlue(), 120));
        sectionLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sectionLbl.setBorder(new EmptyBorder(0, 18, 6, 0));
        sidebar.add(sectionLbl);

        for (int i = 0; i < tabs.length; i++) {
            final String panelName = contentPanels[i].getClass().getSimpleName();
            navBtns[i] = navButton(tabs[i][0], tabs[i][1]);
            group.add(navBtns[i]);
            navBtns[i].addActionListener(e -> ((CardLayout) contentHost.getLayout()).show(contentHost, panelName));
            sidebar.add(navBtns[i]);
        }

        if ("Admin".equals(user.getString("role"))) {
            sidebar.add(Box.createVerticalStrut(10));
            JSeparator sep = new JSeparator();
            sep.setForeground(UI.BORDER); sep.setMaximumSize(new Dimension(180, 1));
            sep.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(sep);
            sidebar.add(Box.createVerticalStrut(8));
            JLabel adminLbl = UI.label("  ADMIN", UI.F_TAG,
                new Color(UI.GOLD.getRed(), UI.GOLD.getGreen(), UI.GOLD.getBlue(), 140));
            adminLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            adminLbl.setBorder(new EmptyBorder(0, 18, 6, 0));
            sidebar.add(adminLbl);

            for (int i = 0; i < adminTabs.length; i++) {
                final String panelName = adminPanels[i].getClass().getSimpleName();
                int idx = tabs.length + i;
                navBtns[idx] = navButton(adminTabs[i][0], adminTabs[i][1]);
                group.add(navBtns[idx]);
                navBtns[idx].addActionListener(e -> ((CardLayout) contentHost.getLayout()).show(contentHost, panelName));
                sidebar.add(navBtns[idx]);
            }
        }
        sidebar.add(Box.createVerticalGlue());

        JLabel ver = UI.label("  v2.0 PharmaCare", UI.F_TAG,
            new Color(UI.MUTED.getRed(), UI.MUTED.getGreen(), UI.MUTED.getBlue(), 80));
        ver.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(ver);

        navBtns[0].setSelected(true);
        ((CardLayout) contentHost.getLayout()).show(contentHost, contentPanels[0].getClass().getSimpleName());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar, contentHost);
        split.setDividerSize(0);
        split.setEnabled(false);
        split.setBorder(null);
        split.setOpaque(false);
        return split;
    }

    JToggleButton navButton(String icon, String labelText) {
        JToggleButton b = new JToggleButton(icon + "   " + labelText) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(new Color(UI.GOLD.getRed(), UI.GOLD.getGreen(), UI.GOLD.getBlue(), 16));
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 8, 8);
                    g2.setColor(UI.GOLD);
                    g2.fillRoundRect(0, (getHeight() - 22) / 2, 3, 22, 3, 3);
                    setForeground(UI.GOLD);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 7));
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 8, 8);
                    setForeground(UI.TEXT);
                } else {
                    setForeground(UI.MUTED);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(0, 16, 0, 16));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setRolloverEnabled(true);
        return b;
    }
}

// ════════════════════════════════════════════════════════════
//  OVERVIEW PANEL
// ════════════════════════════════════════════════════════════
class OverviewPanel extends JPanel {

    JPanel grid;

    OverviewPanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleCol = new JPanel();
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
        titleCol.setOpaque(false);
        titleCol.add(UI.label("Dashboard Overview", UI.F_HEADING, UI.TEXT));
        titleCol.add(Box.createVerticalStrut(2));
        titleCol.add(UI.label("Live metrics from your pharmacy database", UI.F_SMALL, UI.MUTED));
        header.add(titleCol, BorderLayout.WEST);
        JButton btnRefresh = UI.ghostButton("↻  Refresh", UI.GOLD);
        btnRefresh.setPreferredSize(new Dimension(110, 34));
        btnRefresh.addActionListener(e -> loadStats());
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        grid = new JPanel(new GridLayout(2, 4, 14, 14));
        grid.setOpaque(false);
        loadStats();
        add(grid, BorderLayout.CENTER);
    }

    void loadStats() {
        grid.removeAll();
        long meds  = PharmacyApp.medicines.countDocuments();
        long low   = PharmacyApp.medicines.countDocuments(lt("quantity", 10));
        long sales = PharmacyApp.sales.countDocuments();

        double rev = 0;
        for (Document d : PharmacyApp.sales.find()) {
            Object t = d.get("total");
            if (t instanceof Number) rev += ((Number) t).doubleValue();
        }
        double spend = 0;
        for (Document d : PharmacyApp.purchases.find()) {
            Object t = d.get("totalCost");
            if (t instanceof Number) spend += ((Number) t).doubleValue();
        }

        long sup = PharmacyApp.suppliers.countDocuments();
        long usr = PharmacyApp.users.countDocuments();

        Calendar cal = Calendar.getInstance(); cal.add(Calendar.DAY_OF_YEAR, 30);
        String threshold = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
        String today     = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        long expiring = 0;
        for (Document d : PharmacyApp.medicines.find()) {
            String exp = d.getString("expiry");
            if (exp != null && !exp.isEmpty() && !exp.equals("YYYY-MM-DD")
                    && exp.compareTo(today) > 0 && exp.compareTo(threshold) <= 0) expiring++;
        }

        grid.add(UI.statCard("💊", "Total Medicines",  String.valueOf(meds),           UI.TEAL));
        grid.add(UI.statCard("⚠",  "Low Stock Items",  String.valueOf(low),            UI.WARNING));
        grid.add(UI.statCard("📅", "Expiring (30d)",   String.valueOf(expiring),       UI.DANGER));
        grid.add(UI.statCard("🛒", "Total Sales",      String.valueOf(sales),          UI.SUCCESS));
        grid.add(UI.statCard("₹",  "Revenue",          String.format("₹ %.2f", rev),   UI.GOLD));
        grid.add(UI.statCard("💸", "Purchase Spend",   String.format("₹ %.2f", spend), UI.VIOLET));
        grid.add(UI.statCard("📦", "Suppliers",        String.valueOf(sup),            UI.INFO));
        grid.add(UI.statCard("👤", "System Users",     String.valueOf(usr),            UI.MUTED));
        grid.revalidate(); grid.repaint();
    }
}

// ════════════════════════════════════════════════════════════
//  MEDICINE PANEL
// ════════════════════════════════════════════════════════════
class MedicinePanel extends JPanel {

    DefaultTableModel model;
    JTable table;
    JTextField tfSearch, tfName, tfPrice, tfQty, tfExpiry, tfCategory;
    JComboBox<String> cbUnit, cbCategoryFilter;

    MedicinePanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        add(topBar(), BorderLayout.NORTH);
        add(tablePane(), BorderLayout.CENTER);
        add(formPanel(), BorderLayout.EAST);
        refresh();
    }

    JPanel topBar() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 4, 0));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(UI.label("Search", UI.F_SMALL, UI.MUTED));
        tfSearch = UI.field(); tfSearch.setPreferredSize(new Dimension(200, 32));
        controls.add(tfSearch);
        controls.add(UI.label("Category", UI.F_SMALL, UI.MUTED));
        cbCategoryFilter = UI.combo("All");
        cbCategoryFilter.setPreferredSize(new Dimension(130, 32));
        loadCategories();
        controls.add(cbCategoryFilter);
        JButton btnExport = UI.ghostButton("Export CSV", UI.TEAL);
        btnExport.setPreferredSize(new Dimension(100, 32));
        btnExport.addActionListener(e -> exportCSV());
        controls.add(btnExport);

        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { refresh(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { refresh(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
        });
        cbCategoryFilter.addActionListener(e -> refresh());

        p.add(UI.label("Medicines", UI.F_HEADING, UI.TEXT), BorderLayout.WEST);
        p.add(controls, BorderLayout.EAST);
        return p;
    }

    void loadCategories() {
        cbCategoryFilter.removeAllItems();
        cbCategoryFilter.addItem("All");
        Set<String> cats = new TreeSet<>();
        for (Document d : PharmacyApp.medicines.find()) {
            String c = d.getString("category");
            if (c != null && !c.isEmpty()) cats.add(c);
        }
        cats.forEach(cbCategoryFilter::addItem);
    }

    JScrollPane tablePane() {
        model = new DefaultTableModel(
            new String[]{"Name", "Category", "Unit", "Price (₹)", "Qty", "Expiry", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UI.styleTable(table);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable tbl, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, v, sel, foc, row, col);
                String status = tbl.getModel().getValueAt(row, 6) != null
                    ? tbl.getModel().getValueAt(row, 6).toString() : "";
                if (sel)                              { setBackground(new Color(218, 180, 104, 40)); setForeground(UI.GOLD); }
                else if ("Low Stock".equals(status))  { setBackground(new Color(246, 190, 55,  28)); setForeground(UI.TEXT); }
                else if ("Expired".equals(status))    { setBackground(new Color(240,  82, 82,  28)); setForeground(UI.TEXT); }
                else                                  { setBackground(row % 2 == 0 ? UI.SURFACE : new Color(16, 22, 44)); setForeground(UI.TEXT2); }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (col == 6 && !sel) {
                    if ("Low Stock".equals(v))    setForeground(UI.WARNING);
                    else if ("Expired".equals(v)) setForeground(UI.DANGER);
                    else if ("OK".equals(v))      setForeground(UI.SUCCESS);
                }
                return this;
            }
        });
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { fillForm(); }
        });
        return UI.scrollPane(table);
    }

    JPanel formPanel() {
        JPanel p = UI.formCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 18, 20, 18));
        p.setPreferredSize(new Dimension(260, 0));

        tfName     = UI.field(); tfCategory = UI.field();
        cbUnit     = UI.combo("Tablet","Capsule","Syrup","Injection","Cream","Drops","Powder","Other");
        tfPrice    = UI.field(); tfQty = UI.field();
        tfExpiry   = UI.field(); tfExpiry.setText("YYYY-MM-DD");

        JButton btnAdd    = UI.button("Add",    UI.SUCCESS, UI.BG);
        JButton btnUpdate = UI.button("Update", UI.VIOLET,  UI.TEXT);
        JButton btnDelete = UI.button("Delete", UI.DANGER,  UI.TEXT);
        JButton btnClear  = UI.ghostButton("Clear", UI.MUTED);
        for (JButton b : new JButton[]{btnAdd, btnUpdate, btnDelete, btnClear})
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        btnAdd   .addActionListener(e -> add());
        btnUpdate.addActionListener(e -> update());
        btnDelete.addActionListener(e -> delete());
        btnClear .addActionListener(e -> clear());

        p.add(UI.label("Medicine Details", UI.F_TITLE, UI.GOLD));
        p.add(Box.createVerticalStrut(16));
        UI.addFormRow(p, "Name *",      tfName);
        UI.addFormRow(p, "Category",    tfCategory);
        UI.addFormRow(p, "Unit",        cbUnit);
        UI.addFormRow(p, "Price (₹) *", tfPrice);
        UI.addFormRow(p, "Quantity *",  tfQty);
        UI.addFormRow(p, "Expiry Date", tfExpiry);
        p.add(UI.divider()); p.add(Box.createVerticalStrut(14));
        p.add(btnAdd);    p.add(Box.createVerticalStrut(8));
        p.add(btnUpdate); p.add(Box.createVerticalStrut(8));
        p.add(btnDelete); p.add(Box.createVerticalStrut(8));
        p.add(btnClear);
        return p;
    }

    String getStatus(Document d) {
        int qty = d.getInteger("quantity") != null ? d.getInteger("quantity") : 0;
        String expiry = d.getString("expiry");
        String today  = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        if (expiry != null && !expiry.isEmpty() && !expiry.equals("YYYY-MM-DD") && expiry.compareTo(today) < 0)
            return "Expired";
        if (qty < 10) return "Low Stock";
        return "OK";
    }

    void refresh() {
        model.setRowCount(0);
        String q   = tfSearch == null ? "" : tfSearch.getText().trim();
        String cat = cbCategoryFilter == null ? "All" : Objects.toString(cbCategoryFilter.getSelectedItem(), "All");

        org.bson.conversions.Bson filter;
        if (!q.isEmpty() && !"All".equals(cat)) {
            filter = and(regex("name", q, "i"), eq("category", cat));
        } else if (!q.isEmpty()) {
            filter = regex("name", q, "i");
        } else if (!"All".equals(cat)) {
            filter = eq("category", cat);
        } else {
            filter = new Document();
        }

        for (Document d : PharmacyApp.medicines.find(filter).sort(Sorts.ascending("name")))
            model.addRow(new Object[]{d.getString("name"), d.getString("category"), d.getString("unit"),
                d.getDouble("price"), d.getInteger("quantity"), d.getString("expiry"), getStatus(d)});
    }

    void fillForm() {
        int row = table.getSelectedRow(); if (row < 0) return;
        Document d = PharmacyApp.medicines.find(eq("name", model.getValueAt(row, 0).toString())).first();
        if (d == null) return;
        tfName.setText(d.getString("name")); tfCategory.setText(d.getString("category"));
        cbUnit.setSelectedItem(d.getString("unit")); tfPrice.setText(String.valueOf(d.getDouble("price")));
        tfQty.setText(String.valueOf(d.getInteger("quantity"))); tfExpiry.setText(d.getString("expiry"));
    }

    void add() {
        if (!validateForm()) return;
        String name = tfName.getText().trim();
        if (PharmacyApp.medicines.find(eq("name", name)).first() != null) { msg("Medicine already exists."); return; }
        PharmacyApp.medicines.insertOne(buildDoc());
        msg("Added successfully."); clear(); loadCategories(); refresh();
    }

    void update() {
        int row = table.getSelectedRow(); if (row < 0) { msg("Select a row to update."); return; }
        if (!validateForm()) return;
        String orig = model.getValueAt(row, 0).toString();
        PharmacyApp.medicines.updateOne(eq("name", orig), combine(
            set("name",     tfName.getText().trim()),
            set("category", tfCategory.getText().trim()),
            set("unit",     cbUnit.getSelectedItem().toString()),
            set("price",    Double.parseDouble(tfPrice.getText().trim())),
            set("quantity", Integer.parseInt(tfQty.getText().trim())),
            set("expiry",   tfExpiry.getText().trim())));
        msg("Updated successfully."); clear(); loadCategories(); refresh();
    }

    void delete() {
        int row = table.getSelectedRow(); if (row < 0) { msg("Select a row."); return; }
        String name = model.getValueAt(row, 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Delete '" + name + "'?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            PharmacyApp.medicines.deleteOne(eq("name", name)); clear(); loadCategories(); refresh();
        }
    }

    void exportCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("medicines.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile())) {
            pw.println("Name,Category,Unit,Price,Quantity,Expiry,Status");
            for (int i = 0; i < model.getRowCount(); i++)
                pw.println(model.getValueAt(i,0) + "," + model.getValueAt(i,1) + "," + model.getValueAt(i,2) + ","
                    + model.getValueAt(i,3) + "," + model.getValueAt(i,4) + "," + model.getValueAt(i,5) + "," + model.getValueAt(i,6));
            msg("Exported successfully.");
        } catch (Exception ex) { msg("Export failed: " + ex.getMessage()); }
    }

    void clear() {
        tfName.setText(""); tfCategory.setText(""); tfPrice.setText("");
        tfQty.setText(""); tfExpiry.setText("YYYY-MM-DD");
        cbUnit.setSelectedIndex(0); table.clearSelection();
    }

    Document buildDoc() {
        return new Document("name", tfName.getText().trim())
            .append("category", tfCategory.getText().trim())
            .append("unit",     cbUnit.getSelectedItem().toString())
            .append("price",    Double.parseDouble(tfPrice.getText().trim()))
            .append("quantity", Integer.parseInt(tfQty.getText().trim()))
            .append("expiry",   tfExpiry.getText().trim());
    }

    boolean validateForm() {
        if (tfName.getText().trim().isEmpty()) { msg("Name is required."); return false; }
        try { Double.parseDouble(tfPrice.getText().trim()); } catch (Exception e) { msg("Invalid price."); return false; }
        try { Integer.parseInt(tfQty.getText().trim()); }    catch (Exception e) { msg("Invalid quantity."); return false; }
        return true;
    }

    void msg(String m) { JOptionPane.showMessageDialog(this, m); }
}

// ════════════════════════════════════════════════════════════
//  BILLING / POS PANEL
// ════════════════════════════════════════════════════════════
class BillingPanel extends JPanel {

    JComboBox<String> cbMed;
    JTextField tfQty, tfPatient, tfDiscount, tfSearch;
    DefaultTableModel cartModel;
    JLabel lblTotal, lblAfterDiscount;
    double subtotal = 0;

    BillingPanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.add(UI.label("Billing — Point of Sale", UI.F_HEADING, UI.TEXT), BorderLayout.WEST);
        add(titleBar, BorderLayout.NORTH);
        add(cartTable(), BorderLayout.CENTER);
        add(entryPanel(), BorderLayout.EAST);
    }

    JScrollPane cartTable() {
        cartModel = new DefaultTableModel(
            new String[]{"Medicine", "Unit", "Qty", "Price (₹)", "Subtotal (₹)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(cartModel);
        UI.styleTable(t);
        JPopupMenu popup = new JPopupMenu();
        JMenuItem removeItem = new JMenuItem("Remove from cart");
        removeItem.addActionListener(e -> {
            int row = t.getSelectedRow();
            if (row >= 0) {
                double sub = Double.parseDouble(cartModel.getValueAt(row, 4).toString());
                subtotal -= sub;
                cartModel.removeRow(row);
                updateTotals();
            }
        });
        popup.add(removeItem);
        t.setComponentPopupMenu(popup);
        return UI.scrollPane(t);
    }

    JPanel entryPanel() {
        JPanel p = UI.formCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 18, 20, 18));
        p.setPreferredSize(new Dimension(270, 0));

        tfPatient = UI.field(); tfDiscount = UI.field(); tfDiscount.setText("0");
        tfSearch  = UI.field();
        cbMed = new JComboBox<>();
        cbMed.setFont(UI.F_BODY); cbMed.setBackground(UI.INPUT_BG); cbMed.setForeground(UI.TEXT);
        cbMed.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        UI.styleCombo(cbMed);
        tfQty = UI.field(); tfQty.setText("1");

        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterMeds(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterMeds(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterMeds(); }
        });
        loadMeds();

        JButton btnAdd   = UI.button("Add to Cart",   UI.TEAL, UI.BG);
        JButton btnBill  = UI.button("Generate Bill", UI.GOLD, UI.BG);
        JButton btnClear = UI.ghostButton("Clear Cart", UI.MUTED);

        lblTotal         = UI.label("Subtotal: ₹0.00", new Font("Segoe UI", Font.PLAIN, 12), UI.MUTED);
        lblAfterDiscount = UI.label("₹0.00",            new Font("Georgia",  Font.BOLD,  22), UI.GOLD);

        for (JButton b : new JButton[]{btnAdd, btnBill, btnClear})
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        lblTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblAfterDiscount.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfDiscount.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateTotals(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateTotals(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateTotals(); }
        });

        btnAdd  .addActionListener(e -> addToCart());
        btnBill .addActionListener(e -> generateBill());
        btnClear.addActionListener(e -> clearCart());

        p.add(UI.label("Sales Entry", UI.F_TITLE, UI.GOLD));
        p.add(Box.createVerticalStrut(16));
        UI.addFormRow(p, "Patient Name",    tfPatient);
        UI.addFormRow(p, "Search Medicine", tfSearch);
        UI.addFormRow(p, "Medicine",        cbMed);
        UI.addFormRow(p, "Quantity",        tfQty);
        UI.addFormRow(p, "Discount (%)",    tfDiscount);
        p.add(UI.divider()); p.add(Box.createVerticalStrut(14));
        p.add(btnAdd);    p.add(Box.createVerticalStrut(8));
        p.add(btnBill);   p.add(Box.createVerticalStrut(8));
        p.add(btnClear);
        p.add(Box.createVerticalGlue());
        p.add(UI.divider()); p.add(Box.createVerticalStrut(10));
        p.add(lblTotal);
        p.add(Box.createVerticalStrut(4));
        p.add(lblAfterDiscount);
        return p;
    }

    void filterMeds() {
        String q = tfSearch.getText().trim().toLowerCase();
        cbMed.removeAllItems();
        for (Document d : PharmacyApp.medicines.find().sort(Sorts.ascending("name"))) {
            String name = d.getString("name");
            if (q.isEmpty() || name.toLowerCase().contains(q)) cbMed.addItem(name);
        }
    }

    void loadMeds() {
        cbMed.removeAllItems();
        for (Document d : PharmacyApp.medicines.find().sort(Sorts.ascending("name")))
            cbMed.addItem(d.getString("name"));
    }

    void updateTotals() {
        lblTotal.setText("Subtotal: ₹" + String.format("%.2f", subtotal));
        double disc = 0;
        try { disc = Double.parseDouble(tfDiscount.getText().trim()); } catch (Exception ignored) {}
        lblAfterDiscount.setText("₹" + String.format("%.2f", subtotal * (1 - disc / 100.0)));
    }

    void addToCart() {
        if (cbMed.getItemCount() == 0) { JOptionPane.showMessageDialog(this, "No medicine selected."); return; }
        String name = Objects.toString(cbMed.getSelectedItem(), ""); if (name.isEmpty()) return;
        int qty;
        try { qty = Integer.parseInt(tfQty.getText().trim()); if (qty <= 0) throw new Exception(); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, "Enter a valid quantity."); return; }

        Document med = PharmacyApp.medicines.find(eq("name", name)).first();
        if (med == null) { JOptionPane.showMessageDialog(this, "Medicine not found."); return; }

        int alreadyInCart = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if (name.equals(cartModel.getValueAt(i, 0).toString())) {
                alreadyInCart += Integer.parseInt(cartModel.getValueAt(i, 2).toString());
            }
        }
        int available = med.getInteger("quantity") - alreadyInCart;
        if (qty > available) {
            JOptionPane.showMessageDialog(this, "Only " + available + " available (accounting for cart).");
            return;
        }

        double price = med.getDouble("price"), sub = price * qty;
        subtotal += sub;
        cartModel.addRow(new Object[]{name, med.getString("unit"), qty, String.format("%.2f", price), String.format("%.2f", sub)});
        updateTotals(); tfQty.setText("1");
    }

    void generateBill() {
        if (cartModel.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Cart is empty."); return; }
        String patient = tfPatient.getText().trim();
        if (patient.isEmpty()) patient = "Walk-in Customer";
        double disc = 0;
        try { disc = Double.parseDouble(tfDiscount.getText().trim()); } catch (Exception ignored) {}
        double finalTotal = subtotal * (1 - disc / 100.0);
        String date = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());

        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════\n");
        sb.append("            PharmaCare            \n");
        sb.append("══════════════════════════════════\n");
        sb.append(String.format("Patient  : %s%n", patient));
        sb.append(String.format("Date     : %s%n", date));
        sb.append("──────────────────────────────────\n");
        sb.append(String.format("%-16s %4s  %8s%n", "Medicine", "Qty", "Subtotal"));
        sb.append("──────────────────────────────────\n");
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String mname = cartModel.getValueAt(i, 0).toString();
            int    qty   = Integer.parseInt(cartModel.getValueAt(i, 2).toString());
            double sub   = Double.parseDouble(cartModel.getValueAt(i, 4).toString());
            PharmacyApp.medicines.updateOne(eq("name", mname), inc("quantity", -qty));
            PharmacyApp.sales.insertOne(new Document("medicine", mname)
                .append("patient",  patient)
                .append("quantity", qty)
                .append("total",    sub)
                .append("discount", disc)
                .append("date",     date));
            sb.append(String.format("%-16s x%-3d ₹%7.2f%n", mname, qty, sub));
        }
        sb.append("──────────────────────────────────\n");
        sb.append(String.format("Subtotal           ₹%8.2f%n", subtotal));
        if (disc > 0) sb.append(String.format("Discount (%.0f%%)     -₹%7.2f%n", disc, subtotal - finalTotal));
        sb.append(String.format("TOTAL              ₹%8.2f%n", finalTotal));
        sb.append("══════════════════════════════════\n");
        sb.append("    Thank you! Get well soon.    \n");

        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Consolas", Font.PLAIN, 13)); ta.setEditable(false);
        ta.setBackground(new Color(240, 248, 255));
        Object[] options = {"Print", "Close"};
        int choice = JOptionPane.showOptionDialog(this, new JScrollPane(ta), "Bill Receipt",
            JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[1]);
        if (choice == 0) {
            try { ta.print(null, null, false, null, null, true); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage()); }
        }
        clearCart();
    }

    void clearCart() {
        cartModel.setRowCount(0); subtotal = 0; updateTotals();
        tfPatient.setText(""); tfDiscount.setText("0"); tfSearch.setText(""); loadMeds();
    }
}

// ════════════════════════════════════════════════════════════
//  SUPPLIER PANEL
// ════════════════════════════════════════════════════════════
class SupplierPanel extends JPanel {

    DefaultTableModel model;
    JTable table;
    JTextField tfName, tfContact, tfEmail, tfCity, tfAddress, tfSearch;

    SupplierPanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        tfSearch = UI.field(); tfSearch.setPreferredSize(new Dimension(220, 32));
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { refresh(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { refresh(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
        });
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchRow.setOpaque(false);
        searchRow.add(UI.label("Search", UI.F_SMALL, UI.MUTED));
        searchRow.add(tfSearch);
        top.add(UI.label("Suppliers", UI.F_HEADING, UI.TEXT), BorderLayout.WEST);
        top.add(searchRow, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(tablePane(), BorderLayout.CENTER);
        add(formPanel(), BorderLayout.EAST);
        refresh();
    }

    JScrollPane tablePane() {
        model = new DefaultTableModel(new String[]{"Name", "Contact", "Email", "City", "Address"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UI.styleTable(table);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow(); if (row < 0) return;
                Document d = PharmacyApp.suppliers.find(eq("name", model.getValueAt(row, 0).toString())).first();
                if (d == null) return;
                tfName.setText(d.getString("name"));       tfContact.setText(d.getString("contact"));
                tfEmail.setText(d.getString("email"));     tfCity.setText(d.getString("city"));
                tfAddress.setText(d.getString("address"));
            }
        });
        return UI.scrollPane(table);
    }

    JPanel formPanel() {
        JPanel p = UI.formCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 18, 20, 18));
        p.setPreferredSize(new Dimension(250, 0));

        tfName = UI.field(); tfContact = UI.field(); tfEmail = UI.field();
        tfCity = UI.field(); tfAddress = UI.field();

        JButton btnAdd    = UI.button("Add",    UI.SUCCESS, UI.BG);
        JButton btnUpdate = UI.button("Update", UI.VIOLET,  UI.TEXT);
        JButton btnDelete = UI.button("Delete", UI.DANGER,  UI.TEXT);
        JButton btnClear  = UI.ghostButton("Clear", UI.MUTED);
        for (JButton b : new JButton[]{btnAdd, btnUpdate, btnDelete, btnClear})
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        btnAdd.addActionListener(e -> {
            if (tfName.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Name required."); return; }
            if (PharmacyApp.suppliers.find(eq("name", tfName.getText().trim())).first() != null) {
                JOptionPane.showMessageDialog(this, "Supplier already exists."); return;
            }
            PharmacyApp.suppliers.insertOne(new Document("name", tfName.getText().trim())
                .append("contact", tfContact.getText().trim()).append("email", tfEmail.getText().trim())
                .append("city",    tfCity.getText().trim()).append("address", tfAddress.getText().trim()));
            clear(); refresh();
        });
        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a supplier to update."); return; }
            PharmacyApp.suppliers.updateOne(eq("name", model.getValueAt(row, 0).toString()), combine(
                set("name",    tfName.getText().trim()),    set("contact", tfContact.getText().trim()),
                set("email",   tfEmail.getText().trim()),   set("city",    tfCity.getText().trim()),
                set("address", tfAddress.getText().trim())));
            clear(); refresh();
        });
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow(); if (row < 0) return;
            String name = model.getValueAt(row, 0).toString();
            if (JOptionPane.showConfirmDialog(this, "Delete '" + name + "'?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                PharmacyApp.suppliers.deleteOne(eq("name", name)); clear(); refresh();
            }
        });
        btnClear.addActionListener(e -> clear());

        p.add(UI.label("Supplier Details", UI.F_TITLE, UI.GOLD));
        p.add(Box.createVerticalStrut(16));
        UI.addFormRow(p, "Name *",  tfName);
        UI.addFormRow(p, "Contact", tfContact);
        UI.addFormRow(p, "Email",   tfEmail);
        UI.addFormRow(p, "City",    tfCity);
        UI.addFormRow(p, "Address", tfAddress);
        p.add(UI.divider()); p.add(Box.createVerticalStrut(14));
        p.add(btnAdd);    p.add(Box.createVerticalStrut(8));
        p.add(btnUpdate); p.add(Box.createVerticalStrut(8));
        p.add(btnDelete); p.add(Box.createVerticalStrut(8));
        p.add(btnClear);
        return p;
    }

    void refresh() {
        model.setRowCount(0);
        String q = tfSearch == null ? "" : tfSearch.getText().trim();
        org.bson.conversions.Bson filter = q.isEmpty() ? new Document() : regex("name", q, "i");
        for (Document d : PharmacyApp.suppliers.find(filter).sort(Sorts.ascending("name")))
            model.addRow(new Object[]{d.getString("name"), d.getString("contact"),
                d.getString("email"), d.getString("city"), d.getString("address")});
    }

    void clear() {
        tfName.setText(""); tfContact.setText(""); tfEmail.setText("");
        tfCity.setText(""); tfAddress.setText(""); table.clearSelection();
    }
}

// ════════════════════════════════════════════════════════════
//  PURCHASE / STOCK-IN PANEL
// ════════════════════════════════════════════════════════════
class PurchasePanel extends JPanel {

    DefaultTableModel model;
    JComboBox<String> cbMed, cbSupplier;
    JTextField tfQty, tfCost, tfNotes;

    PurchasePanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel titleCol = new JPanel();
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
        titleCol.setOpaque(false);
        titleCol.add(UI.label("Purchase / Stock In", UI.F_HEADING, UI.TEXT));
        titleCol.add(UI.label("Record incoming stock and update inventory", UI.F_SMALL, UI.MUTED));
        top.add(titleCol, BorderLayout.WEST);
        JButton btnRefresh = UI.ghostButton("↻  Refresh", UI.GOLD);
        btnRefresh.setPreferredSize(new Dimension(110, 32));
        btnRefresh.addActionListener(e -> refreshTable());
        top.add(btnRefresh, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Medicine", "Supplier", "Qty", "Cost/Unit (₹)", "Total (₹)", "Notes", "Date"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(model);
        UI.styleTable(t);
        add(UI.scrollPane(t), BorderLayout.CENTER);
        add(entryPanel(), BorderLayout.EAST);
        refreshTable();
    }

    JPanel entryPanel() {
        JPanel p = UI.formCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 18, 20, 18));
        p.setPreferredSize(new Dimension(270, 0));

        cbMed      = UI.combo();
        cbSupplier = UI.combo();
        cbMed.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbSupplier.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        populateMedCombo();
        populateSupplierCombo();

        tfQty   = UI.field(); tfQty.setText("1");
        tfCost  = UI.field(); tfCost.setText("0.00");
        tfNotes = UI.field();

        JButton btnSave = UI.button("Save Purchase", UI.SUCCESS, UI.BG);
        btnSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnSave.addActionListener(e -> savePurchase());

        p.add(UI.label("Purchase Entry", UI.F_TITLE, UI.GOLD));
        p.add(Box.createVerticalStrut(16));
        UI.addFormRow(p, "Medicine *",        cbMed);
        UI.addFormRow(p, "Supplier",          cbSupplier);
        UI.addFormRow(p, "Quantity *",        tfQty);
        UI.addFormRow(p, "Cost per Unit (₹)", tfCost);
        UI.addFormRow(p, "Notes",             tfNotes);
        p.add(UI.divider()); p.add(Box.createVerticalStrut(14));
        p.add(btnSave);
        return p;
    }

    void populateMedCombo() {
        cbMed.removeAllItems();
        for (Document d : PharmacyApp.medicines.find().sort(Sorts.ascending("name")))
            cbMed.addItem(d.getString("name"));
    }

    void populateSupplierCombo() {
        cbSupplier.removeAllItems();
        cbSupplier.addItem("-- None --");
        for (Document d : PharmacyApp.suppliers.find().sort(Sorts.ascending("name")))
            cbSupplier.addItem(d.getString("name"));
    }

    void refreshTable() {
        model.setRowCount(0);
        for (Document d : PharmacyApp.purchases.find().sort(Sorts.descending("date")))
            model.addRow(new Object[]{
                d.getString("medicine"), d.getString("supplier"),
                d.getInteger("quantity"),
                String.format("%.2f", getDouble(d, "costPerUnit")),
                String.format("%.2f", getDouble(d, "totalCost")),
                d.getString("notes"), d.getString("date")
            });
    }

    void savePurchase() {
        if (cbMed.getItemCount() == 0) { JOptionPane.showMessageDialog(this, "No medicines available."); return; }
        String medName = Objects.toString(cbMed.getSelectedItem(), "");
        if (medName.isEmpty()) { JOptionPane.showMessageDialog(this, "Select a medicine."); return; }

        int qty; double cost;
        try { qty = Integer.parseInt(tfQty.getText().trim()); if (qty <= 0) throw new Exception(); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, "Invalid quantity."); return; }
        try { cost = Double.parseDouble(tfCost.getText().trim()); if (cost < 0) throw new Exception(); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, "Invalid cost."); return; }

        String supplier = Objects.toString(cbSupplier.getSelectedItem(), "");
        if ("-- None --".equals(supplier)) supplier = "";
        String date      = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());
        double totalCost = qty * cost;

        PharmacyApp.purchases.insertOne(new Document("medicine",    medName)
            .append("supplier",    supplier)
            .append("quantity",    qty)
            .append("costPerUnit", cost)
            .append("totalCost",   totalCost)
            .append("notes",       tfNotes.getText().trim())
            .append("date",        date));
        PharmacyApp.medicines.updateOne(eq("name", medName), inc("quantity", qty));

        JOptionPane.showMessageDialog(this, String.format("Stock updated: '%s' +%d units", medName, qty));

        tfQty.setText("1"); tfCost.setText("0.00"); tfNotes.setText("");
        populateMedCombo();
        populateSupplierCombo();
        refreshTable();
    }

    double getDouble(Document d, String key) {
        if (d == null) return 0.0;
        Object v = d.get(key);
        return (v instanceof Number) ? ((Number) v).doubleValue() : 0.0;
    }
}

// ════════════════════════════════════════════════════════════
//  SALES LOG PANEL
// ════════════════════════════════════════════════════════════
class SalesPanel extends JPanel {

    DefaultTableModel model;
    JTextField tfDateFrom, tfDateTo, tfSearch;

    SalesPanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(UI.label("Sales History", UI.F_HEADING, UI.TEXT), BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        tfSearch   = UI.field(); tfSearch.setPreferredSize(new Dimension(140, 30));
        tfDateFrom = UI.field(); tfDateFrom.setPreferredSize(new Dimension(100, 30)); tfDateFrom.setText("DD-MM-YYYY");
        tfDateTo   = UI.field(); tfDateTo.setPreferredSize(new Dimension(100, 30));   tfDateTo.setText("DD-MM-YYYY");
        JButton btnFilter  = UI.button("Filter",  UI.VIOLET, UI.TEXT);
        JButton btnRefresh = UI.ghostButton("↻ All", UI.MUTED);
        btnFilter.setPreferredSize(new Dimension(70, 30)); btnRefresh.setPreferredSize(new Dimension(60, 30));
        btnFilter.addActionListener(e -> refresh());
        btnRefresh.addActionListener(e -> {
            tfDateFrom.setText("DD-MM-YYYY"); tfDateTo.setText("DD-MM-YYYY");
            tfSearch.setText(""); refresh();
        });

        filters.add(UI.label("Patient", UI.F_SMALL, UI.MUTED)); filters.add(tfSearch);
        filters.add(UI.label("From",   UI.F_SMALL, UI.MUTED)); filters.add(tfDateFrom);
        filters.add(UI.label("To",     UI.F_SMALL, UI.MUTED)); filters.add(tfDateTo);
        filters.add(btnFilter); filters.add(btnRefresh);
        top.add(filters, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Medicine", "Patient", "Qty", "Total (₹)", "Discount%", "Date"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable t = new JTable(model);
        UI.styleTable(t);
        add(UI.scrollPane(t), BorderLayout.CENTER);

        JPanel summaryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UI.CARD); g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UI.BORDER); g2.drawLine(0, 0, getWidth(), 0);
                g2.dispose();
            }
        };
        summaryBar.setOpaque(false);
        JLabel lblSummary = UI.label("", UI.F_BODY, UI.GOLD);
        summaryBar.add(lblSummary);
        add(summaryBar, BorderLayout.SOUTH);

        model.addTableModelListener(e -> {
            double rev = 0;
            for (int i = 0; i < model.getRowCount(); i++) {
                try { rev += Double.parseDouble(model.getValueAt(i, 3).toString()); } catch (Exception ignored) {}
            }
            lblSummary.setText(String.format("  Records: %d   |   Total Revenue: ₹%.2f", model.getRowCount(), rev));
        });
        refresh();
    }

    void refresh() {
        model.setRowCount(0);
        String search = tfSearch.getText().trim();
        String fromStr = tfDateFrom.getText().trim();
        String toStr   = tfDateTo.getText().trim();

        boolean useFrom = !fromStr.isEmpty() && !fromStr.equals("DD-MM-YYYY");
        boolean useTo   = !toStr.isEmpty()   && !toStr.equals("DD-MM-YYYY");

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

        for (Document d : PharmacyApp.sales.find().sort(Sorts.descending("date"))) {
            if (!search.isEmpty()) {
                String pat = Objects.toString(d.getString("patient"),  "").toLowerCase();
                String med = Objects.toString(d.getString("medicine"), "").toLowerCase();
                if (!pat.contains(search.toLowerCase()) && !med.contains(search.toLowerCase())) continue;
            }

            String dateStr = Objects.toString(d.getString("date"), "");
            if ((useFrom || useTo) && dateStr.length() >= 10) {
                String datePart = dateStr.substring(0, 10);
                try {
                    Date rowDate  = sdf.parse(datePart);
                    if (useFrom) {
                        Date fromDate = sdf.parse(fromStr.substring(0, 10));
                        if (rowDate.before(fromDate)) continue;
                    }
                    if (useTo) {
                        Date toDate = sdf.parse(toStr.substring(0, 10));
                        if (rowDate.after(toDate)) continue;
                    }
                } catch (Exception ignored) {}
            }

            Object discObj = d.get("discount"); double disc  = discObj instanceof Number ? ((Number) discObj).doubleValue() : 0.0;
            Object totObj  = d.get("total");    double total = totObj  instanceof Number ? ((Number) totObj).doubleValue()  : 0.0;
            model.addRow(new Object[]{
                d.getString("medicine"), d.getString("patient"), d.getInteger("quantity"),
                String.format("%.2f", total), disc > 0 ? String.format("%.0f%%", disc) : "-",
                d.getString("date")
            });
        }
    }
}

// ════════════════════════════════════════════════════════════
//  LOW STOCK PANEL
// ════════════════════════════════════════════════════════════
class LowStockPanel extends JPanel {

    DefaultTableModel model;
    JTextField tfThreshold;

    LowStockPanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ctrl.setOpaque(false);
        ctrl.add(UI.label("Threshold", UI.F_SMALL, UI.MUTED));
        tfThreshold = UI.field(); tfThreshold.setText("10");
        tfThreshold.setPreferredSize(new Dimension(60, 30));
        JButton btnApply = UI.button("Apply", UI.WARNING, UI.BG);
        btnApply.setPreferredSize(new Dimension(70, 30));
        btnApply.addActionListener(e -> refresh());
        ctrl.add(tfThreshold); ctrl.add(btnApply);
        top.add(UI.label("Low Stock Alerts", UI.F_HEADING, UI.WARNING), BorderLayout.WEST);
        top.add(ctrl, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Name", "Category", "Qty", "Expiry", "Unit Price (₹)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(model);
        UI.styleTable(t);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, v, sel, foc, row, col);
                setBackground(sel ? new Color(218, 180, 104, 40) : new Color(246, 190, 55, 18));
                setForeground(sel ? UI.GOLD : UI.TEXT);
                if (col == 2 && !sel) setForeground(UI.WARNING);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
        add(UI.scrollPane(t), BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        model.setRowCount(0);
        int threshold = 10;
        try { threshold = Integer.parseInt(tfThreshold.getText().trim()); } catch (Exception ignored) {}
        for (Document d : PharmacyApp.medicines.find(lt("quantity", threshold)).sort(Sorts.ascending("quantity")))
            model.addRow(new Object[]{d.getString("name"), d.getString("category"),
                d.getInteger("quantity"), d.getString("expiry"),
                String.format("%.2f", d.getDouble("price") != null ? d.getDouble("price") : 0.0)});
    }
}

// ════════════════════════════════════════════════════════════
//  EXPIRY ALERT PANEL
// ════════════════════════════════════════════════════════════
class ExpiryPanel extends JPanel {

    DefaultTableModel model;
    JTextField tfDays;

    ExpiryPanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ctrl.setOpaque(false);
        ctrl.add(UI.label("Days ahead", UI.F_SMALL, UI.MUTED));
        tfDays = UI.field(); tfDays.setText("30");
        tfDays.setPreferredSize(new Dimension(60, 30));
        JButton btnApply = UI.button("Apply", UI.DANGER, UI.TEXT);
        btnApply.setPreferredSize(new Dimension(70, 30));
        btnApply.addActionListener(e -> refresh());
        ctrl.add(tfDays); ctrl.add(btnApply);
        top.add(UI.label("Expiry Alerts", UI.F_HEADING, UI.DANGER), BorderLayout.WEST);
        top.add(ctrl, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Name", "Category", "Qty", "Expiry", "Days Left"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(model);
        UI.styleTable(t);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, v, sel, foc, row, col);
                Object dObj = tbl.getModel().getValueAt(row, 4); int days = 9999;
                try { days = Integer.parseInt(dObj.toString()); } catch (Exception ignored) {}
                if (sel)            { setBackground(new Color(218, 180, 104, 40)); setForeground(UI.GOLD); }
                else if (days <= 0) { setBackground(new Color(240, 82, 82,  40)); setForeground(UI.DANGER); }
                else if (days <= 7) { setBackground(new Color(240, 82, 82,  22)); setForeground(UI.TEXT); }
                else                { setBackground(new Color(246, 190, 55, 18)); setForeground(UI.TEXT); }
                if (col == 4 && days <= 7 && !sel) setForeground(UI.DANGER);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
        add(UI.scrollPane(t), BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        model.setRowCount(0);
        int days = 30;
        try { days = Integer.parseInt(tfDays.getText().trim()); } catch (Exception ignored) {}
        Calendar cal = Calendar.getInstance(); cal.add(Calendar.DAY_OF_YEAR, days);
        String threshold = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
        String today     = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<Object[]> rows = new ArrayList<>();
        for (Document d : PharmacyApp.medicines.find()) {
            String exp = d.getString("expiry");
            if (exp == null || exp.isEmpty() || exp.equals("YYYY-MM-DD")) continue;
            if (exp.compareTo(threshold) <= 0) {
                long diff = daysBetween(today, exp);
                rows.add(new Object[]{d.getString("name"), d.getString("category"), d.getInteger("quantity"), exp, diff});
            }
        }
        rows.sort(Comparator.comparingLong(r -> (Long) r[4]));
        rows.forEach(model::addRow);
    }

    long daysBetween(String from, String to) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return (sdf.parse(to).getTime() - sdf.parse(from).getTime()) / (1000L * 60 * 60 * 24);
        } catch (Exception e) { return 9999; }
    }
}

// ════════════════════════════════════════════════════════════
//  REPORTS PANEL  (Admin only)
// ════════════════════════════════════════════════════════════
class ReportsPanel extends JPanel {

    JTextArea taOutput;

    ReportsPanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        JPanel titleCol = new JPanel(); titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS)); titleCol.setOpaque(false);
        titleCol.add(UI.label("Reports", UI.F_HEADING, UI.TEXT));
        titleCol.add(UI.label("Analytics and business insights", UI.F_SMALL, UI.MUTED));
        top.add(titleCol, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        btnPanel.setOpaque(false);
        JButton b1 = UI.button("Revenue",   UI.GOLD,    UI.BG);
        JButton b2 = UI.button("Top Meds",  UI.TEAL,    UI.BG);
        JButton b3 = UI.button("Purchases", UI.SUCCESS, UI.BG);
        JButton b4 = UI.button("Patients",  UI.VIOLET,  UI.TEXT);
        b1.addActionListener(e -> showRevenueSummary());
        b2.addActionListener(e -> showTopMedicines());
        b3.addActionListener(e -> showPurchaseSummary());
        b4.addActionListener(e -> showTopPatients());
        btnPanel.add(b1); btnPanel.add(b2); btnPanel.add(b3); btnPanel.add(b4);
        top.add(btnPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        taOutput = new JTextArea();
        taOutput.setFont(UI.F_MONO);
        taOutput.setBackground(UI.CARD); taOutput.setForeground(UI.TEXT);
        taOutput.setCaretColor(UI.GOLD); taOutput.setEditable(false);
        taOutput.setBorder(new EmptyBorder(16, 16, 16, 16));
        add(UI.scrollPane(taOutput), BorderLayout.CENTER);
    }

    void showRevenueSummary() {
        Map<String, Double> monthly = new TreeMap<>();
        for (Document d : PharmacyApp.sales.find()) {
            String date = d.getString("date"); if (date == null || date.length() < 7) continue;
            String month = date.substring(3, 10);
            Object t = d.get("total"); double v = t instanceof Number ? ((Number) t).doubleValue() : 0;
            monthly.merge(month, v, Double::sum);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════\n  REVENUE SUMMARY\n══════════════════════════════════\n");
        sb.append(String.format("%-12s  %15s%n", "Month", "Revenue (₹)"));
        sb.append("──────────────────────────────────\n");
        double grand = 0;
        for (Map.Entry<String, Double> e : monthly.entrySet()) {
            sb.append(String.format("%-12s  %15.2f%n", e.getKey(), e.getValue())); grand += e.getValue();
        }
        sb.append("──────────────────────────────────\n");
        sb.append(String.format("%-12s  %15.2f%n", "GRAND TOTAL", grand));
        taOutput.setText(sb.toString());
    }

    void showTopMedicines() {
        Map<String, Integer> counts = new HashMap<>();
        for (Document d : PharmacyApp.sales.find()) {
            String med = d.getString("medicine"); Object q = d.get("quantity");
            counts.merge(med, q instanceof Number ? ((Number) q).intValue() : 0, Integer::sum);
        }
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(counts.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════\n  TOP 10 MEDICINES\n══════════════════════════════════\n");
        sb.append(String.format("%-3s  %-20s  %10s%n", "#", "Medicine", "Units Sold"));
        sb.append("──────────────────────────────────\n");
        int rank = 1;
        for (Map.Entry<String, Integer> e : sorted) {
            if (rank > 10) break;
            sb.append(String.format("%-3d  %-20s  %10d%n", rank++, e.getKey(), e.getValue()));
        }
        taOutput.setText(sb.toString());
    }

    void showPurchaseSummary() {
        double total = 0; Map<String, Double> bySupplier = new TreeMap<>();
        for (Document d : PharmacyApp.purchases.find()) {
            Object t = d.get("totalCost"); double v = t instanceof Number ? ((Number) t).doubleValue() : 0;
            total += v;
            String sup = d.getString("supplier"); if (sup == null || sup.isEmpty()) sup = "Unknown";
            bySupplier.merge(sup, v, Double::sum);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════\n  PURCHASE SUMMARY\n══════════════════════════════════\n");
        sb.append(String.format("%-20s  %12s%n", "Supplier", "Spend (₹)"));
        sb.append("──────────────────────────────────\n");
        for (Map.Entry<String, Double> e : bySupplier.entrySet())
            sb.append(String.format("%-20s  %12.2f%n", e.getKey(), e.getValue()));
        sb.append("──────────────────────────────────\n");
        sb.append(String.format("%-20s  %12.2f%n", "TOTAL SPEND", total));
        taOutput.setText(sb.toString());
    }

    void showTopPatients() {
        Map<String, Double> spending = new HashMap<>();
        for (Document d : PharmacyApp.sales.find()) {
            String pat = d.getString("patient"); if (pat == null || pat.isEmpty()) pat = "Unknown";
            Object t = d.get("total");
            spending.merge(pat, t instanceof Number ? ((Number) t).doubleValue() : 0, Double::sum);
        }
        List<Map.Entry<String, Double>> sorted = new ArrayList<>(spending.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════\n  TOP PATIENTS\n══════════════════════════════════\n");
        sb.append(String.format("%-3s  %-20s  %12s%n", "#", "Patient", "Total Spent (₹)"));
        sb.append("──────────────────────────────────\n");
        int rank = 1;
        for (Map.Entry<String, Double> e : sorted) {
            if (rank > 15) break;
            sb.append(String.format("%-3d  %-20s  %12.2f%n", rank++, e.getKey(), e.getValue()));
        }
        taOutput.setText(sb.toString());
    }
}

// ════════════════════════════════════════════════════════════
//  USER MANAGEMENT PANEL  (Admin only)
// ════════════════════════════════════════════════════════════
class UserPanel extends JPanel {

    DefaultTableModel model;
    JTable table;
    JTextField tfUser, tfFullName;
    JPasswordField tfPass, tfNewPass;
    JComboBox<String> cbRole;

    UserPanel() {
        setBackground(UI.BG);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.add(UI.label("User Management", UI.F_HEADING, UI.TEXT), BorderLayout.WEST);
        add(titleBar, BorderLayout.NORTH);
        add(tablePane(), BorderLayout.CENTER);
        add(formPanel(), BorderLayout.EAST);
        refresh();
    }

    JScrollPane tablePane() {
        model = new DefaultTableModel(new String[]{"Username", "Full Name", "Role"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UI.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, v, sel, foc, row, col);
                setBackground(sel ? new Color(218, 180, 104, 40) : row % 2 == 0 ? UI.SURFACE : new Color(16, 22, 44));
                setForeground(sel ? UI.GOLD : UI.TEXT2);
                if (col == 2 && !sel) {
                    String r = v != null ? v.toString() : "";
                    if ("Admin".equals(r))           setForeground(UI.GOLD);
                    else if ("Pharmacist".equals(r)) setForeground(UI.TEAL);
                    else                             setForeground(UI.VIOLET);
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow(); if (row < 0) return;
                Document d = PharmacyApp.users.find(eq("username", model.getValueAt(row, 0).toString())).first();
                if (d == null) return;
                tfUser.setText(d.getString("username")); tfFullName.setText(d.getString("fullName"));
                cbRole.setSelectedItem(d.getString("role"));
            }
        });
        return UI.scrollPane(table);
    }

    JPanel formPanel() {
        JPanel p = UI.formCard();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 18, 20, 18));
        p.setPreferredSize(new Dimension(260, 0));

        tfUser = UI.field(); tfFullName = UI.field();
        tfPass = UI.passField(); tfNewPass = UI.passField();
        cbRole = UI.combo("Admin", "Pharmacist", "Cashier");

        JButton btnAdd        = UI.button("Add User",   UI.SUCCESS, UI.BG);
        JButton btnChangePass = UI.button("Change Pwd", UI.TEAL,    UI.BG);
        JButton btnDelete     = UI.button("Delete",     UI.DANGER,  UI.TEXT);
        for (JButton b : new JButton[]{btnAdd, btnChangePass, btnDelete})
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        btnAdd.addActionListener(e -> {
            String user = tfUser.getText().trim();
            String pass = new String(tfPass.getPassword()).trim();
            if (user.isEmpty() || pass.isEmpty()) { JOptionPane.showMessageDialog(this, "Username & password required."); return; }
            if (PharmacyApp.users.find(eq("username", user)).first() != null) { JOptionPane.showMessageDialog(this, "Username taken."); return; }
            PharmacyApp.users.insertOne(new Document("username", user)
                .append("password", PharmacyApp.hashPassword(pass))
                .append("fullName", tfFullName.getText().trim())
                .append("role",     Objects.toString(cbRole.getSelectedItem(), "Pharmacist")));
            clearForm(); refresh();
        });

        btnChangePass.addActionListener(e -> {
            int row = table.getSelectedRow(); if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user."); return; }
            String newPwd = new String(tfNewPass.getPassword()).trim();
            if (newPwd.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter a new password."); return; }
            PharmacyApp.users.updateOne(eq("username", model.getValueAt(row, 0).toString()),
                set("password", PharmacyApp.hashPassword(newPwd)));
            JOptionPane.showMessageDialog(this, "Password changed."); clearForm(); refresh();
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow(); if (row < 0) return;
            String uname = model.getValueAt(row, 0).toString();
            Document targetUser = PharmacyApp.users.find(eq("username", uname)).first();
            if (targetUser != null && "Admin".equals(targetUser.getString("role"))
                    && PharmacyApp.users.countDocuments(eq("role", "Admin")) <= 1) {
                JOptionPane.showMessageDialog(this, "Cannot delete the only Admin account."); return;
            }
            if (JOptionPane.showConfirmDialog(this, "Delete '" + uname + "'?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                PharmacyApp.users.deleteOne(eq("username", uname)); clearForm(); refresh();
            }
        });

        p.add(UI.label("User Details", UI.F_TITLE, UI.GOLD));
        p.add(Box.createVerticalStrut(16));
        UI.addFormRow(p, "Username *",   tfUser);
        UI.addFormRow(p, "Full Name",    tfFullName);
        UI.addFormRow(p, "Password *",   tfPass);
        UI.addFormRow(p, "New Password", tfNewPass);
        UI.addFormRow(p, "Role",         cbRole);
        p.add(UI.divider()); p.add(Box.createVerticalStrut(14));
        p.add(btnAdd);        p.add(Box.createVerticalStrut(8));
        p.add(btnChangePass); p.add(Box.createVerticalStrut(8));
        p.add(btnDelete);
        return p;
    }

    void clearForm() {
        tfUser.setText(""); tfFullName.setText("");
        tfPass.setText(""); tfNewPass.setText("");
        table.clearSelection();
    }

    void refresh() {
        model.setRowCount(0);
        for (Document d : PharmacyApp.users.find())
            model.addRow(new Object[]{d.getString("username"), d.getString("fullName"), d.getString("role")});
    }
}