
package com.mycompany.hematenergi.model;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Properties;

public class PenyimpananData {

    private static final Path FOLDER = Path.of(
        System.getProperty("user.home"), ".hematenergi"
    );

    private static Path fileUntuk(String username) {
        String kunci = username.trim().toLowerCase(Locale.ROOT);
        StringBuilder hex = new StringBuilder();

        for (byte b : kunci.getBytes(StandardCharsets.UTF_8)) {
            hex.append(String.format("%02x", b));
        }

        return FOLDER.resolve(hex + ".properties");
    }

    public static boolean adaAkun(String username) {
        return Files.exists(fileUntuk(username));
    }

    public static void simpan(CatatanListrik catatan)
            throws IOException {

        if (catatan == null || catatan.getPengguna() == null) {
            throw new IllegalArgumentException(
                "Data pengguna tidak boleh kosong."
            );
        }

        Pengguna pengguna = catatan.getPengguna();
        Properties p = new Properties();

        p.setProperty("nama", pengguna.getNama());
        p.setProperty("tarif",
            String.valueOf(pengguna.getTarifPerKwh()));
        p.setProperty("salt", pengguna.getSalt());
        p.setProperty("hash", pengguna.getHashPassword());
        p.setProperty("batas",
            String.valueOf(pengguna.getBatasDayaBesar()));

        var daftar = catatan.getDaftarPeralatan();

        p.setProperty("jumlah", String.valueOf(daftar.size()));

        for (int i = 0; i < daftar.size(); i++) {
            Peralatan alat = daftar.get(i);

            p.setProperty("alat." + i + ".nama",
                alat.getNamaPeralatan());

            p.setProperty("alat." + i + ".kwh",
                String.valueOf(alat.getPemakaianKwh()));

            p.setProperty("alat." + i + ".watt",
                String.valueOf(alat.getDayaWatt()));
        }

        Files.createDirectories(FOLDER);

        Path file = fileUntuk(pengguna.getNama());
        Path sementara = Files.createTempFile(
            FOLDER, "hematenergi_", ".tmp"
        );

        try {
            try (Writer w = Files.newBufferedWriter(
                    sementara, StandardCharsets.UTF_8)) {
                p.store(w, "Data Hemat Energi");
            }

            try {
                Files.move(sementara, file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException e) {
                Files.move(sementara, file,
                    StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(sementara);
        }
    }

    public static CatatanListrik muat(String username)
            throws IOException {

        Path file = fileUntuk(username);

        if (!Files.exists(file)) {
            return null;
        }

        Properties p = new Properties();

        try (Reader r = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {
            p.load(r);
        }

        try {
            Pengguna pengguna = new Pengguna(
                p.getProperty("nama"),
                Double.parseDouble(p.getProperty("tarif")),
                p.getProperty("salt"),
                p.getProperty("hash")
            );

            pengguna.setBatasDayaBesar(
                Integer.parseInt(p.getProperty(
                    "batas",
                    String.valueOf(Peralatan.BATAS_DAYA_BESAR)
                ))
            );

            CatatanListrik catatan =
                new CatatanListrik(pengguna);

            int jumlah = Integer.parseInt(
                p.getProperty("jumlah", "0")
            );

            for (int i = 0; i < jumlah; i++) {
                catatan.tambahPeralatan(
                    Peralatan.buat(
                        p.getProperty("alat." + i + ".nama"),
                        Double.parseDouble(
                            p.getProperty("alat." + i + ".kwh")
                        ),
                        Integer.parseInt(
                            p.getProperty("alat." + i + ".watt")
                        ),
                        pengguna.getBatasDayaBesar()
                    )
                );
            }

            return catatan;

        } catch (RuntimeException e) {
            throw new IOException(
                "File data pengguna rusak: " + file, e
            );
        }
    }
}
