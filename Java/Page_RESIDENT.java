package birs;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class Page_RESIDENT extends Page_BASE {
    private static final String[] TABS = {"Dashboard", "File Blotter", "Report Issue", "Track Status"};

    private AnimatedPanel contentPanel;
    private JButton[] tabButtons = new JButton[4];
    private String currentTab = "Dashboard";

    public Page_RESIDENT() {
        super();

        JPanel header = new JPanel(null);
        header.setBounds(0, 0, PAGE_W, 60);
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        header.add(makeIcon("logo.png", 40, 20, 10, 40, 40));
        header.add(makeLabel("<html><b>Barangay</b><br>Incident Resident Portal</html>", 68, 10, 200, 40, 12, false, INK));
        add(header);

        int x = 290;
        for (int i = 0; i < TABS.length; i++) {
            final String tabName = TABS[i];
            tabButtons[i] = makeButton(tabName, x, 12, 112, 36, Color.WHITE, INK);
            tabButtons[i].setBorder(BorderFactory.createLineBorder(LINE));
            tabButtons[i].addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    showTab(tabName);
                }
            });
            header.add(tabButtons[i]);
            x += 120;
        }

        header.add(makeLabel("<html><b>" + currentUser[2] + "</b><br>(" + currentUser[3] + ")</html>",
                800, 10, 170, 40, 12, false, INK));
        JButton logout = makeButton("Log out", 985, 12, 90, 36, Color.WHITE, INK);
        logout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentUser = null;
                showPage(new Page_LOGIN(), SLIDE_RIGHT);
            }
        });
        header.add(logout);

        contentPanel = new AnimatedPanel();
        contentPanel.setBounds(0, 60, PAGE_W, PAGE_H - 60);
        add(contentPanel);

        showTab("Dashboard");
    }

    private int tabIndex(String name) {
        for (int i = 0; i < TABS.length; i++) {
            if (TABS[i].equals(name)) return i;
        }
        return 0;
    }

    private void showTab(String name) {
        String oldTab = currentTab;
        currentTab = name;
        JPanel page;
        if (name.equals("Dashboard")) {
            page = createDashboard();
        } else if (name.equals("File Blotter")) {
            page = createFormPage(true);
        } else if (name.equals("Report Issue")) {
            page = createFormPage(false);
        } else {
            page = createTrackPage();
        }

        int mode = NONE;
        if (tabIndex(name) > tabIndex(oldTab)) mode = SLIDE_LEFT;
        if (tabIndex(name) < tabIndex(oldTab)) mode = SLIDE_RIGHT;
        contentPanel.swap(page, mode);

        for (int i = 0; i < TABS.length; i++) {
            boolean active = TABS[i].equals(name);
            tabButtons[i].setBackground(active ? LIME : Color.WHITE);
        }
    }

    private JPanel createDashboard() {
        JPanel page = new JPanel(null);
        page.setBackground(BG);

        page.add(makeLabel("How can we help you today, " + currentUser[2].split(" ")[0] + "?", 40, 15, 800, 40, 28, true, INK));

        JPanel blotterCard = createActionCard(true, 40, 70, 500, 120);
        JPanel issueCard = createActionCard(false, 560, 70, 500, 120);
        page.add(blotterCard);
        page.add(issueCard);
        slideIn(blotterCard, -90, 0, INTRO);
        slideIn(issueCard, 90, 0, INTRO);

        JPanel form = createIncidentForm(false, "Submit New Incident / Issue", 500);
        form.setLocation(40, 210);
        page.add(form);
        slideIn(form, 0, 60, INTRO + 100);

        JPanel trackCard = makeCard(560, 210, 500, 400, Color.WHITE);
        trackCard.add(makeLabel("Track Status", 16, 10, 300, 26, 16, true, INK));
        JPanel list = createCaseList(3, "", "All statuses", 470, INTRO + 300);
        list.setBounds(12, 46, 470, 330);
        trackCard.add(list);
        page.add(trackCard);
        slideIn(trackCard, 0, 60, INTRO + 180);
        return page;
    }

    private JPanel createActionCard(final boolean blotter, int x, int y, int w, int h) {
        JPanel card = makeCard(x, y, w, h, blotter ? LIME : Color.WHITE);
        card.add(makeIcon(blotter ? "blotter.png" : "report.png", 96, 12, 12, 100, 96));
        card.add(makeLabel(blotter ? "File a Blotter" : "Report Issue / Concern", 125, 10, 350, 28, 19, true, INK));
        JLabel desc = makeLabel("<html>" + (blotter
                ? "Report disputes, altercations and other incidents for legal and dispute filing."
                : "Report concerns on infrastructure, noise, sanitation and public safety.") + "</html>",
                125, 38, 350, 40, 12, false, INK);
        desc.setVerticalAlignment(SwingConstants.TOP);
        card.add(desc);

        JButton go = makeButton(blotter ? "File Blotter" : "New Report", 125, 84, 130, 30, INK, Color.WHITE);
        go.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showTab(blotter ? "File Blotter" : "Report Issue");
            }
        });
        card.add(go);
        return card;
    }

    private JPanel createFormPage(boolean blotter) {
        JPanel page = new JPanel(null);
        page.setBackground(BG);

        page.add(makeIcon(blotter ? "blotter.png" : "report.png", 64, 40, 15, 64, 64));
        page.add(makeLabel(blotter ? "File a Blotter" : "Report Issue / Concern", 116, 15, 700, 34, 24, true, INK));
        page.add(makeLabel(blotter
                ? "Record a dispute or incident with the barangay for legal and dispute filing."
                : "Tell the barangay about infrastructure, noise, sanitation or safety concerns.",
                116, 50, 800, 22, 13, false, MUTED));

        JPanel form = createIncidentForm(blotter, blotter ? "Blotter Details" : "Issue Details", 640);
        form.setLocation(40, 95);
        page.add(form);
        return page;
    }

    private JPanel createIncidentForm(final boolean blotter, String heading, int width) {
        final JPanel card = makeCard(0, 0, width, 100, Color.WHITE);
        card.add(makeLabel(heading, 16, 10, width - 32, 26, 16, true, INK));
        int y = 44;

        card.add(makeLabel("Category", 16, y, width - 32, 16, 12, true, INK));
        String[] categories = blotter ? BLOTTER_CATEGORIES : ISSUE_CATEGORIES;
        final JComboBox<String> categoryBox = new JComboBox<String>(categories);
        categoryBox.setBounds(16, y + 18, width - 32, 28);
        card.add(categoryBox);
        y += 54;

        card.add(makeLabel("Subject", 16, y, 200, 16, 12, true, INK));
        final JTextField subjectField = makeField(16, y + 18, width - 32, 28);
        card.add(subjectField);
        y += 54;

        final JTextField respondentField = makeField(16, y + 18, width - 32, 28);
        if (blotter) {
            card.add(makeLabel("Respondent (if known)", 16, y, 300, 16, 12, true, INK));
            card.add(respondentField);
            y += 54;
        }

        card.add(makeLabel("Location", 16, y, 200, 16, 12, true, INK));
        final JTextField locationField = makeField(16, y + 18, width - 32, 28);
        card.add(locationField);
        y += 54;

        card.add(makeLabel("Description", 16, y, 200, 16, 12, true, INK));
        final JTextArea descriptionArea = makeTextArea();
        card.add(makeScroll(descriptionArea, 16, y + 18, width - 32, 70));
        y += 96;

        final java.util.List<java.io.File> chosenFiles = new java.util.ArrayList<java.io.File>();
        final JLabel fileLabel = makeLabel("No file uploaded (photos / videos)", 200, y, width - 216, 30, 11, false, MUTED);
        JButton uploadButton = makeButton("Upload Photos / Videos", 16, y, 176, 30, Color.WHITE, INK);
        card.add(uploadButton);
        card.add(fileLabel);
        y += 40;

        JButton submitButton = makeButton("Submit to Portal", width - 166, y, 150, 36, INK, Color.WHITE);
        card.add(submitButton);
        y += 50;
        card.setSize(width, y + 6);

        uploadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setMultiSelectionEnabled(true);
                chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                        "Photos and videos", "jpg", "jpeg", "png", "gif", "bmp", "mp4", "mov", "avi", "mkv", "webm"));
                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    chosenFiles.clear();
                    for (java.io.File f : chooser.getSelectedFiles()) chosenFiles.add(f);
                    fileLabel.setText("Attached: " + chosenFiles.size() + " file(s)");
                }
            }
        });
        submitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (subjectField.getText().trim().isEmpty() || locationField.getText().trim().isEmpty()
                        || descriptionArea.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill in the subject, location and description.");
                    return;
                }
                String description = descriptionArea.getText().trim();
                if (blotter && !respondentField.getText().trim().isEmpty()) {
                    description += "\nRespondent: " + respondentField.getText().trim();
                }
                String caseId = nextCaseId();
                StringBuilder media = new StringBuilder();
                try {
                    for (int k = 0; k < chosenFiles.size(); k++) {
                        if (k > 0) media.append(MEDIA_SEP);
                        media.append(saveMedia(chosenFiles.get(k), caseId, k + 1));
                    }
                } catch (java.io.IOException ex) {
                    JOptionPane.showMessageDialog(null, "Could not save the attachment: " + ex.getMessage());
                    return;
                }
                Incident in = new Incident(caseId, blotter ? "Blotter" : "Issue",
                        (String) categoryBox.getSelectedItem(), subjectField.getText().trim(),
                        currentUser[2], currentUser[0], locationField.getText().trim(), description,
                        media.toString(), daysAgo(0), "Submitted");
                reports.add(in);
                Database.insertIncident(in);
                addLog("New Report Received", "Case " + in.id + " - " + in.title);
                showToast(Page_RESIDENT.this, "Submitted! Case " + in.id + " - follow it under Track Status.",
                        Page_RESIDENT.this.getWidth() - 370, 72);
                showTab(currentTab.equals("Dashboard") ? "Dashboard" : "Track Status");
            }
        });
        return card;
    }

    private JPanel createTrackPage() {
        JPanel page = new JPanel(null);
        page.setBackground(BG);

        page.add(makeIcon("track.png", 64, 40, 15, 64, 64));
        page.add(makeLabel("Track Status", 116, 15, 700, 34, 24, true, INK));
        page.add(makeLabel("Follow every blotter and report you have filed. Click Details to see the barangay's notes.",
                116, 50, 800, 22, 13, false, MUTED));

        JPanel card = makeCard(40, 95, 1000, 520, Color.WHITE);
        page.add(card);

        final JTextField searchField = makeField(16, 14, 240, 30);
        card.add(searchField);
        final JComboBox<String> filterBox = new JComboBox<String>(STATUSES);
        filterBox.insertItemAt("All statuses", 0);
        filterBox.setSelectedIndex(0);
        filterBox.setBounds(266, 14, 160, 30);
        card.add(filterBox);
        JButton searchButton = makeButton("Search", 436, 14, 90, 30, INK, Color.WHITE);
        card.add(searchButton);

        final JScrollPane scroll = makeScroll(createCaseList(0, "", "All statuses", 950, INTRO), 16, 56, 966, 445);
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll);

        ActionListener apply = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                scroll.setViewportView(createCaseList(0, searchField.getText(), (String) filterBox.getSelectedItem(), 950, 0));
            }
        };
        searchButton.addActionListener(apply);
        searchField.addActionListener(apply);
        filterBox.addActionListener(apply);
        return page;
    }

    private JPanel createCaseList(int limit, String query, String statusFilter, int width, int baseDelay) {
        JPanel list = new JPanel(null);
        list.setBackground(Color.WHITE);
        query = query.trim().toLowerCase();

        int y = 0, shown = 0;
        for (int i = reports.size() - 1; i >= 0; i--) {
            Incident in = reports.get(i);
            if (!in.reporterUser.equalsIgnoreCase(currentUser[0])) continue;
            if (!statusFilter.equals("All statuses") && !in.status.equals(statusFilter)) continue;
            if (!query.isEmpty() && !(in.id + " " + in.title).toLowerCase().contains(query)) continue;
            if (limit > 0 && shown >= limit) break;
            JPanel caseCard = createCaseCard(in, 0, y, width - 8, baseDelay + shown * 80);
            list.add(caseCard);
            slideIn(caseCard, -60, 0, baseDelay + shown * 80);
            y += 105;
            shown++;
        }
        if (shown == 0) {
            list.add(makeLabel("No reports found. File a blotter or report an issue to get started.", 10, 10, 500, 20, 12, false, MUTED));
            y = 40;
        }
        list.setPreferredSize(new Dimension(width, y));
        return list;
    }

    private JPanel createCaseCard(final Incident in, int x, int y, int w, int delay) {
        JPanel card = makeCard(x, y, w, 95, Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(LINE, 2));

        card.add(makeLabel("Case " + in.id + ":  " + in.kind, 12, 6, 300, 16, 11, false, MUTED));
        card.add(makePill(in.status, statusBg(in.status), statusColor(in.status), w - 120, 8, 104, 20));
        card.add(makeLabel(in.title, 12, 26, 400, 22, 15, true, INK));
        String d = in.description.split("\n")[0];
        card.add(makeLabel(d.length() > 100 ? d.substring(0, 97) + "..." : d, 12, 48, w - 40, 16, 11, false, MUTED));

        JProgressBar bar = new JProgressBar(0, 100);
        animateBar(bar, (statusStep(in.status) + 1) * 25, delay + 250);
        bar.setForeground(statusColor(in.status));
        bar.setBackground(new Color(0xE5E7EB));
        bar.setBorderPainted(false);
        bar.setBounds(12, 74, w - 140, 10);
        card.add(bar);

        JButton details = makeButton("Details", w - 104, 60, 90, 26, Color.WHITE, INK);
        details.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showDetails(in);
            }
        });
        card.add(details);
        return card;
    }

    private void showDetails(Incident in) {
        String msg = "Case " + in.id + " (" + in.kind + ")\n"
                + "Subject: " + in.title + "\nCategory: " + in.category + "\nLocation: " + in.location
                + "\nDate filed: " + in.date
                + "\nStatus: " + in.status + (in.verified ? " (verified by barangay)" : "")
                + "\nAssigned to: " + in.assignedTo
                + "\n\nYour report:\n" + in.description
                + "\n\nBarangay notes:\n" + noteHistory(in);
        JTextArea area = makeTextArea();
        area.setText(msg);
        area.setEditable(false);
        area.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(420, 300));
        JOptionPane.showMessageDialog(null, scroll, "Report Details", JOptionPane.PLAIN_MESSAGE);
    }
}
