<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <div class="page-intro">
        <div>
            <h1>Pelanggan &amp; Kendaraan</h1>
            <p>Kelola kontak pelanggan serta kendaraan yang terdaftar atas nama mereka.</p>
        </div>
        <a class="btn btn-primary" href="<c:url value='/pelanggan/tambah'/>"><ui:icon name="plus"/>Tambah pelanggan</a>
    </div>
    <ui:demo-banner/>
    <section class="panel" aria-labelledby="list-heading">
        <div class="panel-heading list-heading">
            <div>
                <h2 id="list-heading">Daftar pelanggan</h2>
                <p>${fn:length(customers)} ${empty query ? 'pelanggan terdaftar' : 'hasil pencarian'}</p>
            </div>
            <form class="search-form" method="get" action="<c:url value='/pelanggan'/>">
                <label class="visually-hidden" for="customer-search">Cari ID atau nama pelanggan</label>
                <div class="search-field"><ui:icon name="search"/><input class="form-control" type="search" name="q" id="customer-search" placeholder="Cari ID atau nama…" value="${fn:escapeXml(query)}"></div>
                <button class="btn btn-outline-secondary" type="submit">Cari</button>
                <c:if test="${not empty query}"><a class="btn btn-outline-secondary" href="<c:url value='/pelanggan'/>">Reset</a></c:if>
            </form>
        </div>
        <c:choose>
            <c:when test="${empty customers}">
                <div class="empty-state">
                    <span class="empty-icon"><ui:icon name="search"/></span>
                    <h3>${empty query ? 'Belum ada pelanggan' : 'Pelanggan tidak ditemukan'}</h3>
                    <p>${empty query ? 'Tambahkan pelanggan untuk mulai mendaftarkan kendaraan.' : 'Periksa ID atau coba kata kunci nama yang berbeda.'}</p>
                </div>
            </c:when>
            <c:otherwise><ui:customer-table items="${customers}" showPhone="true"/></c:otherwise>
        </c:choose>
    </section>
</ui:layout>
