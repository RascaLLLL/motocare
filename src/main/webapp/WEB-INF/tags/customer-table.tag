<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="items" type="java.util.List" required="true" %>
<%@ attribute name="showPhone" type="java.lang.Boolean" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<div class="table-responsive" tabindex="0" role="region" aria-label="Tabel pelanggan">
    <table class="table customer-table${showPhone ? ' directory-table' : ''}">
        <thead><tr>
            <th scope="col">Pelanggan</th>
            <c:if test="${showPhone}"><th scope="col">Nomor telepon</th></c:if>
            <th scope="col">Kendaraan</th>
            <th scope="col">Status</th>
            <th scope="col"><span class="visually-hidden">Buka detail</span></th>
        </tr></thead>
        <tbody>
            <c:forEach var="row" items="${items}" varStatus="loop">
                <c:url value="/pelanggan/detail" var="detailUrl"><c:param name="id" value="${row.id()}"/></c:url>
                <tr>
                    <th scope="row">
                        <a class="customer-link" href="${detailUrl}">
                            <span class="customer-avatar tone-${loop.index mod 5}" aria-hidden="true"><c:out value="${row.initials()}"/></span>
                            <span class="customer-identity"><strong><c:out value="${row.name()}"/></strong><small><c:out value="${row.id()}"/></small></span>
                        </a>
                    </th>
                    <c:if test="${showPhone}"><td class="tabular"><c:out value="${row.phone()}"/></td></c:if>
                    <td class="tabular">${fn:length(row.vehicles())}</td>
                    <td><ui:customer-status active="${row.active()}"/></td>
                    <td class="row-action"><a href="${detailUrl}" class="detail-link" aria-label="Lihat detail ${fn:escapeXml(row.name())}"><ui:icon name="arrow-up-right"/></a></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
