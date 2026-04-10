package com.industrial.knowledge.repository;

import com.industrial.knowledge.entity.KnowledgeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {

    List<KnowledgeDocument> findByTitleContaining(String title);
    List<KnowledgeDocument> findByTitleContainingOrContentContaining(String title, String content);
}