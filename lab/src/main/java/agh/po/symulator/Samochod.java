package agh.po.symulator;

public class Samochod {

    private Silnik silnik;
    private SkrzyniaBiegow skrzynia;
    private Sprzeglo sprzeglo;
    private Pozycja pozycja;

    private boolean stanWlaczenia;
    private String model = "Samochód";
    private String nrRejestracyjny = "KR 00000";
    private double waga = 1350.0;

    public Samochod(Silnik silnik,
                    SkrzyniaBiegow skrzynia,
                    Sprzeglo sprzeglo,
                    Pozycja pozycja) {
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.sprzeglo = sprzeglo;
        this.pozycja = pozycja;
        this.stanWlaczenia = false;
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

    public void wlacz() {
        silnik.uruchom();
        stanWlaczenia = true;
    }

    public void wylacz() {
        silnik.zatrzymaj();
        skrzynia.ustawLuz();
        stanWlaczenia = false;
    }

    public void zwiekszBieg() throws Exception {
        if (!stanWlaczenia) {
            throw new Exception("Najpierw włącz samochód!");
        }
        if (!sprzeglo.getStanSprzegla()) {
            throw new Exception("Nie można zmienić biegu bez wciśniętego sprzęgła!");
        }
        skrzynia.zwiekszBieg();
    }

    public void zmniejszBieg() throws Exception {
        if (!sprzeglo.getStanSprzegla()) {
            throw new Exception("Nie można zmienić biegu bez wciśniętego sprzęgła!");
        }
        skrzynia.zmniejszBieg();
    }

    public void jedzDoPozycji(double x, double y) {
        if (stanWlaczenia && skrzynia.getAktualnyBieg() > 0) {
            pozycja.aktualizujPozycje(x, y);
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

    public Silnik getSilnik() {
        return silnik;
    }

    public SkrzyniaBiegow getSkrzynia() {
        return skrzynia;
    }

    public Sprzeglo getSprzeglo() {
        return sprzeglo;
    }

    public Pozycja getPozycja() {
        return pozycja;
    }

    public String getModel() {
        return model;
    }

    public String getNrRejestracyjny() {
        return nrRejestracyjny;
    }

    public double getWaga() {
        return waga;
    }

    public double getPredkosc() {
        if (!stanWlaczenia || skrzynia.getAktualnyBieg() == 0) {
            return 0;
        }
        return silnik.getObroty() * skrzynia.getAktualnyBieg() * 0.01;
    }

    @Override
    public String toString() {
        return model + " (" + nrRejestracyjny + ")";
    }
}