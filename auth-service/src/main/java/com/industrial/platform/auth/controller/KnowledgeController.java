package com.industrial.platform.auth.controller;

import com.industrial.platform.auth.entity.KnowledgeDocument;
import com.industrial.platform.auth.repository.KnowledgeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeRepository knowledgeRepository;

    @GetMapping("/search")
    public List<KnowledgeDocument> searchKnowledge(@RequestParam String keyword) {
        return knowledgeRepository.findByTitleContainingOrContentContaining(keyword, keyword);
    }
}