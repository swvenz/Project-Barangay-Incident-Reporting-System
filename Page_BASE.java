import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared support class for the three pages (Page_LOGIN, Page_RESIDENT, Page_BRGYADMIN).
 * Holds the theme, the "database" (Update Database step), the demo accounts,
 * and small UI helpers. Every page extends this class so they all look and
 * behave the same.
 */
public abstract class Page_BASE extends JFrame {

    // ---------- Theme (colors from the flowchart) ----------
    static final Color BG     = new Color(0xFA, 0xF3, 0xEE);
    static final Color MINT   = new Color(0xB5, 0xE3, 0xD8);
    static final Color SALMON = new Color(0xEB, 0x9B, 0x82);
    static final Color YELLOW = new Color(0xFF, 0xD0, 0x5B);
    static final Color LAVEND = new Color(0x9B, 0x9F, 0xBD);
    static final Color DARK   = new Color(0x2B, 0x2B, 0x3A);
    static final Font  F_BASE  = new Font("SansSerif", Font.PLAIN, 14);
    static final Font  F_BOLD  = new Font("SansSerif", Font.BOLD, 14);
    static final Font  F_TITLE = new Font("SansSerif", Font.BOLD, 26);

    static final String[] STATUSES   = {"Pending", "Under Review", "Verified", "In Progress", "Resolved", "Rejected"};
    static final String[] CATEGORIES = {"Road / Infrastructure", "Street Light", "Garbage / Sanitation",
            "Flooding / Drainage", "Noise Complaint", "Public Safety", "Other"};
    static final String[] OFFICIALS  = {"Unassigned", "Kap. Juan Dela Cruz", "Kgd. Ana Reyes",
            "Kgd. Pedro Santos", "Tanod Duty Officer"};

    // ---------- Model ----------
    static class Report implements Serializable {
        private static final long serialVersionUID = 1L;
        int id;
        String kind;                       // "Blotter" or "Issue"
        String category, title, reporter, respondent = "", location, description;
        String incidentDate = "", dateFiled;
        String status = "Pending", assignedTo = "Unassigned", remarks = "";
    }

    // ---------- "Database" (saved to a local file) ----------
    static class Database {
        static final File FILE = new File("barangay_reports.dat");
        static List<Report> reports = new ArrayList<>();
        static int nextId = 1001;
        static boolean loaded = false;

