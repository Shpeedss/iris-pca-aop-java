package com.example.pcaaop.model;

public class IrisRecord {
    private final double sepalLength;
    private final double sepalWidth;
    private final double petalLength;
    private final double petalWidth;
    private final String species;

    public IrisRecord(double sepalLength, double sepalWidth, double petalLength, double petalWidth, String species) {
        this.sepalLength = sepalLength;
        this.sepalWidth = sepalWidth;
        this.petalLength = petalLength;
        this.petalWidth = petalWidth;
        this.species = species;
    }

    public double sepalLength() {
        return sepalLength;
    }

    public double sepalWidth() {
        return sepalWidth;
    }

    public double petalLength() {
        return petalLength;
    }

    public double petalWidth() {
        return petalWidth;
    }

    public String species() {
        return species;
    }

    public double[] features() {
        return new double[]{sepalLength, sepalWidth, petalLength, petalWidth};
    }
}