// package (Add path or folder path to enalble the system to look for the other files. After that, activate this package code);

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Page_LOGIN extends Page_BASE {


    private JTextField userField;
    private JPasswordField passField;
    private JLabel userLabel, errorLabel, hintLabel;
    private JButton residentTab, adminTab;
    private boolean adminMode = false;

    public Page_LOGIN() {
        super();

        JPanel header = new JPanel(null);
        header.setBounds(0, 0, PAGE_W, 60);
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        header.add(makeIcon("logo.png", 40, 20, 10, 40, 40));
        header.add(makeLabel("<html><b>Barangay</b><br>Incident Report System</html>", 68, 10, 200, 40, 12, false, INK));
        add(header);

        JPanel card = makeCard(120, 100, 860, 500, Color.WHITE);
        add(card);
        slideIn(card, 0, 45, INTRO);              

        JPanel left = new JPanel(null);
        left.setBounds(2, 2, 418, 496);
        left.setBackground(LIME);
        left.add(makeLabel("<html><div style='width:300px'>Report Incidents, Complaints, and Issues Online.</div></html>",
                28, 28, 370, 110, 28, true, INK));
        left.add(makeLabel("Fast. Reliable. Secure.", 28, 145, 300, 24, 15, false, INK));
        left.add(makeIcon("hero.png", 270, 60, 190, 300, 290));
        card.add(left);

        residentTab = makeButton("Resident Access", 450, 40, 188, 34, INK, Color.WHITE);
        adminTab = makeButton("Barangay Admin / Official", 642, 40, 188, 34, Color.WHITE, INK);
        card.add(residentTab);
        card.add(adminTab);

        userLabel = makeLabel("Resident ID / Email", 450, 95, 380, 18, 12, true, INK);
        card.add(userLabel);
        userField = makeField(450, 115, 380, 34);
        card.add(userField);

        card.add(makeLabel("Password", 450, 160, 380, 18, 12, true, INK));
        passField = new JPasswordField();
        passField.setBounds(450, 180, 380, 34);
        passField.setBorder(userField.getBorder());
        card.add(passField);

        JCheckBox remember = new JCheckBox("Remember me");
        remember.setBounds(450, 222, 150, 24);
        remember.setBackground(Color.WHITE);
        card.add(remember);
        JButton forgot = new JButton("Forgot Password?");
        forgot.setBounds(670, 222, 160, 24);
        forgot.setBorderPainted(false);
        forgot.setContentAreaFilled(false);
        forgot.setFocusPainted(false);
        forgot.setForeground(MUTED);
        card.add(forgot);

        errorLabel = makeLabel(" ", 450, 250, 380, 20, 12, true, new Color(0xB91C1C));
        card.add(errorLabel);
        hintLabel = makeLabel(" ", 450, 322, 380, 16, 11, false, MUTED);
        card.add(hintLabel);

        JButton loginButton = makeButton("Log In to Portal", 450, 275, 380, 40, INK, Color.WHITE);
        card.add(loginButton);
        JLabel orLabel = makeLabel("OR", 450, 344, 380, 16, 11, false, MUTED);
        orLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(orLabel);
        JButton registerButton = makeButton("Register New Account", 450, 366, 380, 38, Color.WHITE, INK);
        card.add(registerButton);
        JButton emergencyButton = makeButton("Emergency Quick Report (Guest)", 450, 412, 380, 38, Color.WHITE, INK);
        card.add(emergencyButton);

        residentTab.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                adminMode = false;
                updateMode();
            }
        });
        adminTab.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                adminMode = true;
                updateMode();
            }
        });
        ActionListener loginListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        };
        loginButton.addActionListener(loginListener);
        userField.addActionListener(loginListener);
        passField.addActionListener(loginListener);
        forgot.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null, "Please visit the Barangay Hall with a valid ID to reset your password.");
            }
        });
        registerButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                doRegister();
            }
        });
        emergencyButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                doEmergency();
            }
        });

        updateMode();
    }

    private void updateMode() {
        residentTab.setBackground(adminMode ? Color.WHITE : INK);
        residentTab.setForeground(adminMode ? INK : Color.WHITE);
        adminTab.setBackground(adminMode ? INK : Color.WHITE);
        adminTab.setForeground(adminMode ? Color.WHITE : INK);
        userLabel.setText(adminMode ? "Official ID / Username" : "Resident ID / Email");
        hintLabel.setText(adminMode ? "Demo account - ID: admin   Password: admin123"
                                    : "Demo account - ID: resident   Password: 1234");
        errorLabel.setText(" ");
        userField.setText("");
        passField.setText("");
    }

    private void doLogin() {
        String id = userField.getText().trim();
        String pw = new String(passField.getPassword());
        String role = adminMode ? "admin" : "resident";

        if (id.isEmpty() || pw.isEmpty()) {
            errorLabel.setText("Please enter your ID and password.");
            return;
        }
        for (String[] u : users) {
            if (u[0].equalsIgnoreCase(id) && u[1].equals(pw) && u[4].equals(role)) {
                currentUser = u;
                if (adminMode) {
                    showPage(new Page_BRGYADMIN(), SLIDE_LEFT);
                } else {
                    showPage(new Page_RESIDENT(), SLIDE_LEFT);
                }
                return;
            }
        }
        errorLabel.setText("Invalid credentials for this access type.");
    }

    private void doRegister() {
        JTextField name = new JTextField();
        JTextField purok = new JTextField();
        JTextField id = new JTextField();
        JPasswordField pw = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.add(new JLabel("Full name"));
        form.add(name);
        form.add(new JLabel("Purok / Street"));
        form.add(purok);
        form.add(new JLabel("Resident ID / Email"));
        form.add(id);
        form.add(new JLabel("Password"));
        form.add(pw);

        int choice = JOptionPane.showConfirmDialog(null, form, "Register New Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        if (name.getText().trim().isEmpty() || id.getText().trim().isEmpty() || pw.getPassword().length == 0) {
            JOptionPane.showMessageDialog(null, "Name, ID and password are required.");
            return;
        }
        for (String[] u : users) {
            if (u[0].equalsIgnoreCase(id.getText().trim())) {
                JOptionPane.showMessageDialog(null, "That ID is already registered.");
                return;
            }
        }
        users.add(new String[]{id.getText().trim(), new String(pw.getPassword()), name.getText().trim(),
                purok.getText().trim().isEmpty() ? "Purok 1" : purok.getText().trim(), "resident"});
        JOptionPane.showMessageDialog(null, "Account created. You can now log in.");
    }

    private void doEmergency() {
        JTextField name = new JTextField();
        JTextField location = new JTextField();
        JTextArea description = makeTextArea();
        description.setRows(4);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.add(new JLabel("Your name (optional)"));
        form.add(name);
        form.add(new JLabel("Location of emergency"));
        form.add(location);
        form.add(new JLabel("What is happening?"));
        form.add(new JScrollPane(description));

        int choice = JOptionPane.showConfirmDialog(null, form, "Emergency Quick Report (Guest)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        if (location.getText().trim().isEmpty() || description.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Location and description are required.");
            return;
        }
        Incident in = new Incident(nextCaseId(), "Issue", "Peace & Order", "Emergency Report",
                name.getText().trim().isEmpty() ? "Guest" : name.getText().trim(), "guest",
                location.getText().trim(), description.getText().trim(), "", daysAgo(0), "High", "Submitted");
        reports.add(in);
        addLog("New Report Received", "Case " + in.id + " - " + in.title);
        JOptionPane.showMessageDialog(null, "Your emergency report was sent to the barangay.\nCase No.: " + in.id
                + "\nFor life-threatening emergencies please also call 911.");
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Barangay Incident Report System (B.I.R.S.)");
        frame.setSize(PAGE_W, PAGE_H + 40);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.add(root);
        showPage(new Page_LOGIN());
        frame.setVisible(true);
    }
}
