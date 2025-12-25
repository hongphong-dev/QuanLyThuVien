package com.phong;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

// Class giao diện nút bo tròn
class RoundedButton extends JButton {
    public RoundedButton(String label) {
        super(label);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
    }
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
        super.paintComponent(g);
        g2.dispose();
    }
}

public class LibraryGUI extends JFrame {
    private JTextField txtMaSach, txtTenSach, txtSoLuong, txtTheLoai, txtTacGia, txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;
    // Chuỗi kết nối SQL Server của bạn
    private String url = "jdbc:sqlserver://localhost:1433;databaseName=ThuVien;user=sa;password=123456;encrypt=false;trustServerCertificate=true";

    public LibraryGUI() {
        setTitle("KIỂM TRA TRUY VẤN - QUẢN LÍ SÁCH");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- SIDEBAR (Giữ nguyên giao diện nhóm) ---
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(102, 224, 224));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 20));
        sidebar.add(new JLabel("THỦ THƯ")).setFont(new Font("Arial", Font.BOLD, 18));
        String[] menus = {"QUẢN LÍ SÁCH", "ĐỘC GIẢ", "PHIẾU MƯỢN", "HƯỚNG DẪN SD"};
        for (String m : menus) {
            RoundedButton btn = new RoundedButton(m);
            btn.setPreferredSize(new Dimension(190, 45));
            btn.setBackground(new Color(255, 87, 51));
            btn.setForeground(Color.WHITE);
            sidebar.add(btn);
        }
        add(sidebar, BorderLayout.WEST);

        // --- MAIN PANEL ---
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(204, 255, 255));

        JLabel title = new JLabel("QUẢN LÍ SÁCH");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(300, 20, 400, 40);
        mainPanel.add(title);

        setupInputs(mainPanel);

        // --- Ô TÌM KIẾM & XỬ LÝ TRUY VẤN TÌM KIẾM ---
        JLabel lblSearch = new JLabel("Tìm kiếm:");
        lblSearch.setBounds(50, 280, 80, 30);
        mainPanel.add(lblSearch);
        txtSearch = new JTextField();
        txtSearch.setBounds(150, 280, 420, 35);
        mainPanel.add(txtSearch);
        
        // Sự kiện tìm kiếm ngay khi gõ phím (LIKE query)
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                searchData(txtSearch.getText().trim());
            }
        });

        // --- BẢNG DỮ LIỆU & SỰ KIỆN CLICK ---
        String[] columns = {"Mã sách", "Tên sách", "Số lượng", "Thể loại", "Tác giả"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(50, 330, 880, 300);
        mainPanel.add(scrollPane);

        // Click vào bảng để chuẩn bị Sửa/Xóa
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                txtMaSach.setText(table.getValueAt(row, 0).toString());
                txtTenSach.setText(table.getValueAt(row, 1).toString());
                txtSoLuong.setText(table.getValueAt(row, 2).toString());
                txtTheLoai.setText(table.getValueAt(row, 3).toString());
                txtTacGia.setText(table.getValueAt(row, 4).toString());
                txtMaSach.setEditable(false); // Không cho sửa ID khi đang sửa dữ liệu khác
            }
        });

        // --- CÁC NÚT TRUY VẤN (Thêm, Sửa, Xóa) ---
        String[] actions = {"Thêm", "Sửa", "Xóa", "Làm mới"};
        int y = 80;
        for (String act : actions) {
            RoundedButton b = new RoundedButton(act);
            b.setBounds(650, y, 110, 40);
            b.setBackground(act.equals("Xóa") ? new Color(200, 0, 0) : new Color(70, 70, 70));
            b.setForeground(Color.WHITE);
            b.addActionListener(e -> handleQueries(act));
            mainPanel.add(b);
            y += 55;
        }

        add(mainPanel, BorderLayout.CENTER);
        loadData(); // Tải dữ liệu ban đầu
    }

    private void setupInputs(JPanel p) {
        p.add(new JLabel("Mã sách")).setBounds(50, 80, 80, 30);
        txtMaSach = new JTextField(); txtMaSach.setBounds(150, 80, 180, 30); p.add(txtMaSach);
        p.add(new JLabel("Tên sách")).setBounds(50, 130, 80, 30);
        txtTenSach = new JTextField(); txtTenSach.setBounds(150, 130, 180, 30); p.add(txtTenSach);
        p.add(new JLabel("Số lượng")).setBounds(50, 180, 80, 30);
        txtSoLuong = new JTextField(); txtSoLuong.setBounds(150, 180, 180, 30); p.add(txtSoLuong);
        p.add(new JLabel("Thể loại")).setBounds(380, 80, 80, 30);
        txtTheLoai = new JTextField(); txtTheLoai.setBounds(460, 80, 180, 30); p.add(txtTheLoai);
        p.add(new JLabel("Tác giả")).setBounds(380, 130, 80, 30);
        txtTacGia = new JTextField(); txtTacGia.setBounds(460, 130, 180, 30); p.add(txtTacGia);
    }

    // --- TRUY VẤN: LẤY TẤT CẢ DỮ LIỆU ---
    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Book")) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getString(5)});
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- TRUY VẤN: TÌM KIẾM (LIKE) ---
    private void searchData(String keyword) {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM Book WHERE tenSach LIKE ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getString(5)});
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- CÁC TRUY VẤN CHÍNH: THÊM, SỬA, XÓA ---
    private void handleQueries(String type) {
        if (type.equals("Làm mới")) { clearForm(); return; }
        
        try {
            int id = Integer.parseInt(txtMaSach.getText().trim());
            try (Connection conn = DriverManager.getConnection(url)) {
                if (type.equals("Thêm")) {
                    String sql = "INSERT INTO Book VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setInt(1, id); ps.setString(2, txtTenSach.getText());
                    ps.setInt(3, Integer.parseInt(txtSoLuong.getText()));
                    ps.setString(4, txtTheLoai.getText()); ps.setString(5, txtTacGia.getText());
                    ps.executeUpdate();
                } else if (type.equals("Sửa")) {
                    String sql = "UPDATE Book SET tenSach=?, soLuong=?, theLoai=?, tenTg=? WHERE bookID=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, txtTenSach.getText()); ps.setInt(2, Integer.parseInt(txtSoLuong.getText()));
                    ps.setString(3, txtTheLoai.getText()); ps.setString(4, txtTacGia.getText()); ps.setInt(5, id);
                    ps.executeUpdate();
                } else if (type.equals("Xóa")) {
                    int check = JOptionPane.showConfirmDialog(this, "Xóa sách này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
                    if (check == JOptionPane.YES_OPTION) {
                        PreparedStatement ps = conn.prepareStatement("DELETE FROM Book WHERE bookID=?");
                        ps.setInt(1, id); ps.executeUpdate();
                    }
                }
                JOptionPane.showMessageDialog(this, type + " thành công!");
                loadData();
                clearForm();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi dữ liệu: " + ex.getMessage());
        }
    }

    private void clearForm() {
        txtMaSach.setText(""); txtTenSach.setText(""); txtSoLuong.setText("");
        txtTheLoai.setText(""); txtTacGia.setText(""); txtSearch.setText("");
        txtMaSach.setEditable(true);
        loadData();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryGUI().setVisible(true));
    }
}