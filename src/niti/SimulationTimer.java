package niti;

import java.awt.Label;

public class SimulationTimer extends Thread {

	private volatile boolean running = false;
	private volatile boolean paused = false;
	private int elapsedSeconds = 0;
	private Label displayLabel;
	
	public SimulationTimer() {}
	
	public void addLabel(Label label) {
		this.displayLabel = label;
		updateLabel();
	}
	
	@Override
	public void run() {
		running = true;
		while (running) {
			try {
				if (!paused) {
					Thread.sleep(1000);
					elapsedSeconds++;
					updateLabel();
				} else {
					Thread.sleep(200);
				}
			} catch (InterruptedException e) {
				break;
			}
		}
	}
	
	private void updateLabel() {
		if (displayLabel != null) {
			int min = elapsedSeconds / 60;
			int sec = elapsedSeconds % 60;
			displayLabel.setText(String.format("Trajanje simulacije: %02d:%02d", min, sec));
		}
	}
	
	public void pauseTimer() {
		paused = true;
	}
	
	public void resumeTimer() {
		paused = false;
	}
	
	public void resetTimer() {
		elapsedSeconds = 0;
		updateLabel();
	}
	
	public void stopTimer() {
		running = false;
		interrupt();
	}
	
	public boolean isPaused() {
		return paused;
	}
	
	public int getElapsedSeconds() {
		return elapsedSeconds;
	}
}
