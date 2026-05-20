package com.di.demo.core;

import org.springframework.stereotype.Component;

@Component
public class FishHealthJournal {

    public void record(String fishName, String note) {
        System.out.println("Health note for " + fishName + ": " + note);
    }
}