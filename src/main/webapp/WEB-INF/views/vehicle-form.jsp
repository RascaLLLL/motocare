<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:url value="/pelanggan/detail" var="backUrl"><c:param name="id" value="${customer.id()}"/></c:url>
<ui:layout>
    <a class="back-link" href="${backUrl}"><ui:icon name="arrow-left"/>Detail pelanggan</a>
    <div class="page-intro detail-intro">
        <div><h1>Tambah kendaraan</h1><p>Daftarkan kendaraan milik <c:out value="${customer.name()}"/>.</p></div>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <section class="panel form-panel" aria-labelledby="form-heading">
        <div class="panel-heading">
            <div><h2 id="form-heading">Identitas kendaraan</h2><p>Pemilik <c:out value="${customer.id()}"/></p></div>
            <span class="panel-heading-icon"><ui:icon name="car-front"/></span>
        </div>
        <form method="post" action="<c:url value='/pelanggan/kendaraan/tambah'/>" data-vehicle-form>
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="id" value="${customer.id()}">
            <div class="form-fields form-grid">
                <div>
                    <label for="jenis" class="form-label">Jenis kendaraan</label>
                    <select name="jenis" id="jenis" class="form-select" required>
                        <option value="motor" ${param.jenis eq 'mobil' ? '' : 'selected'}>Sepeda motor</option>
                        <option value="mobil" ${param.jenis eq 'mobil' ? 'selected' : ''}>Mobil</option>
                    </select>
                </div>
                <div>
                    <label for="plat" class="form-label">Nomor polisi</label>
                    <input type="text" class="form-control" name="plat" id="plat" placeholder="B 1234 ABC" autocomplete="off" autocapitalize="characters" value="${fn:escapeXml(param.plat)}" required>
                </div>
                <div>
                    <label for="merek" class="form-label">Merek</label>
                    <input type="text" class="form-control" name="merek" id="merek" value="${fn:escapeXml(param.merek)}" required>
                </div>
                <div>
                    <label for="model" class="form-label">Model</label>
                    <input type="text" class="form-control" name="model" id="model" value="${fn:escapeXml(param.model)}" required>
                </div>
                <div>
                    <label for="tahun" class="form-label">Tahun pembuatan</label>
                    <input type="number" class="form-control" name="tahun" id="tahun" min="1" max="${currentYear}" value="${fn:escapeXml(param.tahun)}" required>
                </div>
                <div data-specification="motor">
                    <label for="kapasitas" class="form-label">Kapasitas mesin (cc)</label>
                    <input type="number" class="form-control" name="kapasitas" id="kapasitas" min="1" value="${fn:escapeXml(param.kapasitas)}">
                </div>
                <div data-specification="mobil">
                    <label for="kursi" class="form-label">Jumlah kursi</label>
                    <input type="number" class="form-control" name="kursi" id="kursi" min="1" value="${fn:escapeXml(param.kursi)}">
                </div>
                <noscript><p class="field-help">Isi kapasitas mesin untuk sepeda motor atau jumlah kursi untuk mobil.</p></noscript>
            </div>
            <div class="form-footer">
                <a class="btn btn-outline-secondary" href="${backUrl}">Batal</a>
                <button class="btn btn-primary" type="submit">Simpan kendaraan</button>
            </div>
        </form>
    </section>
</ui:layout>
