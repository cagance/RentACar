package entities;

import enums.ReservationStatus;

import java.time.LocalDateTime;

public class Reservation {
    private int id;
    private int userId;
    private String fullName;
    private int vehicleId;
    private LocalDateTime startDate;
    private LocalDateTime finishDate;
    private ReservationStatus reservationStatus;
    private float deposit;
    private float amount;
    private float totalAmount;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getFinishDate() {
        return finishDate;
    }

    public void setFinishDate(LocalDateTime finishDate) {
        this.finishDate = finishDate;
    }

    public ReservationStatus getReservationStatus() {
        return reservationStatus;
    }

    public void setReservationStatus(ReservationStatus reservationStatus) {
        this.reservationStatus = reservationStatus;
    }

    public float getDeposit() {
        return deposit;
    }

    public void setDeposit(float deposit) {
        this.deposit = deposit;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public float getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(float totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return "entities.Reservation{" +
                "id=" + id +
                ", isim='" + fullName + '\'' +
                ", araç id=" + vehicleId +
                ", başlama tarihi=" + startDate +
                ", bitiş tarihi=" + finishDate +
                ", durumu=" + reservationStatus +
                ", depozito=" + deposit +
                ", ödenen=" + amount +
                ", toplam ücret=" + totalAmount +
                '}';
    }
}
