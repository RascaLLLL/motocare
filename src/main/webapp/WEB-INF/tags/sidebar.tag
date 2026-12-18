<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<aside class="sidebar" id="sidebar">
    <a class="brand" href="<c:url value='/overview'/>" aria-label="MotoCare, Overview">
        <span class="brand-mark"><ui:icon name="wrench"/></span>
        <span>Moto<span class="brand-accent">Care</span><small>Manajemen bengkel</small></span>
    </a>
    <nav class="side-nav" aria-label="Navigasi utama">
        <p class="nav-caption">Ruang kerja</p>
        <ui:nav-link href="/overview" icon="layout-dashboard" label="Overview"/>
        <ui:nav-link href="/pelanggan" icon="users-round" label="Pelanggan & Kendaraan"/>
        <ui:nav-link href="/layanan" icon="clipboard-list" label="Layanan & Order Servis"/>
        <ui:nav-link href="/invoice" icon="receipt-text" label="Biaya & Invoice"/>
        <ui:nav-link href="/riwayat" icon="history" label="Riwayat Servis"/>
    </nav>
    <div class="side-footer">
        <span class="side-footer-icon"><ui:icon name="database"/></span>
        <c:choose>
            <c:when test="${applicationScope.storageMode eq 'database'}"><span><strong>MySQL</strong><small>Penyimpanan permanen</small></span></c:when>
            <c:otherwise><span><strong>Mode demo</strong><small>Penyimpanan sementara</small></span></c:otherwise>
        </c:choose>
    </div>
</aside>
