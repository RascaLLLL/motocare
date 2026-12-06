<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="amount" type="java.lang.Number" required="true" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="id_ID"/>
<span class="money">Rp<fmt:formatNumber value="${amount}" type="number" maxFractionDigits="0"/></span>
