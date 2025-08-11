package com.example.cms.repo;

import com.example.cms.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query(
            nativeQuery = true,
            value =
                    "SELECT e.* FROM employee e\n"
                            + "    LEFT JOIN task t ON t.employee_id = e.id\n"
                            + "    WHERE (:name IS NULL OR e.name LIKE '%' || :name || '%')\n"
                            + "    AND (:mail IS NULL OR e.mail LIKE '%' || :mail || '%')\n"
                            + "    AND (:skill IS NULL OR e.strength LIKE '%' || :skill || '%')\n"
                            + "    AND (:projectId IS NULL OR t.id = :projectId)\n"
                            + "    GROUP BY e.id, e.name, mail, strength, avatar")
    List<Employee> findAll(
            @Param("name") String name,
            @Param("mail") String email,
            @Param("skill") String skill,
            @Param("projectId") Long projectId);

    @Query(
            nativeQuery = true,
            value =
                    "SELECT e.*\n"
                            + "FROM employee e\n"
                            + "         INNER JOIN task t\n"
                            + "                    ON e.id = t.employee_id\n"
                            + "         INNER JOIN project p\n"
                            + "                    ON t.project_id = p.id\n"
                            + "WHERE t.start_date >= TO_DATE(:startDate, 'YYYY-MM-DD')\n"
                            + "  AND t.start_date < TO_DATE(:endDate, 'YYYY-MM-DD')\n"
                            + "  AND (:projectId IS NULL OR p.id = :projectId)\n"
                            + "  AND (:status IS NULL OR p.status = :status)\n"
                            + "GROUP BY e.id, e.name, mail, strength, avatar\n"
                            + "HAVING SUM(t.estimate_hours) > 40")
    List<Employee> countOverloadEmployeeTasks(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("projectId") Long projectId,
            @Param("status") String status);
}
