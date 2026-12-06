package com.ems.app.ui;

import com.ems.app.ui.SalaryPanel;
import com.ems.app.ui.AttendancePanel;
import com.ems.app.ui.EmployeePanel;
import com.ems.app.ui.DepartmentPanel;
import com.ems.app.ui.EmployeeSalaryReportPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.JScrollPane;



public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public MainFrame() {

        setTitle("Employee Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //Adding Menu bar
        setJMenuBar(createMenuBar());

        //For control card layout using JPanel
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(new EmployeePanel(), "EmployeePanel");
        mainPanel.add(new DepartmentPanel(), "DepartmentPanel");
        mainPanel.add(new AttendancePanel(), "AttendancePanel");
        mainPanel.add(new SalaryPanel(), "SalaryPanel");
        mainPanel.add(new EmployeeSalaryReportPanel(), "EmployeeSalaryReportPanel");

        //Display First Panel
        cardLayout.show(mainPanel, "EmployeePanel");

        //Adding panel to the frame
        add(mainPanel, BorderLayout.CENTER);

        setVisible(true);

    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Options");

        //Related menu for employees
        JMenuItem employeeMenuItem = new JMenuItem("Manage Employees");
        employeeMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "EmployeePanel");
            }
        });

        //Menu for departments
        JMenuItem departmentMenuItem = new JMenuItem("Manage Departments");
        departmentMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "DepartmentPanel");
            }
        });

        //Menu for attendance
        JMenuItem attendanceMenuItem = new JMenuItem("Manage Attendance");
        attendanceMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "AttendancePanel");
            }
        });

        //Menu for salaries
        JMenuItem salaryMenuItem = new JMenuItem("Manage Salary");
        salaryMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "SalaryPanel");
            }
        });

        //Menu for emp+dep+sal report
        JMenuItem reportMenuItem = new JMenuItem("Employee Report");
        reportMenuItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "EmployeeSalaryReportPanel");
            }
        });

        menu.add(employeeMenuItem);
        menu.add(departmentMenuItem);
        menu.add(attendanceMenuItem);
        menu.add(salaryMenuItem);
        menu.add(reportMenuItem);

        menuBar.add(menu);


        return menuBar;
    }


public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        LoginDialog loginDialog = new LoginDialog(null);
        loginDialog.setVisible(true);

        if (loginDialog.isSucceeded()) {
            // در صورت نیاز می‌توانی user را به MainFrame پاس بدهی
            new MainFrame();
        } else {
            System.exit(0);
        }
    });
}
}