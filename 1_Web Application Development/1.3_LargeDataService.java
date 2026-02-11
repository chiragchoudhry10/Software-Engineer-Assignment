// ===================== Service =====================
package com.example.demo.service;

import com.example.demo.model.LargeRecord;
import com.example.demo.repo.LargeDataRepository;
import org.springframework.stereotype.Service;

import java.util.stream.Stream;

@Service
public class LargeDataService {

    private final LargeDataRepository repo;

    public LargeDataService(LargeDataRepository repo) {
        this.repo = repo;
    }

    public Stream<LargeRecord> getRecords() {
        return repo.streamAll();
    }
}
