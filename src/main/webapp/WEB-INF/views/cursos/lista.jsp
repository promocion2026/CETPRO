<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="cursos" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<%-- ══ CABECERA DE PÁGINA ══════════════════════════════════════════════════ --%>
<div class="page-header">
    <div>
        <h3 class="page-title"><i class="fa-solid fa-book-open me-2"></i>Gestión de Cursos</h3>
        <nav aria-label="breadcrumb">
            <ol class="breadcrumb">
                <li class="breadcrumb-item"><a href="${ctx}/dashboard">Inicio</a></li>
                <li class="breadcrumb-item active" aria-current="page">Cursos</li>
            </ol>
        </nav>
    </div>
</div>

<div class="page-content">

<%-- ══ FILTROS: PROGRAMA → CICLO ════════════════════════════════════════════ --%>
<div class="table-card mb-4">
    <div class="table-header">
        <span class="card-header-tabla"><i class="fa-solid fa-filter text-primary me-2"></i>Filtrar cursos</span>
    </div>
    <div class="p-3">
        <form method="GET" action="${ctx}/cursos" id="formFiltros" class="row g-3 align-items-end">

            <%-- 1. Seleccionar Programa (obligatorio primero) --%>
            <div class="col-12 col-md-5">
                <label class="form-label fw-semibold" for="selPrograma">
                    <i class="fa-solid fa-graduation-cap me-1 text-danger"></i> Programa de Estudios
                </label>
                <select name="idPrograma" id="selPrograma" class="form-select"
                        onchange="document.getElementById('formFiltros').submit()">
                    <c:forEach var="p" items="${programas}">
                        <option value="${p.idPrograma}" ${selPrograma == p.idPrograma ? 'selected' : ''}>
                            <c:out value="${p.nombre}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <%-- 2. Ciclo (depende del programa seleccionado) --%>
            <div class="col-12 col-md-3">
                <label class="form-label fw-semibold" for="selCiclo">
                    <i class="fa-solid fa-layer-group me-1 text-primary"></i> Ciclo Académico
                </label>
                <select name="ciclo" id="selCiclo" class="form-select"
                        onchange="document.getElementById('formFiltros').submit()">
                    <option value="" ${empty selCiclo ? 'selected' : ''}>-- Todos los ciclos --</option>
                    <option value="Auxiliar Técnico" ${'Auxiliar Técnico' == selCiclo ? 'selected' : ''}>Auxiliar Técnico</option>
                    <option value="Técnico"          ${'Técnico'          == selCiclo ? 'selected' : ''}>Técnico</option>
                    <option value="Ambos"             ${'Ambos'            == selCiclo ? 'selected' : ''}>Ambos (todos)</option>
                </select>
            </div>

            <%-- 3. Búsqueda por nombre/código --%>
            <div class="col-12 col-md-4">
                <label class="form-label fw-semibold" for="txtBuscar">
                    <i class="fa-solid fa-magnifying-glass me-1"></i> Buscar
                </label>
                <div class="input-group">
                    <input type="text" name="q" id="txtBuscar" class="form-control"
                           placeholder="Nombre o código del curso…" value="${fn:escapeXml(buscar)}">
                    <button class="btn btn-primary" type="submit">Buscar</button>
                </div>
            </div>
        </form>
    </div>
</div>

