<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="activo" value="productos" />
<c:set var="esNuevo" value="${producto.id == 0}" />
<%@ include file="/WEB-INF/views/layout/menu.jspf" %>

<div class="prod-header">
    <div>
        <span class="prod-overline">Inventario</span>
        <h1 class="page-title prod-titulo">Productos</h1>
        <nav aria-label="breadcrumb">
            <ol class="breadcrumb">
                <li class="breadcrumb-item"><a href="${ctx}/dashboard">Inicio</a></li>
                <li class="breadcrumb-item active" aria-current="page">Productos</li>
            </ol>
        </nav>
    </div>
    <button type="button" class="btn prod-btn-nuevo" data-bs-toggle="modal" data-bs-target="#modalProducto" data-id="0">
        <i class="fa-solid fa-plus"></i>Nuevo producto
    </button>
</div>

<div class="row g-3 mb-3">
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="prod-stat prod-stat--azul">
            <span class="prod-stat-icono"><i class="fa-solid fa-boxes-stacked"></i></span>
            <div class="prod-stat-cuerpo">
                <div class="prod-stat-valor"><c:out value="${resumen.totalProductos}" /></div>
                <div class="prod-stat-etiqueta">Productos registrados</div>
            </div>
        </div>
    </div>
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="prod-stat prod-stat--ambar">
            <span class="prod-stat-icono"><i class="fa-solid fa-triangle-exclamation"></i></span>
            <div class="prod-stat-cuerpo">
                <div class="prod-stat-valor"><c:out value="${resumen.stockBajo}" /></div>
                <div class="prod-stat-etiqueta">Con stock bajo</div>
            </div>
        </div>
    </div>
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="prod-stat prod-stat--rojo">
            <span class="prod-stat-icono"><i class="fa-solid fa-ban"></i></span>
            <div class="prod-stat-cuerpo">
                <div class="prod-stat-valor"><c:out value="${resumen.agotados}" /></div>
                <div class="prod-stat-etiqueta">Agotados</div>
            </div>
        </div>
    </div>
    <div class="col-12 col-sm-6 col-xl-3">
        <div class="prod-stat prod-stat--verde">
            <span class="prod-stat-icono"><i class="fa-solid fa-sack-dollar"></i></span>
            <div class="prod-stat-cuerpo">
                <div class="prod-stat-valor">S/ <fmt:formatNumber value="${resumen.valorInventario}" minFractionDigits="2" maxFractionDigits="2" /></div>
                <div class="prod-stat-etiqueta">Valor del inventario (costo)</div>
            </div>
        </div>
    </div>
</div>

