
package com.mycompany.hematenergi.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.UUID;

public class PenyimpananDataTest {

    @Test
    void testSimpanDanMuatData() throws IOException {
        String username = "test_" + UUID.randomUUID();

        Pengguna pengguna = new Pengguna(
            username, 1500, "rahasia123"
        );

        CatatanListrik catatan = new CatatanListrik(pengguna);

        catatan.tambahPeralatan(
            new Peralatan("Lampu", 10, 20)
        );

        PenyimpananData.simpan(catatan);

        CatatanListrik hasil = PenyimpananData.muat(username);

        assertNotNull(hasil);
        assertEquals(username, hasil.getPengguna().getNama());
        assertEquals(1, hasil.getJumlahData());
        assertTrue(hasil.getPengguna().cekPassword("rahasia123"));
    }

    @Test
    void testCekAkunYangSudahDisimpan() throws IOException {
        String username = "test_" + UUID.randomUUID();

        Pengguna pengguna = new Pengguna(
            username, 1500, "rahasia123"
        );

        CatatanListrik catatan = new CatatanListrik(pengguna);

        PenyimpananData.simpan(catatan);

        assertTrue(PenyimpananData.adaAkun(username));
    }
}
