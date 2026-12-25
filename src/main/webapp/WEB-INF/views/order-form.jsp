<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <a class="back-link" href="<c:url value='/layanan'/>"><ui:icon name="arrow-left"/>Daftar order servis</a>
    <div class="page-intro detail-intro">
        <div>
            <h1>Buat order servis</h1>
            <p>Pilih kendaraan pelanggan aktif, catat keluhannya, dan tambahkan layanan.</p>
        </div>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <c:choose>
        <c:when test="${empty vehicleOptions or empty serviceOptions}">
            <section class="panel module-panel">
                <span class="empty-icon"><ui:icon name="clipboard-list"/></span><h2>Order belum bisa dibuat</h2>
                <c:choose>
                    <c:when test="${empty vehicleOptions}"><p>Daftarkan kendaraan milik pelanggan aktif terlebih dahulu.</p><a class="btn btn-outline-secondary" href="<c:url value='/pelanggan'/>">Buka Pelanggan &amp; Kendaraan</a></c:when>
                    <c:otherwise><p>Tambahkan minimal satu layanan ke katalog.</p><a class="btn btn-outline-secondary" href="<c:url value='/layanan/katalog/tambah'/>">Tambah layanan</a></c:otherwise>
                </c:choose>
            </section>
        </c:when>
        <c:otherwise>
            <form method="post" action="<c:url value='/layanan/order/tambah'/>">
                <ui:form-token/>
                <div class="ops-grid order-form-grid">
                    <section class="panel form-panel">
                        <div class="panel-heading">
                            <div><h2>Informasi order</h2><p>Pemilik diambil dari kendaraan yang dipilih.</p></div>
                            <span class="panel-heading-icon"><ui:icon name="car-front"/></span>
                        </div>
                        <div class="form-fields">
                            <div>
                                <label for="order-vehicle" class="form-label">Kendaraan</label>
                                <select class="form-select" id="order-vehicle" name="plat" required>
                                    <option value="">Pilih kendaraan</option>
                                    <c:forEach var="vehicle" items="${vehicleOptions}">
                                        <option value="${fn:escapeXml(vehicle.plate())}" ${param.plat eq vehicle.plate() ? 'selected' : ''}><c:out value="${vehicle.plate()}"/> · <c:out value="${vehicle.description()}"/> · <c:out value="${vehicle.owner()}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div>
                                <label for="complaint" class="form-label">Keluhan pelanggan</label>
                                <textarea class="form-control" id="complaint" name="keluhan" rows="5" placeholder="Contoh: pedal rem bergetar saat kendaraan melambat." required><c:out value="${param.keluhan}"/></textarea>
                            </div>
                        </div>
                    </section>
                    <fieldset class="panel service-picker">
                        <legend class="visually-hidden">Pilihan layanan</legend>
                        <div class="panel-heading">
                            <div><h2>Pilihan layanan</h2><p>Pilih minimal satu layanan dari katalog.</p></div>
                            <span class="panel-heading-icon"><ui:icon name="clipboard-list"/></span>
                        </div>
                        <div class="service-options">
                            <c:forEach var="item" items="${serviceOptions}" varStatus="loop">
                                <label class="service-option" for="service-${loop.index}">
                                    <input class="form-check-input" type="checkbox" id="service-${loop.index}" name="layanan" value="${fn:escapeXml(item.code())}" ${selectedServices.contains(item.code()) ? 'checked' : ''}>
                                    <span><strong><c:out value="${item.name()}"/></strong><small><c:out value="${item.description()}"/></small></span>
                                    <ui:rupiah amount="${item.price()}"/>
                                </label>
                            </c:forEach>
                        </div>
                    </fieldset>
                    <div class="order-form-actions">
                        <a class="btn btn-outline-secondary" href="<c:url value='/layanan'/>">Batal</a>
                        <button class="btn btn-primary" type="submit">Simpan order</button>
                    </div>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</ui:layout>
