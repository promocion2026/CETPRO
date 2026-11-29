-- ============================================================================
-- MIGRACIÓN INCREMENTAL: TABLA MODULO_FORMATIVO
-- CETPRO Nuestra Señora de las Mercedes
-- Idempotente: no elimina tablas ni registros existentes.
-- No modifica dbo.programa ni dbo.curso. No inserta datos ficticios.
-- ============================================================================

USE PlantillaWeb;
GO

IF OBJECT_ID(N'dbo.modulo_formativo', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.modulo_formativo (
        id_modulo_formativo INT IDENTITY(1,1) NOT NULL,
        id_programa         INT           NOT NULL,
        ciclo               VARCHAR(30)   NOT NULL,
        codigo              VARCHAR(20)   NOT NULL,
        nombre              VARCHAR(150)  NOT NULL,
        numero_orden        INT           NOT NULL DEFAULT 1,
        horas_totales       INT           NULL,
        creditos_totales    INT           NULL,
        estado              BIT           NOT NULL DEFAULT 1,
        fecha_registro      DATETIME2     NOT NULL DEFAULT SYSDATETIME(),

        CONSTRAINT PK_modulo_formativo PRIMARY KEY CLUSTERED (id_modulo_formativo),
        CONSTRAINT FK_modulo_formativo_programa FOREIGN KEY (id_programa) 
            REFERENCES dbo.programa(id_programa),
        CONSTRAINT UQ_modulo_formativo_prog_ciclo_codigo UNIQUE (id_programa, ciclo, codigo)
    );

    PRINT 'Tabla dbo.modulo_formativo creada exitosamente.';
END
ELSE
BEGIN
    PRINT 'Tabla dbo.modulo_formativo ya existe. Se omite CREATE TABLE.';
END
GO

-- Índice de búsqueda para optimizar consultas por programa, ciclo y estado
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes 
    WHERE name = 'IX_modulo_formativo_prog_ciclo_estado' 
      AND object_id = OBJECT_ID('dbo.modulo_formativo')
)
BEGIN
    CREATE NONCLUSTERED INDEX IX_modulo_formativo_prog_ciclo_estado
        ON dbo.modulo_formativo (id_programa, ciclo, estado)
        INCLUDE (codigo, nombre, numero_orden, horas_totales, creditos_totales);
    
    PRINT 'Índice IX_modulo_formativo_prog_ciclo_estado creado exitosamente.';
END
ELSE
BEGIN
    PRINT 'Índice IX_modulo_formativo_prog_ciclo_estado ya existe.';
END
GO

PRINT 'Migración modulo_formativo completada exitosamente.';
GO
