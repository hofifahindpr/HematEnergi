/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hematenergi.model;

/**
 *
 * @author Hofifah
 */
// "extends" artinya class ini mewarisi Peralatan
public class PeralatanDayaBesar extends Peralatan {

    public PeralatanDayaBesar(String namaPeralatan, double pemakaianKwh, int dayaWatt) {
        super(namaPeralatan, pemakaianKwh, dayaWatt); // daya sekarang disimpan di superclass
    }

    // Override: mengganti isi method milik superclass
    @Override
    public String getKategori() {
        return "Peralatan Daya Besar";
    }

    // Override: memakai tampilan superclass, lalu menambah catatan khusus
    @Override
    public void tampilkanInfo(double tarifPerKwh) {
        super.tampilkanInfo(tarifPerKwh);
        System.out.println("Catatan   : Peralatan ini tergolong boros, gunakan seperlunya.");
    }
}


