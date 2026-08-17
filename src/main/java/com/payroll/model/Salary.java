package com.payroll.model;

public class Salary {
    private int salaryId;
    private int employeeId;
    private int month;
    private int year;
    private double basicSalary;
    private double allowances;
    private double overtime;
    private double deductions;
    private double netSalary;

    public Salary() {}

    public Salary(int salaryId, int employeeId, int month, int year,
                   double basicSalary, double allowances, double overtime,
                   double deductions, double netSalary) {
        this.salaryId = salaryId;
        this.employeeId = employeeId;
        this.month = month;
        this.year = year;
        this.basicSalary = basicSalary;
        this.allowances = allowances;
        this.overtime = overtime;
        this.deductions = deductions;
        this.netSalary = netSalary;
    }

    public int getSalaryId() { return salaryId; }
    public void setSalaryId(int salaryId) { this.salaryId = salaryId; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public double getAllowances() { return allowances; }
    public void setAllowances(double allowances) { this.allowances = allowances; }
    public double getOvertime() { return overtime; }
    public void setOvertime(double overtime) { this.overtime = overtime; }
    public double getDeductions() { return deductions; }
    public void setDeductions(double deductions) { this.deductions = deductions; }
    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }
}
