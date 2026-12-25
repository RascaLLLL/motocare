package motocare.controller;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.UUID;

/**
 * Melindungi form dari pengiriman lewat situs lain (CSRF). GET membuat token di session, lalu POST wajib
 * mengirim token yang sama melalui {@code form-token.tag}.
 */
@WebFilter(urlPatterns = {"/pelanggan/*", "/layanan/*", "/invoice/*"})
public class FormTokenFilter implements Filter {
    private static final String TOKEN = "csrfToken";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpResponse.setHeader("Cache-Control", "no-store");
        if ("POST".equals(httpRequest.getMethod())) {
            HttpSession session = httpRequest.getSession(false);
            Object token = session == null ? null : session.getAttribute(TOKEN);
            if (token == null || !token.equals(httpRequest.getParameter(TOKEN))) {
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } else if ("GET".equals(httpRequest.getMethod()) || "HEAD".equals(httpRequest.getMethod())) {
            HttpSession session = httpRequest.getSession();
            synchronized (session) {
                if (session.getAttribute(TOKEN) == null) {
                    session.setAttribute(TOKEN, UUID.randomUUID().toString());
                }
            }
        }
        chain.doFilter(request, response);
    }
}
