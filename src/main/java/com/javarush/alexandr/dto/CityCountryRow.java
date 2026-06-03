package com.javarush.alexandr.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CityCountryRow {
    private Integer cityId;
    private String cityName;
    private String cityDistrict;
    private Integer cityPopulation;

    private String countryCode;
    private String alternativeCountryCode;
    private String countryName;
    private Integer continent;
    private String countryRegion;
    private BigDecimal countrySurfaceArea;
    private Integer countryPopulation;

    private String language;
    private Boolean isOfficial;
    private BigDecimal percentage;
}