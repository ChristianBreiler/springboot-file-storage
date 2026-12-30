package com.example.springbootfilestorage.repository;

import com.example.springbootfilestorage.dao.FileTextcontent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileTextcontentRepository extends JpaRepository<FileTextcontent, Long> {
}
