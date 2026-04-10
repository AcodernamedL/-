package com.industrial.knowledge.controller;

import com.industrial.knowledge.service.KnowledgeSearchService;
import com.industrial.knowledge.service.KnowledgeManagementService;
import com.industrial.knowledge.entity.KnowledgeDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import java.util.ArrayList;


@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeSearchService searchService;

    @Autowired
    private KnowledgeManagementService managementService;

    @GetMapping("/hello")
    public String hello() {
        return "Hello from Knowledge Service!";
    }

    @GetMapping("/list")
    public String list() {
        return "Listing knowledge items...";
    }

    @GetMapping("/search")
    public List<KnowledgeDocument> searchKnowledge(@RequestParam String keyword) {
        return searchService.search(keyword);
    }

    @PostMapping("/add")
    public KnowledgeDocument addKnowledge(@RequestBody KnowledgeDocument document) {
        return managementService.addKnowledge(document);
    }

    @PutMapping("/update")
    public KnowledgeDocument updateKnowledge(@RequestBody KnowledgeDocument document) {
        return managementService.addKnowledge(document);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteKnowledge(@PathVariable("id") Long id) {
        managementService.deleteKnowledge(id);
        return ResponseEntity.ok("success");
    }

@PostMapping("/upload")
    public ResponseEntity<String> uploadKnowledge(
            @RequestParam("file") MultipartFile file,
            @RequestParam("category") String category,
            @RequestParam(value = "tags", required = false) String tags) {
        
        try {
            // 将文件转为字符串
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            String originalFilename = file.getOriginalFilename();
            String baseTitle = originalFilename != null ? originalFilename.replace(".txt", "") : "未命名文档";

            // 调用切块方法
            List<String> chunks = chunkText(content);
            List<KnowledgeDocument> documentsToSave = new ArrayList<>();

            // 构造分块实体
            for (int i = 0; i < chunks.size(); i++) {
                KnowledgeDocument doc = new KnowledgeDocument();
                doc.setTitle(baseTitle + " - 片段 " + (i + 1));
                doc.setContent(chunks.get(i));
                doc.setCategory(category);
                doc.setTags(tags);
                documentsToSave.add(doc);
            }

            // 批量保存到数据库 (注意这里的 repository 变量名，如果你的叫 knowledgeRepository 就改一下)
            // 批量保存到数据库：调用你写好的 managementService
            for (KnowledgeDocument document : documentsToSave) {
                managementService.addKnowledge(document);
            }

            return ResponseEntity.ok("成功解析并存入 " + documentsToSave.size() + " 个知识片段");
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("文件解析失败: " + e.getMessage());
        }
    }

    // 🌟 2. 核心文本切块引擎 (Chunking Logic)
    private List<String> chunkText(String text) {
        List<String> result = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) return result;

        // 简单的按双换行符（段落）进行切分
        String[] paragraphs = text.split("\\n\\s*\\n");
        for (String para : paragraphs) {
            String trimmed = para.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}