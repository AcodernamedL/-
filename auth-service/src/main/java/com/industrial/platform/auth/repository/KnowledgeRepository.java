package com.industrial.platform.auth.repository;

import com.industrial.platform.auth.entity.KnowledgeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeRepository extends JpaRepository<KnowledgeDocument, Long> {
    List<KnowledgeDocument> findByTitleContainingOrContentContaining(String title, String content);
}