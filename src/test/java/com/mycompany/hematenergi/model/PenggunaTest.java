
package com.mycompany.hematenergi.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PenggunaTest {

    @Test
    void testNamaPengguna() {
        Pengguna pengguna = new Pengguna("Hofifah", 1500, "rahasia123");

        assertEquals("Hofifah", pengguna.getNama());
    }

    @Test
    void testTarifListrik() {
        Pengguna pengguna = new Pengguna("Hofifah", 1500, "rahasia123");

        assertEquals(1500, pengguna.getTarifPerKwh(), 0.001);
    }

    @Test
    void testBatasDayaDefault() {
        Pengguna pengguna = new Pengguna("Hofifah", 1500, "rahasia123");

        assertEquals(500, pengguna.getBatasDayaBesar());
    }

    @Test
    void testUbahBatasDaya() {
        Pengguna pengguna = new Pengguna("Hofifah", 1500, "rahasia123");

        pengguna.setBatasDayaBesar(1000);

        assertEquals(1000, pengguna.getBatasDayaBesar());
    }

    @Test
    void testPasswordBenar() {
        Pengguna pengguna = new Pengguna("Hofifah", 1500, "rahasia123");

        assertTrue(pengguna.cekPassword("rahasia123"));
    }

    @Test
    void testPasswordSalah() {
        Pengguna pengguna = new Pengguna("Hofifah", 1500, "rahasia123");

        assertFalse(pengguna.cekPassword("salah123"));
    }
}
