package com.javarush.alexandr.controller;

import com.javarush.alexandr.dto.BenchmarkResponse;
import com.javarush.alexandr.service.WorldService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BenchmarkController {

    private final WorldService worldService;

    public BenchmarkController(WorldService worldService) {
        this.worldService = worldService;
    }

    @GetMapping("/benchmark")
    public BenchmarkResponse benchmark() {
        return worldService.benchmark();
    }
}