
package com.mycompany.hematenergi.controller;

import com.mycompany.hematenergi.model.CatatanListrik;
import com.mycompany.hematenergi.model.Pengguna;
import com.mycompany.hematenergi.model.PenyimpananData;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class HematEnergiControllerTest {

    private HematEnergiController controller;

    @BeforeEach
    void setUp() {
        controller = new HematEnergiController();
    }

    @Test
    void testSetDanGetCatatan() {
        CatatanListrik catatan = new CatatanListrik(
            new Pengguna("Hofifah", 1500, "rahasia123")
        );

        controller.setCatatan(catatan);

        assertSame(catatan, controller.getCatatan());
    }

    @Test
    void testTambahPeralatan() {
        controller.setCatatan(new CatatanListrik(
            new Pengguna("Hofifah", 1500, "rahasia123")
        ));

        controller.tambahPeralatan("Lampu", 20, 10);

        assertEquals(1, controller.getCatatan().getJumlahData());
    }

    @Test
    void testTambahPeralatanDataTidakValid() {
        controller.setCatatan(new CatatanListrik(
            new Pengguna("Hofifah", 1500, "rahasia123")
        ));

        assertThrows(IllegalArgumentException.class, () ->
            controller.tambahPeralatan("", 20, 10)
        );
    }

    @Test
    void testLogout() {
        controller.setCatatan(new CatatanListrik(
            new Pengguna("Hofifah", 1500, "rahasia123")
        ));

        controller.logout();

        assertNull(controller.getCatatan());
    }

    @Test
    void testUbahPengaturan() {
        controller.setCatatan(new CatatanListrik(
            new Pengguna("Hofifah", 1500, "rahasia123")
        ));

        controller.ubahPengaturan(2000, 1000);

        assertEquals(
            2000,
            controller.getCatatan().getPengguna().getTarifPerKwh(),
            0.001
        );

        assertEquals(
            1000,
            controller.getCatatan().getPengguna().getBatasDayaBesar()
        );
    }

    @Test
    void testDaftarPengguna() throws IOException {
        String username = "test_" + UUID.randomUUID();

        CatatanListrik hasil = controller.daftar(
            username, "rahasia123", 1500, 500
        );

        assertNotNull(hasil);
        assertEquals(username, hasil.getPengguna().getNama());
        assertTrue(hasil.getPengguna().cekPassword("rahasia123"));
        assertNotNull(controller.getCatatan());
    }

    @Test
    void testDaftarUsernameYangSudahAda() throws IOException {
        String username = "test_" + UUID.randomUUID();

        controller.daftar(username, "rahasia123", 1500, 500);

        assertThrows(IllegalArgumentException.class, () ->
            controller.daftar(username, "password456", 1500, 500)
        );
    }
}
