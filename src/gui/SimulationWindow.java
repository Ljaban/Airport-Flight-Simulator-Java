package gui;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import model.Airport;
import model.Flight;
import model.Plane;
import niti.SessionTimer;
import niti.SimulationTimer;

public class SimulationWindow extends Frame {

    private ArrayList<Airport> airports;
    private ArrayList<Flight> flights;
    private HashSet<String> ids;
    private SessionTimer sessionTimer;
    private SimulationTimer simTimer;
    private SimulationCanvas simCanvas;
    private ScrollPane scrollPane;
    private double zoom = 1.0;
    private Label errorLabel;
    private ArrayList<Plane> activePlanes = new ArrayList<>();
    private Thread simulationThread = null;
    private volatile boolean running = false;
    private volatile boolean paused = false;
    private HashMap<String, Integer> lastDepartureTime = new HashMap<>();

    private volatile boolean blinking = false;
    private Airport selectedAirport = null;
    private Thread blinkThread = null;

    public SimulationWindow(ArrayList<Airport> airports, ArrayList<Flight> flights, HashSet<String> ids, SessionTimer sessionTimer) {
        this.airports = (airports != null) ? airports : new ArrayList<>();
        this.flights = (flights != null) ? flights : new ArrayList<>();
        this.ids = (ids != null) ? ids : new HashSet<>();
        this.sessionTimer = sessionTimer;

        this.flights.sort((f1, f2) -> {
            if (f1.getSatLet() == f2.getSatLet())
                return Integer.compare(f1.getMinLet(), f2.getMinLet());
            return Integer.compare(f1.getSatLet(), f2.getSatLet());
        });

        for (Flight f : this.flights) {
            Airport from = findAirportById(f.getStart());
            Airport to = findAirportById(f.getEnd());
            if (from != null && to != null) {
                Plane p = new Plane(from, to, Color.BLUE, f.getTrajanje(), this);
                activePlanes.add(p);
            }
        }

        setTitle("Simulacija");
        setBounds(400, 150, 1200, 900);
        setLayout(new BorderLayout());
        setBackground(Color.LIGHT_GRAY);

        Panel topPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        Button zoomIn = new Button("+");
        Button zoomOut = new Button("-");
        zoomIn.setPreferredSize(new Dimension(40, 30));
        zoomOut.setPreferredSize(new Dimension(40, 30));
        topPanel.add(new Label("Zum:"));
        topPanel.add(zoomOut);
        topPanel.add(zoomIn);

        Label simLabel = new Label("Sim time: 00:00");
        topPanel.add(simLabel);
        add(topPanel, BorderLayout.NORTH);

        simCanvas = new SimulationCanvas();
        simCanvas.addMouseListener(simCanvas);
        scrollPane = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
        scrollPane.add(simCanvas);
        add(scrollPane, BorderLayout.CENTER);

        Panel southPanel = new Panel(new BorderLayout());
        errorLabel = new Label("");
        errorLabel.setForeground(Color.RED);
        southPanel.add(errorLabel, BorderLayout.WEST);

        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        Button startBtn = new Button("Start");
        Button pauseBtn = new Button("Pause");
        Button resetBtn = new Button("Reset");
        Button prevBtn = new Button("Prev");

        buttonPanel.add(startBtn);
        buttonPanel.add(pauseBtn);
        buttonPanel.add(resetBtn);
        buttonPanel.add(prevBtn);
        southPanel.add(buttonPanel, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        zoomIn.addActionListener(e -> changeZoom(1.2));
        zoomOut.addActionListener(e -> changeZoom(0.8));

        simTimer = new SimulationTimer();
        simTimer.addLabel(simLabel);

        startBtn.addActionListener(e -> {
        	this.sessionTimer.pauseTimer();
            try {
                if (simulationThread == null || !simulationThread.isAlive()) {
                    startSimulation();
                } else if (paused) {
                    resumeSimulation();
                }
            } catch (IllegalThreadStateException ex) {
            } catch (Exception ex) {
            }
        });

        pauseBtn.addActionListener(e -> {
            if (paused) resumeSimulation();
            else pauseSimulation();
        });

        resetBtn.addActionListener(e -> {
        	resetSimulation();
        	this.sessionTimer.resumeTimer();
        });

        prevBtn.addActionListener(e -> {
            simTimer.stopTimer();
            sessionTimer.resumeTimer();
            new MapWindow(airports, flights, ids, sessionTimer);
            dispose();
        });

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });

