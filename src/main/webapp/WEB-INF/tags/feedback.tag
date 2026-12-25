<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:if test="${param.simpan eq 'gagal'}">
    <div class="feedback feedback-error" role="alert">
        <ui:icon name="triangle-alert"/><span>Perubahan sudah berlaku di aplikasi, tetapi gagal disimpan ke MySQL. Periksa koneksi database; perubahan ini ikut tersimpan pada penyimpanan berikutnya yang berhasil.</span>
    </div>
</c:if>
<c:if test="${not empty errorMessage}">
    <div class="feedback feedback-error" role="alert">
        <ui:icon name="triangle-alert"/><span><c:out value="${errorMessage}"/></span>
    </div>
</c:if>
<c:if test="${empty errorMessage and param.simpan ne 'gagal'}">
    <c:choose>
        <c:when test="${param.hasil eq 'pelanggan-baru'}">
            <c:set var="message" value="Pelanggan berhasil ditambahkan."/>
        </c:when>
        <c:when test="${param.hasil eq 'pelanggan-diubah'}">
            <c:set var="message" value="Data pelanggan berhasil diperbarui."/>
        </c:when>
        <c:when test="${param.hasil eq 'pelanggan-nonaktif'}">
            <c:set var="message" value="Pelanggan telah dinonaktifkan. Data dan kendaraan tetap tersedia."/>
        </c:when>
        <c:when test="${param.hasil eq 'kendaraan-baru'}">
            <c:set var="message" value="Kendaraan berhasil didaftarkan."/>
        </c:when>
        <c:when test="${param.hasil eq 'layanan-baru'}">
            <c:set var="message" value="Layanan berhasil ditambahkan ke katalog."/>
        </c:when>
        <c:when test="${param.hasil eq 'layanan-diubah'}">
            <c:set var="message" value="Perubahan layanan berhasil disimpan."/>
        </c:when>
        <c:when test="${param.hasil eq 'mekanik-baru'}">
            <c:set var="message" value="Mekanik berhasil didaftarkan."/>
        </c:when>
        <c:when test="${param.hasil eq 'order-baru'}">
            <c:set var="message" value="Order servis berhasil dibuat."/>
        </c:when>
        <c:when test="${param.hasil eq 'layanan-order-ditambah'}">
            <c:set var="message" value="Layanan berhasil ditambahkan ke order."/>
        </c:when>
        <c:when test="${param.hasil eq 'mekanik-ditugaskan'}">
            <c:set var="message" value="Mekanik berhasil ditugaskan."/>
        </c:when>
        <c:when test="${param.hasil eq 'status-order-diubah'}">
            <c:set var="message" value="Status order berhasil diperbarui."/>
        </c:when>
        <c:when test="${param.hasil eq 'invoice-baru'}">
            <c:set var="message" value="Invoice berhasil diterbitkan."/>
        </c:when>
    </c:choose>
    <c:if test="${not empty message}">
        <div class="feedback feedback-success" role="status">
            <ui:icon name="circle-check"/><span><c:out value="${message}"/></span>
        </div>
    </c:if>
</c:if>
