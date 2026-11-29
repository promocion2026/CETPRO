-- ============================================================================
-- MIGRACIÓN INCREMENTAL: CAMPO CICLO EN CURSOS
-- CETPRO Nuestra Señora de las Mercedes
-- Idempotente: no elimina tablas ni registros existentes.
-- Usa SQL dinámico para evitar errores de parsing cuando la columna no existe.
-- Ejecutar en SQL Server Management Studio o sqlcmd sobre la base PlantillaWeb.
-- ============================================================================

USE PlantillaWeb;
GO

-- 1. Agregar columna ciclo en dbo.curso si no existe
--    Valores válidos: 'Auxiliar Técnico' | 'Técnico' | 'Ambos'
IF COL_LENGTH('dbo.curso', 'ciclo') IS NULL
BEGIN
    EXEC sp_executesql N'ALTER TABLE dbo.curso ADD ciclo VARCHAR(30) NOT NULL DEFAULT ''Ambos'';';

    -- Inferir ciclo desde semestre para cursos existentes:
    --   I y II Semestre  → Auxiliar Técnico
    --   III en adelante  → Técnico
    EXEC sp_executesql N'
        UPDATE dbo.curso
        SET ciclo = CASE
            WHEN semestre IN (''I Semestre'', ''II Semestre'') THEN ''Auxiliar Técnico''
            WHEN semestre IN (''III Semestre'', ''IV Semestre'', ''V Semestre'', ''VI Semestre'') THEN ''Técnico''
            ELSE ''Ambos''
        END;
    ';

    PRINT 'Columna ciclo agregada y valores inferidos desde semestre.';
END
ELSE
    PRINT 'Columna ciclo ya existe. Se omite ALTER TABLE.';
GO

-- 2. Índice para acelerar consultas por programa + ciclo
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'IX_curso_programa_ciclo_estado'
      AND object_id = OBJECT_ID('dbo.curso')
)
BEGIN
    EXEC sp_executesql N'
        CREATE NONCLUSTERED INDEX IX_curso_programa_ciclo_estado
            ON dbo.curso (id_programa, ciclo, estado)
            INCLUDE (nombre, codigo, semestre, creditos, horas_semanales);
    ';
    PRINT 'Índice IX_curso_programa_ciclo_estado creado.';
END
ELSE
    PRINT 'Índice IX_curso_programa_ciclo_estado ya existe. Se omite.';
GO

-- 3. Restricción UNIQUE para evitar duplicados: mismo programa+ciclo+código.
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE name = 'UQ_curso_programa_ciclo_codigo'
      AND object_id = OBJECT_ID('dbo.curso')
)
BEGIN
    -- Desduplicar si hay códigos repetidos en mismo programa+ciclo
    EXEC sp_executesql N'
        WITH duplicados AS (
            SELECT id_curso,
                   codigo,
                   ROW_NUMBER() OVER (PARTITION BY id_programa, ciclo, codigo ORDER BY id_curso) AS rn
            FROM dbo.curso
        )
        UPDATE d
        SET codigo = d.codigo + ''_'' + CAST(d.rn AS VARCHAR)
        FROM dbo.curso c
        INNER JOIN duplicados d ON c.id_curso = d.id_curso
        WHERE d.rn > 1;
    ';

    EXEC sp_executesql N'
        ALTER TABLE dbo.curso
            ADD CONSTRAINT UQ_curso_programa_ciclo_codigo
            UNIQUE (id_programa, ciclo, codigo);
    ';
    PRINT 'Restricción UNIQUE UQ_curso_programa_ciclo_codigo creada.';
END
ELSE
    PRINT 'Restricción UNIQUE ya existe. Se omite.';
GO

PRINT 'Migración ciclo en dbo.curso completada exitosamente.';
GO
