<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib uri="jakarta.tags.core" prefix="c" %>
        <%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
            <c:set var="ctx" value="${pageContext.request.contextPath}" />
            <!DOCTYPE html>
            <html lang="es">

            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Acceso Institucional - CETPRO Nuestra Señora de las Mercedes</title>

                <!-- Google Fonts: Poppins -->
                <link rel="preconnect" href="https://fonts.googleapis.com">
                <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
                <link
                    href="https://fonts.googleapis.com/css2?family=Poppins:ital,wght@0,300;0,400;0,500;0,600;0,700;0,800;0,900;1,400&display=swap"
                    rel="stylesheet">

                <!-- Iconos y librerías base -->
                <link rel="stylesheet" href="${ctx}/assets/libs/fontawesome/css/all.min.css">
                <link rel="stylesheet" href="${ctx}/assets/css/bootstrap.min.css">

                <style>
                    :root {
                        --color-bg-page: #F8E7E7;
                        --color-vinotinto: #6E1619;
                        --color-vinotinto-osc: #540E11;
                        --color-vinotinto-btn: #7A171B;
                        --color-vinotinto-btn-hover: #5A0E12;
                        --color-circulo-decor: #F3DDDD;
                        --color-badge-bg: #FFF3F3;
                        --color-badge-borde: #F4DADA;
                        --color-input-bg: #FFF8F8;
                        --color-input-borde: #F2DCDC;
                        --font-poppins: 'Poppins', -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                    }

                    * {
                        box-sizing: border-box;
                        margin: 0;
                        padding: 0;
                    }

                    body {
                        font-family: var(--font-poppins);
                        background-color: var(--color-bg-page);
                        min-height: 100vh;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        padding: 20px;
                        color: #333333;
                    }

                    /* Contenedor principal de dos paneles */
                    .login-layout {
                        display: flex;
                        width: 100%;
                        max-width: 1320px;
                        min-height: 680px;
                        height: calc(100vh - 40px);
                        max-height: 860px;
                        gap: 22px;
                    }

                    /* ─── PANEL IZQUIERDO (Blanco con estudiante y texto) ─── */
                    .panel-izquierdo {
                        flex: 1 1 50%;
                        background-color: #FFFFFF;
                        border-radius: 36px;
                        position: relative;
                        overflow: hidden;
                        display: flex;
                        flex-direction: column;
                        justify-content: space-between;
                        padding: 44px 44px 0 44px;
                        box-shadow: 0 10px 30px rgba(110, 22, 25, 0.04);
                    }

                    /* Círculos decorativos de fondo en el panel izquierdo */
                    .decor-circle-top {
                        position: absolute;
                        width: 280px;
                        height: 280px;
                        top: -60px;
                        right: -60px;
                        background-color: var(--color-circulo-decor);
                        border-radius: 50%;
                        pointer-events: none;
                        z-index: 1;
                    }

                    .decor-circle-bottom {
                        position: absolute;
                        width: 200px;
                        height: 200px;
                        bottom: 45px;
                        right: 35px;
                        background-color: var(--color-circulo-decor);
                        border-radius: 50%;
                        pointer-events: none;
                        z-index: 1;
                    }

                    /* Textos superiores del panel izquierdo */
                    .header-izquierdo {
                        position: relative;
                        z-index: 2;
                    }

                    .titulo-institucion {
                        font-size: 1.35rem;
                        font-weight: 700;
                        color: var(--color-vinotinto);
                        line-height: 1.25;
                        margin-bottom: 0.65rem;
                    }

                    .titulo-gestion {
                        font-size: 3.1rem;
                        font-weight: 900;
                        color: var(--color-vinotinto);
                        line-height: 1.08;
                        letter-spacing: -0.5px;
                        margin-bottom: 1.1rem;
                    }

                    .badge-sistema {
                        display: inline-block;
                        background-color: var(--color-badge-bg);
                        border: 1.5px solid var(--color-badge-borde);
                        color: var(--color-vinotinto);
                        font-weight: 600;
                        font-size: 0.85rem;
                        padding: 6px 20px;
                        border-radius: 50px;
                    }

                    /* Área inferior con la foto de la estudiante y la frase */
                    .contenido-inferior {
                        position: relative;
                        z-index: 2;
                        display: flex;
                        align-items: flex-end;
                        justify-content: space-between;
                        margin-top: auto;
                        gap: 15px;
                    }

                    .estudiante-contenedor {
                        flex-shrink: 0;
                        line-height: 0;
                    }

                    .estudiante-img {
                        height: 400px;
                        max-height: 48vh;
                        width: auto;
                        object-fit: contain;
                        object-position: bottom left;
                        display: block;
                        margin-left: -20px;
                        filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.06));
                    }

                    .frase-contenedor {
                        margin-bottom: 110px;
                        margin-right: 25px;
                        max-width: 300px;
                        text-align: center;
                    }

                    .frase-texto {
                        font-size: 1.35rem;
                        font-weight: 800;
                        color: var(--color-vinotinto);
                        line-height: 1.35;
                    }

                    /* ─── PANEL DERECHO (Vinotinto con tarjeta blanca flotante) ─── */
                    .panel-derecho {
                        flex: 1 1 50%;
                        background: linear-gradient(155deg, #7A181D 0%, #681316 60%, #4F0B0E 100%);
                        border-radius: 36px;
                        position: relative;
                        overflow: hidden;
                        display: flex;
                        flex-direction: column;
                        justify-content: center;
                        align-items: center;
                        padding: 40px 24px 30px 24px;
                        box-shadow: 0 16px 40px rgba(84, 14, 17, 0.25);
                    }

                    /* Brillos orgánicos de fondo en panel derecho */
                    .panel-derecho::before {
                        content: "";
                        position: absolute;
                        top: 0;
                        left: 0;
                        right: 0;
                        bottom: 0;
                        background:
                            radial-gradient(circle at 10% 15%, rgba(255, 255, 255, 0.06) 0%, transparent 40%),
                            radial-gradient(circle at 90% 85%, rgba(0, 0, 0, 0.25) 0%, transparent 55%);
                        pointer-events: none;
                        z-index: 1;
                    }

                    /* Tarjeta flotante blanca de login */
                    .card-login {
                        position: relative;
                        z-index: 2;
                        width: 100%;
                        max-width: 410px;
                        background: #FFFFFF;
                        border-radius: 28px;
                        padding: 34px 36px 36px 36px;
                        box-shadow: 0 20px 45px rgba(28, 2, 4, 0.38);
                    }

                    .login-logo-wrap {
                        text-align: center;
                        margin-bottom: 10px;
                    }

                    .login-logo-img {
                        width: 86px;
                        height: auto;
                        display: inline-block;
                        transition: transform 0.3s ease;
                    }

                    .login-logo-img:hover {
                        transform: scale(1.05);
                    }

                    .login-subtitulo {
                        text-align: center;
                        font-size: 1.05rem;
                        font-weight: 700;
                        color: var(--color-vinotinto);
                        margin-bottom: 6px;
                    }

                    .login-linea-decor {
                        width: 48px;
                        height: 3px;
                        background-color: var(--color-vinotinto);
                        border-radius: 2px;
                        margin: 0 auto 24px auto;
                    }

                    /* Inputs estilizados */
                    .form-grupo {
                        margin-bottom: 16px;
                    }

                    .form-etiqueta {
                        display: block;
                        font-size: 0.72rem;
                        font-weight: 700;
                        color: var(--color-vinotinto);
                        letter-spacing: 0.6px;
                        margin-bottom: 6px;
                        text-transform: uppercase;
                    }

                    .form-input-login {
                        width: 100%;
                        background-color: var(--color-input-bg);
                        border: 1.5px solid var(--color-input-borde);
                        border-radius: 12px;
                        padding: 12px 16px;
                        font-size: 0.94rem;
                        color: #2b2b2b;
                        font-family: var(--font-poppins);
                        outline: none;
                        transition: all 0.22s ease;
                    }

                    .form-input-login::placeholder {
                        color: #b09999;
                        font-weight: 400;
                    }

                    .form-input-login:focus {
                        background-color: #FFFFFF;
                        border-color: var(--color-vinotinto);
                        box-shadow: 0 0 0 3px rgba(110, 22, 25, 0.12);
                    }

                    /* Fila de recordarme y olvido de contraseña */
                    .fila-utilidades {
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        margin-top: 12px;
                        margin-bottom: 22px;
                        font-size: 0.82rem;
                    }

                    .label-recordarme {
                        display: flex;
                        align-items: center;
                        gap: 7px;
                        cursor: pointer;
                        margin: 0;
                        color: #555555;
                        font-weight: 500;
                        user-select: none;
                    }

                    .label-recordarme input[type="checkbox"] {
                        accent-color: var(--color-vinotinto);
                        width: 15px;
                        height: 15px;
                        cursor: pointer;
                        border-radius: 4px;
                    }

                    .link-olvido {
                        color: var(--color-vinotinto);
                        font-weight: 600;
                        text-decoration: none;
                        transition: opacity 0.2s ease;
                    }

                    .link-olvido:hover {
                        opacity: 0.85;
                        text-decoration: underline;
                    }

                    /* Botón de Ingreso */
                    .btn-ingresar {
                        width: 100%;
                        background-color: var(--color-vinotinto-btn);
                        color: #FFFFFF;
                        font-family: var(--font-poppins);
                        font-weight: 700;
                        font-size: 0.98rem;
                        padding: 13px;
                        border-radius: 12px;
                        border: none;
                        cursor: pointer;
                        transition: all 0.22s ease;
                        box-shadow: 0 4px 14px rgba(122, 23, 27, 0.32);
                    }

                    .btn-ingresar:hover {
                        background-color: var(--color-vinotinto-btn-hover);
                        transform: translateY(-1px);
                        box-shadow: 0 6px 18px rgba(90, 14, 18, 0.42);
                    }

                    .btn-ingresar:active {
                        transform: translateY(0);
                    }

                    /* Texto de pie de página en el panel derecho */
                    .footer-derecho {
                        position: relative;
                        z-index: 2;
                        margin-top: 2rem;
                        font-size: 0.82rem;
                        color: rgba(255, 255, 255, 0.9);
                        text-align: center;
                    }

                    .footer-derecho strong {
                        font-weight: 700;
                        color: #FFFFFF;
                    }

                    /* ─── RESPONSIVE DESIGN ─── */
                    @media (max-width: 991.98px) {
                        .login-layout {
                            flex-direction: column;
                            height: auto;
                            max-height: none;
                        }

                        .panel-izquierdo {
                            padding: 32px 24px 20px 24px;
                        }

                        .titulo-gestion {
                            font-size: 2.3rem;
                        }

                        .contenido-inferior {
                            flex-direction: column;
                            align-items: center;
                            text-align: center;
                        }

                        .frase-contenedor {
                            margin: 20px 0 10px 0;
                        }

                        .estudiante-img {
                            height: 280px;
                            margin-left: 0;
                        }

                        .panel-derecho {
                            padding: 30px 16px;
                        }
                    }
                </style>
            </head>

            <body>

                <main class="login-layout">

                    <!-- PANEL IZQUIERDO: Marca, estudiante y mensaje institucional -->
                    <section class="panel-izquierdo" aria-label="Información Institucional">
                        <div class="decor-circle-top"></div>
                        <div class="decor-circle-bottom"></div>

                        <div class="header-izquierdo">
                            <h2 class="titulo-institucion">Nuestra Señora de<br>las Mercedes</h2>
                            <h1 class="titulo-gestion">Gestión<br>Institucional</h1>
                            <div class="badge-sistema">Sistema Institucional</div>
                        </div>

                        <div class="contenido-inferior">
                            <div class="estudiante-contenedor">
                                <img src="${ctx}/assets/images/estudiante_login.jpg"
                                    alt="Estudiante CETPRO Nuestra Señora de las Mercedes" class="estudiante-img">
                            </div>
                            <div class="frase-contenedor">
                                <p class="frase-texto">"Transformamos Vidas<br>a Través de la Formación<br>Técnica"</p>
                            </div>
                        </div>
                    </section>

                    <!-- PANEL DERECHO: Tarjeta blanca flotante de acceso -->
                    <section class="panel-derecho" aria-label="Formulario de Acceso">
                        <div class="card-login">
                            <div class="login-logo-wrap">
                                <img src="${ctx}/assets/images/logo/logo_cetpro.png"
                                    alt="Escudo CETPRO Nuestra Señora de las Mercedes" class="login-logo-img">
                            </div>

                            <h3 class="login-subtitulo">Acceso Institucional</h3>
                            <div class="login-linea-decor"></div>

                            <form method="post" action="${ctx}/login" data-cargando novalidate>
                                <input type="hidden" name="_csrf" value="${sessionScope.csrf}">

                                <div class="form-grupo">
                                    <label class="form-etiqueta" for="usuario">CORREO INSTITUCIONAL</label>
                                    <input type="text" class="form-input-login" id="usuario" name="usuario"
                                        placeholder="user@gami.com" required autofocus autocomplete="username">
                                </div>

                                <div class="form-grupo">
                                    <label class="form-etiqueta" for="password">CONTRASEÑA</label>
                                    <input type="password" class="form-input-login" id="password" name="password"
                                        placeholder="•••••" required autocomplete="current-password">
                                </div>

                                <div class="fila-utilidades">
                                    <label class="label-recordarme" for="recordarme">
                                        <input type="checkbox" id="recordarme" name="recordarme">
                                        <span>Recordarme</span>
                                    </label>
                                    <a href="#" class="link-olvido" onclick="mostrarOlvido(event)">¿Olvidó su
                                        contraseña?</a>
                                </div>

                                <button type="submit" class="btn-ingresar">Ingresar</button>
                            </form>
                        </div>

                        <footer class="footer-derecho">
                            <strong>Acceso restringido</strong> - Nuestra Señora de las Mercedes
                        </footer>
                    </section>

                </main>

                <!-- Notificación Flash de SweetAlert2 si hay error de credenciales -->
                <c:if test="${not empty sessionScope.flashMsg}">
                    <div id="flash" data-tipo="${sessionScope.flashTipo}"
                        data-msg="${fn:escapeXml(sessionScope.flashMsg)}"></div>
                    <c:remove var="flashMsg" scope="session" />
                    <c:remove var="flashTipo" scope="session" />
                </c:if>

                <script src="${ctx}/assets/libs/bootstrap/js/bootstrap.bundle.min.js"></script>
                <script src="${ctx}/assets/libs/sweetalert2/sweetalert2.all.min.js"></script>
                <script src="${ctx}/assets/js/app.js"></script>

                <script>
                    function mostrarOlvido(e) {
                        e.preventDefault();
                        Swal.fire({
                            icon: 'info',
                            title: 'Recuperación de Acceso',
                            text: 'Si olvidó su contraseña o necesita restablecerla, por favor acérquese al área de administración o secretaría del CETPRO.',
                            confirmButtonText: 'Entendido',
                            confirmButtonColor: '#7A171B'
                        });
                    }
                </script>
            </body>

            </html>