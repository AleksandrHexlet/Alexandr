package com.javarush.alexandr.service;

import com.javarush.alexandr.dto.BenchmarkResponse;
import com.javarush.alexandr.entity.City;
import com.javarush.alexandr.entity.Country;
import com.javarush.alexandr.entity.CountryLanguage;
import com.javarush.alexandr.repository.CityRepository;
import com.javarush.alexandr.repository.CountryLanguageRepository;
import com.javarush.alexandr.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BenchmarkService {

    private static final String REDIS_KEY = "world:all-data";

    private final CountryRepository countryRepository;
    private final CityRepository cityRepository;
    private final CountryLanguageRepository countryLanguageRepository;
    private final RedisTemplate<String, Object> redisTemplate;


    public BenchmarkResponse loadToRedisAndMeasure() {
        long postgresStart = System.currentTimeMillis();

        List<Country> countries = countryRepository.findAll();
        List<City> cities = cityRepository.findAll();
        List<CountryLanguage> languages = countryLanguageRepository.findAll();

        long postgresEnd = System.currentTimeMillis();

        Map<String, Object> payload = new HashMap<>();
        payload.put("countries", countries);
        payload.put("cities", cities);
        payload.put("languages", languages);

        redisTemplate.opsForValue().set(REDIS_KEY, payload);

        long redisStart = System.currentTimeMillis();
        redisTemplate.opsForValue().get(REDIS_KEY);
        long redisEnd = System.currentTimeMillis();

        return new BenchmarkResponse(
                postgresEnd - postgresStart,
                redisEnd - redisStart
        );
    }
}