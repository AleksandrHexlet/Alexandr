package com.javarush.alexandr.repository;

import com.javarush.alexandr.entity.CountryLanguage;
import com.javarush.alexandr.entity.CountryLanguageId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CountryLanguageRepository extends JpaRepository<CountryLanguage, CountryLanguageId> {
}