<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="href" required="true" %>
<%@ attribute name="icon" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="current" value="${requestScope.section eq href}"/>
<a class="nav-link${current ? ' is-current' : ''}" href="<c:url value='${href}'/>" ${current ? 'aria-current="page"' : ''}>
    <ui:icon name="${icon}"/>
    <span><c:out value="${label}"/></span>
</a>
