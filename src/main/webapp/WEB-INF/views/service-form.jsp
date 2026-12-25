<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="editing" value="${not empty serviceItem}"/>
<c:set var="code" value="${editing ? serviceItem.code() : param.kode}"/>
<c:set var="name" value="${editing and not submitted ? serviceItem.name() : param.nama}"/>
<c:set var="description" value="${editing and not submitted ? serviceItem.description() : param.deskripsi}"/>
<c:set var="price" value="${editing and not submitted ? serviceItem.price() : param.tarif}"/>
<c:url value="${editing ? '/layanan/katalog/edit' : '/layanan/katalog/tambah'}" var="formUrl"/>
<ui:layout>
    <a class="back-link" href="<c:url value='/layanan/katalog'/>"><ui:icon name="arrow-left"/>Katalog layanan</a>
    <div class="page-intro detail-intro">
        <div><h1><c:out value="${pageTitle}"/></h1><p>Isi informasi layanan dan tarif dalam rupiah.</p></div>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <section class="panel form-panel" aria-labelledby="form-heading">
        <div class="panel-heading">
            <div>
                <h2 id="form-heading">Informasi layanan</h2>
                <p>${editing ? 'Perubahan tarif berlaku untuk estimasi berikutnya.' : 'Kode layanan harus unik dalam katalog.'}</p>
            </div>
            <span class="panel-heading-icon"><ui:icon name="receipt-text"/></span>
        </div>
        <form method="post" action="${formUrl}">
            <ui:form-token/>
            <div class="form-fields form-grid">
                <div>
                    <label class="form-label" for="service-code">Kode layanan</label>
                    <input type="text" class="form-control" name="kode" id="service-code" value="${fn:escapeXml(code)}" placeholder="Contoh LYN-006" ${editing ? 'readonly' : ''} required>
                </div>
                <div>
                    <label class="form-label" for="service-name">Nama layanan</label>
                    <input type="text" class="form-control" name="nama" id="service-name" value="${fn:escapeXml(name)}" required>
                </div>
                <div class="form-full">
                    <label class="form-label" for="service-description">Deskripsi</label>
                    <textarea class="form-control" name="deskripsi" id="service-description" rows="4" required><c:out value="${description}"/></textarea>
                </div>
                <div>
                    <label class="form-label" for="service-price">Tarif (Rp)</label>
                    <input type="text" class="form-control" name="tarif" id="service-price" value="${fn:escapeXml(price)}" inputmode="numeric" pattern="[0-9]+" aria-describedby="price-help" required>
                    <p class="field-help" id="price-help">Contoh 75000. Masukkan angka tanpa titik.</p>
                </div>
            </div>
            <div class="form-footer">
                <a class="btn btn-outline-secondary" href="<c:url value='/layanan/katalog'/>">Batal</a>
                <button class="btn btn-primary" type="submit">${editing ? 'Simpan perubahan' : 'Simpan layanan'}</button>
            </div>
        </form>
    </section>
</ui:layout>
