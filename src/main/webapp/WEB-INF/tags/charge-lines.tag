<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="items" type="java.util.List" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<div class="table-responsive" tabindex="0" role="region" aria-label="Rincian tarif layanan">
    <table class="table ops-table charge-table">
        <thead><tr><th scope="col">Layanan</th><th scope="col" class="text-end">Tarif</th></tr></thead>
        <tbody><c:forEach var="item" items="${items}">
            <tr>
                <th scope="row"><strong class="row-key"><c:out value="${item.name()}"/></strong><small class="row-secondary"><c:out value="${item.code()}"/></small></th>
                <td class="text-end"><ui:rupiah amount="${item.price()}"/></td>
            </tr>
        </c:forEach></tbody>
    </table>
</div>
