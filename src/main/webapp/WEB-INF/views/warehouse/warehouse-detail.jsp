<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="icon" type="image/png" href="<%= request.getContextPath() %>/assets/ico/ICONA.png">
    <link rel="apple-touch-icon" sizes="180x180" href="${pageContext.request.contextPath}/assets/img/apple-touch-icon.png">
    <title>Engine Gallery • Dettaglio Articolo</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css?v=39">
</head>
<body>

<jsp:include page="/WEB-INF/views/includes/nav-menu.jsp"/>
<c:url var="warehouseEditUrl" value="/warehouse/edit">
    <c:param name="id" value="${item.id}" />
</c:url>
<c:url var="warehouseDeleteUrl" value="/warehouse/delete">
    <c:param name="id" value="${item.id}" />
</c:url>

<div class="container my-4 detail-has-mobile-actions record-detail-page">
    <c:if test="${param.imageError == '1'}">
        <div class="alert alert-warning" role="alert">Articolo salvato, ma alcune immagini non sono state caricate. Puoi aggiungerle da Modifica articolo.</div>
    </c:if>
    <c:if test="${updated}">
        <div class="alert alert-success" role="alert">
            Modifiche salvate correttamente.
        </div>
    </c:if>

    <div class="card-base record-detail-shell">
        <div class="detail-mobile-actions"><div class="detail-mobile-toolbar">
            <a href="<%= request.getContextPath() %>/warehouse/list" class="share-icon-btn detail-round-btn" aria-label="Torna alla lista" title="Torna alla lista"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M14.5 5.5L8 12l6.5 6.5" fill="none" stroke="currentColor" stroke-width="2.25" stroke-linecap="round" stroke-linejoin="round"/></svg></a>
            <a href="<c:out value='${warehouseEditUrl}'/>" class="share-icon-btn detail-round-btn" aria-label="Modifica articolo" title="Modifica articolo"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 20l4.2-1 9.8-9.8-3.2-3.2L5 15.8 4 20z" fill="none" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/><path d="M13.8 6.2l3.2 3.2" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg></a>
            <a href="<c:out value='${warehouseDeleteUrl}'/>" class="share-icon-btn detail-round-btn detail-round-btn--delete" aria-label="Elimina articolo" title="Elimina articolo"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 7h14M9 7V5h6v2M8 7l1 12h6l1-12" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg></a>
            <button type="button" class="share-icon-btn detail-round-btn detail-round-btn--share js-media-share-btn" data-share-source="#warehouseShareMedia" data-share-kind="images" aria-label="Condividi immagini" title="Condividi immagini"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="18" cy="5" r="3" fill="none" stroke="currentColor" stroke-width="2.25"/><circle cx="6" cy="12" r="3" fill="none" stroke="currentColor" stroke-width="2.25"/><circle cx="18" cy="19" r="3" fill="none" stroke="currentColor" stroke-width="2.25"/><path d="M8.6 13.5l6.8 4M15.4 6.5l-6.8 4" fill="none" stroke="currentColor" stroke-width="2.25"/></svg></button>
        </div></div>
        <header class="record-detail-heading mb-4">
            <div class="record-detail-kicker">Articolo di magazzino</div>
            <h1 class="record-detail-title">Compatibilità</h1>
            <dl class="engine-detail-list record-detail-facts mt-2 mb-0">
                <dt>Modelli auto</dt>
                <dd>
                    <c:choose>
                        <c:when test="${not empty item.details.compatibleVehicles}"><c:out value="${item.details.compatibleVehicles}"/></c:when>
                        <c:otherwise>Modelli non documentati</c:otherwise>
                    </c:choose>
                </dd>

                <c:if test="${not empty item.details.compatibilities}">
                    <dt>Codici motore compatibili</dt>
                    <dd>
                        <ul class="list-unstyled d-flex flex-wrap gap-2 mb-0">
                            <c:forEach var="compatibility" items="${item.details.compatibilities}">
                                <li class="rounded border px-2 py-1">
                                    <c:out value="${compatibility.engineCode}"/>
                                    <small class="fw-normal">(${compatibility.verified ? 'verificata' : 'da verificare'})</small>
                                </li>
                            </c:forEach>
                        </ul>
                    </dd>
                </c:if>

                <dt>Codice ricambio</dt>
                <dd><c:out value="${item.sku}" default="—"/></dd>
            </dl>
        </header>
        <div class="engine-detail-section record-detail-panel">
            <h2 class="mb-3">Dettagli articolo</h2>

            <dl class="engine-detail-list record-detail-facts mb-0">
                <dt>Tipologia:</dt>
                <dd><c:out value="${item.componentType.label}" default="Non classificato" /></dd>

                <dt>Reparto:</dt>
                <dd><c:out value="${item.details.department}" default="—" /></dd>

                <dt>Categoria:</dt>
                <dd><c:out value="${item.details.categoryName}" default="—" /></dd>

                <dt>Nome:</dt>
                <dd><c:out value="${item.name}" default="—" /></dd>

                <dt>Disponibilità:</dt>
                <dd class="record-detail-quantity"><c:out value="${item.quantity}" default="—" /></dd>

                <dt>Ubicazione:</dt>
                <dd><c:out value="${item.location}" default="—" /></dd>

                <dt>Produttore:</dt>
                <dd><c:out value="${item.details.manufacturer}" default="—" /></dd>

                <dt>Codice OE:</dt>
                <dd><c:out value="${item.details.oeCode}" default="—" /></dd>

                <dt>Codici alternativi:</dt>
                <dd><c:out value="${item.details.alternativeCodes}" default="—" /></dd>

                <dt>Condizione:</dt>
                <dd><c:out value="${item.details.condition}" default="—" /></dd>

                <dt>Lotto:</dt>
                <dd><c:out value="${item.details.lotCode}" default="—" /></dd>

                <dt>Motore di provenienza:</dt>
                <dd><c:out value="${item.details.sourceEngineCode}" default="—" /></dd>

                <dt>Note tecniche:</dt>
                <dd class="record-detail-notes"><c:out value="${item.details.technicalNotes}" default="—" /></dd>

                <c:if test="${item.details.injectorCategory}">
                    <dt>Codice produttore:</dt><dd><c:out value="${item.details.manufacturerCode}" default="—"/></dd>
                    <dt>Codice calibrazione:</dt><dd><c:out value="${item.details.calibrationCode}" default="—"/></dd>
                    <dt>Cilindro di provenienza:</dt><dd><c:out value="${item.details.sourceCylinder}" default="—"/></dd>
                    <dt>Stato del collaudo:</dt><dd><c:out value="${item.details.testStatus}" default="—"/></dd>
                    <dt>Stato della revisione:</dt><dd><c:out value="${item.details.revisionStatus}" default="—"/></dd>
                </c:if>

                <dt>Note:</dt>
                <dd class="record-detail-notes"><c:out value="${item.notes}" default="—" /></dd>
            </dl>
        </div>
        <c:if test="${not empty lotItems}">
            <section class="record-detail-panel mt-4" aria-labelledby="warehouse-lot-items-title">
                <h2 class="mb-3" id="warehouse-lot-items-title">Altri componenti del lotto</h2>
                <ul class="mb-0"><c:forEach var="lotItem" items="${lotItems}">
                    <li><a href="${pageContext.request.contextPath}/warehouse/detail?id=${lotItem.id}"><c:out value="${lotItem.name}"/></a> · <c:out value="${lotItem.quantity}"/> pz · <c:out value="${lotItem.location}"/></li>
                </c:forEach></ul>
            </section>
        </c:if>
        <div id="warehouseShareMedia" class="d-none"><c:forEach var="image" items="${itemImages}"><span data-media-url="<%= request.getContextPath() %>/uploads/warehouse/${item.id}/${fn:escapeXml(image.filename)}"></span></c:forEach></div>

        <c:if test="${not empty itemImages}">
            <section class="record-detail-panel mt-4" aria-labelledby="warehouse-detail-images-title">
                <h2 class="mb-3" id="warehouse-detail-images-title">Immagini</h2>
                <div class="record-detail-image-grid">
                    <c:forEach var="image" items="${itemImages}">
                        <img src="${pageContext.request.contextPath}/uploads/warehouse/${item.id}/${fn:escapeXml(image.filename)}" alt="Foto di ${fn:escapeXml(item.name)}" loading="lazy">
                    </c:forEach>
                </div>
            </section>
        </c:if>

        <div class="row mt-4">
            <div class="col-12 detail-actions engine-detail-actions-toolbar d-flex flex-wrap justify-content-center">
                <a href="<%= request.getContextPath() %>/warehouse/list" class="btn engine-detail-action-btn engine-detail-action-btn--back">
                    Indietro
                </a>
                <a href="<c:out value='${warehouseEditUrl}'/>" class="btn engine-detail-action-btn engine-detail-action-btn--edit">
                    Modifica
                </a>
                <a href="<c:out value='${warehouseDeleteUrl}'/>" class="btn engine-detail-action-btn engine-detail-action-btn--delete">
                    Elimina
                </a>
                <button type="button" class="btn engine-detail-action-btn engine-detail-action-btn--share js-media-share-btn" data-share-source="#warehouseShareMedia" data-share-kind="images">Condividi</button>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script src="<%= request.getContextPath() %>/assets/js/media-share.js?v=2"></script>
</body>
</html>
