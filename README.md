# Bembos · Gestión de sucursales

Proyecto web de Eclipse para Java 25 y Tomcat 11. El módulo de sucursales usa Servlet, JSP y MySQL mediante JDBC. Incluye MySQL Connector/J.

## Preparación local

1. En MySQL Workbench, conéctate al servidor local y ejecuta [database/bembos.sql](database/bembos.sql). El script crea `dbBembos` y la tabla `sucursal`.
2. Importa `Semana01-viernes` en Eclipse mediante **File → Import → Existing Projects into Workspace**. Comprueba que el proyecto apunte a Tomcat 11 y al JDK 25.
3. La conexión local está configurada en `MysqlConexion.java` con el usuario `root`, la contraseña `1234` y la URL `jdbc:mysql://127.0.0.1:3306/dbBembos`.
4. Ejecuta el proyecto con **Run As → Run on Server** y abre `http://localhost:8080/Semana01-viernes/sucursales`.

El DNI debe contener 8 dígitos. El estado **Abierta** se guarda como verdadero y **Cerrada** como falso. Al registrar, el servidor asigna la fecha actual de Perú. La edición conserva la fecha original.
