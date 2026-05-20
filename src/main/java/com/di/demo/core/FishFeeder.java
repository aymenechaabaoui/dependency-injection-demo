package com.di.demo.core;

import org.springframework.stereotype.Component;

@Component
public class FishFeeder {

    public void feed(String fishName) {
        System.out.println("Feeding " + fishName + " with a balanced freshwater diet.");
    }
}