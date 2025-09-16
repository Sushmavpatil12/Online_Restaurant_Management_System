import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import rms.RMS;

import java.sql.*;

public class DeleteItem extends JFrame implements TextListener {
    private Container c;
    private JButton btnDelete, btnBack;
    private JLabel lblName, lblStatus;
    private JLabel lblNameErr;
    private TextField txtName;

    private Connection conn;
    private Statement stmt;
    private String sql = "";

    public DeleteItem() {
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
        setTitle("Delete Item");
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        lblName = new JLabel("Name: ");
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.BASELINE_LEADING;
        c.add(lblName, gbc);

        txtName = new TextField(20);
        txtName.addTextListener(this);
        gbc.gridy = 0;
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        c.add(txtName, gbc);

        lblNameErr = new JLabel(" ");
        lblNameErr.setForeground(Color.RED);
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        c.add(lblNameErr, gbc);

        btnDelete = new JButton("Delete Item");
        btnDelete.setFont(new Font("Thoma", Font.BOLD, 14));
        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                delete();
            }
        });
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.ipadx = 20;
        gbc.insets = new Insets(16, 0, 10, 0);
        c.add(btnDelete, gbc);

        lblStatus = new JLabel(" ");
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(6, 0, 6, 0);
        c.add(lblStatus, gbc);

        btnBack = new JButton("Go Back");
        btnBack.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                new Login();
                dispose();
            }
        });
        gbc.gridy = 4;
        gbc.gridx = 3;
        gbc.anchor = GridBagConstraints.BELOW_BASELINE_TRAILING;
        gbc.insets = new Insets(3, 3, 3, 0);
        c.add(btnBack, gbc);

        setVisible(true);
    }

    @Override
    public void textValueChanged(TextEvent te) {
        if (txtName.getText().isEmpty()) {
            lblNameErr.setText(" ");
        } else if (new RMS().isDigitPresent(txtName.getText())) {
            lblNameErr.setText("Name cannot contain digits");
        } else {
            lblNameErr.setText(" ");
        }
    }

    private void delete() {
        boolean returnFlag = false;

        if (txtName.getText().isEmpty()) {
            lblNameErr.setText("Please Enter Name of Food");
            returnFlag = true;
        }

        if (!lblNameErr.getText().equals(" "))
            returnFlag = true;

        if (returnFlag) {
            return;
        }

        try {
            stmt = conn.createStatement();

            sql = "DELETE FROM `food` WHERE `name`= '" + txtName.getText().toUpperCase() + "'";
            if (stmt.executeUpdate(sql) == 1){
                lblStatus.setForeground(Color.BLACK);
                lblStatus.setText("Food Deleted Successfully !");
                txtName.setText("");
            } else {
                lblStatus.setForeground(Color.RED);
                lblStatus.setText(txtName.getText().toUpperCase() + " not Found !");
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

            new DeleteItem();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
