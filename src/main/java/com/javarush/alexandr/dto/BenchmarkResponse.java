package com.javarush.alexandr.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BenchmarkResponse {
    private long postgresReadTimeMs;
    private long redisReadTimeMs;
}