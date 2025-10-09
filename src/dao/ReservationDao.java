package dao;

import java.util.*;

import entities.Reservation;
import entities.User;
import entities.Vehicle;
import enums.CustomerType;
import enums.ReservationStatus;
import util.MyDbConnection;

import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;

public class ReservationDao {
    Connection connection = MyDbConnection.getConnection();

    public void create(int vehicleId, int userId, LocalDateTime startDate, LocalDateTime finishDate, float amount) throws SQLException {
        if (vehicleId<1 || userId<1){
            System.out.println("Araç veya Kullanıcı id geçersiz!");
            return;
        }
        if (startDate == null || finishDate == null){
            System.out.println("Rezervasyon tarihleri null olamaz!");
            return;
        }

        if (startDate.isBefore(LocalDateTime.now())){
            System.out.println("Rezervasyon başlama tarihi geçmiş tarih olamaz!");
            return;
        }
        if (startDate.isAfter(finishDate)){
            System.out.println("Rezervasyon başlama tarihi bitiş tarihinden büyük olamaz!");
            return;
        }

        UserDao userDao = new UserDao();

        User user = userDao.getById(userId);
        if (user== null){
            System.out.println("Kullanıcı kaydı bulunamadı!");
            return;
        }

        if (user.getCustomerType()==null){
            System.out.println("Kullanıcının müşteri tipi tanımlanmamış!");
            return;
        }

        VehicleDao vehicleDao = new VehicleDao();

        Vehicle vehicle = vehicleDao.getById(vehicleId);

        if (vehicle == null){
            System.out.println("Araç kaydı bulunamadı!");
            return;
        }

        String sqlDate = """
                SELECT * FROM reservation r
                WHERE
                ((r.start_date BETWEEN ? AND ? )
                OR (r.finish_date BETWEEN ? AND ?))
                AND r.vehicle_id = ?
                AND r.status not in (?)
                """;

        PreparedStatement psDate = connection.prepareStatement(sqlDate);
        psDate.setTimestamp(1,Timestamp.valueOf(startDate));
        psDate.setTimestamp(2,Timestamp.valueOf(finishDate));
        psDate.setTimestamp(3,Timestamp.valueOf(startDate));
        psDate.setTimestamp(4,Timestamp.valueOf(finishDate));
        psDate.setInt(5,vehicleId);
        psDate.setInt(6, ReservationStatus.CANCELED.ordinal());

        ResultSet resultSet = psDate.executeQuery();
        if (resultSet.next()){
            System.out.println("Bu tarihler arasında bu araç için rezervaston kaydı bulunmaktadır!");
            return;
        }


        if (user.getAge()<30
                && vehicle.getPrice()>=2_000_000
                && user.getCustomerType().equals(CustomerType.INDIVIDUAL)){
            System.out.println("Değeri 2.000.000 TL'den fazla olan araçlarda 30 yaş sınırı bulunmaktadır!");
            return;
        }


        float deposit = 0;
        float totalAmount = 0;



        Duration dateDiff = Duration.between(startDate,finishDate);

        if (dateDiff.toHours()<24){
            totalAmount = vehicle.getHourlyPrice() * dateDiff.toHours();
        } else if (dateDiff.toDays()<7) {
            totalAmount = vehicle.getDailyPrice() * dateDiff.toDays();
        } else if (dateDiff.toDays()<28) {
            totalAmount = vehicle.getWeeklyPrice() * dateDiff.toDays();
        }else {
            totalAmount = vehicle.getMonthlyPrice() * dateDiff.toDays();
        }

        if (vehicle.getPrice()>=2_000_000
        && user.getCustomerType().equals(CustomerType.INDIVIDUAL)){

            deposit = (float) (totalAmount * 0.10);

            if (deposit>0){
                if (deposit>amount){
                    System.out.println("Bu araç için depozito ödenmesi gerekmektedir! Deposit: " + deposit + " Ödenen Miktar: " + amount);
                    return;
                }
            }
        }


        if (user.getCustomerType().equals(CustomerType.INSTITUTIONAL)){
            if (dateDiff.toDays()<28){
                System.out.println("Kurumsal kullanıcılar 1 aydan kısa süreliğen kiralama yapamaz!");
                return;
            }
        }

        if (amount>totalAmount){
            System.out.println("Ödenmesi gerekenden fazla ödeme yapılamaz! Ödenen: " + amount + " Ödenmesi Gereken : " + totalAmount);
            return;
        }


        String sql = """
                INSERT INTO reservation
                (vehicle_id
                ,user_id
                ,start_date
                ,finish_date
                ,deposit
                ,amount
                ,total_amount
                ,status)
                VALUES(?,?,?,?,?,?,?,?)
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1, vehicleId); // vehicle_id
        ps.setInt(2, userId); // user_id
        ps.setTimestamp(3, Timestamp.valueOf(startDate)); // start_date (yyyy-MM-dd formatında)
        ps.setTimestamp(4, Timestamp.valueOf(finishDate)); // finish_date
        ps.setFloat(5, deposit); // deposit
        ps.setFloat(6, amount); // amount (örnek: günlük ücret x gün sayısı)
        ps.setFloat(7, totalAmount); // total_amount (amount + deposit)
        if (amount<totalAmount){
            ps.setInt(8, ReservationStatus.RESERVED.ordinal()); // status
        } else {
            ps.setInt(8, ReservationStatus.COMPLETED.ordinal()); // status
        }


        ps.executeUpdate();
        System.out.println("Rezervasyon oluşturuldu!");
    }


    public List<Reservation> getAllActive(int userId) throws SQLException {
        String sql = """
                SELECT *, 
                       (SELECT 
                            first_name || ' ' || last_name 
                        FROM users where id = user_id) full_name 
                FROM reservation
                WHERE user_id = ?
                AND status not in (?)
                AND (start_date > ? OR finish_date > ?) 
                ORDER BY id asc
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1,userId);
        ps.setInt(2, ReservationStatus.CANCELED.ordinal());
        ps.setTimestamp(3,Timestamp.valueOf(LocalDateTime.now()));
        ps.setTimestamp(4,Timestamp.valueOf(LocalDateTime.now()));

