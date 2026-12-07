package com.mycompany.sistemreservasilapanganolahraga;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.util.Optional;

public class FormReservasiController {

    @FXML private TextField fieldNama;
    @FXML private TextField fieldTelepon;
    @FXML private TextArea fieldAlamat;
    @FXML private TextArea fieldCatatan;

    @FXML private ComboBox<String> pilihanLapangan;
    @FXML private DatePicker tanggal;
    @FXML private Spinner<Integer> durasi;
    @FXML private CheckBox checkPersetujuan;

    private PengelolaReservasi pengelola;
    private Stage formStage;
    private Runnable onSaved = () -> {};
    public void setPengelola(PengelolaReservasi pengelola) {
        this.pengelola = pengelola;
    }

    public void setStage(Stage stage) {
        this.formStage = stage;
    }

    public void setOnSaved(Runnable callback) {
        this.onSaved = callback;
    }

    @FXML
    public void initialize() {

        durasi.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(
                1, 12, 1
            )
        );

        tanggal.setValue(
            java.time.LocalDate.now()
        );
    }

    public void isiPilihanLapangan() {

        pilihanLapangan.getItems().clear();

        for (Lapangan lapangan :
                pengelola.getDaftarLapangan()) {

            pilihanLapangan.getItems().add(
                lapangan.getNamaLapangan()
            );
        }
    }

    @FXML
    private void handleNamaKey(KeyEvent event) {

        if (event.getCode() == KeyCode.ENTER) {

            fieldTelepon.requestFocus();

            event.consume();
        }
    }

    @FXML
    private void handleJudulMouse(MouseEvent event) {

        if (event.getClickCount() == 2) {

            tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Informasi",
                "Form ini digunakan untuk melakukan reservasi lapangan."
            );
        }
    }

    @FXML
    private void handleCatatan(ActionEvent event) {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Catatan Reservasi");
        dialog.setHeaderText("Catatan Tambahan");
        dialog.setContentText("Masukkan catatan:");

        Optional<String> hasil = dialog.showAndWait();

        hasil.ifPresent(catatan ->
            fieldCatatan.setText(catatan)
        );
    }

    @FXML
    private void handleProses(ActionEvent event) {

        try {

            String nama = fieldNama.getText().trim();

            String nomorHP =
                fieldTelepon.getText().trim();

            String alamat =
                fieldAlamat.getText().trim();

            String namaLapangan =
                pilihanLapangan.getValue();

            if (nama.isEmpty()
                    || nomorHP.isEmpty()
                    || alamat.isEmpty()
                    || namaLapangan == null
                    || tanggal.getValue() == null) {

                tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Data Belum Lengkap",
                    "Semua kolom wajib harus diisi!"
                );

                return;
            }

            if (!nomorHP.matches("\\d{10,13}")) {

                tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Nomor HP Tidak Valid",
                    "Nomor HP harus 10 sampai 13 digit angka."
                );

                return;
            }

            if (tanggal.getValue().isBefore(
                    java.time.LocalDate.now())) {

                tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Tanggal Tidak Valid",
                    "Tanggal reservasi tidak boleh sebelum hari ini."
                );

                return;
            }

            int jumlahJam = durasi.getValue();

            if (jumlahJam < 1 || jumlahJam > 12) {

                tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Durasi Tidak Valid",
                    "Durasi harus antara 1 sampai 12 jam."
                );

                return;
            }

            if (!checkPersetujuan.isSelected()) {

                tampilkanAlert(
                    Alert.AlertType.WARNING,
                    "Persetujuan Diperlukan",
                    "Centang persetujuan terlebih dahulu."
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

                tampilkanAlert(
                    Alert.AlertType.ERROR,
                    "Kesalahan",
                    "Lapangan tidak ditemukan."
                );

                return;
            }

            Alert konfirmasi = new Alert(
                Alert.AlertType.CONFIRMATION
            );

            konfirmasi.setTitle("Konfirmasi Reservasi");

            konfirmasi.setHeaderText(
                "Periksa Kembali Data Reservasi"
            );

            konfirmasi.setContentText(
                "Nama: " + nama
                + "\nNomor HP: " + nomorHP
                + "\nLapangan: " + namaLapangan
                + "\nTanggal: " + tanggal.getValue()
                + "\nDurasi: " + jumlahJam + " jam"
                + "\n\nApakah data sudah benar?"
            );

            Optional<ButtonType> hasil =
                konfirmasi.showAndWait();

            if (!hasil.isPresent()
                    || hasil.get() != ButtonType.OK) {

                return;
            }

            Pelanggan pelanggan =
                pengelola.cariPelanggan(nomorHP);

            if (pelanggan == null) {

                pelanggan = new Pelanggan(
                    nama,
                    nomorHP,
                    alamat
                );

                pengelola.tambahPelanggan(pelanggan);

            } else {

                pelanggan.setNama(nama);
                pelanggan.setAlamat(alamat);
            }

            int totalHarga =
                lapanganDipilih.getHargaPerJam()
                * jumlahJam;

            TransaksiReservasi.prosesTransaksi(
                pelanggan,
                lapanganDipilih,
                jumlahJam
            );

            PenyimpananReservasi.catatLog(
                "Reservasi: " + nama
                + " | Lapangan: " + namaLapangan
                + " | Tanggal: " + tanggal.getValue()
                + " | Durasi: " + jumlahJam + " jam"
                + " | Catatan: " + fieldCatatan.getText()
            );

            PenyimpananReservasi.simpanData(
                pengelola.getDaftarLapangan(),
                pengelola.getDataPelanggan()
            );

            tampilkanAlert(
                Alert.AlertType.INFORMATION,
                "Reservasi Berhasil",
                "Reservasi berhasil diproses!"
                + "\n\nNama: " + nama
                + "\nLapangan: " + namaLapangan
                + "\nTanggal: " + tanggal.getValue()
                + "\nDurasi: " + jumlahJam + " jam"
                + "\nTotal Harga: Rp"
                + String.format("%,d", totalHarga)
            );

            onSaved.run();

            formStage.close();

        } catch (NumberFormatException e) {

            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Kesalahan Input",
                "Terdapat input angka yang tidak valid."
            );

        } catch (Exception e) {

            tampilkanAlert(
                Alert.AlertType.ERROR,
                "Kesalahan Sistem",
                "Terjadi kesalahan: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

        @FXML
        private void handleBatal(ActionEvent event) {

            Alert konfirmasi = new Alert(
                Alert.AlertType.CONFIRMATION
            );

            konfirmasi.setTitle("Konfirmasi");
            konfirmasi.setHeaderText("Batalkan Reservasi");

            konfirmasi.setContentText(
                "Apakah kamu yakin ingin membatalkan reservasi?"
            );

            Optional<ButtonType> hasil =
                konfirmasi.showAndWait();

            if (hasil.isPresent()
                    && hasil.get() == ButtonType.OK) {

                formStage.close();
            }
        }

        private void tampilkanAlert(
                Alert.AlertType tipe,
                String judul,
                String pesan) {

            Alert alert = new Alert(tipe);

            alert.setTitle(judul);
            alert.setHeaderText(null);
            alert.setContentText(pesan);

            alert.showAndWait();
        }
}
