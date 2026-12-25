<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <div class="page-intro">
        <div>
            <div class="page-date"><ui:icon name="calendar-days"/><c:out value="${today}"/></div>
            <h1>Overview</h1>
            <p>Ringkasan pelanggan dan kendaraan terdaftar di bengkel.</p>
        </div>
        <a class="btn btn-primary" href="<c:url value='/pelanggan/tambah'/>"><ui:icon name="plus"/>Tambah pelanggan</a>
    </div>

    <ui:demo-banner/>

    <section class="stats-band" aria-label="Ringkasan data bengkel">
        <dl>
            <ui:stat icon="users-round" label="Total pelanggan" value="${overview.customerCount()}" note="Semua pelanggan terdaftar"/>
            <ui:stat icon="user-round-check" label="Pelanggan aktif" value="${overview.activeCount()}" note="Dapat mendaftarkan kendaraan"/>
            <ui:stat icon="car-front" label="Total kendaraan" value="${overview.vehicleCount()}" note="Mobil dan sepeda motor"/>
            <ui:stat icon="user-round-x" label="Pelanggan nonaktif" value="${overview.customerCount() - overview.activeCount()}" note="Data pelanggan tetap tersedia"/>
        </dl>
    </section>

    <div class="dashboard-grid">
        <section class="panel" aria-labelledby="recent-heading">
            <div class="panel-heading">
                <div><h2 id="recent-heading">Pelanggan terbaru</h2><p>Berdasarkan urutan pendaftaran</p></div>
                <a class="btn btn-outline-secondary btn-small panel-link" href="<c:url value='/pelanggan'/>">Lihat semua<ui:icon name="arrow-right"/></a>
            </div>
            <c:choose>
                <c:when test="${empty overview.recentCustomers()}">
                    <p class="empty-state">Belum ada pelanggan terdaftar.</p>
                </c:when>
                <c:otherwise><ui:customer-table items="${overview.recentCustomers()}" showPhone="false"/></c:otherwise>
            </c:choose>
        </section>

        <section class="panel fleet-panel" aria-labelledby="fleet-heading">
            <div class="panel-heading">
                <div><h2 id="fleet-heading">Komposisi kendaraan</h2><p>Per jenis kendaraan terdaftar</p></div>
                <span class="panel-heading-icon"><ui:icon name="car-front"/></span>
            </div>
            <div class="fleet-visual">
                <c:set var="motorShare" value="${overview.vehicleCount() eq 0 ? 0 : 100 * overview.motorcycleCount() / overview.vehicleCount()}"/>
                <div class="fleet-chart${overview.vehicleCount() eq 0 ? ' fleet-empty' : ''}" style="--motor-share: ${motorShare}%" aria-label="${overview.vehicleCount()} kendaraan terdaftar" role="img">
                    <div class="fleet-chart-center"><strong class="tabular">${overview.vehicleCount()}</strong><span>Kendaraan</span></div>
                </div>
            </div>
            <dl class="fleet-legend">
                <div>
                    <dt><span class="legend-icon legend-motor"><ui:icon name="motorbike"/></span>Sepeda motor</dt>
                    <dd class="tabular">${overview.motorcycleCount()}</dd>
                </div>
                <div>
                    <dt><span class="legend-icon legend-car"><ui:icon name="car-front"/></span>Mobil</dt>
                    <dd class="tabular">${overview.carCount()}</dd>
                </div>
            </dl>
        </section>
    </div>
    <section class="panel overview-orders" aria-labelledby="recent-order-heading">
        <div class="panel-heading">
            <div>
                <h2 id="recent-order-heading">Aktivitas servis</h2>
                <p>${orderCounts.waiting()} menunggu · ${orderCounts.processing()} diproses · ${orderCounts.finished()} selesai</p>
            </div>
            <a class="btn btn-outline-secondary btn-small panel-link" href="<c:url value='/layanan'/>">Lihat order<ui:icon name="arrow-right"/></a>
        </div>
        <c:choose>
            <c:when test="${empty recentOrders}"><p class="empty-state">Belum ada order servis.</p></c:when>
            <c:otherwise><ui:order-table rows="${recentOrders}" history="false"/></c:otherwise>
        </c:choose>
    </section>
</ui:layout>
