package com.restaurant.Ctrl;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.restaurant.Model.IkhishiDAO;

@WebServlet("/storefront")
public class StorefrontCtrl extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		IkhishiDAO dao = new IkhishiDAO();
		String slug = request.getParameter("company");
		try {
			request.setAttribute("companies", dao.listActiveCompanies());
			if (slug != null && !slug.trim().isEmpty()) {
				request.setAttribute("company", dao.findActiveCompany(slug.trim().toLowerCase(java.util.Locale.ROOT)));
				if (request.getAttribute("company") != null) {
					int companyId = (Integer) ((java.util.Map<?, ?>) request.getAttribute("company")).get("id");
					request.setAttribute("products", dao.listProducts(companyId, true));
				}
			}
			request.getRequestDispatcher("/storefront.jsp").forward(request, response);
		} catch (SQLException e) {
			throw new ServletException("Unable to load restaurant menus.", e);
		}
	}
}
