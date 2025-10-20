package gui;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.ArrayList;
import java.util.HashSet;

import model.Airport;
import model.Flight;
import niti.SessionTimer;

public class AirportWindow extends Frame {

	private SessionTimer timer;
	private Panel unosAerodrom = new Panel();
	private TextField insertName = new TextField(10);
	private TextField insertId = new TextField(10);
	private TextField insertX = new TextField(10);
	private TextField insertY = new TextField(10);
	private Button submit = new Button("Submit");
	private Button prikaz = new Button("Prikaz aerodroma");
	private Button prev = new Button("Prev");
	private HashSet<String> airportsIds;
	private ArrayList<Airport> aerodromi;
	private ArrayList<Flight> letovi;
	
	public void populateWindow() {
		
		Panel content = new Panel(new GridLayout(0, 1, 0, 5));
		Panel userPanel = new Panel();
		userPanel.setBackground(Color.LIGHT_GRAY);
		userPanel.add(new Label("Unesite ime aerodroma"));
		userPanel.add(insertName);
		content.add(userPanel);
		
		Panel idPanel = new Panel();
		idPanel.setBackground(Color.YELLOW);
		idPanel.add(new Label("Unesite ID aerodroma"));
		idPanel.add(insertId);
		content.add(idPanel);
		
		Panel xPanel = new Panel();
		xPanel.setBackground(Color.ORANGE);
		xPanel.add(new Label("Unesite koordinatu X"));
		xPanel.add(insertX);
		content.add(xPanel);
		
		Panel yPanel = new Panel();
		yPanel.setBackground(Color.RED);
		yPanel.add(new Label("Unesite koordinatu Y"));
		yPanel.add(insertY);
		content.add(yPanel);
		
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
				String name = insertName.getText();
				String id = insertId.getText();
				int x = Integer.parseInt(insertX.getText());
				int y = Integer.parseInt(insertY.getText());
				
				Airport aer = new Airport(name, id, x, y);
				if (!airportsIds.contains(aer.getId())) {
					airportsIds.add(aer.getId());
					aerodromi.add(aer);
					errorLabel.setText("");
				} else {
					errorLabel.setText("Aerodrom sa datim ID vec postoji");
				}

			} catch (NumberFormatException ex) {
				errorLabel.setText("Koordinate moraju biti samo brojevi!");
			} catch (IllegalArgumentException ex) {
				errorLabel.setText("Greska" + ex.getMessage());
			}
		});
		
		prev.addActionListener(e -> {
			new MainWindow(aerodromi, airportsIds, letovi, timer);
			dispose();
		});
		
		prikaz.addActionListener(e ->{
			new AirportListWindow(aerodromi);
		});
		
	}
	
	public AirportWindow(HashSet<String> ids, ArrayList<Airport> lista, ArrayList<Flight> letovi, SessionTimer timer) {
		this.timer = timer;
		this.airportsIds = (ids != null) ? ids : new HashSet<>();
		this.letovi = (letovi != null) ? letovi : new ArrayList<>();
        this.aerodromi = (lista != null) ? lista : new ArrayList<>();
		setBounds(700, 200, 500, 400);
		setResizable(true);
		setTitle("Airports");
		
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
