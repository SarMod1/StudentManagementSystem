package org.example.repository;

import org.example.config.DataBaseConfig;
import org.example.exception.StudentInsertException;
import org.example.model.StudentEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class StudentRepository {

    private final Logger logger = LoggerFactory.getLogger(StudentRepository.class);

    private PreparedStatement createStudentStatement;
    private PreparedStatement findAllStudentsStatement;
    private PreparedStatement findStudentByIdStatement;
    private PreparedStatement updateStudentByIdStatement;
    private PreparedStatement deleteStudentByIdStatement;
    private PreparedStatement findStudentsByNameStatement;
    private PreparedStatement updateStudentEmailByIdStatement;

    public StudentRepository(Connection con) {

        try{
            createStudentStatement = con.prepareStatement(
                    "INSERT INTO students (name, email, age, enrollment_date, grade) VALUES (?, ?, ?, ?, ?)");
            findAllStudentsStatement   = con.prepareStatement("SELECT * FROM students");
            findStudentByIdStatement   = con.prepareStatement(
                    "SELECT * FROM students WHERE id = ?");
            updateStudentByIdStatement = con.prepareStatement(
                    "UPDATE students SET name = ?, email = ?, age = ?, enrollment_date = ?, grade = ? WHERE id = ?");
            deleteStudentByIdStatement = con.prepareStatement(
                    "DELETE FROM students WHERE id = ?");
            findStudentsByNameStatement = con.prepareStatement("SELECT * FROM students WHERE name LIKE ?");
            updateStudentEmailByIdStatement = con.prepareStatement(
                    "UPDATE students SET email = ? WHERE id = ?");

        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    public boolean createStudent(StudentEntity student){
        logger.info("creating student");
        try{
            logger.debug("creating student with name: {}", student.getName());

            createStudentStatement.setString(1, student.getName());
            createStudentStatement.setString(2, student.getEmail());
            createStudentStatement.setInt(3, student.getAge());
            createStudentStatement.setDate(4, new java.sql.Date(student.getEnrollmentDate().getTime()));
            createStudentStatement.setDouble(5, student.getGrade());
            int result = createStudentStatement.executeUpdate();

            return result > 0;
        }catch (SQLException e){
            logger.error(e.getMessage());
            e.printStackTrace();
            throw new StudentInsertException(e.getMessage());
        }
    }

    public List<StudentEntity> getAllStudents(){
        List<StudentEntity> studentEntityList = new ArrayList<>();
        logger.info("getting all students from db");
        try(ResultSet resultSet = findAllStudentsStatement.executeQuery()){
            while(resultSet.next()){
                int id              = resultSet.getInt("id");
                String name         = resultSet.getString("name");
                int age             = resultSet.getInt("age");
                String email        = resultSet.getString("email");
                Date enrollmentDate = resultSet.getDate("enrollment_date");
                double grade        = resultSet.getDouble("grade");

                StudentEntity stud = new StudentEntity(id, name, email, age, enrollmentDate, grade);

                studentEntityList.add(stud);
                //logger.debug("got student : " + stud.toString());
            }
        }catch (SQLException e){
            e.printStackTrace();
            throw new StudentInsertException(e.getMessage());
        }
        return studentEntityList;
    }

    public Optional<StudentEntity> getStudentById(int id){
        ResultSet rs = null;
        try{
            findStudentByIdStatement.setInt(1, id);
            rs = findStudentByIdStatement.executeQuery();

            if(rs.next()){
                int studentId       = rs.getInt("id");
                String name         = rs.getString("name");
                int age             = rs.getInt("age");
                String email        = rs.getString("email");
                Date enrollmentDate = rs.getDate("enrollment_date");
                double grade        = rs.getDouble("grade");

                return Optional.of(new StudentEntity(studentId, name, email, age, enrollmentDate, grade));
            }
            return Optional.empty();
        }catch (SQLException e){
            e.printStackTrace();
            throw new StudentInsertException(e.getMessage());
        }finally{
            try{
                if (rs != null) rs.close();
            } catch (SQLException e){
                throw new RuntimeException(e);
            }
        }
    }

    public boolean updateStudentById (int id, String name, String email,
                                      int age, Date enrollmentDate, double grade)
    {
        try{
            updateStudentByIdStatement.setString(1, name);
            updateStudentByIdStatement.setString(2, email);
            updateStudentByIdStatement.setInt(3, age);
            updateStudentByIdStatement.setDate(4, new java.sql.Date(enrollmentDate.getTime()));
            updateStudentByIdStatement.setDouble(5, grade);
            updateStudentByIdStatement.setInt(6, id);

            int result = updateStudentByIdStatement.executeUpdate();

            return result > 0;
        } catch (SQLException e){
            e.printStackTrace();
            throw new StudentInsertException(e.getMessage());
        }
    }

    public boolean deleteStudentById(int id){
        try{
            deleteStudentByIdStatement.setInt(1, id);
            int result = deleteStudentByIdStatement.executeUpdate();

            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new StudentInsertException(e.getMessage());
        }
    }

    public List<StudentEntity> searchStudentsByName(String namePart) {
        List<StudentEntity> resultList = new ArrayList<>();
        logger.info("getting student with Name containing " + namePart);
        try {
            findStudentsByNameStatement.setString(1, "%" + namePart + "%");
            try (ResultSet rs = findStudentsByNameStatement.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    int age = rs.getInt("age");
                    Date enrollmentDate = rs.getDate("enrollment_date");
                    double grade = rs.getDouble("grade");

                    logger.debug("Found student with that name, id " + id);
                    resultList.add(new StudentEntity(id, name, email, age, enrollmentDate, grade));
                }
            }
        } catch (SQLException e) {
            logger.error("Error searching students by name: {}", e.getMessage());
            throw new RuntimeException(e);
        }
        return resultList;
    }

    public boolean updateStudentEmailById(int id, String newEmail) {
        try {
            updateStudentEmailByIdStatement.setString(1, newEmail);
            updateStudentEmailByIdStatement.setInt(2, id);

            int result = updateStudentEmailByIdStatement.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            logger.error("Error updating student email: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public List<StudentEntity> filterStudentsOlderThan(int age) {
        return getAllStudents().stream()
                .filter(s -> s.getAge() > age)
                .toList();
    }

    public List<StudentEntity> sortStudentsByGrade() {
        return getAllStudents().stream()
                .sorted(Comparator.comparingDouble(StudentEntity::getGrade))
                .toList();
    }

    public double calculateAverageGrade() {
        return getAllStudents().stream()
                .mapToDouble(StudentEntity::getGrade)
                .average()
                .orElse(0.0); // dacă lista e goală, întoarce 0
    }

    public List<StudentEntity> dynamicSearch(String name, Double minGrade, Integer maxAge) throws IllegalAccessException {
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


    public void destroy(){
        try{
            if(createStudentStatement != null) createStudentStatement.close();
            if(findStudentByIdStatement != null) findStudentByIdStatement.close();
            if(findAllStudentsStatement != null) findAllStudentsStatement.close();
            if(updateStudentByIdStatement != null) updateStudentByIdStatement.close();
            if(deleteStudentByIdStatement != null) deleteStudentByIdStatement.close();
        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }
}
