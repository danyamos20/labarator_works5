import java.sql.*;

public class Main {
    static final String URL =
            "jdbc:postgresql://localhost:5432/testdb";

    static final String USER = "postgres";
    static final String PASSWORD = "1234";

    public static void main(String[] args) {

        try (Connection connection =
                     DriverManager.getConnection(URL, USER, PASSWORD)) {

            Class.forName("org.postgresql.Driver");
            System.out.println("Підключення успішне!\n");

            // СТВОРЕННЯ ТАБЛИЦЬ
            try (Statement stCreate = connection.createStatement()) {
                stCreate.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS drivers (
                            id SERIAL PRIMARY KEY,
                            name VARCHAR(100) NOT NULL,
                            category VARCHAR(10)
                        )
                        """);
                stCreate.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS cars (
                            id SERIAL PRIMARY KEY,
                            model VARCHAR(100) NOT NULL,
                            driver_id INT REFERENCES drivers(id)
                        )
                        """);
                System.out.println("Таблиці створені (або вже існують)");
            }

            // ОЧИЩЕННЯ СТАРИХ ДАНИХ
            try (Statement stClean = connection.createStatement()) {
                stClean.executeUpdate("DELETE FROM cars");
                stClean.executeUpdate("DELETE FROM drivers");
                System.out.println("Старі дані очищені");
            }

            // ДОДАВАННЯ ВОДІЇВ (з отриманням згенерованих ID)
            System.out.println("\nДодавання водіїв:");

            int id1, id2, id3;

            try (PreparedStatement ps =
                         connection.prepareStatement(
                                 "INSERT INTO drivers(name, category) VALUES (?, ?)",
                                 PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, "Іван Петренко");
                ps.setString(2, "B");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    id1 = keys.getInt(1);
                }
                System.out.println("  id=" + id1 + " Іван Петренко (B)");

                ps.setString(1, "Олена Ковальчук");
                ps.setString(2, "C");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    id2 = keys.getInt(1);
                }
                System.out.println("  id=" + id2 + " Олена Ковальчук (C)");

                ps.setString(1, "Дмитро Шевченко");
                ps.setString(2, "A");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    id3 = keys.getInt(1);
                }
                System.out.println("  id=" + id3 + " Дмитро Шевченко (A)");
            }

            // ДОДАВАННЯ МАШИН
            System.out.println("\nДодавання машин:");

            try (PreparedStatement ps =
                         connection.prepareStatement(
                                 "INSERT INTO cars(model, driver_id) VALUES (?, ?)")) {

                ps.setString(1, "Toyota Corolla");
                ps.setInt(2, id1);
                ps.executeUpdate();
                System.out.println("  Toyota Corolla -> driver id=" + id1);

                ps.setString(1, "Honda Civic");
                ps.setInt(2, id2);
                ps.executeUpdate();
                System.out.println("  Honda Civic -> driver id=" + id2);

                ps.setString(1, "BMW X5");
                ps.setInt(2, id2);
                ps.executeUpdate();
                System.out.println("  BMW X5 -> driver id=" + id2);

                ps.setString(1, "Ford Focus");
                ps.setNull(2, Types.INTEGER);
                ps.executeUpdate();
                System.out.println("  Ford Focus -> driver id=NULL");
            }

            System.out.println("\nДані додані!\n");

            // 1 ЗВИЧАЙНИЙ SELECT
            System.out.println("=== 1. ЗВИЧАЙНИЙ SELECT: drivers ===");
            String select1 = "SELECT * FROM drivers";

            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(select1)) {

                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id") + " " +
                                    rs.getString("name") + " " +
                                    rs.getString("category")
                    );
                }
            }


            // 2 ЗВИЧАЙНИЙ SELECT
            System.out.println("\n=== 2. ЗВИЧАЙНИЙ SELECT: cars ===");
            String select2 = "SELECT * FROM cars";

            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(select2)) {

                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id") + " " +
                                    rs.getString("model") + " " +
                                    rs.getObject("driver_id")
                    );
                }
            }


            // 1 SELECT JOIN
            System.out.println("\n=== 3. SELECT / JOIN (INNER JOIN) ===");
            String join1 = """
                    SELECT drivers.name, cars.model
                    FROM drivers
                    INNER JOIN cars
                    ON drivers.id = cars.driver_id
                    """;

            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(join1)) {

                while (rs.next()) {
                    System.out.println(
                            rs.getString("name") +
                                    " -> " +
                                    rs.getString("model")
                    );
                }
            }


            // 2 SELECT JOIN
            System.out.println("\n=== 4. SELECT / JOIN (LEFT JOIN) ===");
            String join2 = """
                    SELECT drivers.id, drivers.name, cars.model
                    FROM drivers
                    LEFT JOIN cars
                    ON drivers.id = cars.driver_id
                    """;

            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(join2)) {

                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id") + " " +
                                    rs.getString("name") + " " +
                                    rs.getString("model")
                    );
                }
            }

        } catch (ClassNotFoundException e) {
            System.out.println("JDBC драйвер не знайдено: " + e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
