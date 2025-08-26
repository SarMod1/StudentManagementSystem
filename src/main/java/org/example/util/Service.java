package org.example.util;

import org.example.config.DataBaseConfig;
import org.example.model.StudentEntity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.example.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Service {

    private static final Logger logger = LoggerFactory.getLogger(
            Service.class);

    public static List<StudentEntity> filterStudentsOlderThan(StudentRepository repository, int age) {
        return repository.getAllStudents().stream()
                .filter(s -> s.getAge() > age)
                .toList();
    }

    public static List<StudentEntity> sortStudentsByGrade(StudentRepository repository) {
        return repository.getAllStudents().stream()
                .sorted(Comparator.comparingDouble(StudentEntity::getGrade))
                .toList();
    }

    public static double calculateAverageGrade(StudentRepository repository) {
        return repository.getAllStudents().stream()
                .mapToDouble(StudentEntity::getGrade)
                .average()
                .orElse(0.0); // dacă lista e goală, întoarce 0
    }

    public static List<StudentEntity> dynamicSearch(String name, Double minGrade, Integer maxAge) throws IllegalAccessException {
        if(name == null || name.isEmpty()){
            throw new IllegalAccessException("Name is mandatory for search!");
        }

        List<StudentEntity> results = new ArrayList<>();

        StringBuilder query = new StringBuilder("SELECT * FROM students WHERE name LIKE ?");
        List<Object> params = new ArrayList<>();
        params.add(name + "%");

        if(minGrade != null){
            query.append(" AND grade >= ?");
            params.add(minGrade);
        }

        if(maxAge != null){
            query.append(" AND age <= ?");
            params.add(maxAge);
        }
        logger.debug("created query");

        try(Connection connection = DataBaseConfig.GET_INSTANCE().getConnection();
            PreparedStatement stmt = connection.prepareStatement(query.toString())) {
            for (int i = 0; i < params.size(); i++){
                stmt.setObject(i+1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while(rs.next()){
                StudentEntity student = new StudentEntity(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getInt("age"),
                        rs.getDate("enrollment_date"),
                        rs.getDouble("grade")
                );
                results.add(student);
                logger.debug("found student with dynamic search" + student.toString());
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return results;
    }
}
