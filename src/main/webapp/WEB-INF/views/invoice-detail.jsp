<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="fromHistory" value="${param.dari eq 'riwayat'}"/>
<ui:layout>
    <a class="back-link invoice-navigation" href="<c:url value='${fromHistory ? "/riwayat" : "/invoice"}'/>"><ui:icon name="arrow-left"/>${fromHistory ? 'Riwayat servis' : 'Biaya & Invoice'}</a>
    <div class="page-intro detail-intro invoice-navigation">
        <div><h1>Detail invoice</h1><p>Tinjau rincian tagihan atau cetak salinannya.</p></div>
        <button type="button" class="btn btn-primary" data-print-invoice hidden><ui:icon name="printer"/>Cetak invoice</button>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <article class="panel invoice-sheet" aria-labelledby="invoice-number">
        <header class="invoice-sheet-header">
            <div class="invoice-brand">
                <span class="brand-mark"><ui:icon name="wrench"/></span>
                <div><strong>MotoCare</strong><span>Tagihan servis${applicationScope.storageMode eq 'database' ? '' : ' · Data demo'}</span></div>
            </div>
            <div class="invoice-reference"><h2 id="invoice-number"><c:out value="${invoice.id()}"/></h2><span>Diterbitkan <c:out value="${invoice.createdAt()}"/> WIB</span></div>
        </header>
        <dl class="order-facts invoice-facts">
            <div><dt>Pelanggan</dt><dd><c:out value="${invoice.customerName()}"/></dd></div>
            <div><dt>Nomor polisi</dt><dd><span class="plate"><c:out value="${invoice.plate()}"/></span></dd></div>
            <div>
                <dt>Order servis</dt>
                <dd><c:url value="/layanan/order" var="orderUrl"><c:param name="id" value="${invoice.orderId()}"/></c:url><a class="text-link" href="${orderUrl}"><c:out value="${invoice.orderId()}"/></a></dd>
            </div>
        </dl>
        <ui:charge-lines items="${invoice.services()}"/>
        <ui:billing-totals subtotal="${invoice.subtotal()}" discount="${invoice.discount()}" total="${invoice.total()}"/>
    </article>
</ui:layout>
