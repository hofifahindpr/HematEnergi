/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hematenergi;

import com.mycompany.hematenergi.model.PenyimpananData;
import com.mycompany.hematenergi.model.CatatanListrik;
import com.mycompany.hematenergi.model.Peralatan;
import com.mycompany.hematenergi.model.Pengguna;
import java.io.IOException;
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
import javafx.scene.control.PasswordField;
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
import com.mycompany.hematenergi.controller.HematEnergiController;

public class HematEnergiGUI extends Application {

    private static final int MIN_PANJANG_PASSWORD = 6;
    private static final int MAX_PANJANG_USERNAME = 30;

    private Stage stage;

    // Data pengguna yang sedang login. null kalau belum login
    private CatatanListrik catatan;

    // Komponen yang perlu diakses dari banyak method
    private TextField tarifField;
    private TextField batasField;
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

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("HematEnergi");
        stage.setMinWidth(1000);
        stage.setMinHeight(560);
        tampilkanLogin();
        stage.show();
    }

    // ===================== LOGIN / DAFTAR / LOGOUT =====================
    // Membuat header hijau. "kanan" (boleh null) ditaruh di sisi kanan
    private HBox buatHeader(javafx.scene.Node kanan) {
        Label judul = new Label("HematEnergi");
        judul.getStyleClass().add("judul");
        Label subjudul = new Label("Pencatatan & Estimasi Listrik Rumah Tangga");
        subjudul.getStyleClass().add("subjudul");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        HBox header = new HBox(new VBox(2, judul, subjudul), pengisi);
        if (kanan != null) {
            header.getChildren().add(kanan);
        }
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");
        return header;
    }

    private void pasangScene(VBox root) {
        root.getStyleClass().add("root-app");
        Scene scene = new Scene(root, 1100, 660);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
    }

    // Layar masuk / daftar. Satu kartu, mode diganti lewat tombol di bawahnya
    private void tampilkanLogin() {
        catatan = null;

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(240);
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        PasswordField ulangField = new PasswordField();
        ulangField.setPromptText("Ulangi password");
        TextField tarifBaruField = new TextField();
        tarifBaruField.setPromptText("1500");
        TextField batasBaruField = new TextField();
        batasBaruField.setText(String.valueOf(Peralatan.BATAS_DAYA_BESAR));

        Label judulKartu = new Label();
        judulKartu.getStyleClass().add("bagian");
        Button aksiButton = new Button();
        aksiButton.getStyleClass().add("tombol-utama");
        aksiButton.setMaxWidth(Double.MAX_VALUE);
        aksiButton.setDefaultButton(true);
        Button modeButton = new Button();
        modeButton.getStyleClass().add("tombol-link");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        Label ulangLabel = new Label("Ulangi password");
        Label tarifLabel = new Label("Tarif per kWh (Rp)");
        Label batasLabel = new Label("Batas daya besar (Watt)");
        form.add(new Label("Username"), 0, 0);
        form.add(usernameField, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(passwordField, 1, 1);
        form.add(ulangLabel, 0, 2);
        form.add(ulangField, 1, 2);
        form.add(tarifLabel, 0, 3);
        form.add(tarifBaruField, 1, 3);
        form.add(batasLabel, 0, 4);
        form.add(batasBaruField, 1, 4);

        javafx.scene.Node[] khususDaftar = {ulangLabel, ulangField, tarifLabel,
            tarifBaruField, batasLabel, batasBaruField};
        boolean[] daftar = {false};
        Runnable aturMode = () -> {
            for (javafx.scene.Node n : khususDaftar) {
                n.setVisible(daftar[0]);
                n.setManaged(daftar[0]);
            }
            judulKartu.setText(daftar[0] ? "Buat Akun Baru" : "Masuk");
            aksiButton.setText(daftar[0] ? "Daftar" : "Masuk");
            modeButton.setText(daftar[0] ? "Sudah punya akun? Masuk" : "Belum punya akun? Daftar");
        };
        aturMode.run();
        modeButton.setOnAction(e -> {
            daftar[0] = !daftar[0];
            aturMode.run();
        });
        aksiButton.setOnAction(e -> {
            if (daftar[0]) {
                prosesDaftar(usernameField, passwordField, ulangField, tarifBaruField, batasBaruField);
            } else {
                prosesMasuk(usernameField, passwordField);
            }
        });
        
        

        VBox kartu = new VBox(12, judulKartu, form, aksiButton, modeButton);
        kartu.getStyleClass().add("kartu");
        kartu.setMaxWidth(420);
        kartu.setPadding(new Insets(22));

        VBox tengah = new VBox(kartu);
        tengah.setAlignment(Pos.CENTER);
        VBox.setVgrow(tengah, Priority.ALWAYS);

        VBox root = new VBox(buatHeader(null), tengah);
        pasangScene(root);
        usernameField.requestFocus();
    }

    private void prosesMasuk(TextField usernameField, PasswordField passwordField) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        try {
            boolean berhasil = controller.login(username, password);

            if (!berhasil) {
                tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Gagal masuk",
                    "Username atau password salah."
                );
                passwordField.clear();
                return;
            }

            catatan = controller.getCatatan();

        } catch (IOException ex) {
            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Gagal membaca data",
                ex.getMessage()
            );
            return;
        }

        tampilkanUtama();
    }

    private void prosesDaftar(TextField usernameField, PasswordField passwordField,
            PasswordField ulangField, TextField tarifBaruField, TextField batasBaruField) {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Kolom kosong", "Username belum diisi.");
            return;
        }
        if (username.length() > MAX_PANJANG_USERNAME) {
            tampilkanAlert(Alert.AlertType.WARNING, "Username terlalu panjang",
                    "Username maksimal " + MAX_PANJANG_USERNAME + " karakter.");
            return;
        }
        if (passwordField.getText().length() < MIN_PANJANG_PASSWORD) {
            tampilkanAlert(Alert.AlertType.WARNING, "Password terlalu pendek",
                    "Password minimal " + MIN_PANJANG_PASSWORD + " karakter.");
            return;
        }
        if (!passwordField.getText().equals(ulangField.getText())) {
            tampilkanAlert(Alert.AlertType.WARNING, "Password tidak sama",
                    "Password dan ulangi password harus sama.");
            return;
        }
        double tarif = ambilAngka(tarifBaruField, "Tarif per kWh");
        if (tarif < 0) {
            return;
        }
        int batas = ambilBatas(batasBaruField);
        if (batas < 0) {
            return;
        }

    try {
        catatan = controller.daftar(
            username,
            passwordField.getText(),
            tarif,
            batas
        );

    } catch (IllegalArgumentException ex) {
        tampilkanAlert(
            Alert.AlertType.WARNING,
            "Username dipakai",
            ex.getMessage()
        );
        return;

    } catch (IOException ex) {
        tampilkanAlert(
            Alert.AlertType.ERROR,
            "Gagal menyimpan akun",
            ex.getMessage()
        );
        return;
    }

    tampilkanUtama();
    
    }

    // Data sudah tersimpan tiap perubahan, jadi keluar cukup kembali ke layar login
    private void keluar() {
        dataTabel.clear();
        controller.logout();
        catatan = null;
        tampilkanLogin();
    }

    // Menyimpan data pengguna yang sedang login ke file
    private boolean simpanKeFile() {
        try {
            controller.simpan();
            return true;

        } catch (IOException ex) {
            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Gagal menyimpan data",
                "Perubahan belum tersimpan:\n" + ex.getMessage()
            );
            return false;
        }
    }

    // Batas daya besar harus bilangan bulat > 0. Mengembalikan -1 jika tidak valid
    private int ambilBatas(TextField field) {
        double angka = ambilAngka(field, "Batas daya besar");
        if (angka < 0) {
            return -1;
        }
        if (angka != Math.floor(angka) || angka > Integer.MAX_VALUE) {
            tampilkanAlert(Alert.AlertType.WARNING, "Angka tidak valid",
                    "Batas daya besar harus bilangan bulat. Contoh: 500");
            return -1;
        }
        return (int) angka;
    }

    // ===================== TAHAP 1: DESAIN ANTARMUKA =====================
    private void tampilkanUtama() {
        // --- Header: nama pengguna + tombol keluar ---
        Label halo = new Label("Halo, " + catatan.getPengguna().getNama());
        halo.getStyleClass().add("subjudul");
        Button keluarButton = new Button("Keluar / Ganti Akun");
        keluarButton.getStyleClass().add("tombol-keluar");
        keluarButton.setOnAction(e -> keluar());
        HBox kanan = new HBox(12, halo, keluarButton);
        kanan.setAlignment(Pos.CENTER_RIGHT);
        HBox header = buatHeader(kanan);

        // --- Kartu 1: pengaturan (username tetap, tarif dan batas bisa diubah) ---
        tarifField = new TextField(formatAngka(catatan.getPengguna().getTarifPerKwh()));
        tarifField.setPromptText("1500");
        tarifField.setPrefWidth(200);
        batasField = new TextField(String.valueOf(catatan.getPengguna().getBatasDayaBesar()));
        batasField.setPromptText("500");
        batasField.setPrefWidth(200);
        Button simpanButton = new Button("Simpan Pengaturan");
        simpanButton.getStyleClass().add("tombol-utama");

        GridPane formPengguna = new GridPane();
        formPengguna.setHgap(10);
        formPengguna.setVgap(8);
        formPengguna.add(new Label("Tarif per kWh (Rp)"), 0, 0);
        formPengguna.add(tarifField, 1, 0);
        formPengguna.add(new Label("Batas daya besar (Watt)"), 0, 1);
        formPengguna.add(batasField, 1, 1);
        formPengguna.add(simpanButton, 1, 2);

        statusLabel = new Label();
        statusLabel.getStyleClass().add("status");
        statusLabel.setWrapText(true);
        perbaruiStatus();

        VBox kartuPengguna = new VBox(10, buatJudulBagian("1. Pengaturan"), formPengguna, statusLabel);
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
        hasilCari.setPredicate(p -> true);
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
                p.getDayaWatt() + " Watt");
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
        simpanButton.setOnAction(e -> simpanPengaturan());
        tambahButton.setOnAction(e -> tambahData());

        // --- Susun semuanya: kiri form, kanan tabel ---
        HBox isi = new HBox(14, kolomKiri, kartuRiwayat);
        isi.setPadding(new Insets(15));
        VBox.setVgrow(isi, Priority.ALWAYS);

        VBox root = new VBox(header, isi);
        pasangScene(root);
        perbaruiTampilan();
    }

    // Angka tanpa ".0" di belakang kalau bulat (1500.0 -> 1500)
    private static String formatAngka(double angka) {
        return angka == Math.floor(angka) ? String.valueOf((long) angka) : String.valueOf(angka);
    }

    private void perbaruiStatus() {
        Pengguna u = catatan.getPengguna();
        statusLabel.setText("Tarif: " + Peralatan.formatRupiah(u.getTarifPerKwh()) + " per kWh\n"
                + "Daya besar: mulai " + u.getBatasDayaBesar() + " Watt");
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

    // Menyimpan tarif dan batas daya besar. Jenis semua peralatan ikut dihitung ulang
    private void simpanPengaturan() {
        double tarif = ambilAngka(tarifField, "Tarif per kWh");
        if (tarif < 0) {
            return; // alert sudah muncul dari ambilAngka
        }
        int batas = ambilBatas(batasField);
        if (batas < 0) {
            return;
        }
        controller.ubahPengaturan(tarif, batas);

        if (simpanKeFile()) {
            perbaruiStatus();
            perbaruiTampilan();
        }
    }

    // Menambah satu data pemakaian (inheritance dipakai di sini)
    private void tambahData() {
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

        try {
            controller.tambahPeralatan(
                nama, (int) daya, kwh
            );

            if (!simpanKeFile()) {
                return;
            }

        } catch (IllegalArgumentException ex) {
            tampilkanAlert(
                Alert.AlertType.WARNING,
                "Data tidak valid",
                ex.getMessage()
            );
            return;
        }

        Peralatan peralatan = catatan.getDaftarPeralatan()
                .get(catatan.getDaftarPeralatan().size() - 1);

        double biaya = peralatan.hitungBiaya(
                catatan.getPengguna().getTarifPerKwh()
        );

        tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Data berhasil ditambahkan",
                peralatan.getNamaPeralatan() + " (" + peralatan.getKategori() + ")\n"
                + "Estimasi biaya: " + Peralatan.formatRupiah(biaya)
        );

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
            // Hapus data melalui Controller
            controller.hapusPeralatan(dataTabel.indexOf(p) + 1);

            if (!simpanKeFile()) {
                return;
            }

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
    
    private final HematEnergiController controller =
        new HematEnergiController();
}
