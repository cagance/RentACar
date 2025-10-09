package dao;

import entities.User;
import enums.CustomerType;
import enums.UserRole;
import util.MyDbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {
    Connection connection = MyDbConnection.getConnection();

    public void create(User user) throws SQLException {
        String sql = """
                INSERT INTO users(first_name
                ,last_name
                ,email
                ,passwd
                ,age
                ,customer_type
                ,user_role)
                VALUES(?,?,?,?,?,?,?)
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1, user.getFirstName());
        ps.setString(2, user.getLastName());
        ps.setString(3, user.getEmail());
        ps.setString(4, user.getPassword()); // Şifreyi hash’lenmiş olarak koymak daha iyi
        ps.setInt(5, user.getAge());
        ps.setInt(6, user.getCustomerType().ordinal());
        ps.setInt(7, user.getUserRole().ordinal());

        ps.executeUpdate();
    }

    public void update(User user) throws SQLException {

        if (user.getId()<1){
            System.out.println("geçersiz id");
            return;
        }
        String sql = """
                    UPDATE users
                    SET first_name = ?
                    ,last_name = ?
                    ,email = ?
                    ,passwd = ?
                    ,age = ?
                    ,customer_type = ?
                    ,user_role = ?
                    WHERE id = ?
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1, user.getFirstName());
        ps.setString(2, user.getLastName());
        ps.setString(3, user.getEmail());
        ps.setString(4, user.getPassword());
        ps.setInt(5, user.getAge());
        ps.setInt(6, user.getCustomerType().ordinal());
        ps.setInt(7, user.getUserRole().ordinal());
        ps.setInt(8, 1);

        ps.executeUpdate();
    }

    public void delete(int id) throws SQLException {
        String sql = """
                DELETE FROM users
                WHERE id = ?
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1,id);
        ps.executeUpdate();
    }


    public User getById(int id) throws SQLException {
        String sql = """
                SELECT * FROM users
                WHERE id = ?
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1,id);
        ResultSet resultSet = ps.executeQuery();

        User user = new User();
        while (resultSet.next()){
            user.setFirstName(resultSet.getString("first_name"));
            user.setLastName(resultSet.getString("last_name"));
            user.setEmail(resultSet.getString("email"));
            user.setPassword(resultSet.getString("passwd"));
            user.setUserRole(UserRole.values()[resultSet.getInt("user_role")]);
            user.setCustomerType(CustomerType.values()[resultSet.getInt("customer_type")]);
            user.setAge(resultSet.getInt("age"));
            user.setId(resultSet.getInt("id"));
            return user;
        }

        return null;
    }

    public User getByEmail(String email) throws SQLException {
        String sql = """
                SELECT * FROM users
                WHERE email = ?
                """;

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1,email);
        ResultSet resultSet = ps.executeQuery();

        User user = new User();
        while (resultSet.next()){
            user.setFirstName(resultSet.getString("first_name"));
            user.setLastName(resultSet.getString("last_name"));
            user.setEmail(resultSet.getString("email"));
            user.setPassword(resultSet.getString("passwd"));
            user.setUserRole(UserRole.values()[resultSet.getInt("user_role")]);
            user.setCustomerType(CustomerType.values()[resultSet.getInt("customer_type")]);
            user.setAge(resultSet.getInt("age"));
            user.setId(resultSet.getInt("id"));
            return user;
        }

        return null;
    }
}
