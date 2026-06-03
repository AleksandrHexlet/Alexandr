package com.javarush.alexandr.service;

import com.javarush.alexandr.dto.CityCountryRow;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorldReadService {

    private final JdbcTemplate jdbcTemplate;

    public WorldReadService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CityCountryRow> readBatch(int offset, int limit) {
        String sql = """
            select
                c.id as cityId,
                c.name as cityName,
                c.district as cityDistrict,
                c.population as cityPopulation,
                co.country_code as countryCode,
                co.code_2 as alternativeCountryCode,
                co.name as countryName,
                co.continent as continent,
                co.region as countryRegion,
                co.surface_area as countrySurfaceArea,
                co.population as countryPopulation,
                cl.language as language,
                cl.is_official as isOfficial,
                cl.percentage as percentage
            from world.city c
            join world.country co on co.country_code = c.country_code
            left join world.countrylanguage cl on cl.country_code = co.country_code
            order by c.id
            offset ?
            limit ?
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CityCountryRow row = new CityCountryRow();
            row.setCityId(rs.getInt("cityId"));
            row.setCityName(rs.getString("cityName"));
            row.setCityDistrict(rs.getString("cityDistrict"));
            row.setCityPopulation(rs.getInt("cityPopulation"));
            row.setCountryCode(rs.getString("countryCode"));
            row.setAlternativeCountryCode(rs.getString("alternativeCountryCode"));
            row.setCountryName(rs.getString("countryName"));
            row.setContinent(rs.getInt("continent"));
            row.setCountryRegion(rs.getString("countryRegion"));
            row.setCountrySurfaceArea(rs.getBigDecimal("countrySurfaceArea"));
            row.setCountryPopulation(rs.getInt("countryPopulation"));
            row.setLanguage(rs.getString("language"));
            row.setIsOfficial(rs.getObject("isOfficial", Boolean.class));
            row.setPercentage(rs.getBigDecimal("percentage"));
            return row;
        }, offset, limit);
    }
}