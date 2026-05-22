package server;

import java.sql.*;
import taskhive.*;
import java.util.HashMap;
import java.util.Map;

public class UserServiceImpl extends UserServicePOA {

    private final String DB_URL = "jdbc:mysql://localhost:3306/task_management";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "root";

    // Active users storage
    private static Map<Integer, User> activeUsers = new HashMap<>();

    @Override
    public User registerUser(String email, String password) {
        User user = new User();
        user.id = -1; // default: failure
        user.username = "";
        user.email = "";
        user.password = "";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            // 1. Check if email exists
            String checkSql = "SELECT uid FROM users WHERE email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // Email already exists
                conn.close();
                return user;
            }
            
            String username = email.substring(0, email.indexOf("@"));

            // 2. Insert new user
            String insertSql = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";
            PreparedStatement insertStmt =
                    conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            insertStmt.setString(3, email);
            insertStmt.executeUpdate();

            ResultSet keys = insertStmt.getGeneratedKeys();
            if (keys.next()) {
                user.id = keys.getLong(1);
                user.username = username;
                user.password = password;
                user.email = email;
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
            
        System.out.println("New user registered: " + user.username);

        return user;
    }


    @Override
    public User loginUser(String username, String password) {
        User user = new User();

        // CORBA safety: initialize everything
        user.id = -1;
        user.username = "";
        user.password = "";
        user.email = "";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            // 1. Check username
            String sql = "SELECT uid, password, email FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                // Username does not exist
                conn.close();
                user.id = -1;
                return user;
            }

            String dbPassword = rs.getString("password");
            long uid = rs.getLong("uid");

            // 2. Check password
            if (!dbPassword.equals(password)) {
                conn.close();
                user.id = -2; // wrong password
                return user;
            }

            // 3. Success
            user.id = uid;
            user.username = username;
            user.password = dbPassword;
            user.email = rs.getString("email");

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        activeUsers.put((int)user.id, user);

        System.out.println(user.username + " logged in.");
        System.out.println("Active users: " + activeUsers.size());
        return user;
    }

    @Override
    public void logout(int userId) {

        User removed = activeUsers.remove(userId);

        if (removed != null) {
            System.out.println(removed.username + " logged out.");
        }

        System.out.println("Active users: " + activeUsers.size());
    }

    @Override
    public int getActiveUserCount() {
        return activeUsers.size();
    }

    @Override
    public User[] getActiveUsers() {
        return activeUsers.values().toArray(new User[0]);
    }

}
