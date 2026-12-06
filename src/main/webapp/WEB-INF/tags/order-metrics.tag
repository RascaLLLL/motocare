<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="counts" type="java.lang.Object" required="true" %>
<dl class="order-metrics" aria-label="Jumlah order menurut status">
    <div><dt class="order-MENUNGGU">Menunggu</dt><dd class="tabular">${counts.waiting()}</dd></div>
    <div><dt class="order-DIPROSES">Diproses</dt><dd class="tabular">${counts.processing()}</dd></div>
    <div><dt class="order-SELESAI">Selesai</dt><dd class="tabular">${counts.finished()}</dd></div>
    <div><dt class="order-DIBATALKAN">Dibatalkan</dt><dd class="tabular">${counts.cancelled()}</dd></div>
</dl>
