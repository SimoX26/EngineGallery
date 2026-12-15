<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:url var="catalogUrl" value="/catalog" />
<c:url var="documentsUrl" value="/catalog/engine-index/documents">
    <c:param name="id" value="${entryId}" />
</c:url>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Engine Gallery • Dettaglio motore</title>
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/assets/ico/ICONA.png">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=39">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/engine-index.css?v=7">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/FAB.jsp"/>
<div class="engine-gallery-page">
    <jsp:include page="/WEB-INF/views/includes/nav-menu.jsp"/>
    <main class="container engine-index-page">
        <a class="btn btn-outline-primary mb-3" href="${catalogUrl}">‹ Catalogo</a>
        <h1 class="fw-bold mb-4">Dettaglio motore</h1>
        <div class="card mb-4">
            <div class="card-body">
                <h2 class="h5 mb-3">Dati motore</h2>
                <dl class="engine-index-document-details">
                    <div><dt>Diametro cilindro</dt><dd><c:out value="${diameter}"/> mm</dd></div>
                    <div><dt>Modello motore</dt><dd><c:out value="${model}" default="—"/></dd></div>
                    <div><dt>Cilindrata</dt><dd><c:out value="${displacement}" default="—"/> <c:if test="${not empty displacement}">cm³</c:if></dd></div>
                    <div><dt>Valvole</dt><dd><c:out value="${valves}" default="—"/></dd></div>
                    <div><dt>Codice motore</dt><dd class="engine-index-values"><c:out value="${code}" default="—"/></dd></div>
                </dl>
            </div>
        </div>

        <c:if test="${param.saved == '1'}"><div class="alert alert-success" role="status">Operazione completata.</div></c:if>
        <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>

        <section class="card mb-4" aria-labelledby="enginePriceTitle">
            <div class="card-body">
                <h2 class="h5 mb-3" id="enginePriceTitle">Listino lavorazioni</h2>
                <c:if test="${empty prices}"><p>Nessuna lavorazione nel listino.</p></c:if>
                <c:if test="${not empty prices}">
                    <div class="table-responsive">
                        <table class="table align-middle engine-index-price-table">
                            <thead><tr><th scope="col">Lavorazione</th><th scope="col">Prezzo (€)</th><th scope="col">Azioni</th></tr></thead>
                            <tbody>
                            <c:forEach var="item" items="${prices}">
                                <fmt:formatNumber var="formattedPrice" value="${item.price}" minFractionDigits="2" maxFractionDigits="2" groupingUsed="false" />
                                <tr>
                                    <td>
                                        <input class="form-control" form="priceForm${item.id}" name="description"
                                               value="${fn:escapeXml(item.description)}" maxlength="200" required aria-label="Lavorazione">
                                    </td>
                                    <td>
                                        <input class="form-control" form="priceForm${item.id}" name="price"
                                               value="${formattedPrice}" inputmode="decimal" maxlength="11" required aria-label="Prezzo in euro">
                                    </td>
                                    <td>
                                        <div class="d-flex flex-wrap gap-2">
                                            <form id="priceForm${item.id}" action="${documentsUrl}" method="post">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrf_token}">
                                                <input type="hidden" name="priceId" value="${item.id}">
                                                <button class="btn btn-sm btn-outline-primary" name="action" value="price-update">Salva</button>
                                            </form>
                                            <form action="${documentsUrl}" method="post" onsubmit="return confirm('Eliminare questa lavorazione dal listino?');">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrf_token}">
                                                <input type="hidden" name="action" value="price-delete">
                                                <input type="hidden" name="priceId" value="${item.id}">
                                                <button class="btn btn-sm btn-outline-danger" type="submit">Elimina</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:if>
                <form action="${documentsUrl}" method="post" class="row g-2 align-items-end mt-1">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrf_token}">
                    <input type="hidden" name="action" value="price-create">
                    <div class="col-md-6">
                        <label class="form-label" for="newWork">Lavorazione</label>
                        <input class="form-control" id="newWork" name="description" maxlength="200" required>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label" for="newPrice">Prezzo (€)</label>
                        <input class="form-control" id="newPrice" name="price" inputmode="decimal" maxlength="11" required>
                    </div>
                    <div class="col-md-3"><button class="btn btn-save-action w-100" type="submit">Aggiungi lavorazione</button></div>
                </form>
            </div>
        </section>

        <div class="engine-index-document-layout">
            <section class="card">
                <div class="card-body">
                    <h2 class="h5 mb-3">Documenti</h2>
                    <c:choose>
                        <c:when test="${empty documents}"><p class="mb-0">Nessun documento caricato.</p></c:when>
                        <c:otherwise>
                            <ul class="list-group list-group-flush">
                                <c:forEach var="document" items="${documents}">
                                    <c:url var="downloadUrl" value="/catalog/engine-index/document">
                                        <c:param name="id" value="${entryId}"/>
                                        <c:param name="documentId" value="${document.id}"/>
                                    </c:url>
                                    <li class="list-group-item engine-index-document-item">
                                        <span class="engine-index-document-name"><c:out value="${document.filename}"/></span>
                                        <div class="d-flex flex-wrap gap-2">
                                            <a class="btn btn-sm btn-outline-primary" href="${downloadUrl}" download>Scarica</a>
                                            <form action="${documentsUrl}" method="post" onsubmit="return confirm('Eliminare questo documento?');">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrf_token}">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="documentId" value="${document.id}">
                                                <button class="btn btn-sm btn-outline-danger" type="submit">Elimina</button>
                                            </form>
                                        </div>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </div>
            </section>
            <aside class="card">
                <div class="card-body">
                    <h2 class="h5 mb-3">Carica documento</h2>
                    <form action="${documentsUrl}" method="post" enctype="multipart/form-data">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrf_token}">
                        <input type="hidden" name="action" value="upload">
                        <label class="form-label" for="catalogDocument">Documento</label>
                        <input class="form-control mb-2" id="catalogDocument" type="file" name="document" required>
                        <p class="form-text">Dimensione massima 10 MB per documento.</p>
                        <button class="btn btn-save-action w-100" type="submit">Carica documento</button>
                    </form>
                </div>
            </aside>
        </div>
    </main>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
