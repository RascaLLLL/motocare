<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="percent" value="${param.diskon eq 'percent'}"/>
<ui:layout>
    <a class="back-link" href="<c:url value='/invoice'/>"><ui:icon name="arrow-left"/>Biaya &amp; Invoice</a>
    <div class="page-intro detail-intro">
        <div>
            <h1>Estimasi biaya</h1>
            <p><c:out value="${order.id()}"/> · <c:out value="${order.plate()}"/> · <c:out value="${order.customerName()}"/></p>
        </div>
        <c:url value="/layanan/order" var="orderUrl"><c:param name="id" value="${order.id()}"/></c:url>
        <a class="btn btn-outline-secondary" href="${orderUrl}"><ui:icon name="clipboard-list"/>Lihat order</a>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <c:choose>
        <c:when test="${not empty order.invoiceId()}">
            <section class="panel module-panel">
                <span class="empty-icon"><ui:icon name="receipt-text"/></span><h2>Invoice sudah terbit</h2><p>Rincian tagihan tersimpan pada invoice <c:out value="${order.invoiceId()}"/>.</p>
                <c:url value="/invoice/detail" var="issuedUrl"><c:param name="id" value="${order.invoiceId()}"/></c:url>
                <a class="btn btn-primary" href="${issuedUrl}">Lihat invoice<ui:icon name="arrow-right"/></a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="ops-grid">
                <section class="panel" aria-labelledby="estimate-services">
                    <div class="panel-heading">
                        <div>
                            <h2 id="estimate-services">Rincian layanan</h2>
                            <p>Mengikuti tarif katalog saat estimasi dihitung.</p>
                        </div>
                        <ui:order-status status="${order.status()}"/>
                    </div>
                    <ui:charge-lines items="${order.services()}"/>
                </section>
                <section class="panel" aria-labelledby="estimate-payment">
                    <div class="panel-heading">
                        <div>
                            <h2 id="estimate-payment">Ringkasan biaya</h2>
                            <p>Pilih kebijakan diskon, lalu hitung ulang.</p>
                        </div>
                        <span class="panel-heading-icon"><ui:icon name="receipt-text"/></span>
                    </div>
                    <form class="estimate-form" method="post" action="<c:url value='/invoice/estimasi'/>" data-discount-form>
                        <ui:form-token/><input type="hidden" name="id" value="${order.id()}">
                        <div class="form-fields">
                            <div>
                                <label class="form-label" for="discount-policy">Kebijakan diskon</label>
                                <select class="form-select" name="diskon" id="discount-policy">
                                    <option value="none" ${percent ? '' : 'selected'}>Tanpa diskon</option>
                                    <option value="percent" ${percent ? 'selected' : ''}>Diskon persentase</option>
                                </select>
                            </div>
                            <div data-discount-percent>
                                <label class="form-label" for="discount-percent">Persentase diskon</label>
                                <div class="input-group"><input class="form-control" type="number" name="persen" id="discount-percent" min="0" max="100" step="1" value="${fn:escapeXml(param.persen)}" aria-describedby="discount-help"><span class="input-group-text">%</span></div>
                                <p id="discount-help" class="field-help">Masukkan persentase antara 0 dan 100.</p>
                            </div>
                        </div>
                        <c:if test="${not empty estimate}">
                            <ui:billing-totals subtotal="${estimate.subtotal()}" discount="${estimate.discount()}" total="${estimate.total()}"/>
                        </c:if>
                        <div class="estimate-actions">
                            <button type="submit" class="btn btn-outline-secondary w-100">Hitung estimasi</button>
                            <c:choose>
                                <c:when test="${order.status().name() eq 'SELESAI'}"><button class="btn btn-primary w-100" type="submit" formaction="<c:url value='/invoice/terbitkan'/>"><ui:icon name="receipt-text"/>Terbitkan invoice</button></c:when>
                                <c:otherwise>
                                    <p class="field-help">Invoice dapat diterbitkan setelah order selesai.</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </form>
                </section>
            </div>
        </c:otherwise>
    </c:choose>
</ui:layout>
