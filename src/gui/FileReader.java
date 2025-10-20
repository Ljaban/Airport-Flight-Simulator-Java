package gui;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.awt.FlowLayout;

import csv.AirportCsv;
import csv.FlightCsv;
import model.Airport;
import model.Flight;
import niti.SessionTimer;

public class FileReader extends Frame {

	private ArrayList<Airport> aerodromi;
	private ArrayList<Flight> letovi;
	private HashSet<String> ids;
	private TextField airTextField = new TextField(40);
	private TextField flightTextField = new TextField(40);
	private SessionTimer timer;
	
	public void populateWindow() {
		Label aerLabel = new Label("Unesite naziv fajla za citanje aerodroma: ");
	    Label letLabel = new Label("Unesite naziv fajla za citanje letova: ");
	    Label errorLabel = new Label("");
	    errorLabel.setForeground(Color.RED);
	    errorLabel.setFont(new Font("Dialog", Font.BOLD, 14));

	    Panel userPanel = new Panel();
	    userPanel.add(aerLabel);
	    userPanel.add(airTextField);
	    Button submitAer = new Button("Submit");
	    userPanel.add(submitAer);

	    Panel flightPanel = new Panel();
	    flightPanel.add(letLabel);
	    flightPanel.add(flightTextField);
	    Button submitFl = new Button("Submit");
	    flightPanel.add(submitFl);
	    Panel bottomPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 20, 5));

	    Button prevButton = new Button("Prev");
	    errorLabel.setForeground(Color.RED);
	    errorLabel.setFont(new Font("Dialog", Font.BOLD, 14));
	    Label countdownLabel = new Label();
	    timer.addLabel(countdownLabel);

	    bottomPanel.add(countdownLabel);
	    bottomPanel.add(prevButton);
	    bottomPanel.add(errorLabel);

	    add(bottomPanel, BorderLayout.SOUTH);

	    setLayout(new BorderLayout());
	    add(userPanel, BorderLayout.NORTH);
	    add(flightPanel, BorderLayout.CENTER);
	    add(bottomPanel, BorderLayout.SOUTH);
	    
	    submitAer.addActionListener(e -> {
	        try {
	            String filepath = airTextField.getText();
	            String delimiter = ",";
	            AirportCsv aCsv = new AirportCsv(filepath, delimiter, ids);
	            aerodromi = aCsv.readAll();

	            if (aCsv.getLastErrors() != null) {
	                errorLabel.setText(aCsv.getLastErrors());
	                errorLabel.getParent().validate();
	            } else {
	                errorLabel.setText("Učitavanje uspešno!");
	                errorLabel.getParent().validate();
	            }

	        } catch (IOException ex) {
	            errorLabel.setText("Fajl ne postoji!");
	            errorLabel.getParent().validate();
	        }
	    });


	    submitFl.addActionListener(e -> {
	        try {
	            String filepath = flightTextField.getText();
	            String delimiter = ",";
	            FlightCsv flCsv = new FlightCsv(filepath, delimiter, ids);
	            letovi = flCsv.readAll();

	            if (flCsv.getLastErrors() != null) {
	                errorLabel.setText(flCsv.getLastErrors());
		            errorLabel.getParent().validate();
	            } else {
	                errorLabel.setText("Učitavanje letova uspešno!");
		            errorLabel.getParent().validate();
	            }

	        } catch (IOException ex) {
	            errorLabel.setText("Fajl ne postoji!");
	            errorLabel.getParent().validate();
	        }
	    });
	    
	    prevButton.addActionListener(e-> {
	    	dispose();
	    	new MainMainWindow(aerodromi, letovi, ids, timer);
	    });
	}

	public FileReader(ArrayList<Airport> aer, ArrayList<Flight> let, HashSet<String> ids, SessionTimer timer) {
		this.timer = timer;
		this.aerodromi = (aer != null) ? aer : new ArrayList<>();
		this.letovi = (let != null) ? let : new ArrayList<>();
		this.ids = (ids != null) ? ids : new HashSet<>();
		
		
		setBounds(700, 200, 700, 600);
		setResizable(true);
		setTitle("Reader");
		setBackground(Color.LIGHT_GRAY);
		setLayout(new BorderLayout());
		
		populateWindow();
		
		
		addWindowListener(new WindowAdapter() {
		    public void windowClosing(WindowEvent e) {
		        dispose();
		        System.exit(0);
		    }
		});
		
		setVisible(true);
	}
}
