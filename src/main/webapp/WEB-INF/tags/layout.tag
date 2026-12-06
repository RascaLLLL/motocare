<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="id">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="theme-color" content="#F5F7FB">
    <title><c:out value="${pageTitle}"/> · MotoCare</title>
    <link rel="icon" href="<c:url value='/assets/icons/motocare.svg'/>">
    <link rel="stylesheet" href="<c:url value='/webjars/bootstrap/5.3.8/css/bootstrap.min.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/motocare.css'/>">
    <script src="<c:url value='/assets/js/motocare.js'/>" defer></script>
</head>
<body>
    <a class="skip-link" href="#isi">Lewati ke konten</a>
    <div class="app-shell">
        <ui:sidebar/>
        <div class="workspace">
            <ui:header/>
            <main class="workspace-content" id="isi" tabindex="-1">
                <jsp:doBody/>
            </main>
        </div>
    </div>
</body>
</html>
