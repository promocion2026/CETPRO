# INFORME FINAL — SISTEMA DE GESTIÓN INSTITUCIONAL PLANTILLAWEB
**Institución:** CETPRO Nuestra Señora de las Mercedes – Huancayo, Junín, Perú  
**Fecha:** 29 de noviembre de 2026  

---

## 1. Resumen Ejecutivo

Se completó la transformación integral del proyecto **Plantillaweb** sobre su arquitectura existente (**Java 21, Maven, Jakarta Servlet, JSP/JSTL, Apache Tomcat 10.1, SQL Server, JDBC y Bootstrap 5**), eliminando indicadores ficticios, listados simulados y botones sin respaldo de base de datos.

Todas las operaciones principales de **Dashboard, Matrículas, Estudiantes, Pagos, Períodos Académicos, Docentes, Reportes, Productos, Seguridad por Roles y Auditoría** operan directamente contra SQL Server (`PlantillaWeb`), preservando íntegramente los registros históricos existentes.

---

## 2. Estado de Módulos y Nivel de Avance

| Módulo | Estado | Avance | Descripción de lo implementado |
| :--- | :---: | :---: | :--- |
| **Autenticación, Roles y Seguridad** | Completo | 100 % | `AuthFilter` centraliza `tienePermisoRuta(Usuario, String)` para `Administrador`, `Secretaria`, `Tesoreria` y `Docente`. `menu.jspf` oculta opciones según rol. Protección CSRF en formularios de cambio de estado. |
| **Inicio / Dashboard** | Completo | 100 % | `DashboardServlet` y `dashboard/index.jsp` consultan métricas reales en SQL Server (estudiantes, matrículas activas/pendientes, ingresos confirmados, programas con oferta activa, período vigente y últimas 5 matrículas). Eliminados valores ficticios. |
| **Matrículas y Constancias** | Completo | 100 % | Registro de Primera Matrícula y Ratificación sin duplicar estudiantes; validación de estudiante existente en ratificación; bloqueo de matrícula duplicada en el mismo período; registro en `dbo.historial_estado` y `dbo.auditoria`; eliminación de cursos ficticios de respaldo en `constancia.jsp`. |
| **Estudiantes y Expediente** | Completo | 100 % | CRUD de estudiantes en `PersonaServlet` con filtro dinámico por programa real (`ProgramaDAO`) y nueva vista unificada **Expediente del Estudiante** (`accion=expediente&id=X` en `expediente.jsp`) con datos personales, historial de matrículas, pagos y documentos digitales. |
| **Tesorería / Pagos** | Completo | 100 % | `PagoServlet` y `PagoDAO` 100 % conectados a `dbo.pago`. Eliminadas las 7 transacciones ficticias previas. Registro real de pagos vinculados a matrículas, gestión de estados con motivo obligatorio para anulaciones/rechazos y exportación CSV real. |
| **Períodos Académicos** | Completo | 100 % | Nuevo CRUD completo (`PeriodoServlet`, `PeriodoDAO`, `periodos/lista.jsp`) con búsqueda, filtro por estado, validación de código único, fechas, activación/cierre y auditoría. |
| **Docentes** | Completo | 100 % | `DocenteServlet` y `DocenteDAO` con búsqueda por especialidad, activación/desactivación lógica (sin borrado físico) y registro en `dbo.auditoria`. |
| **Reportes Institucionales** | Completo | 100 % | `ReporteServlet` y `reportes/lista.jsp` alimentados por consultas SQL reales por año y período académico, distribución de estudiantes, primera matrícula vs. ratificación, ingresos confirmados y exportación CSV real. |
| **Productos** | Completo | 100 % | `ProductoServlet` con validaciones de servidor y trazabilidad completa (crear, actualizar, eliminar) en `dbo.auditoria`. |
| **Organización Académica** | Funcional / Pendiente de datos oficiales | 85 % | CRUD de Programas, Ciclos, Módulos Formativos y Cursos operativo sobre SQL Server. `dbo.modulo_formativo` tiene 0 filas porque no se insertaron datos académicos inventados; queda listo para carga oficial. |

---

## 3. Archivos Creados y Modificados

### Nuevos archivos creados
- `src/main/java/com/example/plantillaweb/dao/AuditoriaDAO.java` — Registro en `dbo.auditoria` y `dbo.historial_estado`.
- `src/main/java/com/example/plantillaweb/controller/PeriodoServlet.java` — Controlador CRUD de períodos académicos.
- `src/main/webapp/WEB-INF/views/periodos/lista.jsp` — Vista administrativa de períodos académicos.
- `src/main/webapp/WEB-INF/views/personas/expediente.jsp` — Vista de expediente integral del estudiante.
- `database/migracion_pago_codigo_operacion_null.sql` — Migración SQL idempotente para permitir `NULL` en `dbo.pago.codigo_operacion`.
- `src/test/java/com/example/plantillaweb/filter/AuthFilterTest.java` — Pruebas unitarias de control de acceso por rol.
- `src/test/java/com/example/plantillaweb/dao/IntegracionModulosDAOTest.java` — Pruebas de integración DAO contra SQL Server.

