package csv;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import model.Airport;

public class AirportCsv implements CSV_Reader<Airport> {
	private String filePath;
    private String delimiter;
    private HashSet<String> ids;
    private String lastErrors = null;

    public String getLastErrors() {
        return lastErrors;
    }
    
    
    public AirportCsv(String filePath, String delimiter, HashSet<String> ids) {
    	this.ids = (ids != null) ? ids : new HashSet<>();
        this.filePath = filePath;
        this.delimiter = delimiter;
    }
    
    
    public HashSet<String> getIds() {
    	return ids;
    }
    
    @Override
    public ArrayList<Airport> readAll() throws IOException {
        ArrayList<Airport> airports = new ArrayList<>();
        StringBuilder errors = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNum = 1;

            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    for (int i = 0; i < parts.length; i++) {
                        parts[i] = parts[i].trim();
                    }

                    if (parts.length < 4) {
                        errors.append("Linija ").append(lineNum)
                              .append(": premalo kolona\n");
                    } else {
                        int x = Integer.parseInt(parts[2]);
                        int y = Integer.parseInt(parts[3]);
                        Airport airport = new Airport(parts[0], parts[1], x, y);

                        if (!ids.contains(airport.getId())) {
                            airports.add(airport);
                            ids.add(airport.getId());
                        } else {
                            errors.append("Linija ").append(lineNum)
                                  .append(": ID već postoji (")
                                  .append(airport.getId()).append(")\n");
                        }
                    }

                } catch (NumberFormatException e) {
                    errors.append("Linija ").append(lineNum)
                          .append(": Neispravan broj (").append(line).append(")\n");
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

        return airports;
    }

}

