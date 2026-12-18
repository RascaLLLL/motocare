<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:choose>
    <c:when test="${applicationScope.storageMode eq 'database'}">
        <div class="demo-banner demo-banner-database">
            <span class="demo-icon"><ui:icon name="circle-check"/></span>
            <p><strong>Tersambung ke MySQL.</strong> Setiap perubahan langsung disimpan ke database dan tetap tersedia setelah aplikasi dimulai ulang.</p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="demo-banner">
            <span class="demo-icon"><ui:icon name="info"/></span>
            <p><strong>Data demo.</strong> Perubahan hanya disimpan di memori dan akan hilang saat aplikasi dimulai ulang.
                <c:if test="${not empty applicationScope.storageMessage}">MySQL belum dipakai: <c:out value="${applicationScope.storageMessage}"/></c:if></p>
        </div>
    </c:otherwise>
</c:choose>
