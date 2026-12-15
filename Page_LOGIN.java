import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class Page_LOGIN extends Page_BASE {

    private final JComboBox<String> cbRole = new JComboBox<>(new String[]{"Resident", "Barangay Admin"});
    private final JTextField tfUser = field();
    private final JPasswordField pfPass = new JPasswordField();

    public Page_LOGIN() {
        super("Barangay Incident Reporting System - Login", 620, 640);

        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BG);

        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(Color.WHITE);
        box.setBorder(new CompoundBorder(new LineBorder(SALMON, 3, true), new EmptyBorder(30, 40, 30, 40)));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridwidth = 2; g.insets = new Insets(4, 0, 4, 0); g.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Barangay Incident Reporting", SwingConstants.CENTER);
        title.setFont(F_TITLE); title.setForeground(DARK);
        g.gridy = 0; box.add(title, g);

        JLabel sub = new JLabel("Report concerns fast. Track them online.", SwingConstants.CENTER);
        sub.setFont(F_BASE); sub.setForeground(LAVEND.darker());
        g.gridy = 1; g.insets = new Insets(0, 0, 22, 0); box.add(sub, g);

        cbRole.setFont(F_BASE); cbRole.setBackground(Color.WHITE);
        pfPass.setFont(F_BASE);
        pfPass.setBorder(new CompoundBorder(new LineBorder(LAVEND), new EmptyBorder(6, 8, 6, 8)));

        g.gridwidth = 1; g.insets = new Insets(8, 0, 8, 14);
        String[] labels = {"User Type", "Username", "Password"};
        JComponent[] comps = {cbRole, tfUser, pfPass};
        for (int i = 0; i < 3; i++) {
            g.gridy = 2 + i; g.gridx = 0; g.weightx = 0; box.add(label(labels[i]), g);
            g.gridx = 1; g.weightx = 1; g.insets = new Insets(8, 0, 8, 0);
            comps[i].setPreferredSize(new Dimension(220, 34));
            box.add(comps[i], g);
            g.insets = new Insets(8, 0, 8, 14);
        }

        JButton login = button("Login", MINT);
        JButton exit = button("Exit", SALMON);
        JPanel btns = new JPanel(new GridLayout(1, 2, 12, 0));
        btns.setOpaque(false);
        btns.add(login); btns.add(exit);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; g.insets = new Insets(20, 0, 6, 0);
        box.add(btns, g);

        JLabel hint = new JLabel("<html><center>Demo: <b>juan / 1234</b> (Resident)<br><b>admin / admin123</b> (Barangay Admin)</center></html>",
                SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.gridy = 6; g.insets = new Insets(10, 0, 0, 0); box.add(hint, g);

        login.addActionListener(e -> doLogin());
        exit.addActionListener(e -> endProgram());          
        pfPass.addActionListener(e -> doLogin());

        page.add(box);
        add(page);
    }

    private void doLogin() {
        String u = tfUser.getText().trim().toLowerCase();
        String p = new String(pfPass.getPassword());
        String role = (String) cbRole.getSelectedItem();
        String[] rec = USERS.get(u);

        if (rec == null || !rec[0].equals(p) || !rec[1].equals(role)) {
            JOptionPane.showMessageDialog(this, "Invalid credentials or wrong user type.",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        dispose();                                           
        if (role.equals("Resident")) {
            new Page_RESIDENT(rec[2]).setVisible(true);       
        } else {
            new Page_BRGYADMIN(rec[2]).setVisible(true);          
        }
    }

    public static void main(String[] args) {                 
        useLookAndFeel();
        SwingUtilities.invokeLater(() -> new Page_LOGIN().setVisible(true));
    }
}