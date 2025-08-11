package com.example.cms.repo;

import com.example.cms.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query(
            nativeQuery = true,
            value =
                    "SELECT t.* FROM task t\n"
                            + "    WHERE (:name IS NULL OR t.name LIKE CONCAT('%', :name, '%'))\n"
                            + "    AND (:requiredSkills IS NULL OR t.required_skills LIKE CONCAT('%', :requiredSkills, '%'))\n"
                            + "    AND (:projectId IS NULL OR t.project_id = :projectId)\n"
                            + "    AND (:employeeId IS NULL OR t.employee_id = :employeeId)\n"
                            + "    AND (:status IS NULL OR t.status = :status)")
    List<Task> findAll(
            @Param("name") String name,
            @Param("requiredSkills") String requiredSkills,
            @Param("projectId") Long projectId,
            @Param("employeeId") Long employeeId,
            @Param("status") String status);

    @Query(
            nativeQuery = true,
            value =
                    "SELECT t.* FROM task t\n"
                            + "WHERE (:projectId IS NULL OR t.project_id = :projectId)")
    List<Task> findByProjectId(@Param("projectId") Long projectId);

    List<Task> findByEmployeeId(Long employeeId);

    @Query(
            nativeQuery = true,
            value =
                    "SELECT COUNT(CASE WHEN t.status != 'COMPLETED' AND t.due_date < CURDATE() THEN 1 END) AS overdue_tasks\n"
                            + "FROM task t\n"
                            + "         INNER JOIN project p ON t.project_id = p.id\n"
                            + "WHERE (:projectId IS NULL OR p.id = :projectId)\n"
                            + "  AND (:status IS NULL OR p.status = :status)")
    int countOverdueTasks(@Param("projectId") Long projectId, @Param("status") String status);

    @Query(nativeQuery = true,
            value = "SELECT\n" +
                    "    t.*\n" +
                    "FROM\n" +
                    "    employee e\n" +
                    "INNER JOIN\n" +
                    "    task t ON e.id = t.employee_id\n" +
                    "WHERE\n" +
                    "    t.start_date >= :startDate\n" +  // MySQL tự parse định dạng date
                    "    AND t.start_date < :endDate\n" +
                    "    AND e.id = :employeeId")
    List<Task> weeklyTasks(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
