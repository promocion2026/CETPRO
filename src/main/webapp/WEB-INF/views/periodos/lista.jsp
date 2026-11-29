<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="periodos" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="container-fluid py-2">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
        <div>
            <h1 class="h4 fw-bold mb-1" style="color:#681316;">
                <i class="fa-solid fa-calendar-days me-2"></i>Períodos Académicos
            </h1>
            <p class="text-muted small mb-0">Administración de períodos lectivos y control de vigencia para matrículas.</p>
        </div>
        <button type="button" class="btn btn-danger" style="background:#C0141B;border-color:#C0141B;border-radius:10px;"
                onclick="abrirModalNuevoPeriodo()">
            <i class="fa-solid fa-plus me-1"></i> Nuevo Período
        </button>
    </div>

    <c:if test="${not empty sessionScope.flashExito}">
        <div class="alert alert-success alert-dismissible fade show">
            <i class="fa-solid fa-circle-check me-2"></i><c:out value="${sessionScope.flashExito}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashExito" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger alert-dismissible fade show">
            <i class="fa-solid fa-triangle-exclamation me-2"></i><c:out value="${sessionScope.flashError}" />
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashError" scope="session" />
    </c:if>

    <c:if test="${not empty periodoVigente}">
        <div class="alert alert-info d-flex align-items-center gap-2 mb-3">
            <i class="fa-solid fa-calendar-check"></i>
            <span>Período vigente actual: <strong><c:out value="${periodoVigente.codigo}" /> — <c:out value="${periodoVigente.nombre}" /></strong>
                (${periodoVigente.fechaInicio} al ${periodoVigente.fechaFin})</span>
        </div>
    </c:if>

    <div class="card border-0 shadow-sm mb-3" style="border-radius:14px;">
        <div class="card-body">
            <form method="get" action="${ctx}/periodos" class="row g-2 align-items-end">
                <div class="col-md-5">
                    <label class="form-label small fw-semibold" for="qPeriodo">Buscar por código o nombre</label>
                    <input type="text" id="qPeriodo" name="q" class="form-control"
                           value="${fn:escapeXml(buscar)}" placeholder="Ej: 2026-I, Primer Semestre...">
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-semibold" for="estPeriodo">Estado</label>
                    <select id="estPeriodo" name="estado" class="form-select">
                        <option value="" ${empty estadoFiltro ? 'selected' : ''}>Todos</option>
                        <option value="activo" ${estadoFiltro == 'activo' ? 'selected' : ''}>Activo</option>
                        <option value="cerrado" ${estadoFiltro == 'cerrado' ? 'selected' : ''}>Cerrado</option>
                    </select>
                </div>
                <div class="col-md-4 d-flex gap-2">
                    <button type="submit" class="btn btn-primary"><i class="fa-solid fa-magnifying-glass me-1"></i> Buscar</button>
                    <a href="${ctx}/periodos" class="btn btn-outline-secondary">Limpiar</a>
                </div>
            </form>
        </div>
    </div>

    <div class="card border-0 shadow-sm" style="border-radius:14px;">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Código</th>
                            <th>Nombre del Período</th>
                            <th>Año</th>
                            <th>Fecha Inicio</th>
                            <th>Fecha Fin</th>
                            <th>Estado</th>
                            <th class="text-end">Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="p" items="${periodos}">
                            <tr>
                                <td class="fw-bold"><c:out value="${p.codigo}" /></td>
                                <td><c:out value="${p.nombre}" /></td>
                                <td><c:out value="${p.anioAcademico}" /></td>
                                <td><c:out value="${p.fechaInicio}" /></td>
                                <td><c:out value="${p.fechaFin}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${p.estado}">
                                            <span class="badge bg-success-subtle text-success border border-success-subtle">Activo</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary-subtle text-secondary border border-secondary-subtle">Cerrado</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end text-nowrap">
                                    <button type="button" class="btn btn-sm btn-outline-primary me-1"
                                            data-id="${p.idPeriodo}"
                                            data-codigo="${fn:escapeXml(p.codigo)}"
                                            data-nombre="${fn:escapeXml(p.nombre)}"
                                            data-anio="${p.anioAcademico}"
                                            data-inicio="${p.fechaInicio}"
                                            data-fin="${p.fechaFin}"
                                            data-estado="${p.estado}"
                                            onclick="abrirModalEditarPeriodo(this)">
                                        <i class="fa-solid fa-pen"></i> Editar
                                    </button>
                                    <form method="post" action="${ctx}/periodos" class="d-inline">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrf}" />
                                        <input type="hidden" name="accion" value="cambiar_estado" />
                                        <input type="hidden" name="idPeriodo" value="${p.idPeriodo}" />
                                        <input type="hidden" name="nuevoEstado" value="${p.estado ? '0' : '1'}" />
                                        <button type="submit" class="btn btn-sm ${p.estado ? 'btn-outline-warning' : 'btn-outline-success'}">
                                            <i class="fa-solid ${p.estado ? 'fa-lock' : 'fa-lock-open'}"></i>
                                            ${p.estado ? 'Cerrar' : 'Activar'}
                                        </button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty periodos}">
                            <tr>
                                <td colspan="7" class="text-center text-muted py-4">No se encontraron períodos académicos.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<!-- Modal Crear/Editar Período -->
