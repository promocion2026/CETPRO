<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<c:set var="activo" value="pagos" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="pagos-page-container">

    <!-- ─── ENCABEZADO INSTITUCIONAL ─── -->
    <div class="pagos-header">
        <div>
            <h1 class="pagos-title">Control de Pagos</h1>
            <p class="pagos-subtitle">Seguimiento Financiero de Colegiaturas y Matrículas</p>
        </div>
        <div class="d-flex align-items-center gap-2">
            <button type="button" class="btn btn-danger" style="background:#C0141B;border-color:#C0141B;border-radius:10px;font-weight:600;"
                    data-bs-toggle="modal" data-bs-target="#modalRegistrarPago">
                <i class="fa-solid fa-plus me-1"></i> Registrar Pago
            </button>
        </div>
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

    <!-- ─── 4 TARJETAS KPI FINANCIERAS ─── -->
    <div class="row g-3 mb-4">
        
        <!-- Total Recaudado -->
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="pago-stat-card">
                <div>
                    <div class="pago-card-top">
                        <span class="pago-label-text">TOTAL RECAUDADO</span>
                        <span class="pago-indicator-dot dot-pago-green"></span>
                    </div>
                    <div class="pago-main-number"><c:out value="${totalRecaudado != null ? totalRecaudado : 'S/ 0.00'}" /></div>
                </div>
                <div class="pago-subtext"><c:out value="${subTotalRecaudado != null ? subTotalRecaudado : '0 pagos confirmados'}" /></div>
            </div>
        </div>

        <!-- Pagos Pendientes -->
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="pago-stat-card">
                <div>
                    <div class="pago-card-top">
                        <span class="pago-label-text">PAGOS PENDIENTES</span>
                        <span class="pago-indicator-dot dot-pago-red"></span>
                    </div>
                    <div class="pago-main-number"><c:out value="${pagosPendientes != null ? pagosPendientes : 'S/ 0.00'}" /></div>
                </div>
                <div class="pago-subtext"><c:out value="${subPagosPendientes != null ? subPagosPendientes : '0 pagos pendientes'}" /></div>
            </div>
        </div>

        <!-- Transacciones Registradas -->
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="pago-stat-card">
                <div>
                    <div class="pago-card-top">
                        <span class="pago-label-text">TRANSACCIONES</span>
                        <span class="pago-indicator-dot dot-pago-blue"></span>
                    </div>
                    <div class="pago-main-number wrap-number"><c:out value="${pagosDelMes != null ? pagosDelMes : '0 Transacciones'}" /></div>
                </div>
                <div class="pago-subtext"><c:out value="${subPagosDelMes != null ? subPagosDelMes : 'Promedio S/ 0.00 c/u'}" /></div>
            </div>
        </div>

        <!-- Tasa de Morosidad -->
        <div class="col-12 col-sm-6 col-xl-3">
            <div class="pago-stat-card">
                <div>
                    <div class="pago-card-top">
                        <span class="pago-label-text">PENDIENTE / TOTAL</span>
                        <span class="pago-indicator-dot dot-pago-orange"></span>
                    </div>
                    <div class="pago-main-number"><c:out value="${tasaMorosidad != null ? tasaMorosidad : '0%'}" /></div>
                </div>
                <div class="pago-subtext">
                    <span class="pago-subtext-trend">
                        Proporción de pagos pendientes
                    </span>
                </div>
            </div>
        </div>

    </div>

    <!-- ─── BARRA DE HERRAMIENTAS Y BÚSQUEDA ─── -->
    <div class="pagos-toolbar">
        <!-- Buscador -->
        <div class="pagos-search-container">
            <i class="fa-solid fa-magnifying-glass pagos-search-icon"></i>
            <input type="text" id="filtroBuscarPago" class="pagos-search-input" placeholder="Buscar por código, estudiante, concepto o método..." value="${q}">
        </div>

        <!-- Selector Rango de Fechas -->
        <div class="dropdown">
            <button class="btn-rango-fechas dropdown-toggle" type="button" data-bs-toggle="dropdown" aria-expanded="false" id="btnRangoLabel">
                <i class="fa-regular fa-calendar-days text-secondary"></i> Rango de Fechas
            </button>
            <ul class="dropdown-menu shadow-sm border-0 rounded-3">
                <li><a class="dropdown-item py-2" href="javascript:void(0)" onclick="seleccionarRango('Todos')">Todas las fechas</a></li>
                <li><a class="dropdown-item py-2" href="javascript:void(0)" onclick="seleccionarRango('Hoy')">Hoy</a></li>
                <li><a class="dropdown-item py-2" href="javascript:void(0)" onclick="seleccionarRango('Este Mes')">Este Mes</a></li>
            </ul>
        </div>

        <!-- Botón Exportar Reporte -->
        <a href="${ctx}/pagos?accion=exportar" class="btn-exportar-reporte" title="Descargar reporte en formato CSV">
            <i class="fa-solid fa-file-export"></i> Exportar Reporte
        </a>
    </div>

    <!-- ─── TABLA DE HISTORIAL DE TRANSACCIONES ─── -->
    <div class="transacciones-card">
        <div class="transacciones-header">
            <h2 class="transacciones-title">Historial de Transacciones</h2>
            <span class="transacciones-counter" id="contadorTransacciones">
                ${totalTransacciones != null ? totalTransacciones : fn:length(transacciones)} movimientos
            </span>
        </div>

        <div class="table-responsive">
            <table class="table-pagos-custom" id="tablaPagos">
                <thead>
                    <tr>
                        <th>CÓDIGO</th>
                        <th>ESTUDIANTE</th>
                        <th>CONCEPTO DE PAGO</th>
                        <th>MONTO</th>
                        <th>FECHA</th>
                        <th>MÉTODO</th>
                        <th style="text-align: center;">ESTADO</th>
                        <th style="text-align: right;">ACCIÓN</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="item" items="${transacciones}">
                        <tr class="fila-pago"
                            data-codigo="${fn:toLowerCase(item.codigoPago)}"
                            data-estudiante="${fn:toLowerCase(item.estudiante)}"
                            data-concepto="${fn:toLowerCase(item.concepto)}"
                            data-metodo="${fn:toLowerCase(item.metodo)}"
                            data-estado="${item.estado}"
                            data-fecha="${item.fecha}">
                            <td class="fw-semibold text-muted small"><c:out value="${item.codigoPago}" /></td>
                            <td>
                                <div class="d-flex align-items-center gap-2">
                                    <img src="${ctx}/assets/images/users/${item.avatar}" alt="${item.estudiante}" class="pago-estudiante-avatar" onerror="this.src='${ctx}/assets/images/users/admin_avatar.svg';">
                                    <span class="pago-estudiante-nombre"><c:out value="${item.estudiante}" /></span>
                                </div>
                            </td>
                            <td>
                                <span class="pago-concepto-texto"><c:out value="${item.concepto}" /></span>
                            </td>
                            <td>
                                <span class="pago-monto-texto"><c:out value="${item.monto}" /></span>
                            </td>
                            <td>
                                <span class="pago-fecha-texto"><c:out value="${item.fecha}" /></span>
                            </td>
                            <td>
                                <span class="pago-metodo-texto"><c:out value="${item.metodo}" /></span>
                            </td>
                            <td style="text-align: center;">
                                <span class="badge-pago-pill ${item.claseBadge}">
                                    <c:out value="${item.estado}" />
                                </span>
                            </td>
                            <td style="text-align: right; white-space: nowrap;">
                                <button type="button" class="btn btn-sm btn-outline-secondary"
                                        data-id="${item.id}"
                                        data-codigo="${fn:escapeXml(item.codigoPago)}"
                                        data-estado="${fn:escapeXml(item.estado)}"
                                        onclick="abrirModalEstadoPago(this)">
                                    <i class="fa-solid fa-sliders"></i> Gestionar
                                </button>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty transacciones}">
                        <tr>
                            <td colspan="8" class="text-center py-4 text-muted">
                                <i class="fa-solid fa-receipt mb-2 fs-3 text-secondary d-block"></i>
                                No se encontraron transacciones registradas.
                            </td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

