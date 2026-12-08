/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hematenergi.model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 *
 * @author Hofifah
 */
public class Pengguna {
    private static final int ITERASI = 65536;

    private String nama;
    private double tarifPerKwh;
    // Daya (Watt) mulai dari angka ini dianggap peralatan daya besar; diisi sendiri oleh pengguna
    private int batasDayaBesar = Peralatan.BATAS_DAYA_BESAR;
    // Password tidak disimpan polos: hanya salt + hash (PBKDF2)
    private String salt;
    private String hashPassword;

    // Dipakai versi terminal (tanpa login)
    public Pengguna(String nama, double tarifPerKwh) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }

        if (!Double.isFinite(tarifPerKwh) || tarifPerKwh <= 0) {
            throw new IllegalArgumentException("Tarif harus lebih dari 0.");
        }

        this.nama = nama;
        this.tarifPerKwh = tarifPerKwh;
    }
    
    // Akun baru: password langsung di-hash
    public Pengguna(String nama, double tarifPerKwh, String password) {
        this(nama, tarifPerKwh);
        byte[] acak = new byte[16];
        new SecureRandom().nextBytes(acak);
        this.salt = Base64.getEncoder().encodeToString(acak);
        this.hashPassword = hash(password, this.salt);
    }

    // Akun yang dimuat dari file (salt dan hash sudah ada)
    public Pengguna(String nama, double tarifPerKwh, String salt, String hashPassword) {
        this(nama, tarifPerKwh);
        this.salt = salt;
        this.hashPassword = hashPassword;
    }

    private static String hash(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(),
                    Base64.getDecoder().decode(salt), ITERASI, 256);
            byte[] hasil = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hasil);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Hash password gagal", e);
        }
    }

    public boolean cekPassword(String password) {
        if (salt == null || hashPassword == null) {
            return false;
        }
        return MessageDigest.isEqual(
                hash(password, salt).getBytes(), hashPassword.getBytes());
    }

    public String getSalt() {
        return salt;
    }

    public String getHashPassword() {
        return hashPassword;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getBatasDayaBesar() {
        return batasDayaBesar;
    }

    public void setBatasDayaBesar(int batasDayaBesar) {
        if (batasDayaBesar <= 0) {
            throw new IllegalArgumentException(
                "Batas daya harus lebih dari 0."
            );
        }

        this.batasDayaBesar = batasDayaBesar;
    }

    public double getTarifPerKwh() {
        return tarifPerKwh;
    }

    public void setTarifPerKwh(double tarifPerKwh) {
        if (!Double.isFinite(tarifPerKwh) || tarifPerKwh <= 0) {
            throw new IllegalArgumentException(
                "Tarif harus lebih dari 0."
            );
        }

        this.tarifPerKwh = tarifPerKwh;
    }
}
