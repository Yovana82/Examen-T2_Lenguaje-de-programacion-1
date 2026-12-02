<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entidades.Sucursal,java.util.List,jakarta.servlet.http.HttpServletRequest" %>
<%!
    private String html(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private String campo(HttpServletRequest req, boolean reintentar, String nombre, String original) {
        return html(reintentar ? req.getParameter(nombre) : original);
    }
%>
<%
    List<?> sucursales = (List<?>) request.getAttribute("sucursales");
    Sucursal edicion = (Sucursal) request.getAttribute("edicion");
    boolean reintentar = Boolean.TRUE.equals(request.getAttribute("reintentar"));
    boolean editando = edicion != null || (reintentar && "actualizar".equals(request.getParameter("accion")));
    String ruta = html(request.getContextPath()) + "/sucursales";
    String estado = campo(request, reintentar, "abierta", edicion == null ? "" : String.valueOf(edicion.abierta()));
    String resultado = request.getParameter("resultado");
    String confirmacion = "";
    if ("registrada".equals(resultado)) confirmacion = "Sucursal registrada.";
    if ("actualizada".equals(resultado)) confirmacion = "Sucursal actualizada.";
    if ("eliminada".equals(resultado)) confirmacion = "Sucursal eliminada.";
%>
<!doctype html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Bembos  Gestion de sucursales</title>
    <link rel="stylesheet" href="<%= html(request.getContextPath()) %>/sucursales.css">
</head>
<body>
    <header><div class="contenedor"><strong>BEMBOS</strong><h1>Gestion de sucursales</h1></div></header>
    <main class="contenedor">
        <% if (request.getAttribute("error") != null) { %>
            <p class="aviso error" role="alert"><%= html((String) request.getAttribute("error")) %></p>
        <% } else if (!confirmacion.isEmpty()) { %>
            <p class="aviso" role="status"><%= confirmacion %></p>
        <% } %>
        <section class="panel">
            <h2><%= editando ? "Editar sucursal" : "Registrar sucursal" %></h2>
            <form method="post" action="<%= ruta %>">
                <input type="hidden" name="accion" value="<%= editando ? "actualizar" : "registrar" %>">
                <% if (editando) { %>
                    <input type="hidden" name="id" value="<%= campo(request, reintentar, "id", edicion == null ? "" : String.valueOf(edicion.id())) %>">
                <% } %>
                <div class="campos">
                    <label>Nombre de la sucursal
                        <input name="nombre" required maxlength="120" value="<%= campo(request, reintentar, "nombre", edicion == null ? "" : edicion.nombre()) %>">
                    </label>
                    <label>Region
                        <input name="region" required maxlength="80" value="<%= campo(request, reintentar, "region", edicion == null ? "" : edicion.region()) %>">
                    </label>
                    <label>Provincia
                        <input name="provincia" required maxlength="80" value="<%= campo(request, reintentar, "provincia", edicion == null ? "" : edicion.provincia()) %>">
                    </label>
                    <label>Distrito
                        <input name="distrito" required maxlength="80" value="<%= campo(request, reintentar, "distrito", edicion == null ? "" : edicion.distrito()) %>">
                    </label>
                    <label class="ancho">Direccion
                        <input name="direccion" required maxlength="200" value="<%= campo(request, reintentar, "direccion", edicion == null ? "" : edicion.direccion()) %>">
                    </label>
                    <label>Gerente asignado
                        <input name="gerente" required maxlength="120" value="<%= campo(request, reintentar, "gerente", edicion == null ? "" : edicion.gerente()) %>">
                    </label>
                    <label>DNI del gerente
                        <input name="dniGerente" required inputmode="numeric" maxlength="8" pattern="[0-9]{8}" title="Ingresa 8 digitos" value="<%= campo(request, reintentar, "dniGerente", edicion == null ? "" : edicion.dniGerente()) %>">
                    </label>
                    <label>Estado de la sucursal
                        <select name="abierta" required>
                            <option value="">Selecciona un estado</option>
                            <option value="true" <%= "true".equals(estado) ? "selected" : "" %>>Abierta</option>
                            <option value="false" <%= "false".equals(estado) ? "selected" : "" %>>Cerrada</option>
                        </select>
                    </label>
                </div>
                <p class="fecha">Fecha de registro: <%= edicion != null ? edicion.fechaRegistro() :
                        editando ? "Se conserva la fecha original." : "Se asigna automÃ¡ticamente al guardar." %></p>
                <div class="acciones">
                    <button type="submit"><%= editando ? "Guardar cambios" : "Registrar sucursal" %></button>
                    <% if (editando) { %><a href="<%= ruta %>">Cancelar</a><% } %>
                </div>
            </form>
        </section>
        <section class="panel">
            <h2>Sucursales registradas</h2>
            <% if (sucursales == null) { %>
                <p>No se pudo cargar la lista.</p>
            <% } else if (sucursales.isEmpty()) { %>
                <p>AÃºn no hay sucursales registradas.</p>
            <% } else { %>
                <div class="tabla" tabindex="0" role="region" aria-label="Listado de sucursales">
                    <table>
                        <thead><tr><th>ID</th><th>Sucursal</th><th>Region</th><th>Provincia</th><th>Distrito</th>
                            <th>Direccion</th><th>Registro</th><th>Gerente</th><th>DNI</th><th>Estado</th><th>Acciones</th></tr></thead>
                        <tbody>
                        <% for (Object item : sucursales) { Sucursal s = (Sucursal) item; %>
                            <tr>
                                <td><%= s.id() %></td><th scope="row"><%= html(s.nombre()) %></th>
                                <td><%= html(s.region()) %></td><td><%= html(s.provincia()) %></td>
                                <td><%= html(s.distrito()) %></td><td><%= html(s.direccion()) %></td>
                                <td><%= s.fechaRegistro() %></td><td><%= html(s.gerente()) %></td>
                                <td><%= html(s.dniGerente()) %></td><td><%= s.abierta() ? "Abierta" : "Cerrada" %></td>
                                <td><div class="acciones">
                                    <a href="<%= ruta %>?accion=editar&amp;id=<%= s.id() %>">Editar</a>
                                    <form method="post" action="<%= ruta %>" onsubmit="return confirm('Â¿Eliminar esta sucursal?');">
                                        <input type="hidden" name="accion" value="eliminar">
                                        <input type="hidden" name="id" value="<%= s.id() %>">
                                        <button class="eliminar" type="submit">Eliminar</button>
                                    </form>
                                </div></td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            <% } %>
        </section>
    </main>
</body>
</html>

