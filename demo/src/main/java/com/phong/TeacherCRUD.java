package com.phong;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TeacherCRUD extends JFrame {
    // 1. Khai báo các biến toàn cục để các hàm khác có thể sử dụng
    private JTextField txtId, txtFirstName, txtLastName, txtAddress, txtEmail;
    private JTable table;
    private DefaultTableModel model;

    String url = "jdbc:sqlserver://localhost:1433;"
               + "databaseName=HAU;"
               + "user=sa;password=123456;" 
               + "encrypt=false;"
               + "trustServerCertificate=true";

    public TeacherCRUD() {
        setTitle("Teacher Management");
        setSize(800, 500); // Tăng kích thước để chứa nhiều cột hơn
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // 2. Panel nhập liệu
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Teacher Info"));

        inputPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        inputPanel.add(txtId);

        inputPanel.add(new JLabel("First Name:"));
        txtFirstName = new JTextField();
        inputPanel.add(txtFirstName);

        inputPanel.add(new JLabel("Last Name:"));
        txtLastName = new JTextField();
        inputPanel.add(txtLastName);

        inputPanel.add(new JLabel("Address:"));
        txtAddress = new JTextField();
        inputPanel.add(txtAddress);

        inputPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        inputPanel.add(txtEmail);

        add(inputPanel, BorderLayout.NORTH);

        // 3. JTable đi kèm model (Đúng các cột trong bảng Teachers)
        model = new DefaultTableModel(new String[]{"ID", "First Name", "Last Name", "Address", "Email"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 4. Panel chứa các button
        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JButton btnLoad = new JButton("Load Data");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnLoad);
        add(buttonPanel, BorderLayout.SOUTH);

        // Xử lý Sự kiện
        btnAdd.addActionListener(e -> addTeacher());
        btnUpdate.addActionListener(e -> updateTeacher());
        btnDelete.addActionListener(e -> deleteTeacher());
        btnClear.addActionListener(e -> clearForm());
        btnLoad.addActionListener(e -> loadData());

        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        loadData(); // Tự động load khi mở
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    // ===== LOAD DỮ LIỆU TỪ BẢNG TEACHERS =====
    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, firstName, lastName, address, email FROM Teachers")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("firstName"),
                    rs.getString("lastName"),
                    rs.getString("address"),
                    rs.getString("email")
                });
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    // ===== THÊM GIÁO VIÊN =====
    private void addTeacher() {
        String sql = "INSERT INTO Teachers (id, firstName, lastName, address, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(txtId.getText()));
            ps.setString(2, txtFirstName.getText());
            ps.setString(3, txtLastName.getText());
            ps.setString(4, txtAddress.getText());
            ps.setString(5, txtEmail.getText());
            ps.executeUpdate();
            loadData();
            clearForm();
            JOptionPane.showMessageDialog(this, "Added successfully!");
        } catch (Exception e) {
            showError(e);
        }
    }

    // ===== CẬP NHẬT GIÁO VIÊN =====
    private void updateTeacher() {
        String sql = "UPDATE Teachers SET firstName=?, lastName=?, address=?, email=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtFirstName.getText());
            ps.setString(2, txtLastName.getText());
            ps.setString(3, txtAddress.getText());
            ps.setString(4, txtEmail.getText());
            ps.setInt(5, Integer.parseInt(txtId.getText()));
            int result = ps.executeUpdate();
            if (result > 0) {
                loadData();
                JOptionPane.showMessageDialog(this, "Updated successfully!");
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    // ===== XÓA GIÁO VIÊN =====
    private void deleteTeacher() {
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this teacher?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM Teachers WHERE id=?";
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, Integer.parseInt(txtId.getText()));
                ps.executeUpdate();
                loadData();
                clearForm();
            } catch (Exception e) {
                showError(e);
            }
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtId.setText(model.getValueAt(row, 0).toString());
            txtFirstName.setText(model.getValueAt(row, 1).toString());
            txtLastName.setText(model.getValueAt(row, 2).toString());
            txtAddress.setText(model.getValueAt(row, 3).toString());
            txtEmail.setText(model.getValueAt(row, 4).toString());
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtAddress.setText("");
        txtEmail.setText("");
        table.clearSelection();
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TeacherCRUD().setVisible(true));
    }
}