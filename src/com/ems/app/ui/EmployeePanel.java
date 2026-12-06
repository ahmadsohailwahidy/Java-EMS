package com.ems.app.ui;

import com.ems.app.config.DbConnection;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.ems.app.dao.DepartmentDAO;
import com.ems.app.dao.EmployeeDAO;
import com.ems.app.model.Department;
import com.ems.app.model.Employee;

import java.awt.Insets;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.*;
import java.awt.*;

public class EmployeePanel extends JPanel {

    private EmployeeDAO employeeDAO;
    private DepartmentDAO departmentDAO;

    private JTable table;
    private DefaultTableModel tableModel;
    
    private JTextField txtId;
    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JTextField txtEmail;
    private JTextField txtPhone;
    private JTextField txtHireDate;
    private JTextField txtBirthDate;
    private JComboBox<String> cbGender;
    private JComboBox<Employee.Status> cbStatus;
    private JComboBox<Department> cbDepartment;

    private JButton btnNew;
    private JButton btnSave;
    private JButton btnDelete;
    private JButton btnRefresh;

    public EmployeePanel() {
        this.employeeDAO = new EmployeeDAO();
        this.departmentDAO = new DepartmentDAO();
        initComponents();
        loadDepartmentsToCombo();
        loadEmployees();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        //Header with refresh button
        JLabel titleLabel = new JLabel("Manage Employees");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadEmployees());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel headerButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerButtonPanel.add(btnRefresh);

