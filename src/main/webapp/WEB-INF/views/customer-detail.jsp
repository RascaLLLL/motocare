<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <a class="back-link" href="<c:url value='/pelanggan'/>"><ui:icon name="arrow-left"/>Daftar pelanggan</a>
    <div class="page-intro detail-intro">
        <div>
            <h1><c:out value="${customer.name()}"/></h1>
            <p>Kontak dan kendaraan pelanggan <c:out value="${customer.id()}"/>.</p>
        </div>
        <c:url value="/pelanggan/edit" var="editUrl"><c:param name="id" value="${customer.id()}"/></c:url>
        <a class="btn btn-outline-secondary" href="${editUrl}"><ui:icon name="square-pen"/>Edit pelanggan</a>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>

    <div class="dashboard-grid detail-grid">
        <section class="panel profile-panel" aria-labelledby="profile-heading">
            <div class="panel-heading">
                <div><h2 id="profile-heading">Informasi pelanggan</h2><p><c:out value="${customer.role()}"/></p></div>
                <span class="customer-avatar tone-0"><c:out value="${customer.initials()}"/></span>
            </div>
            <dl class="info-list">
                <div><dt>ID pelanggan</dt><dd class="tabular"><c:out value="${customer.id()}"/></dd></div>
                <div>
                    <dt>Nomor telepon</dt>
                    <dd class="tabular"><a class="text-link" href="tel:${fn:escapeXml(customer.phone())}"><c:out value="${customer.phone()}"/></a></dd>
                </div>
                <div><dt>Status</dt><dd><ui:customer-status active="${customer.active()}"/></dd></div>
            </dl>
            <c:if test="${customer.active()}">
                <div class="profile-footer">
                    <c:url value="/pelanggan/nonaktifkan" var="disableUrl"><c:param name="id" value="${customer.id()}"/></c:url>
                    <a class="text-link danger-link" href="${disableUrl}"><ui:icon name="user-round-x"/>Nonaktifkan pelanggan</a>
                </div>
            </c:if>
        </section>

        <section class="panel" aria-labelledby="vehicle-heading">
            <div class="panel-heading">
                <div>
                    <h2 id="vehicle-heading">Daftar kendaraan</h2>
                    <p>${fn:length(customer.vehicles())} kendaraan terdaftar</p>
                </div>
                <c:if test="${customer.active()}">
                    <c:url value="/pelanggan/kendaraan/tambah" var="vehicleUrl"><c:param name="id" value="${customer.id()}"/></c:url>
                    <a class="btn btn-primary btn-small" href="${vehicleUrl}"><ui:icon name="plus"/>Tambah kendaraan</a>
                </c:if>
            </div>
            <c:if test="${not customer.active()}">
                <p class="panel-note">Pelanggan nonaktif tidak dapat mendaftarkan kendaraan baru.</p>
            </c:if>
            <c:choose>
                <c:when test="${empty customer.vehicles()}">
                    <div class="empty-state"><span class="empty-icon"><ui:icon name="car-front"/></span><h3>Belum ada kendaraan</h3><p>Kendaraan yang didaftarkan atas nama pelanggan ini akan tampil di sini.</p></div>
                </c:when>
                <c:otherwise>
                    <ul class="vehicle-list">
                        <c:forEach var="vehicle" items="${customer.vehicles()}">
                            <li>
                                <span class="vehicle-icon"><ui:icon name="${vehicle.motorcycle() ? 'motorbike' : 'car-front'}"/></span>
                                <div class="vehicle-identity">
                                    <strong><c:out value="${vehicle.description()}"/></strong>
                                    <span>${vehicle.motorcycle() ? 'Sepeda motor' : 'Mobil'} · ${vehicle.year()}</span>
                                </div>
                                <span class="plate tabular"><c:out value="${vehicle.plateNumber()}"/></span>
                                <c:if test="${customer.active()}">
                                    <c:url value="/layanan/order/tambah" var="createOrderUrl"><c:param name="plat" value="${vehicle.plateNumber()}"/></c:url>
                                    <a class="btn btn-small btn-outline-secondary" href="${createOrderUrl}">Buat order</a>
                                </c:if>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</ui:layout>
