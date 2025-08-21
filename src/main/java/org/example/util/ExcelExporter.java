package org.example.util;

import org.example.model.StudentEntity;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelExporter {

    public static void exportAllStudents(List<StudentEntity> students, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Students");

            CreationHelper createHelper = workbook.getCreationHelper();
            CellStyle dateCellStyle = workbook.createCellStyle();
            dateCellStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-MM-dd"));

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Name");
            header.createCell(2).setCellValue("Email");
            header.createCell(3).setCellValue("Age");
            header.createCell(4).setCellValue("Enrollment Date");
            header.createCell(5).setCellValue("Grade");

            int rowIdx = 1;
            for (StudentEntity s : students) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(s.getId());
                row.createCell(1).setCellValue(s.getName());
                row.createCell(2).setCellValue(s.getEmail());
                row.createCell(3).setCellValue(s.getAge());
                // row.createCell(4).setCellValue(s.getEnrollmentDate().toString());
                row.createCell(5).setCellValue(s.getGrade());

                Cell dateCell = row.createCell(4);
                dateCell.setCellValue(s.getEnrollmentDate());  // direct Date
                dateCell.setCellStyle(dateCellStyle);
            }

            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void exportStudentsWithGradesAbove(List<StudentEntity> students,
                                                     double gradeLimit, String filePath) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Students");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Name");
            header.createCell(2).setCellValue("Email");
            header.createCell(3).setCellValue("Age");
            header.createCell(4).setCellValue("Enrollment Date");
            header.createCell(5).setCellValue("Grade");

            int rowIdx = 1;
            for (StudentEntity s : students) {
                if (s.getGrade() > gradeLimit) {
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(s.getId());
                    row.createCell(1).setCellValue(s.getName());
                    row.createCell(2).setCellValue(s.getEmail());
                    row.createCell(3).setCellValue(s.getAge());
                    row.createCell(4).setCellValue(s.getEnrollmentDate().toString());
                    row.createCell(5).setCellValue(s.getGrade());
                }
            }

            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}