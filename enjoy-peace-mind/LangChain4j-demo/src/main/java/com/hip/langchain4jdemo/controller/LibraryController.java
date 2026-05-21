package com.hip.langchain4jdemo.controller;

import com.hip.langchain4jdemo.service.DataService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/library")
public class LibraryController {

    @Value("${hip.rag}")
    private String ragPath;

    // 支持库配置
    private Map<String, Object> libraryConfig = new HashMap<>();

    // 支持库文档列表
    private List<Map<String, Object>> libraryDocuments = new ArrayList<>();

    // 初始化
    public LibraryController() {
        // 初始化默认配置
        libraryConfig.put("path", "");
        libraryConfig.put("autoScan", true);
        libraryConfig.put("scanInterval", 300);
        libraryConfig.put("lastScan", "从未");
    }

    /**
     * 获取支持库列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getLibraryList() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", libraryDocuments);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取单个支持库详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getLibraryById(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        
        // 查找文档
        Map<String, Object> document = null;
        for (Map<String, Object> doc : libraryDocuments) {
            if (doc.get("id").equals(id)) {
                document = doc;
                break;
            }
        }

        if (document != null) {
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", document);
            return ResponseEntity.ok(response);
        } else {
            response.put("code", 404);
            response.put("message", "Document not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * 添加支持库
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addLibrary(@RequestBody Map<String, Object> data) {
        Map<String, Object> response = new HashMap<>();
        
        // 创建新文档
        Map<String, Object> newDocument = new HashMap<>();
        newDocument.put("id", "doc_" + System.currentTimeMillis());
        newDocument.put("name", data.getOrDefault("name", "Unnamed Document"));
        newDocument.put("type", data.getOrDefault("type", "text"));
        newDocument.put("size", data.getOrDefault("size", 0));
        newDocument.put("status", data.getOrDefault("status", "pending"));
        newDocument.put("createdAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        libraryDocuments.add(newDocument);
        
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", newDocument);
        return ResponseEntity.ok(response);
    }

    /**
     * 更新支持库
     */
    @PutMapping
    public ResponseEntity<Map<String, Object>> updateLibrary(@RequestBody Map<String, Object> data) {
        Map<String, Object> response = new HashMap<>();
        
        String id = (String) data.get("id");
        
        if (id != null) {
            // 更新文档
            for (Map<String, Object> doc : libraryDocuments) {
                if (doc.get("id").equals(id)) {
                    doc.putAll(data);
                    response.put("code", 200);
                    response.put("message", "success");
                    response.put("data", doc);
                    return ResponseEntity.ok(response);
                }
            }
        } else {
            // 更新配置
            libraryConfig.putAll(data);
            libraryConfig.put("lastScan", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", libraryConfig);
            return ResponseEntity.ok(response);
        }

        response.put("code", 404);
        response.put("message", "Document not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * 删除支持库
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteLibrary(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        
        // 查找并删除文档
        boolean removed = libraryDocuments.removeIf(doc -> doc.get("id").equals(id));
        
        if (removed) {
            response.put("code", 200);
            response.put("message", "success");
            return ResponseEntity.ok(response);
        } else {
            response.put("code", 404);
            response.put("message", "Document not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * 上传支持库文件
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadLibraryFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 确保上传目录存在
            Path uploadPath = Paths.get(ragPath);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 保存文件
            Path filePath = uploadPath.resolve(file.getOriginalFilename());
            Files.copy(file.getInputStream(), filePath);

            // 添加到文档列表
            Map<String, Object> newDocument = new HashMap<>();
            newDocument.put("id", "doc_" + System.currentTimeMillis());
            newDocument.put("name", file.getOriginalFilename());
            newDocument.put("type", file.getContentType());
            newDocument.put("size", file.getSize());
            newDocument.put("status", "pending");
            newDocument.put("createdAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            libraryDocuments.add(newDocument);

            response.put("code", 200);
            response.put("message", "success");
            response.put("data", newDocument);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("code", 500);
            response.put("message", "Upload failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取支持库文件列表
     */
    @GetMapping("/files")
    public ResponseEntity<Map<String, Object>> getLibraryFiles() {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> files = new ArrayList<>();

        try {
            Path uploadPath = Paths.get(ragPath);
            if (Files.exists(uploadPath)) {
                Files.walk(uploadPath, 1)
                        .filter(Files::isRegularFile)
                        .forEach(file -> {
                            try {
                                Map<String, Object> fileInfo = new HashMap<>();
                                fileInfo.put("filename", file.getFileName().toString());
                                fileInfo.put("size", Files.size(file));
                                fileInfo.put("uploadTime", Files.getLastModifiedTime(file).toString());
                                files.add(fileInfo);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        });
            }

            response.put("code", 200);
            response.put("message", "success");
            response.put("data", files);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("code", 500);
            response.put("message", "Failed to load files: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 删除支持库文件
     */
    @DeleteMapping("/file/{filename}")
    public ResponseEntity<Map<String, Object>> deleteLibraryFile(@PathVariable String filename) {
        Map<String, Object> response = new HashMap<>();

        try {
            Path uploadPath = Paths.get(ragPath);
            Path filePath = uploadPath.resolve(filename);

            if (Files.exists(filePath)) {
                Files.delete(filePath);

                // 从文档列表中移除
                libraryDocuments.removeIf(doc -> doc.get("name").equals(filename));

                response.put("code", 200);
                response.put("message", "success");
                return ResponseEntity.ok(response);
            } else {
                response.put("code", 404);
                response.put("message", "File not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (IOException e) {
            response.put("code", 500);
            response.put("message", "Delete failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 下载支持库文件
     */
    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> downloadLibraryFile(@PathVariable String filename) {
        try {
            Path uploadPath = Paths.get(ragPath);
            Path filePath = uploadPath.resolve(filename);

            if (Files.exists(filePath)) {
                Resource resource = new UrlResource(filePath.toUri());
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                        .body(resource);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 获取支持库文件内容
     */
    @GetMapping("/file/content/{filename}")
    public ResponseEntity<Map<String, Object>> getLibraryFileContent(@PathVariable String filename) {
        Map<String, Object> response = new HashMap<>();

        try {
            Path uploadPath = Paths.get(ragPath);
            Path filePath = uploadPath.resolve(filename);

            if (Files.exists(filePath)) {
                String content = Files.readString(filePath);
                response.put("code", 200);
                response.put("message", "success");
                response.put("data", content);
                return ResponseEntity.ok(response);
            } else {
                response.put("code", 404);
                response.put("message", "File not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (IOException e) {
            response.put("code", 500);
            response.put("message", "Failed to read file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
