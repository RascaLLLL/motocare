<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <div class="page-intro"><div><h1><c:out value="${pageTitle}"/></h1><p><c:out value="${moduleDescription}"/></p></div></div>
    <section class="panel module-panel">
        <span class="empty-icon"><ui:icon name="${moduleIcon}"/></span>
        <h2>Modul dalam pengembangan</h2>
        <p>Gunakan menu Pelanggan &amp; Kendaraan untuk fitur yang sudah tersedia.</p>
        <a class="btn btn-outline-secondary" href="<c:url value='/pelanggan'/>">Buka Pelanggan &amp; Kendaraan<ui:icon name="arrow-right"/></a>
    </section>
</ui:layout>
