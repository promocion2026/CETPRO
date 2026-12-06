<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="matriculas" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="container-fluid py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h3 class="mb-1 fw-bold" style="color:#8B1419;">Registro de Matrícula (Nuevo Módulo)</h3>
            <p class="text-muted mb-0">Módulo paralelo limpio con validación CSRF y carga multipart</p>
        </div>
        <a href="${ctx}/matricula" class="btn btn-outline-secondary">Volver al módulo anterior</a>
    </div>

    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger">${sessionScope.flashError}</div>
        <c:remove var="flashError" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.flashExito}">
        <div class="alert alert-success">${sessionScope.flashExito}</div>
        <c:remove var="flashExito" scope="session" />
    </c:if>

    <form id="formMatriculaV2" method="POST" action="${ctx}/matricula-v2" enctype="multipart/form-data">
        <input type="hidden" name="_csrf" value="${sessionScope.csrf}">

        <div class="card shadow-sm border-0 mb-4">
            <div class="card-header bg-white fw-semibold">1. Tipo de Matrícula y Estudiante</div>
            <div class="card-body row g-3">
                <div class="col-md-4">
                    <label class="form-label">Tipo de Matrícula</label>
                    <select name="tipoMatricula" id="tipoMatriculaV2" class="form-select">
                        <option value="Primer Ingreso">Primer Ingreso</option>
                        <option value="Ratificación">Ratificación</option>
                    </select>
                </div>

                <div class="col-md-8" id="bloqueRatificacionV2" style="display:none;">
                    <label class="form-label">Estudiante Existente</label>
                    <select name="idEstudianteExistente" id="idEstudianteExistenteV2" class="form-select">
                        <option value="0">-- Seleccione estudiante --</option>
                        <c:forEach var="est" items="${estudiantes}">
                            <option value="${est.idEstudiante}">${est.numeroDocumento} - ${est.nombres} ${est.apellidoPaterno} ${est.apellidoMaterno}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-12" id="bloquePrimerIngresoV2">
                    <div class="row g-3">
                        <div class="col-md-3">
                            <label class="form-label">DNI *</label>
                            <input type="text" name="documento" id="dniV2" class="form-control" maxlength="12">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">Nombres *</label>
                            <input type="text" name="nombres" id="nombresV2" class="form-control">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">Apellido Paterno *</label>
                            <input type="text" name="apellidoPaterno" id="paternoV2" class="form-control">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label">Apellido Materno</label>
                            <input type="text" name="apellidoMaterno" class="form-control">
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">Teléfono</label>
                            <input type="text" name="telefono" class="form-control">
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">Correo</label>
                            <input type="email" name="correo" class="form-control">
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">Dirección</label>
                            <input type="text" name="direccion" class="form-control">
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="card shadow-sm border-0 mb-4">
            <div class="card-header bg-white fw-semibold">2. Programa, Periodo y Pago</div>
            <div class="card-body row g-3">
                <div class="col-md-4">
                    <label class="form-label">Programa *</label>
                    <select name="idPrograma" id="idProgramaV2" class="form-select" required>
                        <option value="0">-- Seleccione programa --</option>
                        <c:forEach var="p" items="${programas}">
                            <option value="${p.idPrograma}">${p.nombre}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Periodo Académico *</label>
                    <select name="idPeriodo" id="idPeriodoV2" class="form-select" required>
                        <option value="0">-- Seleccione periodo --</option>
                        <c:forEach var="per" items="${periodos}">
                            <option value="${per.idPeriodo}">${per.nombre}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label">Turno</label>
                    <select name="turno" class="form-select">
                        <option value="Mañana">Mañana</option>
                        <option value="Tarde">Tarde</option>
                        <option value="Noche">Noche</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label">Modalidad</label>
                    <select name="modalidad" class="form-select">
                        <option value="Presencial">Presencial</option>
                        <option value="Semipresencial">Semipresencial</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Monto (S/)</label>
                    <input type="text" name="monto" class="form-control" value="150.00">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Medio de Pago</label>
                    <select name="medioPago" class="form-select">
                        <option value="Efectivo">Efectivo</option>
                        <option value="Yape">Yape</option>
                        <option value="Transferencia">Transferencia</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Estado de Pago</label>
                    <select name="estadoPago" class="form-select">
                        <option value="Pagado">Pagado</option>
                        <option value="Pendiente">Pendiente</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Estado Matrícula</label>
                    <select name="estadoMatricula" class="form-select">
                        <option value="Matriculada">Matriculada</option>
                        <option value="En revisión">En revisión</option>
                        <option value="Borrador">Borrador</option>
                    </select>
                </div>
            </div>
        </div>

        <div class="card shadow-sm border-0 mb-4">
            <div class="card-header bg-white fw-semibold">3. Documentos Adjuntos</div>
            <div class="card-body row g-3">
                <div class="col-md-6">
                    <label class="form-label">Copia de DNI / Documento (PDF o Imagen, máx. 10 MB)</label>
                    <input type="file" name="doc_dni" class="form-control" accept=".pdf,.jpg,.jpeg,.png">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Observaciones</label>
                    <input type="text" name="observaciones" class="form-control">
                </div>
            </div>
        </div>

        <div class="d-flex justify-content-end gap-2">
            <button type="submit" id="btnGuardarV2" class="btn text-white px-4" style="background:#8B1419;">
                Confirmar Matrícula
            </button>
        </div>
    </form>
</div>

<script>
document.addEventListener('DOMContentLoaded', function () {
    var tipoSel = document.getElementById('tipoMatriculaV2');
    var bloqueIngreso = document.getElementById('bloquePrimerIngresoV2');
    var bloqueRatif = document.getElementById('bloqueRatificacionV2');
    var form = document.getElementById('formMatriculaV2');

    tipoSel.addEventListener('change', function () {
        if (this.value === 'Ratificación') {
            bloqueIngreso.style.display = 'none';
            bloqueRatif.style.display = 'block';
        } else {
            bloqueIngreso.style.display = 'block';
            bloqueRatif.style.display = 'none';
        }
    });

    var enviando = false;
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        if (enviando) {
            return;
        }
        enviando = true;
        var csrfInput = form.querySelector('input[name="_csrf"]');
        var csrfToken = csrfInput ? csrfInput.value : '';
        var btn = document.getElementById('btnGuardarV2');
        btn.disabled = true;

        fetch(form.action, {
            method: 'POST',
            headers: {
                'X-CSRF-Token': csrfToken
            },
            body: new FormData(form),
            credentials: 'same-origin'
        }).then(function (response) {
            if (!response.ok) {
                throw new Error('HTTP ' + response.status);
            }
            if (response.redirected) {
                window.location.href = response.url;
                return null;
            }
            return response.text();
        }).then(function (html) {
            if (html !== null) {
                document.open();
                document.write(html);
                document.close();
            }
        }).catch(function (err) {
            enviando = false;
            btn.disabled = false;
            alert('No se pudo completar la matrícula: ' + err.message);
        });
    });
});
</script>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
