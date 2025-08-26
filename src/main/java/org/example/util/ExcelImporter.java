package org.example.util;

import org.apache.poi.ss.usermodel.*;
import org.example.Main;
import org.example.model.StudentEntity;
import org.example.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.Iterator;

public class ExcelImporter {

    private static final Logger logger = LoggerFactory.getLogger(ExcelImporter.class);

    public static void importStudentsFromExcel(String filePath, StudentRepository repo){
        try(FileInputStream fis = new FileInputStream(filePath);
            Workbook workbook = WorkbookFactory.create(fis)){

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            if(rowIterator.hasNext()){
                rowIterator.next();
            }

            while(rowIterator.hasNext()){
                Row row = rowIterator.next();

                String name = row.getCell(1).getStringCellValue();
                String email = row.getCell(2).getStringCellValue();
                int age = (int) row.getCell(3).getNumericCellValue();
                // Date enrollmentDate = row.getCell(4).getDateCellValue();

                Cell cell = row.getCell(4);
                Date enrollmentDate;

                if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                    enrollmentDate = cell.getDateCellValue(); // celulă de tip DATE
                } else if (cell.getCellType() == CellType.STRING) {
                    // fallback dacă cineva a scris manual în Excel
                    enrollmentDate = java.sql.Date.valueOf(cell.getStringCellValue());
                } else {
                    throw new IllegalStateException("Unexpected cell type for enrollmentDate: " + cell.getCellType());
                }


                double grade = row.getCell(5).getNumericCellValue();

                StudentEntity student = new StudentEntity(0, name, email, age, enrollmentDate,
                        grade);
                logger.info("imported student: " + student.toString());
                repo.createStudent(student);
            }
        } catch (IOException e){
            e.printStackTrace();
        }
    }
}
