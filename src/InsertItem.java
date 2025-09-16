import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import rms.RMS;

import java.sql.*;

public class InsertItem extends JFrame implements TextListener {
    private Container c;
    private JButton btnOk, btnBack;
    private JLabel lblName, lblPrice, lblQuantity, lblStatus;
    private JLabel lblNameErr, lblPriceErr, lblQuantityErr;
    private TextField txtName, txtPrice, txtQuantity;

    private Connection conn;
    private Statement stmt;
    private ResultSet rs;
    private String sql = "";

    public InsertItem() {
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
        setTitle("Insert Item");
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

        lblPrice = new JLabel("Price: ");
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.BASELINE_LEADING;
        c.add(lblPrice, gbc);

        txtPrice = new TextField(20);
        txtPrice.addTextListener(this);
        gbc.gridy = 2;
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        c.add(txtPrice, gbc);

        lblPriceErr = new JLabel(" ");
        lblPriceErr.setForeground(Color.RED);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        c.add(lblPriceErr, gbc);

        lblQuantity = new JLabel("Quantity: ");
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.BASELINE_LEADING;
        c.add(lblQuantity, gbc);

        txtQuantity = new TextField(20);
        txtQuantity.addTextListener(this);
        gbc.gridy = 4;
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        c.add(txtQuantity, gbc);

        lblQuantityErr = new JLabel(" ");
        lblQuantityErr.setForeground(Color.RED);
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        c.add(lblQuantityErr, gbc);

        btnOk = new JButton("Insert");
        btnOk.setFont(new Font("Thoma", Font.BOLD, 14));
        btnOk.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                insert();
            }
        });
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.ipadx = 20;
        gbc.insets = new Insets(16, 0, 10, 0);
        c.add(btnOk, gbc);

        lblStatus = new JLabel(" ");
        gbc.gridy = 7;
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
        gbc.gridy = 8;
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

        if (txtPrice.getText().isEmpty()) {
            lblPriceErr.setText(" ");
        } else if (new RMS().checkLong(txtPrice.getText()) == -1) {
            lblPriceErr.setText("Digits must be entered");
        } else {
            lblPriceErr.setText(" ");
        }

        if (txtQuantity.getText().isEmpty()) {
            lblQuantityErr.setText(" ");
        } else if (new RMS().checkLong(txtQuantity.getText()) == -1) {
            lblQuantityErr.setText("Digits must be entered");
        } else {
            lblQuantityErr.setText(" ");
        }
    }

    private void insert() {
        boolean returnFlag = false;

        if (txtName.getText().isEmpty()) {
            lblNameErr.setText("Please Enter Name of Food");
            returnFlag = true;
        }
        if (txtPrice.getText().isEmpty()) {
            lblPriceErr.setText("Please Enter Price of Food");
            returnFlag = true;
        }
        if (txtQuantity.getText().isEmpty()) {
            lblQuantityErr.setText("Please Enter Quantity of Food");
            returnFlag = true;
        }

        if (!(lblNameErr.getText().equals(" ") && lblPriceErr.getText().equals(" ")
                && lblQuantityErr.getText().equals(" ")))
            returnFlag = true;

        if (returnFlag) {
            return;
        }

        try {
            int count = 0;
            stmt = conn.createStatement();

            sql = "SELECT * FROM `food`";
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                count += 1;
            }

            sql = "INSERT INTO `food`(`id`, `name`, `price`, `quantity`) VALUES ('" + (++count) + "', '"
                    + txtName.getText().toUpperCase()
                    + "', '" + txtPrice.getText() + "', '" + txtQuantity.getText() + "')";

            if (stmt.executeUpdate(sql) == 1) {
                lblStatus.setText("Food details inserted successfully !");
                txtName.setText("");
                txtPrice.setText("");
                txtQuantity.setText("");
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

            new InsertItem();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
