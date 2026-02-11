// ===================== Controller =====================
package com.example.demo.controller;

import com.example.demo.model.LargeRecord;
import com.example.demo.service.LargeDataService;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Stream;

@RestController
@RequestMapping("/api/records")
public class LargeDataController {

    private final LargeDataService service;

    public LargeDataController(LargeDataService service) {
        this.service = service;
    }

    @GetMapping("/stream")
    public Stream<LargeRecord> streamRecords() {
        return service.getRecords();
    }
}