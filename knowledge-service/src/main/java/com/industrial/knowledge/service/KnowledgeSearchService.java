package com.industrial.knowledge.service;

import com.industrial.knowledge.entity.KnowledgeDocument;
import com.industrial.knowledge.repository.KnowledgeDocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeSearchService {

    @Autowired
    private KnowledgeDocumentRepository repository;

    public List<KnowledgeDocument> searchByTitle(String title) {
        return repository.findByTitleContaining(title);
    }

    public List<KnowledgeDocument> searchByMetadata(String metadata) {
        return repository.findByTitleContainingOrContentContaining(metadata, metadata);
    }

    public List<KnowledgeDocument> search(String keyword) {
        return repository.findByTitleContainingOrContentContaining(keyword, keyword);
    }
}