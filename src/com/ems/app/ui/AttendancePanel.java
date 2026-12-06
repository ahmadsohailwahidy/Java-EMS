package com.ems.app.ui;

import com.ems.app.dao.AttendanceDAO;
import com.ems.app.dao.EmployeeDAO;
import com.ems.app.model.Attendance;
import com.ems.app.model.Employee;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;

import javax.swing.BorderFactory;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;

public class AttendancePanel extends JPanel {
    private final AttendanceDAO attendanceDAO;
    private final EmployeeDAO employeeDAO;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtId;
    private JComboBox<Employee> cbEmployee;
    private JTextField txtDate;
    private JTextField txtCheckIn;
    private JTextField txtCheckOut;
    private JComboBox<String> cbStatus;

    private JButton btnRefresh;
    private JButton btnNew;
    private JButton btnSave;
    private JButton btnDelete;

    public AttendancePanel() {
        this.attendanceDAO = new AttendanceDAO();
        this.employeeDAO = new EmployeeDAO();
        initComponents();
        loadEmployeesToCombo();
        loadAttendance();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        //Header Panel
        JLabel titleLabel = new JLabel("Manage Attendance");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadAttendance());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel headerButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerButtonPanel.add(btnRefresh);
        headerPanel.add(headerButtonPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        //TABLE
        tableModel = new DefaultTableModel(
            new Object[]{
                "ID", "Employee ID", "Employee Name", "Date", "Check In",
                "Check Out", "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    fillFormFromSelectedRow();
                }
            }
        });
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        //Down Form
        JPanel southPanel = new JPanel(new BorderLayout());
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Attendance Form"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtId = new JTextField(5);
        txtId.setEditable(false);

        cbEmployee = new JComboBox<>();
        txtDate = new JTextField(10);
        txtCheckIn = new JTextField(8);
        txtCheckOut = new JTextField(8);
        cbStatus = new JComboBox<>(new String[]{"PRESENT", "ABSENT", "LEAVE", "HOLIDAY"});

        int row = 0;

        //ID
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        //Employee
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Employee:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cbEmployee, gbc);

        //DAte
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtDate, gbc);

        //Check In
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Check-In (HH:MM or HH:MM:SS):"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtCheckIn, gbc);

        //Check Out
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Check-Out (HH:MM or HH:MM:SS):"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtCheckOut, gbc);

        //Status
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cbStatus, gbc);

        southPanel.add(formPanel, BorderLayout.CENTER);

        btnNew = new JButton("New");
        btnNew.setBackground(Color.red);
        btnSave = new JButton("Save");
        btnDelete = new JButton("Delete");

        btnNew.addActionListener(e -> clearForm());
        btnSave.addActionListener(e -> saveAttendance());
        btnDelete.addActionListener(e -> deleteAttendance());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnNew);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnDelete);

        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);
    }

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

    private void loadAttendance() {
        tableModel.setRowCount(0);
        try {
            List<Attendance> list = attendanceDAO.findAll();

            for (Attendance a : list) {
                Employee emp = null;
            
            
            try {
                emp = employeeDAO.findById(a.getEmployeeId());
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            String empName = (emp != null)
                        ? emp.getFirstName() + " " + emp.getLastName()
                        : "Unknown";
            
            Object[] rowData = new Object[]{
                a.getAttendanceId(),
                a.getEmployeeId(),
                empName,
                a.getAttendanceDate(),
                a.getCheckInTime(),
                a.getCheckOutTime(),
                a.getStatus()
            };
            tableModel.addRow(rowData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Error while loading attendance record:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void fillFormFromSelectedRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;
        
        Object idObj = tableModel.getValueAt(selectedRow, 0);
        Object empIdObj = tableModel.getValueAt(selectedRow, 1);
        Object dateObj = tableModel.getValueAt(selectedRow, 3);
        Object inObj = tableModel.getValueAt(selectedRow, 4);
        Object outObj = tableModel.getValueAt(selectedRow, 5);
        Object statusObj = tableModel.getValueAt(selectedRow, 6);

        txtId.setText(idObj != null ? idObj.toString() : "");
        txtDate.setText(dateObj != null ? dateObj.toString() : "");
        txtCheckIn.setText(inObj != null ? inObj.toString() : "");
        txtCheckOut.setText(outObj != null ? outObj.toString() : "");

        if (statusObj != null) {
            cbStatus.setSelectedItem(statusObj.toString());
        }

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
        txtDate.setText("");
        txtCheckIn.setText("");
        txtCheckOut.setText("");
        if (cbEmployee.getItemCount() > 0) cbEmployee.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private void saveAttendance() {
        Employee selectedEmp = (Employee) cbEmployee.getSelectedItem();
        String dateStr = txtDate.getText().trim();
        String checkInStr = txtCheckIn.getText().trim();
        String checkOutStr = txtCheckOut.getText().trim();
        String status = (String) cbStatus.getSelectedItem();

        if(selectedEmp == null) {
             JOptionPane.showMessageDialog(
                    this,
                    "Please select an employee.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Date cannot be Empty.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date attDate;
        try {
            attDate = Date.valueOf(dateStr);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Date format must be YYYY-MM-DD.",
                "Invalid Date",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Time checkInTime = null;
        Time checkOutTime = null;

        try {
            if(!checkInStr.isEmpty()) {
                checkInTime = parseTime(checkInStr);
            }

            if (!checkOutStr.isEmpty()) {
                checkOutTime = parseTime(checkOutStr);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Time format must be: HH:MM or HH:MM:SS.",
                "Invalid Time",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int employeeId = selectedEmp.getEmployeeId();

        try {
            String idText = txtId.getText().trim();

            if(idText.isEmpty()) {
                //INSERT
                Attendance a = new Attendance(
                    employeeId,
                    attDate,
                    checkInTime,
                    checkOutTime,
                    status
                );

                attendanceDAO.insert(a);
                JOptionPane.showMessageDialog(this, "New attendance created (ID = " + a.getAttendanceId() + ").");
            } else {
                //UPDATE
                int id = Integer.parseInt(idText);
                Attendance a = new Attendance(
                    id,
                    employeeId,
                    attDate,
                    checkInTime,
                    checkOutTime,
                    status
                );
                attendanceDAO.update(a);
                JOptionPane.showMessageDialog(
                    this,
                    "Attendance updated successfully."
                );
            }

            loadAttendance();
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Error while saving attendance:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private Time parseTime(String timeStr) {
        if (timeStr.matches("^\\d{2}:\\d{2}$")) {
            timeStr = timeStr + ":00";
        }
        return Time.valueOf(timeStr);
    }

    private void deleteAttendance() {
        String idText = txtId.getText().trim();
        if(idText.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an attendance record first.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this attendance record?",
            "Confrim Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            int id = Integer.parseInt(idText);
            attendanceDAO.delete(id);
            JOptionPane.showMessageDialog(this, "Attendance record deleted.");

            loadAttendance();
            clearForm();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Error while deleting attendance:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}