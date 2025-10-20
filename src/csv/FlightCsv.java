package csv;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import model.Flight;

public class FlightCsv implements CSV_Reader<Flight> {
    private String filePath;
    private String delimiter;
    private HashSet<String> ids;
    private String lastErrors = null;

    public FlightCsv(String filePath, String delimiter, HashSet<String> ids) {
    	this.ids = (ids != null) ? ids : new HashSet<>();
        this.filePath = filePath;
        this.delimiter = delimiter;
    }
    
    public String getLastErrors() {
    	return lastErrors;
    }

    @Override
    public ArrayList<Flight> readAll() throws IOException {
        ArrayList<Flight> flights = new ArrayList<>();
        StringBuilder errors = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 1;

            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(delimiter);
                    for (int i = 0; i < parts.length; i++) {
                        parts[i] = parts[i].trim();
                    }

                    if (parts.length < 5) {
                        errors.append("Linija ").append(lineNum)
                              .append(": premalo kolona\n");
                    } else {
                        int h = Integer.parseInt(parts[2]);
                        int m = Integer.parseInt(parts[3]);
                        int tr = Integer.parseInt(parts[4]);

                        Flight flight = new Flight(parts[0], parts[1], h, m, tr, ids);
                        flights.add(flight);
                    }

                } catch (NumberFormatException e) {
                    errors.append("Linija ").append(lineNum)
                          .append(": Neispravan broj (" + line + ")\n");
                } catch (Exception e) {
                    errors.append("Linija ").append(lineNum)
                          .append(": Greška pri obradi - ")
                          .append(e.getMessage()).append("\n");
                }

                lineNum++;
            }
        }

        if (errors.length() > 0) {
            lastErrors = errors.toString();
        } else {
            lastErrors = null;
        }

        return flights;
    }

}
