package gui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import model.Airport;

public class AirportListWindow extends Frame {

    public AirportListWindow(ArrayList<Airport> aerodromi) {
        setBounds(700, 200, 600, 400);
        setResizable(true);
        setTitle("Prikaz aerodroma");

        add(new AirportsCanvas(aerodromi));

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setVisible(true);
    }
}
