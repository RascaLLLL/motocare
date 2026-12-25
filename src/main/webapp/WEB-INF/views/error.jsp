<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="status" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:choose>
    <c:when test="${status eq 403}">
        <c:set var="pageTitle" value="Sesi formulir berakhir" scope="request"/>
        <c:set var="detail" value="Buka kembali formulir melalui daftar pelanggan, lalu ulangi pengisian."/>
    </c:when>
    <c:when test="${status eq 404}">
        <c:set var="pageTitle" value="Halaman tidak ditemukan" scope="request"/>
        <c:set var="detail" value="Periksa alamat atau pilih kembali pelanggan dari daftar."/>
    </c:when>
    <c:otherwise>
        <c:set var="pageTitle" value="Terjadi kesalahan" scope="request"/>
        <c:set var="detail" value="Coba buka kembali halaman dari Overview."/>
    </c:otherwise>
</c:choose>
<ui:layout>
    <section class="panel module-panel error-panel">
        <span class="empty-icon"><ui:icon name="triangle-alert"/></span>
        <h1><c:out value="${pageTitle}"/></h1>
        <p><c:out value="${detail}"/></p>
        <a class="btn btn-outline-secondary" href="<c:url value='/overview'/>"><ui:icon name="arrow-left"/>Kembali ke Overview</a>
    </section>
</ui:layout>
