<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <div class="page-intro">
        <div>
            <h1>Biaya &amp; Invoice</h1>
            <p>Hitung estimasi biaya, beri diskon, dan terbitkan tagihan untuk order yang selesai.</p>
        </div>
    </div>
    <ui:demo-banner/>
    <div class="billing-grid">
        <section class="panel" aria-labelledby="estimate-heading">
            <div class="panel-heading">
                <div>
                    <h2 id="estimate-heading">Estimasi biaya</h2>
                    <p>Pilih order untuk melihat tarif layanan dan menghitung diskon.</p>
                </div>
                <span class="panel-heading-icon"><ui:icon name="receipt-text"/></span>
            </div>
            <c:choose>
                <c:when test="${empty estimateOrders}">
                    <p class="panel-note">Semua order sudah memiliki invoice atau belum ada order terdaftar.</p>
                    <div class="panel-body"><a class="btn btn-outline-secondary" href="<c:url value='/layanan'/>">Buka order servis</a></div>
                </c:when>
                <c:otherwise>
                    <form class="order-panel-form" method="get" action="<c:url value='/invoice/estimasi'/>">
                        <label class="form-label" for="estimate-order">Order servis</label>
                        <div class="form-inline-actions">
                            <select class="form-select" id="estimate-order" name="id" required>
                                <option value="">Pilih order</option>
                                <c:forEach var="order" items="${estimateOrders}">
                                    <option value="${order.id()}"><c:out value="${order.id()}"/> · <c:out value="${order.plate()}"/> · ${order.status().deskripsi}</option>
                                </c:forEach>
                            </select>
                            <button type="submit" class="btn btn-primary">Buka estimasi<ui:icon name="arrow-right"/></button>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="panel" aria-labelledby="ready-heading">
            <div class="panel-heading">
                <div>
                    <h2 id="ready-heading">Siap ditagihkan</h2>
                    <p>${fn:length(readyOrders)} order selesai menunggu invoice</p>
                </div>
                <span class="panel-heading-icon"><ui:icon name="circle-check"/></span>
            </div>
            <c:choose>
                <c:when test="${empty readyOrders}">
                    <p class="panel-note">Belum ada order selesai yang menunggu invoice.</p>
                </c:when>
                <c:otherwise><ul class="linked-orders"><c:forEach var="order" items="${readyOrders}">
                    <c:url value="/invoice/estimasi" var="estimateUrl"><c:param name="id" value="${order.id()}"/></c:url>
                    <li><a href="${estimateUrl}"><span><strong><c:out value="${order.id()}"/></strong><small><c:out value="${order.plate()}"/> · <c:out value="${order.customerName()}"/></small></span><ui:icon name="arrow-up-right"/></a></li>
                </c:forEach></ul></c:otherwise>
            </c:choose>
        </section>
    </div>
    <section class="panel billing-invoices" aria-labelledby="issued-heading">
        <div class="panel-heading">
            <div><h2 id="issued-heading">Invoice terbit</h2><p>${fn:length(invoices)} tagihan diterbitkan</p></div>
        </div>
        <c:choose>
            <c:when test="${empty invoices}">
                <div class="empty-state"><span class="empty-icon"><ui:icon name="receipt-text"/></span><h3>Belum ada invoice</h3><p>Invoice muncul setelah diterbitkan dari order yang selesai.</p></div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive" tabindex="0" role="region" aria-label="Tabel invoice terbit">
                    <table class="table ops-table invoice-list">
                        <thead>
                            <tr>
                                <th scope="col">Invoice</th>
                                <th scope="col">Pelanggan</th>
                                <th scope="col" class="mobile-omit">Nomor polisi</th>
                                <th scope="col">Total tagihan</th>
                                <th scope="col" class="mobile-omit"><span class="visually-hidden">Detail</span></th>
                            </tr>
                        </thead>
                        <tbody><c:forEach var="invoice" items="${invoices}">
                            <c:url value="/invoice/detail" var="detailUrl"><c:param name="id" value="${invoice.id()}"/></c:url>
                            <tr><th scope="row"><a class="row-primary" href="${detailUrl}"><c:out value="${invoice.id()}"/></a><small class="row-secondary"><c:out value="${invoice.createdAt()}"/></small></th>
                                <td><c:out value="${invoice.customerName()}"/></td>
                                <td class="tabular mobile-omit"><c:out value="${invoice.plate()}"/></td>
                                <td><ui:rupiah amount="${invoice.total()}"/></td>
                                <td class="row-action mobile-omit"><a href="${detailUrl}" class="detail-link" aria-label="Lihat invoice ${invoice.id()}"><ui:icon name="arrow-up-right"/></a></td></tr>
                        </c:forEach></tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</ui:layout>
