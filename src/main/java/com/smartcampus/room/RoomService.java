package com.smartcampus.room;

import com.smartcampus.auth.UserRole;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/** SC-42 : consultation de la fiche détaillée d'une salle, selon le rôle de l'utilisateur. */
@Service
public class RoomService {

    private static final Pattern ROOM_ID = Pattern.compile("^[A-Za-z0-9-]{1,20}$");

    private final Map<String, Room> rooms = new LinkedHashMap<>();

    public RoomService() {
        // Jeu de test (en attendant la base de données).
        add(new Room("A-101", "Salle de cours A101", "Bâtiment A", 1, 40,
                List.of("Vidéoprojecteur", "Tableau blanc"), true,
                "scolarite@ensa.ma", "Réservation à la scolarité, 48 h à l'avance."));
        add(new Room("A-102", "Salle de cours A102", "Bâtiment A", 1, 30,
                List.of("Tableau blanc"), false,
                "scolarite@ensa.ma", "Réservation à la scolarité, 48 h à l'avance."));
        add(new Room("B-201", "Salle de TP B201", "Bâtiment B", 2, 24,
                List.of("Postes informatiques", "Vidéoprojecteur"), true,
                "labo.info@ensa.ma", "Réservation par l'enseignant responsable du TP."));
        add(new Room("AMPHI-1", "Amphithéâtre 1", "Bâtiment principal", 0, 250,
                List.of("Sonorisation", "Vidéoprojecteur", "Caméra"), true,
                "direction@ensa.ma", "Réservation sur demande écrite à la direction."));
        add(new Room("LAB-INFO", "Laboratoire d'informatique", "Bâtiment B", 1, 20,
                List.of("Postes informatiques", "Réseau dédié"), true,
                "labo.info@ensa.ma", "Accès sur rendez-vous."));
    }

    private void add(Room room) {
        rooms.put(room.id().toUpperCase(Locale.ROOT), room);
    }

    public static boolean isValidId(String id) {
        return id != null && ROOM_ID.matcher(id).matches();
    }

    public Optional<Room> findById(String id) {
        if (!isValidId(id)) {
            return Optional.empty();
        }
        return Optional.ofNullable(rooms.get(id.toUpperCase(Locale.ROOT)));
    }

    /**
     * Vue de la salle adaptée au rôle : un étudiant ne voit pas le responsable
     * ni les règles de réservation.
     */
    public Map<String, Object> viewFor(Room room, UserRole role) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", room.id());
        view.put("name", room.name());
        view.put("building", room.building());
        view.put("floor", room.floor());
        view.put("capacity", room.capacity());
        view.put("equipment", room.equipment());
        view.put("available", room.available());
        if (role != null && role != UserRole.ETUDIANT) {
            view.put("manager", room.manager());
            view.put("bookingRules", room.bookingRules());
        }
        return view;
    }
}
