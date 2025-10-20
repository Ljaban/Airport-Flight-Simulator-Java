package model;

import java.awt.*;

import gui.SimulationWindow;

public class Plane {
    private Airport start;
    private Airport end;
    private double progress;
    private Color color;
    private boolean finished;
    private int trajanje;
    private double delta;
    private boolean started = false;
    private SimulationWindow parent;
    
    public Plane(Airport start, Airport end, Color color, int trajanje, SimulationWindow parent) {
        this.start = start;
        this.end = end;
        this.color = color;
        this.trajanje = trajanje;
        this.progress = 0.0;
        this.finished = false;
        this.parent = parent;
        this.delta = 2.0 / trajanje;
    }

    public void updateProgress(double dt) {
        if (!started || finished) return;

        if (parent.isPaused()) return;

        double trajanjeSekunde = trajanje * 60.0;
        double SIM_SPEED = 600.0;

        progress += (dt * SIM_SPEED) / trajanjeSekunde;

        if (progress >= 1.0) {
            progress = 1.0;
            finished = true;
        }
    }

    public boolean isFinished() {
        return finished;
    }

    public void draw(Graphics g, int centerX, int centerY, double cellSize) {
        int x1 = (int) (centerX + start.getX() * cellSize);
        int y1 = (int) (centerY - start.getY() * cellSize);
        int x2 = (int) (centerX + end.getX() * cellSize);
        int y2 = (int) (centerY - end.getY() * cellSize);
        int x = (int) (x1 + progress * (x2 - x1));
        int y = (int) (y1 + progress * (y2 - y1));

        g.setColor(color);
        g.fillOval(x - 5, y - 5, 10, 10);
    }

    public void reset() {
        progress = 0.0;
        finished = false;
        started = false;
    }

    public Airport getStart() {
        return start;
    }

    public Airport getEnd() {
        return end;
    }


    public boolean isStarted() {
        return started;
    }

    public void startFlight() {
        started = true;
    }
}
