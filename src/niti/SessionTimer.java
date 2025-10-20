package niti;

import java.awt.Button;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Label;
import java.awt.TextArea;

public class SessionTimer extends Thread {

    private volatile boolean running = true;
    private int secondsLeft = 60;
    private final java.util.List<Label> labels = new java.util.ArrayList<>();
    private boolean paused = false;

    public synchronized void addLabel(Label lbl) {
        labels.add(lbl);
        lbl.setText("Preostalo vreme: " + secondsLeft + " s");
    }

    public void stopRunning() {
        running = false;
    }

    public void pauseTimer() {
        paused = true;
    }

    public void resumeTimer() {
        paused = false;
    }

    
    @Override
    public void run() {
        try {
            while (running) {
            	if (!paused) {
	                Thread.sleep(1000);
	                secondsLeft--;
	
	                java.awt.EventQueue.invokeLater(() -> {
	                    synchronized (labels) {
	                        for (Label lbl : labels) {
	                            lbl.setText("Preostalo vreme: " + secondsLeft + " s");
	                        }
	                    }
	                });
	                
	                if (secondsLeft == 5) {
	                	showDialog();
	                }
	
	                if (secondsLeft <= 0) {
	                    shutdown();
	                }
            	}
            }
        } catch (InterruptedException e) {
            System.out.println("Timer interrupted");
        }
    }

    private void showDialog() {
		Frame parent = (Frame) Frame.getFrames()[0];
		Dialog d = new Dialog(parent, "Istek sesije", true);
		d.setLayout(new FlowLayout());
		d.setBounds(700, 200, 300, 150);
		
		TextArea text = new TextArea(
				"Sesija istice za 5 sekundi.\n Da li zelite da je produzite?",
				3, 35, TextArea.SCROLLBARS_NONE);
		text.setEditable(false);
		
		Button yes = new Button("Da");
		Button no = new Button("Ne");
		
		yes.addActionListener(e -> {
			secondsLeft = 60;
			d.dispose();
		});
		
		no.addActionListener(e -> {
			d.dispose();
			shutdown();
		});
		
		d.add(text);
		d.add(yes);
		d.add(no);
		d.setVisible(true);
	}

	private void shutdown() {
        running = false;
        for (Frame f : Frame.getFrames()) {
            f.dispose();
        }
        System.exit(0);
    }
}
