import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {

        Path path = Path.of("vypovedi_svedku.txt");
        try {
            // read vypovedi
            BufferedReader br = Files.newBufferedReader(path);

            // connect to db
            Connection conn = DriverManager.getConnection("jdbc:mysql://127.0.0.1/detektivnipripad", "root", "");

            // create vypovedi table
            PreparedStatement ps = conn.prepareStatement(createQuery);
            ps.executeUpdate();

            // read vypovedi and enter them into db
            while (br.ready()) {
                String nazev = br.readLine();
                String vypoved = br.readLine();
                br.readLine();
                System.out.println(nazev, vypoved);
            }






        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }

    public static String createQuery = "CREATE table vypovedi (\n" +
            "    id int auto_increment primary key,\n" +
            "    jmenoSvedka VARCHAR(50),\n" +
            "    vypoved TEXT\n" +
            ");";
}