        headerPanel.add(headerButtonPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        //TABLE
        tableModel = new DefaultTableModel(
                new Object[]{
                    "ID", "First Name", "Last Name", "Email", "Phone", 
                    "Hire Date", "Birth Date", "Gender", "Status", "Department"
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

        //Down Form (Form for insert and update)
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        int row = 0;

        txtId = new JTextField(5);
        txtId.setEditable(false);

        txtFirstName = new JTextField(12);
        txtLastName = new JTextField(12);
        txtEmail = new JTextField(20);
        txtPhone = new JTextField(15);
        txtHireDate = new JTextField(10);
        txtBirthDate = new JTextField(10);

        cbGender = new JComboBox<>(new String[]{"M", "F", "O"});
        cbStatus = new JComboBox<>(Employee.Status.values());
        cbDepartment = new JComboBox<>();

        //Row for ID
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("ID: "), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        //Row for First Name
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("First Name: "), gbc);
        gbc.gridx = 1;
        formPanel.add(txtFirstName, gbc);

        //Row for Last Name
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Last Name"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtLastName, gbc);

        //Row for Email
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Email"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

        //Row for Phone
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Phone: "), gbc);
        gbc.gridx = 1;
        formPanel.add(txtPhone, gbc);

        //Rpw for Hire Date
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Hire Date (YYYY-MM-DD): "), gbc);
        gbc.gridx = 1;
        formPanel.add(txtHireDate, gbc);


        //Row for birth date
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Birth Date (YYYY-MM-DD): "), gbc);
        gbc.gridx = 1;
        formPanel.add(txtBirthDate, gbc);

        //Row for Gender
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Gender: "), gbc);
        gbc.gridx = 1;
        formPanel.add(cbGender, gbc);

        //Row for Status
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Status: "), gbc);
        gbc.gridx = 1; 
        formPanel.add(cbStatus, gbc);

        //Row for Department
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Department: "), gbc);
        gbc.gridx = 1;
        formPanel.add(cbDepartment, gbc);

        //Buttons
        btnNew = new JButton("New");
        btnSave = new JButton("Save");
        btnDelete = new JButton("Delete");

        btnNew.addActionListener(e -> clearForm());
        btnSave.addActionListener(e -> saveEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnNew);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnDelete);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);
    }

    private void loadDepartmentsToCombo() {
        cbDepartment.removeAllItems();
        try {
            List<Department> departments = departmentDAO.findAll();
            for (Department d : departments) {
                cbDepartment.addItem(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Error while loading departments for combo box:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadEmployees() {
        tableModel.setRowCount(0);

        String sql = "SELECT e.employee_id, e.first_name, e.last_name, e.email, e.phone, e.hire_date, e.date_of_birth, " +
                     "e.gender, e.status, d.name AS department_name " +
                     "FROM employee e " +
                     "LEFT JOIN department d ON e.department_id = d.department_id " +
                     "ORDER BY e.employee_id";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    Object[] rowData = new Object[]{
                            rs.getInt("employee_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getDate("hire_date"),
                            rs.getDate("date_of_birth"),
                            rs.getString("gender"),
                            rs.getString("status"),
                            rs.getString("department_name")
                    };
                    tableModel.addRow(rowData);
                }
             } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                    this,
                    "Error while loading employees:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );
             }
    }

    private void fillFormFromSelectedRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        txtId.setText(String.valueOf(tableModel.getValueAt(selectedRow, 0)));
        txtFirstName.setText(valueOrEmpty(tableModel.getValueAt(selectedRow, 1)));
        txtLastName.setText(valueOrEmpty(tableModel.getValueAt(selectedRow, 2)));
        txtEmail.setText(valueOrEmpty(tableModel.getValueAt(selectedRow, 3)));
        txtPhone.setText(valueOrEmpty(tableModel.getValueAt(selectedRow, 4)));
        txtHireDate.setText(valueOrEmpty(tableModel.getValueAt(selectedRow, 5)));
        txtBirthDate.setText(valueOrEmpty(tableModel.getValueAt(selectedRow, 6)));
        
        Object genderObj = tableModel.getValueAt(selectedRow, 7);
        if(genderObj != null) {
            cbGender.setSelectedItem(genderObj.toString());
        }

        Object statusObj = tableModel.getValueAt(selectedRow, 8);
        if (statusObj != null) {
            try {
            Employee.Status st = Employee.Status.valueOf(statusObj.toString());
            cbStatus.setSelectedItem(st);
            } catch (IllegalArgumentException ex) {

            }
        }

        //this area is for Departmnet Name

    }

    private String valueOrEmpty(Object obj) {
        return (obj != null) ? obj.toString() : "";
    }

    private void clearForm() {
        txtId.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtHireDate.setText("");
        txtBirthDate.setText("");
        cbGender.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        if (cbDepartment.getItemCount() > 0) {
            cbDepartment.setSelectedIndex(0);

        }
        table.clearSelection();
    }

    private void saveEmployee() {
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String hireDateStr = txtHireDate.getText().trim();
        String birthDateStr = txtBirthDate.getText().trim();
        String genderStr = (String) cbGender.getSelectedItem();
        Employee.Status status = (Employee.Status) cbStatus.getSelectedItem();
        Department selectedDept = (Department) cbDepartment.getSelectedItem();

        if (firstName.isEmpty() || lastName.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "First Name and Last Name shouldn't empty!",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        java.sql.Date hireDate = null;
        java.sql.Date birthDate = null;

        try {
            if (!hireDateStr.isEmpty()) {
                hireDate = java.sql.Date.valueOf(hireDateStr);
            }

            if (!birthDateStr.isEmpty()) {
                birthDate = java.sql.Date.valueOf(birthDateStr);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Date format should be like this: (YYYY-MM-DD).",
                "Invalid Date",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (genderStr == null || genderStr.length() != 1) {
            JOptionPane.showMessageDialog(
                this,
                "Gender is not Valid.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        char gender = genderStr.charAt(0);

        int departmentId = 0;
        if (selectedDept != null) {
            departmentId = selectedDept.getDepartmentId();
        }

        try {
            String idText = txtId.getText().trim();

            if (idText.isEmpty()) {
                //INSERT
                Employee emp = new Employee(
                    firstName,
                    lastName,
                    email,
                    phone,
                    hireDate,
                    birthDate,
                    gender,
                    status,
                    departmentId
                );
                employeeDAO.insert(emp);
                JOptionPane.showMessageDialog(this,"New employee with ID: (" + emp.getEmployeeId() + ") has been created.");
            } else {
                //UPDATE
                int id = Integer.parseInt(idText);

                Employee emp = new Employee(
                    id,
                    firstName,
                    lastName,
                    email,
                    phone,
                    hireDate,
                    birthDate,
                    gender,
                    status,
                    departmentId
                );
                employeeDAO.update(emp);
                JOptionPane.showMessageDialog(this, "Employee updated successfully.");
            }

            loadEmployees();
            clearForm();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error while saving employee:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteEmployee() {
        String idText = txtId.getText().trim();

        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an employee, first!",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
                
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure to delete this employee?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = Integer.parseInt(idText);
            employeeDAO.delete(id);
            JOptionPane.showMessageDialog(this, "Employee deleted successfully!");

            loadEmployees();
            clearForm();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Error while deleting employee:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}