package com.industrial.knowledge.service;

import com.industrial.knowledge.entity.KnowledgeDocument;
import com.industrial.knowledge.repository.KnowledgeDocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeManagementService {

    @Autowired
    private KnowledgeDocumentRepository repository;

    public KnowledgeDocument addKnowledge(KnowledgeDocument document) {
        return repository.save(document);
    }

    public void deleteKnowledge(Long id) {
        repository.deleteById(id);
    }
}