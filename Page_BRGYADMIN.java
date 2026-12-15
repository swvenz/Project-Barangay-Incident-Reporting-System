import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class Page_BRGYADMIN extends Page_BASE {

    private final DefaultTableModel tm = model("No.", "Type", "Category", "Title", "Filed By", "Date Filed", "Status");
    private final JTable table;
    private final JTextArea details = area(10);
    private final JComboBox<String> cbStatus = new JComboBox<>(STATUSES);
    private final JComboBox<String> cbOfficial = new JComboBox<>(OFFICIALS);
    private final JTextArea remarks = area(4);
    private final JComboBox<String> fStatus = new JComboBox<>(new String[]{"All", "Pending", "Under Review", "Verified", "In Progress", "Resolved", "Rejected"});
    private final JComboBox<String> fKind = new JComboBox<>(new String[]{"All", "Blotter", "Issue"});
    private final JLabel[] stat = new JLabel[4];

    public Page_BRGYADMIN(String name) {
        super("Barangay Admin - Barangay Incident Reporting System", 1050, 700);
        setLayout(new BorderLayout());

        JPanel north = new JPanel(new BorderLayout());
        north.add(header("Barangay Admin Dashboard", "Logged in as " + name), BorderLayout.NORTH);
        north.add(statsBar(), BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(8, 20, 16, 20));
        center.add(filterBar(), BorderLayout.NORTH);

        table = makeTable(tm, 6);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelect();
        });

        details.setEditable(false);
        details.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scroll(table), bottom());
        split.setResizeWeight(0.45);
        split.setBorder(null);
        center.add(split, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        refresh();
    }

    private JPanel statsBar() {
        JPanel bar = new JPanel(new GridLayout(1, 4, 14, 0));
        bar.setBackground(BG);
        bar.setBorder(new EmptyBorder(14, 20, 6, 20));
        String[] names = {"Total Reports", "Pending", "In Progress", "Resolved"};
        Color[] cols = {LAVEND, YELLOW, MINT, new Color(0xA8, 0xE0, 0xB4)};
        for (int i = 0; i < 4; i++) {
            JPanel c = new JPanel(new GridLayout(2, 1));
            c.setBackground(cols[i]);
            c.setBorder(new CompoundBorder(new LineBorder(DARK, 1, true), new EmptyBorder(8, 14, 8, 14)));
            stat[i] = new JLabel("0"); stat[i].setFont(new Font("SansSerif", Font.BOLD, 26));
            JLabel n = new JLabel(names[i]); n.setFont(F_BASE);
            c.add(stat[i]); c.add(n);
            bar.add(c);
        }
        return bar;
    }

    private JPanel filterBar() {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        f.setOpaque(false);
        fStatus.setFont(F_BASE); fKind.setFont(F_BASE);
        f.add(label("Review Reports  |  Status:")); f.add(fStatus);
        f.add(label("Type:")); f.add(fKind);
        fStatus.addActionListener(e -> refresh());
        fKind.addActionListener(e -> refresh());
        return f;
    }

    private JSplitPane bottom() {
        // Left: Review Report (full details)
        JScrollPane left = scroll(details);

        JPanel right = card();
        cbStatus.setFont(F_BASE); cbStatus.setBackground(Color.WHITE);
        cbOfficial.setFont(F_BASE); cbOfficial.setBackground(Color.WHITE);
        row(right, 0, "Status", cbStatus);
        row(right, 1, "Assign to", cbOfficial);
        row(right, 2, "Remarks", scroll(remarks));

        JButton assign = button("Assign Status", MINT);
        JButton update = button("Update Record", YELLOW);
        JPanel btns = new JPanel(new GridLayout(1, 2, 10, 0));
        btns.setOpaque(false);
        btns.add(assign); btns.add(update);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(12, 0, 0, 0);
        right.add(btns, g);

        assign.addActionListener(e -> {
            Report r = selected(table);
            if (r == null) { pick(); return; }
            r.status = (String) cbStatus.getSelectedItem();
            commit(r, "Status set to \"" + r.status + "\".");
        });
        update.addActionListener(e -> {
            Report r = selected(table);
            if (r == null) { pick(); return; }
            r.assignedTo = (String) cbOfficial.getSelectedItem();
            r.remarks = remarks.getText().trim();
            commit(r, "Record updated.");
        });

        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        sp.setResizeWeight(0.55);
        sp.setBorder(null);
        return sp;
    }

    private void pick() { JOptionPane.showMessageDialog(this, "Please select a report from the table first."); }

    private void commit(Report r, String msg) {
        Database.save();
        int id = r.id;
        refresh();
        for (int i = 0; i < table.getRowCount(); i++) {
            if ((Integer) table.getValueAt(i, 0) == id) { table.setRowSelectionInterval(i, i); break; }
        }
        JOptionPane.showMessageDialog(this, msg + "\nDatabase updated.");
    }

    private void onSelect() {
        Report r = selected(table);
        if (r == null) { details.setText(""); return; }
        details.setText(describe(r));
        details.setCaretPosition(0);
        cbStatus.setSelectedItem(r.status);
        cbOfficial.setSelectedItem(r.assignedTo);
        remarks.setText(r.remarks);
    }

    private void refresh() {
        tm.setRowCount(0);
        String fs = (String) fStatus.getSelectedItem(), fk = (String) fKind.getSelectedItem();
        int pending = 0, prog = 0, done = 0;
        for (Report r : Database.reports) {
            if (r.status.equals("Pending")) pending++;
            if (r.status.equals("In Progress")) prog++;
            if (r.status.equals("Resolved")) done++;
            if (!"All".equals(fs) && !r.status.equals(fs)) continue;
            if (!"All".equals(fk) && !r.kind.equals(fk)) continue;
            tm.addRow(new Object[]{r.id, r.kind, r.category, r.title, r.reporter, r.dateFiled, r.status});
        }
        stat[0].setText(String.valueOf(Database.reports.size()));
        stat[1].setText(String.valueOf(pending));
        stat[2].setText(String.valueOf(prog));
        stat[3].setText(String.valueOf(done));
        details.setText("");
    }

    public static void main(String[] args) {
        useLookAndFeel();
        SwingUtilities.invokeLater(() -> new Page_BRGYADMIN("Barangay Administrator").setVisible(true));
    }
}
