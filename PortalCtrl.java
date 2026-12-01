package com.restaurant.Ctrl;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.restaurant.Model.IkhishiDAO;

@WebServlet("/portal")
public class PortalCtrl extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final Pattern SLUG = Pattern.compile("[a-z0-9]+(?:-[a-z0-9]+)*");
	private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]{3,45}");
	private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
	private static final Pattern STOCK_UNIT = Pattern.compile("[A-Za-z ]{2,30}");
	private static final SecureRandom RANDOM = new SecureRandom();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		int roleId = (Integer) session.getAttribute("roleId");
		IkhishiDAO dao = new IkhishiDAO();
		try {
			String csrfToken = (String) session.getAttribute("csrfToken");
			if (csrfToken == null) {
				byte[] tokenBytes = new byte[32];
				RANDOM.nextBytes(tokenBytes);
				csrfToken = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
				session.setAttribute("csrfToken", csrfToken);
			}
			request.setAttribute("csrfToken", csrfToken);
			request.setAttribute("roleId", roleId);
			request.setAttribute("flash", session.getAttribute("flash"));
			request.setAttribute("flashError", session.getAttribute("flashError"));
			session.removeAttribute("flash");
			session.removeAttribute("flashError");
			if (roleId == 1) {
				request.setAttribute("companies", dao.listCompanies());
			} else {
				int companyId = (Integer) session.getAttribute("companyId");
				request.setAttribute("company", dao.companySummary(companyId));
				if (roleId == 2 || roleId == 3) {
					request.setAttribute("products", dao.listProducts(companyId, false));
					request.setAttribute("orders", dao.listOrders(companyId, null));
					if (roleId == 2) {
						request.setAttribute("staffMembers", dao.listStaff(companyId));
					}
				} else if (roleId == 4) {
					request.setAttribute("products", dao.listProducts(companyId, true));
					request.setAttribute("orders",
							dao.listOrders(companyId, (Integer) session.getAttribute("userId")));
					request.setAttribute("orderNumber", session.getAttribute("orderNumber"));
					session.removeAttribute("orderNumber");
				}
			}
			request.getRequestDispatcher("/portal.jsp").forward(request, response);
		} catch (SQLException e) {
			throw new ServletException("Unable to load the iKhishi workspace.", e);
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		int roleId = session == null ? 0 : (Integer) session.getAttribute("roleId");
		String expectedToken = session == null ? null : (String) session.getAttribute("csrfToken");
		String submittedToken = request.getParameter("csrfToken");
		if (expectedToken == null || submittedToken == null
				|| !MessageDigest.isEqual(expectedToken.getBytes(StandardCharsets.US_ASCII),
						submittedToken.getBytes(StandardCharsets.US_ASCII))) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}
		IkhishiDAO dao = new IkhishiDAO();
		try {
			String action = request.getParameter("action");
			if ("createCompany".equals(action) && roleId == 1) {
				String name = required(request, "companyName");
				String slug = required(request, "companySlug").toLowerCase(Locale.ROOT);
				String username = required(request, "ownerUsername");
				String email = required(request, "ownerEmail");
				String password = required(request, "ownerPassword");
				if (!SLUG.matcher(slug).matches() || slug.length() > 80) {
					throw new IllegalArgumentException("Use a restaurant code with lowercase letters, numbers and hyphens.");
				}
				if (!USERNAME.matcher(username).matches() || email.length() > 45 || !EMAIL.matcher(email).matches()
						|| password.length() < 10) {
					throw new IllegalArgumentException("Enter a valid admin username and email, and a password of at least 10 characters.");
				}
				if (name.length() > 45) {
					throw new IllegalArgumentException("Restaurant names can be up to 45 characters.");
				}
				dao.createCompany(name, slug, username, email, password);
				session.setAttribute("flash", "Restaurant and company administrator created.");
			} else if ("addProduct".equals(action) && roleId == 2) {
				int companyId = (Integer) session.getAttribute("companyId");
				String name = required(request, "productName");
				String description = optional(request, "description");
				BigDecimal price = new BigDecimal(required(request, "price"));
				int stock = Integer.parseInt(required(request, "stockQuantity"));
				int lowStock = Integer.parseInt(required(request, "lowStockThreshold"));
				String unit = required(request, "stockUnit");
				if (name.length() > 45 || description.length() > 225 || price.signum() <= 0
						|| price.scale() > 2 || price.compareTo(new BigDecimal("1000000")) > 0
						|| stock < 0 || stock > 1000000 || lowStock < 0 || lowStock > 1000000
						|| !STOCK_UNIT.matcher(unit).matches()) {
					throw new IllegalArgumentException("Check the item name, price and stock details.");
				}
				dao.addProduct(companyId, name, description, price, stock, unit, lowStock);
				session.setAttribute("flash", "Inventory item added.");
			} else if ("updateProduct".equals(action) && roleId == 2) {
				BigDecimal price = new BigDecimal(required(request, "price"));
				int stock = Integer.parseInt(required(request, "stockQuantity"));
				int lowStock = Integer.parseInt(required(request, "lowStockThreshold"));
				String status = required(request, "status");
				int productId = Integer.parseInt(required(request, "productId"));
				if (price.signum() <= 0 || price.scale() > 2 || price.compareTo(new BigDecimal("1000000")) > 0
						|| stock < 0 || stock > 1000000 || lowStock < 0 || lowStock > 1000000
						|| !("Active".equals(status) || "Inactive".equals(status))) {
					throw new IllegalArgumentException("Check the selling price, available stock, reorder level and status.");
				}
				dao.updateProduct((Integer) session.getAttribute("companyId"), productId, price, stock, lowStock, status);
				session.setAttribute("flash", "Inventory item updated.");
			} else if ("addStaff".equals(action) && roleId == 2) {
				String username = required(request, "staffUsername");
				String email = required(request, "staffEmail");
				String name = required(request, "staffName");
				String password = required(request, "staffPassword");
				if (!USERNAME.matcher(username).matches() || email.length() > 45 || !EMAIL.matcher(email).matches()
						|| password.length() < 10 || name.length() > 90) {
					throw new IllegalArgumentException("Enter a valid staff username, email, name and a password of at least 10 characters.");
				}
				dao.addStaff((Integer) session.getAttribute("companyId"), username, email, name, password);
				session.setAttribute("flash", "Staff account created.");
			} else if ("checkout".equals(action) && roleId == 4) {
				Map<Integer, Integer> quantities = readQuantities(request);
				String orderNumber = dao.checkout((Integer) session.getAttribute("companyId"),
						(Integer) session.getAttribute("userId"), quantities);
				session.setAttribute("orderNumber", orderNumber);
				session.setAttribute("flash", "Test checkout complete. No real payment was taken.");
			} else if ("advanceOrder".equals(action) && (roleId == 2 || roleId == 3)) {
				long orderId = Long.parseLong(required(request, "orderId"));
				dao.advanceOrder((Integer) session.getAttribute("companyId"), orderId,
						required(request, "nextStatus"));
				session.setAttribute("flash", "Order status updated.");
			} else {
				response.sendError(HttpServletResponse.SC_FORBIDDEN);
				return;
			}
		} catch (IllegalArgumentException e) {
			session.setAttribute("flashError", e.getMessage());
		} catch (SQLException e) {
			if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
				session.setAttribute("flashError", "That restaurant code or username is already in use.");
			} else {
				throw new ServletException("Unable to complete that iKhishi workspace action.", e);
			}
		}
		response.sendRedirect(request.getContextPath() + "/portal");
	}

	private Map<Integer, Integer> readQuantities(HttpServletRequest request) {
		Map<Integer, Integer> quantities = new LinkedHashMap<>();
		for (Map.Entry<String, String[]> parameter : request.getParameterMap().entrySet()) {
			if (!parameter.getKey().startsWith("quantity_")) {
				continue;
			}
			int productId = Integer.parseInt(parameter.getKey().substring("quantity_".length()));
			String[] values = parameter.getValue();
			if (values != null && values.length > 0 && !values[0].trim().isEmpty()) {
				int quantity = Integer.parseInt(values[0]);
				if (quantity != 0) {
					quantities.put(productId, quantity);
				}
			}
		}
		return quantities;
	}

	private String required(HttpServletRequest request, String name) {
		String value = request.getParameter(name);
		if (value == null || value.trim().isEmpty()) {
			throw new IllegalArgumentException("Complete all required fields.");
		}
		return value.trim();
	}

	private String optional(HttpServletRequest request, String name) {
		String value = request.getParameter(name);
		return value == null ? "" : value.trim();
	}
}
