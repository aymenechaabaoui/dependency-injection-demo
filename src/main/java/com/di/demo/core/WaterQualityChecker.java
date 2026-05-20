package com.di.demo.core;

import org.springframework.stereotype.Component;

@Component
public class WaterQualityChecker {

    public void checkWaterParameters() {
        System.out.println("Checking pH, temperature, ammonia, nitrites and nitrates...");
    }
}