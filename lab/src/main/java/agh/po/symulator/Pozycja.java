package agh.po.symulator;

public class Pozycja {

    private double x;
    private double y;

    public Pozycja(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void aktualizujPozycje(double deltaX,
                                  double deltaY) {
        x += deltaX;
        y += deltaY;
    }

    public String getPozycja() {
        return "X: " + x + ", Y: " + y;
    }
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
    public boolean rowna(Pozycja inna) {
        if (inna == null) return false;
        return Math.abs(this.x - inna.x) < 1.0 && Math.abs(this.y - inna.y) < 1.0;
    }

    public void przemiesc(double dt, double predkosc, Pozycja cel) {
        if (predkosc <= 0 || cel == null) return;

        double dx = cel.x - this.x;
        double dy = cel.y - this.y;
        double odleglosc = Math.hypot(dx, dy);

        if (odleglosc == 0) return;

        double krok = predkosc * dt;
        if (krok >= odleglosc) {
            this.x = cel.x;
            this.y = cel.y;
        } else {
            this.x += (dx / odleglosc) * krok;
            this.y += (dy / odleglosc) * krok;
        }
    }
}

