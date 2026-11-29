<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="personas" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="container-fluid px-4 py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2 class="fw-bold mb-1" style="color:#8B1419;">
                <i class="fa-solid fa-folder-open me-2"></i>Expediente del Estudiante
            </h2>
            <p class="text-muted mb-0">Información personal, historial académico, pagos y documentación digital</p>
        </div>
        <div class="d-flex gap-2">
            <a href="${ctx}/personas" class="btn btn-outline-secondary">
                <i class="fa-solid fa-arrow-left me-1"></i> Volver al Directorio
            </a>
            <a href="${ctx}/matricula?accion=nueva" class="btn btn-danger">
                <i class="fa-solid fa-plus me-1"></i> Nueva Matrícula
            </a>
        </div>
    </div>

    <!-- Datos Personales -->
    <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-white border-bottom py-3">
            <h5 class="mb-0 fw-bold text-dark"><i class="fa-solid fa-id-card me-2 text-danger"></i>Datos Personales y Contacto</h5>
        </div>
        <div class="card-body">
            <div class="row g-3">
                <div class="col-md-4">
                    <small class="text-muted d-block">Apellidos y Nombres</small>
                    <span class="fw-bold fs-6">${estudiante.nombreCompleto}</span>
                </div>
                <div class="col-md-2">
                    <small class="text-muted d-block">Documento (${estudiante.tipoDocumento})</small>
                    <span class="fw-semibold">${estudiante.numeroDocumento}</span>
                </div>
                <div class="col-md-2">
                    <small class="text-muted d-block">Código Estudiante</small>
                    <span class="badge bg-secondary-subtle text-dark">${not empty estudiante.codigoEstudiante ? estudiante.codigoEstudiante : '-'}</span>
                </div>
                <div class="col-md-2">
                    <small class="text-muted d-block">Teléfono</small>
                    <span>${not empty estudiante.telefono ? estudiante.telefono : 'No registrado'}</span>
                </div>
                <div class="col-md-2">
                    <small class="text-muted d-block">Estado</small>
                    <c:choose>
                        <c:when test="${estudiante.estado}">
                            <span class="badge bg-success">Activo</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-secondary">Inactivo</span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="col-md-4">
                    <small class="text-muted d-block">Correo Electrónico</small>
                    <span>${not empty estudiante.email ? estudiante.email : 'No registrado'}</span>
                </div>
                <div class="col-md-4">
                    <small class="text-muted d-block">Dirección</small>
                    <span>${not empty estudiante.direccion ? estudiante.direccion : 'No registrada'}</span>
                </div>
                <div class="col-md-4">
                    <small class="text-muted d-block">Programa Actual</small>
                    <span class="fw-semibold text-danger">${not empty estudiante.programaActual ? estudiante.programaActual : 'Sin programa asignado'}</span>
                </div>
            </div>
        </div>
    </div>

    <!-- Historial de Matrículas -->
    <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-white border-bottom py-3 d-flex justify-content-between align-items-center">
            <h5 class="mb-0 fw-bold text-dark"><i class="fa-solid fa-graduation-cap me-2 text-danger"></i>Historial de Matrículas (${matriculas.size()})</h5>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Código</th>
                            <th>Programa</th>
                            <th>Período</th>
                            <th>Turno</th>
                            <th>Estado</th>
                            <th>Fecha</th>
                            <th class="text-end">Constancia</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="m" items="${matriculas}">
                            <tr>
                                <td class="fw-semibold">${m.codigoSolicitud}</td>
                                <td>${m.nombrePrograma}</td>
                                <td><span class="badge bg-light text-dark border">${m.nombrePeriodo}</span></td>
                                <td>${not empty m.turno ? m.turno : '-'}</td>
                                <td><span class="badge bg-primary-subtle text-primary">${m.estadoSolicitud}</span></td>
                                <td>${m.fechaSolicitud}</td>
                                <td class="text-end">
                                    <a href="${ctx}/matricula?accion=constancia&id=${m.idMatricula}" class="btn btn-sm btn-outline-danger">
                                        <i class="fa-solid fa-file-pdf me-1"></i> Constancia
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty matriculas}">
                            <tr>
                                <td colspan="7" class="text-center py-4 text-muted">No registra matrículas en la base de datos.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Historial de Pagos -->
    <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-white border-bottom py-3">
            <h5 class="mb-0 fw-bold text-dark"><i class="fa-solid fa-money-bill-wave me-2 text-danger"></i>Historial de Pagos (${pagos.size()})</h5>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Código Pago</th>
                            <th>Concepto</th>
                            <th>Medio</th>
                            <th>Fecha</th>
                            <th>Monto</th>
                            <th>Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="p" items="${pagos}">
                            <tr>
                                <td class="fw-semibold">${p.codigoPago}</td>
                                <td>${p.concepto}</td>
                                <td>${p.medioPago}</td>
                                <td>${p.fechaPago}</td>
                                <td class="fw-bold">S/ <fmt:formatNumber value="${p.monto}" pattern="#,##0.00"/></td>
                                <td><span class="badge ${p.estado == 'Pagado' || p.estado == 'Confirmado' ? 'bg-success' : 'bg-warning text-dark'}">${p.estado}</span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty pagos}">
                            <tr>
                                <td colspan="6" class="text-center py-4 text-muted">No registra pagos asociados.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- Documentos Adjuntos -->
    <div class="card border-0 shadow-sm rounded-4 mb-4">
        <div class="card-header bg-white border-bottom py-3">
            <h5 class="mb-0 fw-bold text-dark"><i class="fa-solid fa-file-arrow-up me-2 text-danger"></i>Documentación Digital (${documentos.size()})</h5>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Requisito</th>
                            <th>Archivo</th>
                            <th>Estado</th>
                            <th class="text-end">Acción</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="doc" items="${documentos}">
                            <tr>
                                <td class="fw-semibold">${doc.nombreRequisito}</td>
                                <td>${doc.nombreOriginal}</td>
                                <td><span class="badge bg-info-subtle text-info-emphasis">${doc.estado}</span></td>
                                <td class="text-end">
                                    <a href="${ctx}/documentos?accion=descargar&id=${doc.idDocumento}" class="btn btn-sm btn-outline-secondary">
                                        <i class="fa-solid fa-download me-1"></i> Descargar
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty documentos}">
                            <tr>
                                <td colspan="4" class="text-center py-4 text-muted">No hay documentos adjuntos registrados.</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