<div class="prod-panel">
    <div class="prod-panel-header">
        <span class="prod-panel-icono prod-panel-icono--azul"><i class="fa-solid fa-box"></i></span>
        <div>
            <h2 class="prod-panel-titulo">Lista de productos</h2>
            <span class="prod-panel-subtitulo">Productos activos del inventario</span>
        </div>
    </div>

    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0 tabla-plantilla" id="tablaProductos">
            <thead>
            <tr>
                <th>N°</th>
                <th>Código</th>
                <th>Producto</th>
                <th>Unidad</th>
                <th class="text-end">P. compra</th>
                <th class="text-end">P. venta</th>
                <th class="text-end">Stock</th>
                <th>Estado</th>
                <th class="text-end">Acción</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="p" items="${productos}" varStatus="fila">
                <tr>
                    <td><c:out value="${fila.index + 1}" /></td>
                    <td><span class="prod-codigo"><c:out value="${p.codigo}" /></span></td>
                    <td>
                        <span class="prod-nombre"><c:out value="${p.nombre}" /></span>
                        <c:if test="${not empty p.descripcion}">
                            <span class="prod-descripcion"><c:out value="${p.descripcion}" /></span>
                        </c:if>
                    </td>
                    <td><c:out value="${p.unidadMedida}" /></td>
                    <td class="text-end" data-order="${p.precioCompra}">S/ <fmt:formatNumber value="${p.precioCompra}" minFractionDigits="2" maxFractionDigits="2" /></td>
                    <td class="text-end" data-order="${p.precioVenta}">S/ <fmt:formatNumber value="${p.precioVenta}" minFractionDigits="2" maxFractionDigits="2" /></td>
                    <td class="text-end" data-order="${p.stock}">
                        <strong class="prod-stock"><c:out value="${p.stock}" /></strong>
                        <span class="prod-stock-min">mín. <c:out value="${p.stockMinimo}" /></span>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${p.estadoStock == 'agotado'}"><span class="badge badge-danger">Agotado</span></c:when>
                            <c:when test="${p.estadoStock == 'bajo'}"><span class="badge badge-warning">Stock bajo</span></c:when>
                            <c:otherwise><span class="badge badge-success">Disponible</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="text-end text-nowrap">
                        <button type="button" class="btn btn-accion btn-accion-primary" title="Editar"
                                data-bs-toggle="modal" data-bs-target="#modalProducto"
                                data-id="${p.id}"
                                data-codigo="${fn:escapeXml(p.codigo)}"
                                data-nombre="${fn:escapeXml(p.nombre)}"
                                data-descripcion="${fn:escapeXml(p.descripcion)}"
                                data-unidad-medida="${fn:escapeXml(p.unidadMedida)}"
                                data-precio-compra="${p.precioCompra}"
                                data-precio-venta="${p.precioVenta}"
                                data-stock="${p.stock}"
                                data-stock-minimo="${p.stockMinimo}">
                            <i class="fa-solid fa-pen-to-square"></i>
                        </button>
                        <form method="post" action="${ctx}/productos" class="d-inline"
                              data-confirmar="¿Eliminar el producto ${fn:escapeXml(p.nombre)}?"
                              data-confirmar-tipo="peligro">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                            <input type="hidden" name="accion" value="eliminar">
                            <input type="hidden" name="id" value="${p.id}">
                            <button type="submit" class="btn btn-accion btn-accion-danger" title="Eliminar">
                                <i class="fa-solid fa-trash"></i>
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty productos}">
                <tr>
                    <td colspan="9">
                        <div class="empty-state">
                            <i class="fa-solid fa-box-open"></i>
                            <span class="empty-state-titulo">No hay productos</span>
                            <span class="empty-state-texto">Registra tu primer producto con el botón "Nuevo producto".</span>
                        </div>
                    </td>
                </tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<div class="modal fade" id="modalProducto" tabindex="-1" aria-labelledby="modalProductoTitulo" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-centered">
        <div class="modal-content">
            <form method="post" action="${ctx}/productos" autocomplete="off" data-cargando novalidate>
                <div class="modal-header">
                    <span class="prod-panel-icono prod-panel-icono--azul me-2"><i class="fa-solid fa-box"></i></span>
                    <h5 class="modal-title" id="modalProductoTitulo">${esNuevo ? 'Nuevo producto' : 'Editar producto'}</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="accion" value="guardar">
                    <input type="hidden" name="id" value="${producto.id}">

                    <div class="row g-3">
                        <div class="col-12 col-md-4">
                            <label class="form-label" for="codigo">Código</label>
                            <input type="text" class="form-control prod-input-codigo" id="codigo" name="codigo"
                                   value="${fn:escapeXml(producto.codigo)}" maxlength="30" placeholder="Ej. P00001"
                                   pattern="[A-Za-z0-9_\-]{1,30}" required
                                   title="El código solo puede tener letras, números y guiones.">
                        </div>
                        <div class="col-12 col-md-8">
                            <label class="form-label" for="nombre">Nombre</label>
                            <input type="text" class="form-control" id="nombre" name="nombre"
                                   value="${fn:escapeXml(producto.nombre)}" maxlength="150" required>
                        </div>
                        <div class="col-12">
                            <label class="form-label" for="descripcion">Descripción <span class="text-muted">(opcional)</span></label>
                            <textarea class="form-control" id="descripcion" name="descripcion" rows="2"
                                      maxlength="255"><c:out value="${producto.descripcion}" /></textarea>
                        </div>
                        <div class="col-12 col-md-4">
                            <label class="form-label" for="unidadMedida">Unidad de medida</label>
                            <select class="form-select" id="unidadMedida" name="unidadMedida" required>
                                <c:forEach var="u" items="${unidades}">
                                    <option value="${u}" ${u == producto.unidadMedida ? 'selected' : ''}><c:out value="${u}" /></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-6 col-md-4">
                            <label class="form-label" for="precioCompra">Precio de compra (S/)</label>
                            <input type="number" class="form-control" id="precioCompra" name="precioCompra"
                                   value="${producto.precioCompra}" min="0" max="99999999.99" step="0.01" placeholder="0.00" required>
                        </div>
                        <div class="col-6 col-md-4">
                            <label class="form-label" for="precioVenta">Precio de venta (S/)</label>
                            <input type="number" class="form-control" id="precioVenta" name="precioVenta"
                                   value="${producto.precioVenta}" min="0" max="99999999.99" step="0.01" placeholder="0.00" required>
                        </div>
                        <div class="col-6 col-md-4">
                            <label class="form-label" for="stock">Stock actual</label>
                            <input type="number" class="form-control" id="stock" name="stock"
                                   value="${producto.stock}" min="0" step="1" placeholder="0" required>
                        </div>
                        <div class="col-6 col-md-4">
                            <label class="form-label" for="stockMinimo">Stock mínimo</label>
                            <input type="number" class="form-control" id="stockMinimo" name="stockMinimo"
                                   value="${producto.stockMinimo}" min="0" step="1" placeholder="0" required>
                        </div>
                        <div class="col-12 col-md-4 d-flex align-items-end">
                            <p class="prod-ayuda mb-0">
                                <i class="fa-solid fa-circle-info"></i>
                                Si el stock llega al mínimo, el producto se marca como "Stock bajo".
                            </p>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" class="btn prod-btn-nuevo"><i class="fa-solid fa-floppy-disk"></i>Guardar</button>
                </div>
            </form>
        </div>
    </div>
