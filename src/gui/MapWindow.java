package gui;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import javax.swing.text.StyledEditorKit.BoldAction;

import model.Airport;
import model.Flight;
import niti.SessionTimer;

public class MapWindow extends Frame {

    private ArrayList<Airport> airports;
    private ArrayList<Flight> flights;
    private HashSet<String> ids;
    private SessionTimer timer;
    private Label errorLabel;
    private AirportsCanvas canvas;
    private ScrollPane scrollPane;
    private HashMap<Airport, Checkbox> airportChecks = new HashMap<>();
    private Panel checkPanel;

    public MapWindow(ArrayList<Airport> airports, ArrayList<Flight> flights, HashSet<String> ids, SessionTimer timer) {
        this.airports = (airports != null) ? airports : new ArrayList<>();
        this.flights = (flights != null) ? flights : new ArrayList<>();
        this.ids = (ids != null) ? ids : new HashSet<>();
        this.timer = timer;

        setTitle("Mapa aerodroma");
        setBounds(500, 100, 1200, 900);
        setBackground(Color.LIGHT_GRAY);
        setLayout(new BorderLayout());

        Panel topPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        Button zoomIn = new Button("+");
        Button zoomOut = new Button("-");
        zoomIn.setPreferredSize(new Dimension(40, 30));
        zoomOut.setPreferredSize(new Dimension(40, 30));
        topPanel.add(new Label("Zum:"));
        topPanel.add(zoomOut);
        topPanel.add(zoomIn);

        Label countdownLabel = new Label();
        timer.addLabel(countdownLabel);
        topPanel.add(countdownLabel);
        add(topPanel, BorderLayout.NORTH);

        // ---- Canvas + ScrollPane ----
        canvas = new AirportsCanvas();
        scrollPane = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
        scrollPane.add(canvas);
        add(scrollPane, BorderLayout.CENTER);

        checkPanel = new Panel();
        checkPanel.setLayout(new GridLayout(0, 1, 5, 5));
        checkPanel.setPreferredSize(new Dimension(200, 0));

        for (Airport a : this.airports) {
            Panel infoPanel = new Panel(new GridLayout(0, 1));
            Checkbox cb = new Checkbox(a.getId(), true);
            Label nameLabel = new Label("Naziv: " + a.getName());
            Label coordLabel = new Label("Koordinate: (" + a.getX() + ", " + a.getY() + ")");
            
            cb.addItemListener(e -> canvas.repaint());
            
            infoPanel.add(cb);
            infoPanel.add(nameLabel);
            infoPanel.add(coordLabel);

            airportChecks.put(a, cb);
            checkPanel.add(infoPanel);
        }
        
        ScrollPane sideScroll = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
        sideScroll.add(checkPanel);
        sideScroll.setPreferredSize(new Dimension(250, 0));
        add(sideScroll, BorderLayout.EAST);

        
        Panel bottomPanel = new Panel(new GridLayout(1, 2));
        Panel leftPanel = new Panel(new FlowLayout(new FlowLayout().LEFT));
        errorLabel = new Label("");
        errorLabel.setForeground(Color.RED);
        leftPanel.add(errorLabel);
        Button prevButton = new Button("Prev");
        Panel rightPanel = new Panel(new FlowLayout(new FlowLayout().RIGHT));
        Button simulacijaButton = new Button("Simulacija");
        rightPanel.add(prevButton);
        rightPanel.add(simulacijaButton);
        bottomPanel.add(leftPanel);
        bottomPanel.add(rightPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        zoomIn.addActionListener(e -> canvas.changeZoom(1.2));
        zoomOut.addActionListener(e -> canvas.changeZoom(0.8));

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });
        
        prevButton.addActionListener(e -> {
        	new MainWindow(airports, ids, flights, timer);
        	dispose();
        });
        
        simulacijaButton.addActionListener(e -> {
        	new SimulationWindow(airports, flights, ids, timer);
        	dispose();
        });