</div>

<!-- Modal Registrar Pago Real -->
<div class="modal fade" id="modalRegistrarPago" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow" style="border-radius:16px;">
            <form method="post" action="${ctx}/pagos" autocomplete="off">
                <input type="hidden" name="_csrf" value="${sessionScope.csrf}" />
                <input type="hidden" name="accion" value="registrar" />
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">Registrar Pago Institucional</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body row g-3">
                    <div class="col-12">
                        <label class="form-label fw-semibold small" for="pagoMatricula">Matrícula / Estudiante *</label>
                        <select class="form-select" id="pagoMatricula" name="idMatricula" required>
                            <option value="">Seleccione una matrícula...</option>
                            <c:forEach var="m" items="${matriculasDisponibles}">
                                <option value="${m.idMatricula}">
                                    <c:out value="${m.codigoSolicitud}" /> — <c:out value="${m.nombreEstudiante}" /> (<c:out value="${m.nombrePrograma}" />)
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-semibold small" for="pagoConcepto">Concepto de Pago *</label>
                        <input type="text" class="form-control" id="pagoConcepto" name="concepto" required placeholder="Ej: Matrícula 2026-I, Derecho de certificado...">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-semibold small" for="pagoMonto">Monto (S/) *</label>
                        <input type="number" step="0.01" min="0.01" class="form-control" id="pagoMonto" name="monto" required placeholder="0.00">
                    </div>
                    <div class="col-md-6">
                        <label class="form-label fw-semibold small" for="pagoMetodo">Medio de Pago *</label>
                        <select class="form-select" id="pagoMetodo" name="metodo" required>
                            <option value="Efectivo en Caja">Efectivo en Caja</option>
                            <option value="Transferencia">Transferencia</option>
                            <option value="Depósito Bancario">Depósito Bancario</option>
                            <option value="Yape / Plin">Yape / Plin</option>
                        </select>
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-semibold small" for="pagoOperacion">Código de Operación / Recibo (opcional)</label>
                        <input type="text" class="form-control" id="pagoOperacion" name="codigoOperacion" placeholder="Ej: OP-001245">
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-semibold small" for="pagoObs">Observación (opcional)</label>
                        <input type="text" class="form-control" id="pagoObs" name="observacion" placeholder="Detalle adicional">
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" class="btn btn-danger" style="background:#C0141B;border-color:#C0141B;">Registrar Pago</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Modal Cambiar Estado / Anular Pago -->
<div class="modal fade" id="modalEstadoPago" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow" style="border-radius:16px;">
            <form method="post" action="${ctx}/pagos" autocomplete="off">
                <input type="hidden" name="_csrf" value="${sessionScope.csrf}" />
                <input type="hidden" name="accion" value="cambiar_estado" />
                <input type="hidden" name="idPago" id="estIdPago" value="" />
                <div class="modal-header">
                    <h5 class="modal-title fw-bold">Gestionar Estado de Pago (<span id="estCodigoPago"></span>)</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body row g-3">
                    <div class="col-12">
                        <label class="form-label fw-semibold small" for="estNuevoEstado">Nuevo Estado *</label>
                        <select class="form-select" id="estNuevoEstado" name="nuevoEstado" required>
                            <option value="Pagado">Pagado</option>
                            <option value="Confirmado">Confirmado</option>
                            <option value="Pendiente">Pendiente</option>
                            <option value="En revisión">En revisión</option>
                            <option value="Anulado">Anulado</option>
                            <option value="Rechazado">Rechazado</option>
                        </select>
                    </div>
                    <div class="col-12">
                        <label class="form-label fw-semibold small" for="estObservacion">Motivo / Observación (obligatorio al anular o rechazar)</label>
                        <textarea class="form-control" id="estObservacion" name="observacion" rows="2" placeholder="Indique el motivo..."></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cerrar</button>
                    <button type="submit" class="btn btn-primary">Guardar Cambio</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
    function abrirModalEstadoPago(btn) {
        document.getElementById("estIdPago").value = btn.dataset.id;
        document.getElementById("estCodigoPago").textContent = btn.dataset.codigo;
        document.getElementById("estNuevoEstado").value = btn.dataset.estado;
        document.getElementById("estObservacion").value = "";
        bootstrap.Modal.getOrCreateInstance(document.getElementById("modalEstadoPago")).show();
    }

    // ─── FILTRADO EN TIEMPO REAL PARA PAGOS ───
    document.addEventListener("DOMContentLoaded", function () {
        const inputBuscar = document.getElementById("filtroBuscarPago");
        const contador = document.getElementById("contadorTransacciones");
        const filas = document.querySelectorAll(".fila-pago");

        window.filtroRangoActual = "";

        const hoy = new Date();
        const dd = String(hoy.getDate()).padStart(2, "0");
        const mm = String(hoy.getMonth() + 1).padStart(2, "0");
        const yyyy = String(hoy.getFullYear());
        const hoyStr = dd + "/" + mm + "/" + yyyy;
        const mesStr = "/" + mm + "/" + yyyy;

        function filtrarPagos() {
            const query = (inputBuscar ? inputBuscar.value : "").toLowerCase().trim();
            const rango = window.filtroRangoActual.toLowerCase().trim();
            let visibles = 0;

            filas.forEach(function (fila) {
                const codigo = fila.getAttribute("data-codigo") || "";
                const estudiante = fila.getAttribute("data-estudiante") || "";
                const concepto = fila.getAttribute("data-concepto") || "";
                const metodo = fila.getAttribute("data-metodo") || "";
                const fecha = fila.getAttribute("data-fecha") || "";

                const coincideTexto = !query || codigo.includes(query) || estudiante.includes(query)
                    || concepto.includes(query) || metodo.includes(query);

                let coincideFecha = true;
                if (rango === "hoy") {
                    coincideFecha = fecha === hoyStr;
                } else if (rango === "este mes") {
                    coincideFecha = fecha.endsWith(mesStr);
                }

                if (coincideTexto && coincideFecha) {
                    fila.style.display = "";
                    visibles++;
                } else {
                    fila.style.display = "none";
                }
            });

            if (contador) {
                contador.textContent = visibles + " movimientos";
            }
        }

        if (inputBuscar) {
            inputBuscar.addEventListener("input", filtrarPagos);
        }

        window.seleccionarRango = function (rango) {
            const btnLabel = document.getElementById("btnRangoLabel");
            if (btnLabel) {
                btnLabel.innerHTML = '<i class="fa-regular fa-calendar-days text-secondary"></i> ' + (rango === "Todos" ? "Rango de Fechas" : rango);
            }
            window.filtroRangoActual = (rango === "Todos") ? "" : rango;
            filtrarPagos();
        };
    });
</script>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>
