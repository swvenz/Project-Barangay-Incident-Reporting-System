package birs;

import javax.swing.JOptionPane;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public class Database {
    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    private static String url = "jdbc:postgresql://localhost:5432/BIRS";
    private static String user = "postgres";
    private static String password = "Re021805"; //Only change the password to your database password

    private static boolean online = false;

    private static boolean warned = false;

    private Database() {
    }

    public static boolean isOnline() {
        return online;
    }

    public static void init() {
        loadConfig();
        try {
            Class.forName("org.postgresql.Driver");
            try (Connection c = open()) {
                createSchema(c);
                if (isEmpty(c)) {
                    seed(c);
                }
                loadAll(c);
            }
            online = true;
        } catch (Exception e) {
            online = false;
            e.printStackTrace();

            Page_BASE.users.clear();
            Page_BASE.reports.clear();
            Page_BASE.dbLog.clear();
            buildMockData();
            try {
                JOptionPane.showMessageDialog(null,
                        "Could not connect to the PostgreSQL database.\n\n"
                                + "URL: " + url + "\nUser: " + user + "\n\n"
                                + e.getMessage() + "\n\n"
                                + "The app will run in memory only - nothing will be saved.",
                        "Database unavailable", JOptionPane.WARNING_MESSAGE);
            } catch (java.awt.HeadlessException ignored) {

            }
        }
    }

    private static void loadConfig() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException ignored) {

        }
        url = pick(System.getenv("BIRS_DB_URL"), p.getProperty("url"), url);
        user = pick(System.getenv("BIRS_DB_USER"), p.getProperty("user"), user);
        password = pick(System.getenv("BIRS_DB_PASSWORD"), p.getProperty("password"), password);
    }

    private static String pick(String env, String file, String fallback) {
        if (env != null && !env.isEmpty()) return env;
        if (file != null && !file.trim().isEmpty()) return file.trim();
        return fallback;
    }

    private static Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static void createSchema(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS users ("
                    + " user_id   SERIAL PRIMARY KEY,"
                    + " username  VARCHAR(100) NOT NULL,"
                    + " password  VARCHAR(200) NOT NULL,"
                    + " full_name VARCHAR(150) NOT NULL,"
                    + " purok     VARCHAR(150) NOT NULL,"
                    + " role      VARCHAR(20)  NOT NULL CHECK (role IN ('resident','admin')))");
            st.execute("CREATE UNIQUE INDEX IF NOT EXISTS users_username_ci ON users (LOWER(username))");

            st.execute("CREATE TABLE IF NOT EXISTS incidents ("
                    + " seq           BIGSERIAL PRIMARY KEY,"
                    + " id            VARCHAR(30) NOT NULL UNIQUE,"
                    + " kind          VARCHAR(20)  NOT NULL,"
                    + " category      VARCHAR(100) NOT NULL,"
                    + " title         VARCHAR(200) NOT NULL,"
                    + " reporter      VARCHAR(150) NOT NULL,"
                    + " reporter_user VARCHAR(100) NOT NULL,"
                    + " location      VARCHAR(200) NOT NULL,"
                    + " description   TEXT         NOT NULL,"
                    + " media         VARCHAR(255) NOT NULL DEFAULT '',"
                    + " filed_date    DATE         NOT NULL,"
                    + " status        VARCHAR(30)  NOT NULL,"
                    + " assigned_to   VARCHAR(150) NOT NULL DEFAULT 'Unassigned',"
                    + " verified      BOOLEAN      NOT NULL DEFAULT FALSE)");

            st.execute("ALTER TABLE incidents DROP COLUMN IF EXISTS urgency");

            st.execute("CREATE TABLE IF NOT EXISTS incident_notes ("
                    + " note_id     BIGSERIAL PRIMARY KEY,"
                    + " incident_id VARCHAR(30)  NOT NULL REFERENCES incidents (id),"
                    + " note        TEXT         NOT NULL,"
                    + " noted_by    VARCHAR(150) NOT NULL,"
                    + " noted_at    TIMESTAMP)");

            st.execute("DO $$ BEGIN"
                    + " IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema()"
                    + " AND table_name = 'incidents' AND column_name = 'note') THEN"
                    + " INSERT INTO incident_notes (incident_id, note, noted_by)"
                    + " SELECT id, note, 'Barangay Staff' FROM incidents WHERE note <> '' ORDER BY seq;"
                    + " ALTER TABLE incidents DROP COLUMN note;"
                    + " END IF; END $$");

            st.execute("CREATE TABLE IF NOT EXISTS activity_log ("
                    + " log_id    BIGSERIAL PRIMARY KEY,"
                    + " title     VARCHAR(200) NOT NULL,"
                    + " detail    TEXT         NOT NULL,"
                    + " logged_at TIMESTAMP    NOT NULL)");

            st.execute("CREATE SEQUENCE IF NOT EXISTS case_seq START WITH 49");
        }
    }

    private static boolean isEmpty(Connection c) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT (SELECT COUNT(*) FROM users) + (SELECT COUNT(*) FROM incidents)")) {
            rs.next();
            return rs.getLong(1) == 0;
        }
    }

    private static void seed(Connection c) throws SQLException {
        Page_BASE.users.clear();
        Page_BASE.reports.clear();
        Page_BASE.dbLog.clear();
        buildMockData();

        c.setAutoCommit(false);
        try {
            for (String[] u : Page_BASE.users) insertUser(c, u);
            for (Page_BASE.Incident in : Page_BASE.reports) insertIncident(c, in);
            for (Page_BASE.LogEntry e : Page_BASE.dbLog) insertLog(c, e);
            c.commit();
        } catch (SQLException ex) {
            c.rollback();
            throw ex;
        } finally {
            c.setAutoCommit(true);
        }
    }

    private static void buildMockData() {
        java.util.ArrayList<String[]> users = Page_BASE.users;
        java.util.ArrayList<Page_BASE.Incident> reports = Page_BASE.reports;

        users.add(new String[]{"resident", "1234", "Juan Dela Cruz", "Purok 3", "resident"});
        users.add(new String[]{"admin", "admin123", "Maria Santos", "Barangay Hall", "admin"});

        reports.add(new Page_BASE.Incident("#2026-040", "Issue", "Sanitation", "Uncollected Garbage", "Ana Reyes", "ana",
                "Purok 5, Rizal St.", "Garbage has not been collected for over a week.", "", Page_BASE.daysAgo(9), "Under Review"));
        reports.add(new Page_BASE.Incident("#2026-041", "Blotter", "Property Dispute", "Boundary Fence Dispute", "Pedro Santos", "pedro",
                "Purok 2, Mabini St.", "Neighbor built a fence that extends into our lot line.", "", Page_BASE.daysAgo(8), "In Progress"));
        reports.add(new Page_BASE.Incident("#2026-042", "Issue", "Infrastructure", "Damaged Streetlight", "Juan Dela Cruz", "resident",
                "Purok 3, Bonifacio St.", "The streetlight near the basketball court is damaged.", "", Page_BASE.daysAgo(7), "Resolved"));
        reports.add(new Page_BASE.Incident("#2026-043", "Issue", "Public Nuisance", "Noise Complaint", "Juan Dela Cruz", "resident",
                "Purok 3, Sampaguita St.", "Loud karaoke every night past 11 PM.", "", Page_BASE.daysAgo(5), "In Progress"));
        reports.add(new Page_BASE.Incident("#2026-044", "Blotter", "Physical Altercation", "Fight Near Sari-sari Store", "Mario Lopez", "mario",
                "Purok 1, Plaza", "Two residents had a fistfight outside the store.", "", Page_BASE.daysAgo(4), "Submitted"));
        reports.add(new Page_BASE.Incident("#2026-045", "Issue", "Infrastructure", "Road Obstruction", "Juan Dela Cruz", "resident",
                "Purok 3, Main Road", "Construction materials are blocking half of the road.", "road_photo.jpg", Page_BASE.daysAgo(3), "Under Review"));
        reports.add(new Page_BASE.Incident("#2026-046", "Issue", "Safety", "Flooded Street", "Liza Mercado", "liza",
                "Purok 4, Riverside", "Street floods even with light rain.", "", Page_BASE.daysAgo(2), "In Progress"));
        reports.add(new Page_BASE.Incident("#2026-047", "Blotter", "Harassment", "Verbal Harassment", "Carla Dizon", "carla",
                "Purok 6, Luna St.", "A neighbor repeatedly shouts threats at my family.", "", Page_BASE.daysAgo(1), "Submitted"));
        reports.add(new Page_BASE.Incident("#2026-048", "Issue", "Infrastructure", "Drainage Overflow", "Juan Dela Cruz", "resident",
                "Purok 3, Sampaguita St.", "Drainage is clogged and overflowing.", "", Page_BASE.daysAgo(0), "Submitted"));

        Page_BASE.dbLog.add(new Page_BASE.LogEntry("Record Updated Successfully", "Case #2026-042 set to Resolved.", LocalDateTime.now().minusHours(3)));
        Page_BASE.dbLog.add(new Page_BASE.LogEntry("Record Updated Successfully", "Case #2026-043 set to In Progress.", LocalDateTime.now().minusHours(2)));
    }

    private static void loadAll(Connection c) throws SQLException {
        Page_BASE.users.clear();
        Page_BASE.reports.clear();
        Page_BASE.dbLog.clear();

        try (Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery(
                    "SELECT username, password, full_name, purok, role FROM users ORDER BY user_id")) {
                while (rs.next()) {
                    Page_BASE.users.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5)});
                }
            }
            try (ResultSet rs = st.executeQuery(
                    "SELECT id, kind, category, title, reporter, reporter_user, location, description, media,"
                            + " filed_date, status, assigned_to, verified FROM incidents ORDER BY seq")) {
                while (rs.next()) {
                    Page_BASE.Incident in = new Page_BASE.Incident(rs.getString("id"), rs.getString("kind"),
                            rs.getString("category"), rs.getString("title"), rs.getString("reporter"),
                            rs.getString("reporter_user"), rs.getString("location"), rs.getString("description"),
                            rs.getString("media"), rs.getDate("filed_date").toLocalDate().format(UI_DATE),
                            rs.getString("status"));
                    in.assignedTo = rs.getString("assigned_to");
                    in.verified = rs.getBoolean("verified");
                    Page_BASE.reports.add(in);
                }
            }
            try (ResultSet rs = st.executeQuery(
                    "SELECT incident_id, note, noted_by, noted_at FROM incident_notes ORDER BY note_id")) {
                while (rs.next()) {
                    Timestamp at = rs.getTimestamp(4);
                    for (Page_BASE.Incident in : Page_BASE.reports) {
                        if (in.id.equals(rs.getString(1))) {
                            in.notes.add(new Page_BASE.Note(rs.getString(2), rs.getString(3),
                                    at == null ? null : at.toLocalDateTime()));
                        }
                    }
                }
            }
            try (ResultSet rs = st.executeQuery(
                    "SELECT title, detail, logged_at FROM activity_log ORDER BY log_id")) {
                while (rs.next()) {
                    Page_BASE.dbLog.add(new Page_BASE.LogEntry(rs.getString(1), rs.getString(2),
                            rs.getTimestamp(3).toLocalDateTime()));
                }
            }
        }
    }

    public static void insertUser(String[] u) {
        if (!online) return;
        try (Connection c = open()) {
            insertUser(c, u);
        } catch (SQLException e) {
            fail("save the new account", e);
        }
    }

    public static void insertIncident(Page_BASE.Incident in) {
        if (!online) return;
        try (Connection c = open()) {
            insertIncident(c, in);
        } catch (SQLException e) {
            fail("save the report", e);
        }
    }

    public static void updateIncident(Page_BASE.Incident in) {
        if (!online) return;
        String sql = "UPDATE incidents SET status = ?, assigned_to = ?, verified = ? WHERE id = ?";
        try (Connection c = open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, in.status);
            ps.setString(2, in.assignedTo);
            ps.setBoolean(3, in.verified);
            ps.setString(4, in.id);
            ps.executeUpdate();
        } catch (SQLException e) {
            fail("update the report", e);
        }
    }

    public static void insertNote(String incidentId, Page_BASE.Note note) {
        if (!online) return;
        String sql = "INSERT INTO incident_notes (incident_id, note, noted_by, noted_at) VALUES (?, ?, ?, ?)";
        try (Connection c = open(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, incidentId);
            ps.setString(2, note.text);
            ps.setString(3, note.author);
            ps.setTimestamp(4, Timestamp.valueOf(note.time));
            ps.executeUpdate();
        } catch (SQLException e) {
            fail("save the note", e);
        }
    }

    public static void insertLog(Page_BASE.LogEntry entry) {
        if (!online) return;
        try (Connection c = open()) {
            insertLog(c, entry);
        } catch (SQLException e) {
            fail("save the activity log entry", e);
        }
    }

    public static long nextCaseNumber() {
        if (!online) return -1;
        try (Connection c = open(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT nextval('case_seq')")) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            fail("generate a case number", e);
            return -1;
        }
    }

    private static void insertUser(Connection c, String[] u) throws SQLException {
        String sql = "INSERT INTO users (username, password, full_name, purok, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < 5; i++) ps.setString(i + 1, u[i]);
            ps.executeUpdate();
        }
    }

    private static void insertIncident(Connection c, Page_BASE.Incident in) throws SQLException {
        String sql = "INSERT INTO incidents (id, kind, category, title, reporter, reporter_user, location,"
                + " description, media, filed_date, status, assigned_to, verified)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, in.id);
            ps.setString(2, in.kind);
            ps.setString(3, in.category);
            ps.setString(4, in.title);
            ps.setString(5, in.reporter);
            ps.setString(6, in.reporterUser);
            ps.setString(7, in.location);
            ps.setString(8, in.description);
            ps.setString(9, in.media == null ? "" : in.media);
            ps.setDate(10, java.sql.Date.valueOf(LocalDate.parse(in.date, UI_DATE)));
            ps.setString(11, in.status);
            ps.setString(12, in.assignedTo);
            ps.setBoolean(13, in.verified);
            ps.executeUpdate();
        }
    }

    private static void insertLog(Connection c, Page_BASE.LogEntry e) throws SQLException {
        String sql = "INSERT INTO activity_log (title, detail, logged_at) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.title);
            ps.setString(2, e.detail);
            ps.setTimestamp(3, Timestamp.valueOf(e.time));
            ps.executeUpdate();
        }
    }

    private static void fail(String action, SQLException e) {
        e.printStackTrace();
        if (warned) return;
        warned = true;
        try {
            JOptionPane.showMessageDialog(null,
                    "Could not " + action + " in the database:\n" + e.getMessage()
                            + "\n\nYour change is visible now but may not be saved.",
                    "Database error", JOptionPane.ERROR_MESSAGE);
        } catch (java.awt.HeadlessException ignored) {
        }
    }
}