</div>

<c:if test="${abrirModal}">
    <span class="d-none" data-modal-autoabrir="modalProducto"></span>
</c:if>

<script>
    document.getElementById("modalProducto").addEventListener("show.bs.modal", function (evento) {
        if (evento.relatedTarget) {
            var esNuevo = evento.relatedTarget.dataset.id === "0";
            document.getElementById("modalProductoTitulo").textContent = esNuevo ? "Nuevo producto" : "Editar producto";
            if (esNuevo) {
                document.getElementById("unidadMedida").value = "Unidad";
            }
        }
    });
</script>

<c:if test="${not empty productos}">
    <script>
        function inicializarTablaProductos() {
            $("#tablaProductos").DataTable({
                language: DATATABLES_ES,
                pageLength: 10,
                lengthMenu: [10, 25, 50, 100],
                responsive: true,
                autoWidth: false,
                order: [[2, "asc"]],
                columnDefs: [
                    { orderable: false, targets: [0, 8] },
                    { responsivePriority: 1, targets: 2 },
                    { responsivePriority: 1, targets: 8 },
                    { responsivePriority: 2, targets: 6 },
                    { responsivePriority: 3, targets: 7 },
                    { responsivePriority: 4, targets: 5 },
                    { responsivePriority: 5, targets: 1 },
                    { responsivePriority: 6, targets: 4 },
                    { responsivePriority: 7, targets: 3 },
                    { responsivePriority: 8, targets: 0 }
                ]
            });
        }

        if (document.readyState === "loading") {
            document.addEventListener("DOMContentLoaded", inicializarTablaProductos);
        } else {
            inicializarTablaProductos();
        }
    </script>
</c:if>

<%@ include file="/WEB-INF/views/layout/scripts.jspf" %>