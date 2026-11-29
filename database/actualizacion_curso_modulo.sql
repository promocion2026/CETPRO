-- ============================================================================
-- MIGRACIÓN INCREMENTAL: VINCULAR CURSOS CON MÓDULOS FORMATIVOS
-- CETPRO Nuestra Señora de las Mercedes
-- Idempotente: no elimina tablas ni registros existentes.
-- No modifica valores de cursos históricos (quedan con id_modulo_formativo NULL).
-- ============================================================================

USE PlantillaWeb;
GO

SET ANSI_NULLS ON;
GO
SET QUOTED_IDENTIFIER ON;
GO

-- 1. Agregar columna id_modulo_formativo a dbo.curso si no existe
IF COL_LENGTH('dbo.curso', 'id_modulo_formativo') IS NULL
BEGIN
    ALTER TABLE dbo.curso ADD id_modulo_formativo INT NULL;
    PRINT 'Columna id_modulo_formativo agregada a dbo.curso.';
END
ELSE
BEGIN
    PRINT 'Columna id_modulo_formativo ya existe en dbo.curso.';
END
GO

-- 2. Clave foránea referenciando a dbo.modulo_formativo(id_modulo_formativo)
IF NOT EXISTS (
    SELECT 1 FROM sys.foreign_keys 
    WHERE name = 'FK_curso_modulo_formativo' 
      AND parent_object_id = OBJECT_ID('dbo.curso')
)
BEGIN
    ALTER TABLE dbo.curso
        ADD CONSTRAINT FK_curso_modulo_formativo
        FOREIGN KEY (id_modulo_formativo)
        REFERENCES dbo.modulo_formativo(id_modulo_formativo);

    PRINT 'Clave foránea FK_curso_modulo_formativo creada exitosamente.';
END
ELSE
BEGIN
    PRINT 'Clave foránea FK_curso_modulo_formativo ya existe.';
END
GO

-- 3. Índice para acelerar consultas por módulo formativo
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes 
    WHERE name = 'IX_curso_modulo_formativo' 
      AND object_id = OBJECT_ID('dbo.curso')
)
BEGIN
    CREATE NONCLUSTERED INDEX IX_curso_modulo_formativo
        ON dbo.curso (id_modulo_formativo);

    PRINT 'Índice IX_curso_modulo_formativo creado exitosamente.';
END
ELSE
BEGIN
    PRINT 'Índice IX_curso_modulo_formativo ya existe.';
END
GO

PRINT 'Migración vinculación curso - módulo formativo completada exitosamente.';
GO