<%-- ══ TABLA DE CURSOS ════════════════════════════════════════════════════= --%>
<div class="table-card">
    <div class="table-header">
        <span class="card-header-tabla">
            <i class="fa-solid fa-list text-primary me-2"></i>
            Cursos del programa
            <c:forEach var="p" items="${programas}">
                <c:if test="${p.idPrograma == selPrograma}">— <strong><c:out value="${p.nombre}" /></strong></c:if>
            </c:forEach>
            <span class="badge bg-secondary ms-2">${totalCursos} cursos</span>
        </span>

        <%-- Botón Nuevo Curso solo para administrador --%>
        <c:if test="${sessionScope.usuario.administrador}">
            <button type="button" class="btn btn-primary"
                    data-bs-toggle="modal" data-bs-target="#modalCurso"
                    onclick="abrirModalNuevo()">
                <i class="fa-solid fa-plus me-1"></i>Nuevo Curso
            </button>
        </c:if>
    </div>

    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0 tabla-plantilla" id="tablaCursos">
            <thead>
            <tr>
                <th>N°</th>
                <th>Código</th>
                <th>Nombre del Curso / Unidad Didáctica</th>
                <th>Módulo Formativo</th>
                <th>Ciclo</th>
                <th>Semestre</th>
                <th class="text-center">Créditos</th>
                <th class="text-center">Hrs/Sem</th>
                <th>Docente asignado</th>
                <th class="text-center">Inscritos</th>
                <th class="text-center">Estado</th>
                <c:if test="${sessionScope.usuario.administrador}">
                    <th class="text-end">Acción</th>
                </c:if>
            </tr>
            </thead>
            <tbody>
            <c:choose>
                <c:when test="${empty cursos}">
                    <tr>
                        <td colspan="12" class="text-center text-muted py-5">
                            <i class="fa-solid fa-inbox fa-2x mb-2 d-block opacity-25"></i>
                            No hay cursos registrados para este programa y ciclo.
                        </td>
                    </tr>
                </c:when>
                <c:otherwise>
                    <c:forEach var="c" items="${cursos}" varStatus="f">
                        <tr>
                            <td>${f.index + 1}</td>
                            <td><span class="badge bg-light text-dark border fw-semibold font-monospace"><c:out value="${c.codigo}" /></span></td>
                            <td class="fw-semibold"><c:out value="${c.nombre}" /></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty c.nombreModulo}">
                                        <span class="badge bg-primary-subtle text-primary border border-primary-subtle" title="${fn:escapeXml(c.nombreModulo)}">
                                            <i class="fa-solid fa-cubes me-1"></i><c:out value="${c.nombreModulo}"/>
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-muted small">Sin módulo asignado</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${c.ciclo == 'Auxiliar Técnico'}">
                                        <span class="badge" style="background:#e8f4fd;color:#0369a1;border:1px solid #bae6fd;">Aux. Técnico</span>
                                    </c:when>
                                    <c:when test="${c.ciclo == 'Técnico'}">
                                        <span class="badge" style="background:#f0fdf4;color:#166534;border:1px solid #bbf7d0;">Técnico</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-light text-muted border">Ambos</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${c.semestre}" /></td>
                            <td class="text-center">${c.creditos}</td>
                            <td class="text-center">${c.horasSemanales}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty c.nombreDocente}">
                                        <i class="fa-solid fa-chalkboard-user text-danger me-1" style="font-size:.8rem;"></i>
                                        <c:out value="${c.nombreDocente}" />
                                    </c:when>
                                    <c:otherwise><span class="text-muted small">Sin asignar</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-center">
                                <span class="badge ${c.totalEstudiantes > 0 ? 'bg-primary' : 'bg-light text-muted border'}">
                                    ${c.totalEstudiantes}
                                </span>
                            </td>
                            <td class="text-center">
                                <c:choose>
                                    <c:when test="${c.estado}"><span class="badge badge-success">Activo</span></c:when>
                                    <c:otherwise><span class="badge badge-danger">Inactivo</span></c:otherwise>
                                </c:choose>
                            </td>
                            <c:if test="${sessionScope.usuario.administrador}">
                                <td class="text-end">
                                    <button type="button" class="btn btn-accion btn-accion-primary"
                                            title="Editar curso"
                                            onclick="abrirModalEditar(
                                                '${c.idCurso}',
                                                '${fn:escapeXml(c.codigo)}',
                                                '${fn:escapeXml(c.nombre)}',
                                                '${fn:escapeXml(c.ciclo)}',
                                                '${fn:escapeXml(c.semestre)}',
                                                '${c.creditos}',
                                                '${c.horasSemanales}',
                                                '${c.idPrograma}',
                                                '${c.estado}',
                                                '${c.idModuloFormativo != null ? c.idModuloFormativo : ''}'
                                            )">
                                        <i class="fa-solid fa-pen-to-square"></i>
                                    </button>
                                    <c:if test="${c.totalEstudiantes == 0}">
                                        <form method="post" action="${ctx}/cursos" class="d-inline"
                                              onsubmit="return confirm('¿Desactivar el curso «${fn:escapeXml(c.nombre)}»? Esta acción no elimina datos.')">
                                            <input type="hidden" name="_csrf"      value="${sessionScope.csrf}">
                                            <input type="hidden" name="accion"     value="eliminar">
                                            <input type="hidden" name="idCurso"    value="${c.idCurso}">
                                            <input type="hidden" name="idPrograma" value="${selPrograma}">
                                            <input type="hidden" name="ciclo"      value="${selCiclo}">
                                            <button type="submit" class="btn btn-accion btn-accion-danger" title="Desactivar">
                                                <i class="fa-solid fa-ban"></i>
                                            </button>
                                        </form>
                                    </c:if>
                                </td>
                            </c:if>
                        </tr>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%-- ══ MODAL: CREAR / EDITAR CURSO ══════════════════════════════════════════ --%>
