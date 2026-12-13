package com.example.cs360project;

public class WeightEntry {

    private int id;
    private String date;
    private double actualWeight;
    private double goalWeight;

    public WeightEntry(int id, String date, double actualWeight, double goalWeight) {
        this.id = id;
        this.date = date;
        this.actualWeight = actualWeight;
        this.goalWeight = goalWeight;
    }

    public int getId() {return id;}
    public String getDate() {return date;}
    public double getActualWeight() {return actualWeight;}
    public double getGoalWeight() {return goalWeight;}


}
