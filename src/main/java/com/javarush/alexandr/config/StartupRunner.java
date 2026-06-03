package com.javarush.alexandr.config;

import com.javarush.alexandr.service.WorldService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartupRunner implements CommandLineRunner {

    private final WorldService worldService;


    @Override
    public void run(String... args) {
        worldService.warmUpRedis();
    }
}