package com.smartcampus.room;

import java.util.List;

/**
 * Salle du campus (SC-42 : fiche détaillée).
 * Les champs {@code manager} et {@code bookingRules} sont réservés au personnel et aux enseignants.
 */
public record Room(
        String id,
        String name,
        String building,
        int floor,
        int capacity,
        List<String> equipment,
        boolean available,
        String manager,
        String bookingRules) {}
