// package (Add path or folder path to enalble the system to look for the other files. After that, activate this package code);

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Page_BASE extends JPanel {


    public static final int PAGE_W = 1100;
    public static final int PAGE_H = 700;

    public static final Color LIME = new Color(0xB8F55E);
    public static final Color LIME_LT = new Color(0xEAFBC9);
    public static final Color INK = new Color(0x1E222B);
    public static final Color BG = new Color(0xF6F7F8);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color LINE = new Color(0xD9DCE1);

    public static final String[] STATUSES = {"Submitted", "Under Review", "In Progress", "Resolved"};
    public static final String[] URGENCIES = {"Low", "Medium", "High"};

    public static final AnimatedPanel root = new AnimatedPanel();

    // Animation modes
    public static final int FADE = 0;          
    public static final int SLIDE_LEFT = 1;    
    public static final int SLIDE_RIGHT = 2;   
    public static final int NONE = 3;          
    public static final int INTRO = 220;       

    public static String[] currentUser;
    public static ArrayList<String[]> users = new ArrayList<String[]>();
    public static ArrayList<Incident> reports = new ArrayList<Incident>();
    public static ArrayList<LogEntry> dbLog = new ArrayList<LogEntry>();
    public static int caseCounter = 49;

    public static class Incident {
        public String id, kind, category, title, reporter, reporterUser, location, description, media;
        public String date, urgency, status, assignedTo = "Unassigned", note = "";
        public boolean verified = false;

        public Incident(String id, String kind, String category, String title, String reporter,
                        String reporterUser, String location, String description, String media,
                        String date, String urgency, String status) {
            this.id = id; this.kind = kind; this.category = category; this.title = title;
            this.reporter = reporter; this.reporterUser = reporterUser; this.location = location;
            this.description = description; this.media = media; this.date = date;
            this.urgency = urgency; this.status = status;
        }
    }

    public static class LogEntry {
        public String title, detail;
        public LocalDateTime time;

        public LogEntry(String title, String detail, LocalDateTime time) {
            this.title = title; this.detail = detail; this.time = time;
        }
    }

    // Sample user data 
    static {
        users.add(new String[]{"resident", "1234", "Rick Astley", "Herrera St.", "resident"});
        users.add(new String[]{"admin", "admin123", "Cardo Dalisay", "Barangay Hall", "admin"});

        reports.add(new Incident("#2026-040", "Issue", "Sanitation", "Uncollected Garbage", "Ana Reyes", "ana",
                "Purok 5, Rizal St.", "Garbage has not been collected for over a week.", "", daysAgo(9), "Medium", "Under Review"));
        reports.add(new Incident("#2026-041", "Blotter", "Property Dispute", "Boundary Fence Dispute", "Pedro Santos", "pedro",
                "Purok 2, Mabini St.", "Neighbor built a fence that extends into our lot line.", "", daysAgo(8), "Medium", "In Progress"));
        reports.add(new Incident("#2026-042", "Issue", "Infrastructure", "Damaged Streetlight", "Juan Dela Cruz", "resident",
                "Purok 3, Bonifacio St.", "The streetlight near the basketball court is damaged.", "", daysAgo(7), "Medium", "Resolved"));
        reports.add(new Incident("#2026-043", "Issue", "Public Nuisance", "Noise Complaint", "Juan Dela Cruz", "resident",
                "Purok 3, Sampaguita St.", "Loud karaoke every night past 11 PM.", "", daysAgo(5), "Medium", "In Progress"));
        reports.add(new Incident("#2026-044", "Blotter", "Physical Altercation", "Fight Near Sari-sari Store", "Mario Lopez", "mario",
                "Purok 1, Plaza", "Two residents had a fistfight outside the store.", "", daysAgo(4), "High", "Submitted"));
        reports.add(new Incident("#2026-045", "Issue", "Infrastructure", "Road Obstruction", "Juan Dela Cruz", "resident",
                "Purok 3, Main Road", "Construction materials are blocking half of the road.", "road_photo.jpg", daysAgo(3), "High", "Under Review"));
        reports.add(new Incident("#2026-046", "Issue", "Safety", "Flooded Street", "Liza Mercado", "liza",
                "Purok 4, Riverside", "Street floods even with light rain.", "", daysAgo(2), "High", "In Progress"));
        reports.add(new Incident("#2026-047", "Blotter", "Harassment", "Verbal Harassment", "Carla Dizon", "carla",
                "Purok 6, Luna St.", "A neighbor repeatedly shouts threats at my family.", "", daysAgo(1), "Medium", "Submitted"));
        reports.add(new Incident("#2026-048", "Issue", "Infrastructure", "Drainage Overflow", "Juan Dela Cruz", "resident",
                "Purok 3, Sampaguita St.", "Drainage is clogged and overflowing.", "", daysAgo(0), "High", "Submitted"));

        dbLog.add(new LogEntry("Record Updated Successfully", "Case #2026-042 set to Resolved.", LocalDateTime.now().minusHours(3)));
        dbLog.add(new LogEntry("Record Updated Successfully", "Case #2026-043 set to In Progress.", LocalDateTime.now().minusHours(2)));
    }

    public Page_BASE() {
        setLayout(null);
        setBackground(BG);
        setPreferredSize(new Dimension(PAGE_W, PAGE_H));
    }

    public static void showPage(JPanel page) {
        root.swap(page, FADE);
    }

    public static void showPage(JPanel page, int mode) {
        root.swap(page, mode);
    }

    public static class AnimatedPanel extends JPanel {
        private BufferedImage oldImage;
        private boolean animating = false;
        private int mode = FADE;
        private float progress = 0f;
        private long startTime;
        private Timer timer;

        public AnimatedPanel() {
            super(new BorderLayout());
            setBackground(BG);
        }

        public void swap(JComponent newContent, int newMode) {
            if (timer != null) timer.stop();
            animating = false;

            BufferedImage snapshot = null;
            if (newMode != NONE && getWidth() > 0 && getHeight() > 0 && getComponentCount() > 0) {
                snapshot = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g = snapshot.createGraphics();
                g.setColor(BG);
                g.fillRect(0, 0, getWidth(), getHeight());
                paintChildren(g);
                g.dispose();
            }

            removeAll();
            add(newContent, BorderLayout.CENTER);
            validate();
            if (snapshot == null) {
                repaint();
                return;
            }

            oldImage = snapshot;
            mode = newMode;
            progress = 0f;
            animating = true;
            startTime = System.currentTimeMillis();
            timer = new Timer(15, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    progress = Math.min(1f, (System.currentTimeMillis() - startTime) / 350f);
                    if (progress >= 1f) {
                        animating = false;
                        oldImage = null;
                        timer.stop();
                    }
                    repaint();
                }
            });
            timer.start();
        }

        protected void paintChildren(Graphics g0) {
            if (!animating) {
                super.paintChildren(g0);
                return;
            }
            int w = getWidth(), h = getHeight();

            BufferedImage live = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D lg = live.createGraphics();
            lg.setColor(BG);
            lg.fillRect(0, 0, w, h);
            super.paintChildren(lg);
            lg.dispose();

            Graphics2D g = (Graphics2D) g0.create();
            g.setColor(BG);
            g.fillRect(0, 0, w, h);
            if (mode == FADE) {
                if (progress < 0.5f) {                       
                    g.setComposite(AlphaComposite.SrcOver.derive(1f - progress * 2f));
                    g.drawImage(oldImage, 0, 0, null);
                } else {                                      
                    g.setComposite(AlphaComposite.SrcOver.derive((progress - 0.5f) * 2f));
                    g.drawImage(live, 0, 0, null);
                }
            } else {
                float eased = 1f - (float) Math.pow(1f - progress, 3);
                int dir = (mode == SLIDE_LEFT) ? 1 : -1;
                g.drawImage(oldImage, (int) (-dir * eased * w), 0, null);          
                g.drawImage(live, (int) (dir * (1f - eased) * w), 0, null);        
            }
            g.dispose();
        }
    }

    public static void animateMove(final JComponent c, final int fromX, final int fromY, final int toX,
                                   final int toY, final int ms, int delay, final Runnable done) {
        final long[] start = {0};
        Timer t = new Timer(15, null);
        t.setInitialDelay(delay);
        t.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (start[0] == 0) start[0] = System.currentTimeMillis();
                float p = Math.min(1f, (System.currentTimeMillis() - start[0]) / (float) ms);
                float eased = 1f - (float) Math.pow(1f - p, 3);
                c.setLocation(fromX + (int) ((toX - fromX) * eased), fromY + (int) ((toY - fromY) * eased));
                if (p >= 1f) {
                    ((Timer) e.getSource()).stop();
                    if (done != null) done.run();
                }
            }
        });
        t.start();
    }

    public static void slideIn(JComponent c, int dx, int dy, int delay) {
        int x = c.getX(), y = c.getY();
        c.setLocation(x + dx, y + dy);
        animateMove(c, x + dx, y + dy, x, y, 320, delay, null);
    }

    public static void animateBar(final JProgressBar bar, final int target, int delay) {
        bar.setValue(0);
        final long[] start = {0};
        Timer t = new Timer(15, null);
        t.setInitialDelay(delay);
        t.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (start[0] == 0) start[0] = System.currentTimeMillis();
                float p = Math.min(1f, (System.currentTimeMillis() - start[0]) / 600f);
                float eased = 1f - (float) Math.pow(1f - p, 3);
                bar.setValue((int) (target * eased));
                if (p >= 1f) ((Timer) e.getSource()).stop();
            }
        });
        t.start();
    }

    public static void showToast(final JPanel host, String message, int x, int y) {
        final JPanel toast = makeCard(x, y, 340, 54, LIME);
        toast.add(makeLabel("<html>" + message + "</html>", 12, 4, 316, 46, 12, true, INK));
        host.add(toast);
        host.setComponentZOrder(toast, 0);
        host.repaint();
        final int startX = x + 380, endX = x, yy = y;
        toast.setLocation(startX, yy);
        animateMove(toast, startX, yy, endX, yy, 320, 0, new Runnable() {
            public void run() {
                animateMove(toast, endX, yy, startX, yy, 320, 2600, new Runnable() {
                    public void run() {
                        host.remove(toast);
                        host.repaint();
                    }
                });
            }
        });
    }

    public static class FadeLabel extends JLabel {
        private float alpha = 1f;
        private Timer holdTimer, fadeTimer;

        public FadeLabel(String text) {
            super(text);
        }

        public void flash(String message) {
            if (holdTimer != null) holdTimer.stop();
            if (fadeTimer != null) fadeTimer.stop();
            alpha = 1f;
            setText(message);
            repaint();
            fadeTimer = new Timer(30, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    alpha -= 0.06f;
                    if (alpha <= 0f) {
                        fadeTimer.stop();
                        alpha = 1f;
                        setText(" ");
                    }
                    repaint();
                }
            });
            holdTimer = new Timer(2000, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    fadeTimer.start();
                }
            });
            holdTimer.setRepeats(false);
            holdTimer.start();
        }

        public void paint(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, alpha))));
            super.paint(g2);
            g2.dispose();
        }
    }

    public static String daysAgo(int days) {
        return LocalDate.now().minusDays(days).format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));
    }

    public static String nextCaseId() {
        return "#2026-" + String.format("%03d", caseCounter++);
    }

    public static void addLog(String title, String detail) {
        dbLog.add(new LogEntry(title, detail, LocalDateTime.now()));
    }

    public static int countStatus(String... wanted) {
        int count = 0;
        for (Incident in : reports) {
            for (String s : wanted) {
                if (in.status.equals(s)) count++;
            }
        }
        return count;
    }

    public static int statusStep(String status) {
        for (int i = 0; i < STATUSES.length; i++) {
            if (STATUSES[i].equals(status)) return i;
        }
        return 0;
    }

    public static String timeAgo(LocalDateTime t) {
        long m = Duration.between(t, LocalDateTime.now()).toMinutes();
        if (m < 1) return "just now";
        if (m < 60) return m + " min ago";
        if (m < 1440) return (m / 60) + " hrs ago";
        return (m / 1440) + " days ago";
    }

    public static Color statusColor(String s) {
        if (s.equals("Resolved")) return new Color(0x1B7F3B);
        if (s.equals("In Progress")) return new Color(0xB45309);
        if (s.equals("Under Review")) return new Color(0x6D28D9);
        return new Color(0x1D4ED8);
    }

    public static Color statusBg(String s) {
        if (s.equals("Resolved")) return new Color(0xDDF7E3);
        if (s.equals("In Progress")) return new Color(0xFFEDD5);
        if (s.equals("Under Review")) return new Color(0xEDE9FE);
        return new Color(0xDBEAFE);
    }

    public static Color urgencyColor(String u) {
        if (u.equals("High")) return new Color(0xB91C1C);
        if (u.equals("Medium")) return new Color(0xB45309);
        return new Color(0x1B7F3B);
    }

    public static Color urgencyBg(String u) {
        if (u.equals("High")) return new Color(0xFEE2E2);
        if (u.equals("Medium")) return new Color(0xFEF3C7);
        return new Color(0xDDF7E3);
    }

    public static ImageIcon loadIcon(String file, int size) {
        URL url = Page_BASE.class.getResource("/images/" + file);
        if (url == null) return new ImageIcon();
        Image img = new ImageIcon(url).getImage();
        int w = img.getWidth(null), h = img.getHeight(null);
        double scale = Math.min((double) size / w, (double) size / h);
        return new ImageIcon(img.getScaledInstance((int) (w * scale), (int) (h * scale), Image.SCALE_SMOOTH));
    }

    public static JLabel makeLabel(String text, int x, int y, int w, int h, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        label.setBounds(x, y, w, h);
        return label;
    }

    public static JLabel makeIcon(String file, int size, int x, int y, int w, int h) {
        JLabel label = new JLabel(loadIcon(file, size), SwingConstants.CENTER);
        label.setBounds(x, y, w, h);
        return label;
    }

    public static JButton makeButton(String text, int x, int y, int w, int h, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setBounds(x, y, w, h);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(INK, 2));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JTextField makeField(int x, int y, int w, int h) {
        JTextField field = new JTextField();
        field.setBounds(x, y, w, h);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), new EmptyBorder(0, 8, 0, 8)));
        return field;
    }

    public static JPanel makeCard(int x, int y, int w, int h, Color bg) {
        JPanel card = new JPanel(null);
        card.setBounds(x, y, w, h);
        card.setBackground(bg);
        card.setBorder(BorderFactory.createLineBorder(INK, 2));
        return card;
    }

    public static JLabel makePill(String text, Color bg, Color fg, int x, int y, int w, int h) {
        JLabel pill = new JLabel(text, SwingConstants.CENTER);
        pill.setOpaque(true);
        pill.setBackground(bg);
        pill.setForeground(fg);
        pill.setFont(new Font("SansSerif", Font.BOLD, 11));
        pill.setBounds(x, y, w, h);
        return pill;
    }

    public static JScrollPane makeScroll(JComponent view, int x, int y, int w, int h) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBounds(x, y, w, h);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    public static JTextArea makeTextArea() {
        JTextArea area = new JTextArea();
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setBorder(new EmptyBorder(4, 6, 4, 6));
        return area;
    }
}
