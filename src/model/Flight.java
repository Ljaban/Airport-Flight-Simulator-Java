package model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;

public class Flight {

	private ArrayList<Airport> aerodromi;
	private HashSet<String> ids;
	private String start;
	private String end;
	private int satLet;
	private int minLet;
	private int trajanje;
	
	public Flight() {}
	
	public Flight(String start, String end, int satLet, int minLet, int trajanje, HashSet<String> ids) {
		super();
		if (ids.contains(start)) {
			this.start = start;
		} else throw new IllegalArgumentException("Aerodrom ne postoji");
		if (ids.contains(end)) {
			this.end = end;
		} else throw new IllegalArgumentException("Aerodrom ne postoji");
		setSatLet(satLet);;
		setMinLet(minLet);
		setTrajanje(trajanje);
	}

	public String getStart() {
		return start;
	}
	
	public void setStart(String start) {
		if (aerodromi.contains(start)) {
			this.start = start;
		} else {
			throw new IllegalArgumentException("Aerodrom ne postoji");
		}
	}
	
	public String getEnd() {
		return end;
	}
	
	public void setEnd(String end) {
		if (aerodromi.contains(end)) {
			this.end = end;
		} else {
			throw new IllegalArgumentException("Aerodrom ne postoji");
		}
	}
	
	public int getSatLet() {
		return satLet;
	}
	
	public void setSatLet(int satLet) {
		if (satLet >= 0 && satLet < 24) {
			this.satLet = satLet;
		} else {
			throw new IllegalArgumentException("Sati moraju da budu u opsegu 0-23");
		}
	}
	
	public int getMinLet() {
		return minLet;
	}
	
	public void setMinLet(int minLet) {
		if (minLet < 60 && minLet >= 0) { 
			this.minLet = minLet;
		} else {
			throw new IllegalArgumentException("Minuti moraju da budu u opsegu 0-59");
		}
	}
	
	public int getTrajanje() {
		return trajanje;
	}
	
	public void setTrajanje(int trajanje) {
		if (trajanje > 0) {
			this.trajanje = trajanje;
		} else {
			throw new IllegalArgumentException("Ne moze vrednost trajanja leta da bude manja ili jednaka 0");
		}
	}
	
	public String getFormatedTime() {
		return String.format("%02d:%02d", satLet, minLet);
	}
	
}
