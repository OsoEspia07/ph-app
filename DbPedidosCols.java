import java.sql.*;
public class DbPedidosCols {
  public static void main(String[] args) throws Exception {
    try (Connection c = DriverManager.getConnection("jdbc:postgresql://localhost:5432/prados_country", "postgres", "Juan_2007.")) {
      String sql = "select table_name, column_name, data_type from information_schema.columns where table_schema='public' and (table_name ilike '%pedido%' or table_name ilike '%cliente%') order by table_name, ordinal_position";
      try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
        while (rs.next()) System.out.println(rs.getString(1)+"|"+rs.getString(2)+"|"+rs.getString(3));
      }
    }
  }
}
