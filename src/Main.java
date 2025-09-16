import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

public class Main extends JFrame {
    private Container c;
    private JButton btnInsertItem, btnBillingInfo, btnFoodInfo, btnDeleteItem, btnLogout, btnExit;
    private JLabel lblTitle, lblMenu, lblLogin;
    private Panel main;

    private Connection conn;
    private Statement stmt;
    private ResultSet rs;
    private String sql = "";
    private String tempAcno;

    public Main() {
        connect();
    }

    private void connect() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/restaurant_management", "root", "");
            conn.createStatement();

            if (conn != null) {
                initFrame();
            }
        } catch (Exception e) {
            new Error404();
        }
    }

    private void initFrame() {
        boolean flag = true;
        c = getContentPane();
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);
        setTitle("Menu");

        lblLogin = new JLabel("", JLabel.CENTER);
        try {
            stmt = conn.createStatement();

            sql = "SELECT * FROM `details` WHERE `logged_status` = '1'";
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                tempAcno = rs.getString("login_id");
                lblLogin.setText("You are Logged in as: " + rs.getString("login_id"));
            } else {
                new Login();
                flag = false;
            }
        } catch (Exception e) {
            System.out.println(e);
        }

        if (flag) {
            GridBagConstraints gbc = new GridBagConstraints();
            main = new Panel(new GridBagLayout());

            lblTitle = new JLabel("Restaurant Management System");
            lblTitle.setFont(new Font("Cambria", Font.BOLD, 24));
            gbc.gridy = 0;
            gbc.gridx = 0;
            gbc.gridwidth = 5;
            gbc.insets = new Insets(10, 0, 30, 0);
            main.add(lblTitle, gbc);

            lblMenu = new JLabel("Menu: ");
            gbc.gridy = 1;
            gbc.gridx = 0;
            gbc.gridwidth = 1;
            gbc.insets = new Insets(6, 6, 6, 6);
            main.add(lblMenu, gbc);

            btnInsertItem = new JButton("Insert Item");
            btnInsertItem.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent ae) {
                    new InsertItem();
                    dispose();
                }
            });
            gbc.gridy = 2;
            gbc.gridx = 1;
            gbc.gridwidth = 5;
            gbc.insets = new Insets(5, 10, 5, 50);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            main.add(btnInsertItem, gbc);

            btnBillingInfo = new JButton("Billing Info");
            btnBillingInfo.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent ae) {
                    new BillingInfo();
                    dispose();
                }
            });
            gbc.gridy = 3;
            gbc.gridx = 1;
            gbc.gridwidth = 4;
            main.add(btnBillingInfo, gbc);

            btnFoodInfo = new JButton("Food Info");
            btnFoodInfo.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent ae) {
                    new FoodInfo();
                    dispose();
                }
            });
            gbc.gridy = 4;
            gbc.gridx = 1;
            gbc.gridwidth = 4;
            main.add(btnFoodInfo, gbc);

            btnDeleteItem = new JButton("Delete Item");
            btnDeleteItem.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent ae) {
                    new DeleteItem();
                    dispose();
                }
            });
            gbc.gridy = 5;
            gbc.gridx = 1;
            gbc.gridwidth = 4;
            main.add(btnDeleteItem, gbc);

            btnLogout = new JButton("Log Out");
            btnLogout.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent ae) {
                    logOut();
                }
            });
            gbc.gridy = 6;
            gbc.gridx = 1;
            gbc.gridwidth = 4;
            main.add(btnLogout, gbc);

            btnExit = new JButton("Exit");
            btnExit.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent ae) {
                    dispose();
                }
            });
            gbc.gridy = 7;
            gbc.gridx = 1;
            gbc.gridwidth = 4;
            main.add(btnExit, gbc);

            c.add(lblLogin, BorderLayout.NORTH);
            c.add(main);

            setVisible(true);
        }
    }

    private void logOut() {
        try {
            sql = "UPDATE `details` SET `logged_status` = '0' WHERE `login_id` = '" + tempAcno
                    + "'";
            stmt.executeUpdate(sql);

            new Login();
            dispose();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

            new Main();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
