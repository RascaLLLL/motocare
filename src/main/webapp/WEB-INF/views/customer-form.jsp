<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="editing" value="${not empty customer}"/>
<c:url value="${editing ? '/pelanggan/edit' : '/pelanggan/tambah'}" var="formUrl"/>
<c:url value="${editing ? '/pelanggan/detail' : '/pelanggan'}" var="backUrl">
    <c:if test="${editing}"><c:param name="id" value="${customer.id()}"/></c:if>
</c:url>
<c:set var="nameValue" value="${submitted ? param.nama : (editing ? customer.name() : '')}"/>
<c:set var="phoneValue" value="${submitted ? param.telepon : (editing ? customer.phone() : '')}"/>
<ui:layout>
    <a class="back-link" href="${backUrl}"><ui:icon name="arrow-left"/>${editing ? 'Detail pelanggan' : 'Daftar pelanggan'}</a>
    <div class="page-intro detail-intro"><div><h1><c:out value="${pageTitle}"/></h1>
        <p>${editing ? 'Perbarui nama atau nomor telepon pelanggan.' : 'Daftarkan kontak pelanggan sebelum menambahkan kendaraan.'}</p>
    </div></div>
    <ui:demo-banner/>
    <ui:feedback/>
    <section class="panel form-panel" aria-labelledby="form-heading">
        <div class="panel-heading"><div><h2 id="form-heading">Identitas pelanggan</h2>
            <p><c:choose><c:when test="${editing}">ID <c:out value="${customer.id()}"/></c:when><c:otherwise>ID pelanggan dibuat otomatis.</c:otherwise></c:choose></p>
        </div><span class="panel-heading-icon"><ui:icon name="contact-round"/></span></div>
        <form method="post" action="${formUrl}">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <c:if test="${editing}"><input type="hidden" name="id" value="${customer.id()}"></c:if>
            <div class="form-fields">
                <div>
                    <label for="nama" class="form-label">Nama lengkap</label>
                    <input type="text" class="form-control" name="nama" id="nama" autocomplete="name" value="${fn:escapeXml(nameValue)}" required>
                </div>
                <div>
                    <label for="telepon" class="form-label">Nomor telepon</label>
                    <input type="tel" class="form-control" name="telepon" id="telepon" autocomplete="tel" pattern="[+]?[0-9]{8,15}" value="${fn:escapeXml(phoneValue)}" aria-describedby="phone-help" required>
                    <p class="field-help" id="phone-help">Masukkan 8–15 digit. Tanda + opsional di awal.</p>
                </div>
            </div>
            <div class="form-footer">
                <a class="btn btn-outline-secondary" href="${backUrl}">Batal</a>
                <button class="btn btn-primary" type="submit">${editing ? 'Simpan perubahan' : 'Simpan pelanggan'}</button>
            </div>
        </form>
    </section>
</ui:layout>
