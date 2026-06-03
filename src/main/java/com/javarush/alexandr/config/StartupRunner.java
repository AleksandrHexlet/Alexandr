package com.javarush.alexandr.config;

import com.javarush.alexandr.service.WorldService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {

    private final WorldService worldService;

    public StartupRunner(WorldService worldService) {
        this.worldService = worldService;
    }

    @Override
    public void run(String... args) {
        worldService.warmUpRedis();
    }
}