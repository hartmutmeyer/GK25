import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;

import javax.swing.Timer;

import hilfe.HJFrame;

public class Bahnuebergang extends HJFrame {
	private static final int WIDTH = 500;
	private static final int HEIGHT = 400;
	private static final Color BACKGROUND = Color.WHITE;
	private static final Color FOREGROUND = Color.BLACK;

	private static final int FREI = 0;
	private static final int WARNUNG = 1;
	private static final int SCHLIESSEN = 2;
	private static final int ZUG_FAEHRT = 3;
	private static final int OEFFNEN = 4; // LK-Erweiterung

	private static final int SCHRANKE_X = 200;
	private static final int SCHRANKE_Y = 260;
	private static final int SCHRANKE_LAENGE = 110;

	private int zustand = FREI;
	private int ticks = 0;
	private int schrankenWinkel = 90; // 90 Grad = senkrecht offen, 0 Grad = waagerecht zu
	private int zugX = -180;

	public Bahnuebergang(final String title) {
		super(WIDTH, HEIGHT, BACKGROUND, FOREGROUND, title);
		Timer timer = new Timer(50, this);
		timer.start();
	}

	@Override
	public void myPaint(Graphics g) {
		ticks++;
		switch (zustand) {
			case FREI -> zustandFrei();
			case WARNUNG -> zustandWarnung();
			case SCHLIESSEN -> zustandSchliessen();
			case ZUG_FAEHRT -> zustandZugFaehrt();
			case OEFFNEN -> zustandOeffnen();
		}
		zeichneSzene(g);
	}

	private void zustandFrei() {
		if (ticks >= 40) {
			ticks = 0;
			zustand = WARNUNG;
		}
	}

	private void zustandWarnung() {
		if (ticks >= 40) {
			ticks = 0;
			zustand = SCHLIESSEN;
		}
	}

	private void zustandSchliessen() {
		schrankenWinkel -= 3;
		if (schrankenWinkel <= 0) {
			schrankenWinkel = 0;
			zugX = -180;
			zustand = ZUG_FAEHRT;
		}
	}

	private void zustandZugFaehrt() {
		zugX += 6;
		if (zugX > WIDTH) {
			ticks = 0;
			zustand = OEFFNEN; // ohne LK-Erweiterung: zustand = FREI; schrankenWinkel = 90;
		}
	}

	private void zustandOeffnen() {
		schrankenWinkel += 3;
		if (schrankenWinkel >= 90) {
			schrankenWinkel = 90;
			ticks = 0;
			zustand = FREI;
		}
	}

	private void zeichneSzene(Graphics g) {
		g.drawString("Zustand: " + zustandName(), 15, 25);

		// Senkrechte Straße (kreuzt das Gleis bei x = 200..310)
		g.setColor(Color.DARK_GRAY);
		g.fillRect(SCHRANKE_X, 0, SCHRANKE_LAENGE, HEIGHT);
		g.setColor(Color.WHITE);
		for (int y = 10; y < HEIGHT; y += 40) {
			g.fillRect(SCHRANKE_X + SCHRANKE_LAENGE / 2 - 2, y, 4, 20);
		}

		// Waagerechtes Gleisbett mit Schienen über der Straße
		g.setColor(Color.LIGHT_GRAY);
		g.fillRect(0, 210, WIDTH, 45);
		g.setColor(Color.GRAY);
		g.fillRect(0, 218, WIDTH, 4);
		g.fillRect(0, 243, WIDTH, 4);

		// Zug im Zustand ZUG_FAEHRT (fährt auf dem Gleis über die Kreuzung)
		if (zustand == ZUG_FAEHRT) {
			g.setColor(Color.BLUE);
			g.fillRect(zugX, 185, 160, 50);
			g.setColor(Color.YELLOW);
			for (int i = 0; i < 4; i++) {
				g.fillRect(zugX + 15 + i * 35, 197, 22, 18);
			}
		}

		// Warnlicht-Pfosten links neben der Straße vor dem Gleis
		g.setColor(Color.BLACK);
		g.fillRect(SCHRANKE_X - 16, 175, 16, 90);
		boolean lichtAn = (zustand == WARNUNG || zustand == SCHLIESSEN || zustand == ZUG_FAEHRT)
				&& ((ticks / 5) % 2 == 0);
		g.setColor(lichtAn ? Color.RED : Color.GRAY);
		g.fillOval(SCHRANKE_X - 18, 148, 20, 20);

		// Schranke sperrt bei 0 Grad genau die Straßenbreite (SCHRANKE_X .. SCHRANKE_X + SCHRANKE_LAENGE)
		double rad = Math.toRadians(schrankenWinkel);
		int endeX = SCHRANKE_X + (int) (Math.cos(rad) * SCHRANKE_LAENGE);
		int endeY = SCHRANKE_Y - (int) (Math.sin(rad) * SCHRANKE_LAENGE);
		g.setColor(Color.RED);
		g.drawLine(SCHRANKE_X, SCHRANKE_Y, endeX, endeY);
		g.drawLine(SCHRANKE_X, SCHRANKE_Y + 1, endeX, endeY + 1);
	}

	private String zustandName() {
		return switch (zustand) {
			case FREI -> "FREI (0)";
			case WARNUNG -> "WARNUNG (1)";
			case SCHLIESSEN -> "SCHLIESSEN (2)";
			case ZUG_FAEHRT -> "ZUG_FAEHRT (3)";
			case OEFFNEN -> "OEFFNEN (4)";
			default -> "UNBEKANNT";
		};
	}

	public static void main(final String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				new Bahnuebergang("Bahnübergang");
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}
}
