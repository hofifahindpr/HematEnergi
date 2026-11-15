/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hematenergi;

import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import java.util.Optional;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class HematEnergiGUI extends Application {

    // Patokan: daya sama atau lebih dari ini dianggap peralatan daya besar
    private static final int BATAS_DAYA_BESAR = 500;

    // Object dari base code terminal. null sampai pengguna disimpan
    private CatatanListrik catatan;

    // Komponen yang perlu diakses dari banyak method
    private TextField namaPenggunaField;
    private TextField tarifField;
    private TextField namaAlatField;
    private TextField dayaField;
    private TextField kwhField;
    private TableView<Peralatan> tabel;
    private ObservableList<Peralatan> dataTabel = FXCollections.observableArrayList();
    private FilteredList<Peralatan> hasilCari = new FilteredList<>(dataTabel, p -> true);
    private TextField cariField;
    private Label jumlahLabel;
    private Label totalLabel;
    private Label statusLabel;

    // ===================== TAHAP 1: DESAIN ANTARMUKA =====================
        @Override
    public void start(Stage stage) {
        // --- Header ---
        Label judul = new Label("HematEnergi");
        judul.getStyleClass().add("judul");
        Label subjudul = new Label("Pencatatan & Estimasi Listrik Rumah Tangga");
        subjudul.getStyleClass().add("subjudul");
        VBox header = new VBox(2, judul, subjudul);
        header.getStyleClass().add("header");

        // --- Kartu 1: data pengguna ---
        namaPenggunaField = new TextField();
        namaPenggunaField.setPromptText("Kirara");
        namaPenggunaField.setPrefWidth(200);
        tarifField = new TextField();
        tarifField.setPromptText("1500");
        tarifField.setPrefWidth(200);
        Button simpanButton = new Button("Simpan Pengguna");
        simpanButton.getStyleClass().add("tombol-utama");

        GridPane formPengguna = new GridPane();
        formPengguna.setHgap(10);
        formPengguna.setVgap(8);
        formPengguna.add(new Label("Nama pengguna"), 0, 0);
        formPengguna.add(namaPenggunaField, 1, 0);
        formPengguna.add(new Label("Tarif per kWh (Rp)"), 0, 1);
        formPengguna.add(tarifField, 1, 1);
        formPengguna.add(simpanButton, 1, 2);

        statusLabel = new Label("Isi data pengguna lalu klik Simpan Pengguna.");
        statusLabel.getStyleClass().add("status");
        statusLabel.setWrapText(true);

        VBox kartuPengguna = new VBox(10, buatJudulBagian("1. Data Pengguna"), formPengguna, statusLabel);
        kartuPengguna.getStyleClass().add("kartu");

        // --- Kartu 2: tambah peralatan ---
        namaAlatField = new TextField();
        namaAlatField.setPromptText("AC");
        namaAlatField.setPrefWidth(200);
        dayaField = new TextField();
        dayaField.setPromptText("900");
        dayaField.setPrefWidth(200);
        kwhField = new TextField();
        kwhField.setPromptText("120");
        kwhField.setPrefWidth(200);
        Button tambahButton = new Button("Tambah Data");
        tambahButton.getStyleClass().add("tombol-utama");

        GridPane formAlat = new GridPane();
        formAlat.setHgap(10);
        formAlat.setVgap(8);
        formAlat.add(new Label("Nama peralatan"), 0, 0);
        formAlat.add(namaAlatField, 1, 0);
        formAlat.add(new Label("Daya (Watt)"), 0, 1);
        formAlat.add(dayaField, 1, 1);
        formAlat.add(new Label("Pemakaian (kWh)"), 0, 2);
        formAlat.add(kwhField, 1, 2);
        formAlat.add(tambahButton, 1, 3);

        VBox kartuAlat = new VBox(10, buatJudulBagian("2. Tambah Peralatan"), formAlat);
        kartuAlat.getStyleClass().add("kartu");

        // Kolom kiri berisi dua kartu form
        VBox kolomKiri = new VBox(14, kartuPengguna, kartuAlat);
        kolomKiri.setPrefWidth(370);
        kolomKiri.setMinWidth(370);

        // --- Kartu 3: tabel riwayat ---
        // Baris atas: kotak cari (kiri) dan jumlah data (kanan)
        cariField = new TextField();
        cariField.setPromptText("Cari peralatan");
        cariField.getStyleClass().add("kotak-cari");
        cariField.setPrefWidth(240);
        cariField.textProperty().addListener((obs, lama, baru) -> {
            String kata = baru.trim().toLowerCase();
            hasilCari.setPredicate(p -> kata.isEmpty()
                    || p.getNamaPeralatan().toLowerCase().contains(kata));
            perbaruiJumlah();
        });

        jumlahLabel = new Label();
        jumlahLabel.getStyleClass().add("status");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        HBox barisAtas = new HBox(10, cariField, pengisi, jumlahLabel);
        barisAtas.setAlignment(Pos.CENTER_LEFT);

        // Tabel
        tabel = new TableView<>(hasilCari);
        tabel.setPlaceholder(new Label("Belum ada data."));
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setFixedCellSize(60);

        // Kolom 1: dua lapis (nama tebal + keterangan abu kecil)
        TableColumn<Peralatan, String> kolomPeralatan = new TableColumn<>("Peralatan");
        kolomPeralatan.setSortable(false);
        kolomPeralatan.setPrefWidth(200);
        kolomPeralatan.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getNamaPeralatan()));
        kolomPeralatan.setCellFactory(k -> new TableCell<Peralatan, String>() {
            @Override
            protected void updateItem(String nama, boolean kosong) {
                super.updateItem(nama, kosong);
                if (kosong || nama == null) {
                    setGraphic(null);
                    return;
                }
                Peralatan p = (getTableRow() == null) ? null : getTableRow().getItem();
                int nomor = dataTabel.indexOf(p) + 1;
                Label atas = new Label(nama);
                atas.getStyleClass().add("sel-utama");
                Label bawah = new Label("Data ke-" + nomor);
                bawah.getStyleClass().add("sel-sub");
                setGraphic(new VBox(2, atas, bawah));
            }
        });

        TableColumn<Peralatan, String> kolomDaya = buatKolomTeks("Daya", "sel-biasa", p ->
                (p instanceof PeralatanDayaBesar)
                        ? ((PeralatanDayaBesar) p).getDayaWatt() + " Watt" : "-");
        kolomDaya.setPrefWidth(90);

        TableColumn<Peralatan, String> kolomKwh = buatKolomTeks("Pemakaian", "sel-tebal", p ->
                p.getPemakaianKwh() + " kWh");
        kolomKwh.setPrefWidth(110);

        TableColumn<Peralatan, String> kolomBiaya = buatKolomTeks("Estimasi Biaya", "sel-hijau", p ->
                Peralatan.formatRupiah(p.hitungBiaya(catatan.getPengguna().getTarifPerKwh())));
        kolomBiaya.setPrefWidth(120);

        // Kolom status: pil berwarna
        TableColumn<Peralatan, String> kolomStatus = new TableColumn<>("Kategori");
        kolomStatus.setSortable(false);
        kolomStatus.setPrefWidth(110);
        kolomStatus.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getKategori()));
        kolomStatus.setCellFactory(k -> new TableCell<Peralatan, String>() {
            @Override
            protected void updateItem(String kategori, boolean kosong) {
                super.updateItem(kategori, kosong);
                if (kosong || kategori == null) {
                    setGraphic(null);
                    return;
                }
                boolean besar = kategori.equals("Peralatan Daya Besar");
                Label pil = new Label(besar ? "Daya Besar" : "Biasa");
                pil.getStyleClass().addAll("pil", besar ? "pil-besar" : "pil-biasa");
                setGraphic(pil);
            }
        });

        // Kolom aksi: tombol Hapus di setiap baris
        TableColumn<Peralatan, Void> kolomAksi = new TableColumn<>("Aksi");
        kolomAksi.setSortable(false);
        kolomAksi.setPrefWidth(80);
        kolomAksi.setCellFactory(k -> new TableCell<Peralatan, Void>() {
            private final Button tombol = new Button("Hapus");

            {
                tombol.getStyleClass().add("tombol-hapus-kecil");
                tombol.setOnAction(e -> {
                    Peralatan p = getTableRow().getItem();
                    if (p != null) {
                        hapusBaris(p);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean kosong) {
                super.updateItem(item, kosong);
                setGraphic(kosong ? null : tombol);
            }
        });

        tabel.getColumns().addAll(kolomPeralatan, kolomDaya, kolomKwh, kolomBiaya, kolomStatus, kolomAksi);
        VBox.setVgrow(tabel, Priority.ALWAYS); // tabel mengisi sisa tinggi jendela

        // Nomor halaman (hanya tampilan)
        Button sebelumnya = new Button("\u2039");
        Button halaman1 = new Button("1");
        Button berikutnya = new Button("\u203A");
        sebelumnya.getStyleClass().add("hal");
        halaman1.getStyleClass().addAll("hal", "hal-aktif");
        berikutnya.getStyleClass().add("hal");
        HBox paginasi = new HBox(6, sebelumnya, halaman1, berikutnya);
        paginasi.setAlignment(Pos.CENTER);

        totalLabel = new Label("Total: 0 kWh | Estimasi biaya: Rp0");
        totalLabel.getStyleClass().add("total");
        totalLabel.setMaxWidth(Double.MAX_VALUE);

        VBox kartuRiwayat = new VBox(10, buatJudulBagian("3. Riwayat Pencatatan"),
                barisAtas, tabel, paginasi, totalLabel);
        kartuRiwayat.getStyleClass().add("kartu");
        HBox.setHgrow(kartuRiwayat, Priority.ALWAYS);
        
        // ===================== TAHAP 2: EVENT HANDLING =====================
        simpanButton.setOnAction(e -> simpanPengguna());
        tambahButton.setOnAction(e -> tambahData());

        // --- Susun semuanya: kiri form, kanan tabel ---
        HBox isi = new HBox(14, kolomKiri, kartuRiwayat);
        isi.setPadding(new Insets(15));
        VBox.setVgrow(isi, Priority.ALWAYS);

        VBox root = new VBox(header, isi);
        root.getStyleClass().add("root-app");

        Scene scene = new Scene(root, 1100, 660);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        stage.setTitle("HematEnergi");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(560);
        perbaruiJumlah();
        stage.show();
    }

    // Membuat label judul untuk tiap bagian
    private Label buatJudulBagian(String teks) {
        Label label = new Label(teks);
        label.getStyleClass().add("bagian");
        return label;
    }
    
        // Membuat kolom teks biasa. "isi" menentukan teks apa yang tampil per baris
    private TableColumn<Peralatan, String> buatKolomTeks(String judul, String kelasCss,
            Function<Peralatan, String> isi) {
        TableColumn<Peralatan, String> kolom = new TableColumn<>(judul);
        kolom.setSortable(false);
        kolom.setCellValueFactory(d -> new SimpleStringProperty(isi.apply(d.getValue())));
        kolom.setCellFactory(k -> new TableCell<Peralatan, String>() {
            @Override
            protected void updateItem(String teks, boolean kosong) {
                super.updateItem(teks, kosong);
                setText(kosong ? null : teks);
                getStyleClass().remove(kelasCss);
                if (!kosong) {
                    getStyleClass().add(kelasCss);
                }
            }
        });
        return kolom;
    }

    // Memperbarui tulisan "Menampilkan X dari Y data"
    private void perbaruiJumlah() {
        jumlahLabel.setText("Menampilkan " + hasilCari.size() + " dari " + dataTabel.size() + " data");
    }

    // Menyimpan pengguna dan membuat object CatatanListrik
    private void simpanPengguna() {
        String nama = namaPenggunaField.getText().trim();
        if (nama.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Kolom kosong", "Nama pengguna belum diisi.");
            return;
        }
        double tarif = ambilAngka(tarifField, "Tarif per kWh");
        if (tarif < 0) {
            return; // alert sudah muncul dari ambilAngka
        }

        if (catatan == null) {
            catatan = new CatatanListrik(new Pengguna(nama, tarif));
        } else {
            catatan.getPengguna().setNama(nama);
            catatan.getPengguna().setTarifPerKwh(tarif);
        }
        statusLabel.setText("Pengguna: " + nama + " | Tarif: " + Peralatan.formatRupiah(tarif) + " per kWh");
        perbaruiTampilan();
    }

    // Menambah satu data pemakaian (inheritance dipakai di sini)
    private void tambahData() {
        if (catatan == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Pengguna belum disimpan",
                    "Isi nama dan tarif, lalu klik Simpan Pengguna terlebih dahulu.");
            return;
        }
        String nama = namaAlatField.getText().trim();
        if (nama.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Kolom kosong", "Nama peralatan belum diisi.");
            return;
        }
        double daya = ambilAngka(dayaField, "Daya (Watt)");
        if (daya < 0) {
            return;
        }
        double kwh = ambilAngka(kwhField, "Pemakaian (kWh)");
        if (kwh < 0) {
            return;
        }

        int watt = (int) daya;
        Peralatan peralatan;
        if (watt >= BATAS_DAYA_BESAR) {
            peralatan = new PeralatanDayaBesar(nama, kwh, watt);
        } else {
            peralatan = new Peralatan(nama, kwh);
        }
        catatan.tambahPeralatan(peralatan);

        double biaya = peralatan.hitungBiaya(catatan.getPengguna().getTarifPerKwh());
        tampilkanAlert(Alert.AlertType.INFORMATION, "Data berhasil ditambahkan",
                peralatan.getNamaPeralatan() + " (" + peralatan.getKategori() + ")\n"
                + "Estimasi biaya: " + Peralatan.formatRupiah(biaya));

        namaAlatField.clear();
        dayaField.clear();
        kwhField.clear();
        perbaruiTampilan();
    }
    
    // Menghapus satu baris setelah pengguna mengonfirmasi
    private void hapusBaris(Peralatan p) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Hapus data");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Hapus data \"" + p.getNamaPeralatan() + "\"?");

        Optional<ButtonType> jawaban = konfirmasi.showAndWait();
        if (jawaban.isPresent() && jawaban.get() == ButtonType.OK) {
            // nomor data = posisi di daftar asli + 1 (tetap benar walau sedang dicari)
            catatan.hapusPeralatan(dataTabel.indexOf(p) + 1);
            perbaruiTampilan();
        }
    }    

    // Memperbarui isi tabel dan total di layar
    private void perbaruiTampilan() {
        dataTabel.setAll(catatan.getDaftarPeralatan());
        tabel.refresh();
        perbaruiJumlah();
        totalLabel.setText("Total: " + catatan.hitungTotalKwh() + " kWh | Estimasi biaya: "
                + Peralatan.formatRupiah(catatan.hitungTotalBiaya()));
    }

    // ===================== TAHAP 3: VALIDASI & ALERT =====================
    // Mengambil angka dari TextField. Mengembalikan -1 jika tidak valid
    private double ambilAngka(TextField field, String namaKolom) {
        String teks = field.getText().trim().replace(',', '.');
        if (teks.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Kolom kosong", namaKolom + " belum diisi.");
            return -1;
        }
        try {
            double angka = Double.parseDouble(teks);
            if (angka <= 0) {
                tampilkanAlert(Alert.AlertType.WARNING, "Angka tidak valid",
                        namaKolom + " harus lebih besar dari 0.");
                return -1;
            }
            return angka;
        } catch (NumberFormatException e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Format salah",
                    namaKolom + " harus berupa angka. Contoh: 1500 atau 2.5");
            return -1;
        }
    }

    private void tampilkanAlert(Alert.AlertType jenis, String judul, String pesan) {
        Alert alert = new Alert(jenis);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}
