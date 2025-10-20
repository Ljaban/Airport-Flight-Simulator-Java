package gui;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.List;

import model.Airport;

public class AirportsCanvas extends Canvas {

    private List<Airport> airports;

    public AirportsCanvas(List<Airport> airports) {
        this.airports = airports;
        setBackground(Color.WHITE);
    }

    @Override
    public void paint(Graphics g) {
        int rowHeight = 30;
        int colWidth = 120;
        int numCols = 4;
        int numRows = airports.size() + 1;

        int tableWidth = colWidth * numCols;
        int tableHeight = rowHeight * numRows;

        int x = (getWidth() - tableWidth) / 2;
        int y = (getHeight() - tableHeight) / 2;

        g.setFont(new Font("Arial", Font.PLAIN, 14));

        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(x, y, tableWidth, rowHeight);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, tableWidth, rowHeight);

        g.drawString("ID", x + 10, y + 20);
        g.drawString("Naziv", x + colWidth + 10, y + 20);
        g.drawString("X", x + colWidth * 2 + 10, y + 20);
        g.drawString("Y", x + colWidth * 3 + 10, y + 20);

        int rowY = y + rowHeight;
        for (Airport a : airports) {
            for (int c = 0; c < numCols; c++) {
                g.drawRect(x + c * colWidth, rowY, colWidth, rowHeight);
            }
            g.drawString(a.getId(), x + 10, rowY + 20);
            g.drawString(a.getName(), x + colWidth + 10, rowY + 20);
            g.drawString(String.valueOf(a.getX()), x + colWidth * 2 + 10, rowY + 20);
            g.drawString(String.valueOf(a.getY()), x + colWidth * 3 + 10, rowY + 20);

            rowY += rowHeight;
        }
    }
}
