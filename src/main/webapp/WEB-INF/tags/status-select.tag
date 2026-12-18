<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<label class="form-label" for="order-status-filter">Status order</label>
<select class="form-select" id="order-status-filter" name="status">
    <option value="">Semua status</option>
    <c:forEach var="option" items="${statuses}">
        <option value="${option.name()}" ${statusQuery eq option.name() ? 'selected' : ''}>${option.deskripsi}</option>
    </c:forEach>
</select>
