package com.example.praktikum7.model;
import java.sql.*;
import java.util.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/praktikum7";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ================= PELANGGAN =================
    public static List<Pelanggan> getAllPelanggan() throws SQLException {
        List<Pelanggan> data = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan";
        try (Connection c = getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                data.add(new Pelanggan(
                        r.getInt("pelanggan_id"), r.getString("nama"),
                        r.getString("email"), r.getString("telepon")));
            }
        }
        return data;
    }

    public static void tambahPelanggan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan(nama,email,telepon) VALUES(?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, p.getNama());
            s.setString(2, p.getEmail());
            s.setString(3, p.getTelepon());
            s.executeUpdate();
        }
    }

    public static void ubahPelanggan(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama=?,email=?,telepon=? WHERE pelanggan_id=?";
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, p.getNama());
            s.setString(2, p.getEmail());
            s.setString(3, p.getTelepon());
            s.setInt(4, p.getPelangganId());
            s.executeUpdate();
        }
    }

    public static void hapusPelanggan(int id) throws SQLException {
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(
                     "DELETE FROM pelanggan WHERE pelanggan_id=?")) {
            s.setInt(1, id);
            s.executeUpdate();
        }
    }

    // ================= BUKU =================
    public static List<Buku> getAllBuku() throws SQLException {
        List<Buku> data = new ArrayList<>();
        try (Connection c = getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM buku")) {
            while (r.next()) {
                data.add(new Buku(
                        r.getInt("buku_id"), r.getString("judul"),
                        r.getString("penulis"), r.getDouble("harga"),
                        r.getInt("stok")));
            }
        }
        return data;
    }

    public static void tambahBuku(Buku b) throws SQLException {
        String sql = "INSERT INTO buku(judul,penulis,harga,stok) VALUES(?,?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, b.getJudul());
            s.setString(2, b.getPenulis());
            s.setDouble(3, b.getHarga());
            s.setInt(4, b.getStok());
            s.executeUpdate();
        }
    }

    public static void ubahBuku(Buku b) throws SQLException {
        String sql = "UPDATE buku SET judul=?,penulis=?,harga=?,stok=? WHERE buku_id=?";
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, b.getJudul());
            s.setString(2, b.getPenulis());
            s.setDouble(3, b.getHarga());
            s.setInt(4, b.getStok());
            s.setInt(5, b.getBukuId());
            s.executeUpdate();
        }
    }

    public static void hapusBuku(int id) throws SQLException {
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(
                     "DELETE FROM buku WHERE buku_id=?")) {
            s.setInt(1, id);
            s.executeUpdate();
        }
    }

    // ================= PENJUALAN =================
    public static List<Penjualan> getAllPenjualan() throws SQLException {
        List<Penjualan> data = new ArrayList<>();
        try (Connection c = getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM penjualan")) {
            while (r.next()) {
                data.add(new Penjualan(
                        r.getInt("penjualan_id"), r.getInt("jumlah"),
                        r.getDouble("total_harga"),
                        r.getDate("tanggal").toLocalDate(),
                        r.getInt("pelanggan_id"), r.getInt("buku_id")));
            }
        }
        return data;
    }

    public static void tambahPenjualan(Penjualan p) throws SQLException {
        String sql = "INSERT INTO penjualan(jumlah,total_harga,tanggal,pelanggan_id,buku_id) VALUES(?,?,?,?,?)";
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, p.getJumlah());
            s.setDouble(2, p.getTotalHarga());
            s.setDate(3, java.sql.Date.valueOf(p.getTanggal()));
            s.setInt(4, p.getPelangganId());
            s.setInt(5, p.getBukuId());
            s.executeUpdate();
        }
    }

    public static void ubahPenjualan(Penjualan p) throws SQLException {
        String sql = "UPDATE penjualan SET jumlah=?,total_harga=?,tanggal=?,pelanggan_id=?,buku_id=? WHERE penjualan_id=?";
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, p.getJumlah());
            s.setDouble(2, p.getTotalHarga());
            s.setDate(3, java.sql.Date.valueOf(p.getTanggal()));
            s.setInt(4, p.getPelangganId());
            s.setInt(5, p.getBukuId());
            s.setInt(6, p.getPenjualanId());
            s.executeUpdate();
        }
    }

    public static void hapusPenjualan(int id) throws SQLException {
        try (Connection c = getConnection();
             PreparedStatement s = c.prepareStatement(
                     "DELETE FROM penjualan WHERE penjualan_id=?")) {
            s.setInt(1, id);
            s.executeUpdate();
        }
    }
}