<c:if test="${sessionScope.usuario.administrador}">
<div class="modal fade" id="modalCurso" tabindex="-1" aria-labelledby="modalCursoLabel" aria-hidden="true">
    <div class="modal-dialog modal-lg">
        <div class="modal-content">
            <div class="modal-header" style="background:#8B1419;">
                <h5 class="modal-title text-white fw-bold" id="modalCursoLabel">
                    <i class="fa-solid fa-book me-2"></i>
                    <span id="modalCursoTitulo">Nuevo Curso</span>
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <form method="post" action="${ctx}/cursos" autocomplete="off" data-cargando novalidate>
                <input type="hidden" name="_csrf"   value="${sessionScope.csrf}">
                <input type="hidden" name="accion"  value="guardar">
                <input type="hidden" name="idCurso" id="hiddenIdCurso" value="0">
                <div class="modal-body p-4">
                    <div class="row g-3">

                        <%-- Programa (1) — selector principal --%>
                        <div class="col-12">
                            <label class="form-label fw-semibold" for="modalIdPrograma">
                                <i class="fa-solid fa-graduation-cap me-1 text-danger"></i>
                                Programa de Estudios <span class="text-danger">*</span>
                            </label>
                            <select name="idPrograma" id="modalIdPrograma" class="form-select" required onchange="actualizarModulosDisponibles()">
                                <option value="">-- Selecciona un programa primero --</option>
                                <c:forEach var="p" items="${programas}">
                                    <option value="${p.idPrograma}" ${selPrograma == p.idPrograma ? 'selected' : ''}>
                                        <c:out value="${p.nombre}" />
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="form-text">El programa determina a qué carrera pertenece el curso.</div>
                        </div>

                        <%-- Ciclo (2) — depende del programa --%>
                        <div class="col-12 col-md-6">
                            <label class="form-label fw-semibold" for="modalCiclo">
                                <i class="fa-solid fa-layer-group me-1 text-primary"></i>
                                Ciclo Académico <span class="text-danger">*</span>
                            </label>
                            <select name="ciclo" id="modalCiclo" class="form-select" required onchange="actualizarModulosDisponibles()">
                                <option value="Auxiliar Técnico">Auxiliar Técnico</option>
                                <option value="Técnico">Técnico</option>
                                <option value="Ambos">Ambos ciclos</option>
                            </select>
                            <div class="form-text">Los cursos de «Ambos» aparecen en los dos ciclos.</div>
                        </div>

                        <%-- Módulo formativo (3) --%>
                        <div class="col-12 col-md-6">
                            <label class="form-label fw-semibold" for="modalIdModulo">
                                <i class="fa-solid fa-cubes me-1 text-danger"></i>
                                Módulo Formativo
                            </label>
                            <select name="idModuloFormativo" id="modalIdModulo" class="form-select">
                                <option value="">-- Sin módulo asignado --</option>
                                <c:forEach var="m" items="${modulos}">
                                    <option value="${m.idModuloFormativo}">
                                        <c:out value="${m.codigo}" /> - <c:out value="${m.nombre}" /> (<c:out value="${m.ciclo}" />)
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="form-text">Opcional. Asocia la unidad a un módulo oficial del catálogo.</div>
                        </div>

                        <%-- Semestre --%>
                        <div class="col-12 col-md-6">
                            <label class="form-label fw-semibold" for="modalSemestre">Semestre</label>
                            <select name="semestre" id="modalSemestre" class="form-select">
                                <option value="I Semestre">I Semestre</option>
                                <option value="II Semestre">II Semestre</option>
                                <option value="III Semestre">III Semestre</option>
                                <option value="IV Semestre">IV Semestre</option>
                                <option value="V Semestre">V Semestre</option>
                                <option value="VI Semestre">VI Semestre</option>
                            </select>
                        </div>

                        <%-- Código --%>
                        <div class="col-12 col-md-4">
                            <label class="form-label fw-semibold" for="modalCodigo">
                                Código <span class="text-danger">*</span>
                            </label>
                            <input type="text" name="codigo" id="modalCodigo" class="form-control text-uppercase"
                                   maxlength="20" placeholder="Ej: SOFT-101" required>
                            <div class="form-text">Único dentro del mismo programa y ciclo.</div>
                        </div>

                        <%-- Créditos --%>
                        <div class="col-6 col-md-4">
                            <label class="form-label fw-semibold" for="modalCreditos">Créditos</label>
                            <input type="number" name="creditos" id="modalCreditos" class="form-control"
                                   min="1" max="10" value="4">
                        </div>

                        <%-- Horas semanales --%>
                        <div class="col-6 col-md-4">
                            <label class="form-label fw-semibold" for="modalHoras">Hrs / Semana</label>
                            <input type="number" name="horasSemanales" id="modalHoras" class="form-control"
                                   min="1" max="40" value="6">
                        </div>

                        <%-- Nombre --%>
                        <div class="col-12">
                            <label class="form-label fw-semibold" for="modalNombre">
                                Nombre del Curso / Módulo <span class="text-danger">*</span>
                            </label>
                            <input type="text" name="nombre" id="modalNombre" class="form-control"
                                   maxlength="150" placeholder="Ej: Desarrollo de Aplicaciones Web I" required>
                        </div>

                        <%-- Estado (solo visible al editar) --%>
                        <div class="col-12" id="filaEstado" style="display:none;">
                            <div class="form-check form-switch">
                                <input class="form-check-input" type="checkbox" name="estado"
                                       id="modalEstado" value="1" checked>
                                <label class="form-check-label fw-semibold" for="modalEstado">Curso activo</label>
                            </div>
                        </div>

                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" class="btn btn-primary">
                        <i class="fa-solid fa-floppy-disk me-1"></i>Guardar Curso
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>
</c:if>