        @SuppressWarnings("unchecked")
        static void load() {
            if (loaded) return;
            loaded = true;
            if (!FILE.exists()) { seed(); return; }
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE))) {
                reports = (List<Report>) in.readObject();
                nextId = in.readInt();
            } catch (Exception e) { reports = new ArrayList<>(); nextId = 1001; seed(); }
        }

        /** The "Update Database" step of the flowchart. */
        static void save() {
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE))) {
                out.writeObject(reports);
                out.writeInt(nextId);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not save database: " + e.getMessage());
            }
        }

        static void add(Report r) {
            r.id = nextId++;
            r.dateFiled = now();
            reports.add(r);
            save();
        }

        static Report find(int id) {
            for (Report r : reports) if (r.id == id) return r;
            return null;
        }

        static void seed() {
            Report a = new Report();
            a.kind = "Issue"; a.category = "Street Light"; a.title = "Broken street light";
            a.reporter = "Juan Dela Cruz"; a.location = "Purok 3, Mabini St.";
            a.description = "The street light near the basketball court has been off for a week.";
            add(a);
            Report b = new Report();
            b.kind = "Blotter"; b.category = "Noise Complaint"; b.title = "Blotter vs. Mr. Ramos";
            b.reporter = "Maria Santos"; b.respondent = "Mr. Ramos"; b.location = "Purok 5";
            b.incidentDate = "2026-12-10";
            b.description = "Loud karaoke past midnight for three consecutive nights.";
            b.status = "Under Review"; b.assignedTo = "Kgd. Ana Reyes";
            add(b);
        }
    }

    // username -> {password, role, full name}
    static final Map<String, String[]> USERS = new HashMap<>();
    static {
        USERS.put("juan",  new String[]{"1234", "Resident", "Juan Dela Cruz"});
        USERS.put("maria", new String[]{"1234", "Resident", "Maria Santos"});
        USERS.put("admin", new String[]{"admin123", "Barangay Admin", "Barangay Administrator"});
    }

    // ---------- Frame behaviour shared by all pages ----------
    protected Page_BASE(String title, int w, int h) {
        super(title);
        Database.load();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { endProgram(); }
        });
        setSize(w, h);
        setMinimumSize(new Dimension(Math.min(w, 560), Math.min(h, 560)));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
    }

    static void useLookAndFeel() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
    }

    /** Flowchart: Update Database -> End */
    static void endProgram() {
        Database.save();
        System.exit(0);
    }

    /** Leave this page and go back to the Login page (after saving). */
    void logout() {
        Database.save();
        dispose();
        SwingUtilities.invokeLater(() -> new Page_LOGIN().setVisible(true));
    }

    static String now() { return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()); }

    // ---------- UI helpers ----------
    static JLabel label(String t) {
        JLabel l = new JLabel(t); l.setFont(F_BOLD); l.setForeground(DARK); return l;
    }

    static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(F_BOLD); b.setBackground(bg); b.setForeground(DARK);
        b.setOpaque(true); b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(DARK, 1, true), new EmptyBorder(8, 18, 8, 18)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JTextField field() {
        JTextField f = new JTextField(); f.setFont(F_BASE);
        f.setBorder(new CompoundBorder(new LineBorder(LAVEND), new EmptyBorder(6, 8, 6, 8)));
        return f;
    }

    static JTextArea area(int rows) {
        JTextArea a = new JTextArea(rows, 20); a.setFont(F_BASE);
        a.setLineWrap(true); a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(6, 8, 6, 8));
        return a;
    }

    static JScrollPane scroll(JComponent c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(new LineBorder(LAVEND));
        return s;
    }

    static JPanel card() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(MINT, 2, true), new EmptyBorder(20, 24, 20, 24)));
        return p;
    }

    static void row(JPanel p, int y, String text, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = y; g.anchor = GridBagConstraints.NORTHWEST; g.insets = new Insets(7, 0, 7, 14);
        p.add(label(text), g);
        g = new GridBagConstraints();
        g.gridx = 1; g.gridy = y; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(7, 0, 7, 0);
        p.add(c, g);
    }

    /** Top bar with a Logout button (goes back to the Login page). */
    JPanel header(String title, String subtitle) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(SALMON);
        h.setBorder(new EmptyBorder(14, 22, 14, 22));
        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        JLabel t = new JLabel(title); t.setFont(new Font("SansSerif", Font.BOLD, 20)); t.setForeground(DARK);
        JLabel s = new JLabel(subtitle); s.setFont(F_BASE); s.setForeground(DARK);
        left.add(t); left.add(s);
        JButton out = button("Logout", YELLOW);
        out.addActionListener(e -> logout());
        h.add(left, BorderLayout.WEST);
        h.add(out, BorderLayout.EAST);
        return h;
    }

    static Color statusColor(String s) {
        switch (s) {
            case "Resolved":     return new Color(0xA8, 0xE0, 0xB4);
            case "In Progress":  return new Color(0xFF, 0xE0, 0x8A);
            case "Verified":     return MINT;
            case "Under Review": return new Color(0xD6, 0xD8, 0xEE);
            case "Rejected":     return new Color(0xF3, 0xB0, 0xA6);
            default:             return new Color(0xEE, 0xEE, 0xEE);
        }
    }

    static String describe(Report r) {
        StringBuilder sb = new StringBuilder();
        sb.append("Report No.   : ").append(r.id).append("\n");
        sb.append("Type         : ").append(r.kind).append(" - ").append(r.category).append("\n");
        sb.append("Title        : ").append(r.title).append("\n");
        sb.append("Filed by     : ").append(r.reporter).append("\n");
        if (!r.respondent.isEmpty()) sb.append("Respondent   : ").append(r.respondent).append("\n");
        if (!r.incidentDate.isEmpty()) sb.append("Incident date: ").append(r.incidentDate).append("\n");
        sb.append("Location     : ").append(r.location).append("\n");
        sb.append("Date filed   : ").append(r.dateFiled).append("\n");
        sb.append("Status       : ").append(r.status).append("\n");
        sb.append("Assigned to  : ").append(r.assignedTo).append("\n");
        sb.append("\nDescription:\n").append(r.description).append("\n");
        sb.append("\nOfficial remarks:\n").append(r.remarks.isEmpty() ? "(none yet)" : r.remarks);
        return sb.toString();
    }

    static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** Table whose Status column (statusCol) is colour-coded. */
    static JTable makeTable(DefaultTableModel model, int statusCol) {
        JTable t = new JTable(model);
        t.setFont(F_BASE); t.setRowHeight(28);
        t.setSelectionBackground(LAVEND); t.setSelectionForeground(DARK);
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(F_BOLD);
        t.getTableHeader().setBackground(MINT);
        t.getTableHeader().setForeground(DARK);
        t.getColumnModel().getColumn(statusCol).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                l.setHorizontalAlignment(CENTER);
                if (!sel) l.setBackground(statusColor(String.valueOf(v)));
                return l;
            }
        });
        t.getColumnModel().getColumn(0).setMaxWidth(70);
        return t;
    }

    static Report selected(JTable t) {
        int r = t.getSelectedRow();
        if (r < 0) return null;
        int id = (Integer) t.getModel().getValueAt(t.convertRowIndexToModel(r), 0);
        return Database.find(id);
    }
}