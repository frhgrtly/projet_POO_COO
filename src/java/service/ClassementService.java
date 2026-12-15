package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Parking;
import model.Tarif;

public class ClassementService {

    public enum CritereClassement {
        SCORE_RECOMMANDATION_DESC,
        PRIX_CROISSANT,
        DISTANCE_CROISSANTE,
        DISPONIBILITE_DECROISSANTE
    }

    private final double poidsPrix;
    private final double poidsDistance;
    private final double poidsDisponibilite;
    private final RechercheService rechercheService = new RechercheService();
    private final Map<String, Double> distancesEstimeesKm = new HashMap<>();

    public ClassementService() {
        this(0.40, 0.35, 0.25);
    }

    public ClassementService(double poidsPrix, double poidsDistance, double poidsDisponibilite) {
        this.poidsPrix = poidsPrix;
        this.poidsDistance = poidsDistance;
        this.poidsDisponibilite = poidsDisponibilite;
    }

    public void definirDistanceEstimee(String cleQuartierOuNom, double distanceKm) {
        if (cleQuartierOuNom != null && distanceKm >= 0) {
            distancesEstimeesKm.put(cleQuartierOuNom.trim().toLowerCase(), distanceKm);
        }
    }

    public double getDistanceEstimeeKm(Parking p) {
        if (p.getQuartier() != null) {
            Double dQuartier = distancesEstimeesKm.get(p.getQuartier().trim().toLowerCase());
            if (dQuartier != null) {
                return dQuartier;
            }
        }
        if (p.getNom() != null) {
            Double dNom = distancesEstimeesKm.get(p.getNom().trim().toLowerCase());
            if (dNom != null) {
                return dNom;
            }
        }
        return 3.0;
    }

    public double calculerScoreRecommandation(Parking p,
                                              Tarif tarif,
                                              LocalDateTime debutCreneau,
                                              LocalDateTime finCreneau,
                                              double prixMaxRef,
                                              double distanceMaxRef,
                                              int capaciteRef) {
        double prix = rechercheService.getPrixComparaison(tarif, debutCreneau, finCreneau);
        double distance = getDistanceEstimeeKm(p);
        int placesDispo = rechercheService.compterPlacesDisponibles(p);

        double scorePrix = 100.0;
        if (prixMaxRef > 0) {
            double ratio = prix / prixMaxRef;
            scorePrix = Math.max(0.0, Math.min(100.0, (1.0 - ratio) * 100.0));
        }

        double scoreDistance = 100.0;
        if (distanceMaxRef > 0) {
            double ratioDist = distance / distanceMaxRef;
            scoreDistance = Math.max(0.0, Math.min(100.0, (1.0 - ratioDist) * 100.0));
        }

        double scoreDispo = 0.0;
        if (capaciteRef > 0) {
            scoreDispo = Math.max(0.0, Math.min(100.0, ((double) placesDispo / capaciteRef) * 100.0));
        }

        double total = (poidsPrix * scorePrix)
                + (poidsDistance * scoreDistance)
                + (poidsDisponibilite * scoreDispo);
        return Math.round(total * 10.0) / 10.0;
    }

    public List<Parking> classerParkings(List<Parking> parkings,
                                         Map<Long, Tarif> tarifsParParking,
                                         LocalDateTime debutCreneau,
                                         LocalDateTime finCreneau,
                                         CritereClassement critere) {
        List<Parking> copie = new ArrayList<>();
        if (parkings == null) {
            return copie;
        }
        copie.addAll(parkings);

        Map<Long, Tarif> mapTarifs = (tarifsParParking != null) ? tarifsParParking : new HashMap<>();

        if (critere == CritereClassement.PRIX_CROISSANT) {
            copie.sort(new Comparator<Parking>() {
                @Override
                public int compare(Parking a, Parking b) {
                    double pa = rechercheService.getPrixComparaison(mapTarifs.get(a.getId()), debutCreneau, finCreneau);
                    double pb = rechercheService.getPrixComparaison(mapTarifs.get(b.getId()), debutCreneau, finCreneau);
                    return Double.compare(pa, pb);
                }
            });
        } else if (critere == CritereClassement.DISTANCE_CROISSANTE) {
            copie.sort(new Comparator<Parking>() {
                @Override
                public int compare(Parking a, Parking b) {
                    return Double.compare(getDistanceEstimeeKm(a), getDistanceEstimeeKm(b));
                }
            });
        } else if (critere == CritereClassement.DISPONIBILITE_DECROISSANTE) {
            copie.sort(new Comparator<Parking>() {
                @Override
                public int compare(Parking a, Parking b) {
                    return Integer.compare(
                            rechercheService.compterPlacesDisponibles(b),
                            rechercheService.compterPlacesDisponibles(a)
                    );
                }
            });
        } else {
            double prixMax = trouverPrixMax(copie, mapTarifs, debutCreneau, finCreneau);
            double distMax = trouverDistanceMax(copie);
            int capMax = trouverCapaciteMax(copie);

            copie.sort(new Comparator<Parking>() {
                @Override
                public int compare(Parking a, Parking b) {
                    double sa = calculerScoreRecommandation(a, mapTarifs.get(a.getId()),
                            debutCreneau, finCreneau, prixMax, distMax, capMax);
                    double sb = calculerScoreRecommandation(b, mapTarifs.get(b.getId()),
                            debutCreneau, finCreneau, prixMax, distMax, capMax);
                    return Double.compare(sb, sa);
                }
            });
        }

        return copie;
    }

    private double trouverPrixMax(List<Parking> liste, Map<Long, Tarif> mapTarifs,
                                  LocalDateTime debut, LocalDateTime fin) {
        double max = 0.0;
        for (Parking p : liste) {
            double prix = rechercheService.getPrixComparaison(mapTarifs.get(p.getId()), debut, fin);
            if (prix > max) max = prix;
        }
        return max;
    }

    private double trouverDistanceMax(List<Parking> liste) {
        double max = 0.0;
        for (Parking p : liste) {
            double dist = getDistanceEstimeeKm(p);
            if (dist > max) max = dist;
        }
        return max;
    }

    private int trouverCapaciteMax(List<Parking> liste) {
        int max = 0;
        for (Parking p : liste) {
            int cap = rechercheService.compterPlacesDisponibles(p);
            if (cap > max) max = cap;
        }
        return max;
    }
}