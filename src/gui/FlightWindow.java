package gui;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

import model.Airport;
import model.Flight;
import niti.SessionTimer;

public class FlightWindow extends Frame {

	private HashSet<String> idAerodromi;
	private ArrayList<Airport> aerodromi;
	private SessionTimer timer;
	private ArrayList<Flight> letovi = new ArrayList<>();
	private TextField insertStart = new TextField(10);
	private TextField insertEnd = new TextField(10);
	private TextField hour = new TextField(2);
	private TextField min = new TextField(2);
	private TextField insertTr = new TextField(10);
	private Button prev = new Button("Prev");
	private Button submit = new Button("Submit");
	private Button prikaz = new Button("Prikaz letova");
	
	public void populateWindow() {
		Panel content = new Panel(new GridLayout(0, 1, 0, 5));
		Panel startPanel = new Panel();
		
		startPanel.setBackground(Color.LIGHT_GRAY);
		startPanel.add(new Label("Unesite ID pocetng aerodroma:"));
		startPanel.add(insertStart);
		content.add(startPanel);
		
		Panel endPanel = new Panel();
		endPanel.setBackground(Color.YELLOW);
		endPanel.add(new Label("Unesite ID odredisnog aerodroma:"));
		endPanel.add(insertEnd);
		content.add(endPanel);
		
		Panel timerPanel = new Panel();
		timerPanel.setBackground(Color.ORANGE);
		timerPanel.add(new Label("Unesite pocetak leta (format sat:minuti):"));
		timerPanel.add(hour);
		timerPanel.add(min);
		content.add(timerPanel);
		
		Panel trPanel = new Panel();
		trPanel.setBackground(Color.RED);
		trPanel.add(new Label("Unesite trajanje leta"));
		trPanel.add(insertTr);
		content.add(trPanel);
		
		Panel panelButton = new Panel(new GridLayout(1, 3));
		panelButton.setBackground(Color.BLACK);
		Panel left = new Panel(new FlowLayout(FlowLayout.LEFT));
		left.add(prev);
		Panel center = new Panel(new FlowLayout(FlowLayout.CENTER));
		center.add(submit);
		Panel right = new Panel(new FlowLayout(FlowLayout.RIGHT));
		right.add(prikaz);
		panelButton.add(left);
		panelButton.add(center);
		panelButton.add(right);
		content.add(panelButton);
		
		Label errorLabel = new Label("", Label.CENTER);
		errorLabel.setBackground(Color.GRAY);
		errorLabel.setFont(new Font("Dialog", Font.BOLD, 20));
		content.add(errorLabel);
		
		add(content, BorderLayout.CENTER);
		
		submit.addActionListener(e -> {
			try {
				String startString = insertStart.getText();
				String endString = insertEnd.getText();
				int hours = Integer.parseInt(hour.getText());
				int mins = Integer.parseInt(min.getText());
				int trajanje = Integer.parseInt(insertTr.getText());
				
				if (!idAerodromi.contains(startString) || !(idAerodromi.contains(endString))) {
					errorLabel.setText("Ne postoji aerodrom");
				} else {
					Flight let = new Flight(startString, endString, hours, mins, trajanje, idAerodromi);
					letovi.add(let);
				}
			} catch (NumberFormatException ex) {
				errorLabel.setText("Vreme i trajanje moraju biti samo brojevi!");
			} catch (IllegalArgumentException ex) {
				errorLabel.setText("Greska" + ex.getMessage());
			}
		});
		
		prev.addActionListener(e -> {
			new MainWindow(aerodromi, idAerodromi, letovi, timer);
			dispose();
		});
		
		prikaz.addActionListener(e -> {
			new FlightListWindow(letovi);
		});
	}
	
	public FlightWindow(HashSet<String> ids, ArrayList<Airport> aerodromi, ArrayList<Flight> letovi, SessionTimer timer) {
		this.timer = timer;
		this.letovi = (letovi != null) ? letovi : new ArrayList<>();
		this.idAerodromi = (ids != null) ? ids : new HashSet<>();
		this.aerodromi = (aerodromi != null) ? aerodromi : new ArrayList<>();
		setBounds(700, 200, 500, 400);
		setResizable(true);
		setTitle("Flights");
		
		populateWindow();
		
		setVisible(true);
		addWindowListener(new WindowAdapter() {
		    public void windowClosing(WindowEvent e) {
		        dispose();
		        System.exit(0);
		    }
		});

	}

}
