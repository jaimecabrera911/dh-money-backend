package com.dhmoney.service;

import org.springframework.stereotype.Service;
import java.util.Random;

@Service
public class CvuService {
    
    public String generateCvu() {
        Random random = new Random();
        StringBuilder cvu = new StringBuilder();
        
        for (int i = 0; i < 22; i++) {
            cvu.append(random.nextInt(10));
        }
        
        return cvu.toString();
    }
}