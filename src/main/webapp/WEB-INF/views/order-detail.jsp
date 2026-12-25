<%@ page pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="state" value="${order.status().name()}"/>
<c:set var="fromHistory" value="${param.dari eq 'riwayat'}"/>
<ui:layout>
    <a class="back-link" href="<c:url value='${fromHistory ? "/riwayat" : "/layanan"}'/>"><ui:icon name="arrow-left"/>${fromHistory ? 'Riwayat servis' : 'Daftar order servis'}</a>
    <div class="page-intro detail-intro">
        <div>
            <div class="heading-with-status">
                <h1><c:out value="${order.id()}"/></h1>
                <ui:order-status status="${order.status()}"/>
            </div>
            <p>Dibuat <c:out value="${order.createdAt()}"/> WIB</p>
        </div>
        <c:if test="${state ne 'DIBATALKAN'}">
            <c:url value="${empty order.invoiceId() ? '/invoice/estimasi' : '/invoice/detail'}" var="billingUrl"><c:param name="id" value="${empty order.invoiceId() ? order.id() : order.invoiceId()}"/></c:url>
            <a class="btn btn-outline-secondary" href="${billingUrl}"><ui:icon name="receipt-text"/>${empty order.invoiceId() ? 'Lihat estimasi' : 'Lihat invoice'}</a>
        </c:if>
    </div>
    <ui:demo-banner/>
    <ui:feedback/>
    <div class="ops-grid">
        <div class="ops-stack">
            <section class="panel" aria-labelledby="order-vehicle-heading">
                <div class="panel-heading">
                    <div><h2 id="order-vehicle-heading">Kendaraan &amp; keluhan</h2></div>
                    <span class="panel-heading-icon"><ui:icon name="car-front"/></span>
                </div>
                <dl class="order-facts">
                    <div>
                        <dt>Nomor polisi</dt>
                        <dd><span class="plate"><c:out value="${order.plate()}"/></span></dd>
                    </div>
                    <div><dt>Kendaraan</dt><dd><c:out value="${order.vehicle()}"/></dd></div>
                    <div>
                        <dt>Pelanggan</dt>
                        <dd><c:url value="/pelanggan/detail" var="customerUrl"><c:param name="id" value="${order.customerId()}"/></c:url><a class="text-link" href="${customerUrl}"><c:out value="${order.customerName()}"/></a></dd>
                    </div>
                </dl>
                <div class="complaint-block">
                    <h3>Keluhan pelanggan</h3>
                    <p><c:out value="${order.complaint()}"/></p>
                </div>
            </section>
            <section class="panel" aria-labelledby="service-lines-heading">
                <div class="panel-heading">
                    <div>
                        <h2 id="service-lines-heading">Layanan dalam order</h2>
                        <p>${fn:length(order.services())} layanan dipilih</p>
                    </div>
                </div>
                <ui:charge-lines items="${order.services()}"/>
                <c:if test="${state eq 'MENUNGGU'}">
                    <c:choose>
                        <c:when test="${empty serviceOptions}">
                            <p class="order-panel-note">Semua layanan katalog sudah ditambahkan.</p>
                        </c:when>
                        <c:otherwise>
                            <form class="order-panel-form" method="post" action="<c:url value='/layanan/order/layanan'/>">
                                <ui:form-token/><input type="hidden" name="id" value="${order.id()}">
                                <label class="form-label" for="additional-service">Layanan tambahan</label>
                                <div class="form-inline-actions">
                                    <select class="form-select" name="layanan" id="additional-service" required>
                                        <option value="">Pilih layanan</option>
                                        <c:forEach var="item" items="${serviceOptions}">
                                            <option value="${fn:escapeXml(item.code())}"><c:out value="${item.name()}"/></option>
                                        </c:forEach>
                                    </select>
                                    <button type="submit" class="btn btn-outline-secondary">Tambah layanan</button>
                                </div>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </c:if>
            </section>
        </div>
        <aside class="ops-stack">
            <section class="panel" aria-labelledby="order-status-heading">
                <div class="panel-heading">
                    <div>
                        <h2 id="order-status-heading">Pengerjaan</h2>
                        <p>Perbarui status sesuai kondisi di bengkel.</p>
                    </div>
                    <span class="panel-heading-icon"><ui:icon name="clipboard-list"/></span>
                </div>
                <div class="panel-body">
                    <c:choose>
                        <c:when test="${state eq 'DIBATALKAN'}">
                            <p class="workflow-note">Order dibatalkan sebelum pengerjaan dimulai.</p>
                        </c:when>
                        <c:otherwise><ol class="workflow-steps" aria-label="Tahapan pengerjaan">
                            <li class="${state eq 'MENUNGGU' ? 'current' : 'complete'}" ${state eq 'MENUNGGU' ? 'aria-current="step"' : ''}>Menunggu</li>
                            <li class="${state eq 'DIPROSES' ? 'current' : (state eq 'SELESAI' ? 'complete' : '')}" ${state eq 'DIPROSES' ? 'aria-current="step"' : ''}>Diproses</li>
                            <li class="${state eq 'SELESAI' ? 'current' : ''}" ${state eq 'SELESAI' ? 'aria-current="step"' : ''}>Selesai</li>
                        </ol></c:otherwise>
                    </c:choose>
                    <c:choose>
                        <c:when test="${state eq 'MENUNGGU' or state eq 'DIPROSES'}">
                            <form method="post" action="<c:url value='/layanan/order/status'/>">
                                <ui:form-token/><input type="hidden" name="id" value="${order.id()}">
                                <input type="hidden" name="status" value="${state eq 'MENUNGGU' ? 'DIPROSES' : 'SELESAI'}">
                                <button type="submit" class="btn btn-primary w-100" ${state eq 'MENUNGGU' and empty order.mechanicId() ? 'disabled' : ''}>${state eq 'MENUNGGU' ? 'Mulai pengerjaan' : 'Tandai selesai'}</button>
                                <c:if test="${state eq 'MENUNGGU' and empty order.mechanicId()}">
                                    <p class="field-help">Tetapkan mekanik untuk memulai pengerjaan.</p>
                                </c:if>
                            </form>
                        </c:when>
                        <c:when test="${state eq 'SELESAI'}">
                            <p class="workflow-note">${empty order.invoiceId() ? 'Order siap ditagihkan melalui menu Biaya & Invoice.' : 'Invoice order ini sudah diterbitkan.'}</p>
                        </c:when>
                    </c:choose>
                    <c:if test="${state eq 'MENUNGGU'}">
                        <details class="cancel-order"><summary>Batalkan order</summary>
                            <p>Order yang dibatalkan akan tetap tercatat di riwayat.</p>
                            <form method="post" action="<c:url value='/layanan/order/status'/>">
                                <ui:form-token/>
                                <input type="hidden" name="id" value="${order.id()}">
                                <input type="hidden" name="status" value="DIBATALKAN">
                                <button type="submit" class="btn btn-danger btn-small">Ya, batalkan order</button>
                            </form>
                        </details>
                    </c:if>
                </div>
            </section>
            <section class="panel" aria-labelledby="assigned-mechanic-heading">
                <div class="panel-heading">
                    <div>
                        <h2 id="assigned-mechanic-heading">Mekanik</h2>
                        <p><c:out value="${empty order.mechanicName() ? 'Belum ditetapkan' : order.mechanicName()}"/></p>
                    </div>
                    <span class="panel-heading-icon"><ui:icon name="wrench"/></span>
                </div>
                <c:if test="${not empty order.mechanicSpecialty()}">
                    <p class="panel-note"><c:out value="${order.mechanicSpecialty()}"/></p>
                </c:if>
                <c:if test="${state eq 'MENUNGGU'}">
                    <c:choose>
                        <c:when test="${empty mechanics}">
                            <p class="panel-note"><a class="text-link" href="<c:url value='/layanan/mekanik/tambah'/>">Daftarkan mekanik</a> untuk melanjutkan.</p>
                        </c:when>
                        <c:otherwise>
                            <form class="order-panel-form" method="post" action="<c:url value='/layanan/order/mekanik'/>">
                                <ui:form-token/><input type="hidden" name="id" value="${order.id()}">
                                <label for="mechanic-select" class="form-label">Pilih mekanik</label>
                                <select class="form-select" id="mechanic-select" name="mekanik" required>
                                    <option value="">Pilih mekanik</option>
                                    <c:forEach var="mechanic" items="${mechanics}">
                                        <option value="${mechanic.id}" ${order.mechanicId() eq mechanic.id ? 'selected' : ''}><c:out value="${mechanic.name}"/></option>
                                    </c:forEach>
                                </select>
                                <button class="btn btn-outline-secondary w-100 mt-2" type="submit">Tetapkan mekanik</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </c:if>
            </section>
        </aside>
    </div>
</ui:layout>
