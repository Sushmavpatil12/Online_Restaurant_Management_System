import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;

import java.sql.*;

public class FoodInfo extends JFrame {
    private Container c;
    private JTable jtInfo;
    private JButton btnBack, btnSave;

    private Connection conn;
    private Statement stmt;
    private ResultSet rs;
    private String sql = "";

    String[] IDs = new String[100];

    public FoodInfo() {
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
        c = getContentPane();
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);
        setTitle("Food Details");

        String[] cols = { "ID", "Name", "Price", "Quantity"};
        String[][] data = new String[100][4];

        try {
            stmt = conn.createStatement();
            sql = "SELECT * FROM `food`";
            rs = stmt.executeQuery(sql);

            int i = 0;
            while (rs.next()) {
                IDs[i] = new String();
                IDs[i] = rs.getString("id");
                data[i][0] = rs.getString("id");
                data[i][1] = rs.getString("name");
                data[i][2] = rs.getString("price");
                data[i][3] = rs.getString("quantity");
                i++;
            }
        } catch (Exception e) {
            System.out.println(e);
        }

        jtInfo = new JTable(data, cols);
        jtInfo.getModel().addTableModelListener(new TableModelListener() {
            public void tableChanged(TableModelEvent tme) {
                btnSave.setEnabled(true);
            }
        });
        c.add(new JScrollPane(jtInfo, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS));

        btnSave = new JButton("Save Details");
        btnSave.setEnabled(false);
        btnSave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                saveDetails();
                btnSave.setEnabled(false);
            }
        });

        btnBack = new JButton("Go Back");
        btnBack.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                try {
                    if (btnSave.isEnabled()) {
                        int result = JOptionPane.showConfirmDialog(c, "Do you want to Save Changes?", "",
                                JOptionPane.YES_NO_OPTION);
                        if (result == 0) {
                            saveDetails();
                            btnSave.setEnabled(false);
                            new Login();
                            dispose();
                        } else if (result == 1) {
                            btnSave.setEnabled(false);
                            new Login();
                            dispose();
                        }
                    } else {
                        new Login();
                        dispose();
                    }
                } catch (Exception e) {
                    System.out.println(e);
                }
            }
        });

        Panel footer = new Panel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(btnSave);
        footer.add(btnBack);
        c.add(footer, "South");

        setVisible(true);
    }

    private void saveDetails() {
        String[][] data = new String[100][4];
        int count = 0;

        try {
            sql = "SELECT * FROM `food`";
            rs = stmt.executeQuery(sql);
            while (rs.next())
                count++;

            for (int i = 0; i <= count; i++)
                for (int j = 0; j < 4; j++) {
                    data[i][j] = String.valueOf(jtInfo.getValueAt(i, j));
                }

            for (int i = 0; i <= count; i++) {
                sql = "UPDATE `food` SET `id` = '" + data[i][0] + "', `name` = '" + data[i][1].toUpperCase() + "', `price` = '"
                        + data[i][2] + "', `quantity` = '" + data[i][3] + "' WHERE `id` = '" + IDs[i]
                        + "'";

                if (stmt.executeUpdate(sql) == 1) {
                    System.out.println("s");
                }
            }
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

            new FoodInfo();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}