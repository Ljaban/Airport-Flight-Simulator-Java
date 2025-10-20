package model;

import java.util.Scanner;

public class Airport{

	private String name;
	private String id;
	private int x;
	private int y;
	
	public Airport() {
		
	}
	
	public Airport(String name, String id, int x, int y){
		super();
		this.name = name;
		setId(id);
		setX(x);
		setY(y);
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		if (id != null && id.matches("[A-Z]{3}")) {
			this.id = id;
		} else {
			throw new IllegalArgumentException("ID mora da sadrzi tacno 3 velika slova");
		}
	}

	public int getX() {
		return x;
	}

	public void setX(int x) {
		if (x >= -90 && x <= 90) {
			this.x = x;
		} else {
			throw new IllegalArgumentException("X mora biti u opsegu od -90 do 90");
		}
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		if (y >= -90 && y <= 90) {
			this.y = y;
		} else {
			throw new IllegalArgumentException("Y mora biti u opsegu od -90 do 90");
		}
	}

}
