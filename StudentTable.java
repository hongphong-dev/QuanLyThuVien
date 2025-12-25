import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
public class StudentTable extends JFrame {
private JTable table;
private DefaultTableModel model;
// Thông tin kết nối SQL Server
// Sửa lại dòng này trong code của bạn
String url = "jdbc:sqlserver://DESKTOP-16RTLLC:1433;" + 
             "databaseName=HAU;" + 
             "user=sa;password=123456;" +   
             "encrypt=false;" + 
             "trustServerCertificate=true;";
// Hàm khởi tạo
public StudentTable() {
setTitle("Students List");
setSize(500, 300);
setLocationRelativeTo(null);
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
// Tạo model cho JTable
model = new DefaultTableModel();
model.addColumn("ID");
model.addColumn("Name");
model.addColumn("Address");
table = new JTable(model); //tạo JTable, đi kèm model để chứa dữ liệu
// dùng scrollpane để chứa JTable, cho phép scroll khi hiển thị nhiều dữ liệu
JScrollPane scrollPane = new JScrollPane(table);
add(scrollPane, BorderLayout.CENTER);
// load data from database HAU
loadData();
}
// Load dữ liệu từ SQL Server
private void loadData() {
try {
Connection conn = DriverManager.getConnection(url);
String sql = "SELECT * FROM Students";
Statement stmt = conn.createStatement();
ResultSet rs = stmt.executeQuery(sql);
model.setRowCount(0); // xóa dữ liệu cũ
while (rs.next()) {
Object[] row = {
rs.getInt("id"),
rs.getString("name"),
rs.getString("address")
};
model.addRow(row);
}
conn.close();
} catch (Exception e) {
JOptionPane.showMessageDialog(this,
"Lỗi kết nối CSDL!\n" + e.getMessage(),
"Error",
JOptionPane.ERROR_MESSAGE);
}
}
public static void main(String[] args) {
SwingUtilities.invokeLater(() -> {
new StudentTable().setVisible(true);
});
}
}