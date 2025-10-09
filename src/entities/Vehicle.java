package entities;

import enums.VehicleType;

public class Vehicle {
    private int id;
    private String brand;
    private String model;
    private int cc;
    private int maxRange;
    private float price;
    private float hourlyPrice;
    private float dailyPrice;
    private float weeklyPrice;
    private float monthlyPrice;
    private VehicleType vehicleType;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getCc() {
        return cc;
    }

    public void setCc(int cc) {
        this.cc = cc;
    }

    public int getMaxRange() {
        return maxRange;
    }

    public void setMaxRange(int maxRange) {
        this.maxRange = maxRange;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public float getHourlyPrice() {
        return hourlyPrice;
    }

    public void setHourlyPrice(float hourlyPrice) {
        this.hourlyPrice = hourlyPrice;
    }

    public float getDailyPrice() {
        return dailyPrice;
    }

    public void setDailyPrice(float dailyPrice) {
        this.dailyPrice = dailyPrice;
    }

    public float getWeeklyPrice() {
        return weeklyPrice;
    }

    public void setWeeklyPrice(float weeklyPrice) {
        this.weeklyPrice = weeklyPrice;
    }

    public float getMonthlyPrice() {
        return monthlyPrice;
    }

    public void setMonthlyPrice(float monthlyPrice) {
        this.monthlyPrice = monthlyPrice;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    @Override
    public String toString() {
        return "entities.Vehicle{" +
                "id=" + id +
                ", marka='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", cc=" + cc +
                ", max mesafe=" + maxRange +
                ", araç değeri=" + price +
                ", saatlik ücret=" + hourlyPrice +
                ", günlük ücret=" + dailyPrice +
                ", haftalık ücret=" + weeklyPrice +
                ", aylık ücret=" + monthlyPrice +
                ", araç tipi=" + vehicleType +
                '}';
    }
}
