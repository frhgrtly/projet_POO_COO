package model;

public class EcoScore {

    private double tempsEconomise;
    private double distanceEvitee;
    private double co2Estime;

    private int nbReservations;
    private int nbSignalementsValides;

    private static final double MINUTES_PAR_RESERVATION = 8.0;
    private static final double KM_PAR_RESERVATION = 2.5;
    private static final double GRAMMES_CO2_PAR_KM = 120.0;

    public EcoScore() {
        this.tempsEconomise = 0.0;
        this.distanceEvitee = 0.0;
        this.co2Estime = 0.0;
        this.nbReservations = 0;
        this.nbSignalementsValides = 0;
    }

    public void calculerIndicateurs(int reservationsConfirmees, int signalementsAcceptes) {
        this.nbReservations = Math.max(0, reservationsConfirmees);
        this.nbSignalementsValides = Math.max(0, signalementsAcceptes);

        double volumeActivite = this.nbReservations + (0.5 * this.nbSignalementsValides);
        this.tempsEconomise = arrondirUnDecimal(volumeActivite * MINUTES_PAR_RESERVATION);
        this.distanceEvitee = arrondirUnDecimal(volumeActivite * KM_PAR_RESERVATION);
        this.co2Estime = arrondirUnDecimal((this.distanceEvitee * GRAMMES_CO2_PAR_KM) / 1000.0);
    }

    public double calculerScoreGlobal() {
        double score = (this.nbReservations * 15.0) + (this.nbSignalementsValides * 10.0);
        if (score > 100.0) {
            return 100.0;
        }
        return arrondirUnDecimal(score);
    }

    public String getMentionEstimation() {
        return "Indicateurs estimatifs calculés selon les hypothèses PARKGREEN (non mesurés en temps réel).";
    }

    public String afficherHistorique() {
        return "Réservations confirmées : " + nbReservations
                + " | Signalements acceptés : " + nbSignalementsValides
                + " | Temps économisé (est.) : " + tempsEconomise + " min"
                + " | Distance évitée (est.) : " + distanceEvitee + " km"
                + " | CO2 évité (est.) : " + co2Estime + " kg";
    }

    private double arrondirUnDecimal(double valeur) {
        return Math.round(valeur * 10.0) / 10.0;
    }

    public double getTempsEconomise() { return tempsEconomise; }
    public double getDistanceEvitee() { return distanceEvitee; }
    public double getCo2Estime() { return co2Estime; }
    public int getNbReservations() { return nbReservations; }
    public int getNbSignalementsValides() { return nbSignalementsValides; }
}