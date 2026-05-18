package com.ftn.sbnz.model.facts;

import java.io.Serializable;

public class AggregateData implements Serializable {

    private static final long serialVersionUID = 1L;

    private double sum;
    private double average;
    private double min;
    private double max;
    private long count;

    public AggregateData() {}

    public AggregateData(double sum, double average, double min, double max, long count) {
        this.sum = sum;
        this.average = average;
        this.min = min;
        this.max = max;
        this.count = count;
    }

    public double getSum() { return sum; }
    public void setSum(double sum) { this.sum = sum; }

    public double getAverage() { return average; }
    public void setAverage(double average) { this.average = average; }

    public double getMin() { return min; }
    public void setMin(double min) { this.min = min; }

    public double getMax() { return max; }
    public void setMax(double max) { this.max = max; }

    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}
