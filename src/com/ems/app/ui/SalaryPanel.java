package com.ems.app.ui;

import com.ems.app.dao.EmployeeDAO;
import com.ems.app.dao.SalaryDAO;
import com.ems.app.model.Employee;
import com.ems.app.model.Salary;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class SalaryPanel extends JPanel {

    private final SalaryDAO salaryDAO;
    private final EmployeeDAO employeeDAO;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtId;
    private JComboBox<Employee> cbEmployee;
    private JTextField txtBasic;
    private JTextField txtBonus;
    private JTextField txtDeductions;
    private JTextField txtNet;
    private JTextField txtEffectiveFrom;
    private JTextField txtEffectiveTo;

    private JButton btnNew;
    private JButton btnSave;
    private JButton btnDelete;
    private JButton btnRefresh;

    public SalaryPanel() {
        this.salaryDAO = new SalaryDAO();
        this.employeeDAO = new EmployeeDAO();
        initComponents();
        loadEmployeesToCombo();
        loadSalaries();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // ===== Header =====
        JLabel titleLabel = new JLabel("Manage Salaries");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadSalaries());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel headerButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerButtonPanel.add(btnRefresh);
        headerPanel.add(headerButtonPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // ===== Table =====
        tableModel = new DefaultTableModel(
                new Object[]{
                        "ID", "Employee ID", "Employee Name",
                        "Basic", "Bonus", "Deductions", "Net",
                        "Effective From", "Effective To"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ===== South (Form + Buttons) =====
        JPanel southPanel = new JPanel(new BorderLayout());

        // ----- Form panel -----
        JPanel formPanel = new JPanel(new GridLayout(8, 2, 8, 4));
        formPanel.setBorder(BorderFactory.createTitledBorder("Salary Form"));

        txtId = new JTextField();
        txtId.setEditable(false);

        cbEmployee = new JComboBox<>();

        txtBasic = new JTextField();
        txtBonus = new JTextField();
        txtDeductions = new JTextField();
        txtNet = new JTextField();
        txtNet.setEditable(false); // فقط نمایش نت محاسبه شده

        txtEffectiveFrom = new JTextField(); // YYYY-MM-DD
        txtEffectiveTo = new JTextField();   // YYYY-MM-DD یا خالی

        formPanel.add(new JLabel("ID:"));
        formPanel.add(txtId);

        formPanel.add(new JLabel("Employee:"));
        formPanel.add(cbEmployee);

        formPanel.add(new JLabel("Basic Salary:"));
        formPanel.add(txtBasic);

        formPanel.add(new JLabel("Bonus:"));
        formPanel.add(txtBonus);

        formPanel.add(new JLabel("Deductions:"));
        formPanel.add(txtDeductions);

        formPanel.add(new JLabel("Net Salary:"));
        formPanel.add(txtNet);

        formPanel.add(new JLabel("Effective From (YYYY-MM-DD):"));
        formPanel.add(txtEffectiveFrom);

        formPanel.add(new JLabel("Effective To (YYYY-MM-DD, optional):"));
        formPanel.add(txtEffectiveTo);

        southPanel.add(formPanel, BorderLayout.CENTER);

        // ----- Buttons panel -----
        btnNew = new JButton("New");
        btnSave = new JButton("Save");
        btnDelete = new JButton("Delete");

        btnNew.addActionListener(e -> clearForm());
        btnSave.addActionListener(e -> saveSalary());
        btnDelete.addActionListener(e -> deleteSalary());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnNew);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnDelete);

        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);
    }

    // ===== Load data =====

    private void loadEmployeesToCombo() {
        cbEmployee.removeAllItems();
        try {
            List<Employee> employees = employeeDAO.findAll();
            for (Employee e : employees) {
                cbEmployee.addItem(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error while loading employees for combo box:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadSalaries() {
        tableModel.setRowCount(0);

        try {
            List<Salary> list = salaryDAO.findAll();
            for (Salary s : list) {
                Employee emp = null;
                try {
                    emp = employeeDAO.findById(s.getEmployeeId());
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                String empName = (emp != null)
                        ? emp.getFirstName() + " " + emp.getLastName()
                        : "Unknown";

                Object[] rowData = new Object[]{
                        s.getSalaryId(),
                        s.getEmployeeId(),
                        empName,
                        s.getBasicSalary(),
                        s.getBonus(),
                        s.getDeductions(),
                        s.getNetSalary(),
                        s.getEffectiveFrom(),
                        s.getEffectiveTo()
                };
                tableModel.addRow(rowData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error while loading salaries:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ===== Form helpers =====

    private void fillFormFromSelectedRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        Object idObj = tableModel.getValueAt(selectedRow, 0);
        Object empIdObj = tableModel.getValueAt(selectedRow, 1);
        Object basicObj = tableModel.getValueAt(selectedRow, 3);
        Object bonusObj = tableModel.getValueAt(selectedRow, 4);
        Object dedObj = tableModel.getValueAt(selectedRow, 5);
        Object netObj = tableModel.getValueAt(selectedRow, 6);
        Object effFromObj = tableModel.getValueAt(selectedRow, 7);
        Object effToObj = tableModel.getValueAt(selectedRow, 8);

        txtId.setText(idObj != null ? idObj.toString() : "");
        txtBasic.setText(basicObj != null ? basicObj.toString() : "");
        txtBonus.setText(bonusObj != null ? bonusObj.toString() : "");
        txtDeductions.setText(dedObj != null ? dedObj.toString() : "");
        txtNet.setText(netObj != null ? netObj.toString() : "");
        txtEffectiveFrom.setText(effFromObj != null ? effFromObj.toString() : "");
        txtEffectiveTo.setText(effToObj != null ? effToObj.toString() : "");

        if (empIdObj != null) {
            int empId = Integer.parseInt(empIdObj.toString());
            selectEmployeeInCombo(empId);
        }
    }

    private void selectEmployeeInCombo(int employeeId) {
        for (int i = 0; i < cbEmployee.getItemCount(); i++) {
            Employee e = cbEmployee.getItemAt(i);
            if (e.getEmployeeId() == employeeId) {
                cbEmployee.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtBasic.setText("");
        txtBonus.setText("");
        txtDeductions.setText("");
        txtNet.setText("");
        txtEffectiveFrom.setText("");
        txtEffectiveTo.setText("");
        if (cbEmployee.getItemCount() > 0) cbEmployee.setSelectedIndex(0);
        table.clearSelection();
    }

    // ===== Save / Delete =====

    private void saveSalary() {
        Employee selectedEmp = (Employee) cbEmployee.getSelectedItem();
        String basicStr = txtBasic.getText().trim();
        String bonusStr = txtBonus.getText().trim();
        String dedStr = txtDeductions.getText().trim();
        String effFromStr = txtEffectiveFrom.getText().trim();
        String effToStr = txtEffectiveTo.getText().trim();

        if (selectedEmp == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an employee.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (effFromStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Effective From cannot be empty.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        BigDecimal basic, bonus, deductions;
        try {
            basic = parseBigDecimal(basicStr, "Basic Salary");
            bonus = parseBigDecimal(bonusStr, "Bonus");
            deductions = parseBigDecimal(dedStr, "Deductions");
        } catch (IllegalArgumentException ex) {
            // پیام خطا درون parseBigDecimal نمایش داده شده
            return;
        }

        BigDecimal net = basic.add(bonus).subtract(deductions);
        txtNet.setText(net.toPlainString());

        Date effFrom;
        Date effTo = null;

        try {
            effFrom = Date.valueOf(effFromStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Effective From date format must be YYYY-MM-DD.",
                    "Invalid Date",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!effToStr.isEmpty()) {
            try {
                effTo = Date.valueOf(effToStr);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Effective To date format must be YYYY-MM-DD.",
                        "Invalid Date",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        int employeeId = selectedEmp.getEmployeeId();

        try {
            String idText = txtId.getText().trim();
            if (idText.isEmpty()) {
                // INSERT
                Salary s = new Salary(
                        employeeId,
                        basic,
                        bonus,
                        deductions,
                        net,
                        effFrom,
                        effTo
                );
                salaryDAO.insert(s);
                JOptionPane.showMessageDialog(
                        this,
                        "New salary created (ID = " + s.getSalaryId() + ")."
                );
            } else {
                // UPDATE
                int id = Integer.parseInt(idText);
                Salary s = new Salary(
                        id,
                        employeeId,
                        basic,
                        bonus,
                        deductions,
                        net,
                        effFrom,
                        effTo
                );
                salaryDAO.update(s);
                JOptionPane.showMessageDialog(
                        this,
                        "Salary updated successfully."
                );
            }

            loadSalaries();
            clearForm();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error while saving salary:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private BigDecimal parseBigDecimal(String value, String fieldName) {
        if (value.isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    fieldName + " must be a valid number.",
                    "Invalid Number",
                    JOptionPane.WARNING_MESSAGE
            );
            throw new IllegalArgumentException("Invalid number");
        }
    }

    private void deleteSalary() {
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a salary record first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this salary record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            int id = Integer.parseInt(idText);
            salaryDAO.delete(id);
            JOptionPane.showMessageDialog(this, "Salary record deleted.");

            loadSalaries();
            clearForm();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error while deleting salary:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
