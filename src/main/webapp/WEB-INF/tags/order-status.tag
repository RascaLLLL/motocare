<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="status" type="motocare.model.OrderStatus" required="true" %>
<span class="status-pill order-${status.name()}">${status.deskripsi}</span>
