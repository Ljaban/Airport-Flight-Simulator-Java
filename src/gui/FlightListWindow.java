package gui;

import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

import model.Flight;

public class FlightListWindow extends Frame {

    public FlightListWindow(ArrayList<Flight> flights) {
        setBounds(700, 200, 600, 400);
        setResizable(false);
        setTitle("Prikaz letova");

        FlightsCanvas canvas = new FlightsCanvas(flights);
        add(canvas);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setVisible(true);
    }
}
