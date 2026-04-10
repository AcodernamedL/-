package com.industrial.platform.auth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.industrial.platform.auth.repository.KnowledgeDocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class DatabaseConnectionTest implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    // 使用构造柱入，更符合 Spring 最佳实践
    public DatabaseConnectionTest(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Autowired
    private KnowledgeDocumentRepository knowledgeDocumentRepository;

    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.execute("SELECT 1");
            System.out.println("========================================");
            System.out.println("✅ Database connection successful!");
            System.out.println("========================================");

            // Query total row count in knowledge_document table
            long count = knowledgeDocumentRepository.count();
            System.out.println("Total rows in knowledge_document table: " + count);

        } catch (Exception e) {
            System.err.println("========================================");
            System.err.println("❌ Database connection failed: " + e.getMessage());
            System.err.println("========================================");
        }
    }

    @PostConstruct
    public void testConnection() {
        try {
            jdbcTemplate.execute("SELECT 1");
            System.out.println("Database connection successful!");

            // Query total row count in knowledge_document table
            long count = knowledgeDocumentRepository.count();
            System.out.println("Total rows in knowledge_document table: " + count);

        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
    }
}