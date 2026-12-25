<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <div class="page-intro"><div><h1>Katalog Layanan</h1><p>Kelola layanan bengkel dan tarif yang dipakai untuk estimasi order.</p></div>
        <a class="btn btn-primary" href="<c:url value='/layanan/katalog/tambah'/>"><ui:icon name="plus"/>Tambah layanan</a>
    </div>
    <ui:demo-banner/>
    <ui:workshop-tabs/>
    <ui:feedback/>
    <section class="panel" aria-labelledby="catalog-heading">
        <div class="panel-heading">
            <div><h2 id="catalog-heading">Daftar layanan</h2><p>${fn:length(catalog)} layanan dalam katalog</p></div>
            <span class="panel-heading-icon"><ui:icon name="receipt-text"/></span>
        </div>
        <c:choose>
            <c:when test="${empty catalog}">
                <div class="empty-state"><span class="empty-icon"><ui:icon name="receipt-text"/></span><h3>Katalog belum terisi</h3><p>Tambahkan layanan untuk mulai membuat order.</p></div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive" tabindex="0" role="region" aria-label="Tabel katalog layanan">
                    <table class="table ops-table catalog-table">
                        <thead>
                            <tr>
                                <th scope="col">Layanan</th>
                                <th scope="col" class="mobile-omit">Deskripsi</th>
                                <th scope="col">Tarif</th>
                                <th scope="col"><span class="visually-hidden">Ubah</span></th>
                            </tr>
                        </thead>
                        <tbody><c:forEach var="item" items="${catalog}">
                            <c:url value="/layanan/katalog/edit" var="editUrl"><c:param name="kode" value="${item.code()}"/></c:url>
                            <tr>
                                <th scope="row"><strong class="row-key"><c:out value="${item.name()}"/></strong><small class="row-secondary"><c:out value="${item.code()}"/></small><small class="mobile-only row-secondary"><c:out value="${item.description()}"/></small></th>
                                <td class="catalog-description mobile-omit"><c:out value="${item.description()}"/></td>
                                <td><ui:rupiah amount="${item.price()}"/></td>
                                <td class="row-action"><a class="btn btn-small btn-outline-secondary" href="${editUrl}" aria-label="Edit ${fn:escapeXml(item.name())}"><ui:icon name="square-pen"/>Edit</a></td>
                            </tr>
                        </c:forEach></tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</ui:layout>
