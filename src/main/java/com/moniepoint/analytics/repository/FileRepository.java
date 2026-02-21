package com.moniepoint.analytics.repository;

import com.moniepoint.analytics.model.File;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<File, Long>{
    boolean existsByFileNameAndStatus(String fileName, String status);
    Optional<File> findByFileName(String fileName);
}
