USE [PlantillaWeb];
GO

-- 1. Asegurar columnas de compatibilidad en dbo.producto
IF COL_LENGTH('dbo.producto', 'precio') IS NULL
BEGIN
    ALTER TABLE dbo.producto ADD precio AS precio_venta;
END
GO

IF COL_LENGTH('dbo.producto', 'cantidad') IS NULL
BEGIN
    ALTER TABLE dbo.producto ADD cantidad AS stock;
END
GO

-- 2. Asegurar dbo.curso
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

    IF @pSoft IS NULL SET @pSoft = (SELECT TOP 1 id_programa FROM dbo.programa);
    IF @pGraf IS NULL SET @pGraf = @pSoft;
    IF @pElec IS NULL SET @pElec = @pSoft;
    IF @dDoc1 IS NULL SET @dDoc1 = (SELECT TOP 1 id_docente FROM dbo.docente);
    IF @dDoc2 IS NULL SET @dDoc2 = @dDoc1;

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

-- 3. Asegurar dbo.matricula_curso
IF OBJECT_ID(N'dbo.matricula_curso', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.matricula_curso (
        id_matricula_curso INT IDENTITY(1,1) PRIMARY KEY,
        id_matricula       INT         NOT NULL,
        id_curso           INT         NOT NULL,
        tipo_cursado       VARCHAR(30) NOT NULL DEFAULT 'Regular', -- 'Regular' o 'Recuperacion'
        estado             VARCHAR(20) NOT NULL DEFAULT 'Matriculado',
        nota_final         DECIMAL(4,2) NULL,
        CONSTRAINT FK_matcur_matricula FOREIGN KEY (id_matricula) REFERENCES dbo.matricula(id_matricula) ON DELETE CASCADE,
        CONSTRAINT FK_matcur_curso     FOREIGN KEY (id_curso) REFERENCES dbo.curso(id_curso)
    );
END
GO
