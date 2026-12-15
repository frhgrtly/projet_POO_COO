package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Parking;
import model.Place;
import model.Tarif;

public class RechercheService {

    public List<Parking> rechercherParkings(List<Parking> parkings,
                                            Map<Long, Tarif> tarifsParParking,
                                            String villeOuQuartier,
                                            String typeParking,
                                            Double prixMax,
                                            LocalDateTime debutCreneau,
                                            LocalDateTime finCreneau,
                                            boolean uniquementDisponibles,
                                            boolean uniquementReservables,
                                            boolean exclureFermesOuNonPublies) {
        List<Parking> resultats = new ArrayList<>();
        if (parkings == null) {
            return resultats;
        }

        Map<Long, Tarif> mapTarifs = (tarifsParParking != null) ? tarifsParParking : new HashMap<>();

        for (Parking p : parkings) {
            if (p == null) {
                continue;
            }
            if (exclureFermesOuNonPublies && !Parking.PUBLIE.equalsIgnoreCase(p.getStatut())) {
                continue;
            }
            if (!correspondLocalisation(p, villeOuQuartier)) {
                continue;
            }
            if (!correspondType(p, typeParking)) {
                continue;
            }
            if (prixMax != null) {
                Tarif tarif = mapTarifs.get(p.getId());
                double prixReference = getPrixComparaison(tarif, debutCreneau, finCreneau);
                if (prixReference > prixMax) {
                    continue;
                }
            }
            if (uniquementDisponibles && compterPlacesDisponibles(p) <= 0) {
                continue;
            }
            if (uniquementReservables && !possedePlaceReservable(p, debutCreneau, finCreneau)) {
                continue;
            }

            resultats.add(p);
        }

        return resultats;
    }

    public double getPrixComparaison(Tarif tarif, LocalDateTime debut, LocalDateTime fin) {
        if (tarif == null) {
            return 0.0;
        }
        if (debut != null && fin != null && debut.isBefore(fin)) {
            return tarif.calculerMontantEstime(debut, fin);
        }
        if (Tarif.JOUR.equals(tarif.getUnite())) {
            return Math.round((tarif.getMontant() / 24.0) * 100.0) / 100.0;
        }
        return tarif.getMontant();
    }

    private boolean correspondLocalisation(Parking p, String recherche) {
        if (recherche == null || recherche.isBlank()) {
            return true;
        }
        String terme = recherche.trim().toLowerCase();
        String ville = p.getVille() != null ? p.getVille().toLowerCase() : "";
        String quartier = p.getQuartier() != null ? p.getQuartier().toLowerCase() : "";
        String nom = p.getNom() != null ? p.getNom().toLowerCase() : "";
        return ville.contains(terme) || quartier.contains(terme) || nom.contains(terme);
    }

    private boolean correspondType(Parking p, String typeFiltre) {
        if (typeFiltre == null || typeFiltre.isBlank() || typeFiltre.equalsIgnoreCase("Tous")) {
            return true;
        }
        return p.getType() != null && p.getType().equalsIgnoreCase(typeFiltre.trim());
    }

    public int compterPlacesDisponibles(Parking p) {
        int count = 0;
        for (Place place : p.getPlaces()) {
            if (place != null && Place.LIBRE.equals(place.getStatutPhysique())) {
                count++;
            }
        }
        return count;
    }

    public boolean possedePlaceReservable(Parking p, LocalDateTime debutCreneau, LocalDateTime finCreneau) {
        for (Place place : p.getPlaces()) {
            if (place == null || !place.isEstReservable()) {
                continue;
            }
            if (debutCreneau != null && finCreneau != null && debutCreneau.isBefore(finCreneau)) {
                if (place.verifierDisponibilite(debutCreneau, finCreneau)) {
                    return true;
                }
            } else if (Place.LIBRE.equals(place.getStatutPhysique())) {
                return true;
            }
        }
        return false;
    }
}