package com.javarush.alexandr.controller;

import com.javarush.alexandr.dto.BenchmarkResponse;
import com.javarush.alexandr.service.BenchmarkService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @GetMapping("/benchmark")
    public BenchmarkResponse benchmark() {
        return benchmarkService.loadToRedisAndMeasure();
    }
}