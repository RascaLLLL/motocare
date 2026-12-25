<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <div class="page-intro">
        <div><h1>Riwayat Servis</h1><p>Telusuri pekerjaan, layanan yang dipilih, dan invoice kendaraan.</p></div>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <ui:order-metrics counts="${orders.counts()}"/>
    <section class="panel" aria-labelledby="history-heading">
        <div class="panel-heading list-heading">
            <div>
                <h2 id="history-heading">Catatan servis</h2>
                <p>${fn:length(orders.rows())} order ${empty plateQuery ? 'ditampilkan' : 'untuk nomor polisi yang dicari'}</p>
            </div>
            <form class="filter-bar" method="get" action="<c:url value='/riwayat'/>">
                <div>
                    <label class="form-label" for="history-plate">Nomor polisi</label>
                    <div class="search-field"><ui:icon name="search"/><input class="form-control" type="search" id="history-plate" name="plat" value="${fn:escapeXml(plateQuery)}" placeholder="Contoh B 4307 UMC"></div>
                </div>
                <div><ui:status-select/></div>
                <button class="btn btn-outline-secondary" type="submit">Cari</button>
                <c:if test="${not empty plateQuery or not empty statusQuery}"><a class="btn btn-outline-secondary" href="<c:url value='/riwayat'/>">Reset</a></c:if>
            </form>
        </div>
        <c:choose>
            <c:when test="${empty orders.rows()}">
                <div class="empty-state"><span class="empty-icon"><ui:icon name="search"/></span><h3>Riwayat servis tidak ditemukan</h3><p>Periksa nomor polisi atau ubah filter status order.</p></div>
            </c:when>
            <c:otherwise><ui:order-table rows="${orders.rows()}" history="true"/></c:otherwise>
        </c:choose>
    </section>
</ui:layout>
