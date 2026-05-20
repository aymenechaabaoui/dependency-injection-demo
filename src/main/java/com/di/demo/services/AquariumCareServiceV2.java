package com.di.demo.services;

import com.di.demo.core.FishFeeder;
import com.di.demo.core.FishHealthJournal;
import com.di.demo.core.WaterQualityChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AquariumCareServiceV2 {

    private final WaterQualityChecker waterQualityChecker;
    private final FishFeeder fishFeeder;

    private FishHealthJournal fishHealthJournal;

    public AquariumCareServiceV2(WaterQualityChecker waterQualityChecker,
                                 FishFeeder fishFeeder) {
        this.waterQualityChecker = waterQualityChecker;
        this.fishFeeder = fishFeeder;
    }

    @Autowired
    public void setFishHealthJournal(FishHealthJournal fishHealthJournal) {
        this.fishHealthJournal = fishHealthJournal;
    }

    public void takeCareOfFish(String fishName) {
        waterQualityChecker.checkWaterParameters();
        fishFeeder.feed(fishName);

        if (fishHealthJournal != null) {
            fishHealthJournal.record(fishName, "Daily care completed.");
        }
    }
}

