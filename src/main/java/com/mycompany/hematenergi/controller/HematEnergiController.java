/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hematenergi.controller;

import com.mycompany.hematenergi.model.CatatanListrik;
import com.mycompany.hematenergi.model.Pengguna;
import com.mycompany.hematenergi.model.Peralatan;
import com.mycompany.hematenergi.model.PenyimpananData;

import java.io.IOException;

/**
 *
 * @author Hofifah
 */
public class HematEnergiController {

    private CatatanListrik catatan;

    public HematEnergiController() {
    }

    /**
     * Mengatur data pengguna yang sedang login.
     *
     * @param catatan data pengguna aktif
     */
    public void setCatatan(CatatanListrik catatan) {
        this.catatan = catatan;
    }

    public CatatanListrik getCatatan() {
        return catatan;
    }

    /**
     * Memproses login pengguna.
     *
     * @param username nama pengguna
     * @param password kata sandi
     * @return true jika login berhasil
     * @throws IOException jika data gagal dibaca
     */
    public boolean login(String username, String password)
            throws IOException {

        CatatanListrik data = PenyimpananData.muat(username);

        if (data == null ||
                !data.getPengguna().cekPassword(password)) {
            return false;
        }

        catatan = data;
        return true;
    }

    /**
     * Menambahkan peralatan ke riwayat.
     */
    public void tambahPeralatan(
            String nama, int daya, double kwh) {

        if (catatan == null) {
            throw new IllegalStateException("Belum ada pengguna login.");
        }

        if (nama == null || nama.trim().isEmpty()
                || daya <= 0
                || !Double.isFinite(kwh) || kwh <= 0) {
            throw new IllegalArgumentException(
                "Data peralatan tidak valid."
            );
        }

        Peralatan alat = Peralatan.buat(
                nama,
                kwh,
                daya,
                catatan.getPengguna().getBatasDayaBesar()
        );

        catatan.tambahPeralatan(alat);
    }

    /**
     * Menghapus peralatan berdasarkan nomor.
     */
    public boolean hapusPeralatan(int nomor) {
        if (catatan == null) {
            throw new IllegalStateException(
                "Belum ada pengguna login."
            );
        }
 
        return catatan.hapusPeralatan(nomor);
    }

    /**
     * Mengubah tarif dan batas daya besar.
     */
    public void ubahPengaturan(double tarif, int batas) {

        if (catatan == null) {
            throw new IllegalStateException(
                "Belum ada pengguna login."
            );
        }

        if (!Double.isFinite(tarif) || tarif <= 0 || batas <= 0) {
            throw new IllegalArgumentException(
                "Tarif dan batas daya harus lebih dari 0."
            );
        }

        catatan.getPengguna().setTarifPerKwh(tarif);
        catatan.ubahBatasDayaBesar(batas);
    }
    
    /**
     * Menyimpan data pengguna.
     *
     * @throws IOException jika penyimpanan gagal
     */
    public void simpan() throws IOException {
        if (catatan != null) {
            PenyimpananData.simpan(catatan);
        }
    }

    /**
     * Mengakhiri sesi pengguna.
     */
    public void logout() {
        catatan = null;
    }
    
    /**
     * Mendaftarkan pengguna baru.
     */
    public CatatanListrik daftar(
            String username,
            String password,
            double tarif,
            int batas) throws IOException {

        if (PenyimpananData.adaAkun(username)) {
            throw new IllegalArgumentException(
                "Username \"" + username
                + "\" sudah terdaftar. Pilih username lain."
            );
        }

        CatatanListrik baru = new CatatanListrik(
            new Pengguna(username, tarif, password)
        );

        baru.getPengguna().setBatasDayaBesar(batas);

        PenyimpananData.simpan(baru);

        catatan = baru;

        return baru;
    }

}
