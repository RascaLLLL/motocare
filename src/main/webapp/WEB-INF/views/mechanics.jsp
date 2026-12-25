<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<ui:layout>
    <div class="page-intro"><div><h1>Mekanik</h1><p>Lihat kontak dan keahlian mekanik sebelum menetapkan penanggung jawab order.</p></div>
        <a class="btn btn-primary" href="<c:url value='/layanan/mekanik/tambah'/>"><ui:icon name="plus"/>Tambah mekanik</a>
    </div>
    <ui:demo-banner/>
    <ui:workshop-tabs/>
    <ui:feedback/>
    <c:choose>
        <c:when test="${empty mechanics}">
            <section class="panel module-panel"><span class="empty-icon"><ui:icon name="wrench"/></span><h2>Belum ada mekanik terdaftar</h2><p>Daftarkan mekanik untuk memulai penugasan order.</p></section>
        </c:when>
        <c:otherwise>
            <section class="mechanic-grid" aria-label="Daftar mekanik">
                <c:forEach var="mechanic" items="${mechanics}">
                    <article class="panel mechanic-card">
                        <div class="panel-heading">
                            <div><h2><c:out value="${mechanic.name}"/></h2><p><c:out value="${mechanic.id}"/></p></div>
                            <span class="panel-heading-icon"><ui:icon name="wrench"/></span>
                        </div>
                        <dl class="info-list"><div><dt>Keahlian</dt><dd><c:out value="${mechanic.specialty}"/></dd></div>
                            <div>
                                <dt>Telepon</dt>
                                <dd><a class="text-link tabular" href="tel:${mechanic.phone}"><c:out value="${mechanic.phone}"/></a></dd>
                            </div>
                        </dl>
                    </article>
                </c:forEach>
            </section>
        </c:otherwise>
    </c:choose>
</ui:layout>
