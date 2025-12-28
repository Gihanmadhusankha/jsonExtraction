package com.example.jsonExtraction.controller;

import com.example.jsonExtraction.service.JsonExtractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/json-extraction")

public class JsonExtractionController {

    private  JsonExtractionService jsonExtractionService;

    public JsonExtractionController(JsonExtractionService jsonExtractionService) {
        this.jsonExtractionService = jsonExtractionService;
    }

    public ResponseEntity<String> extractJsonData(@RequestBody MultipartFile file) {
        // Implementation for JSON data extraction goes here
        return ResponseEntity.ok(jsonExtractionService.process(file).toString());
    }
}
