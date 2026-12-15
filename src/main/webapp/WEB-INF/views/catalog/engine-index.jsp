<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:url var="indexUrl" value="/catalog/engine-index" />
<c:url var="catalogItemsUrl" value="/catalog/items" />
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Engine Gallery • Catalogo</title>
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/assets/ico/ICONA.png">
    <link rel="apple-touch-icon" sizes="180x180" href="${pageContext.request.contextPath}/assets/img/apple-touch-icon.png">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=39">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/engine-index.css?v=4">
    <script src="${pageContext.request.contextPath}/assets/js/live-search.js" defer></script>
    <script src="${pageContext.request.contextPath}/assets/js/engine-index.js?v=3" defer></script>
</head>
<body>

<jsp:include page="/WEB-INF/views/includes/FAB.jsp"/>

<div class="engine-gallery-page">
    <jsp:include page="/WEB-INF/views/includes/nav-menu.jsp"/>

    <main class="container engine-index-page" data-index-url="${indexUrl}">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
            <h1 class="fw-bold mb-0">Catalogo</h1>
            <div class="d-flex flex-wrap gap-2">
                <c:if test="${not empty catalogItems}">
                    <a href="${catalogItemsUrl}" class="btn btn-outline-primary">Voci del catalogo</a>
                </c:if>
                <button class="btn btn-save-action d-inline-flex align-items-center gap-2" type="button" id="engineIndexOpenPrint">
                    <span class="engine-index-printer" aria-hidden="true"></span>
                    Stampa indice
                </button>
            </div>
        </div>

        <div id="engineIndexStatus" class="alert alert-success" role="status" hidden></div>
        <div id="engineIndexError" class="alert alert-danger" role="alert" hidden></div>
        <noscript><div class="alert alert-warning">Attiva JavaScript per utilizzare l’indice motori.</div></noscript>

        <div class="engine-index-layout">
            <section aria-label="Elenco motori" class="engine-index-list">
                <div class="search-panel-compact mb-3">
                    <label class="form-label fw-semibold" for="engineIndexSearch">Ricerca rapida</label>
                    <input class="form-control" id="engineIndexSearch" type="search" placeholder="Diametro, modello o codice…">
                </div>
                <div class="table-container engine-index-table-container">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0 engine-index-table" aria-label="Indice motori">
                            <thead>
                            <tr>
                                <th scope="col" aria-sort="ascending"><button type="button" class="engine-index-sort" data-sort="cylinderDiameterMm">Diametro cilindro (mm) <span aria-hidden="true">▲</span></button></th>
                                <th scope="col" aria-sort="none"><button type="button" class="engine-index-sort" data-sort="engineModel">Modello motore <span aria-hidden="true"></span></button></th>
                                <th scope="col" aria-sort="none"><button type="button" class="engine-index-sort" data-sort="displacementCc">Cilindrata (cm³) <span aria-hidden="true"></span></button></th>
                                <th scope="col" aria-sort="none"><button type="button" class="engine-index-sort" data-sort="valveCount">Numero valvole <span aria-hidden="true"></span></button></th>
                                <th scope="col" aria-sort="none"><button type="button" class="engine-index-sort" data-sort="engineCode">Codice motore <span aria-hidden="true"></span></button></th>
                                <th scope="col" class="text-end">Azioni</th>
                            </tr>
                            </thead>
                            <tbody id="engineIndexRows" aria-busy="true"></tbody>
                        </table>
                    </div>
                </div>
                <p id="engineIndexEmpty" class="system-empty-state mt-3 mb-0 d-none" role="status"></p>
            </section>

            <aside class="card engine-index-editor">
                <div class="card-body">
                    <h2 class="h5 mb-3" id="engineIndexFormTitle">Inserimento rapido</h2>
                    <form id="engineIndexForm" aria-labelledby="engineIndexFormTitle" method="post"
                          action="${indexUrl}/data" data-no-loading-overlay="true">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrf_token}">
                        <input type="hidden" name="id">
                        <div class="mb-3">
                            <label for="engineIndexDiameter" class="form-label">Diametro cilindro (mm)</label>
                            <input id="engineIndexDiameter" name="cylinderDiameterMm" class="form-control" inputmode="decimal"
                                   maxlength="30" placeholder="Es. 75,50" required>
                        </div>
                        <div class="mb-3">
                            <label for="engineIndexModel" class="form-label">Modello motore</label>
                            <input id="engineIndexModel" name="engineModel" class="form-control" maxlength="120">
                        </div>
                        <div class="mb-3">
                            <label for="engineIndexDisplacement" class="form-label">Cilindrata (cm³)</label>
                            <input id="engineIndexDisplacement" name="displacementCc" class="form-control" inputmode="numeric" maxlength="10">
                        </div>
                        <div class="mb-3">
                            <label for="engineIndexValves" class="form-label">Numero di valvole</label>
                            <input id="engineIndexValves" name="valveCount" class="form-control" inputmode="numeric" maxlength="10">
                        </div>
                        <div class="mb-3">
                            <label for="engineIndexCode" class="form-label">Codice motore</label>
                            <textarea id="engineIndexCode" name="engineCode" class="form-control" rows="2" maxlength="1000"></textarea>
                        </div>
                        <div id="engineIndexFormError" class="alert alert-danger" role="alert" hidden></div>
                        <div class="d-grid gap-2">
                            <button type="submit" class="btn btn-save-action" id="engineIndexSave">Aggiungi motore</button>
                            <button type="button" class="btn btn-cancel-action" id="engineIndexCancel" hidden>Annulla modifica</button>
                        </div>
                    </form>
                </div>
            </aside>
        </div>

        <dialog class="card engine-index-dialog" id="engineIndexPrintDialog" aria-labelledby="engineIndexPrintTitle">
            <div class="card-body">
                <div class="d-flex align-items-start justify-content-between gap-3 mb-3">
                    <h2 class="h5 mb-0" id="engineIndexPrintTitle">Stampa indice</h2>
                    <button class="btn btn-sm btn-outline-secondary" type="button" data-close-dialog>Chiudi</button>
                </div>
                <form id="engineIndexPrintForm" action="${indexUrl}/pdf" method="get" data-no-loading-overlay="true">
                    <label class="form-check mb-3">
                        <input class="form-check-input" type="checkbox" name="all" value="true" checked>
                        <span class="form-check-label">Stampa l’intero indice</span>
                    </label>
                    <div class="row g-2 mb-2">
                        <div class="col-sm-6">
                            <label for="engineIndexMin" class="form-label">Diametro minimo (mm)</label>
                            <input class="form-control" name="min" id="engineIndexMin" inputmode="decimal" maxlength="30" disabled>
                        </div>
                        <div class="col-sm-6">
                            <label for="engineIndexMax" class="form-label">Diametro massimo (mm)</label>
                            <input class="form-control" name="max" id="engineIndexMax" inputmode="decimal" maxlength="30" disabled>
                        </div>
                    </div>
                    <p class="form-text mt-0">Estremi inclusi. Lascia un estremo vuoto per omettere il relativo limite.</p>
                    <label for="engineIndexPrintLayout" class="form-label">Impaginazione A4</label>
                    <select class="form-select" name="layout" id="engineIndexPrintLayout">
                        <option value="multiple">Più pagine</option>
                        <option value="single">Una sola pagina</option>
                    </select>
                    <p class="my-3 fw-semibold" id="engineIndexPrintCount" role="status"></p>
                    <div id="engineIndexPrintError" class="alert alert-danger" role="alert" hidden></div>
                    <div class="d-flex flex-wrap gap-2">
                        <button type="submit" class="btn btn-save-action" id="engineIndexGeneratePdf" disabled>Genera anteprima PDF</button>
                        <a class="btn btn-outline-primary" id="engineIndexDownloadPdf" download="indice-motori.pdf" hidden>Scarica PDF</a>
                        <a class="btn btn-outline-primary" id="engineIndexOpenPdf" target="_blank" rel="noopener" hidden>Apri PDF per stampare</a>
                    </div>
                </form>
                <iframe id="engineIndexPdfPreview" class="engine-index-pdf" title="Anteprima PDF dell’indice motori" hidden></iframe>
            </div>
        </dialog>
    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
