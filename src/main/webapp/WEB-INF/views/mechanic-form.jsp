<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <a class="back-link" href="<c:url value='/layanan/mekanik'/>"><ui:icon name="arrow-left"/>Daftar mekanik</a>
    <div class="page-intro detail-intro">
        <div><h1>Tambah mekanik</h1><p>Daftarkan mekanik agar bisa dipilih untuk mengerjakan order servis.</p></div>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <section class="panel form-panel" aria-labelledby="mechanic-form-heading">
        <div class="panel-heading">
            <div><h2 id="mechanic-form-heading">Identitas mekanik</h2><p>ID mekanik dibuat otomatis.</p></div>
            <span class="panel-heading-icon"><ui:icon name="contact-round"/></span>
        </div>
        <form method="post" action="<c:url value='/layanan/mekanik/tambah'/>">
            <ui:form-token/>
            <div class="form-fields">
                <div>
                    <label class="form-label" for="mechanic-name">Nama lengkap</label>
                    <input class="form-control" id="mechanic-name" name="nama" autocomplete="name" value="${fn:escapeXml(param.nama)}" required>
                </div>
                <div>
                    <label class="form-label" for="mechanic-phone">Nomor telepon</label>
                    <input class="form-control" type="tel" id="mechanic-phone" name="telepon" autocomplete="tel" pattern="[+]?[0-9]{8,15}" value="${fn:escapeXml(param.telepon)}" aria-describedby="mechanic-phone-help" required>
                    <p id="mechanic-phone-help" class="field-help">Masukkan 8–15 digit. Tanda + opsional di awal.</p>
                </div>
                <div>
                    <label class="form-label" for="mechanic-specialty">Keahlian</label>
                    <input class="form-control" id="mechanic-specialty" name="keahlian" placeholder="Contoh: sistem pengereman" value="${fn:escapeXml(param.keahlian)}" required>
                </div>
            </div>
            <div class="form-footer">
                <a class="btn btn-outline-secondary" href="<c:url value='/layanan/mekanik'/>">Batal</a>
                <button class="btn btn-primary" type="submit">Simpan mekanik</button>
            </div>
        </form>
    </section>
</ui:layout>
