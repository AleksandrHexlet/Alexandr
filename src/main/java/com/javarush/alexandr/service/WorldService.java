package com.javarush.alexandr.service;

import com.javarush.alexandr.dto.BenchmarkResponse;
import com.javarush.alexandr.dto.CityCountryRow;
import com.javarush.alexandr.redis.CityCountry;
import com.javarush.alexandr.redis.Language;
import com.javarush.alexandr.repository.WorldReadRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorldService {

    private static final String REDIS_KEY = "world:prepared-data";

    private final WorldReadRepository worldReadRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public WorldService(WorldReadRepository worldReadRepository,
                        RedisTemplate<String, Object> redisTemplate) {
        this.worldReadRepository = worldReadRepository;
        this.redisTemplate = redisTemplate;
    }

    public void warmUpRedis() {
        int offset = 0;
        int limit = 500;

        while (true) {
            List<CityCountryRow> rows = readBatch(offset, limit);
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
        List<CityCountryRow> rows = readBatch(0, 500);
        long postgresEnd = System.currentTimeMillis();

        long redisStart = System.currentTimeMillis();
        redisTemplate.opsForList().range(REDIS_KEY, 0, -1);
        long redisEnd = System.currentTimeMillis();

        return new BenchmarkResponse(postgresEnd - postgresStart, redisEnd - redisStart);
    }

    private List<CityCountryRow> readBatch(int offset, int limit) {
        List<Object[]> raw = worldReadRepository.readBatch(offset, limit);
        return raw.stream().map(this::mapRow).toList();
    }

    private CityCountryRow mapRow(Object[] row) {
        CityCountryRow dto = new CityCountryRow();
        dto.setCityId((Integer) row[0]);
        dto.setCityName((String) row[1]);
        dto.setCityDistrict((String) row[2]);
        dto.setCityPopulation((Integer) row[3]);
        dto.setCountryCode((String) row[4]);
        dto.setAlternativeCountryCode((String) row[5]);
        dto.setCountryName((String) row[6]);
        dto.setContinent((Integer) row[7]);
        dto.setCountryRegion((String) row[8]);
        dto.setCountrySurfaceArea(row[9] == null ? null : new BigDecimal(row[9].toString()));
        dto.setCountryPopulation((Integer) row[10]);
        dto.setLanguage((String) row[11]);
        dto.setIsOfficial((Boolean) row[12]);
        dto.setPercentage(row[13] == null ? null : new BigDecimal(row[13].toString()));
        return dto;
    }

    private List<CityCountry> transformData(List<CityCountryRow> rows) {
        Map<Integer, CityCountry> grouped = new LinkedHashMap<>();

        for (CityCountryRow row : rows) {
            CityCountry cityCountry = grouped.computeIfAbsent(row.getCityId(), id -> {
                CityCountry res = new CityCountry();
                res.setId(row.getCityId());
                res.setName(row.getCityName());
                res.setDistrict(row.getCityDistrict());
                res.setPopulation(row.getCityPopulation());
                res.setCountryCode(row.getCountryCode());
                res.setAlternativeCountryCode(row.getAlternativeCountryCode());
                res.setCountryName(row.getCountryName());
                res.setContinent(row.getContinent());
                res.setCountryRegion(row.getCountryRegion());
                res.setCountrySurfaceArea(row.getCountrySurfaceArea());
                res.setCountryPopulation(row.getCountryPopulation());
                res.setLanguages(new LinkedHashSet<>());
                return res;
            });

            if (row.getLanguage() != null) {
                Language language = new Language();
                language.setLanguage(row.getLanguage());
                language.setIsOfficial(row.getIsOfficial());
                language.setPercentage(row.getPercentage());
                cityCountry.getLanguages().add(language);
            }
        }

        return new ArrayList<>(grouped.values());
    }
}