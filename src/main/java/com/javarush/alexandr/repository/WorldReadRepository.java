package com.javarush.alexandr.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorldReadRepository extends Repository<Object, Long> {

    @Query(value = """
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
        offset :offset
        limit :limit
        """, nativeQuery = true)
    List<Object[]> readBatch(@Param("offset") int offset, @Param("limit") int limit);
}