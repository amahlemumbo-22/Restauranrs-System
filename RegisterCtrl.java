package com.restaurant.Ctrl;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.restaurant.Bean.UserClass;
import com.restaurant.Model.IkhishiDAO;
import com.restaurant.Model.LoginDAO;

@WebServlet("/RegisterCtrl")
public class RegisterCtrl extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]{3,45}");
	private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		try {
			request.setAttribute("companies", new IkhishiDAO().listActiveCompanies());
			request.setAttribute("selectedCompany", request.getParameter("company"));
			request.getRequestDispatcher("/register.jsp").forward(request, response);
		} catch (SQLException e) {
			throw new ServletException("Unable to load the restaurant list.", e);
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String slug = value(request, "companySlug").toLowerCase(java.util.Locale.ROOT);
		String username = value(request, "username");
		String email = value(request, "email");
		String name = value(request, "name");
		String password = request.getParameter("password");
		if (!USERNAME.matcher(username).matches() || email.length() > 45 || !EMAIL.matcher(email).matches()
				|| name.isEmpty() || name.length() > 90 || password == null || password.length() < 10) {
			showError(request, response, "Enter a valid name, username and email, and a password of at least 10 characters.", slug);
			return;
		}

		IkhishiDAO dao = new IkhishiDAO();
		try {
			Map<String, Object> company = dao.findActiveCompany(slug);
			if (company == null) {
				showError(request, response, "Choose an active restaurant before creating your account.", slug);
				return;
			}
			int companyId = (Integer) company.get("id");
			int userId = dao.registerCustomer(companyId, username, email, name, password);
			HttpSession oldSession = request.getSession(false);
			if (oldSession != null) {
				oldSession.invalidate();
			}
			HttpSession session = request.getSession(true);
			session.setAttribute("userId", userId);
			session.setAttribute("username", username);
			session.setAttribute("roleId", 4);
			session.setAttribute("companyId", companyId);
			session.setAttribute("companySlug", slug);
			response.sendRedirect(request.getContextPath() + "/portal");
		} catch (SQLException e) {
			if ("23000".equals(e.getSQLState())) {
				showError(request, response, "That username is already in use. Try another one.", slug);
				return;
			}
			throw new ServletException("Unable to create the customer account.", e);
		}
	}

	private void showError(HttpServletRequest request, HttpServletResponse response, String message, String slug)
			throws ServletException, IOException {
		try {
			request.setAttribute("companies", new IkhishiDAO().listActiveCompanies());
			request.setAttribute("selectedCompany", slug);
			request.setAttribute("error", message);
			request.setAttribute("name", request.getParameter("name"));
			request.setAttribute("email", request.getParameter("email"));
			request.setAttribute("username", request.getParameter("username"));
			request.getRequestDispatcher("/register.jsp").forward(request, response);
		} catch (SQLException e) {
			throw new ServletException("Unable to reload the customer registration form.", e);
		}
	}

	private String value(HttpServletRequest request, String name) {
		String value = request.getParameter(name);
		return value == null ? "" : value.trim();
	}
}
