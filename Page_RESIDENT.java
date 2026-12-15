import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Page_RESIDENT extends Page_BASE {

    private final String name;
    private final JTabbedPane tabs = new JTabbedPane();
    private final DefaultTableModel trackModel = model("No.", "Type", "Category", "Title", "Date Filed", "Status");
    private JTable trackTable;
    private final JTextArea trackDetails = area(8);

    public Page_RESIDENT(String name) {
        super("Resident Portal - Barangay Incident Reporting System", 1050, 700);
        this.name = name;
        setLayout(new BorderLayout());
        add(header("Resident Portal", "Welcome, " + name), BorderLayout.NORTH);

        tabs.setFont(F_BOLD);
        tabs.addTab("1. File Blotter", wrap(blotterForm()));
        tabs.addTab("2. Report Issue", wrap(issueForm()));
        tabs.addTab("3. Track Status", trackPanel());
        add(tabs, BorderLayout.CENTER);
        refreshTrack();
    }

    private JPanel wrap(JPanel form) {
        JPanel w = new JPanel(new BorderLayout());
        w.setBackground(BG);
        w.setBorder(new EmptyBorder(20, 60, 20, 60));
        w.add(form, BorderLayout.NORTH);
        return w;
    }

    private JPanel blotterForm() {
        JPanel p = card();
        JLabel h = new JLabel("File a Blotter Report"); h.setFont(new Font("SansSerif", Font.BOLD, 18));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.anchor = GridBagConstraints.WEST; g.insets = new Insets(0, 0, 10, 0);
        p.add(h, g);

        JTextField complainant = field(); complainant.setText(name); complainant.setEditable(false);
        JTextField respondent = field();
        JTextField date = field(); date.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        JTextField loc = field();
        JTextArea narrative = area(5);
        row(p, 1, "Complainant", complainant);
        row(p, 2, "Respondent", respondent);
        row(p, 3, "Incident date", date);
        row(p, 4, "Location", loc);
        row(p, 5, "Narrative", scroll(narrative));

        JButton submit = button("Submit Blotter", MINT);
        g = new GridBagConstraints();
        g.gridx = 1; g.gridy = 6; g.anchor = GridBagConstraints.EAST; g.insets = new Insets(14, 0, 0, 0);
        p.add(submit, g);

        submit.addActionListener(e -> {
            if (respondent.getText().trim().isEmpty() || loc.getText().trim().isEmpty()
                    || narrative.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in respondent, location, and narrative.");
                return;
            }
            Report r = new Report();
            r.kind = "Blotter"; r.category = "Blotter";
            r.title = "Blotter vs. " + respondent.getText().trim();
            r.reporter = name; r.respondent = respondent.getText().trim();
            r.incidentDate = date.getText().trim(); r.location = loc.getText().trim();
            r.description = narrative.getText().trim();
            Database.add(r);                                   // Update Database
            JOptionPane.showMessageDialog(this, "Blotter filed and saved to the database.\nReference No. " + r.id);
            respondent.setText(""); loc.setText(""); narrative.setText("");
            refreshTrack();
            tabs.setSelectedIndex(1);                          
        });
        return p;
    }

    private JPanel issueForm() {
        JPanel p = card();
        JLabel h = new JLabel("Report a Community Issue / Complaint"); h.setFont(new Font("SansSerif", Font.BOLD, 18));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.anchor = GridBagConstraints.WEST; g.insets = new Insets(0, 0, 10, 0);
        p.add(h, g);

        JComboBox<String> cat = new JComboBox<>(CATEGORIES); cat.setFont(F_BASE); cat.setBackground(Color.WHITE);
        JTextField title = field();
        JTextField loc = field();
        JTextArea desc = area(5);
        row(p, 1, "Category", cat);
        row(p, 2, "Subject", title);
        row(p, 3, "Location", loc);
        row(p, 4, "Description", scroll(desc));

        JButton submit = button("Submit Report", MINT);
        g = new GridBagConstraints();
        g.gridx = 1; g.gridy = 5; g.anchor = GridBagConstraints.EAST; g.insets = new Insets(14, 0, 0, 0);
        p.add(submit, g);

        submit.addActionListener(e -> {
            if (title.getText().trim().isEmpty() || loc.getText().trim().isEmpty()
                    || desc.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in subject, location, and description.");
                return;
            }
            Report r = new Report();
            r.kind = "Issue"; r.category = (String) cat.getSelectedItem();
            r.title = title.getText().trim(); r.reporter = name;
            r.location = loc.getText().trim(); r.description = desc.getText().trim();
            Database.add(r);                                   // Update Database
            JOptionPane.showMessageDialog(this, "Report submitted and saved to the database.\nReference No. " + r.id);
            title.setText(""); loc.setText(""); desc.setText("");
            refreshTrack();
            tabs.setSelectedIndex(2);                          
        });
        return p;
    }

    private JPanel trackPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel h = new JLabel("My Reports"); h.setFont(new Font("SansSerif", Font.BOLD, 18));
        JButton refresh = button("Refresh", YELLOW);
        refresh.addActionListener(e -> refreshTrack());
        top.add(h, BorderLayout.WEST); top.add(refresh, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        trackTable = makeTable(trackModel, 5);
        trackTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            Report r = selected(trackTable);
            trackDetails.setText(r == null ? "" : describe(r));
            trackDetails.setCaretPosition(0);
        });
        trackDetails.setEditable(false);
        trackDetails.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll(trackTable), scroll(trackDetails));
        split.setResizeWeight(0.5);
        split.setBorder(null);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private void refreshTrack() {
        trackModel.setRowCount(0);
        for (Report r : Database.reports) {
            if (r.reporter.equals(name))
                trackModel.addRow(new Object[]{r.id, r.kind, r.category, r.title, r.dateFiled, r.status});
        }
        trackDetails.setText("");
    }


    public static void main(String[] args) {
        useLookAndFeel();
        SwingUtilities.invokeLater(() -> new Page_RESIDENT("Juan Dela Cruz").setVisible(true));
    }
}