</div><%-- /page-content --%>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>

<script>
(function () {
    "use strict";

    // ── DataTables ──────────────────────────────────────────────────────────
    function inicializarTablaCursos() {
        var tabla = document.getElementById("tablaCursos");
        if (tabla && typeof $ !== "undefined" && typeof $.fn.DataTable !== "undefined") {
            $(tabla).DataTable({
                language: window.datatables_es_config || {},
                pageLength: 25,
                order: [[3, "asc"], [4, "asc"], [1, "asc"]],
                responsive: true,
                columnDefs: [
                    { orderable: false, targets: [-1] }
                ]
            });
        }
    }
    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", inicializarTablaCursos);
    } else {
        inicializarTablaCursos();
    }

    // ── Módulos formativos dependientes ──────────────────────────────────
    function actualizarModulosDisponibles(idModuloSeleccionar) {
        var idProg = document.getElementById("modalIdPrograma").value;
        var ciclo = document.getElementById("modalCiclo").value;
        var selModulo = document.getElementById("modalIdModulo");
        if (!selModulo) return;

        if (!idProg) {
            selModulo.innerHTML = '<option value="">-- Sin módulo asignado --</option>';
            return;
        }

        var url = "${ctx}/modulos?accion=por_programa&idPrograma=" + encodeURIComponent(idProg) +
                  "&ciclo=" + encodeURIComponent(ciclo || "");

        fetch(url)
            .then(function (r) { return r.json(); })
            .then(function (lista) {
                var html = '<option value="">-- Sin módulo asignado --</option>';
                if (lista && lista.length > 0) {
                    lista.forEach(function (m) {
                        var sel = (idModuloSeleccionar && idModuloSeleccionar == m.id) ? ' selected' : '';
                        html += '<option value="' + m.id + '"' + sel + '>' +
                                m.codigo + ' - ' + m.nombre + ' (' + m.ciclo + ')</option>';
                    });
                }
                selModulo.innerHTML = html;
                if (idModuloSeleccionar) {
                    selModulo.value = idModuloSeleccionar;
                }
            })
            .catch(function () {
                // Si falla AJAX o no hay conexión, mantener las opciones cargadas en el JSP
            });
    }

    // ── Modal: nuevo curso ──────────────────────────────────────────────────
    window.abrirModalNuevo = function () {
        document.getElementById("modalCursoTitulo").textContent = "Nuevo Curso";
        document.getElementById("hiddenIdCurso").value = "0";
        document.getElementById("modalCodigo").value  = "";
        document.getElementById("modalNombre").value  = "";
        document.getElementById("modalCreditos").value = "4";
        document.getElementById("modalHoras").value    = "6";
        document.getElementById("modalCiclo").value = "${not empty selCiclo ? selCiclo : 'Auxiliar Técnico'}";
        document.getElementById("modalSemestre").value = "I Semestre";
        document.getElementById("modalIdModulo").value = "";
        document.getElementById("filaEstado").style.display = "none";
        document.getElementById("modalIdPrograma").value = "${selPrograma}";
        actualizarModulosDisponibles();
    };

    // ── Modal: editar curso ─────────────────────────────────────────────────
    window.abrirModalEditar = function (id, codigo, nombre, ciclo, semestre, creditos, horas, idPrograma, estado, idModulo) {
        document.getElementById("modalCursoTitulo").textContent = "Editar Curso";
        document.getElementById("hiddenIdCurso").value          = id;
        document.getElementById("modalCodigo").value            = codigo;
        document.getElementById("modalNombre").value            = nombre;
        document.getElementById("modalCiclo").value             = ciclo;
        document.getElementById("modalSemestre").value          = semestre;
        document.getElementById("modalCreditos").value          = creditos;
        document.getElementById("modalHoras").value             = horas;
        document.getElementById("modalIdPrograma").value        = idPrograma;
        document.getElementById("filaEstado").style.display     = "";
        document.getElementById("modalEstado").checked          = (estado === "true");
        actualizarModulosDisponibles(idModulo);
        var modal = new bootstrap.Modal(document.getElementById("modalCurso"));
        modal.show();
    };

})();
</script>
