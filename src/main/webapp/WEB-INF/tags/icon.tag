<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="name" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<svg class="icon" aria-hidden="true" focusable="false" viewBox="0 0 24 24">
    <use href="<c:url value='/assets/icons/lucide.svg'/>#${name}"></use>
</svg>
