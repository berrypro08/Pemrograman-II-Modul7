
package com.example.praktikum7.controller;

import com.example.praktikum7.model.*;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.function.Supplier;

public class Controller {
    private final TabPane tabPane = new TabPane();
    public Parent getView() {
        tabPane.getTabs().setAll(
                tabPelanggan(),
                tabBuku(),
                tabPenjualan()
        );
        return tabPane;
    }
    private HBox barisInput(String label, TextField input) {
        HBox baris = new HBox(10);
        baris.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label);
        lbl.setPrefWidth(65);
        input.setPrefWidth(140);
        baris.getChildren().addAll(lbl, input);
        return baris;
    }
    private Button buatTombol(String teks) {
        Button button = new Button(teks);
        button.setPrefWidth(65);
        return button;
    }
    private HBox buatTombolCRUD(
            Button add, Button edit, Button delete) {
        HBox tombol = new HBox(10, add, edit, delete);
        tombol.setAlignment(Pos.CENTER_LEFT);
        return tombol;
    }
    private <T> void tambahKolom(
            TableView<T> tabel, String judul, String properti) {
        TableColumn<T, Object> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(
                new PropertyValueFactory<>(properti)
        );
        kolom.setPrefWidth(150);
        tabel.getColumns().add(kolom);
    }
    private <T> Runnable buatRefresh(
            TableView<T> tabel,
            Supplier<? extends Collection<T>> sumber) {
        return () -> {
            try {
                tabel.setItems(
                        FXCollections.observableArrayList(sumber.get())
                );
            } catch (Exception e) {
                tampilkanError(e);
            }
        };
    }
    private VBox susunTampilan(
            VBox form, HBox tombol, TableView<?> tabel) {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        VBox.setVgrow(tabel, Priority.ALWAYS);
        layout.getChildren().addAll(
                form,
                tombol,
                new Label(" "),
                tabel
        );
        return layout;
    }
    private void tampilkanPesan(String pesan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informasi");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
    private void tampilkanError(Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Kesalahan");
        alert.setHeaderText("Terjadi kesalahan");
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }
    private boolean konfirmasiHapus() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText("Hapus data?");
        alert.setContentText(
                "Apakah kamu yakin ingin menghapus data ini?"
        );
        return alert.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK;
    }
    private Tab tabPelanggan() {

        TextField nama = new TextField();
        TextField email = new TextField();
        TextField telepon = new TextField();

        nama.setPromptText("Nama pelanggan");
        email.setPromptText("Email pelanggan");
        telepon.setPromptText("Nomor telepon");

        VBox form = new VBox(10,
                barisInput("Nama", nama),
                barisInput("Email", email),
                barisInput("Telepon", telepon)
        );

        TableView<Pelanggan> tabel = new TableView<>();
        tambahKolom(tabel, "Nama", "nama");
        tambahKolom(tabel, "Email", "email");
        tambahKolom(tabel, "Telepon", "telepon");

        Button add = buatTombol("Add");
        Button edit = buatTombol("Edit");
        Button delete = buatTombol("Delete");

        HBox tombol = buatTombolCRUD(add, edit, delete);

        Runnable refresh = () -> {
            try {
                tabel.setItems(
                        FXCollections.observableArrayList(
                                DatabaseConnection.getAllPelanggan()
                        )
                );
            } catch (Exception e) {
                tampilkanError(e);
            }
        };
        // Memilih data pada tabel
        tabel.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, p) -> {
                    if (p != null) {
                        nama.setText(p.getNama());
                        email.setText(p.getEmail());
                        telepon.setText(p.getTelepon());
                    }
                });

        // ADD
        add.setOnAction(e -> {
            try {
                if (nama.getText().isBlank()) {
                    tampilkanPesan("Nama harus diisi!");
                    return;
                }

                Pelanggan p = new Pelanggan(
                        0,
                        nama.getText(),
                        email.getText(),
                        telepon.getText()
                );

                DatabaseConnection.tambahPelanggan(p);

                refresh.run();

                nama.clear();
                email.clear();
                telepon.clear();

                tampilkanPesan(
                        "Data pelanggan berhasil ditambahkan."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });

        // EDIT
        edit.setOnAction(e -> {
            Pelanggan p = tabel.getSelectionModel().getSelectedItem();

            if (p == null) {
                tampilkanPesan("Pilih data yang ingin diedit!");
                return;
            }

            try {
                p.setNama(nama.getText());
                p.setEmail(email.getText());
                p.setTelepon(telepon.getText());

                DatabaseConnection.ubahPelanggan(p);
                refresh.run();

                tampilkanPesan(
                        "Data pelanggan berhasil diubah."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });

        // DELETE
        delete.setOnAction(e -> {
            Pelanggan p = tabel.getSelectionModel().getSelectedItem();

            if (p == null) {
                tampilkanPesan("Pilih data yang ingin dihapus!");
                return;
            }

            if (!konfirmasiHapus()) return;

            try {
                DatabaseConnection.hapusPelanggan(
                        p.getPelangganId()
                );

                refresh.run();

                nama.clear();
                email.clear();
                telepon.clear();

                tampilkanPesan(
                        "Data pelanggan berhasil dihapus."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });

        refresh.run();

        return new Tab(
                "Data Pelanggan",
                susunTampilan(form, tombol, tabel)
        );
    }

    // ================= TAB BUKU =================

    private Tab tabBuku() {

        TextField judul = new TextField();
        TextField penulis = new TextField();
        TextField harga = new TextField();
        TextField stok = new TextField();

        judul.setPromptText("Judul buku");
        penulis.setPromptText("Nama penulis");
        harga.setPromptText("Harga buku");
        stok.setPromptText("Jumlah stok");

        VBox form = new VBox(10,
                barisInput("Judul", judul),
                barisInput("Penulis", penulis),
                barisInput("Harga", harga),
                barisInput("Stok", stok)
        );

        TableView<Buku> tabel = new TableView<>();

        tambahKolom(tabel, "Judul", "judul");
        tambahKolom(tabel, "Penulis", "penulis");
        tambahKolom(tabel, "Harga", "harga");
        tambahKolom(tabel, "Stok", "stok");

        Button add = buatTombol("Add");
        Button edit = buatTombol("Edit");
        Button delete = buatTombol("Delete");

        HBox tombol = buatTombolCRUD(add, edit, delete);

        Runnable refresh = () -> {
            try {
                tabel.setItems(
                        FXCollections.observableArrayList(
                                DatabaseConnection.getAllBuku()
                        )
                );
            } catch (Exception e) {
                tampilkanError(e);
            }
        };

        // Memilih data pada tabel
        tabel.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, b) -> {
                    if (b != null) {
                        judul.setText(b.getJudul());
                        penulis.setText(b.getPenulis());
                        harga.setText(String.valueOf(b.getHarga()));
                        stok.setText(String.valueOf(b.getStok()));
                    }
                });

        // ADD
        add.setOnAction(e -> {
            try {
                if (judul.getText().isBlank()
                        || harga.getText().isBlank()
                        || stok.getText().isBlank()) {

                    tampilkanPesan(
                            "Judul, harga, dan stok harus diisi!"
                    );
                    return;
                }

                Buku b = new Buku(
                        0,
                        judul.getText(),
                        penulis.getText(),
                        Double.parseDouble(harga.getText()),
                        Integer.parseInt(stok.getText())
                );

                DatabaseConnection.tambahBuku(b);

                refresh.run();

                judul.clear();
                penulis.clear();
                harga.clear();
                stok.clear();

                tampilkanPesan(
                        "Data buku berhasil ditambahkan."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });
        // EDIT
        edit.setOnAction(e -> {
            Buku b = tabel.getSelectionModel().getSelectedItem();

            if (b == null) {
                tampilkanPesan("Pilih data yang ingin diedit!");
                return;
            }

            try {
                b.setJudul(judul.getText());
                b.setPenulis(penulis.getText());
                b.setHarga(Double.parseDouble(harga.getText()));
                b.setStok(Integer.parseInt(stok.getText()));

                DatabaseConnection.ubahBuku(b);
                refresh.run();

                tampilkanPesan(
                        "Data buku berhasil diubah."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });

        // DELETE
        delete.setOnAction(e -> {
            Buku b = tabel.getSelectionModel().getSelectedItem();

            if (b == null) {
                tampilkanPesan("Pilih data yang ingin dihapus!");
                return;
            }

            if (!konfirmasiHapus()) return;

            try {
                DatabaseConnection.hapusBuku(b.getBukuId());
                refresh.run();
                judul.clear();
                penulis.clear();
                harga.clear();
                stok.clear();

                tampilkanPesan(
                        "Data buku berhasil dihapus."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });

        refresh.run();

        return new Tab(
                "Data Buku",
                susunTampilan(form, tombol, tabel)
        );
    }

    // ================= TAB PENJUALAN =================

    private Tab tabPenjualan() {

        TextField jumlah = new TextField();
        TextField totalHarga = new TextField();
        TextField tanggal = new TextField();
        TextField pelangganId = new TextField();
        TextField bukuId = new TextField();

        jumlah.setPromptText("Jumlah buku");
        totalHarga.setPromptText("Total harga");
        tanggal.setPromptText("YYYY-MM-DD");
        pelangganId.setPromptText("ID pelanggan");
        bukuId.setPromptText("ID buku");

        VBox form = new VBox(10,
                barisInput("Jumlah", jumlah),
                barisInput("Total Harga", totalHarga),
                barisInput("Tanggal", tanggal),
                barisInput("ID Pelanggan", pelangganId),
                barisInput("ID Buku", bukuId)
        );

        TableView<Penjualan> tabel = new TableView<>();

        tambahKolom(tabel, "Jumlah", "jumlah");
        tambahKolom(tabel, "Total Harga", "totalHarga");
        tambahKolom(tabel, "Tanggal", "tanggal");
        tambahKolom(tabel, "ID Pelanggan", "pelangganId");
        tambahKolom(tabel, "ID Buku", "bukuId");

        Button add = buatTombol("Add");
        Button edit = buatTombol("Edit");
        Button delete = buatTombol("Delete");

        HBox tombol = buatTombolCRUD(add, edit, delete);

        Runnable refresh = () -> {
            try {
                tabel.setItems(
                        FXCollections.observableArrayList(
                                DatabaseConnection.getAllPenjualan()
                        )
                );
            } catch (Exception e) {
                tampilkanError(e);
            }
        };

        // Memilih data pada tabel
        tabel.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, p) -> {
                    if (p != null) {
                        jumlah.setText(String.valueOf(p.getJumlah()));
                        totalHarga.setText(
                                String.valueOf(p.getTotalHarga())
                        );
                        tanggal.setText(p.getTanggal().toString());
                        pelangganId.setText(
                                String.valueOf(p.getPelangganId())
                        );
                        bukuId.setText(
                                String.valueOf(p.getBukuId())
                        );
                    }
                });

        // ADD
        add.setOnAction(e -> {
            try {
                Penjualan p = new Penjualan(
                        0,
                        Integer.parseInt(jumlah.getText()),
                        Double.parseDouble(totalHarga.getText()),
                        LocalDate.parse(tanggal.getText()),
                        Integer.parseInt(pelangganId.getText()),
                        Integer.parseInt(bukuId.getText())
                );

                DatabaseConnection.tambahPenjualan(p);

                refresh.run();

                jumlah.clear();
                totalHarga.clear();
                tanggal.clear();
                pelangganId.clear();
                bukuId.clear();

                tampilkanPesan(
                        "Data penjualan berhasil ditambahkan."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });

        // EDIT
        edit.setOnAction(e -> {
            Penjualan p = tabel.getSelectionModel().getSelectedItem();

            if (p == null) {
                tampilkanPesan("Pilih data yang ingin diedit!");
                return;
            }

            try {
                p.setJumlah(Integer.parseInt(jumlah.getText()));
                p.setTotalHarga(
                        Double.parseDouble(totalHarga.getText())
                );
                p.setTanggal(LocalDate.parse(tanggal.getText()));
                p.setPelangganId(
                        Integer.parseInt(pelangganId.getText())
                );
                p.setBukuId(Integer.parseInt(bukuId.getText()));

                DatabaseConnection.ubahPenjualan(p);
                refresh.run();

                tampilkanPesan(
                        "Data penjualan berhasil diubah."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });

        // DELETE
        delete.setOnAction(e -> {
            Penjualan p = tabel.getSelectionModel().getSelectedItem();

            if (p == null) {
                tampilkanPesan("Pilih data yang ingin dihapus!");
                return;
            }

            if (!konfirmasiHapus()) return;

            try {
                DatabaseConnection.hapusPenjualan(
                        p.getPenjualanId()
                );

                refresh.run();

                jumlah.clear();
                totalHarga.clear();
                tanggal.clear();
                pelangganId.clear();
                bukuId.clear();

                tampilkanPesan(
                        "Data penjualan berhasil dihapus."
                );

            } catch (Exception ex) {
                tampilkanError(ex);
            }
        });

        refresh.run();

        return new Tab(
                "Data Penjualan",
                susunTampilan(form, tombol, tabel)
        );
    }
}
