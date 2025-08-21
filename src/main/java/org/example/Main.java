package org.example;

import org.example.config.DataBaseConfig;
import org.example.model.StudentEntity;
import org.example.repository.StudentRepository;
import org.example.util.ExcelExporter;
import org.example.util.ExcelSummaryExporter;

import java.io.IOException;
import java.sql.Connection;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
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
        System.out.println("Studenți care contin in nume 'Sar':");
        studentRepository.searchStudentsByName("Sar")
                .forEach(System.out::println);
        studentRepository.updateStudentEmailById(4, "andreitomo@publicissapient.com");

        System.out.println("Studenți mai mari de 25 ani:");
        studentRepository.filterStudentsOlderThan(25)
                .forEach(System.out::println);

        System.out.println("Studenți sortați după notă:");
        studentRepository.sortStudentsByGrade()
                .forEach(System.out::println);

        System.out.println("Media notelor:");
        System.out.println(studentRepository.calculateAverageGrade());

        // Excel Export Feature
        List<StudentEntity> allStudents = studentRepository.getAllStudents();
        ExcelExporter.exportAllStudents(allStudents, "students.xlsx");
        ExcelExporter.exportStudentsWithGradesAbove(allStudents, 9.25,
                "studentsAbove9_25.xlsx");

        // Pagination
//        StudentPagination.listStudentsPaginated(allStudents, 2);

        // Excel Importer Feature
//        ExcelImporter.importStudentsFromExcel("studentsAbove9_25.xlsx", studentRepository);

        // Excel Summary Exporter
        ExcelSummaryExporter.generateSummary(studentRepository, "summary.xlsx");

        try{
            List<StudentEntity> filtered = studentRepository.dynamicSearch("S", 5.0, 60);

            System.out.println("Students who matched dynamic search:");
            for( StudentEntity s : filtered){
                System.out.println(s);
            }
        } catch (Exception e){
            e.printStackTrace();
        }
    }

}