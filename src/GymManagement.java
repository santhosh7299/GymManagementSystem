import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.util.ArrayList;
import java.sql.*;

class Member {
    int id;
    String name;
    int age;
    String membershipType;
    double bodyweight;
    double targetgoal;
    String joiningDate;

    Member(int id, String name, int age, String membershipType, double bodyweight, double targetgoal, String joiningDate) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.membershipType = membershipType;
        this.bodyweight = bodyweight;
        this.targetgoal = targetgoal;
        this.joiningDate = joiningDate;
    }
}

public class GymManagement extends JFrame {
    private static final String url = "jdbc:mysql://localhost:3306/GymManagementDBMS";
    private static final String user = "root";
    private static final String password = "7299";

    private JTextField txtId, txtName, txtAge, txtBodyWeight, txtTargetWeight, txtJoiningDate;
    private JComboBox<String> cmbMembership;
    private DefaultTableModel model;
    private JTable table;

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public GymManagement() {
        setTitle("Gym Management System");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblId = new JLabel("ID:");
        lblId.setBounds(20, 20, 100, 25);
        add(lblId);
        txtId = new JTextField();
        txtId.setBounds(120, 20, 150, 25);
        add(txtId);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(20, 60, 100, 25);
        add(lblName);
        txtName = new JTextField();
        txtName.setBounds(120, 60, 150, 25);
        add(txtName);

        JLabel lblAge = new JLabel("Age:");
        lblAge.setBounds(20, 100, 100, 25);
        add(lblAge);
        txtAge = new JTextField();
        txtAge.setBounds(120, 100, 150, 25);
        add(txtAge);

        JLabel lblMembership = new JLabel("Membership:");
        lblMembership.setBounds(20, 140, 100, 25);
        add(lblMembership);
        String[] memberships = {"Monthly", "Quarterly", "Yearly"};
        cmbMembership = new JComboBox<>(memberships);
        cmbMembership.setBounds(120, 140, 150, 25);
        add(cmbMembership);

        JLabel lblBodyWeight = new JLabel("Body Weight:");
        lblBodyWeight.setBounds(20, 180, 100, 25);
        add(lblBodyWeight);
        txtBodyWeight = new JTextField();
        txtBodyWeight.setBounds(120, 180, 150, 25);
        add(txtBodyWeight);

        JLabel lblTargetWeight = new JLabel("Target Weight:");
        lblTargetWeight.setBounds(20, 220, 100, 25);
        add(lblTargetWeight);
        txtTargetWeight = new JTextField();
        txtTargetWeight.setBounds(120, 220, 150, 25);
        add(txtTargetWeight);

        JLabel lblJoiningDate = new JLabel("Joining Date (YYYY-MM-DD):");
        lblJoiningDate.setBounds(20, 260, 200, 25);
        add(lblJoiningDate);
        txtJoiningDate = new JTextField();
        txtJoiningDate.setBounds(220, 260, 120, 25);
        add(txtJoiningDate);

        JButton btnAdd = new JButton("Add");
        btnAdd.setBounds(20, 310, 80, 30);
        add(btnAdd);

        JButton btnUpdate = new JButton("Update");
        btnUpdate.setBounds(110, 310, 80, 30);
        add(btnUpdate);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(200, 310, 80, 30);
        add(btnDelete);

        String[] columnNames = {"ID", "Name", "Age", "Membership", "Body Weight", "Target Weight", "Joining Date"};
        model = new DefaultTableModel(columnNames, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(350, 20, 370, 400);
        add(scrollPane);

        btnAdd.addActionListener(e -> addMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnDelete.addActionListener(e -> deleteMember());

        loadMembers();

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(model.getValueAt(row, 0).toString());
                    txtName.setText(model.getValueAt(row, 1).toString());
                    txtAge.setText(model.getValueAt(row, 2).toString());
                    cmbMembership.setSelectedItem(model.getValueAt(row, 3).toString());
                    txtBodyWeight.setText(model.getValueAt(row, 4).toString());
                    txtTargetWeight.setText(model.getValueAt(row, 5).toString());
                    txtJoiningDate.setText(model.getValueAt(row, 6).toString());
                    txtId.setEnabled(false);
                }
            }
        });
    }

    private void addMember() {
        try (Connection conn = getConnection()) {
            int id = Integer.parseInt(txtId.getText());
            String name = txtName.getText();
            int age = Integer.parseInt(txtAge.getText());
            String membership = cmbMembership.getSelectedItem().toString();
            double bodyWeight = Double.parseDouble(txtBodyWeight.getText());
            double targetWeight = Double.parseDouble(txtTargetWeight.getText());
            String joiningDate = txtJoiningDate.getText();

            String sql = "INSERT INTO members (id, name, age, membership_type, body_weight, target_weight, joining_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.setString(2, name);
            stmt.setInt(3, age);
            stmt.setString(4, membership);
            stmt.setDouble(5, bodyWeight);
            stmt.setDouble(6, targetWeight);
            stmt.setString(7, joiningDate);
            stmt.executeUpdate();

            model.addRow(new Object[]{id, name, age, membership, bodyWeight, targetWeight, joiningDate});
            clearFields();
            JOptionPane.showMessageDialog(this, "Member added successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateMember() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a member to update.");
            return;
        }
        try (Connection conn = getConnection()) {
            int id = Integer.parseInt(txtId.getText());
            String name = txtName.getText();
            int age = Integer.parseInt(txtAge.getText());
            String membership = cmbMembership.getSelectedItem().toString();
            double bodyWeight = Double.parseDouble(txtBodyWeight.getText());
            double targetWeight = Double.parseDouble(txtTargetWeight.getText());
            String joiningDate = txtJoiningDate.getText();

            String sql = "UPDATE members SET name=?, age=?, membership_type=?, body_weight=?, target_weight=?, joining_date=? WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, membership);
            stmt.setDouble(4, bodyWeight);
            stmt.setDouble(5, targetWeight);
            stmt.setString(6, joiningDate);
            stmt.setInt(7, id);
            stmt.executeUpdate();

            model.setValueAt(name, row, 1);
            model.setValueAt(age, row, 2);
            model.setValueAt(membership, row, 3);
            model.setValueAt(bodyWeight, row, 4);
            model.setValueAt(targetWeight, row, 5);
            model.setValueAt(joiningDate, row, 6);

            JOptionPane.showMessageDialog(this, "Member updated successfully!");
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteMember() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a member to delete.");
            return;
        }
        try (Connection conn = getConnection()) {
            int id = Integer.parseInt(model.getValueAt(row, 0).toString());
            String sql = "DELETE FROM members WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.executeUpdate();

            model.removeRow(row);
            clearFields();
            JOptionPane.showMessageDialog(this, "Member deleted successfully!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void loadMembers() {
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM members";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("membership_type"),
                        rs.getDouble("body_weight"),
                        rs.getDouble("target_weight"),
                        rs.getString("joining_date")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtBodyWeight.setText("");
        txtTargetWeight.setText("");
        txtJoiningDate.setText("");
        cmbMembership.setSelectedIndex(0);
        txtId.setEnabled(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GymManagement().setVisible(true));
    }
}