package agh.po.symulator;

import java.util.ArrayList;
import java.util.List;

public class Samochod extends Thread {

    private Silnik silnik;
    private SkrzyniaBiegow skrzynia;
    private Sprzeglo sprzeglo;
    private Pozycja pozycja;

    private boolean stanWlaczenia;
    private String model = "Samochód";
    private String nrRejestracyjny = "KR 00000";
    private double waga = 1350.0;

    private volatile Pozycja cel;
    private final List<SamochodListener> listeners = new ArrayList<>();

    public Samochod(Silnik silnik,
                    SkrzyniaBiegow skrzynia,
                    Sprzeglo sprzeglo,
                    Pozycja pozycja) {
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.sprzeglo = sprzeglo;
        this.pozycja = pozycja;
        this.stanWlaczenia = false;

        setDaemon(true);
        start();
    }

    public Samochod(Silnik silnik,
                    SkrzyniaBiegow skrzynia,
                    Sprzeglo sprzeglo,
                    Pozycja pozycja,
                    String model,
                    String nrRejestracyjny,
                    double waga) {
        this(silnik, skrzynia, sprzeglo, pozycja);
        this.model = model;
        this.nrRejestracyjny = nrRejestracyjny;
        this.waga = waga;
    }

    // --- OBSERWATOR ---
    public void addListener(SamochodListener l) {
        listeners.add(l);
    }

    public void removeListener(SamochodListener l) {
        listeners.remove(l);
    }

    private void notifyListeners() {
        for (SamochodListener l : listeners) {
            l.update();
        }
    }

    // --- WĄTEK RUCHU ---
    public void jedzDo(Pozycja nowyCel) {
        this.cel = nowyCel;
    }

    @Override
    public void run() {
        double dt = 0.1;
        while (true) {
            Pozycja docelowa = cel;
            if (docelowa != null && !pozycja.rowna(docelowa)) {
                pozycja.przemiesc(dt, getPredkosc(), docelowa);
                notifyListeners();
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    // --- AKCJE (z powiadamianiem słuchaczy) ---
    public void wlacz() {
        silnik.uruchom();
        stanWlaczenia = true;
        notifyListeners();
    }

    public void wylacz() {
        silnik.zatrzymaj();
        skrzynia.ustawLuz();
        stanWlaczenia = false;
        notifyListeners();
    }

    public void zwiekszBieg() throws Exception {
        if (!stanWlaczenia) {
            throw new Exception("Najpierw włącz samochód!");
        }
        if (!sprzeglo.getStanSprzegla()) {
            throw new Exception("Nie można zmienić biegu bez wciśniętego sprzęgła!");
        }
        skrzynia.zwiekszBieg();
        notifyListeners();
    }

    public void zmniejszBieg() throws Exception {
        if (!sprzeglo.getStanSprzegla()) {
            throw new Exception("Nie można zmienić biegu bez wciśniętego sprzęgła!");
        }
        skrzynia.zmniejszBieg();
        notifyListeners();
    }

    public void zwiekszObroty() {
        if (stanWlaczenia) {
            silnik.zwiekszObroty();
            notifyListeners();
        }
    }

    public void zmniejszObroty() {
        if (stanWlaczenia) {
            silnik.zmniejszObroty();
            notifyListeners();
        }
    }

    public void wcisnijSprzeglo() {
        sprzeglo.wcisnij();
        notifyListeners();
    }

    public void zwolnijSprzeglo() {
        sprzeglo.zwolnij();
        notifyListeners();
    }

    public void jedzDoPozycji(double x, double y) {
        if (stanWlaczenia && skrzynia.getAktualnyBieg() > 0) {
            pozycja.aktualizujPozycje(x, y);
            notifyListeners();
        }
    }

    public void pokazStan() {
        System.out.println("Stan samochodu:");
        System.out.println("Silnik wlaczony: " + stanWlaczenia);
        System.out.println("Obroty: " + silnik.getObroty());
        System.out.println("Bieg: " + skrzynia.getAktualnyBieg());
        System.out.println("Sprzeglo wcisniete: " + sprzeglo.getStanSprzegla());
        System.out.println("Pozycja: " + pozycja.getPozycja());
        System.out.println("------------------");
    }

    // --- GETTERY ---
    public Silnik getSilnik() { return silnik; }
    public SkrzyniaBiegow getSkrzynia() { return skrzynia; }
    public Sprzeglo getSprzeglo() { return sprzeglo; }
    public Pozycja getPozycja() { return pozycja; }
    public String getModel() { return model; }
    public String getNrRejestracyjny() { return nrRejestracyjny; }
    public double getWaga() { return waga; }

    public double getPredkosc() {
        if (!stanWlaczenia || skrzynia.getAktualnyBieg() == 0 || sprzeglo.getStanSprzegla()) {
            return 0;
        }
        return silnik.getObroty() * skrzynia.getAktualnyBieg() * 0.01;
    }

    @Override
    public String toString() {
        return model + " (" + nrRejestracyjny + ")";
    }
}