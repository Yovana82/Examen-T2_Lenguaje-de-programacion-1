package servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;

import entidades.Sucursal;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import modelos.SucursalModel;

@WebServlet("/sucursales")
public class SucursalServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final ZoneId ZONA_PERU = ZoneId.of("America/Lima");
    private final SucursalModel modelo = new SucursalModel();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            if ("editar".equals(req.getParameter("accion"))) {
                Sucursal sucursal = modelo.buscar(leerId(req));
                if (sucursal == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    req.setAttribute("error", "No se encontró la sucursal solicitada.");
                } else {
                    req.setAttribute("edicion", sucursal);
                }
            }
        } catch (IllegalArgumentException ex) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("error", ex.getMessage());
        } catch (SQLException ex) {
            informarFallo(req, resp, ex);
        }
        mostrar(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");
        boolean editar = "actualizar".equals(accion);
        try {
            if ("eliminar".equals(accion)) {
                if (!modelo.eliminar(leerId(req))) {
                    mostrarNoEncontrada(req, resp);
                    return;
                }
                redirigir(req, resp, "eliminada");
                return;
            }
            if (!editar && !"registrar".equals(accion)) {
                throw new IllegalArgumentException("Acción no válida.");
            }
            Sucursal sucursal = validar(req, editar ? leerId(req) : 0);
            if (editar) {
                if (!modelo.actualizar(sucursal)) {
                    mostrarNoEncontrada(req, resp);
                    return;
                }
                redirigir(req, resp, "actualizada");
            } else {
                modelo.registrar(sucursal);
                redirigir(req, resp, "registrada");
            }
            return;
        } catch (IllegalArgumentException ex) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("error", ex.getMessage());
        } catch (SQLException ex) {
            informarFallo(req, resp, ex);
        }
        req.setAttribute("reintentar", editar || "registrar".equals(accion));
        mostrar(req, resp);
    }

    private void mostrarNoEncontrada(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        req.setAttribute("error", "La sucursal ya no está disponible.");
        mostrar(req, resp);
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("sucursales", modelo.listar());
        } catch (SQLException ex) {
            informarFallo(req, resp, ex);
        }
        req.getRequestDispatcher("/sucursales.jsp").forward(req, resp);
    }

    private void informarFallo(HttpServletRequest req, HttpServletResponse resp, SQLException ex) {
        getServletContext().log("Error de MySQL en el módulo de sucursales", ex);
        resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        req.setAttribute("error", "No se pudo completar la operación en MySQL. Revisa la conexión y la base dbBembos.");
    }

    private void redirigir(HttpServletRequest req, HttpServletResponse resp, String resultado) {
        resp.setStatus(HttpServletResponse.SC_SEE_OTHER);
        resp.setHeader("Location", req.getContextPath() + "/sucursales?resultado=" + resultado);
    }

    private static int leerId(HttpServletRequest req) {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ex) {
            // Se informa el mismo error para identificadores ausentes o inválidos.
        }
        throw new IllegalArgumentException("Identificador de sucursal no válido.");
    }

    private static Sucursal validar(HttpServletRequest req, int id) {
        String nombre = requerido(req, "nombre", "Nombre de la sucursal", 120);
        String region = requerido(req, "region", "Región", 80);
        String provincia = requerido(req, "provincia", "Provincia", 80);
        String distrito = requerido(req, "distrito", "Distrito", 80);
        String direccion = requerido(req, "direccion", "Dirección", 200);
        String gerente = requerido(req, "gerente", "Gerente asignado", 120);
        String dni = requerido(req, "dniGerente", "DNI del gerente", 8);
        if (!dni.matches("[0-9]{8}")) {
            throw new IllegalArgumentException("El DNI del gerente debe tener 8 dígitos.");
        }
        String estado = req.getParameter("abierta");
        if (!"true".equals(estado) && !"false".equals(estado)) {
            throw new IllegalArgumentException("Selecciona un estado válido para la sucursal.");
        }
        return new Sucursal(id, nombre, region, provincia, distrito, direccion,
                id == 0 ? LocalDate.now(ZONA_PERU) : null, gerente, dni, Boolean.parseBoolean(estado));
    }

    private static String requerido(HttpServletRequest req, String campo, String etiqueta, int maximo) {
        String parametro = req.getParameter(campo);
        String valor = parametro == null ? "" : parametro.strip();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Completa el campo «" + etiqueta + "».");
        }
        if (valor.length() > maximo) {
            throw new IllegalArgumentException("«" + etiqueta + "» admite hasta " + maximo + " caracteres.");
        }
        return valor;
    }
}
