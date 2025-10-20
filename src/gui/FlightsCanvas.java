package gui;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.List;

import model.Flight;

public class FlightsCanvas extends Canvas {

    private List<Flight> flights;

    public FlightsCanvas(List<Flight> flights) {
        this.flights = flights;
        setBackground(Color.WHITE);
    }

    @Override
    public void paint(Graphics g) {
        int x = 50;
        int y = 50;
        int rowHeight = 30;
        int colWidth = 100;

        g.setFont(new Font("Arial", Font.PLAIN, 14));

        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(x, y, colWidth * 5, rowHeight);

        g.setColor(Color.BLACK);
        g.drawRect(x, y, colWidth * 5, rowHeight);
        g.drawString("Start", x + 10, y + 20);
        g.drawString("End", x + colWidth + 10, y + 20);
        g.drawString("Sat", x + colWidth * 2 + 10, y + 20);
        g.drawString("Min", x + colWidth * 3 + 10, y + 20);
        g.drawString("Trajanje", x + colWidth * 4 + 10, y + 20);

        int rowY = y + rowHeight;
        for (Flight f : flights) {
            g.drawRect(x, rowY, colWidth, rowHeight);
            g.drawRect(x + colWidth, rowY, colWidth, rowHeight);
            g.drawRect(x + colWidth * 2, rowY, colWidth, rowHeight);
            g.drawRect(x + colWidth * 3, rowY, colWidth, rowHeight);
            g.drawRect(x + colWidth * 4, rowY, colWidth, rowHeight);

            g.drawString(f.getStart().toString(), x + 10, rowY + 20);
            g.drawString(f.getEnd().toString(), x + colWidth + 10, rowY + 20);
            g.drawString(String.valueOf(f.getSatLet()), x + colWidth * 2 + 10, rowY + 20);
            g.drawString(String.valueOf(f.getMinLet()), x + colWidth * 3 + 10, rowY + 20);
            g.drawString(String.valueOf(f.getTrajanje()), x + colWidth * 4 + 10, rowY + 20);

            rowY += rowHeight;
        }
    }
}
