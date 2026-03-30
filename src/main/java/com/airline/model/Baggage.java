package com.airline.model;

import java.io.Serializable;

// Bagaj bilgisi (agirlik ve ekstra ucret hesabi)
public class Baggage implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final double EXTRA_FEE_PER_KG = 5.0;

    private String baggageId;
    private double weight; // kilogram olarak
    private double extraFee;

    public Baggage() {
    }

    public Baggage(String baggageId, double weight) {
        this.baggageId = baggageId;
        this.weight = weight;
        this.extraFee = 0.0;
    }

    
    public double calculateExtraFee(int allowance) {
        if (weight > allowance) {
            this.extraFee = (weight - allowance) * EXTRA_FEE_PER_KG;
        } else {
            this.extraFee = 0.0;
        }
        return this.extraFee;
    }

    
    public boolean isOverweight(int allowance) {
        return weight > allowance;
    }

    // Getters and Setters
    public String getBaggageId() {
        return baggageId;
    }

    public void setBaggageId(String baggageId) {
        this.baggageId = baggageId;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getExtraFee() {
        return extraFee;
    }

    public void setExtraFee(double extraFee) {
        this.extraFee = extraFee;
    }

    @Override
    public String toString() {
        return "Baggage{" +
                "baggageId='" + baggageId + '\'' +
                ", weight=" + weight + " kg" +
                ", extraFee=" + extraFee +
                '}';
    }
}
