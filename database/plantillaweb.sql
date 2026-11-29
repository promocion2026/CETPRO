-- ============================================================================
-- BASE DE DATOS COMPLETA DEL SISTEMA: PlantillaWeb
-- Motor: Microsoft SQL Server (Compatible con SQL Server 2017+, 2019, 2022 y Docker)
-- Incluye: Todos los módulos del sistema (Usuarios, Personas, Productos, Docentes,
--          Estudiantes, Programas Técnicos, Periodos, Matrículas, Pagos y Auditoría)
-- ============================================================================

-- 1) CREAR BASE DE DATOS SI NO EXISTE
IF DB_ID(N'PlantillaWeb') IS NULL
BEGIN
    CREATE DATABASE PlantillaWeb;
END
GO

USE PlantillaWeb;
GO

-- 2) LOGIN Y USUARIO DE LA APLICACIÓN
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'plantilla_app')
BEGIN
    CREATE LOGIN plantilla_app WITH PASSWORD = N'Plantilla#2025', CHECK_POLICY = OFF;
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'plantilla_app')
BEGIN
    CREATE USER plantilla_app FOR LOGIN plantilla_app;
    ALTER ROLE db_datareader ADD MEMBER plantilla_app;
    ALTER ROLE db_datawriter ADD MEMBER plantilla_app;
END
GO

-- ============================================================================
-- 3) ROLES DEL SISTEMA
-- ============================================================================
IF OBJECT_ID(N'dbo.rol', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.rol (
        id_rol INT IDENTITY(1,1) PRIMARY KEY,
        nombre VARCHAR(50) NOT NULL UNIQUE
    );
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.rol WHERE nombre = 'Administrador')
    INSERT INTO dbo.rol (nombre) VALUES ('Administrador');
IF NOT EXISTS (SELECT 1 FROM dbo.rol WHERE nombre = 'Secretaria')
    INSERT INTO dbo.rol (nombre) VALUES ('Secretaria');
IF NOT EXISTS (SELECT 1 FROM dbo.rol WHERE nombre = 'Tesoreria')
    INSERT INTO dbo.rol (nombre) VALUES ('Tesoreria');
IF NOT EXISTS (SELECT 1 FROM dbo.rol WHERE nombre = 'Estudiante')
    INSERT INTO dbo.rol (nombre) VALUES ('Estudiante');
IF NOT EXISTS (SELECT 1 FROM dbo.rol WHERE nombre = 'Usuario')
    INSERT INTO dbo.rol (nombre) VALUES ('Usuario');
GO