        setVisible(true);
        EventQueue.invokeLater(() -> {
            Adjustable h = scrollPane.getHAdjustable();
            Adjustable v = scrollPane.getVAdjustable();

            if (h != null)
                h.setValue(h.getMaximum() / 2 - h.getVisibleAmount() / 2);
            if (v != null)
                v.setValue(v.getMaximum() / 2 - v.getVisibleAmount() / 2);
        });

        

    }

    public class AirportsCanvas extends Canvas implements MouseListener, MouseMotionListener {
        private Airport selectedAirport = null;
        private double zoom = 1.0;
        private final int range = 95; // granice -95 do 95
        private int lastX, lastY;
        private Thread blinkThread = null;
        private volatile boolean blinking = false;


        public AirportsCanvas() {
            setBackground(Color.WHITE);
            addMouseListener(this);
            addMouseMotionListener(this);
        }

        public void changeZoom(double factor) {
            zoom *= factor;
            if (zoom < 1.0) zoom = 1.0;
            if (zoom > 5.0) zoom = 5.0;
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            Container parent = getParent();
            if (parent != null) {
                int w = parent.getWidth();
                int h = parent.getHeight();
                if (w > 0 && h > 0)
                    return new Dimension(w, h);
            }
            return new Dimension(800, 800);
        }

        @Override
        public void paint(Graphics g) {
            int width = getWidth();
            int height = getHeight();

            double cellSize = Math.min(width, height) / (range * 2.0) * zoom;
            int centerX = width / 2;
            int centerY = height / 2;

            g.setColor(Color.LIGHT_GRAY);
            for (int i = -range; i <= range; i++) {
                int x = (int) (centerX + i * cellSize);
                int y = (int) (centerY - i * cellSize);
                g.drawLine(x, 0, x, height);
                g.drawLine(0, y, width, y);
            }

            // Ose
            g.setColor(Color.BLACK);
            g.drawLine(0, centerY, width, centerY);
            g.drawLine(centerX, 0, centerX, height);

            // Aerodromi
            for (Airport a : airports) {
                Checkbox cb = airportChecks.get(a);
                if (cb != null && !cb.getState()) continue;

                int x = (int) (centerX + a.getX() * cellSize);
                int y = (int) (centerY - a.getY() * cellSize);

                g.setColor(a == selectedAirport ? Color.RED : Color.GRAY);
                int size = (int) Math.max(6, cellSize * 0.9);
                g.fillRect(x - size / 2, y - size / 2, size, size);

                g.setColor(Color.BLACK);
                g.drawString(a.getId(), x + 8, y - 4);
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
                        MapWindow.this.validate();
                        MapWindow.this.repaint();
                        found = true;
                        break;
                    }
                	
                	if (selectedAirport == a && blinking) {
                        stopBlinking();
                        timer.resumeTimer();
                        selectedAirport = null;
                    } else {
                        selectedAirport = a;
                        timer.pauseTimer();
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
                MapWindow.this.validate();
                MapWindow.this.repaint();
            } else {
                errorLabel.setText("");
                MapWindow.this.validate();
                MapWindow.this.repaint();
            }

        }
        
        private void startBlinking(Airport airport) {
            stopBlinking();

            blinking = true;
            blinkThread = new Thread(() -> {
                boolean visible = true;
                while (blinking) {
                    if (visible) {
                        selectedAirport = airport;
                    } else {
                        selectedAirport = null;
                    }
                    repaint();
                    visible = !visible;
                    try {
                        Thread.sleep(500); // 0.5 sekunde
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                selectedAirport = null;
                repaint();
            });
            blinkThread.start();
        }

        private void stopBlinking() {
            blinking = false;
            if (blinkThread != null && blinkThread.isAlive()) {
                blinkThread.interrupt();
            }
            blinkThread = null;
        }

        
        public void mousePressed(MouseEvent e) {
        }

        public void mouseReleased(MouseEvent e) {
        }

        public void mouseDragged(MouseEvent e) {
        }

        public void mouseEntered(MouseEvent e) {}
        public void mouseExited(MouseEvent e) {}
        public void mouseMoved(MouseEvent e) {}
    }
}
