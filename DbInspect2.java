import java.sql.*;
public class DbInspect2 {
  public static void main(String[] args) throws Exception {
    String url = "jdbc:postgresql://localhost:5432/prados_country";
    try (Connection c = DriverManager.getConnection(url, "postgres", "Juan_2007.")) {
      String sql = "select table_name, column_name, data_type from information_schema.columns where table_schema='public' and (column_name ilike '%payload%' or column_name ilike '%id_externo%' or column_name ilike '%tipo_evento%' or column_name ilike '%intencion%' or column_name ilike '%remitente%') order by table_name, ordinal_position";
      try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
        while (rs.next()) System.out.println(rs.getString(1)+"|"+rs.getString(2)+"|"+rs.getString(3));
      }
    }
  }
}
