package com.payroll.model;

import java.time.LocalDateTime;

public class Payslip {
    private int payslipId;
    private int employeeId;
    private int month;
    private int year;
    private double netSalary;
    private LocalDateTime generatedDate;

    public Payslip() {}

    public Payslip(int payslipId, int employeeId, int month, int year,
                    double netSalary, LocalDateTime generatedDate) {
        this.payslipId = payslipId;
        this.employeeId = employeeId;
        this.month = month;
        this.year = year;
        this.netSalary = netSalary;
        this.generatedDate = generatedDate;
    }

    public int getPayslipId() { return payslipId; }
    public void setPayslipId(int payslipId) { this.payslipId = payslipId; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }
    public LocalDateTime getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(LocalDateTime generatedDate) { this.generatedDate = generatedDate; }
}
