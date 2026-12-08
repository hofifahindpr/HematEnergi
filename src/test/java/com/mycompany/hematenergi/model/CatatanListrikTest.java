
package com.mycompany.hematenergi.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CatatanListrikTest {

    private CatatanListrik buatCatatan() {
        return new CatatanListrik(
            new Pengguna("Hofifah", 1500, "rahasia123")
        );
    }

    @Test
    void testTambahPeralatan() {
        CatatanListrik catatan = buatCatatan();

        catatan.tambahPeralatan(
            new Peralatan("Lampu", 10, 20)
        );

        assertEquals(1, catatan.getJumlahData());
    }

    @Test
    void testHitungTotalKwh() {
        CatatanListrik catatan = buatCatatan();

        catatan.tambahPeralatan(new Peralatan("Lampu", 10, 20));
        catatan.tambahPeralatan(new Peralatan("Kipas", 5, 40));

        assertEquals(15, catatan.hitungTotalKwh(), 0.001);
    }

    @Test
    void testHitungTotalBiaya() {
        CatatanListrik catatan = buatCatatan();

        catatan.tambahPeralatan(new Peralatan("Lampu", 10, 20));
        catatan.tambahPeralatan(new Peralatan("Kipas", 5, 40));

        assertEquals(22500, catatan.hitungTotalBiaya(), 0.001);
    }

    @Test
    void testHapusPeralatan() {
        CatatanListrik catatan = buatCatatan();

        catatan.tambahPeralatan(new Peralatan("Lampu", 10, 20));
        catatan.tambahPeralatan(new Peralatan("Kipas", 5, 40));

        assertTrue(catatan.hapusPeralatan(1));
        assertEquals(1, catatan.getJumlahData());
    }

    @Test
    void testHapusNomorTidakValid() {
        CatatanListrik catatan = buatCatatan();

        assertFalse(catatan.hapusPeralatan(1));
    }

    @Test
    void testDaftarPeralatanTidakMengubahDataAsli() {
        CatatanListrik catatan = buatCatatan();

        catatan.tambahPeralatan(new Peralatan("Lampu", 10, 20));

        var daftar = catatan.getDaftarPeralatan();
        daftar.clear();

        assertEquals(1, catatan.getJumlahData());
    }

    @Test
    void testUbahBatasDayaBesar() {
        CatatanListrik catatan = buatCatatan();

        catatan.tambahPeralatan(new Peralatan("AC", 10, 700));
        catatan.ubahBatasDayaBesar(1000);

        assertEquals(
            "Peralatan Biasa",
            catatan.getDaftarPeralatan().get(0).getKategori()
        );
    }
}
