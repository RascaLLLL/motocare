<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:url value="/pelanggan/detail" var="backUrl"><c:param name="id" value="${customer.id()}"/></c:url>
<ui:layout>
    <a class="back-link" href="${backUrl}"><ui:icon name="arrow-left"/>Detail pelanggan</a>
    <div class="page-intro detail-intro">
        <div><h1>Nonaktifkan pelanggan</h1><p>Tinjau perubahan status pelanggan sebelum melanjutkan.</p></div>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <section class="panel form-panel" aria-labelledby="confirm-heading">
        <div class="panel-heading">
            <div>
                <h2 id="confirm-heading"><c:out value="${customer.name()}"/></h2>
                <p><c:out value="${customer.id()}"/></p>
            </div>
            <span class="panel-heading-icon"><ui:icon name="user-round-x"/></span>
        </div>
        <p class="confirm-copy">Profil dan kendaraan yang sudah terdaftar tetap dapat dilihat. Pendaftaran kendaraan baru akan dinonaktifkan.</p>
        <form method="post" action="<c:url value='/pelanggan/nonaktifkan'/>">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="id" value="${customer.id()}">
            <div class="form-footer">
                <a class="btn btn-outline-secondary" href="${backUrl}">Batal</a>
                <button class="btn btn-danger" type="submit">Nonaktifkan pelanggan</button>
            </div>
        </form>
    </section>
</ui:layout>
