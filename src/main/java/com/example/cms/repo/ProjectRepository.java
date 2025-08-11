package com.example.cms.repo;

import com.example.cms.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

  @Query(
          nativeQuery = true,
          value =
                  "SELECT p.* FROM project p\n"
                          + "    WHERE (:name IS NULL OR p.name LIKE CONCAT('%', :name, '%'))\n"
                          + "    AND (:status IS NULL OR p.status = :status)\n"
                          + "    AND (:pm IS NULL OR p.pm LIKE CONCAT('%', :pm, '%'))")
  List<Project> findAll(
          @Param(value = "name") String name,
          @Param(value = "status") String status,
          @Param(value = "pm") String pm);

  @Query(
          nativeQuery = true,
          value =
                  "SELECT\n"
                          + "    CASE\n"
                          + "        WHEN DATEDIFF(CURDATE(), p.end_date) > 0 THEN 'HIGH'\n"
                          + "        ELSE\n"
                          + "            CASE\n"
                          + "                WHEN SUM(CASE WHEN t.status != 'COMPLETED' THEN t.estimate_hours ELSE 0 END) /\n"
                          + "                     (GREATEST(DATEDIFF(p.end_date, CURDATE()), 1) * 8) >= 1.5\n"
                          + "                     OR COUNT(CASE WHEN t.status != 'COMPLETED' THEN 1 END) > 10\n"
                          + "                     OR DATEDIFF(p.end_date, CURDATE()) < 3 THEN 'HIGH'\n"
                          + "                WHEN SUM(CASE WHEN t.status != 'COMPLETED' THEN t.estimate_hours ELSE 0 END) /\n"
                          + "                     (GREATEST(DATEDIFF(p.end_date, CURDATE()), 1) * 8) >= 1\n"
                          + "                     OR (COUNT(CASE WHEN t.status != 'COMPLETED' THEN 1 END) BETWEEN 5 AND 10\n"
                          + "                         AND DATEDIFF(p.end_date, CURDATE()) BETWEEN 3 AND 7) THEN 'MEDIUM'\n"
                          + "                ELSE 'LOW'\n"
                          + "            END\n"
                          + "    END AS risk_level\n"
                          + "FROM project p\n"
                          + "LEFT JOIN task t ON p.id = t.project_id\n"
                          + "WHERE p.status != 'COMPLETED'\n"
                          + "AND p.id = :id\n"
                          + "GROUP BY p.id, p.name, p.end_date")
  String riskLevel(@Param("id") Long projectId);

  @Query(
          nativeQuery = true,
          value =
                  "SELECT count(*)\n"
                          + "FROM (SELECT p.id AS project_id,\n"
                          + "             p.name AS project_name,\n"
                          + "             p.end_date,\n"
                          + "             DATEDIFF(p.end_date, CURDATE()) AS days_remaining,\n"
                          + "             COUNT(CASE WHEN t.status != 'COMPLETED' THEN 1 END) AS tasks_remaining,\n"
                          + "             SUM(CASE WHEN t.status != 'COMPLETED' THEN t.estimate_hours ELSE 0 END) AS total_hours_remaining,\n"
                          + "             CASE\n"
                          + "                 WHEN DATEDIFF(p.end_date, CURDATE()) < 0 THEN 'HIGH'\n"
                          + "                 ELSE\n"
                          + "                     CASE\n"
                          + "                         WHEN SUM(CASE WHEN t.status != 'COMPLETED' THEN t.estimate_hours ELSE 0 END) /\n"
                          + "                              (GREATEST(DATEDIFF(p.end_date, CURDATE()), 1) * 8) >= 1.5\n"
                          + "                             OR COUNT(CASE WHEN t.status != 'COMPLETED' THEN 1 END) > 10\n"
                          + "                             OR DATEDIFF(p.end_date, CURDATE()) < 3 THEN 'HIGH'\n"
                          + "                         WHEN SUM(CASE WHEN t.status != 'COMPLETED' THEN t.estimate_hours ELSE 0 END) /\n"
                          + "                              (GREATEST(DATEDIFF(p.end_date, CURDATE()), 1) * 8) >= 1\n"
                          + "                             OR (COUNT(CASE WHEN t.status != 'COMPLETED' THEN 1 END) BETWEEN 5 AND 10\n"
                          + "                                 AND DATEDIFF(p.end_date, CURDATE()) BETWEEN 3 AND 7) THEN 'MEDIUM'\n"
                          + "                         ELSE 'LOW'\n"
                          + "                     END\n"
                          + "             END AS risk_level\n"
                          + "      FROM project p\n"
                          + "      LEFT JOIN task t ON p.id = t.project_id\n"
                          + "      WHERE p.status != 'COMPLETED'\n"
                          + "        AND (:projectId IS NULL OR p.id = :projectId)\n"
                          + "        AND (:status IS NULL OR p.status = :status)\n"
                          + "      GROUP BY p.id, p.name, p.end_date\n"
                          + "      ORDER BY CASE risk_level WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'LOW' THEN 3 END,\n"
                          + "               days_remaining ASC\n"
                          + ") t\n"
                          + "WHERE t.risk_level = 'HIGH'")
  Integer numberOfHighRiskLevels(
          @Param("projectId") Long projectId, @Param("status") String status);

  @Query(
          nativeQuery = true,
          value =
                  "SELECT ROUND(\n"
                          + "               (COUNT(CASE WHEN t.status = 'COMPLETED' AND t.start_date <= t.due_date THEN 1 END) * 100.0 /\n"
                          + "                NULLIF(COUNT(t.id), 0)),\n"
                          + "               2\n"
                          + "       ) AS completion_rate_percent\n"
                          + "FROM project p\n"
                          + "LEFT JOIN task t ON p.id = t.project_id\n"
                          + "WHERE (:projectId IS NULL OR p.id = :projectId)\n"
                          + "AND (:status IS NULL OR p.status = :status)")
  Float completionRatePercent(@Param("projectId") Long projectId, @Param("status") String status);
}
