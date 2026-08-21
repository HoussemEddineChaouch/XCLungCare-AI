package com.medscan.radiologie.dao;

import com.medscan.radiologie.entities.DiseaseTag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiseaseTagRepository extends JpaRepository<DiseaseTag, Long> {
}