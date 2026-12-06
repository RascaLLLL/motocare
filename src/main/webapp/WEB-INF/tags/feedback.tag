<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:if test="${not empty errorMessage}">
    <div class="feedback feedback-error" role="alert">
        <ui:icon name="triangle-alert"/><span><c:out value="${errorMessage}"/></span>
    </div>
</c:if>
<c:if test="${empty errorMessage}">
    <c:choose>
        <c:when test="${param.hasil eq 'pelanggan-baru'}"><c:set var="message" value="Pelanggan berhasil ditambahkan."/></c:when>
        <c:when test="${param.hasil eq 'pelanggan-diubah'}"><c:set var="message" value="Data pelanggan berhasil diperbarui."/></c:when>
        <c:when test="${param.hasil eq 'pelanggan-nonaktif'}"><c:set var="message" value="Pelanggan telah dinonaktifkan. Data dan kendaraan tetap tersedia."/></c:when>
        <c:when test="${param.hasil eq 'kendaraan-baru'}"><c:set var="message" value="Kendaraan berhasil didaftarkan."/></c:when>
    </c:choose>
    <c:if test="${not empty message}">
        <div class="feedback feedback-success" role="status">
            <ui:icon name="circle-check"/><span><c:out value="${message}"/></span>
        </div>
    </c:if>
</c:if>