        ResultSet resultSet = ps.executeQuery();
        List<Reservation> reservations = new ArrayList<>();
        while (resultSet.next()){
            Reservation reservation = new Reservation();
            reservation.setId(resultSet.getInt("id"));
            reservation.setFullName(resultSet.getString("full_name"));
            reservation.setUserId(resultSet.getInt("user_id"));
            reservation.setVehicleId(resultSet.getInt("vehicle_id"));
            reservation.setStartDate(resultSet.getTimestamp("start_date").toLocalDateTime());
            reservation.setFinishDate(resultSet.getTimestamp("finish_date").toLocalDateTime());
            reservation.setReservationStatus(ReservationStatus.values()[resultSet.getInt("status")]);
            reservation.setDeposit(resultSet.getFloat("deposit"));
            reservation.setAmount(resultSet.getFloat("amount"));
            reservation.setTotalAmount(resultSet.getFloat("total_amount"));

            reservations.add(reservation);
        }

        return reservations;
    }

    public List<Reservation> getAllPast(int userId) throws SQLException {

        String sql = """
                SELECT *, 
                       (SELECT 
                            first_name || ' ' || last_name 
                        FROM users where id = user_id) full_name 
                FROM reservation
                WHERE user_id = ?
                AND finish_date < ? 
                ORDER BY id asc
                """;

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1,userId);
        ps.setTimestamp(2,Timestamp.valueOf(LocalDateTime.now()));
        ResultSet resultSet = ps.executeQuery();

        List<Reservation> reservations = new ArrayList<>();
        while (resultSet.next()){
            Reservation reservation = new Reservation();
            reservation.setId(resultSet.getInt("id"));
            reservation.setFullName(resultSet.getString("full_name"));
            reservation.setUserId(resultSet.getInt("user_id"));
            reservation.setVehicleId(resultSet.getInt("vehicle_id"));
            reservation.setStartDate(resultSet.getTimestamp("start_date").toLocalDateTime());
            reservation.setFinishDate(resultSet.getTimestamp("finish_date").toLocalDateTime());
            reservation.setReservationStatus(ReservationStatus.values()[resultSet.getInt("status")]);
            reservation.setDeposit(resultSet.getFloat("deposit"));
            reservation.setAmount(resultSet.getFloat("amount"));
            reservation.setTotalAmount(resultSet.getFloat("total_amount"));

            reservations.add(reservation);
        }

        return reservations;
    }


    public void cancelReservation(int reservationId) throws SQLException {
        String sql = """
                SELECT *
                FROM reservation
                WHERE id = ?
                AND finish_date < ? 
                """;

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1,reservationId);
        ps.setTimestamp(2,Timestamp.valueOf(LocalDateTime.now()));
        ResultSet resultSet = ps.executeQuery();
        if(resultSet.next()){
            System.out.println("Geçmiş Kayıtlı Rezervasyon İptal Edilemez!");
            return;
        }


        String update = """
                UPDATE reservation
                SET status = ?
                WHERE id = ?
                """;

        PreparedStatement updatePs = connection.prepareStatement(update);
        updatePs.setInt(1, ReservationStatus.CANCELED.ordinal());
        updatePs.setInt(2,reservationId);
        updatePs.executeUpdate();
        System.out.println("Reservastion İptal Edildi!");
    }
}
