package modelos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import database.MysqlConexion;
import entidades.Sucursal;

public class SucursalModel {
    private static final String SELECT = """
            SELECT id, nombre, region, provincia, distrito, direccion, fecha_registro,
                   gerente, dni_gerente, abierta FROM sucursal
            """;

    public List<Sucursal> listar() throws SQLException {
        List<Sucursal> sucursales = new ArrayList<>();
        try (Connection cn = MysqlConexion.abrir();
                PreparedStatement ps = cn.prepareStatement(SELECT + "ORDER BY id DESC");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sucursales.add(leer(rs));
            }
        }
        return sucursales;
    }

    public Sucursal buscar(int id) throws SQLException {
        try (Connection cn = MysqlConexion.abrir();
                PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    public void registrar(Sucursal sucursal) throws SQLException {
        String sql = """
                INSERT INTO sucursal (nombre, region, provincia, distrito, direccion,
                                     gerente, dni_gerente, abierta, fecha_registro)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection cn = MysqlConexion.abrir();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarCampos(ps, sucursal);
            ps.setObject(9, sucursal.fechaRegistro());
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Sucursal sucursal) throws SQLException {
        String sql = """
                UPDATE sucursal SET nombre = ?, region = ?, provincia = ?, distrito = ?,
                    direccion = ?, gerente = ?, dni_gerente = ?, abierta = ?
                WHERE id = ?
                """;
        try (Connection cn = MysqlConexion.abrir();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            asignarCampos(ps, sucursal);
            ps.setInt(9, sucursal.id());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection cn = MysqlConexion.abrir();
                PreparedStatement ps = cn.prepareStatement("DELETE FROM sucursal WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static void asignarCampos(PreparedStatement ps, Sucursal s) throws SQLException {
        ps.setString(1, s.nombre());
        ps.setString(2, s.region());
        ps.setString(3, s.provincia());
        ps.setString(4, s.distrito());
        ps.setString(5, s.direccion());
        ps.setString(6, s.gerente());
        ps.setString(7, s.dniGerente());
        ps.setBoolean(8, s.abierta());
    }

    private static Sucursal leer(ResultSet rs) throws SQLException {
        return new Sucursal(rs.getInt("id"), rs.getString("nombre"), rs.getString("region"),
                rs.getString("provincia"), rs.getString("distrito"), rs.getString("direccion"),
                rs.getObject("fecha_registro", LocalDate.class), rs.getString("gerente"),
                rs.getString("dni_gerente"), rs.getBoolean("abierta"));
    }
}
