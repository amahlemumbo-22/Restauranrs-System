package com.restaurant.Ctrl;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.restaurant.Bean.UserClass;
import com.restaurant.Model.LoginDAO;

@WebServlet("/LoginCtrl")
public class LoginCtrl extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if (session != null && session.getAttribute("roleId") != null) {
			response.sendRedirect(request.getContextPath() + "/portal");
			return;
		}
		request.getRequestDispatcher("index.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String username = request.getParameter("username");
		String password = request.getParameter("password");
		String companySlug = request.getParameter("companySlug");
		if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
			request.setAttribute("msg", "Enter your username and password.");
			request.getRequestDispatcher("index.jsp").forward(request, response);
			return;
		}

		try {
			UserClass user = new LoginDAO().authenticate(username.trim(), password,
					companySlug == null ? "" : companySlug.trim().toLowerCase(Locale.ROOT));
			if (user == null) {
				request.setAttribute("msg", "Those sign-in details do not match an active account.");
				request.getRequestDispatcher("index.jsp").forward(request, response);
				return;
			}

			HttpSession oldSession = request.getSession(false);
			if (oldSession != null) {
				oldSession.invalidate();
			}
			HttpSession session = request.getSession(true);
			session.setAttribute("userId", user.getId());
			session.setAttribute("username", user.getUsername());
			session.setAttribute("roleId", user.getRoleid());
			if (user.getRoleid() != 1) {
				session.setAttribute("companyId", user.getCompanyId());
				session.setAttribute("companySlug", user.getCompanySlug());
			}
			if (user.getRoleid() == 1) {
				session.setAttribute("admin", user.getUsername());
			} else if (user.getRoleid() == 3) {
				session.setAttribute("staff", user.getUsername());
			}
			response.sendRedirect(request.getContextPath() + "/portal");
		} catch (SQLException e) {
			throw new ServletException("Unable to authenticate against the restaurant database.", e);
		}
	}
}
