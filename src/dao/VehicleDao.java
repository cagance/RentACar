package dao;

import java.util.*;

import entities.Vehicle;
import enums.VehicleType;
import util.MyDbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VehicleDao {
    Connection connection = MyDbConnection.getConnection();

    public void create(Vehicle vehicle) throws SQLException {
        String sql = """
                INSERT INTO vehicle
                (brand
                ,model
                ,cc
                ,max_range
                ,price
                ,hourly_price
                ,daily_price
                ,weekly_price
                ,monthly_price
                ,vehicle_type)
                VALUES(?,?,?,?,?,?,?,?,?,?)
                """;


        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setString(1, vehicle.getBrand());
        ps.setString(2, vehicle.getModel());
        ps.setInt(3, vehicle.getCc());         // motor hacmi
        ps.setInt(4, vehicle.getMaxRange());          // maksimum menzil (örneğin km)
        ps.setFloat(5, vehicle.getPrice());  // araç fiyatı
        ps.setFloat(6, vehicle.getHourlyPrice());     // saatlik kira fiyatı
        ps.setFloat(7, vehicle.getDailyPrice());    // günlük kira fiyatı
        ps.setFloat(8, vehicle.getWeeklyPrice());    // haftalık kira fiyatı
        ps.setFloat(9, vehicle.getMonthlyPrice());   // aylık kira fiyatı
        ps.setInt(10, vehicle.getVehicleType().ordinal());  // araç

        ps.executeUpdate();
    }

    public void delete(int id) throws SQLException {
        if (id<1){
            System.out.println("Geçersiz id!");
            return;
        }

        String sql = """
                DELETE FROM vehicle
                WHERE id = ?
                """;

        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setInt(1,id);
        ps.executeUpdate();
    }

    public Vehicle getById(int id) throws SQLException {
        String sql = """
                SELECT * FROM vehicle
                WHERE id = ?
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1,id);
        ResultSet resultSet = ps.executeQuery();

        Vehicle vehicle = new Vehicle();
        while (resultSet.next()){
            vehicle.setId(resultSet.getInt("id"));
            vehicle.setBrand(resultSet.getString("brand"));
            vehicle.setModel(resultSet.getString("model"));
            vehicle.setCc(resultSet.getInt("cc"));
            vehicle.setMaxRange(resultSet.getInt("max_range"));
            vehicle.setPrice(resultSet.getFloat("price"));
            vehicle.setHourlyPrice(resultSet.getFloat("hourly_price"));
            vehicle.setDailyPrice(resultSet.getFloat("daily_price"));
            vehicle.setWeeklyPrice(resultSet.getFloat("weekly_price"));
            vehicle.setMonthlyPrice(resultSet.getFloat("monthly_price"));
            vehicle.setVehicleType(VehicleType.values()[resultSet.getInt("vehicle_type")]);
            return vehicle;
        }
        return null;

    }

    public void update(Vehicle vehicle) throws SQLException {
        if (vehicle.getId()<1){
            System.out.println("Geçersiz id!");
            return;
        }

        String sql = """
                UPDATE vehicle
                SET brand = ?
                ,model = ?
                ,cc = ?
                ,max_range = ?
                ,price = ?
                , hourly_price = ?
                , daily_price = ?
                ,weekly_price = ?
                ,monthly_price = ?
                ,vehicle_type = ?
                WHERE id = ?
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1, vehicle.getBrand());
        ps.setString(2, vehicle.getModel());
        ps.setInt(3, vehicle.getCc());         // motor hacmi
        ps.setInt(4, vehicle.getMaxRange());          // maksimum menzil (örneğin km)
        ps.setFloat(5, vehicle.getPrice());  // araç fiyatı
        ps.setFloat(6, vehicle.getHourlyPrice());     // saatlik kira fiyatı
        ps.setFloat(7, vehicle.getDailyPrice());    // günlük kira fiyatı
        ps.setFloat(8, vehicle.getWeeklyPrice());    // haftalık kira fiyatı
        ps.setFloat(9, vehicle.getMonthlyPrice());   // aylık kira fiyatı
        ps.setInt(10, vehicle.getVehicleType().ordinal());  // araç
        ps.setInt(11,vehicle.getId());

        ps.executeUpdate();
    }

    public List<Vehicle> getAll() throws SQLException {
        String sql = """
                SELECT * FROM
                vehicle
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ResultSet resultSet = ps.executeQuery();

        List<Vehicle> vehicles  = new ArrayList<>();

        while (resultSet.next()){
            Vehicle vehicle = new Vehicle();
            vehicle.setId(resultSet.getInt("id"));
            vehicle.setBrand(resultSet.getString("brand"));
            vehicle.setModel(resultSet.getString("model"));
            vehicle.setCc(resultSet.getInt("cc"));
            vehicle.setMaxRange(resultSet.getInt("max_range"));
            vehicle.setPrice(resultSet.getFloat("price"));
            vehicle.setHourlyPrice(resultSet.getFloat("hourly_price"));
            vehicle.setDailyPrice(resultSet.getFloat("daily_price"));
            vehicle.setWeeklyPrice(resultSet.getFloat("weekly_price"));
            vehicle.setMonthlyPrice(resultSet.getFloat("monthly_price"));
            vehicle.setVehicleType(VehicleType.values()[resultSet.getInt("vehicle_type")]);

            vehicles.add(vehicle);
        }

        return vehicles;
    }
}
