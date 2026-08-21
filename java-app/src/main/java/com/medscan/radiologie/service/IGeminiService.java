package com.medscan.radiologie.service;

public interface IGeminiService {
    String explainResult(String prediction, double confidence);
}