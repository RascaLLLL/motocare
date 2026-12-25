<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <div class="page-intro">
        <div>
            <h1>Layanan &amp; Order Servis</h1>
            <p>Atur pekerjaan bengkel mulai dari pencatatan keluhan hingga servis selesai.</p>
        </div>
        <a class="btn btn-primary" href="<c:url value='/layanan/order/tambah'/>"><ui:icon name="plus"/>Buat order servis</a>
    </div>
    <ui:demo-banner/>
    <ui:workshop-tabs/>
    <ui:feedback/>
    <ui:order-metrics counts="${orders.counts()}"/>
    <section class="panel" aria-labelledby="order-list-heading">
        <div class="panel-heading list-heading">
            <div>
                <h2 id="order-list-heading">Daftar order servis</h2>
                <p>${fn:length(orders.rows())} order ditampilkan</p>
            </div>
            <form class="filter-bar" method="get" action="<c:url value='/layanan'/>">
                <div><ui:status-select/></div>
                <button type="submit" class="btn btn-outline-secondary">Terapkan</button>
                <c:if test="${not empty statusQuery}"><a class="btn btn-outline-secondary" href="<c:url value='/layanan'/>">Reset</a></c:if>
            </form>
        </div>
        <c:choose>
            <c:when test="${empty orders.rows()}">
                <div class="empty-state"><span class="empty-icon"><ui:icon name="clipboard-list"/></span><h3>Belum ada order untuk status ini</h3><p>Pilih status lain atau buat order servis baru.</p></div>
            </c:when>
            <c:otherwise><ui:order-table rows="${orders.rows()}" history="false"/></c:otherwise>
        </c:choose>
    </section>
</ui:layout>
