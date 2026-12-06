<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="active" type="java.lang.Boolean" required="true" %>
<span class="status-pill${active ? ' status-active' : ' status-inactive'}">${active ? 'Aktif' : 'Nonaktif'}</span>
