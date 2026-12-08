
package com.mycompany.hematenergi.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ValidasiPeralatanTest {

    @Test
    void testNamaPeralatan() {
        Peralatan alat = new Peralatan("Kulkas", 10, 150);

        assertEquals("Kulkas", alat.getNamaPeralatan());
    }

    @Test
    void testDayaPeralatan() {
        Peralatan alat = new Peralatan("Kulkas", 10, 150);

        assertEquals(150, alat.getDayaWatt());
    }

    @Test
    void testPemakaianKwh() {
        Peralatan alat = new Peralatan("Kulkas", 10, 150);

        assertEquals(10, alat.getPemakaianKwh(), 0.001);
    }

    @Test
    void testPembuatanPeralatanDayaBesar() {
        Peralatan alat = Peralatan.buat("AC", 20, 1000, 500);

        assertInstanceOf(PeralatanDayaBesar.class, alat);
    }

    @Test
    void testPembuatanPeralatanBiasa() {
        Peralatan alat = Peralatan.buat("Lampu", 10, 100, 500);

        assertFalse(alat instanceof PeralatanDayaBesar);
    }
}
