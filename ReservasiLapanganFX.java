package com.mycompany.sistemreservasilapanganolahraga;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Modality;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReservasiLapanganFX extends Application {

    private Stage stage;
    private PengelolaReservasi pengelola;

    private TextArea areaData;
    private TextField fieldCari;
    private TextField fieldNama;
    private TextField fieldLokasi;
    private TextField fieldHarga;
    private ComboBox<String> comboJenis;

    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        pengelola = new PengelolaReservasi();

        PenyimpananReservasi.muatData(
                pengelola.getDaftarLapangan(),
                pengelola.getDataPelanggan()
        );

        if (pengelola.getDaftarLapangan().isEmpty()) {

            pengelola.tambahLapangan(
                    new LapanganFutsal(
                            "Futsal Arena 1",
                            "Rajabasa",
                            80000,
                            "Sintetis",
                            true
                    )
            );

            pengelola.tambahLapangan(
                    new LapanganBadminton(
                            "Badminton Hall A",
                            "Rajabasa",
                            60000,
                            "Vinyl",
                            2
                    )
            );

            pengelola.tambahLapangan(
                    new LapanganBasket(
                            "Basket Arena",
                            "Rajabasa",
                            70000,
                            "Vinyl",
                            true
                    )
            );
        }

        stage.setTitle("Sistem Reservasi Lapangan Olahraga");
        stage.setMinWidth(850);
        stage.setMinHeight(600);
        stage.setWidth(1000);
        stage.setHeight(700);

        stage.setOnCloseRequest(event -> simpanData());

        tampilkanLogin();
    }

    private void tampilkanLogin() {

        Label judul = new Label(
                "SISTEM RESERVASI LAPANGAN"
        );

        judul.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1F4E79;"
        );

        Label subjudul = new Label(
                "Silakan login untuk melanjutkan"
        );

        TextField username = new TextField();
        username.setPromptText("Masukkan username");

        PasswordField password = new PasswordField();
        password.setPromptText("Masukkan password");

        Button tombolLogin = new Button("LOGIN");

        tombolLogin.setMaxWidth(Double.MAX_VALUE);

        Label pesan = new Label();

        tombolLogin.setOnAction(event -> {

            if (username.getText().equals("admin")
                    && password.getText().equals("admin")) {

                PenyimpananReservasi.catatLog(
                        "Admin berhasil login."
                );

                tampilkanDashboard();

            } else {

                pesan.setText(
                        "Username atau password salah!"
                );
            }
        });

        VBox formLogin = new VBox(
                12,
                judul,
                subjudul,
                new Label("Username"),
                username,
                new Label("Password"),
                password,
                tombolLogin,
                pesan
        );

        formLogin.setPadding(new Insets(30));
        formLogin.setAlignment(Pos.CENTER);
        formLogin.setMaxWidth(380);

        formLogin.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15;"
        );

        StackPane root = new StackPane(formLogin);

        root.setPadding(new Insets(20));

        root.setStyle(
                "-fx-background-color: #EAF2F8;"
        );

        aturHover(tombolLogin);

        Scene sceneLogin = new Scene(root, 900, 600);

        stage.setResizable(false);
        stage.setScene(sceneLogin);
        stage.centerOnScreen();
        stage.show();
    }

    private void tampilkanDashboard() {

        Label judul = new Label(
                "DASHBOARD RESERVASI LAPANGAN"
        );

        judul.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1F4E79;"
        );

        Button tombolLogout = new Button("Logout");

        tombolLogout.setOnAction(event -> {
            simpanData();
            tampilkanLogin();
        });

        HBox header = new HBox(
                20,
                judul,
                tombolLogout
        );

        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));

        HBox.setHgrow(judul, Priority.ALWAYS);

        Button tombolSemua = new Button(
                "Daftar Lapangan"
        );

        Button tombolSimpan = new Button(
                "Simpan Data"
        );
        
        Button tombolReservasi = new Button(
                "Proses Reservasi"
        );
        
        tombolReservasi.setOnAction(event -> {
                bukaFormReservasi();
        });

        Button tombolRiwayat = new Button(
                "Riwayat Reservasi"
        );
        
        tombolSemua.setMaxWidth(Double.MAX_VALUE);
        tombolSimpan.setMaxWidth(Double.MAX_VALUE);
        tombolReservasi.setMaxWidth(Double.MAX_VALUE);
        
        tombolSemua.setOnAction(event -> tampilkanData());
        tombolSimpan.setOnAction(event -> simpanData());

        
        tombolRiwayat.setOnAction(event ->
            tampilkanRiwayat()
        );

        VBox sidebar = new VBox(
                15,
                new Label("MENU UTAMA"),
                tombolSemua,
                tombolSimpan,
                tombolReservasi,
                tombolRiwayat
        );
        
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(190);

        sidebar.setStyle(
                "-fx-background-color: #DCEAF7;"
        );

        Label labelForm = new Label(
                "TAMBAH DATA LAPANGAN"
        );

        fieldNama = new TextField();
        fieldNama.setPromptText("Nama lapangan");

        fieldLokasi = new TextField();
        fieldLokasi.setPromptText("Lokasi lapangan");

        fieldHarga = new TextField();
        fieldHarga.setPromptText("Harga per jam");

        comboJenis = new ComboBox<>();

        comboJenis.getItems().addAll(
                "Futsal",
                "Badminton",
                "Basket"
        );

        comboJenis.setPromptText(
                "Pilih jenis lapangan"
        );

        Button tombolTambah = new Button(
                "Tambah Lapangan"
        );

        tombolTambah.setOnAction(
                event -> tambahLapangan()
        );

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(15));

        form.add(new Label("Nama:"), 0, 0);
        form.add(fieldNama, 1, 0);

        form.add(new Label("Lokasi:"), 0, 1);
        form.add(fieldLokasi, 1, 1);

        form.add(new Label("Harga:"), 0, 2);
        form.add(fieldHarga, 1, 2);

        form.add(new Label("Jenis:"), 0, 3);
        form.add(comboJenis, 1, 3);

        form.add(tombolTambah, 1, 4);

        Label labelCari = new Label(
                "CARI LAPANGAN"
        );

        fieldCari = new TextField();

        fieldCari.setPromptText(
                "Ketik nama lapangan..."
        );

        areaData = new TextArea();

        areaData.setEditable(false);
        areaData.setWrapText(true);
        areaData.setPrefHeight(250);

        fieldCari.setOnKeyReleased(event ->
                cariData(fieldCari.getText())
        );

        areaData.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2) {
                tampilkanData();
            }
        });

        VBox bagianTengah = new VBox(
                12,
                labelForm,
                form,
                new Separator(),
                labelCari,
                fieldCari,
                areaData
        );

        bagianTengah.setPadding(new Insets(20));

        Label status = new Label(
                "Sistem Reservasi Lapangan Olahraga"
        );

        HBox footer = new HBox(status);

        footer.setPadding(new Insets(15));
        footer.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();

        root.setTop(header);
        root.setLeft(sidebar);
        root.setCenter(bagianTengah);
        root.setBottom(footer);

        Scene sceneDashboard = new Scene(
                root,
                1000,
                700
        );

        stage.setResizable(true);
        stage.setMinWidth(850);
        stage.setMinHeight(600);
        stage.setScene(sceneDashboard);
        stage.centerOnScreen();
        stage.show();

        tampilkanData();

        aturHover(tombolLogout);
        aturHover(tombolTambah);
        aturHover(tombolSemua);
        aturHover(tombolSimpan);
        aturHover(tombolReservasi);
        aturHover(tombolRiwayat);
    }

    private void tambahLapangan() {

        try {

            String nama = fieldNama.getText().trim();
            String lokasi = fieldLokasi.getText().trim();

            int harga = Integer.parseInt(
                    fieldHarga.getText().trim()
            );

            String jenis = comboJenis.getValue();

            if (nama.isEmpty()
                    || lokasi.isEmpty()
                    || jenis == null
                    || harga <= 0) {

                tampilkanPesan(
                        "Semua data harus diisi dengan benar."
                );

                return;
            }

            Lapangan lapangan;

            if (jenis.equals("Futsal")) {

                lapangan = new LapanganFutsal(
                        nama,
                        lokasi,
                        harga,
                        "Sintetis",
                        true
                );

            } else if (jenis.equals("Badminton")) {

                lapangan = new LapanganBadminton(
                        nama,
                        lokasi,
                        harga,
                        "Vinyl",
                        2
                );

            } else {

                lapangan = new LapanganBasket(
                        nama,
                        lokasi,
                        harga,
                        "Vinyl",
                        true
                );
            }

            pengelola.tambahLapangan(lapangan);

            PenyimpananReservasi.catatLog(
                    "Menambahkan lapangan: " + nama
            );

            tampilkanData();

            fieldNama.clear();
            fieldLokasi.clear();
            fieldHarga.clear();
            comboJenis.setValue(null);

            tampilkanPesan(
                    "Data lapangan berhasil ditambahkan!"
            );

        } catch (NumberFormatException e) {

            tampilkanPesan(
                    "Harga harus berupa angka!"
            );
        }
    }

    private void tampilkanFormReservasi() {

        Stage formStage = new Stage();
        formStage.setTitle("Form Reservasi Pelanggan");

        Label judul = new Label("FORM RESERVASI PELANGGAN");

        judul.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1F4E79;"
        );

        TextField nama = new TextField();
        nama.setPromptText("Nama pelanggan");

        TextField telepon = new TextField();
        telepon.setPromptText("Nomor HP");

        TextField alamat = new TextField();
        alamat.setPromptText("Alamat pelanggan");

        ComboBox<String> pilihanLapangan = new ComboBox<>();

        for (Lapangan lapangan :
                pengelola.getDaftarLapangan()) {

            pilihanLapangan.getItems().add(
                    lapangan.getNamaLapangan()
            );
        }

        pilihanLapangan.setPromptText("Pilih lapangan");

        DatePicker tanggal = new DatePicker(
                java.time.LocalDate.now()
        );

        Spinner<Integer> durasi =
                new Spinner<>(1, 12, 1);

        Button tombolProses =
                new Button("Proses Reservasi");

        Button tombolBatal =
                new Button("Batal");

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(15);
        form.setPadding(new Insets(20));

        form.add(new Label("Nama:"), 0, 0);
        form.add(nama, 1, 0);

        form.add(new Label("Nomor HP:"), 0, 1);
        form.add(telepon, 1, 1);

        form.add(new Label("Alamat:"), 0, 2);
        form.add(alamat, 1, 2);

        form.add(new Label("Lapangan:"), 0, 3);
        form.add(pilihanLapangan, 1, 3);

        form.add(new Label("Tanggal:"), 0, 4);
        form.add(tanggal, 1, 4);

        form.add(new Label("Durasi:"), 0, 5);
        form.add(durasi, 1, 5);

        HBox tombol = new HBox(
                12,
                tombolProses,
                tombolBatal
        );

        tombol.setAlignment(Pos.CENTER);

        VBox root = new VBox(
                15,
                judul,
                form,
                tombol
        );

        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        root.setStyle(
                "-fx-background-color: #EAF2F8;"
        );

        tombolProses.setOnAction(event -> {

            String namaPelanggan =
                    nama.getText().trim();

            String nomorHP =
                    telepon.getText().trim();

            String alamatPelanggan =
                    alamat.getText().trim();

            String namaLapangan =
                    pilihanLapangan.getValue();

            if (namaPelanggan.isEmpty()
                    || nomorHP.isEmpty()
                    || alamatPelanggan.isEmpty()
                    || namaLapangan == null
                    || tanggal.getValue() == null) {

                tampilkanPesan(
                        "Semua data harus diisi!"
                );
                return;
            }

            if (!nomorHP.matches("[0-9]+")) {
                tampilkanPesan(
                        "Nomor HP harus berupa angka!"
                );
                return;
            }

            if (tanggal.getValue().isBefore(
                    java.time.LocalDate.now())) {

                tampilkanPesan(
                        "Tanggal tidak boleh sebelum hari ini!"
                );
                return;
            }

            Lapangan lapanganDipilih = null;

            for (Lapangan lapangan :
                    pengelola.getDaftarLapangan()) {

                if (lapangan.getNamaLapangan()
                        .equals(namaLapangan)) {

                    lapanganDipilih = lapangan;
                    break;
                }
            }

            if (lapanganDipilih == null) {
                tampilkanPesan(
                        "Lapangan tidak ditemukan!"
                );
                return;
            }

            Pelanggan pelanggan =
                    pengelola.cariPelanggan(nomorHP);

            if (pelanggan == null) {

                pelanggan = new Pelanggan(
                        namaPelanggan,
                        nomorHP,
                        alamatPelanggan
                );

                pengelola.tambahPelanggan(pelanggan);

            } else {

                pelanggan.setNama(namaPelanggan);
                pelanggan.setAlamat(alamatPelanggan);
            }

            int jumlahJam = durasi.getValue();

            int totalHarga =
                    lapanganDipilih.getHargaPerJam()
                    * jumlahJam;

            String tanggalReservasi =
                    tanggal.getValue().toString();

            TransaksiReservasi.prosesTransaksi(
                    pelanggan,
                    lapanganDipilih,
                    jumlahJam
            );

            PenyimpananReservasi.catatLog(
                    "Reservasi: " + namaPelanggan
                    + " | Lapangan: " + namaLapangan
                    + " | Tanggal: " + tanggalReservasi
                    + " | Durasi: " + jumlahJam + " jam"
            );

            simpanData();

            Alert bukti = new Alert(
                    Alert.AlertType.INFORMATION
            );

            bukti.setTitle("Reservasi Berhasil");

            bukti.setHeaderText(
                    "RESERVASI BERHASIL DIPROSES"
            );

            bukti.setContentText(
                    "Nama: " + namaPelanggan
                    + "\nNomor HP: " + nomorHP
                    + "\nAlamat: " + alamatPelanggan
                    + "\nLapangan: " + namaLapangan
                    + "\nTanggal: " + tanggalReservasi
                    + "\nDurasi: " + jumlahJam + " jam"
                    + "\nTotal Harga: Rp"
                    + String.format("%,d", totalHarga)
            );

            bukti.showAndWait();

            formStage.close();
        });

        tombolBatal.setOnAction(
                event -> formStage.close()
        );

        Scene scene = new Scene(root, 550, 550);

        formStage.setScene(scene);
        formStage.setResizable(false);
        formStage.show();
    }

    
    private void tampilkanData() {

        StringBuilder hasil = new StringBuilder();

        hasil.append(
                "========== DAFTAR LAPANGAN ==========\n\n"
        );

        int nomor = 1;

        for (Lapangan lapangan :
                pengelola.getDaftarLapangan()) {

            hasil.append(nomor++)
                    .append(". ")
                    .append(lapangan.getNamaLapangan())
                    .append("\n");

            hasil.append("   Lokasi: ")
                    .append(lapangan.getLokasi())
                    .append("\n");

            hasil.append("   Harga: Rp")
                    .append(lapangan.getHargaPerJam())
                    .append("/jam\n\n");
        }

        hasil.append("Total lapangan: ")
                .append(
                    pengelola.getDaftarLapangan().size()
                );

        areaData.setText(hasil.toString());
    }

    private void cariData(String kataKunci) {

        StringBuilder hasil = new StringBuilder();

        for (Lapangan lapangan :
                pengelola.getDaftarLapangan()) {

            if (lapangan.getNamaLapangan()
                    .toLowerCase()
                    .contains(kataKunci.toLowerCase())) {

                hasil.append(
                        lapangan.getNamaLapangan()
                );

                hasil.append("\nLokasi: ")
                        .append(lapangan.getLokasi());

                hasil.append("\nHarga: Rp")
                        .append(lapangan.getHargaPerJam());

                hasil.append("\n\n");
            }
        }

        if (hasil.length() == 0) {

            hasil.append(
                    "Data lapangan tidak ditemukan."
            );
        }

        areaData.setText(hasil.toString());
    }

    private void simpanData() {

        PenyimpananReservasi.simpanData(
                pengelola.getDaftarLapangan(),
                pengelola.getDataPelanggan()
        );

        PenyimpananReservasi.catatLog(
                "Data lapangan dan pelanggan disimpan."
        );
    }


    private void tampilkanRiwayat() {

        TextArea areaRiwayat = new TextArea();

        areaRiwayat.setEditable(false);
        areaRiwayat.setWrapText(true);

        try {

            Path file = Path.of("riwayat_aktivitas.txt");

            if (Files.exists(file)) {

                String isi = Files.readString(file);
                areaRiwayat.setText(isi);

            } else {

                areaRiwayat.setText(
                        "Belum ada riwayat aktivitas."
                );
            }

        } catch (IOException e) {

            areaRiwayat.setText(
                    "Gagal membaca riwayat: " + e.getMessage()
            );
        }

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("Riwayat Reservasi");
        alert.setHeaderText("RIWAYAT AKTIVITAS");

        alert.getDialogPane().setContent(areaRiwayat);
        alert.getDialogPane().setPrefSize(650, 450);

        alert.showAndWait();
    }
    
    private void tampilkanPesan(String pesan) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle("Informasi");
        alert.setHeaderText(null);
        alert.setContentText(pesan);

        alert.showAndWait();
    }

    private void aturHover(Button tombol) {

        tombol.setOnMouseEntered(
                (MouseEvent event) -> {

                    tombol.setStyle(
                            "-fx-background-color: #2980B9;" +
                            "-fx-text-fill: white;"
                    );
                }
        );

        tombol.setOnMouseExited(
                (MouseEvent event) -> {

                    tombol.setStyle("");
                }
        );
    }
    
    
    private void bukaFormReservasi() {

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/com/mycompany/sistemreservasilapanganolahraga/FormReservasi.fxml"
                )
            );

            Parent root = loader.load();

            FormReservasiController controller =
                loader.getController();

            controller.setPengelola(pengelola);

            Stage formStage = new Stage();

            controller.setStage(formStage);

            controller.isiPilihanLapangan();

            formStage.setTitle("Form Reservasi Pelanggan");
            formStage.initOwner(stage);
            formStage.initModality(Modality.APPLICATION_MODAL);

            formStage.setScene(new Scene(root));
            formStage.showAndWait();

        } catch (Exception e) {

            tampilkanPesan(
                "Gagal membuka form reservasi: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }


    public static void main(String[] args) {
        launch(args);
    }
}