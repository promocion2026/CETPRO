-- ============================================================================
-- ACTUALIZACIÓN DE BASE DE DATOS: MÓDULO DE MATRÍCULA Y DOCUMENTOS
-- CETPRO NUESTRA SEÑORA DE LAS MERCEDES
-- Script incremental, seguro e idempotente (no borra datos existentes)
-- ============================================================================

USE PlantillaWeb;
GO

-- 1. TABLA DE REQUISITOS ACADÉMICOS CONFIGURABLES
IF OBJECT_ID(N'dbo.requisito_academico', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.requisito_academico (
        id_requisito   INT IDENTITY(1,1) PRIMARY KEY,
        codigo         VARCHAR(30)   NOT NULL UNIQUE,
        nombre         VARCHAR(150)  NOT NULL,
        descripcion    VARCHAR(255)  NULL,
        ciclo          VARCHAR(50)   NOT NULL DEFAULT 'Ambos', -- 'Auxiliar Técnico', 'Técnico', 'Ambos'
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

-- 2. AMPLIAR TABLA ESTUDIANTE CON CAMPOS DE EDAD Y APODERADO
IF COL_LENGTH('dbo.estudiante', 'edad') IS NULL
BEGIN
    ALTER TABLE dbo.estudiante ADD edad INT NULL;
END
GO

IF COL_LENGTH('dbo.estudiante', 'apoderado_nombres') IS NULL
BEGIN
    ALTER TABLE dbo.estudiante ADD apoderado_nombres VARCHAR(200) NULL;
END
GO

IF COL_LENGTH('dbo.estudiante', 'apoderado_parentesco') IS NULL
BEGIN
    ALTER TABLE dbo.estudiante ADD apoderado_parentesco VARCHAR(50) NULL;
END
GO

IF COL_LENGTH('dbo.estudiante', 'apoderado_telefono') IS NULL
BEGIN
    ALTER TABLE dbo.estudiante ADD apoderado_telefono VARCHAR(20) NULL;
END
GO

IF COL_LENGTH('dbo.estudiante', 'codigo_estudiante') IS NULL
BEGIN
    ALTER TABLE dbo.estudiante ADD codigo_estudiante VARCHAR(30) NULL;
END
GO

-- 3. AMPLIAR TABLA MATRICULA CON CAMPOS DE CICLO, MODALIDAD, DOCENTE Y ECONOMÍA
IF COL_LENGTH('dbo.matricula', 'tipo_matricula') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD tipo_matricula VARCHAR(20) NOT NULL DEFAULT 'PRIMERA';
END
GO

IF COL_LENGTH('dbo.matricula', 'cursos_recuperacion') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD cursos_recuperacion INT NOT NULL DEFAULT 0;
END
GO

IF COL_LENGTH('dbo.matricula', 'foto_carnet') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD foto_carnet VARCHAR(255) NULL;
END
GO

IF COL_LENGTH('dbo.solicitud_matricula', 'tipo_matricula') IS NULL
BEGIN
    ALTER TABLE dbo.solicitud_matricula ADD tipo_matricula VARCHAR(20) NOT NULL DEFAULT 'PRIMERA';
END
GO
IF COL_LENGTH('dbo.matricula_curso', 'id_docente') IS NULL
BEGIN
    ALTER TABLE dbo.matricula_curso ADD id_docente INT NULL;
    ALTER TABLE dbo.matricula_curso ADD CONSTRAINT FK_matcur_docente FOREIGN KEY (id_docente) REFERENCES dbo.docente(id_docente);
END
GO

IF COL_LENGTH('dbo.matricula', 'ciclo') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD ciclo VARCHAR(50) NOT NULL DEFAULT 'Técnico';
END
GO

IF COL_LENGTH('dbo.matricula', 'modalidad') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD modalidad VARCHAR(50) NOT NULL DEFAULT 'Presencial';
END
GO

IF COL_LENGTH('dbo.matricula', 'turno') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD turno VARCHAR(50) NOT NULL DEFAULT 'Mañana';
END
GO

IF COL_LENGTH('dbo.matricula', 'id_docente') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD id_docente INT NULL;
    ALTER TABLE dbo.matricula ADD CONSTRAINT FK_matricula_docente_resp FOREIGN KEY (id_docente) REFERENCES dbo.docente(id_docente);
END
GO

IF COL_LENGTH('dbo.matricula', 'descuento') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD descuento DECIMAL(10,2) NOT NULL DEFAULT 0.00;
END
GO

IF COL_LENGTH('dbo.matricula', 'total_pagar') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD total_pagar DECIMAL(10,2) NOT NULL DEFAULT 300.00;
END
GO

IF COL_LENGTH('dbo.matricula', 'estado_pago') IS NULL
BEGIN
    ALTER TABLE dbo.matricula ADD estado_pago VARCHAR(30) NOT NULL DEFAULT 'Pendiente';
END
GO

-- Asegurar longitud de columna estado en dbo.matricula
IF EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_NAME = 'matricula' AND COLUMN_NAME = 'estado' AND CHARACTER_MAXIMUM_LENGTH < 50
)
BEGIN
    ALTER TABLE dbo.matricula ALTER COLUMN estado VARCHAR(50) NOT NULL;
END
GO

-- 4. TABLA DE DOCUMENTOS DEL ESTUDIANTE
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
        estado            VARCHAR(30)   NOT NULL DEFAULT 'Presentado', -- 'Pendiente', 'Presentado', 'En revisión', 'Aprobado', 'Observado', 'Rechazado'
        observaciones     VARCHAR(MAX)  NULL,
        fecha_subida      DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
        fecha_revision    DATETIME2     NULL,
        id_usuario_reviso INT           NULL,
        CONSTRAINT FK_docest_estudiante FOREIGN KEY (id_estudiante) REFERENCES dbo.estudiante(id_estudiante),
        CONSTRAINT FK_docest_matricula  FOREIGN KEY (id_matricula) REFERENCES dbo.matricula(id_matricula),
        CONSTRAINT FK_docest_requisito  FOREIGN KEY (id_requisito) REFERENCES dbo.requisito_academico(id_requisito),
        CONSTRAINT FK_docest_usuario_rev FOREIGN KEY (id_usuario_reviso) REFERENCES dbo.usuario(id_usuario)
    );

    CREATE NONCLUSTERED INDEX IX_docest_estudiante ON dbo.documento_estudiante(id_estudiante);
    CREATE NONCLUSTERED INDEX IX_docest_matricula ON dbo.documento_estudiante(id_matricula);
END
GO

PRINT 'Actualización de Requisitos, Documentos y Matrícula completada exitosamente.';
GO
