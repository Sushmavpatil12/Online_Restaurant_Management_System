import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;
import rms.RMS;

public class Signup extends JFrame implements TextListener {
    private Container c;
    private JButton btnSignup, btnGoBack;
    private JLabel lblSignup, lblUsername, lblPassword, lblStatus;
    private JLabel lblUsernameErr, lblPasswordErr;
    private TextField txtUsername, txtPassword;

    private Connection conn;
    private Statement stmt;
    private String sql;

    public Signup() {
        connect();
    }

    private void connect() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/restaurant_management", "root", "");
            stmt = conn.createStatement();

            if (conn != null)
                initFrame();
        } catch (Exception e) {
            new Error404();
        }
    }

    private void initFrame() {
        c = getContentPane();
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        setSize(400, 500);
        setLocationRelativeTo(null);
        setTitle("Signup");

        GridBagConstraints gbc = new GridBagConstraints();

        lblSignup = new JLabel("Signup");
        lblSignup.setFont(new Font("Cambria", Font.BOLD, 24));
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(5, 0, 5, 0);
        c.add(lblSignup, gbc);

        lblUsername = new JLabel("Username: ");
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.insets = new Insets(10, 10, 10, 10);
        c.add(lblUsername, gbc);

        txtUsername = new TextField(20);
        txtUsername.addTextListener(this);
        gbc.gridy = 1;
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        c.add(txtUsername, gbc);

        lblUsernameErr = new JLabel(" ");
        lblUsernameErr.setForeground(Color.RED);
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        c.add(lblUsernameErr, gbc);

        lblPassword = new JLabel("Password: ");
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.insets = new Insets(10, 10, 10, 10);
        c.add(lblPassword, gbc);

        txtPassword = new TextField(20);
        txtPassword.addTextListener(this);
        gbc.gridy = 3;
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        c.add(txtPassword, gbc);

        lblPasswordErr = new JLabel(" ");
        lblPasswordErr.setForeground(Color.RED);
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        c.add(lblPasswordErr, gbc);

        btnSignup = new JButton("Signup");
        btnSignup.setFont(new Font("Thoma", Font.BOLD, 14));
        btnSignup.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                signUp();
            }
        });
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.ipadx = 20;
        gbc.insets = new Insets(16, 0, 10, 0);
        c.add(btnSignup, gbc);

        lblStatus = new JLabel("");
        lblStatus.setForeground(Color.RED);
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.insets = new Insets(6, 0, 6, 0);
        c.add(lblStatus, gbc);

        btnGoBack = new JButton("Go Back");
        btnGoBack.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                new Login();
                dispose();
            }
        });
        gbc.gridy = 7;
        gbc.gridx = 3;
        gbc.anchor = GridBagConstraints.BELOW_BASELINE_TRAILING;
        gbc.insets = new Insets(3, 3, 3, 0);
        c.add(btnGoBack, gbc);

        setVisible(true);
    }

    @Override
    public void textValueChanged(TextEvent te) {
        if (txtUsername.getText().isEmpty()) {
            lblUsernameErr.setText(" ");
        } else if (new RMS().isDigitPresent(txtUsername.getText())) {
            lblUsernameErr.setText("Username cannot contain digits");
        } else {
            lblUsernameErr.setText(" ");
        }

        if (txtPassword.getText().isEmpty()) {
            lblPasswordErr.setText(" ");
        } else if (txtPassword.getText().length() < 3) {
            lblPasswordErr.setText("Password length must be greater than 3");
        } else if (txtPassword.getText().length() > 15) {
            lblPasswordErr.setText("Password length must be less than 15");
        } else if (txtPassword.getText().equals(txtPassword.getText().toLowerCase())) {
            lblPasswordErr.setText("Password must contain at least 1 Capital Letter");
        } else if (!new RMS().isDigitPresent(txtPassword.getText())) {
            lblPasswordErr.setText("Password must contain at least 1 Digit");
        } else {
            lblPasswordErr.setText(" ");
        }
    }

    private void signUp() {
        boolean returnFlag = false;

        if (txtUsername.getText().isEmpty()) {
            lblUsernameErr.setText("Please fill this Field");
            returnFlag = true;
        }

        if (txtPassword.getText().isEmpty()) {
            lblPasswordErr.setText("Please fill this Field");
            returnFlag = true;
        }

        if (!(lblUsernameErr.getText().equals(" ") && lblPasswordErr.getText().equals(" "))) {
            returnFlag = true;
        }

        if (returnFlag) {
            return;
        }

        try {
            sql = "INSERT INTO `details`(`login_id`, `password`, `logged_status`) VALUES ('"
                    + txtUsername.getText() + "', '" + txtPassword.getText() + "', '0')";

            if (stmt.executeUpdate(sql) == 1) {
                new Login();
                dispose();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void main(String args[]) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

            new Signup();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
