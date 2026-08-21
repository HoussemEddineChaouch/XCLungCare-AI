package com.medscan.radiologie;

import com.medscan.radiologie.dao.DiseaseTagRepository;
import com.medscan.radiologie.entities.DiseaseTag;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@SpringBootApplication
public class RadiologieApplication {

	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

	@Bean
	public CommandLineRunner initDiseaseTags(DiseaseTagRepository diseaseTagRepository) {
		return args -> {
			if (diseaseTagRepository.count() == 0) {
				diseaseTagRepository.saveAll(List.of(
						new DiseaseTag(null, "Pneumonia",        "Bacterial or viral lung infection", null),
						new DiseaseTag(null, "Normal",           "No pathology detected",             null),
						new DiseaseTag(null, "Viral Infection",  "Viral lung pathology",              null),
						new DiseaseTag(null, "Pleural Effusion", "Fluid around the lungs",            null),
						new DiseaseTag(null, "Cardiomegaly",     "Enlarged heart shadow",             null),
						new DiseaseTag(null, "Atelectasis",      "Partial lung collapse",             null),
						new DiseaseTag(null, "Consolidation",    "Fluid/solid material in lung",      null)
				));
			}
		};
	}

	public static void main(String[] args) {
		SpringApplication.run(RadiologieApplication.class, args);
	}
}