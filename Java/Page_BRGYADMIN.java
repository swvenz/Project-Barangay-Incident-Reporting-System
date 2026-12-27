package birs;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class Page_BRGYADMIN extends Page_BASE {
    private static final String[] VIEWS = {"Dashboard", "Analytics"};
    private static final String[] STAFF = {"Unassigned", "Barangay Tanod", "Kagawad on Duty",
            "Maintenance / Engineering", "Sanitation Team", "Lupon Tagapamayapa"};

    private AnimatedPanel contentPanel;
    private JLabel pageTitle;
    private JButton[] navButtons = new JButton[2];

    private JLabel[] statValues;
    private JTextArea summaryArea;

    private JTable table;
    private DefaultTableModel tableModel;
    private ArrayList<Incident> rows = new ArrayList<Incident>();
    private JTextField searchField;
    private JComboBox<String> typeFilter, categoryFilter, statusFilter, sortBox;
    private boolean loading = false;
    private Incident currentReport = null;
    private JLabel reviewEmpty, headingLabel, metaLabel, attachLabel;
    private JComboBox<String> attachBox;
    private JButton attachView, verifyButton;
    private FadeLabel feedbackLabel;
    private JPanel reviewForm;
    private JTextArea reportSummary, noteArea, historyArea;
    private JComboBox<String> statusBox, assignBox;

    public Page_BRGYADMIN() {
        super();

        JPanel sidebar = new JPanel(null);
        sidebar.setBounds(0, 0, 220, PAGE_H);
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, LINE));
        sidebar.add(makeIcon("logo.png", 40, 12, 10, 40, 40));
        sidebar.add(makeLabel("<html><b>Barangay</b><br>Incident Report System</html>", 60, 10, 150, 40, 12, false, INK));
        add(sidebar);

        for (int i = 0; i < VIEWS.length; i++) {
            final String viewName = VIEWS[i];
            navButtons[i] = makeButton(viewName, 12, 80 + i * 44, 195, 38, Color.WHITE, INK);
            navButtons[i].setBorder(BorderFactory.createLineBorder(Color.WHITE));
            navButtons[i].setHorizontalAlignment(SwingConstants.LEFT);
            navButtons[i].addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    showView(viewName);
                }
            });
            sidebar.add(navButtons[i]);
        }
        JButton logout = makeButton("Log out", 12, PAGE_H - 70, 100, 36, Color.WHITE, INK);
        logout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentUser = null;
                showPage(new Page_LOGIN(), SLIDE_RIGHT);
            }
        });
        sidebar.add(logout);

        JPanel topBar = new JPanel(null);
        topBar.setBounds(220, 0, PAGE_W - 220, 60);
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        pageTitle = makeLabel("Dashboard", 24, 12, 400, 36, 22, true, INK);
        topBar.add(pageTitle);
        JLabel who = makeLabel("<html><div style='text-align:right'><b>" + currentUser[2] + "</b><br>"
                + currentUser[3] + "</div></html>", PAGE_W - 220 - 224, 10, 200, 40, 12, false, INK);
        who.setHorizontalAlignment(SwingConstants.RIGHT);
        topBar.add(who);
        add(topBar);

        contentPanel = new AnimatedPanel();
        contentPanel.setBounds(220, 60, PAGE_W - 220, PAGE_H - 60);
        add(contentPanel);

        showView("Dashboard");
    }

    private void showView(String name) {
        pageTitle.setText(name);
        statValues = null;
        summaryArea = null;
        currentReport = null;

        JPanel view = name.equals("Dashboard") ? createDashboard() : createAnalyticsView();

        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        contentPanel.swap(scroll, FADE);

        for (int i = 0; i < VIEWS.length; i++) {
            boolean active = VIEWS[i].equals(name);
            navButtons[i].setBackground(active ? INK : Color.WHITE);
            navButtons[i].setForeground(active ? Color.WHITE : INK);
        }
        refreshExtras();
    }

    private JPanel createDashboard() {
        JPanel view = new JPanel(null);
        view.setBackground(BG);
        view.setPreferredSize(new Dimension(860, 1020));

        statValues = new JLabel[4];
        String[] titles = {"Total Reports", "Pending Review", "Assigned / Active", "Resolved"};
        for (int i = 0; i < 4; i++) {
            JPanel card = makeCard(20 + i * 210, 15, 195, 80, i == 0 ? LIME : INK);
            Color textColor = i == 0 ? INK : Color.WHITE;
            card.add(makeLabel(titles[i], 14, 8, 170, 20, 13, false, textColor));
            statValues[i] = makeLabel("0", 14, 32, 170, 38, 30, true, textColor);
            card.add(statValues[i]);
            view.add(card);
            slideIn(card, 0, -40, INTRO + i * 80);
        }

        JPanel reports = createReportsView();
        reports.setBounds(0, 110, 860, 690);
        view.add(reports);

        view.add(createSummaryCard(815));
        return view;
    }

    private JPanel createSummaryCard(int y) {
        JPanel card = makeCard(20, y, 820, 190, Color.WHITE);
        card.add(makeIcon("database.png", 34, 12, 8, 36, 36));
        card.add(makeLabel("Database Summary", 54, 12, 300, 28, 16, true, INK));
        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        ((javax.swing.text.DefaultCaret) summaryArea.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        summaryArea.setOpaque(false);
        summaryArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        summaryArea.setBounds(16, 50, 790, 130);
        card.add(summaryArea);
        return card;
    }

    private void refreshExtras() {
        if (statValues != null) {
            statValues[0].setText(String.valueOf(reports.size()));
            statValues[1].setText(String.valueOf(countStatus("Submitted", "Under Review")));
            statValues[2].setText(String.valueOf(countStatus("In Progress")));
            statValues[3].setText(String.valueOf(countStatus("Resolved")));
        }
        if (summaryArea != null) {
            String text = "";
            int shown = 0;
            for (int i = dbLog.size() - 1; i >= 0 && shown < 5; i--, shown++) {
                LogEntry entry = dbLog.get(i);
                text += "[OK]  " + entry.title + "  -  " + entry.detail + "   (" + timeAgo(entry.time) + ")\n";
            }
            summaryArea.setText(text);
        }
    }

    private JPanel createReportsView() {
        JPanel view = new JPanel(null);
        view.setBackground(BG);
        view.setPreferredSize(new Dimension(860, 690));

        JPanel tableCard = makeCard(20, 0, 820, 290, Color.WHITE);
        view.add(tableCard);
        tableCard.add(makeLabel("Incident Review & Management Table", 14, 8, 330, 28, 16, true, INK));

        searchField = makeField(345, 8, 150, 28);
        searchField.setToolTipText("Search case no., title or resident, then press Enter");
        tableCard.add(searchField);
        typeFilter = new JComboBox<String>(new String[]{"All types", "Blotter", "Issue"});
        typeFilter.setBounds(14, 44, 150, 28);
        tableCard.add(typeFilter);
        categoryFilter = new JComboBox<String>();
        categoryFilter.setBounds(172, 44, 240, 28);
        fillCategories();
        tableCard.add(categoryFilter);
        statusFilter = new JComboBox<String>(STATUSES);
        statusFilter.insertItemAt("All statuses", 0);
        statusFilter.setSelectedIndex(0);
        statusFilter.setBounds(420, 44, 180, 28);
        tableCard.add(statusFilter);
        sortBox = new JComboBox<String>(new String[]{"Newest first", "Oldest first"});
        sortBox.setBounds(608, 44, 194, 28);
        tableCard.add(sortBox);
        JButton resetButton = makeButton("Reset", 620, 8, 80, 28, Color.WHITE, INK);
        tableCard.add(resetButton);
        JButton rejectButton = makeButton("Reject", 706, 8, 96, 28, Color.WHITE, INK);
        tableCard.add(rejectButton);

        String[] columns = {"Case ID", "Incident Type", "Resident", "Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(LIME_LT);
        table.setSelectionForeground(INK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(4).setCellRenderer(new PillRenderer());
        tableCard.add(makeScroll(table, 14, 80, 790, 196));

        JPanel reviewCard = makeCard(20, 305, 820, 375, Color.WHITE);
        view.add(reviewCard);

        reviewEmpty = new JLabel("<html><div style='text-align:center'>Select a report from the table above to<br>"
                + "review it, assign a status and update the record.</div></html>", loadIcon("review.png", 80),
                SwingConstants.CENTER);
        reviewEmpty.setVerticalTextPosition(SwingConstants.BOTTOM);
        reviewEmpty.setHorizontalTextPosition(SwingConstants.CENTER);
        reviewEmpty.setForeground(MUTED);
        reviewEmpty.setBounds(0, 0, 816, 371);
        reviewCard.add(reviewEmpty);

        reviewForm = new JPanel(null);
        reviewForm.setOpaque(false);
        reviewForm.setBounds(0, 0, 816, 371);
        reviewCard.add(reviewForm);

        headingLabel = makeLabel("", 16, 10, 390, 22, 15, true, INK);
        reviewForm.add(headingLabel);
        metaLabel = makeLabel("", 16, 32, 390, 16, 11, false, MUTED);
        reviewForm.add(metaLabel);
        reviewForm.add(makeLabel("Summary", 16, 56, 200, 16, 12, true, INK));
        reportSummary = makeTextArea();
        reportSummary.setEditable(false);
        reviewForm.add(makeScroll(reportSummary, 16, 74, 390, 90));
        reviewForm.add(makeLabel("Attachment", 16, 172, 200, 16, 12, true, INK));
        attachLabel = makeLabel("", 16, 190, 390, 18, 12, false, INK);
        reviewForm.add(attachLabel);
        attachBox = new JComboBox<String>();
        attachBox.setBounds(16, 190, 270, 28);
        reviewForm.add(attachBox);
        attachView = makeButton("View", 294, 190, 112, 28, INK, Color.WHITE);
        attachView.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { openAttachment((String) attachBox.getSelectedItem()); }
        });
        reviewForm.add(attachView);

        reviewForm.add(makeLabel("Assign Status & Update Record", 430, 10, 370, 22, 15, true, INK));
        verifyButton = makeButton("Verify Incident", 430, 38, 370, 32, INK, Color.WHITE);
        reviewForm.add(verifyButton);
        reviewForm.add(makeLabel("Set Status", 430, 78, 170, 16, 12, true, INK));
        statusBox = new JComboBox<String>(STATUSES);
        statusBox.setBounds(430, 96, 175, 28);
        reviewForm.add(statusBox);
        reviewForm.add(makeLabel("Dispatch / Assign To", 615, 78, 185, 16, 12, true, INK));
        assignBox = new JComboBox<String>(STAFF);
        assignBox.setBounds(615, 96, 185, 28);
        reviewForm.add(assignBox);
        reviewForm.add(makeLabel("Add Follow-up Note / Dispatch Tanod", 430, 130, 370, 16, 12, true, INK));
        noteArea = makeTextArea();
        reviewForm.add(makeScroll(noteArea, 430, 148, 370, 48));
        JButton updateButton = makeButton("Update Database", 430, 204, 180, 34, LIME, INK);
        reviewForm.add(updateButton);
        feedbackLabel = new FadeLabel(" ");
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        feedbackLabel.setForeground(new Color(0x2FA84F));
        feedbackLabel.setBounds(622, 204, 180, 34);
        reviewForm.add(feedbackLabel);

        reviewForm.add(makeLabel("Barangay Notes History", 16, 246, 300, 16, 12, true, INK));
        historyArea = makeTextArea();
        historyArea.setEditable(false);
        ((javax.swing.text.DefaultCaret) historyArea.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        reviewForm.add(makeScroll(historyArea, 16, 264, 784, 96));

        typeFilter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loading = true;
                fillCategories();
                loading = false;
                loadTable();
            }
        });
        ActionListener reload = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!loading) loadTable();
            }
        };
        categoryFilter.addActionListener(reload);
        sortBox.addActionListener(reload);
        searchField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });
        statusFilter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadTable();
            }
        });
        resetButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                typeFilter.setSelectedIndex(0);
                statusFilter.setSelectedIndex(0);
                sortBox.setSelectedIndex(0);
                loadTable();
            }
        });
        rejectButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                rejectReport();
            }
        });
        verifyButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                verifyReport();
            }
        });
        updateButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateRecord();
            }
        });
        table.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (e.getValueIsAdjusting() || loading) return;
                int row = table.getSelectedRow();
                showReview(row >= 0 ? rows.get(row) : null);
            }
        });

        loadTable();
        return view;
    }

    private void fillCategories() {
        String type = (String) typeFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        categoryFilter.addItem("All categories");
        if (!type.equals("Issue")) for (String c : BLOTTER_CATEGORIES) categoryFilter.addItem(c);
        if (!type.equals("Blotter")) for (String c : ISSUE_CATEGORIES) categoryFilter.addItem(c);
    }

    private void loadTable() {
        String selectedId = currentReport == null ? null : currentReport.id;
        String query = searchField.getText().trim().toLowerCase();
        String typeChoice = (String) typeFilter.getSelectedItem();
        String categoryChoice = (String) categoryFilter.getSelectedItem();
        String statusChoice = (String) statusFilter.getSelectedItem();
        boolean newestFirst = sortBox.getSelectedIndex() == 0;

        loading = true;
        rows.clear();
        tableModel.setRowCount(0);
        for (int i = 0; i < reports.size(); i++) {
            Incident in = reports.get(newestFirst ? reports.size() - 1 - i : i);
            if (!typeChoice.equals("All types") && !in.kind.equals(typeChoice)) continue;
            if (!categoryChoice.equals("All categories") && !in.category.equals(categoryChoice)) continue;
            if (!statusChoice.equals("All statuses") && !in.status.equals(statusChoice)) continue;
            if (!query.isEmpty() && !(in.id + " " + in.title + " " + in.reporter).toLowerCase().contains(query)) continue;
            rows.add(in);
            tableModel.addRow(new Object[]{in.id, in.title, in.reporter, in.date, in.status});
        }
        Incident keep = null;
        for (int r = 0; r < rows.size(); r++) {
            if (rows.get(r).id.equals(selectedId)) {
                table.setRowSelectionInterval(r, r);
                keep = rows.get(r);
                break;
            }
        }
        loading = false;
        showReview(keep);
    }

    private void openAttachment(String name) {
        if (name == null) return;
        java.io.File f = new java.io.File(UPLOAD_DIR, name);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(null, "File not found: " + f.getAbsolutePath()
                    + "\n(The uploads folder must be next to where the app is run.)");
            return;
        }
        try {
            if (isImageFile(name)) {
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                int w = icon.getIconWidth(), h = icon.getIconHeight();
                double scale = Math.min(1.0, Math.min(700.0 / w, 500.0 / h));
                Image img = icon.getImage().getScaledInstance((int) (w * scale), (int) (h * scale), Image.SCALE_SMOOTH);
                JOptionPane.showMessageDialog(null, new JLabel(new ImageIcon(img)), name, JOptionPane.PLAIN_MESSAGE);
            } else {
                Desktop.getDesktop().open(f);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Could not open the file: " + ex.getMessage());
        }
    }

    private void showReview(Incident in) {
        currentReport = in;
        reviewEmpty.setVisible(in == null);
        reviewForm.setVisible(in != null);
        if (in == null) return;

        headingLabel.setText("Review Report " + in.id + " (" + in.title + ")");
        metaLabel.setText(in.kind + "  |  " + in.category + "  |  " + in.location + "  |  Filed " + in.date
                + (in.verified ? "  |  VERIFIED" : ""));
        reportSummary.setText(in.description);
        reportSummary.setCaretPosition(0);
        attachBox.removeAllItems();
        boolean hasMedia = in.media != null && !in.media.isEmpty();
        if (hasMedia) for (String m : in.media.split("\\" + MEDIA_SEP)) attachBox.addItem(m);
        attachBox.setVisible(hasMedia);
        attachView.setVisible(hasMedia);
        attachLabel.setText(hasMedia ? "" : "No photos or videos attached.");
        statusBox.setSelectedItem(in.status);
        assignBox.setSelectedItem(in.assignedTo);
        noteArea.setText("");
        historyArea.setText(noteHistory(in));
        verifyButton.setEnabled(!in.status.equals("Rejected"));
    }

    private void verifyReport() {
        if (currentReport == null) return;
        currentReport.verified = true;
        if (currentReport.status.equals("Submitted")) currentReport.status = "Under Review";
        Database.updateIncident(currentReport);
        addLog("Incident Verified", "Case " + currentReport.id + " verified by " + currentUser[2] + ".");
        afterChange("Incident verified.");
    }

    private void updateRecord() {
        if (currentReport == null) return;
        currentReport.status = (String) statusBox.getSelectedItem();
        currentReport.assignedTo = (String) assignBox.getSelectedItem();
        addNote(currentReport, noteArea.getText().trim());
        Database.updateIncident(currentReport);
        addLog("Record Updated Successfully", "Case " + currentReport.id + " set to " + currentReport.status
                + ", assigned to " + currentReport.assignedTo + ".");
        afterChange("Record updated successfully.");
    }

    private void rejectReport() {
        if (currentReport == null) {
            JOptionPane.showMessageDialog(null, "Select a report first.");
            return;
        }
        if (currentReport.status.equals("Rejected")) {
            JOptionPane.showMessageDialog(null, "This report is already rejected.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(null, "Reject case " + currentReport.id + "?",
                "Confirm reject", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        currentReport.status = "Rejected";
        addNote(currentReport, noteArea.getText().trim());
        Database.updateIncident(currentReport);
        addLog("Report Rejected", "Case " + currentReport.id + " rejected by " + currentUser[2] + ".");
        afterChange("Report rejected.");
    }

    private void afterChange(String message) {
        loadTable();
        refreshExtras();
        feedbackLabel.flash(message);
    }

    private class PillRenderer extends DefaultTableCellRenderer {
        PillRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(t, value, selected, false, row, column);
            String text = String.valueOf(value);
            setFont(new Font("SansSerif", Font.BOLD, 11));
            setForeground(statusColor(text));
            if (!selected) setBackground(statusBg(text));
            return this;
        }
    }

    private JPanel createAnalyticsView() {
        JPanel view = new JPanel(null);
        view.setBackground(BG);
        view.setPreferredSize(new Dimension(860, 520));

        JPanel categoryCard = makeCard(20, 15, 410, 420, Color.WHITE);
        categoryCard.add(makeLabel("Reports by Category", 16, 10, 300, 26, 16, true, INK));
        ArrayList<String> categories = new ArrayList<String>();
        for (Incident in : reports) {
            if (!categories.contains(in.category)) categories.add(in.category);
        }
        int y = 50;
        for (String c : categories) {
            int count = 0;
            for (Incident in : reports) {
                if (in.category.equals(c)) count++;
            }
            categoryCard.add(makeLabel(c, 16, y, 160, 22, 12, false, INK));
            categoryCard.add(makeBar(count, reports.size(), new Color(0x2FA84F), 180, y + 3, 200));
            y += 32;
        }
        view.add(categoryCard);

        JPanel statusCard = makeCard(445, 15, 395, 420, Color.WHITE);
        statusCard.add(makeLabel("Reports by Status", 16, 10, 300, 26, 16, true, INK));
        y = 50;
        for (String s : STATUSES) {
            statusCard.add(makeLabel(s, 16, y, 130, 22, 12, false, INK));
            statusCard.add(makeBar(countStatus(s), reports.size(), statusColor(s), 150, y + 3, 220));
            y += 32;
        }
        view.add(statusCard);
        return view;
    }

    private JProgressBar makeBar(int value, int max, Color color, int x, int y, int w) {
        JProgressBar bar = new JProgressBar(0, Math.max(max, 1));
        bar.setMaximum(Math.max(max, 1) * 100);
        animateBar(bar, value * 100, INTRO);
        bar.setForeground(color);
        bar.setBackground(new Color(0xE5E7EB));
        bar.setStringPainted(true);
        bar.setString(String.valueOf(value));
        bar.setBounds(x, y, w, 16);
        return bar;
    }
}
