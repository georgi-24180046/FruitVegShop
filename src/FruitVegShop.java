import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class FruitVegShop {
    JScrollPane scrollPane;
    JTable table;

    // Параметри за връзка с локалния SQL Server в Docker
    String connectionUrl = "jdbc:sqlserver://localhost:1433;"
            + "DatabaseName=FruitVegShop;encrypt=true;"
            + "trustServerCertificate=true;"
            + "integratedSecurity=true;authenticationScheme=NativeAuthentication;";

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu;
        JMenuItem menuItem;

        // Меню File
        menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        // Меню Data
        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        menuItem = new JMenuItem("Create new", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Edit row", KeyEvent.VK_E);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editRow();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        // Меню Help -> About
        menu = new JMenu("Help");
        menu.setMnemonic(KeyEvent.VK_H);

        menuItem = new JMenuItem("About", KeyEvent.VK_A);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAbout();
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        return menuBar;
    }

    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(700, 300));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        scrollPane = new JScrollPane(table);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    /**
     * Извличане на всички продукти от таблицата products.
     */
    private TableModel selectData() {
        Vector<String> columnNames = new Vector<>();
        columnNames.add("ID");
        columnNames.add("Продукт");
        columnNames.add("Категория");
        columnNames.add("Цена (€./кг)");
        columnNames.add("Количество (кг)");
        columnNames.add("Произход");

        Vector<Vector<String>> data = new Vector<>();

        try (Connection conn = DriverManager.getConnection(connectionUrl);
             Statement stmt = conn.createStatement()) {

            String strSelect = "SELECT id, name, category, price, qty, origin FROM products ORDER BY id";
            ResultSet rset = stmt.executeQuery(strSelect);

            while (rset.next()) {
                Vector<String> currentRow = new Vector<>();
                currentRow.add(String.valueOf(rset.getInt("id")));
                currentRow.add(rset.getString("name"));
                currentRow.add(rset.getString("category"));
                currentRow.add(String.format("%.2f", rset.getDouble("price")));
                currentRow.add(String.valueOf(rset.getInt("qty")));
                currentRow.add(rset.getString("origin"));
                data.add(currentRow);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, "Грешка при връзка с базата:\n" + ex.getMessage(),
                    "SQL Грешка", JOptionPane.ERROR_MESSAGE);
        }

        return new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Забранява директно редактиране в клетките
            }
        };
    }

    /**
     * Обновяване на таблицата.
     */
    private void refreshTable() {
        table.setModel(selectData());
    }

    /**
     * Прозорец за добавяне на нов продукт (INSERT).
     */
    private void createNew() {
        JFrame frame = new JFrame("Добавяне на нов продукт");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField tfId = new JTextField(10);
        JTextField tfName = new JTextField(20);
        JComboBox<String> cbCategory = new JComboBox<>(new String[]{"Плод", "Зеленчук"});
        JTextField tfPrice = new JTextField(10);
        JTextField tfQty = new JTextField(10);
        JTextField tfOrigin = new JTextField(15);

        panel.add(new JLabel("ID:"));
        panel.add(tfId);
        panel.add(new JLabel("Име на продукт:"));
        panel.add(tfName);
        panel.add(new JLabel("Категория:"));
        panel.add(cbCategory);
        panel.add(new JLabel("Цена (€./кг):"));
        panel.add(tfPrice);
        panel.add(new JLabel("Количество (кг):"));
        panel.add(tfQty);
        panel.add(new JLabel("Произход:"));
        panel.add(tfOrigin);

        JButton bInsert = new JButton("Вмъкни");
        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int id = Integer.parseInt(tfId.getText().trim());
                    String name = tfName.getText().trim();
                    String category = (String) cbCategory.getSelectedItem();
                    float price = Float.parseFloat(tfPrice.getText().trim().replace(",", "."));
                    int qty = Integer.parseInt(tfQty.getText().trim());
                    String origin = tfOrigin.getText().trim();

                    if (name.isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "Моля, въведете име на продукта.");
                        return;
                    }

                    if (insertData(id, name, category, price, qty, origin)) {
                        refreshTable();
                        frame.dispose();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Моля, въведете валидни числа за ID, Цена и Количество.");
                }
            }
        });

        panel.add(new JLabel(""));
        panel.add(bInsert);

        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(scrollPane);
        frame.setVisible(true);
    }

    /**
     * Вмъкване на запис в базата данни.
     */
    private boolean insertData(int id, String name, String category, float price, int qty, String origin) {
        String sqlInsert = "INSERT INTO products (id, name, category, price, qty, origin) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(connectionUrl);
             PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {

            pstmt.setInt(1, id);
            pstmt.setString(2, name);
            pstmt.setString(3, category);
            pstmt.setFloat(4, price);
            pstmt.setInt(5, qty);
            pstmt.setString(6, origin);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, "Грешка при добавяне:\n" + ex.getMessage(),
                    "SQL Грешка", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Прозорец за редакция на избран продукт (UPDATE).
     */
    private void editRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Моля, изберете ред от таблицата за редакция.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = Integer.parseInt(table.getModel().getValueAt(modelRow, 0).toString());
        String currentName = table.getModel().getValueAt(modelRow, 1).toString();
        String currentCategory = table.getModel().getValueAt(modelRow, 2).toString();
        String currentPrice = table.getModel().getValueAt(modelRow, 3).toString();
        String currentQty = table.getModel().getValueAt(modelRow, 4).toString();
        Object originObj = table.getModel().getValueAt(modelRow, 5);
        String currentOrigin = originObj != null ? originObj.toString() : "";

        JFrame frame = new JFrame("Редакция на продукт (ID: " + id + ")");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField tfName = new JTextField(currentName, 20);
        JComboBox<String> cbCategory = new JComboBox<>(new String[]{"Плод", "Зеленчук"});
        cbCategory.setSelectedItem(currentCategory);
        JTextField tfPrice = new JTextField(currentPrice, 10);
        JTextField tfQty = new JTextField(currentQty, 10);
        JTextField tfOrigin = new JTextField(currentOrigin, 15);

        panel.add(new JLabel("Име на продукт:"));
        panel.add(tfName);
        panel.add(new JLabel("Категория:"));
        panel.add(cbCategory);
        panel.add(new JLabel("Цена (€./кг):"));
        panel.add(tfPrice);
        panel.add(new JLabel("Количество (кг):"));
        panel.add(tfQty);
        panel.add(new JLabel("Произход:"));
        panel.add(tfOrigin);

        JButton bSave = new JButton("Запази");
        bSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = tfName.getText().trim();
                    String category = (String) cbCategory.getSelectedItem();
                    float price = Float.parseFloat(tfPrice.getText().trim().replace(",", "."));
                    int qty = Integer.parseInt(tfQty.getText().trim());
                    String origin = tfOrigin.getText().trim();

                    if (updateData(id, name, category, price, qty, origin)) {
                        refreshTable();
                        frame.dispose();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Моля, въведете валидни числа за Цена и Количество.");
                }
            }
        });

        panel.add(new JLabel(""));
        panel.add(bSave);

        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(scrollPane);
        frame.setVisible(true);
    }

    /**
     * Обновяване на запис в базата данни.
     */
    private boolean updateData(int id, String name, String category, float price, int qty, String origin) {
        String sqlUpdate = "UPDATE products SET name = ?, category = ?, price = ?, qty = ?, origin = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl);
             PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {

            pstmt.setString(1, name);
            pstmt.setString(2, category);
            pstmt.setFloat(3, price);
            pstmt.setInt(4, qty);
            pstmt.setString(5, origin);
            pstmt.setInt(6, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, "Грешка при редакция:\n" + ex.getMessage(),
                    "SQL Грешка", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * Изтриване на избрания ред от таблицата (DELETE).
     */
    private void deleteRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Моля, изберете ред от таблицата за изтриване.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = Integer.parseInt(table.getModel().getValueAt(modelRow, 0).toString());

        String sqlDelete = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(connectionUrl);
             PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, "Грешка при изтриване:\n" + ex.getMessage(),
                    "SQL Грешка", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Информационен прозорец с данните на студента и темата.
     */
    private void showAbout() {
        String message = "Курсов проект по Основи на програмирането\n\n"
                + "Тема: Магазин за плод и зеленчук\n"
                + "Студент: Георги Спасов\n"
                + "Факултетен номер: 24180046";
        JOptionPane.showMessageDialog(scrollPane, message, "За проекта", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Магазин за плод и зеленчук - Георги Спасов (ФН: 24180046)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        FruitVegShop app = new FruitVegShop();
        frame.setJMenuBar(app.createMenuBar());
        frame.setContentPane(app.createContentPane());

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
}