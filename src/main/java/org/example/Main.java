package org.example;

import org.example.config.DataBaseConfig;
import org.example.model.StudentEntity;
import org.example.repository.StudentRepository;
import org.example.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.Connection;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws IOException {
        Connection connection = DataBaseConfig.GET_INSTANCE().getConnection();
        StudentRepository studentRepository = new StudentRepository(connection);

        // Insering into table
//        studentRepository.createStudent(new StudentEntity(1, "Sara Modan",
//                "sarmodan@publicissapient.com", 24, Date.valueOf("2020-08-18"), 9.5));
//        studentRepository.createStudent(new StudentEntity(2, "Adrian Neata",
//                "adrneata@publicissapient.com", 27, Date.valueOf("2017-09-10"), 9.82));
//        studentRepository.createStudent(new StudentEntity(3, "Elena Menegatos",
//                "elemenegatos@publicissapient.com", 25, Date.valueOf("2019-07-30"), 9.45));
//        studentRepository.createStudent(new StudentEntity(4, "Andrei Tomozei",
//                "andrtomozei@publicissapient.com", 26, Date.valueOf("2018-03-18"), 9.17));

        // Testing some basic Features
        // Searching using specific field : name
        logger.info("Studenți care contin in nume 'Sar':");
        studentRepository.searchStudentsByName("Sar")
                .forEach(student -> logger.info(student.toString()));

        // Updating email field based on ID
        studentRepository.updateStudentEmailById(4, "andreitomo@publicissapient.com");

        // Filtering lines based on specific condition: minimum age
        logger.info("Studenți mai mari de 25 ani:");
        Service.filterStudentsOlderThan(studentRepository, 25)
                .forEach(student -> logger.info(student.toString()));

        // Sorting lines based on specific field : grade
        logger.info("Studenți sortați după notă:");
        Service.sortStudentsByGrade(studentRepository)
                .forEach(student -> logger.info(student.toString()));

        // Calculating average value for grade field
        double avgGrade = Service.calculateAverageGrade(studentRepository);
        logger.info("Media notelor: {}", avgGrade);

        // Excel Export Feature - export all db
        //                      - export only those with grade above fixed limit
        List<StudentEntity> allStudents = studentRepository.getAllStudents();
        ExcelExporter.exportAllStudents(allStudents, "students.xlsx");
        ExcelExporter.exportStudentsWithGradesAbove(allStudents, 9.25,
                "studentsAbove9_25.xlsx");

        // Pagination
        StudentPagination.listStudentsPaginated(allStudents, 2);

        // Excel Importer Feature
        ExcelImporter.importStudentsFromExcel("studentsAbove9_25.xlsx",
                studentRepository);

        // Excel Summary Exporter
        ExcelSummaryExporter.generateSummary(studentRepository,
                "summary.xlsx");

        try{
            List<StudentEntity> filtered = Service.dynamicSearch(
                    "S", 5.0, 60);

            logger.info("Students who matched dynamic search:");
            for( StudentEntity s : filtered){
                logger.info(s.toString());
            }
        } catch (Exception e){
            e.printStackTrace();
        }
    }

}