### Principales archivos modificados
- `src/main/java/com/example/plantillaweb/model/Usuario.java` (`isDocente()`).
- `src/main/java/com/example/plantillaweb/filter/AuthFilter.java` (`tienePermisoRuta`).
- `src/main/webapp/WEB-INF/views/layout/menu.jspf` (menú condicional por rol + enlace a Períodos).
- `src/main/java/com/example/plantillaweb/controller/DashboardServlet.java` y `src/main/webapp/WEB-INF/views/dashboard/index.jsp`.
- `src/main/java/com/example/plantillaweb/controller/PagoServlet.java`, `PagoDAO.java` y `src/main/webapp/WEB-INF/views/pagos/lista.jsp`.
- `src/main/java/com/example/plantillaweb/controller/ReporteServlet.java` y `src/main/webapp/WEB-INF/views/reportes/lista.jsp`.
- `src/main/java/com/example/plantillaweb/controller/PersonaServlet.java` y `src/main/webapp/WEB-INF/views/personas/lista.jsp`.
- `src/main/java/com/example/plantillaweb/controller/MatriculaServlet.java`, `SolicitudMatriculaDAO.java`, `src/main/webapp/WEB-INF/views/matriculas/lista.jsp` y `constancia.jsp`.
- `src/main/java/com/example/plantillaweb/controller/DocenteServlet.java`, `DocenteDAO.java` y `src/main/webapp/WEB-INF/views/docente/lista.jsp`.
- `src/main/java/com/example/plantillaweb/controller/ProductoServlet.java`.

---

## 4. Migraciones SQL y Estado de la Base de Datos

Se aplicó la migración segura e idempotente:
- **`database/migracion_pago_codigo_operacion_null.sql`**: modifica `dbo.pago.codigo_operacion` a `VARCHAR(50) NULL` verificando previamente `INFORMATION_SCHEMA.COLUMNS`, permitiendo registrar pagos en efectivo o manuales sin número de operación obligatorio.

### Conteo verificado en SQL Server (`PlantillaWeb`)
- `dbo.programa`: **7** registros históricos preservados
- `dbo.curso`: **11** registros
- `dbo.modulo_formativo`: **0** registros (sin datos inventados)
- `dbo.estudiante`: **16** registros
- `dbo.matricula`: **18** registros
- `dbo.pago`: **20** registros
- `dbo.periodo_academico`: **3** registros
- `dbo.docente`: **2** registros
- `dbo.usuario`: **4** registros
- `dbo.producto`: **0** registros

---

## 5. Resultados de Pruebas y Compilación

Ejecución de `mvn clean test package -f "C:\Plantillaweb\pom.xml"` con JDK 21:
- **CursoDAOTest:** 8 pruebas, 0 fallos, 0 errores
- **IntegracionModulosDAOTest:** 4 pruebas, 0 fallos, 0 errores
- **ModuloFormativoDAOTest:** 3 pruebas, 0 fallos, 0 errores
- **ProgramaDAOTest:** 2 pruebas, 0 fallos, 0 errores
- **AuthFilterTest:** 5 pruebas, 0 fallos, 0 errores
- **PruebasSistemaCompletoTest:** 9 pruebas, 0 fallos, 0 errores
- **DocumentoStorageServiceTest:** 10 pruebas, 0 fallos, 0 errores
- **PasswordTest:** 15 pruebas, 0 fallos, 0 errores

**Total:** `56` pruebas ejecutadas, `0` fallos, `0` errores, `0` omitidas (`BUILD SUCCESS`).  
Artefacto empaquetado generado: `C:\Plantillaweb\target\Plantillaweb-1.0-SNAPSHOT.war`.

---

## 6. Limitaciones y Datos Oficiales Pendientes

1. **Módulos formativos y carga horaria oficial:** No se insertaron módulos ni horas/créditos inventados en `dbo.modulo_formativo`; la interfaz administrativa ya está preparada para registrarlos cuando la institución disponga de los planes curriculares oficiales.
2. **Programas históricos vs. oferta vigente:** Se conservaron los 7 programas históricos en `dbo.programa`. Cualquier alta o actualización con los 6 programas institucionales de referencia debe realizarse desde la interfaz de Administración Académica según autorización de dirección.
3. **Rol Docente en base de datos:** `Usuario.isDocente()` está soportado en código y `AuthFilter`, aunque actualmente `dbo.usuario` tiene configurados los roles `Administrador`, `Usuario`, `Secretaria` y `Tesoreria`.

---

## 7. Instrucciones de Compilación y Despliegue

1. Verificar que SQL Server esté activo con la base de datos `PlantillaWeb`.
2. Compilar y empaquetar el WAR:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.10"
   & "C:\Program Files\JetBrains\IntelliJ IDEA 2026.3.0.1\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" clean test package -f "C:\Plantillaweb\pom.xml"
   ```
3. Desplegar `C:\Plantillaweb\target\Plantillaweb-1.0-SNAPSHOT.war` en **Apache Tomcat 10.1** (carpeta `webapps/`).
