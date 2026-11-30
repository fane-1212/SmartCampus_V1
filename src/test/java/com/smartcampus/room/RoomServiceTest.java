package com.smartcampus.room;

import com.smartcampus.auth.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests de SC-42 : fiche détaillée d'une salle. */
class RoomServiceTest {

    private RoomService roomService;

    @BeforeEach
    void setUp() {
        roomService = new RoomService();
    }

    @Test
    void findById_withKnownId_returnsRoom() {
        Room room = roomService.findById("A-101").orElseThrow();

        assertEquals("Bâtiment A", room.building());
        assertEquals(40, room.capacity());
    }

    @Test
    void findById_isCaseInsensitive() {
        assertTrue(roomService.findById("amphi-1").isPresent());
    }

    @Test
    void findById_withUnknownId_returnsEmpty() {
        assertTrue(roomService.findById("Z-999").isEmpty());
    }

    @Test
    void isValidId_rejectsEmptyAndSpecialCharacters() {
        assertFalse(RoomService.isValidId(null));
        assertFalse(RoomService.isValidId(""));
        assertFalse(RoomService.isValidId("A 101"));
        assertFalse(RoomService.isValidId("../etc"));
        assertTrue(RoomService.isValidId("A-101"));
    }

    @Test
    void viewFor_student_hidesManagerAndBookingRules() {
        Room room = roomService.findById("A-101").orElseThrow();

        Map<String, Object> view = roomService.viewFor(room, UserRole.ETUDIANT);

        assertEquals("A-101", view.get("id"));
        assertTrue(view.containsKey("equipment"));
        assertFalse(view.containsKey("manager"));
        assertFalse(view.containsKey("bookingRules"));
    }

    @Test
    void viewFor_professor_includesManagerAndBookingRules() {
        Room room = roomService.findById("A-101").orElseThrow();

        Map<String, Object> view = roomService.viewFor(room, UserRole.PROFESSEUR);

        assertEquals("scolarite@ensa.ma", view.get("manager"));
        assertTrue(view.containsKey("bookingRules"));
    }
}
