package com.mycompany.hematenergi.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PeralatanTest {
    @Test
    void testHitungBiaya() {
        Peralatan alat = new Peralatan("Lampu", 10, 20);
        double hasil = alat.hitungBiaya(1500);

        assertEquals(15000.0, hasil, 0.001);
    }
    
    @Test
    void testKategoriPeralatanBiasa() {
        Peralatan alat = Peralatan.buat("Lampu", 10, 100, 500);

        assertEquals("Peralatan Biasa", alat.getKategori());
    }
    @Test
    void testKategoriPeralatanDayaBesar() {
        Peralatan alat = Peralatan.buat("AC", 10, 1000, 500);

        assertEquals("Peralatan Daya Besar", alat.getKategori());
    }

    @Test
    void testDayaSamaDenganBatasTermasukDayaBesar() {
        Peralatan alat = Peralatan.buat("Setrika", 5, 500, 500);

        assertEquals("Peralatan Daya Besar", alat.getKategori());
    }
}
