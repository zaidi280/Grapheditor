package logger;




import app.DBConnection;

import java.sql.*;



public class DatabaseLogger implements ILogStrategy {

    @Override

    public void log(String msg) {

        try {

            PreparedStatement ps = DBConnection.getInstance().getConnection().prepareStatement("INSERT INTO actions (action) VALUES (?)");

            ps.setString(1, msg);

            ps.executeUpdate();

        } catch (SQLException e) {

            e.printStackTrace();

        }

    }

}
