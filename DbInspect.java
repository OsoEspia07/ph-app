import java.sql.*;
public class DbInspect {
  public static void main(String[] args) throws Exception {
    String url = "jdbc:postgresql://localhost:5432/prados_country";
    try (Connection c = DriverManager.getConnection(url, "postgres", "Juan_2007.")) {
      String sql = "select table_name from information_schema.tables where table_schema='public' and (table_name ilike '%evento%' or table_name ilike '%event%' or table_name ilike '%n8n%') order by table_name";
      try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
        while (rs.next()) System.out.println(rs.getString(1));
      }
    }
  }
}
