package com.javarush.alexandr.service;

import com.javarush.alexandr.dto.BenchmarkResponse;
import com.javarush.alexandr.dto.CityCountryRow;
import com.javarush.alexandr.redis.CityCountry;
import com.javarush.alexandr.redis.Language;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Service
public class WorldService {

    private static final String REDIS_KEY = "world:prepared-data";

    private final WorldReadService worldReadService;
    private final RedisTemplate<String, Object> redisTemplate;

    public WorldService(WorldReadService worldReadService, RedisTemplate<String, Object> redisTemplate) {
        this.worldReadService = worldReadService;
        this.redisTemplate = redisTemplate;
    }

    public void warmUpRedis() {
        int offset = 0;
        int limit = 500;

        while (true) {
            List<CityCountryRow> rows = worldReadService.readBatch(offset, limit);
            if (rows.isEmpty()) {
                break;
            }

            List<CityCountry> preparedData = transformData(rows);
            redisTemplate.opsForList().rightPushAll(REDIS_KEY, preparedData.toArray());

            if (rows.size() < limit) {
                break;
            }

            offset += limit;
        }
    }

    public BenchmarkResponse benchmark() {
        long postgresStart = System.currentTimeMillis();
        worldReadService.readBatch(0, 500);
        long postgresTime = System.currentTimeMillis() - postgresStart;

        long redisStart = System.currentTimeMillis();
        redisTemplate.opsForList().range(REDIS_KEY, 0, -1);
        long redisTime = System.currentTimeMillis() - redisStart;

        return new BenchmarkResponse(postgresTime, redisTime);
    }

    private List<CityCountry> transformData(List<CityCountryRow> rows) {
        Map<Integer, CityCountry> grouped = new LinkedHashMap<>();

        for (CityCountryRow row : rows) {
            CityCountry res = grouped.computeIfAbsent(row.getCityId(), id -> {
                CityCountry cityCountry = new CityCountry();
                cityCountry.setId(row.getCityId());
                cityCountry.setName(row.getCityName());
                cityCountry.setDistrict(row.getCityDistrict());
                cityCountry.setPopulation(row.getCityPopulation());
                cityCountry.setCountryCode(row.getCountryCode());
                cityCountry.setAlternativeCountryCode(row.getAlternativeCountryCode());
                cityCountry.setCountryName(row.getCountryName());
                cityCountry.setContinent(row.getContinent());
                cityCountry.setCountryRegion(row.getCountryRegion());
                cityCountry.setCountrySurfaceArea(row.getCountrySurfaceArea());
                cityCountry.setCountryPopulation(row.getCountryPopulation());
                cityCountry.setLanguages(new LinkedHashSet<>());
                return cityCountry;
            });

            if (row.getLanguage() != null) {
                Language language = new Language();
                language.setLanguage(row.getLanguage());
                language.setIsOfficial(row.getIsOfficial());
                language.setPercentage(row.getPercentage());
                res.getLanguages().add(language);
            }
        }

        return grouped.values().stream().toList();
    }
}