# AulaAll
AulaAll - Sergio Arango y Juan Echeverri

Software de escritorio (Java 17 + JavaFX + MySQL) con material de estudio corto y un modo de lectura
sin distracciones para estudiantes de la UAM.

## Cómo ejecutarlo

1. **Base de datos** (MySQL 8 o superior). Desde la carpeta `src/main/resources/sql`:
   ```
   mysql -u root -p < 01_crear_tablas.sql
   mysql -u root -p < 02_datos_prueba.sql
   ```
2. **Credenciales**: crea un archivo `aulaall-db.properties` en la raíz del proyecto (ya está en
   `.gitignore`, así cada uno pone su propia contraseña sin subirla):
   ```
   db.url=jdbc:mysql://localhost:3306/aulaall?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota&characterEncoding=UTF-8
   db.usuario=root
   db.contrasenia=TU_CONTRASEÑA
   ```
3. **Ejecutar**: en IntelliJ, botón Run sobre `aulaall.Main`, o por consola `mvn javafx:run`.
4. **Pruebas**: `mvn test`. Las pruebas de integración (`BaseDatosIntegracionTest`) sólo corren si hay
   conexión con la base de datos; crean sus propios datos y los borran al terminar.

Usuarios de prueba: ver el encabezado de `src/main/resources/sql/02_datos_prueba.sql`.
Los estudiantes también pueden crear su cuenta desde "¿No tienes cuenta? Regístrate".

Tipografía: la interfaz usa **Lexend** si está instalada en Windows o si se copian sus archivos
(`Lexend-Regular.ttf`, `Lexend-Bold.ttf`) en `src/main/resources/fuentes/`; si no, usa Segoe UI.

## Estructura

| Paquete | Contenido |
|---|---|
| `aulaall` | `Main` (punto de entrada) y `AulaAllApp` (ventana, navegación, verificación de SO) |
| `aulaall.modelo.entidades` | `Rol`, `Usuario`, `Area`, `Material`, `Favorito`, `Lectura` |
| `aulaall.modelo.dao` | `ConexionBD` y un DAO por tabla, con consultas parametrizadas |
| `aulaall.controlador` | Lógica de cada pantalla (`Login`, `Catalogo`, `Lectura`, `Favoritos`, `Docente`) |
| `aulaall.vista` | Pantallas JavaFX y `Componentes` compartidos; el login está en `templates/login-view.fxml` |
| `aulaall.util` | `CifradoContrasenia` (BCrypt), `SesionActual`, `Validador` |

## Requisitos implementados

| Requisito | Dónde |
|---|---|
| RF-01 Iniciar sesión con correo institucional | `LoginControlador`, `UsuarioDAO.buscarPorEmail` |
| RF-02 Filtrar por área | `VentanaCatalogo` (chips de área), `MaterialDAO.buscar` |
| RF-03 Catálogo | `VentanaCatalogo`, `CatalogoControlador.consultar` |
| RF-04 Búsqueda por título o palabra clave | Barra de búsqueda del encabezado, `MaterialDAO.buscar` |
| RF-05 Modo lectura sin distracciones | `VentanaLectura`, `LecturaControlador.abrir` |
| RF-06 Tamaño de letra (16 a 32 px, se conserva) | Botones A− / A+, `LecturaControlador.ajustarTamanio` |
| RF-07 Tema de color (azul, claro, sepia, oscuro) | `LecturaControlador.Tema`, todos con contraste ≥ 4.5:1 |
| RF-08 Favoritos sin duplicados | `FavoritoDAO`, `FavoritosControlador`, corazón en las tarjetas |
| RF-09 Retomar lectura | `LecturaDAO.guardarProgreso`, `LecturaControlador.calcularPosicionInicial` |
| RF-10 Historial | `VentanaFavoritosHistorial` (pestaña Historial), `LecturaDAO.historial` |
| RF-11 Subir material (formato y tamaño) | `FormularioMaterial`, `Validador.validarArchivoMaterial` (.txt/.md, 60 KB) |
| RF-12 Área obligatoria | `DocenteControlador.validar` |
| RF-13 Editar sólo material propio | `DocenteControlador.actualizar`, `MaterialDAO.actualizar` (filtra por `id_docente`) |
| RF-14 Eliminar con confirmación | `VentanaDocente.eliminarMaterial`, `MaterialDAO.eliminar` |
| RF-15 Cerrar sesión (avisa si hay una carga) | `AulaAllApp.cerrarSesion` |
| RNF-01 Abrir en menos de 4 s con indicador de carga | Carga en segundo plano en `VentanaLectura`; el catálogo no trae el contenido |
| RNF-02 Contraseñas cifradas, mínimo 8 caracteres | `CifradoContrasenia` (BCrypt), `Validador.validarContrasenia` |
| RNF-03 Material a ≤ 4 clics, letra ≥ 16 px, contraste | Un clic desde el catálogo; letra 18 px por defecto |
| RNF-04 Windows 10 y 11 | `AulaAllApp.start` + `Validador.esSistemaOperativoCompatible` |
| RNF-05 No perder progreso ni favoritos | Se guardan en la base al momento y al salir; si falla se avisa |
