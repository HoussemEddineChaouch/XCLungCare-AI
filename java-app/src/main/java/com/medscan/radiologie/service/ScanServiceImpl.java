package com.medscan.radiologie.service;

import com.medscan.radiologie.dao.XRayScanRepository;
import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.Patient;
import com.medscan.radiologie.entities.XRayScan;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScanServiceImpl implements IScanService {

    private final XRayScanRepository scanRepository;
    private final RestTemplate       restTemplate;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Value("${app.flask.url}")
    private String flaskUrl;

    public ScanServiceImpl(XRayScanRepository scanRepository,
                           RestTemplate restTemplate) {
        this.scanRepository = scanRepository;
        this.restTemplate   = restTemplate;
    }

    @Override
    public XRayScan saveScan(XRayScan scan) {
        return scanRepository.save(scan);
    }

    @Override
    public XRayScan getScanById(Long id) {
        return scanRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteScan(Long id) {
        scanRepository.deleteById(id);
    }

    @Override
    public Page<XRayScan> getScansByDoctor(Doctor doctor, Pageable pageable) {
        return scanRepository.findByDoctor(doctor, pageable);
    }

    @Override
    public List<XRayScan> getScansByPatient(Patient patient) {
        return scanRepository.findByPatientOrderByScanDateDesc(patient);
    }

    @Override
    public String saveImage(MultipartFile file) {
        try {
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get(System.getProperty("user.dir"), "src/main/resources/static/uploads");
            System.out.println(">>> SAVING IMAGE TO: " + uploadPath.toAbsolutePath());
            Files.createDirectories(uploadPath);
            Files.write(uploadPath.resolve(filename), file.getBytes());
            return "/uploads/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image: " + e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> callFlaskAI(MultipartFile file) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", resource);

            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(flaskUrl, request, Map.class);
            return response.getBody();

        } catch (Exception e) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("prediction", "UNKNOWN");
            fallback.put("confidence", 0.0);
            fallback.put("error", "Flask server unreachable: " + e.getMessage());
            return fallback;
        }
    }
}
