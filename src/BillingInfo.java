import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import rms.RMS;

import java.sql.*;

public class BillingInfo extends JFrame implements TextListener {
    private Container c;
    private JLabel lblFood, lblQuantity;
    private JLabel lblFoodErr, lblQuantityErr;
    private JComboBox<String> cbFoods;
    private TextField txtQuantity;
    private JButton btnAdd, btnCheckout, btnBack;
    private List lstSelectedFoodName, lstSelectedFoodQuantity, lstSelectedFoodPrice;
    private boolean itemAdded = false;
    private int total = 0;

    private Connection conn;
    private Statement stmt;
    private ResultSet rs;
    private String sql = "";

    public BillingInfo() {
        connect();
    }

    private void connect() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/restaurant_management", "root", "");
            stmt = conn.createStatement();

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
        setTitle("Billing Info");

        Panel mainPanel = new Panel(new GridLayout(2, 1));
        Panel selection = new Panel(new GridBagLayout());
        Panel selectionLists = new Panel(new GridLayout(1, 3));
        Panel footer = new Panel(new FlowLayout(FlowLayout.RIGHT));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        lblFood = new JLabel("Select a Food: ");
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        selection.add(lblFood, gbc);

        cbFoods = new JComboBox<>();
        cbFoods.addItem("Select a Food");
        try {
            sql = "SELECT * FROM `food`";
            rs = stmt.executeQuery(sql);

            while (rs.next())
                cbFoods.addItem(rs.getString("name"));
        } catch (Exception e) {
            System.out.println(e);
        }
        gbc.gridy = 0;
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        selection.add(cbFoods, gbc);

        gbc.fill = GridBagConstraints.NONE;
        lblFoodErr = new JLabel(" ");
        lblFoodErr.setForeground(Color.RED);
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        selection.add(lblFoodErr, gbc);

        lblQuantity = new JLabel("Enter Quantity: ");
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.BASELINE_LEADING;
        selection.add(lblQuantity, gbc);

        txtQuantity = new TextField(20);
        gbc.gridy = 2;
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.BASELINE_LEADING;
        selection.add(txtQuantity, gbc);

        lblQuantityErr = new JLabel(" ");
        lblQuantityErr.setForeground(Color.RED);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        selection.add(lblQuantityErr, gbc);

        btnAdd = new JButton("Add Item");
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                if (cbFoods.getSelectedItem().equals("Select a Food")) {
                    lblFoodErr.setText("Select a Food First");
                } else {
                    lblFoodErr.setText(" ");
                    if (txtQuantity.getText().isEmpty()) {
                        lblQuantityErr.setText("Enter the Quantity of Food !");
                        return;
                    }

                    if (!lblQuantityErr.getText().equals(" "))
                        return;

                    try {
                        sql = "SELECT * FROM `food` WHERE `name` = '" + cbFoods.getSelectedItem() + "'";
                        rs = stmt.executeQuery(sql);

                        if (rs.next()) {
                            int price;
                            price =Integer.parseInt(rs.getString("price")) * Integer.parseInt(txtQuantity.getText());
                            lstSelectedFoodName.add(cbFoods.getSelectedItem().toString());
                            lstSelectedFoodQuantity.add(txtQuantity.getText());
                            lstSelectedFoodPrice.add(String.valueOf(price));

                            txtQuantity.setText("");
                            cbFoods.setSelectedIndex(0);
                            itemAdded = true;
                            total += price;
                        }
                    } catch (Exception e) {
                        System.out.println(e);
                    }
                }
            }
        });
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        selection.add(btnAdd, gbc);

        lstSelectedFoodName = new List(10);
        lstSelectedFoodName.add("Food Name");
        lstSelectedFoodName.add("------------------------------");
        lstSelectedFoodQuantity = new List(10);
        lstSelectedFoodQuantity.add("Quantiy");
        lstSelectedFoodQuantity.add("------------------------------");
        lstSelectedFoodPrice = new List(10);
        lstSelectedFoodPrice.add("Total Price");
        lstSelectedFoodPrice.add("------------------------------");

        selectionLists.add(lstSelectedFoodName);
        selectionLists.add(lstSelectedFoodQuantity);
        selectionLists.add(lstSelectedFoodPrice);

        mainPanel.add(selection);
        mainPanel.add(selectionLists);

        btnCheckout = new JButton("Check Out");
        btnCheckout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                if (itemAdded) {
                    JOptionPane.showMessageDialog(c, "Total Bill Amount is: " + total, "Bill",
                            JOptionPane.DEFAULT_OPTION);
                } else {
                    new Login();
                    dispose();
                }
            }
        });
        footer.add(btnCheckout);

        btnBack = new JButton("Go Back");
        btnBack.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                new Login();
                dispose();
            }
        });
        footer.add(btnBack);

        c.add(mainPanel);
        c.add(footer, "South");

        setVisible(true);
    }

    @Override
    public void textValueChanged(TextEvent te) {
        if (txtQuantity.getText().isEmpty()){
            lblQuantityErr.setText(" ");
        } else if (new RMS().checkLong(txtQuantity.getText()) == -1) {
            lblQuantityErr.setText("Digits must be entered");
        } else {
            lblQuantityErr.setText(" ");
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

            new BillingInfo();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
