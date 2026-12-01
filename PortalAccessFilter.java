package com.restaurant.Ctrl;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter("/*")
public class PortalAccessFilter implements Filter {
	private static final Set<String> PUBLIC_PATHS = new HashSet<>(Arrays.asList(
			"/", "/index.jsp", "/LoginCtrl", "/LogoutCtrl", "/storefront", "/RegisterCtrl"));
	@Override
	public void init(FilterConfig filterConfig) {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;
		String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
		if (isStatic(path)) {
			chain.doFilter(request, response);
			return;
		}

		HttpSession session = httpRequest.getSession(false);
		Object roleAttribute = session == null ? null : session.getAttribute("roleId");
		if (roleAttribute == null) {
			if (PUBLIC_PATHS.contains(path)) {
				chain.doFilter(request, response);
			} else {
				httpResponse.sendRedirect(httpRequest.getContextPath() + "/index.jsp");
			}
			return;
		}

		int roleId = (Integer) roleAttribute;
		if (roleId == 1 || "/portal".equals(path) || "/LogoutCtrl".equals(path)
				|| (roleId == 4 && "/storefront".equals(path))) {
			chain.doFilter(request, response);
		} else {
			httpResponse.sendRedirect(httpRequest.getContextPath() + "/portal");
		}
	}

	@Override
	public void destroy() {
	}

	private boolean isStatic(String path) {
		return path.startsWith("/css/") || path.startsWith("/img/") || path.startsWith("/js/")
				|| path.startsWith("/vendor/") || path.startsWith("/fonts/")
				|| path.equals("/favicon.ico");
	}
}
