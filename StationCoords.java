import java.awt.geom.Point2D;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class StationCoords {
    public static Map<String, Point2D.Double> loadCoords(String csvPath) throws IOException {
        Map<String, Point2D.Double> coordMap = new HashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(csvPath));

        String header = br.readLine();
        if (header == null) {
            System.err.println("❌ CSV is empty.");
            return coordMap;
        }

        System.out.println("✅ Reading coordinate CSV: " + csvPath);
        System.out.println("Header: " + header);

        int lineCount = 0;

        String line;
        while ((line = br.readLine()) != null) {
            lineCount++;
            String[] parts = line.split(",");
            if (parts.length < 3) {
                System.err.println("⚠️ Malformed line " + lineCount + ": " + line);
                continue;
            }

            String stopId = parts[0].trim(); // GTFS Stop ID
            try {
                double lat = Double.parseDouble(parts[1]);
                double lon = Double.parseDouble(parts[2]);
                coordMap.put(stopId, new Point2D.Double(lon, lat));
            } catch (NumberFormatException e) {
                System.err.println("❌ Invalid coordinates on line " + lineCount + ": " + line);
            }
        }
        br.close();

        return coordMap;
    }
}

