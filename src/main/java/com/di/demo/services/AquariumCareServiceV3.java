package com.di.demo.services;

import com.di.demo.core.FishFeeder;
import com.di.demo.core.FishHealthJournal;
import com.di.demo.core.WaterQualityChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AquariumCareServiceV3 {

    @Autowired
    private WaterQualityChecker waterQualityChecker;

    @Autowired
    private FishFeeder fishFeeder;

    @Autowired
    private FishHealthJournal fishHealthJournal;

    public void takeCareOfFish(String fishName) {
        waterQualityChecker.checkWaterParameters();
        fishFeeder.feed(fishName);
        fishHealthJournal.record(fishName, "Daily care completed.");
    }
}


