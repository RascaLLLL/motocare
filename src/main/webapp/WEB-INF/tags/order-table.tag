<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="rows" type="java.util.List" required="true" %>
<%@ attribute name="history" type="java.lang.Boolean" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<div class="table-responsive" tabindex="0" role="region" aria-label="Tabel order servis">
    <table class="table ops-table order-table${history ? ' history-table' : ''}">
        <thead>
            <tr>
                <th scope="col">Order</th>
                <th scope="col">Kendaraan</th>
                <th scope="col" class="mobile-omit">${history ? 'Layanan' : 'Mekanik'}</th>
                <th scope="col">Status</th>
                <c:if test="${history}"><th scope="col" class="mobile-omit">Invoice</th></c:if>
                <th scope="col" class="mobile-omit"><span class="visually-hidden">Detail</span></th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="row" items="${rows}">
                <c:url value="/layanan/order" var="detailUrl">
                    <c:param name="id" value="${row.id()}"/>
                    <c:if test="${history}"><c:param name="dari" value="riwayat"/></c:if>
                </c:url>
                <c:if test="${history and not empty row.invoiceId()}">
                    <c:url value="/invoice/detail" var="invoiceUrl"><c:param name="id" value="${row.invoiceId()}"/><c:param name="dari" value="riwayat"/></c:url>
                </c:if>
                <tr>
                    <th scope="row">
                        <a class="row-primary" href="${fn:escapeXml(detailUrl)}"><c:out value="${row.id()}"/></a><small class="row-secondary"><c:out value="${row.createdAt()}"/></small>
                        <c:if test="${history and not empty row.invoiceId()}"><a class="mobile-only row-secondary text-link" href="${fn:escapeXml(invoiceUrl)}"><c:out value="${row.invoiceId()}"/></a></c:if>
                    </th>
                    <td><strong class="row-key"><c:out value="${row.plate()}"/></strong><small class="row-secondary"><c:out value="${row.customerName()}"/></small></td>
                    <c:choose>
                        <c:when test="${history}">
                            <td class="mobile-omit"><c:forEach var="item" items="${row.services()}" varStatus="position"><c:if test="${not position.first}">, </c:if><c:out value="${item.name()}"/></c:forEach><small class="row-secondary"><c:out value="${empty row.mechanicName() ? 'Mekanik belum ditetapkan' : row.mechanicName()}"/></small></td>
                        </c:when>
                        <c:otherwise>
                            <td class="mobile-omit"><c:out value="${empty row.mechanicName() ? 'Belum ditetapkan' : row.mechanicName()}"/></td>
                        </c:otherwise>
                    </c:choose>
                    <td><ui:order-status status="${row.status()}"/></td>
                    <c:if test="${history}">
                        <td class="mobile-omit"><c:choose>
                            <c:when test="${not empty row.invoiceId()}">
                                <a class="row-primary" href="${fn:escapeXml(invoiceUrl)}"><c:out value="${row.invoiceId()}"/></a>
                            </c:when>
                            <c:otherwise><span class="text-muted">${row.status().name() eq 'SELESAI' ? 'Belum terbit' : '—'}</span></c:otherwise>
                        </c:choose></td>
                    </c:if>
                    <td class="row-action mobile-omit"><a href="${fn:escapeXml(detailUrl)}" class="detail-link" aria-label="Lihat order ${row.id()}"><ui:icon name="arrow-up-right"/></a></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
