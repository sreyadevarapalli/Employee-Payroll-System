
package com.payroll.pdf;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.payroll.model.Employee;
import com.payroll.model.Salary;

import java.io.File;
import java.io.IOException;

public class PayslipGenerator {

    public String generate(Employee employee, Salary salary) throws IOException {

        // Create payslips directory
        File directory = new File("payslips");

        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Unable to create payslips directory.");
        }

        // Create safe employee name for the PDF filename
        String safeName = employee.getName()
                .replaceAll("[^a-zA-Z0-9]+", "_");

        String filename = "Payslip_"
                + employee.getEmployeeId()
                + "_"
                + safeName
                + "_"
                + salary.getMonth()
                + "_"
                + salary.getYear()
                + ".pdf";

        String path = new File(directory, filename).getAbsolutePath();

        // Create PDF
        try (
                PdfWriter writer = new PdfWriter(path);
                PdfDocument pdf = new PdfDocument(writer);
                Document document = new Document(pdf)
        ) {

            // -----------------------------------------
            // TITLE
            // -----------------------------------------

            Paragraph title = new Paragraph("EMPLOYEE PAYSLIP")
                    .simulateBold()
                    .setFontSize(20);

            document.add(title);

            document.add(
                    new Paragraph("Employee Payroll System")
            );

            document.add(
                    new Paragraph(
                            "Pay Period: "
                                    + salary.getMonth()
                                    + "/"
                                    + salary.getYear()
                    )
            );

            // -----------------------------------------
            // EMPLOYEE DETAILS
            // -----------------------------------------

            Paragraph employeeHeading =
                    new Paragraph("Employee Details")
                            .simulateBold()
                            .setFontSize(14)
                            .setMarginTop(15);

            document.add(employeeHeading);

            Table employeeTable =
                    new Table(
                            UnitValue.createPercentArray(
                                    new float[]{1, 2}
                            )
                    ).useAllAvailableWidth();

            employeeTable.addCell("Employee ID");
            employeeTable.addCell(
                    String.valueOf(employee.getEmployeeId())
            );

            employeeTable.addCell("Name");
            employeeTable.addCell(employee.getName());

            employeeTable.addCell("Email");
            employeeTable.addCell(employee.getEmail());

            employeeTable.addCell("Phone");
            employeeTable.addCell(employee.getPhone());

            employeeTable.addCell("Department");
            employeeTable.addCell(employee.getDepartment());

            employeeTable.addCell("Designation");
            employeeTable.addCell(employee.getDesignation());

            employeeTable.addCell("Joining Date");
            employeeTable.addCell(
                    employee.getJoiningDate() == null
                            ? ""
                            : employee.getJoiningDate().toString()
            );

            document.add(employeeTable);

            // -----------------------------------------
            // SALARY DETAILS
            // -----------------------------------------

            Paragraph salaryHeading =
                    new Paragraph("Salary Details")
                            .simulateBold()
                            .setFontSize(14)
                            .setMarginTop(15);

            document.add(salaryHeading);

            Table salaryTable =
                    new Table(
                            UnitValue.createPercentArray(
                                    new float[]{2, 1}
                            )
                    ).useAllAvailableWidth();

            addRow(
                    salaryTable,
                    "Basic Salary",
                    salary.getBasicSalary()
            );

            addRow(
                    salaryTable,
                    "Allowances",
                    salary.getAllowances()
            );

            addRow(
                    salaryTable,
                    "Overtime",
                    salary.getOvertime()
            );

            addRow(
                    salaryTable,
                    "Deductions",
                    salary.getDeductions()
            );

            addRow(
                    salaryTable,
                    "NET SALARY",
                    salary.getNetSalary()
            );

            document.add(salaryTable);

            // -----------------------------------------
            // FOOTER
            // -----------------------------------------

            document.add(
                    new Paragraph(
                            "Generated by Employee Payroll System"
                    ).setMarginTop(20)
            );
        }

        return path;
    }

    private void addRow(
            Table table,
            String label,
            double value
    ) {

        table.addCell(label);

        table.addCell(
                String.format(
                        "Rs. %.2f",
                        value
                )
        );
    }
}