<div class="modal fade" id="modalPeriodo" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow" style="border-radius:16px;">
            <form method="post" action="${ctx}/periodos" autocomplete="off">
                <input type="hidden" name="_csrf" value="${sessionScope.csrf}" />
                <input type="hidden" name="accion" value="guardar" />
                <input type="hidden" name="idPeriodo" id="pId" value="0" />
                <div class="modal-header">
                    <h5 class="modal-title fw-bold" id="modalPeriodoTitulo">Nuevo Período Académico</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body row g-3">
                    <div class="col-md-6">
                        <label class="form-label fw-semibold small" for="pCodigo">Código *</label>
                        <input type="text" class="form-control" id="pCodigo" name="codigo" required placeholder="Ej: 2026-I">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-semibold small" for="pAnio">Año Académico *</label>
                        <input type="number" class="form-control" id="pAnio" name="anioAcademico" required min="2000" max="2100">
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-semibold small" for="pNombre">Nombre *</label>
                        <input type="text" class="form-control" id="pNombre" name="nombre" required placeholder="Ej: Primer Período Académico 2026">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-semibold small" for="pInicio">Fecha Inicio *</label>
                        <input type="date" class="form-control" id="pInicio" name="fechaInicio" required>
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-semibold small" for="pFin">Fecha Fin *</label>
                        <input type="date" class="form-control" id="pFin" name="fechaFin" required>
                    </div>
                    <div class="col-12" id="grupoEstadoPeriodo" style="display:none;">
                        <label class="form-label fw-semibold small" for="pEstado">Estado</label>
                        <select class="form-select" id="pEstado" name="estado">
                            <option value="1">Activo</option>
                            <option value="0">Cerrado</option>
                        </select>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" class="btn btn-danger" style="background:#C0141B;border-color:#C0141B;">Guardar</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    function abrirModalNuevoPeriodo() {
        document.getElementById('modalPeriodoTitulo').textContent = 'Nuevo Período Académico';
        document.getElementById('pId').value = '0';
        document.getElementById('pCodigo').value = '';
        document.getElementById('pNombre').value = '';
        document.getElementById('pAnio').value = new Date().getFullYear();
        document.getElementById('pInicio').value = '';
        document.getElementById('pFin').value = '';
        document.getElementById('pEstado').value = '1';
        document.getElementById('grupoEstadoPeriodo').style.display = 'none';
        bootstrap.Modal.getOrCreateInstance(document.getElementById('modalPeriodo')).show();
    }

    function abrirModalEditarPeriodo(btn) {
        document.getElementById('modalPeriodoTitulo').textContent = 'Editar Período Académico';
        document.getElementById('pId').value = btn.dataset.id;
        document.getElementById('pCodigo').value = btn.dataset.codigo;
        document.getElementById('pNombre').value = btn.dataset.nombre;
        document.getElementById('pAnio').value = btn.dataset.anio;
        document.getElementById('pInicio').value = btn.dataset.inicio;
        document.getElementById('pFin').value = btn.dataset.fin;
        document.getElementById('pEstado').value = btn.dataset.estado === 'true' ? '1' : '0';
        document.getElementById('grupoEstadoPeriodo').style.display = 'block';
        bootstrap.Modal.getOrCreateInstance(document.getElementById('modalPeriodo')).show();
    }
</script>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
