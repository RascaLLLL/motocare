<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="icon" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="value" required="true" %>
<%@ attribute name="note" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<div class="stat">
    <dt><span class="stat-icon"><ui:icon name="${icon}"/></span><c:out value="${label}"/></dt>
    <dd class="stat-value tabular"><c:out value="${value}"/></dd>
    <dd class="stat-note"><c:out value="${note}"/></dd>
</div>
