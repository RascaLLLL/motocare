<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="subtotal" type="java.lang.Number" required="true" %>
<%@ attribute name="discount" type="java.lang.Number" required="true" %>
<%@ attribute name="total" type="java.lang.Number" required="true" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<dl class="billing-totals">
    <div><dt>Subtotal</dt><dd><ui:rupiah amount="${subtotal}"/></dd></div>
    <div><dt>Diskon</dt><dd>${discount gt 0 ? '−' : ''}<ui:rupiah amount="${discount}"/></dd></div>
    <div class="billing-total"><dt>Total</dt><dd><ui:rupiah amount="${total}"/></dd></div>
</dl>
