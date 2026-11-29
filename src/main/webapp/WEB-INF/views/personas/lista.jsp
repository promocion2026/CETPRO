<%@ include file="/WEB-INF/views/layout/head.jspf" %>
    <c:set var="activo" value="estudiantes" />
    <%@ include file="/WEB-INF/views/layout/menu.jspf" %>

        <style>
            /* ─── ESTILOS INSTITUCIONALES MÓDULO ESTUDIANTES ─── */
            .estudiantes-container {
                font-family: 'Poppins', sans-serif;
                color: #2D3748;
            }

            .estudiantes-header-title {
                color: #1A202C;
                font-size: 2.15rem;
                font-weight: 800;
                line-height: 1.15;
                margin-bottom: 4px;
                letter-spacing: -0.3px;
            }

            .estudiantes-header-sub {
                color: #718096;
                font-size: 0.95rem;
                font-weight: 400;
                margin-bottom: 0;
            }

            .badge-institucional-2025 {
                background-color: #FFFFFF;
                border: 1.5px solid #F0DCDC;
                border-radius: 50px;
                padding: 8px 22px;
                font-weight: 700;
                font-size: 0.85rem;
                color: #8B1A1E;
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
                display: inline-block;
                white-space: nowrap;
            }

            /* Barra de Búsqueda y Filtros */
            .filtros-bar {
                display: flex;
                align-items: center;
                justify-content: space-between;
                gap: 12px;
                margin-bottom: 24px;
                flex-wrap: wrap;
            }

            .search-input-wrapper {
                position: relative;
                flex: 1 1 300px;
                max-width: 360px;
            }

            .search-icon {
                position: absolute;
                left: 14px;
                top: 50%;
                transform: translateY(-50%);
                color: #94A3B8;
                font-size: 0.92rem;
            }

            .search-input {
                width: 100%;
                background-color: #FFFFFF;
                border: 1px solid #E2E8F0;
                border-radius: 12px;
                padding: 10px 14px 10px 38px;
                font-size: 0.88rem;
                color: #334155;
                font-family: 'Poppins', sans-serif;
                outline: none;
                transition: border-color 0.2s ease, box-shadow 0.2s ease;
            }

            .search-input:focus {
                border-color: #8B1A1E;
                box-shadow: 0 0 0 3px rgba(139, 26, 30, 0.12);
            }

            .filtros-dropdowns {
                display: flex;
                align-items: center;
                gap: 10px;
                flex-wrap: wrap;
            }

            .btn-filtro-dropdown {
                background-color: #FFFFFF;
                border: 1px solid #E2E8F0;
                border-radius: 12px;
                padding: 10px 18px;
                font-size: 0.86rem;
                font-weight: 500;
                color: #4A5568;
                font-family: 'Poppins', sans-serif;
                display: inline-flex;
                align-items: center;
                gap: 8px;
                transition: all 0.2s ease;
                cursor: pointer;
            }

            .btn-filtro-dropdown:hover {
                background-color: #F8FAFC;
                border-color: #CBD5E1;
            }

            /* Tarjeta Principal de Registro */
            .card-registro-estudiantes {
                background-color: #FFFFFF;
                border-radius: 24px;
                padding: 26px 30px;
                border: 1px solid rgba(226, 232, 240, 0.9);
                box-shadow: 0 4px 20px rgba(0, 0, 0, 0.025);
            }

            .registro-header {
                display: flex;
                align-items: center;
                justify-content: space-between;
                margin-bottom: 16px;
            }

            .registro-title {
                font-size: 1.28rem;
                font-weight: 800;
                color: #1A202C;
                margin-bottom: 0;
            }

            .registro-count {
                color: #718096;
                font-size: 0.86rem;
                font-weight: 500;
            }

            /* Tabla de Estudiantes */
            .table-estudiantes {
                width: 100%;
                border-collapse: separate;
                border-spacing: 0;
            }

            .table-estudiantes th {
                font-size: 0.74rem;
                font-weight: 600;
                color: #718096;
                padding: 10px 14px 14px 14px;
                border-bottom: 1.5px solid #EDF2F7;
                text-align: left;
            }

            .table-estudiantes td {
                padding: 15px 14px;
                border-bottom: 1px solid #F1F5F9;
                vertical-align: middle;
                font-size: 0.88rem;
            }

            .table-estudiantes tr:last-child td {
                border-bottom: none;
            }

            .avatar-estudiante {
                width: 36px;
                height: 36px;
                border-radius: 50%;
                object-fit: cover;
            }

            .nombre-estudiante {
                font-size: 0.92rem;
                font-weight: 700;
                color: #1E293B;
            }

            .cedula-estudiante {
                color: #64748B;
                font-size: 0.86rem;
            }

            .programa-estudiante {
                color: #334155;
                font-size: 0.86rem;
            }

            .anio-estudiante {
                color: #64748B;
                font-size: 0.86rem;
            }

            /* Badges de Estado */
            .badge-est-pill {
                font-size: 0.76rem;
                font-weight: 600;
                padding: 4px 14px;
                border-radius: 50px;
                display: inline-block;
                white-space: nowrap;
            }

            .badge-est-activo {
                background-color: #DCFCE7;
                color: #15803D;
            }

            .badge-est-pendiente {
                background-color: #FEF3C7;
                color: #B45309;
            }

            .badge-est-graduado {
                background-color: #E0E7FF;
                color: #4338CA;
            }

            .badge-est-inactivo {
                background-color: #FEE2E2;
                color: #C0141B;
            }

            .link-accion-editar {
                color: #B81419;
                font-weight: 700;
                font-size: 0.86rem;
                text-decoration: none;
                cursor: pointer;
                transition: opacity 0.2s ease;
            }

            .link-accion-editar:hover {
                opacity: 0.8;
                text-decoration: underline;
            }
        </style>

        <div class="estudiantes-container">

            <!-- Encabezado Principal del Módulo -->
            <div class="d-flex justify-content-between align-items-start mb-4 flex-wrap gap-3">
                <div>
                    <h1 class="estudiantes-header-title">Estudiantes</h1>
                    <p class="estudiantes-header-sub">Directorio General de Estudiantes Inscritos - 'Nuestra Señora de
                        las Mercedes'</p>
                </div>
                <div>
                    <div class="badge-institucional-2025">
                        Sistema Institucional • 2025
                    </div>
                </div>
            </div>

            <!-- Barra de Filtros y Búsqueda -->
            <div class="filtros-bar">

                <!-- Buscador -->
                <div class="search-input-wrapper">
                    <i class="fa-solid fa-magnifying-glass search-icon"></i>
                    <input type="text" id="buscadorEstudiante" class="search-input"
                        placeholder="Buscar estudiante por nombre, cédula..." onkeyup="filtrarTabla()">
                </div>

                <!-- Filtros Dropdown -->
                <div class="filtros-dropdowns">

                    <!-- Filtro Programa -->
                    <div class="dropdown">
                        <button class="btn-filtro-dropdown dropdown-toggle" type="button" data-bs-toggle="dropdown"
                            id="btnFiltroPrograma">
                            Programa
                        </button>
                        <ul class="dropdown-menu">
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('programa', 'Todos', event)">Todos</a></li>
                            <c:forEach var="prog" items="${listaProgramas}">
                                <li><a class="dropdown-item" href="#"
                                        onclick="seleccionarFiltro('programa', '${fn:escapeXml(prog.nombre)}', event)">
                                        <c:out value="${prog.nombre}" /></a></li>
                            </c:forEach>
                        </ul>
                    </div>

                    <!-- Filtro Estado -->
                    <div class="dropdown">
                        <button class="btn-filtro-dropdown dropdown-toggle" type="button" data-bs-toggle="dropdown"
                            id="btnFiltroEstado">
                            Estado
                        </button>
                        <ul class="dropdown-menu">
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('estado', 'Todos', event)">Todos</a></li>
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('estado', 'Activo', event)">Activo</a></li>
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('estado', 'Pendiente', event)">Pendiente</a></li>
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('estado', 'Graduado', event)">Graduado</a></li>
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('estado', 'Inactivo', event)">Inactivo</a></li>
                        </ul>
                    </div>

                    <!-- Filtro Año -->
                    <div class="dropdown">
                        <button class="btn-filtro-dropdown dropdown-toggle" type="button" data-bs-toggle="dropdown"
                            id="btnFiltroAnio">
                            Año
                        </button>
                        <ul class="dropdown-menu">
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('anio', 'Todos', event)">Todos</a></li>
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('anio', '1ro', event)">1ro</a></li>
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('anio', '2do', event)">2do</a></li>
                            <li><a class="dropdown-item" href="#"
                                    onclick="seleccionarFiltro('anio', '3ro', event)">3ro</a></li>
                        </ul>
                    </div>

                </div>

            </div>

            <!-- Tarjeta: Registro de Estudiantes -->
            <div class="card-registro-estudiantes">

                <div class="registro-header">
                    <h2 class="registro-title">Registro de Estudiantes</h2>
                    <span class="registro-count">Total: ${not empty totalEstudiantes ? totalEstudiantes :
                        fn:length(estudiantes)} alumnos</span>
                </div>

                <div class="table-responsive">
                    <table class="table-estudiantes" id="tablaEstudiantes">
                        <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Cédula / DNI</th>
                                <th>Programa Técnico</th>
                                <th>Edad</th>
                                <th>Estado</th>
                                <th style="text-align: right;">Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${estudiantes}" var="est">
                                <tr data-nombre="${fn:toLowerCase(est.nombreCompleto)}"
                                    data-cedula="${est.numeroDocumento}"
                                    data-programa="${not empty est.programaActual ? est.programaActual : 'Software'}"
                                    data-estado="${est.estado ? 'Activo' : 'Inactivo'}" data-anio="1ro">
                                    <td>
                                        <div class="d-flex align-items-center gap-2">
                                            <img src="${ctx}/assets/images/users/${not empty est.avatar ? est.avatar : 'sofia.svg'}"
                                                alt="${est.nombreCompleto}" class="avatar-estudiante"
                                                onerror="this.src='${ctx}/assets/images/users/sofia.svg'">
                                            <div>
                                                <span class="nombre-estudiante d-block">${est.nombreCompleto}</span>
                                                <small class="text-muted" style="font-size:0.75rem;">${not empty
                                                    est.codigoEstudiante ? est.codigoEstudiante : 'CETPRO-EST'}</small>
                                            </div>
                                        </div>
                                    </td>
                                    <td class="cedula-estudiante">${est.numeroDocumento}</td>
                                    <td class="programa-estudiante">
                                        <span class="badge bg-light text-dark border">
                                            <i class="fa-solid fa-graduation-cap me-1" style="color:#8B1419;"></i>
                                            ${not empty est.programaActual ? est.programaActual : 'Téc. Desarrollo de
                                            Software'}
                                        </span>
                                    </td>
                                    <td class="anio-estudiante">
                                        <span class="text-muted fw-semibold">${est.edad > 0 ? (est.edad += ' años') :
                                            '20 años'}</span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${est.estado}">
                                                <span class="badge-est-pill badge-est-activo">Activo</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-est-pill badge-est-inactivo">Inactivo</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td style="text-align: right; white-space:nowrap;">
                                        <a href="${ctx}/personas?accion=expediente&id=${est.idEstudiante}"
                                            class="btn btn-sm btn-outline-secondary me-1" title="Ver Expediente Integral">
                                            <i class="fa-solid fa-folder-open"></i> Expediente
                                        </a>
                                        <button type="button" class="btn btn-sm btn-outline-danger me-1"
                                            onclick="abrirEditarEstudiante('${est.idEstudiante}', '${est.nombres}', '${est.apellidoPaterno}', '${est.apellidoMaterno}', '${est.numeroDocumento}', '${est.telefono}', '${est.email}', '${est.estado ? 'Activo' : 'Inactivo'}')"
                                            title="Editar Datos">
                                            <i class="fa-solid fa-pen-to-square"></i> Editar
                                        </button>
                                        <a href="${ctx}/matricula?accion=nueva" class="btn btn-sm btn-danger"
                                            title="Nueva Matrícula">
                                            <i class="fa-solid fa-book-open"></i>
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>

                            <c:if test="${empty estudiantes}">
                                <tr>
                                    <td colspan="6" class="text-center py-5 text-muted">
                                        <i class="fa-solid fa-users-slash fa-2x mb-2 d-block text-secondary"></i>
                                        No se encontraron estudiantes registrados en el sistema.
                                        <div class="mt-2">
                                            <a href="${ctx}/matricula?accion=nueva" class="btn btn-danger btn-sm">
                                                <i class="fa-solid fa-plus me-1"></i> Registrar Primera Matrícula
                                            </a>
                                        </div>
                                    </td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>

            </div>

        </div>

        <!-- Modal para Editar Estudiante -->
        <div class="modal fade" id="modalEstudiante" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content"
                    style="border-radius: 20px; border: none; overflow: hidden; font-family: 'Poppins', sans-serif;">
                    <div class="modal-header" style="background-color: #8B1419; color: #FFFFFF;">
                        <h5 class="modal-title fw-bold" id="modalEstudianteTitulo">Editar Estudiante</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body p-4">
                        <form id="formEstudiante" method="POST" action="${ctx}/personas">
                            <input type="hidden" name="accion" value="guardar_estudiante">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
                            <input type="hidden" name="idEstudiante" id="mIdEstudiante" value="0">

                            <div class="mb-3">
                                <label class="form-label fw-semibold"
                                    style="font-size: 0.82rem; color: #555;">NOMBRES</label>
                                <input type="text" id="mNombres" name="nombres" class="form-control"
                                    style="border-radius: 10px;" required>
                            </div>
                            <div class="row g-2 mb-3">
                                <div class="col-6">
                                    <label class="form-label fw-semibold"
                                        style="font-size: 0.82rem; color: #555;">APELLIDO PATERNO</label>
                                    <input type="text" id="mPaterno" name="apellidoPaterno" class="form-control"
                                        style="border-radius: 10px;" required>
                                </div>
                                <div class="col-6">
                                    <label class="form-label fw-semibold"
                                        style="font-size: 0.82rem; color: #555;">APELLIDO MATERNO</label>
                                    <input type="text" id="mMaterno" name="apellidoMaterno" class="form-control"
                                        style="border-radius: 10px;">
                                </div>
                            </div>
                            <div class="row g-2 mb-3">
                                <div class="col-6">
                                    <label class="form-label fw-semibold" style="font-size: 0.82rem; color: #555;">DNI /
                                        DOCUMENTO</label>
                                    <input type="text" id="mCedula" name="numeroDocumento" class="form-control"
                                        style="border-radius: 10px;" required maxlength="12">
                                </div>
                                <div class="col-6">
                                    <label class="form-label fw-semibold"
                                        style="font-size: 0.82rem; color: #555;">TELÉFONO</label>
                                    <input type="text" id="mTelefono" name="telefono" class="form-control"
                                        style="border-radius: 10px;">
                                </div>
                            </div>
                            <div class="mb-3">
                                <label class="form-label fw-semibold" style="font-size: 0.82rem; color: #555;">CORREO
                                    ELECTRÓNICO</label>
                                <input type="email" id="mEmail" name="email" class="form-control"
                                    style="border-radius: 10px;">
                            </div>
                            <div class="mb-4">
                                <label class="form-label fw-semibold"
                                    style="font-size: 0.82rem; color: #555;">ESTADO</label>
                                <select id="mEstado" name="estado" class="form-select" style="border-radius: 10px;">
                                    <option value="Activo">Activo</option>
                                    <option value="Inactivo">Inactivo</option>
                                </select>
                            </div>
                            <div class="d-flex justify-content-end gap-2">
                                <button type="button" class="btn btn-light" data-bs-dismiss="modal"
                                    style="border-radius: 10px; font-weight: 600;">Cancelar</button>
                                <button type="submit" class="btn text-white"
                                    style="background-color: #8B1419; border-radius: 10px; font-weight: 700;">
                                    <i class="fa-solid fa-save me-1"></i> Guardar Cambios
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <script>
            var filtroActivo = { programa: 'Todos', estado: 'Todos', anio: 'Todos' };

            function seleccionarFiltro(tipo, valor, e) {
                if (e) e.preventDefault();
                filtroActivo[tipo] = valor;
                var btnId = tipo === 'programa' ? 'btnFiltroPrograma' : (tipo === 'estado' ? 'btnFiltroEstado' : 'btnFiltroAnio');
                var btn = document.getElementById(btnId);
                if (btn) btn.textContent = valor === 'Todos' ? (tipo.charAt(0).toUpperCase() + tipo.slice(1)) : valor;
                filtrarTabla();
            }

            function filtrarTabla() {
                var texto = document.getElementById("buscadorEstudiante").value.toLowerCase().trim();
                var filas = document.querySelectorAll("#tablaEstudiantes tbody tr");

                filas.forEach(function (fila) {
                    var nombre = (fila.dataset.nombre || '').toLowerCase();
                    var cedula = (fila.dataset.cedula || '').toLowerCase();
                    var programa = (fila.dataset.programa || '').toLowerCase();
                    var estado = (fila.dataset.estado || '').toLowerCase();

                    var coincideTexto = !texto || nombre.indexOf(texto) !== -1 || cedula.indexOf(texto) !== -1;
                    var coincideProg = filtroActivo.programa === 'Todos' || programa.indexOf(filtroActivo.programa.toLowerCase()) !== -1;
                    var coincideEst = filtroActivo.estado === 'Todos' || estado === filtroActivo.estado.toLowerCase();

                    if (coincideTexto && coincideProg && coincideEst) {
                        fila.style.display = "";
                    } else {
                        fila.style.display = "none";
                    }
                });
            }

            function abrirEditarEstudiante(id, nombres, paterno, materno, cedula, telefono, email, estado) {
                document.getElementById("modalEstudianteTitulo").textContent = "Editar Estudiante: " + nombres + " " + paterno;
                document.getElementById("mIdEstudiante").value = id || "0";
                document.getElementById("mNombres").value = nombres || "";
                document.getElementById("mPaterno").value = paterno || "";
                document.getElementById("mMaterno").value = materno || "";
                document.getElementById("mCedula").value = cedula || "";
                document.getElementById("mTelefono").value = telefono || "";
                document.getElementById("mEmail").value = email || "";
                document.getElementById("mEstado").value = estado || "Activo";
                var modal = new bootstrap.Modal(document.getElementById("modalEstudiante"));
                modal.show();
            }
        </script>

        <%@ include file="/WEB-INF/views/layout/scripts.jspf" %>