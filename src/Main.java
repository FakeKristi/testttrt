import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

public class Main {
    public static void main(String[] args) {

        Path path = Path.of("vypovedi_svedku.txt");
        try {

            // connect to db
            Connection conn = DriverManager.getConnection("jdbc:mysql://127.0.0.1/detektivnipripad", "root", "");

            // create vypovedi table
            PreparedStatement ps_create_table = conn.prepareStatement(createQuery);
            ps_create_table.executeUpdate();

            // read vypovedi
            BufferedReader br_vypovedi = Files.newBufferedReader(path);

            // read vypovedi and enter them into db
            PreparedStatement ps_fill_table = conn.prepareStatement(fillQuery);
            while (br_vypovedi.ready()) {
                String nazev = br_vypovedi.readLine();
                String vypoved = br_vypovedi.readLine();
                br_vypovedi.readLine();
                ps_fill_table.setString(1, nazev);
                ps_fill_table.setString(2, vypoved);
                ps_fill_table.executeUpdate();
            }

            PreparedStatement ps_create_gps = conn.prepareStatement(createGps);
            ps_create_gps.executeUpdate();

            Path gps = Path.of("gps_logy.csv");
            // read vypovedi
            BufferedReader br_gps = Files.newBufferedReader(gps);

            // read vypovedi and enter them into db
            PreparedStatement ps_fill_gps = conn.prepareStatement(insertGps);
            if (br_gps.ready()) {
                br_gps.readLine();
            }
            while (br_gps.ready()) {
                String text = br_gps.readLine();
                String[] argstext = text.split(",");

                ps_fill_gps.setInt(1, Integer.parseInt(argstext[0]));
                ps_fill_gps.setDate(2, Date.valueOf(argstext[1]));
                ps_fill_gps.setTime(3, Time.valueOf(argstext[2]));
                ps_fill_gps.setString(4, argstext[3]+","+argstext[4]);
                ps_fill_gps.executeUpdate();
            }

            PreparedStatement ps_vcas = conn.prepareStatement(podezreleVCas);
            ResultSet rs = ps_vcas.executeQuery();

            while (rs.next()) {
                System.out.print(rs.getString(1)+" ");
                System.out.println(rs.getString(2));
            }

            PreparedStatement ps_alibi = conn.prepareStatement("SELECT Jmeno, Prijmeni from podezreli where Alibi = 'Nemá doložené alibi'");
            ResultSet rs_al = ps_alibi.executeQuery();

            System.out.println();
            while (rs_al.next()) {
                System.out.print(rs.getString(1)+" ");
                System.out.println(rs.getString(2));
            }

            //posledni vec nefunguje






        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


//        obět: známý podnikatel
//        místo: park před restaurací bašta, oc Nakupuj bez zábran
//        gps: 50.0755N, 14.4378E
//        čas: 22:00-23:00 10.03.2026

    }

    public static String podezreleVCas = "SELECT Jmeno, Prijmeni from gpsLog join podezreli on gpsLog.PodezrelyID = podezreli.Id_podezrely where Cas between '22:00:00' and '23:00:00' and Datum ='2026-03-10'";
    public static String createGps = "CREATE table gpsLog (\n" +
            "    PodezrelyID int,\n" +
            "    Datum date,\n" +
            "    Cas time,\n" +
            "    Souradnice varchar(50)\n" +
            ");";

    public static String insertGps = "INSERT INTO gpsLog (PodezrelyID, Datum, Cas, Souradnice) VALUES (?,?,?,?);";

    public static String fillQuery = "insert into vypovedi (jmenoSvedka, vypoved) values (?, ?);";

    public static String createQuery = "CREATE table vypovedi (\n" +
            "    id int auto_increment primary key,\n" +
            "    jmenoSvedka VARCHAR(50),\n" +
            "    vypoved TEXT\n" +
            ");";
}