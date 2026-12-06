<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<header class="topbar">
    <div class="topbar-inner">
        <div class="topbar-path">
            <button type="button" class="mobile-toggle btn" data-menu-toggle aria-controls="sidebar" aria-expanded="false" aria-label="Buka navigasi" hidden>
                <ui:icon name="menu"/>
            </button>
            <span class="topbar-root">MotoCare</span>
            <ui:icon name="chevron-right"/>
            <span class="topbar-page"><c:out value="${pageTitle}"/></span>
        </div>
        <div class="operator">
            <span class="operator-avatar"><ui:icon name="user-round"/></span>
            <span class="operator-label">Petugas bengkel</span>
        </div>
    </div>
</header>
