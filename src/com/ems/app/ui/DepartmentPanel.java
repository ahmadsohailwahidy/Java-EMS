package com.ems.app.ui;

import com.ems.app.dao.DepartmentDAO;
import com.ems.app.model.Department;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;
import java.awt.*;

public class DepartmentPanel extends JPanel {

    private DepartmentDAO departmentDAO;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtLocation;

    private JButton btnNew;
    private JButton btnSave;
    private JButton btnDelete;
    private JButton btnRefresh;

    public DepartmentPanel() {
        this.departmentDAO = new DepartmentDAO();
        initComponents();
        loadDepartments();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        //Header with Refresh button
        JLabel titleLabel = new JLabel("Manage Departments");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadDepartments());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel headerButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerButtonPanel.add(btnRefresh);

        headerPanel.add(headerButtonPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        //TABLE
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Name", "Location", "Created At"}, 0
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

        //Below Form is for adding and editing
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        
        txtId = new JTextField(5);
        txtId.setEditable(false);

        txtName = new JTextField(20);
        txtLocation = new JTextField(20);

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("ID: "), gbc);

        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Name: "), gbc);

        gbc.gridx = 1;
        formPanel.add(txtName, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Location: "), gbc);

        gbc.gridx = 1;
        formPanel.add(txtLocation, gbc);

        //‌Buttons
        btnNew = new JButton("New");
        btnSave = new JButton("Save");
        btnDelete = new JButton("Delete");

        btnNew.addActionListener(e -> clearForm());
        btnSave.addActionListener(e -> saveDepartment());
        btnDelete.addActionListener(e -> deleteDepartment());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnNew);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnDelete);

        //FORM + BUTTON
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);
    }

    //Load database in table
    private void loadDepartments() {
        tableModel.setRowCount(0);

        try {
            List<Department> departments = departmentDAO.findAll();
            for (Department d : departments) {
                Object[] rowData = new Object[]{
                    d.getDepartmentId(),
                    d.getName(),
                    d.getLocation(),
                    d.getCreatedAt()
                };
                tableModel.addRow(rowData);
            } 
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Error while loading departments: \n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void fillFormFromSelectedRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }

        Object idObj = tableModel.getValueAt(selectedRow, 0);
        Object nameObj = tableModel.getValueAt(selectedRow, 1);
        Object locObj = tableModel.getValueAt(selectedRow, 2);

        txtId.setText(String.valueOf(idObj));
        txtName.setText(nameObj != null ? nameObj.toString() : "");
        txtLocation.setText(locObj != null ? locObj.toString() : "");
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtLocation.setText("");
        table.clearSelection();
    }

    private void saveDepartment() {
        String name = txtName.getText().trim();
        String location = txtLocation.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, 
                "Name cannot be empty!",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            String idText = txtId.getText().trim();

            if (idText.isEmpty()) {
                //Insert
                Department d = new Department(name, location);
                departmentDAO.insert(d);
                JOptionPane.showMessageDialog(this, "New department has been created (ID = " + d.getDepartmentId() + ").");
            } else {
                //Update
                int id = Integer.parseInt(idText);
                Department d = new Department();
                d.setDepartmentId(id);
                d.setName(name);
                d.setLocation(location);
                departmentDAO.update(d);
                JOptionPane.showMessageDialog(this, "Departments updated successfully!");
            }

            loadDepartments();
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this, 
                "Error while saving department: \n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteDepartment() {
        String idText = txtId.getText().trim();

        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a department from the table.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are your sure to delete this department?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = Integer.parseInt(idText);
            departmentDAO.delete(id);
            JOptionPane.showMessageDialog(this, "Department has been deleted");

            loadDepartments();
            clearForm();
        } catch (SQLException e) {
            e.printStackTrace();
            
            JOptionPane.showMessageDialog(
                this,
                "Error while deleting department: \n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}