-- ============================================================================
-- 4) TABLA DE USUARIOS (LOGIN)
-- ============================================================================
IF OBJECT_ID(N'dbo.usuario', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.usuario (
        id_usuario     INT IDENTITY(1,1) PRIMARY KEY,
        nombres        VARCHAR(100)  NOT NULL,
        apellidos      VARCHAR(100)  NOT NULL,
        dni            CHAR(8)       NOT NULL UNIQUE,
        email          VARCHAR(150)  NULL,
        usuario        VARCHAR(50)   NOT NULL UNIQUE,
        password       VARCHAR(100)  NOT NULL,
        id_rol         INT           NOT NULL,
        estado         BIT           NOT NULL DEFAULT 1,
        foto           VARCHAR(255)  NULL,
        fecha_registro DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_usuario_rol FOREIGN KEY (id_rol) REFERENCES dbo.rol(id_rol)
    );
END
GO

IF COL_LENGTH('dbo.usuario', 'foto') IS NULL
BEGIN
    ALTER TABLE dbo.usuario ADD foto VARCHAR(255) NULL;
END
GO

-- Usuario Administrador Inicial: admin / admin123
IF NOT EXISTS (SELECT 1 FROM dbo.usuario WHERE usuario = 'admin')
BEGIN
    INSERT INTO dbo.usuario (nombres, apellidos, dni, email, usuario, password, id_rol, estado, foto)
    SELECT 'Administrador', 'General', '00000000', 'admin@plantillaweb.local', 'admin',
           '$2a$10$LyuFEyOT.8ydZXCQwBI7qu/Tp0/j2t1/fQtL3mZIjmLAZ/adfK36m',
           id_rol, 1, 'admin.svg'
    FROM dbo.rol WHERE nombre = 'Administrador';
END
GO

-- Secretaria: secretaria / secre123
IF NOT EXISTS (SELECT 1 FROM dbo.usuario WHERE usuario = 'secretaria')
BEGIN
    INSERT INTO dbo.usuario (nombres, apellidos, dni, email, usuario, password, id_rol, estado, foto)
    SELECT 'María Elena', 'Quispe Ramos', '10203040', 'secretaria@plantillaweb.local', 'secretaria',
           '$2a$10$Ib4BW3AKktf4jpjt7biCN.LCEOjLF3c/fLYW0.0VAbkXelKCWDrI2',
           id_rol, 1, 'maria.svg'
    FROM dbo.rol WHERE nombre = 'Secretaria';
END
GO

-- Tesorería: tesoreria / teso123
IF NOT EXISTS (SELECT 1 FROM dbo.usuario WHERE usuario = 'tesoreria')
BEGIN
    INSERT INTO dbo.usuario (nombres, apellidos, dni, email, usuario, password, id_rol, estado, foto)
    SELECT 'Carlos Alberto', 'Mendoza Soto', '20304050', 'tesoreria@plantillaweb.local', 'tesoreria',
           '$2a$10$CCeVdMM2tu/9VER45O9xj.RML6FWPbTunku5rKIX4eQFFemitI0Qa',
           id_rol, 1, 'carlos.svg'
    FROM dbo.rol WHERE nombre = 'Tesoreria';
END
GO

-- ============================================================================
-- 5) PERSONAS (MÓDULO DE CONTACTOS / REGISTRO GENERAL)
-- ============================================================================
IF OBJECT_ID(N'dbo.persona', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.persona (
        id_persona     INT IDENTITY(1,1) PRIMARY KEY,
        nombre         VARCHAR(100) NOT NULL,
        apellido       VARCHAR(100) NOT NULL,
        dni            CHAR(8)      NOT NULL UNIQUE,
        telefono       VARCHAR(20)  NOT NULL,
        estado         BIT          NOT NULL DEFAULT 1,
        fecha_registro DATETIME2    NOT NULL DEFAULT SYSDATETIME()
    );

    INSERT INTO dbo.persona (nombre, apellido, dni, telefono, estado) VALUES
    ('Juan', 'Pérez Ramos', '44556677', '987123456', 1),
    ('Ana', 'Torres Vega', '88776655', '987654321', 1);
END
GO

-- ============================================================================
-- 6) PRODUCTOS (MÓDULO DE INVENTARIO)
-- ============================================================================
IF OBJECT_ID(N'dbo.producto', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.producto (
        id                   INT IDENTITY(1,1) PRIMARY KEY,
        codigo               VARCHAR(30)   NOT NULL,
        nombre               VARCHAR(150)  NOT NULL,
        descripcion          VARCHAR(255)  NULL,
        unidad_medida        VARCHAR(20)   NOT NULL DEFAULT 'Unidad',
        precio_compra        DECIMAL(10,2) NOT NULL DEFAULT 0,
        precio_venta         DECIMAL(10,2) NOT NULL DEFAULT 0,
        stock                INT           NOT NULL DEFAULT 0,
        stock_minimo         INT           NOT NULL DEFAULT 0,
        estado               BIT           NOT NULL DEFAULT 1,
        fecha_creacion       DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
        fecha_actualizacion  DATETIME2     NULL
    );

    INSERT INTO dbo.producto (codigo, nombre, descripcion, precio_compra, precio_venta, stock, stock_minimo, estado) VALUES
    ('PRD-001', 'Guía Oficial de Programación', 'Material de estudio institucional', 15.00, 25.00, 100, 10, 1),
    ('PRD-002', 'Mandil Técnico de Taller', 'Uniforme de protección para talleres', 25.00, 40.00, 50, 5, 1);
END
GO

-- ============================================================================
-- 7) DOCENTES (MÓDULO ACADÉMICO)
-- ============================================================================
IF OBJECT_ID(N'dbo.docente', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.docente (
        id_docente     INT IDENTITY(1,1) PRIMARY KEY,
        nombre         VARCHAR(100) NOT NULL,
        apellido       VARCHAR(100) NOT NULL,
        dni            CHAR(8)      NOT NULL UNIQUE,
        especialidad   VARCHAR(100) NOT NULL,
        telefono       VARCHAR(20)  NOT NULL,
        estado         BIT          NOT NULL DEFAULT 1,
        fecha_registro DATETIME2    NOT NULL DEFAULT SYSDATETIME()
    );

    INSERT INTO dbo.docente (nombre, apellido, dni, especialidad, telefono, estado) VALUES
    ('Ing. Roberto', 'Sánchez Dávila', '11223344', 'Desarrollo de Software', '987333111', 1),
    ('Lic. Patricia', 'Vargas Gómez', '55667788', 'Diseño Gráfico', '987444222', 1);
END
GO

-- ============================================================================
-- 8) CONFIGURACIÓN INSTITUCIONAL
-- ============================================================================
IF OBJECT_ID(N'dbo.configuracion_institucion', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.configuracion_institucion (
        id_config             INT IDENTITY(1,1) PRIMARY KEY,
        nombre_institucion    VARCHAR(200) NOT NULL,
        lema                  VARCHAR(255) NULL,
        direccion             VARCHAR(255) NOT NULL,
        distrito              VARCHAR(100) NOT NULL,
        provincia             VARCHAR(100) NOT NULL,
        departamento          VARCHAR(100) NOT NULL,
        telefono_principal    VARCHAR(50)  NOT NULL,
        telefono_admision     VARCHAR(50)  NULL,
        email_contacto        VARCHAR(150) NOT NULL,
        horario_atencion      VARCHAR(150) NULL,
        costo_matricula_def   DECIMAL(10,2) NOT NULL DEFAULT 3000.00,
        cuenta_bancaria_bn    VARCHAR(100) NULL,
        cuenta_cci_bn         VARCHAR(100) NULL,
        numero_yape_plin      VARCHAR(50)  NULL,
        titular_cuenta        VARCHAR(150) NULL
    );

    INSERT INTO dbo.configuracion_institucion (
        nombre_institucion, lema, direccion, distrito, provincia, departamento,
        telefono_principal, telefono_admision, email_contacto, horario_atencion,
        costo_matricula_def, cuenta_bancaria_bn, cuenta_cci_bn, numero_yape_plin, titular_cuenta
    ) VALUES (
        'CETPRO Nuestra Señora de las Mercedes',
        'Construye tu futuro con una formación técnica de excelencia',
        'Plaza Principal de Huancán, Mariscal Castilla S/N',
        'Huancán', 'Huancayo', 'Junín',
        '960762185', '975-649828', 'info@cetpronsm.edu.pe',
        'Lunes a Viernes: 08:00 AM - 06:00 PM',
        3000.00, '00-381-123456', '018-381-000123456000-42', '960762185', 'CETPRO N. S. de las Mercedes'
    );
END
GO

-- ============================================================================
-- 9) PERIODOS ACADÉMICOS
-- ============================================================================
IF OBJECT_ID(N'dbo.periodo_academico', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.periodo_academico (
        id_periodo    INT IDENTITY(1,1) PRIMARY KEY,
        codigo        VARCHAR(20)  NOT NULL UNIQUE,
        nombre        VARCHAR(100) NOT NULL,
        anio_academico INT         NOT NULL DEFAULT 2025,
        fecha_inicio  DATE         NOT NULL,
        fecha_fin     DATE         NOT NULL,
        estado        BIT          NOT NULL DEFAULT 1
    );

    INSERT INTO dbo.periodo_academico (codigo, nombre, anio_academico, fecha_inicio, fecha_fin, estado) VALUES 
    ('2025-Q1', 'Periodo Académico 2025 - Q1', 2025, '2025-01-15', '2025-03-31', 1),
    ('2025-Q2', 'Periodo Académico 2025 - Q2', 2025, '2025-04-01', '2025-06-30', 1),
    ('2026-I',  'Periodo Académico 2026 - I',  2026, '2026-03-01', '2026-07-31', 1);
END
ELSE IF COL_LENGTH('dbo.periodo_academico', 'anio_academico') IS NULL
BEGIN
    ALTER TABLE dbo.periodo_academico ADD anio_academico INT NOT NULL DEFAULT 2025;
END
GO

-- ============================================================================
-- 10) PROGRAMAS DE ESTUDIO TÉCNICOS
-- ============================================================================
IF OBJECT_ID(N'dbo.programa', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.programa (
        id_programa       INT IDENTITY(1,1) PRIMARY KEY,
        codigo            VARCHAR(20)   NOT NULL UNIQUE,
        nombre            VARCHAR(150)  NOT NULL,
        descripcion       VARCHAR(MAX)  NOT NULL,
        duracion_horas    INT           NOT NULL DEFAULT 600,
        duracion_texto    VARCHAR(100)  NOT NULL DEFAULT '1 Periodo (600 horas)',
        requisitos        VARCHAR(MAX)  NOT NULL,
        costo_matricula   DECIMAL(10,2) NOT NULL DEFAULT 3000.00,
        imagen            VARCHAR(255)  NULL,
        estado            VARCHAR(20)   NOT NULL DEFAULT 'disponible',
        fecha_registro    DATETIME2     NOT NULL DEFAULT SYSDATETIME()
    );

    INSERT INTO dbo.programa (codigo, nombre, descripcion, duracion_horas, duracion_texto, requisitos, costo_matricula, imagen, estado) VALUES 
    ('PROG-SOFT', 'Téc. Desarrollo de Software', 'Desarrollo web full stack, SQL, Java empresarial.', 800, 'Modular (800 h)', 'Copia DNI, Certificado de Secundaria', 3000.00, 'software.jpg', 'disponible'),
    ('PROG-ELEC', 'Téc. Electrónica Industrial', 'Automatización, robótica, PLC y tableros eléctricos.', 600, 'Modular (600 h)', 'Copia DNI, Certificado de Secundaria', 3000.00, 'electronica.jpg', 'disponible'),
    ('PROG-GRAF', 'Téc. Diseño Gráfico', 'Branding, edición digital, Adobe Creative Cloud.', 600, 'Modular (600 h)', 'Copia DNI, Certificado de Secundaria', 3000.00, 'diseno.jpg', 'disponible'),
    ('PROG-ENFE', 'Téc. Enfermería Básica', 'Cuidados de salud, primeros auxilios y atención médica.', 600, 'Modular (600 h)', 'Copia DNI, Certificado de Secundaria', 3000.00, 'enfermeria.jpg', 'disponible'),
    ('PROG-CONT', 'Téc. Contabilidad', 'Tributación SUNAT, finanzas, balances y planillas.', 600, 'Modular (600 h)', 'Copia DNI, Certificado de Secundaria', 3000.00, 'contabilidad.jpg', 'disponible'),
    ('PROG-MECA', 'Téc. Mecánica Automotriz', 'Mantenimiento de motores, inyección electrónica.', 600, 'Modular (600 h)', 'Copia DNI, Certificado de Secundaria', 3000.00, 'mecanica.jpg', 'disponible'),
    ('PROG-GEST', 'Téc. Gestión Administrativa', 'Administración, gestión comercial y logística.', 600, 'Modular (600 h)', 'Copia DNI, Certificado de Secundaria', 3000.00, 'gestion.jpg', 'disponible');
END
GO

-- ============================================================================
-- 11) TURNOS Y HORARIOS POR PROGRAMA
-- ============================================================================
IF OBJECT_ID(N'dbo.turno_programa', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.turno_programa (
        id_turno_programa INT IDENTITY(1,1) PRIMARY KEY,
        id_programa       INT          NOT NULL,
        id_periodo        INT          NOT NULL,
        turno             VARCHAR(50)  NOT NULL,
        dias              VARCHAR(100) NOT NULL DEFAULT 'Lunes a Viernes',
        horario           VARCHAR(100) NOT NULL,
        vacantes_totales  INT          NOT NULL DEFAULT 30,
        vacantes_ocupadas INT          NOT NULL DEFAULT 0,
        estado            BIT          NOT NULL DEFAULT 1,
        CONSTRAINT FK_turno_programa FOREIGN KEY (id_programa) REFERENCES dbo.programa(id_programa),
        CONSTRAINT FK_turno_periodo FOREIGN KEY (id_periodo) REFERENCES dbo.periodo_academico(id_periodo)
    );

    INSERT INTO dbo.turno_programa (id_programa, id_periodo, turno, horario, vacantes_totales, vacantes_ocupadas)
    SELECT p.id_programa, (SELECT TOP 1 id_periodo FROM dbo.periodo_academico WHERE codigo = '2025-Q1'), 'Mañana', '08:00 AM - 12:30 PM', 30, 10 
    FROM dbo.programa p;

    INSERT INTO dbo.turno_programa (id_programa, id_periodo, turno, horario, vacantes_totales, vacantes_ocupadas)
    SELECT p.id_programa, (SELECT TOP 1 id_periodo FROM dbo.periodo_academico WHERE codigo = '2025-Q1'), 'Tarde', '02:00 PM - 06:30 PM', 25, 8 
    FROM dbo.programa p;

    INSERT INTO dbo.turno_programa (id_programa, id_periodo, turno, horario, vacantes_totales, vacantes_ocupadas)
    SELECT p.id_programa, (SELECT TOP 1 id_periodo FROM dbo.periodo_academico WHERE codigo = '2025-Q1'), 'Noche', '06:30 PM - 10:00 PM', 25, 12 
    FROM dbo.programa p WHERE p.codigo IN ('PROG-SOFT', 'PROG-ELEC', 'PROG-GEST');
END
GO

-- ============================================================================
-- 12) ESTUDIANTES
-- ============================================================================
IF OBJECT_ID(N'dbo.estudiante', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.estudiante (
        id_estudiante     INT IDENTITY(1,1) PRIMARY KEY,
        id_usuario        INT          NULL,
        tipo_documento    VARCHAR(20)  NOT NULL DEFAULT 'DNI',
        numero_documento  VARCHAR(20)  NOT NULL UNIQUE,
        nombres           VARCHAR(100) NOT NULL,
        apellido_paterno  VARCHAR(100) NOT NULL,
        apellido_materno  VARCHAR(100) NOT NULL,
        fecha_nacimiento  DATE         NOT NULL,
        sexo              VARCHAR(20)  NULL,
        telefono          VARCHAR(20)  NOT NULL,
        email             VARCHAR(150) NOT NULL,
        direccion         VARCHAR(255) NOT NULL,
        distrito          VARCHAR(100) NOT NULL,
        provincia         VARCHAR(100) NOT NULL,
        departamento      VARCHAR(100) NOT NULL DEFAULT 'Junín',
        avatar            VARCHAR(100) NULL DEFAULT 'sofia.svg',
        estado            BIT          NOT NULL DEFAULT 1,
        fecha_registro    DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_estudiante_usuario FOREIGN KEY (id_usuario) REFERENCES dbo.usuario(id_usuario)
    );

    INSERT INTO dbo.estudiante (tipo_documento, numero_documento, nombres, apellido_paterno, apellido_materno, fecha_nacimiento, sexo, telefono, email, direccion, distrito, provincia, departamento, avatar) VALUES
    ('DNI', '73456789', 'Sofía', 'Rodríguez', 'Pérez', '2004-05-12', 'Femenino', '987654321', 'sofia.rodriguez@gmail.com', 'Av. Ferrocarril 450', 'El Tambo', 'Huancayo', 'Junín', 'sofia.svg'),
    ('DNI', '74567890', 'Mateo', 'Gómez', 'Quispe', '2003-08-20', 'Masculino', '987654322', 'mateo.gomez@gmail.com', 'Jr. Ancash 120', 'Huancayo', 'Huancayo', 'Junín', 'mateo.svg'),
    ('DNI', '75678901', 'Valentina', 'Ruíz', 'Campos', '2005-02-14', 'Femenino', '987654323', 'valentina.ruiz@gmail.com', 'Av. Giráldez 780', 'Huancayo', 'Huancayo', 'Junín', 'valentina.svg'),
    ('DNI', '76789012', 'Thiago', 'Peralta', 'López', '2002-11-03', 'Masculino', '987654324', 'thiago.peralta@gmail.com', 'Calle Real 950', 'Chilca', 'Huancayo', 'Junín', 'thiago.svg'),
    ('DNI', '77890123', 'Camila', 'Castro', 'Vargas', '2004-09-25', 'Femenino', '987654325', 'camila.castro@gmail.com', 'Jr. Puno 340', 'Huancayo', 'Huancayo', 'Junín', 'camila.svg'),
    ('DNI', '78901234', 'Marcos', 'Santana', 'Meza', '2001-04-18', 'Masculino', '987654326', 'marcos.santana@gmail.com', 'Av. Huancavelica 1120', 'El Tambo', 'Huancayo', 'Junín', 'marcos.svg'),
    ('DNI', '79012345', 'Elena', 'Martínez', 'Suárez', '2003-12-30', 'Femenino', '987654327', 'elena.martinez@gmail.com', 'Jr. Arequipa 650', 'Huancayo', 'Huancayo', 'Junín', 'elena.svg');
END
GO

-- ============================================================================
-- 13) APODERADOS
-- ============================================================================
IF OBJECT_ID(N'dbo.apoderado', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.apoderado (
        id_apoderado       INT IDENTITY(1,1) PRIMARY KEY,
        id_estudiante      INT          NOT NULL,
        tipo_documento     VARCHAR(20)  NOT NULL DEFAULT 'DNI',
        numero_documento   VARCHAR(20)  NOT NULL,
        nombres_completos  VARCHAR(200) NOT NULL,
        parentesco         VARCHAR(50)  NOT NULL,
        telefono           VARCHAR(20)  NOT NULL,
        email              VARCHAR(150) NULL,
        fecha_registro     DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_apoderado_estudiante FOREIGN KEY (id_estudiante) REFERENCES dbo.estudiante(id_estudiante) ON DELETE CASCADE
    );

    INSERT INTO dbo.apoderado (id_estudiante, numero_documento, nombres_completos, parentesco, telefono, email) VALUES
    (1, '20456789', 'Rosa Pérez Ramos', 'Madre', '987111222', 'rosa.perez@gmail.com'),
    (3, '20567890', 'Jorge Ruíz Castro', 'Padre', '987333444', 'jorge.ruiz@gmail.com');
END
GO

-- ============================================================================
-- 14) SOLICITUDES DE MATRÍCULA
-- ============================================================================
IF OBJECT_ID(N'dbo.solicitud_matricula', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.solicitud_matricula (
        id_solicitud        INT IDENTITY(1,1) PRIMARY KEY,
        codigo_solicitud    VARCHAR(30)   NOT NULL UNIQUE,
        id_estudiante       INT           NOT NULL,
        id_programa         INT           NOT NULL,
        id_periodo          INT           NOT NULL,
        id_turno_programa   INT           NOT NULL,
        fecha_solicitud     DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
        estado_solicitud    VARCHAR(35)   NOT NULL DEFAULT 'Completada',
        estado_documental   VARCHAR(30)   NOT NULL DEFAULT 'Validado',
        estado_pago         VARCHAR(30)   NOT NULL DEFAULT 'Confirmado',
        observacion         VARCHAR(MAX)  NULL,
        id_usuario_reviso   INT           NULL,
        fecha_revision      DATETIME2     NULL,
        CONSTRAINT FK_solicitud_estudiante FOREIGN KEY (id_estudiante) REFERENCES dbo.estudiante(id_estudiante),
        CONSTRAINT FK_solicitud_programa   FOREIGN KEY (id_programa) REFERENCES dbo.programa(id_programa),
        CONSTRAINT FK_solicitud_periodo    FOREIGN KEY (id_periodo) REFERENCES dbo.periodo_academico(id_periodo),
        CONSTRAINT FK_solicitud_turno      FOREIGN KEY (id_turno_programa) REFERENCES dbo.turno_programa(id_turno_programa),
        CONSTRAINT FK_solicitud_usuario_rev FOREIGN KEY (id_usuario_reviso) REFERENCES dbo.usuario(id_usuario)
    );

    DECLARE @idProg1 INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-SOFT');
    DECLARE @idProg2 INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-ELEC');
    DECLARE @idProg3 INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-GRAF');
    DECLARE @idProg4 INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-ENFE');
    DECLARE @idProg5 INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-CONT');
    DECLARE @idProg6 INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-MECA');
    DECLARE @idProg7 INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-GEST');
    DECLARE @idPer INT   = (SELECT TOP 1 id_periodo FROM dbo.periodo_academico WHERE codigo = '2025-Q1');
    DECLARE @idTurn1 INT = (SELECT TOP 1 id_turno_programa FROM dbo.turno_programa WHERE id_programa = @idProg1);

    INSERT INTO dbo.solicitud_matricula (codigo_solicitud, id_estudiante, id_programa, id_periodo, id_turno_programa, fecha_solicitud, estado_solicitud, estado_documental, estado_pago) VALUES
    ('SOL-2025-0001', 1, @idProg1, @idPer, @idTurn1, '2025-02-15 10:24:00', 'Completada', 'Validado',  'Confirmado'),
    ('SOL-2025-0002', 2, @idProg2, @idPer, @idTurn1, '2025-02-15 09:15:00', 'Pendiente',  'Pendiente', 'Pendiente'),
    ('SOL-2025-0003', 3, @idProg3, @idPer, @idTurn1, '2025-02-14 16:30:00', 'Completada', 'Validado',  'Confirmado'),
    ('SOL-2025-0004', 4, @idProg4, @idPer, @idTurn1, '2025-02-14 14:10:00', 'En Proceso', 'Validado',  'En revisión'),
    ('SOL-2025-0005', 5, @idProg5, @idPer, @idTurn1, '2025-02-12 11:00:00', 'Completada', 'Validado',  'Confirmado'),
    ('SOL-2025-0006', 6, @idProg6, @idPer, @idTurn1, '2025-02-11 13:45:00', 'Cancelada',  'Observado', 'Rechazado'),
    ('SOL-2025-0007', 7, @idProg7, @idPer, @idTurn1, '2025-02-10 08:30:00', 'Completada', 'Validado',  'Confirmado');
END
GO

-- ============================================================================
-- 15) MATRÍCULAS OFICIALES Y DETALLE DE CURSOS POR DOCENTE
-- ============================================================================
IF OBJECT_ID(N'dbo.matricula', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.matricula (
        id_matricula        INT IDENTITY(1,1) PRIMARY KEY,
        codigo_matricula    VARCHAR(30)   NOT NULL UNIQUE,
        id_solicitud        INT           NOT NULL UNIQUE,
        id_estudiante       INT           NOT NULL,
        id_programa         INT           NOT NULL,
        id_periodo          INT           NOT NULL,
        id_turno_programa   INT           NOT NULL,
        tipo_matricula      VARCHAR(30)   NOT NULL DEFAULT 'Primer Ingreso', -- 'Primer Ingreso' o 'Ratificacion'
        cursos_recuperacion INT           NOT NULL DEFAULT 0,
        fecha_matricula     DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
        estado              VARCHAR(20)   NOT NULL DEFAULT 'Activa',
        id_usuario_registro INT           NOT NULL,
        observaciones       VARCHAR(MAX)  NULL,
        foto_carnet         VARCHAR(MAX)  NULL,
        CONSTRAINT FK_matricula_solicitud FOREIGN KEY (id_solicitud) REFERENCES dbo.solicitud_matricula(id_solicitud),
        CONSTRAINT FK_matricula_estudiante FOREIGN KEY (id_estudiante) REFERENCES dbo.estudiante(id_estudiante),
        CONSTRAINT FK_matricula_programa   FOREIGN KEY (id_programa) REFERENCES dbo.programa(id_programa),
        CONSTRAINT FK_matricula_periodo    FOREIGN KEY (id_periodo) REFERENCES dbo.periodo_academico(id_periodo),
        CONSTRAINT FK_matricula_turno      FOREIGN KEY (id_turno_programa) REFERENCES dbo.turno_programa(id_turno_programa),
        CONSTRAINT FK_matricula_usuario    FOREIGN KEY (id_usuario_registro) REFERENCES dbo.usuario(id_usuario)
    );

    DECLARE @idAdmin INT = (SELECT TOP 1 id_usuario FROM dbo.usuario WHERE usuario = 'admin');
    INSERT INTO dbo.matricula (codigo_matricula, id_solicitud, id_estudiante, id_programa, id_periodo, id_turno_programa, tipo_matricula, fecha_matricula, estado, id_usuario_registro)
    SELECT 'MAT-2025-0001', s.id_solicitud, s.id_estudiante, s.id_programa, s.id_periodo, s.id_turno_programa, 'Ratificacion', '2025-02-15 10:30:00', 'Activa', @idAdmin
    FROM dbo.solicitud_matricula s WHERE s.codigo_solicitud = 'SOL-2025-0001';
END
GO

-- ============================================================================
-- 15.1) CURSOS DEL SEMESTRE Y ASIGNACIÓN DE DOCENTES
-- ============================================================================
IF OBJECT_ID(N'dbo.curso', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.curso (
        id_curso        INT IDENTITY(1,1) PRIMARY KEY,
        codigo          VARCHAR(20)   NOT NULL UNIQUE,
        nombre          VARCHAR(150)  NOT NULL,
        creditos        INT           NOT NULL DEFAULT 4,
        horas_semanales INT           NOT NULL DEFAULT 6,
        semestre        VARCHAR(20)   NOT NULL DEFAULT 'I Semestre',
        id_programa     INT           NOT NULL,
        id_docente      INT           NULL,
        id_periodo      INT           NULL,
        estado          BIT           NOT NULL DEFAULT 1,
        CONSTRAINT FK_curso_programa FOREIGN KEY (id_programa) REFERENCES dbo.programa(id_programa),
        CONSTRAINT FK_curso_docente  FOREIGN KEY (id_docente) REFERENCES dbo.docente(id_docente),
        CONSTRAINT FK_curso_periodo  FOREIGN KEY (id_periodo) REFERENCES dbo.periodo_academico(id_periodo)
    );

    DECLARE @pSoft INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-SOFT');
    DECLARE @pGraf INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-GRAF');
    DECLARE @pElec INT = (SELECT TOP 1 id_programa FROM dbo.programa WHERE codigo = 'PROG-ELEC');
    DECLARE @dDoc1 INT = (SELECT TOP 1 id_docente FROM dbo.docente WHERE dni = '11223344');
    DECLARE @dDoc2 INT = (SELECT TOP 1 id_docente FROM dbo.docente WHERE dni = '55667788');

    INSERT INTO dbo.curso (codigo, nombre, creditos, horas_semanales, semestre, id_programa, id_docente) VALUES
    ('SOFT-101', 'Desarrollo de Aplicaciones Web I', 4, 6, 'I Semestre', @pSoft, @dDoc1),
    ('SOFT-102', 'Base de Datos Relacional y SQL', 4, 5, 'I Semestre', @pSoft, @dDoc1),
    ('SOFT-103', 'Algoritmos y Programación Modular', 4, 6, 'I Semestre', @pSoft, @dDoc1),
    ('SOFT-104', 'Arquitectura de Software y Modelado', 3, 4, 'I Semestre', @pSoft, @dDoc2),
    ('GRAF-101', 'Ilustración Digital y Vectorial', 4, 6, 'I Semestre', @pGraf, @dDoc2),
    ('GRAF-102', 'Tipografía y Composición Gráfica', 3, 4, 'I Semestre', @pGraf, @dDoc2),
    ('ELEC-101', 'Circuitos y Mediciones Eléctricas', 4, 6, 'I Semestre', @pElec, @dDoc1);
END
GO

-- ============================================================================
-- 15.2) CURSOS MATRICULADOS POR ESTUDIANTE (REGULAR O RECUPERACIÓN)
-- ============================================================================
IF OBJECT_ID(N'dbo.matricula_curso', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.matricula_curso (
        id_matricula_curso INT IDENTITY(1,1) PRIMARY KEY,
        id_matricula       INT         NOT NULL,
        id_curso           INT         NOT NULL,
        id_docente         INT         NULL,
        tipo_cursado       VARCHAR(30) NOT NULL DEFAULT 'Regular', -- 'Regular' o 'Recuperacion'
        estado             VARCHAR(20) NOT NULL DEFAULT 'Matriculado',
        nota_final         DECIMAL(4,2) NULL,
        CONSTRAINT FK_matcur_matricula FOREIGN KEY (id_matricula) REFERENCES dbo.matricula(id_matricula) ON DELETE CASCADE,
        CONSTRAINT FK_matcur_curso     FOREIGN KEY (id_curso) REFERENCES dbo.curso(id_curso),
        CONSTRAINT FK_matcur_docente   FOREIGN KEY (id_docente) REFERENCES dbo.docente(id_docente)
    );
END
GO

-- ============================================================================
-- 16) CONTROL DE PAGOS Y TESORERÍA
-- ============================================================================
IF OBJECT_ID(N'dbo.pago', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.pago (
        id_pago             INT IDENTITY(1,1) PRIMARY KEY,
        codigo_pago         VARCHAR(30)   NOT NULL UNIQUE,
        id_solicitud        INT           NOT NULL,
        id_matricula        INT           NULL,
        concepto            VARCHAR(150)  NOT NULL DEFAULT 'Inscripción Técnica',
        monto               DECIMAL(10,2) NOT NULL,
        fecha_pago          DATE          NOT NULL,
        medio_pago          VARCHAR(50)   NOT NULL,
        codigo_operacion    VARCHAR(50)   NOT NULL,
        comprobante_archivo VARCHAR(255)  NULL,
        estado              VARCHAR(30)   NOT NULL DEFAULT 'Pagado',
        id_usuario_valido   INT           NULL,
        fecha_validacion    DATETIME2     NULL,
        observacion         VARCHAR(MAX)  NULL,
        fecha_registro      DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_pago_solicitud FOREIGN KEY (id_solicitud) REFERENCES dbo.solicitud_matricula(id_solicitud),
        CONSTRAINT FK_pago_matricula FOREIGN KEY (id_matricula) REFERENCES dbo.matricula(id_matricula),
        CONSTRAINT FK_pago_usuario_val FOREIGN KEY (id_usuario_valido) REFERENCES dbo.usuario(id_usuario)
    );

    DECLARE @idSol1 INT = (SELECT TOP 1 id_solicitud FROM dbo.solicitud_matricula WHERE codigo_solicitud = 'SOL-2025-0001');
    DECLARE @idSol2 INT = (SELECT TOP 1 id_solicitud FROM dbo.solicitud_matricula WHERE codigo_solicitud = 'SOL-2025-0002');
    DECLARE @idSol3 INT = (SELECT TOP 1 id_solicitud FROM dbo.solicitud_matricula WHERE codigo_solicitud = 'SOL-2025-0003');

    INSERT INTO dbo.pago (codigo_pago, id_solicitud, concepto, monto, fecha_pago, medio_pago, codigo_operacion, estado) VALUES
    ('PAG-2025-001', @idSol1, 'Colegiatura Febrero 2025', 5500.00, '2025-02-15', 'Transferencia',     'TRF-908123', 'Pagado'),
    ('PAG-2025-002', @idSol2, 'Inscripción Técnica 2025', 3000.00, '2025-02-15', 'Efectivo',          'EFE-449120', 'Pendiente'),
    ('PAG-2025-003', @idSol3, 'Colegiatura Febrero 2025', 5500.00, '2025-02-14', 'Tarjeta de Crédito', 'TC-551982',  'Pagado');
END
GO

-- ============================================================================
-- 17) HISTORIAL DE CAMBIO DE ESTADOS Y AUDITORÍA
-- ============================================================================
IF OBJECT_ID(N'dbo.historial_estado', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.historial_estado (
        id_historial    INT IDENTITY(1,1) PRIMARY KEY,
        id_solicitud    INT          NOT NULL,
        estado_anterior VARCHAR(50)  NULL,
        estado_nuevo    VARCHAR(50)  NOT NULL,
        motivo          VARCHAR(MAX) NULL,
        id_usuario      INT          NULL,
        fecha           DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_historial_solicitud FOREIGN KEY (id_solicitud) REFERENCES dbo.solicitud_matricula(id_solicitud) ON DELETE CASCADE,
        CONSTRAINT FK_historial_usuario   FOREIGN KEY (id_usuario) REFERENCES dbo.usuario(id_usuario)
    );
END
GO

IF OBJECT_ID(N'dbo.auditoria', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.auditoria (
        id_auditoria   INT IDENTITY(1,1) PRIMARY KEY,
        tabla_afectada VARCHAR(50)  NOT NULL,
        accion         VARCHAR(50)  NOT NULL,
        id_registro    INT          NULL,
        detalle        VARCHAR(MAX) NULL,
        id_usuario     INT          NULL,
        ip_origen      VARCHAR(50)  NULL,
        fecha          DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT FK_auditoria_usuario FOREIGN KEY (id_usuario) REFERENCES dbo.usuario(id_usuario)
    );
END
GO

-- ============================================================================
-- 18) REQUISITOS ACADÉMICOS Y DOCUMENTOS DEL ESTUDIANTE
-- ============================================================================
IF OBJECT_ID(N'dbo.requisito_academico', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.requisito_academico (
        id_requisito   INT IDENTITY(1,1) PRIMARY KEY,
        codigo         VARCHAR(30)   NOT NULL UNIQUE,
        nombre         VARCHAR(150)  NOT NULL,
        descripcion    VARCHAR(255)  NULL,
        ciclo          VARCHAR(50)   NOT NULL DEFAULT 'Ambos',
        obligatorio    BIT           NOT NULL DEFAULT 1,
        estado         BIT           NOT NULL DEFAULT 1,
        fecha_registro DATETIME2     NOT NULL DEFAULT SYSDATETIME()
    );

    INSERT INTO dbo.requisito_academico (codigo, nombre, descripcion, ciclo, obligatorio, estado) VALUES
    ('REQ-DNI',   'Copia de DNI o documento de identidad', 'Documento nacional de identidad vigente por ambas caras', 'Ambos', 1, 1),
    ('REQ-FICHA', 'Ficha de matrícula firmada', 'Ficha de inscripción debidamente firmada por el estudiante o apoderado', 'Ambos', 1, 1),
    ('REQ-FOTO',  'Fotografía para registro académico', 'Foto formal tamaño carné a color con fondo blanco', 'Ambos', 1, 1),
    ('REQ-PRIM',  'Certificado de estudios primarios', 'Certificado o constancia de haber culminado la educación primaria (requerido para ciclo técnico)', 'Técnico', 0, 1),
    ('REQ-APOD',  'Documentación del apoderado', 'Copia de DNI del padre, madre o apoderado (aplicable para menores de edad)', 'Ambos', 0, 1),
    ('REQ-ADIC',  'Documento complementario institucional', 'Certificados de cursos previos, convalidaciones o requisitos especiales', 'Ambos', 0, 1);
END
GO

IF OBJECT_ID(N'dbo.documento_estudiante', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.documento_estudiante (
        id_documento      INT IDENTITY(1,1) PRIMARY KEY,
        id_estudiante     INT           NOT NULL,
        id_matricula      INT           NULL,
        id_requisito      INT           NULL,
        nombre_requisito  VARCHAR(150)  NOT NULL,
        nombre_original   VARCHAR(255)  NOT NULL,
        nombre_archivo    VARCHAR(255)  NOT NULL,
        ruta_archivo      VARCHAR(500)  NOT NULL,
        tipo_mime         VARCHAR(100)  NOT NULL,
        tamanio_bytes     BIGINT        NOT NULL DEFAULT 0,
        estado            VARCHAR(30)   NOT NULL DEFAULT 'Presentado',
        observaciones     VARCHAR(MAX)  NULL,
        fecha_subida      DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
        fecha_revision    DATETIME2     NULL,
        id_usuario_reviso INT           NULL,
        CONSTRAINT FK_docest_estudiante FOREIGN KEY (id_estudiante) REFERENCES dbo.estudiante(id_estudiante),
        CONSTRAINT FK_docest_matricula  FOREIGN KEY (id_matricula) REFERENCES dbo.matricula(id_matricula),
        CONSTRAINT FK_docest_requisito  FOREIGN KEY (id_requisito) REFERENCES dbo.requisito_academico(id_requisito),
        CONSTRAINT FK_docest_usuario_rev FOREIGN KEY (id_usuario_reviso) REFERENCES dbo.usuario(id_usuario)
    );
END
GO

PRINT 'Base de datos PlantillaWeb y todas las tablas fueron configuradas exitosamente.';
