package com.cosmos;

import static org.junit.jupiter.api.Assertions.*;
import com.cosmos.model.*;
import org.junit.jupiter.api.Test;

class EquipmentTest {
    private final Telescope dob = new Telescope(1, "200mm f/5", "Generic", 200, 1000, 9.5);

    private Eyepiece ep(double focal) { return new Eyepiece(2, focal + "mm", "Generic", focal, 52); }

    @Test void goodEyepieceIsAccepted() {
        assertTrue(ep(25).checkWith(dob).ok());   // 40x, exit pupil 5 mm
        assertTrue(ep(4).checkWith(dob).ok());    // 250x, exit pupil 0.8 mm
    }
    @Test void tooLowPowerIsRejected() { assertFalse(ep(40).checkWith(dob).ok()); } // exit pupil 8 mm
    @Test void tooHighPowerIsRejected() { assertFalse(ep(2).checkWith(dob).ok()); } // 500x > 400x
    @Test void mountPayloadLimit() {
        assertTrue(new Mount(3, "Heavy", "Generic", 18).checkWith(dob).ok());   // limit 12.6 kg
        assertFalse(new Mount(4, "Light", "Generic", 5).checkWith(dob).ok());   // limit 3.5 kg
    }
}
