package com.di.demo.services;

import com.di.demo.core.FishFeeder;
import com.di.demo.core.FishHealthJournal;
import com.di.demo.core.WaterQualityChecker;
import org.springframework.stereotype.Service;

@Service
public class AquariumCareServiceV1 {

    private final WaterQualityChecker waterQualityChecker;
    private final FishFeeder fishFeeder;
    private final FishHealthJournal fishHealthJournal;

    public AquariumCareServiceV1(WaterQualityChecker waterQualityChecker,
                               FishFeeder fishFeeder,
                               FishHealthJournal fishHealthJournal) {
        this.waterQualityChecker = waterQualityChecker;
        this.fishFeeder = fishFeeder;
        this.fishHealthJournal = fishHealthJournal;
    }

    public void takeCareOfFish(String fishName) {
        waterQualityChecker.checkWaterParameters();
        fishFeeder.feed(fishName);
        fishHealthJournal.record(fishName, "Daily care completed.");
    }
}

