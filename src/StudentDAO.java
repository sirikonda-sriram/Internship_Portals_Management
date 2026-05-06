import java.sql.*;
import java.util.Vector;

public class StudentDAO {

    public int getOrCreateStudent(String name, String email) throws Exception {

        Connection con = DBConnection.getConnection();

        // 🔴 STEP 1: CHECK IF EXISTS
        String check = "SELECT id FROM students WHERE email=?";
        PreparedStatement ps = con.prepareStatement(check);
        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt("id"); // already exists
        }

        // 🔴 STEP 2: INSERT ONLY IF NOT EXISTS
        String insert = "INSERT INTO students(name, email) VALUES (?, ?)";
        PreparedStatement ps2 = con.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS);

        ps2.setString(1, name);
        ps2.setString(2, email);

        ps2.executeUpdate();

        ResultSet rs2 = ps2.getGeneratedKeys();

        if (rs2.next()) {
            return rs2.getInt(1);
        }

        throw new Exception("Student insert failed");
    }
    public void createStudentProfile(String name, String email, double cgpa, String skill, int exp) throws Exception {

        Connection con = DBConnection.getConnection();

        String check = "SELECT id FROM students WHERE email=?";
        PreparedStatement ps = con.prepareStatement(check);
        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return; // already exists → avoid duplicate
        }

        String query = "INSERT INTO students(name, email, cgpa, skill, experience) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps2 = con.prepareStatement(query);

        ps2.setString(1, name);
        ps2.setString(2, email);
        ps2.setDouble(3, cgpa);
        ps2.setString(4, skill);
        ps2.setInt(5, exp);

        ps2.executeUpdate();
    }
    public Vector<Object> getStudentProfile(String email) throws Exception {

        Connection con = DBConnection.getConnection();

        String query = "SELECT name, cgpa, skill, experience FROM students WHERE email=?";

        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Vector<Object> data = new Vector<>();
            data.add(rs.getString("name"));
            data.add(rs.getDouble("cgpa"));
            data.add(rs.getString("skill"));
            data.add(rs.getInt("experience"));
            return data;
        }

        return null;
    }
    public void updateStudentProfile(String email, double cgpa, String skill, int exp) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "UPDATE students SET cgpa=?, skill=?, experience=? WHERE email=?"
        );

        ps.setDouble(1, cgpa);
        ps.setString(2, skill);
        ps.setInt(3, exp);
        ps.setString(4, email);

        ps.executeUpdate();
    }
}