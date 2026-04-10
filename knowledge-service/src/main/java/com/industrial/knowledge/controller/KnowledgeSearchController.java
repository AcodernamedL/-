package com.industrial.knowledge.controller;

import com.industrial.knowledge.entity.KnowledgeDocument;
import com.industrial.knowledge.service.KnowledgeSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeSearchController {

    @Autowired
    private KnowledgeSearchService searchService;

    @GetMapping("/search/title")
    public List<KnowledgeDocument> searchByTitle(@RequestParam("title") String title) {
        return searchService.searchByTitle(title);
    }

    @GetMapping("/search/metadata")
    public List<KnowledgeDocument> searchByMetadata(@RequestParam("metadata") String metadata) {
        return searchService.searchByMetadata(metadata);
    }
}