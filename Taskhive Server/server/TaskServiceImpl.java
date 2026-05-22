package server;

import java.sql.*;
import taskhive.*;

public class TaskServiceImpl extends TaskServicePOA {

    private final String DB_URL = "jdbc:mysql://localhost:3306/task_management";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "root";

    @Override
    public long createTask(String title, String description, String status, long userId, long priority) {
        long generatedId = -1;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            String sql = "INSERT INTO tasks (title, description, status, user_id, priority) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, title);
            stmt.setString(2, description);
            stmt.setString(3, status);
            stmt.setLong(4, userId);
            stmt.setLong(5, priority);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                generatedId = rs.getLong(1);
            }

            conn.close();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return generatedId;
    }

    @Override
    public Task getTask(long id) {
        Task task = new Task();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            String sql = "SELECT * FROM tasks WHERE tid = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                task.id = rs.getLong("tid");
                task.title = rs.getString("title");
                task.description = rs.getString("description");
                task.status = rs.getString("status");
                task.assignedUserId = rs.getLong("user_id");
                task.priority = rs.getLong("priority");
            }

            conn.close();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return task;
    }

    @Override
    public Task[] getAllTasks(long userId) {
        Task[] tasksArray = new Task[0];
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            String sql = "SELECT COUNT(*) AS total FROM tasks WHERE user_id = ?";
            PreparedStatement stmtCount = conn.prepareStatement(sql);
            stmtCount.setLong(1, userId);
            ResultSet rsCount = stmtCount.executeQuery();
            int size = 0;
            if (rsCount.next()) size = rsCount.getInt("total");

            tasksArray = new Task[size];

            String sqlFetch = "SELECT * FROM tasks WHERE user_id = ? ORDER BY priority";
            PreparedStatement stmt = conn.prepareStatement(sqlFetch);
            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();

            int i = 0;
            while (rs.next()) {
                Task t = new Task();
                t.id = rs.getLong("tid");
                t.title = rs.getString("title");
                t.description = rs.getString("description");
                t.status = rs.getString("status");
                t.assignedUserId = rs.getLong("user_id");
                t.priority = rs.getLong("priority");
                tasksArray[i++] = t;
            }

            conn.close();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }

        return tasksArray; // CORBA sequence is just Task[]
    }


    @Override
    public void updateTask(Task task) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            String sql = "UPDATE tasks SET title = ?, description = ?, status = ?, priority = ? WHERE tid = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, task.title);
            stmt.setString(2, task.description);
            stmt.setString(3, task.status);
            stmt.setLong(4, task.priority);
            stmt.setLong(5, task.id);
            stmt.executeUpdate();

            conn.close();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteTask(long id) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            String sql = "DELETE FROM tasks WHERE tid = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            stmt.executeUpdate();

            conn.close();
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
}
