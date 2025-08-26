package org.example.util;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.model.StudentEntity;
import org.example.repository.StudentRepository;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExcelSummaryExporter {
    public static void generateSummary(StudentRepository repository, String filePath)
        throws IOException{
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Summary");
        List<StudentEntity> students = repository.getAllStudents();

        int rowIndex = 0;
        Row row;

        row = sheet.createRow(rowIndex++);
        row.createCell(0).setCellValue("Total Students");
        row.createCell(1).setCellValue(students.size());

        double avgGrade = Service.calculateAverageGrade(repository);
        row = sheet.createRow(rowIndex++);
        row.createCell(0).setCellValue("Average Grade");
        row.createCell(1).setCellValue(avgGrade);

        Map<String, Integer> ageGroups = new LinkedHashMap<>();
        ageGroups.put("10-18", 0);
        ageGroups.put("19-24", 0);
        ageGroups.put("25-35", 0);
        ageGroups.put("36-50", 0);
        ageGroups.put("51-70", 0);
        ageGroups.put("71+", 0);

        for (StudentEntity s : students) {
            int age = s.getAge();
            if (age >= 10 && age <= 18) ageGroups.put("10-18", ageGroups.get("10-18") + 1);
            else if (age > 19 && age <= 24) ageGroups.put("19-24", ageGroups.get("19-24") + 1);
            else if (age > 24 && age <= 35) ageGroups.put("25-35", ageGroups.get("25-35") + 1);
            else if (age > 35 && age <= 50) ageGroups.put("36-50", ageGroups.get("36-50") + 1);
            else if (age > 50 && age <= 70) ageGroups.put("51-70", ageGroups.get("51-70") + 1);
            else ageGroups.put("71+", ageGroups.get("71+") + 1);
        }

        rowIndex++;
        row = sheet.createRow(rowIndex++);
        row.createCell(0).setCellValue("Age Group");
        row.createCell(1).setCellValue("Number of Students");

        for(Map.Entry<String, Integer> entry: ageGroups.entrySet()){
            row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
        }

        try(FileOutputStream fos = new FileOutputStream(filePath)){
            workbook.write(fos);
        }

        workbook.close();
    }
}
