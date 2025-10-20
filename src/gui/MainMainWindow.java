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
import java.io.CharArrayReader;
import java.util.ArrayList;
import java.util.HashSet;

import model.Airport;
import model.Flight;
import niti.SessionTimer;

public class MainMainWindow extends Frame {

	private ArrayList<Airport> airports;
	private HashSet<String> airportIds;
	private ArrayList<Flight> flights;
	private SessionTimer timer;
	
	public MainMainWindow (ArrayList<Airport> aerodromi, ArrayList<Flight> letovi, HashSet<String> ids, SessionTimer timer) {
		this.airports = (aerodromi != null) ? aerodromi : new ArrayList<>();
		this.airportIds = (ids != null) ? ids : new HashSet<>();
		this.flights = (letovi != null) ? letovi : new ArrayList<>();
		setBounds(700, 200, 500, 400);
		setBackground(Color.LIGHT_GRAY);
		setResizable(true);
		setTitle("Main");
		setLayout(new BorderLayout());

        Panel centerPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 20, 20));
		
		Button unosButton = new Button("Unesite letove i aerodrome rucno");
		Button citajButton = new Button("Ucitajte podatke iz fajla");
		
		centerPanel.add(unosButton);
		centerPanel.add(citajButton);
		Label countdownLabel = new Label("Preostalo vreme: 60 s");
		add(countdownLabel, BorderLayout.SOUTH);
		add(centerPanel, BorderLayout.CENTER);
		
		unosButton.addActionListener(e -> {
			dispose();
			new MainWindow(aerodromi, ids, letovi, timer);
		});
		
		citajButton.addActionListener(e -> {
			dispose();
			new FileReader(aerodromi, letovi, ids, timer);
		});
		
		
		addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                boolean imaVidljivih = false;
                for (Frame f : Frame.getFrames()) {
                    if (f.isVisible()) {
                        imaVidljivih = true;
                        break;
                    }
                }

                if (!imaVidljivih) {
                    timer.stopRunning();
                    System.exit(0);
                }
            }
        });

		countdownLabel = new Label("Preostalo vreme: 60 s");
		timer.addLabel(countdownLabel);
		add(countdownLabel, BorderLayout.SOUTH);

		setVisible(true);
	}
	
	public static void main(String[] args) {
	    SessionTimer timer = new SessionTimer();
	    timer.start();

	    new MainMainWindow(null, null, null, timer);
	}

}
