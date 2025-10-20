package gui;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashSet;

import model.Airport;
import model.Flight;
import niti.SessionTimer;

public class MainWindow extends Frame {

    private ArrayList<Airport> airports;
    private ArrayList<Flight> letovi;
    private HashSet<String> airportsId;
    private SessionTimer timer;

    public MainWindow(ArrayList<Airport> airports, HashSet<String> airportsId, ArrayList<Flight> letovi, SessionTimer timer) {
    	this.timer = timer;
        this.airports = (airports != null) ? airports : new ArrayList<>();
        this.letovi = (letovi != null) ? letovi : new ArrayList<>();
        this.airportsId = (airportsId != null) ? airportsId : new HashSet<>();

        setBounds(700, 200, 500, 400);
        setResizable(false);
        setTitle("Aerodromi i letovi");
        setBackground(Color.LIGHT_GRAY);
        setLayout(new BorderLayout());

        Panel centerPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 20, 20));

        Button aerodromButton = new Button("Unos aerodroma");
        Button letoviButton = new Button("Unos letova");
        Button mainMenu = new Button("Nazad na glavni meni");
        Button mapa = new Button("Mapa aerodroma");

        mainMenu.addActionListener(e -> {
        	new MainMainWindow(airports, letovi, airportsId, timer);
        	dispose();
        });
        
        aerodromButton.addActionListener(e -> {
            new AirportWindow(airportsId, airports, letovi, timer);
            dispose();
        });

        letoviButton.addActionListener(e -> {
            new FlightWindow(airportsId, airports, letovi, timer);
            dispose();
        });
        
        mapa.addActionListener(e -> {
        	new MapWindow(airports, letovi, airportsId, timer);
        	dispose();
        });

        centerPanel.add(mainMenu);
        centerPanel.add(aerodromButton);
        centerPanel.add(letoviButton);
        centerPanel.add(mapa);

        Label countdownLabel = new Label();
        timer.addLabel(countdownLabel);
        add(countdownLabel, BorderLayout.SOUTH);
        
        add(centerPanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
		    public void windowClosing(WindowEvent e) {
		        dispose();
		        System.exit(0);
		    }
		});
        setVisible(true);
    }
}
