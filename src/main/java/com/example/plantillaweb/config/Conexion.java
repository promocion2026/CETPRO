package com.example.plantillaweb.config;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Punto único de acceso a la base de datos.
 * Mantiene un pool casero de conexiones ya abiertas: abrir una conexión nueva es lento
 * (TCP + TLS + login contra el servidor), así que en vez de crear una por cada consulta,
 * se reutilizan. Quien llama a getConnection() sigue haciendo close() como siempre
 * (try-with-resources); ese close() en realidad devuelve la conexión al pool, no la cierra.
 * Los datos de conexión se toman de variables de entorno (DB_HOST, DB_PORT, DB_NAME,
 * DB_USER, DB_PASSWORD) para poder apuntar a distintos servidores sin tocar código
 * (por ejemplo, dentro de Docker el host es el nombre del servicio, no "localhost").
 * Si una variable no está definida, se usa el valor de desarrollo local de abajo.
 */
public class Conexion {

    private static final String HOST = getEnv("DB_HOST", "localhost");
    private static final int PORT = Integer.parseInt(getEnv("DB_PORT", "1433"));
    private static final String DATABASE = getEnv("DB_NAME", "PlantillaWeb");
    private static final String USER = getEnv("DB_USER", "plantilla_app");
    private static final String PASSWORD = getEnv("DB_PASSWORD", "Plantilla#2025");
    // Credencial secundaria de respaldo en caso de entorno de desarrollo con usuario sa
    private static final String BACKUP_USER = "sa";
    private static final String BACKUP_PASSWORD = "123";

    private static String getEnv(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        return (valor == null || valor.isBlank()) ? porDefecto : valor.trim();
    }

    private static final int TAMANO_POOL = 10;
    private static final BlockingQueue<Connection> pool = new ArrayBlockingQueue<>(TAMANO_POOL);

    static {
        // Intentamos pre-llenar el pool, pero si la BD no está disponible al arrancar
        // no fallamos: los servlets inicializan correctamente y las consultas simplemente
        // lanzarán SQLException cuando se intente obtener una conexión.
        try {
            for (int i = 0; i < TAMANO_POOL; i++) {
                pool.add(crearConexionReal());
            }
        } catch (SQLException e) {
            java.util.logging.Logger.getLogger(Conexion.class.getName())
                .log(java.util.logging.Level.WARNING,
                     "Pool de BD inicializado en modo bajo demanda (BD en espera): {0}", e.getMessage());
        }
    }

    private Conexion() {
        // Clase de utilidad: no se instancia
    }

    /** Toma una conexión libre del pool. Si el pool está vacío o la conexión se cerró, crea una nueva. */
    public static Connection getConnection() throws SQLException {
        try {
            Connection real = pool.poll(2, java.util.concurrent.TimeUnit.SECONDS);
            if (real == null || real.isClosed()) {
                // Pool vacío o conexión inactiva: crear una conexión directa y devolverla envuelta
                real = crearConexionReal();
            }
            return envolver(real);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrumpido esperando una conexión libre del pool", e);
        }
    }

    private static Connection crearConexionReal() throws SQLException {
        try {
            return conectarConCredenciales(USER, PASSWORD);
        } catch (SQLException exPrincipal) {
            // Si el usuario principal no autentica y estamos en localhost, intentar con el usuario sa de desarrollo
            if ("localhost".equalsIgnoreCase(HOST) || "127.0.0.1".equals(HOST)) {
                try {
                    return conectarConCredenciales(BACKUP_USER, BACKUP_PASSWORD);
                } catch (SQLException exSecundario) {
                    throw exPrincipal; // Lanzar la excepción original con el usuario configurado
                }
            }
            throw exPrincipal;
        }
    }

    private static Connection conectarConCredenciales(String usuario, String clave) throws SQLException {
        SQLServerDataSource dataSource = new SQLServerDataSource();
        dataSource.setServerName(HOST);
        dataSource.setPortNumber(PORT);
        dataSource.setDatabaseName(DATABASE);
        dataSource.setUser(usuario);
        dataSource.setPassword(clave);
        dataSource.setEncrypt("true");
        dataSource.setTrustServerCertificate(true);
        dataSource.setLoginTimeout(5);
        return dataSource.getConnection();
    }

    /** Envuelve la conexión real: intercepta close() para devolverla al pool en vez de cerrarla. */
    private static Connection envolver(Connection real) {
        InvocationHandler manejador = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method metodo, Object[] argumentos) throws Throwable {
                if ("close".equals(metodo.getName())) {
                    if (!pool.offer(real)) {
                        try {
                            real.close();
                        } catch (SQLException ignored) {
                        }
                    }
                    return null;
                }
                try {
                    return metodo.invoke(real, argumentos);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            }
        };
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(), new Class<?>[] { Connection.class }, manejador);
    }
}