        setVisible(true);

        // Centriranje mape
        EventQueue.invokeLater(() -> {
            Adjustable h = scrollPane.getHAdjustable();
            Adjustable v = scrollPane.getVAdjustable();
            if (h != null)
                h.setValue(h.getMaximum() / 2 - h.getVisibleAmount() / 2);
            if (v != null)
                v.setValue(v.getMaximum() / 2 - v.getVisibleAmount() / 2);
        });
    }

    private synchronized void startSimulation() {
        if (simulationThread != null && simulationThread.isAlive()) {
            return;
        }

        running = true;
        paused = false;

        simulationThread = new Thread(() -> {
            final double frameDurationSec = 0.2;
            double simulationMinutes = 0.0;

            while (running) {
                if (!paused) {
                    simulationMinutes += (frameDurationSec / 60.0) * 600.0;

                    for (Plane p : activePlanes) {
                        String startId = p.getStart().getId();

                        if (!p.isStarted()) {
                            Integer lastTime = lastDepartureTime.get(startId);
                            if (lastTime == null || simulationMinutes - lastTime >= 10) {
                                p.startFlight();
                                lastDepartureTime.put(startId, (int) simulationMinutes);
                            }
                        }

                        if (p.isStarted() && !p.isFinished()) {
                            p.updateProgress(frameDurationSec);
                        }
                    }

                    simCanvas.repaint();
                }

                try {
                    Thread.sleep(200);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            synchronized (SimulationWindow.this) {
                simulationThread = null;
            }
        });

        simulationThread.start();
        simTimer.start();
    }

    private synchronized void pauseSimulation() {
        paused = true;
        simTimer.pauseTimer();
    }

    private synchronized void resumeSimulation() {
        paused = false;
        simTimer.resumeTimer();
    }

    private synchronized void resetSimulation() {
        paused = false;
        running = false;
        stopBlinking();
        selectedAirport = null;

        if (simulationThread != null && simulationThread.isAlive()) {
            simulationThread.interrupt();
            try {
                simulationThread.join(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        simulationThread = null;

        for (Plane p : activePlanes) p.reset();
        simCanvas.repaint();
        simTimer.resetTimer();
    }

    private void stopBlinking() {
        blinking = false;
        if (blinkThread != null && blinkThread.isAlive()) blinkThread.interrupt();
        blinkThread = null;
    }

    private void changeZoom(double factor) {
        zoom *= factor;
        if (zoom < 1.0) zoom = 1.0;
        if (zoom > 5.0) zoom = 5.0;
        simCanvas.setZoom(zoom);
        simCanvas.revalidate();
        simCanvas.repaint();

        EventQueue.invokeLater(() -> {
            Adjustable h = scrollPane.getHAdjustable();
            Adjustable v = scrollPane.getVAdjustable();
            if (h != null)
                h.setValue(h.getMaximum() / 2 - h.getVisibleAmount() / 2);
            if (v != null)
                v.setValue(v.getMaximum() / 2 - v.getVisibleAmount() / 2);
        });
    }

    private Airport findAirportById(String id) {
        for (Airport a : airports) {
            if (a.getId().equals(id)) return a;
        }
        return null;
    }

    public class SimulationCanvas extends Canvas implements MouseListener {
        private final int range = 95;
        private double zoom = 1.0;

        public void setZoom(double zoom) {
            this.zoom = zoom;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension((int) (800 * zoom), (int) (800 * zoom));
        }

        @Override
        public void paint(Graphics g) {
            int width = getWidth();
            int height = getHeight();

            double cellSize = Math.min(width, height) / (range * 2.0) * zoom;
            int centerX = width / 2;
            int centerY = height / 2;

            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);

            g.setColor(Color.LIGHT_GRAY);
            for (int i = -range; i <= range; i++) {
                int x = (int) (centerX + i * cellSize);
                int y = (int) (centerY - i * cellSize);
                g.drawLine(x, 0, x, height);
                g.drawLine(0, y, width, y);
            }

            g.setColor(Color.BLACK);
            g.drawLine(0, centerY, width, centerY);
            g.drawLine(centerX, 0, centerX, height);

            // Letovi (rute)
            g.setColor(Color.BLUE);
            for (Flight f : flights) {
                Airport from = findAirportById(f.getStart());
                Airport to = findAirportById(f.getEnd());
                if (from != null && to != null) {
                    int x1 = (int) (centerX + from.getX() * cellSize);
                    int y1 = (int) (centerY - from.getY() * cellSize);
                    int x2 = (int) (centerX + to.getX() * cellSize);
                    int y2 = (int) (centerY - to.getY() * cellSize);
                    g.drawLine(x1, y1, x2, y2);
                }
            }

            // Aerodromi
            for (Airport a : airports) {
                int x = (int) (centerX + a.getX() * cellSize);
                int y = (int) (centerY - a.getY() * cellSize);

                if (a == selectedAirport && blinking)
                    g.setColor(Color.RED);
                else
                    g.setColor(Color.GRAY);

                g.fillRect(x - 4, y - 4, 8, 8);
                g.setColor(Color.BLACK);
                g.drawString(a.getId(), x + 8, y - 4);
            }

            // Avioni
            for (Plane p : activePlanes) {
                p.draw(g, centerX, centerY, cellSize);
            }
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            int width = getWidth();
            int height = getHeight();

            double cellSize = Math.min(width, height) / (range * 2.0) * zoom;
            int centerX = width / 2;
            int centerY = height / 2;

            boolean found = false;

            for (Airport a : airports) {
                int x = (int) (centerX + a.getX() * cellSize);
                int y = (int) (centerY - a.getY() * cellSize);
                int size = (int) Math.max(6, cellSize * 0.9);

                if (e.getX() >= x - size / 2 && e.getX() <= x + size / 2 &&
                        e.getY() >= y - size / 2 && e.getY() <= y + size / 2) {

                    if (blinking && selectedAirport != a) {
                        errorLabel.setText("Već je selektovan drugi aerodrom!");
                        found = true;
                        break;
                    }

                    if (selectedAirport == a && blinking) {
                        stopBlinking();
                        simTimer.resumeTimer();
                        sessionTimer.resumeTimer();
                        selectedAirport = null;
                        paused = false;
                    } else {
                        selectedAirport = a;
                        simTimer.pauseTimer();
                        sessionTimer.pauseTimer();
                        startBlinking(a);
                    }

                    found = true;
                    repaint();
                    break;
                }
            }

            if (!found) {
                selectedAirport = null;
                errorLabel.setText("Kliknuli ste van područja aerodroma!");
                repaint();
            } else {
                errorLabel.setText("");
            }
        }

        private void startBlinking(Airport airport) {
            stopBlinking();
            paused = true; 
            blinking = true;
            blinkThread = new Thread(() -> {
                boolean visible = true;
                while (blinking) {
                    selectedAirport = visible ? airport : null;
                    repaint();
                    visible = !visible;
                    try { Thread.sleep(500); } catch (InterruptedException ex) {}
                }
                selectedAirport = null;
                repaint();
            });
            blinkThread.start();
        }


        private void stopBlinking() {
        	paused = false;
            blinking = false;
            if (blinkThread != null && blinkThread.isAlive()) blinkThread.interrupt();
            blinkThread = null;
        }

        public void mousePressed(MouseEvent e) {}
        public void mouseReleased(MouseEvent e) {}
        public void mouseEntered(MouseEvent e) {}
        public void mouseExited(MouseEvent e) {}
    }
	public boolean isPaused() {
		return paused;
	}
}
