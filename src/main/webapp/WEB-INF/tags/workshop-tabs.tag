<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<nav class="module-tabs" aria-label="Bagian layanan dan order servis">
    <a href="<c:url value='/layanan'/>" ${moduleTab eq 'order' ? 'aria-current="page"' : ''}><ui:icon name="clipboard-list"/>Order servis</a>
    <a href="<c:url value='/layanan/katalog'/>" ${moduleTab eq 'catalog' ? 'aria-current="page"' : ''}><ui:icon name="receipt-text"/>Katalog layanan</a>
    <a href="<c:url value='/layanan/mekanik'/>" ${moduleTab eq 'mechanics' ? 'aria-current="page"' : ''}><ui:icon name="wrench"/>Mekanik</a>
</nav>
