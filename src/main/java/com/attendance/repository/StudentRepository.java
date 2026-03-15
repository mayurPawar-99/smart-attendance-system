package com.attendance.repository;

import com.attendance.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByRollNumber(String rollNumber);

    boolean existsByRollNumber(String rollNumber);

    List<Student> findByIsActiveTrue();

    @Query("SELECT s FROM Student s WHERE s.faceDataPath IS NOT NULL AND s.isActive = true")
    List<Student> findAllWithFaceData();

    @Query("SELECT s FROM Student s WHERE s.department = :department AND s.isActive = true")
    List<Student> findByDepartment(String department);

    Optional<Student> findByEmail(String email);
}
