package com.alaa.hmidi.TP_FM_BE.Repository;



import com.alaa.hmidi.TP_FM_BE.Entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}