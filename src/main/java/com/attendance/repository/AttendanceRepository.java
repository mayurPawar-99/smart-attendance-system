package com.attendance.repository;

import com.attendance.entity.Attendance;
import com.attendance.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByDate(LocalDate date);

    List<Attendance> findByStudent(Student student);

    List<Attendance> findByStudentId(Long studentId);

    Optional<Attendance> findByStudentAndDate(Student student, LocalDate date);

    boolean existsByStudentAndDate(Student student, LocalDate date);

    @Query("SELECT a FROM Attendance a WHERE a.date BETWEEN :startDate AND :endDate ORDER BY a.date DESC")
    List<Attendance> findByDateRange(@Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);

    @Query("SELECT a FROM Attendance a WHERE a.student.id = :studentId AND a.date BETWEEN :startDate AND :endDate")
    List<Attendance> findByStudentAndDateRange(@Param("studentId") Long studentId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.status = 'PRESENT'")
    long countPresentByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(DISTINCT a.student) FROM Attendance a WHERE a.date = :date AND a.status = 'PRESENT'")
    long countPresentOnDate(@Param("date") LocalDate date);

    @Query("SELECT a FROM Attendance a JOIN FETCH a.student WHERE a.date = :date ORDER BY a.student.name")
    List<Attendance> findByDateWithStudent(@Param("date") LocalDate date);
}
