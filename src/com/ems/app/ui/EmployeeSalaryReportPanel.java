package com.ems.app.ui;

import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.ems.app.config.DbConnection;

import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.awt.FlowLayout;
import javax.swing.*;
import java.awt.*;


public class EmployeeSalaryReportPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    public EmployeeSalaryReportPanel() {
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Employee Salary Report");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton refreshButton = new JButton("Refresh");
        JButton printButton = new JButton("Print");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshButton);
        buttonPanel.add(printButton);

        headerPanel.add(buttonPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        //Table Model
        tableModel = new DefaultTableModel(
                new Object[]{"Employee ID", "Name", "Department", "Net Salary"}, 0
        ) {
            @Override 
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        //Action buttons
        refreshButton.addActionListener(e -> loadData());
        printButton.addActionListener(e -> printReport());


        loadData();
    }

    public void loadData(){
        tableModel.setRowCount(0);

        String sql = "SELECT e.employee_id, e.first_name, e.last_name, d.name AS department_name, s.net_salary " +
                     "FROM employee e " +
                     "LEFT JOIN department d ON e.department_id = d.department_id " +
                     "LEFT JOIN salary s ON e.employee_id = s.employee_id " +
                     "ORDER BY e.employee_id";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

                while(rs.next()) {
                    int employeeId = rs.getInt("employee_id");
                    String firstName = rs.getString("first_name");
                    String lastName = rs.getString("last_name");
                    String departmentName = rs.getString("department_name");

                    String netSalaryStr = (rs.getBigDecimal("net_salary") != null)
                            ? rs.getBigDecimal("net_salary").toPlainString()
                            : "-";

                    String fullName = firstName + " " + lastName;

                    tableModel.addRow(new Object[]{
                            employeeId,
                            fullName,
                            departmentName,
                            netSalaryStr
                    });
                }
             } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(
                    this,
                    "Error in loading report from database:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );

             }
             
    }

    private void printReport() {
        try {
            boolean complete = table.print();
            if (!complete) {
                JOptionPane.showMessageDialog(this, "Print cancelled. ", "Print", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Error while printing: \n" + e.getMessage(),
                "Print Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}