package com.restaurant.Model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.restaurant.DBConnect.DBConnection;
import com.restaurant.DBConnect.PasswordHash;

public class IkhishiDAO {

	public List<Map<String, Object>> listCompanies() throws SQLException {
		String sql = "SELECT id, cname, slug, country, currency, company_status, created_at "
				+ "FROM r_company ORDER BY cname";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet result = statement.executeQuery()) {
			return readRows(result);
		}
	}

	public List<Map<String, Object>> listActiveCompanies() throws SQLException {
		String sql = "SELECT id, cname, slug, country, currency, company_status "
				+ "FROM r_company WHERE company_status='ACTIVE' ORDER BY cname";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet result = statement.executeQuery()) {
			return readRows(result);
		}
	}

	public Map<String, Object> findActiveCompany(String slug) throws SQLException {
		String sql = "SELECT id, cname, slug, country, currency, vatcharge FROM r_company "
				+ "WHERE slug=? AND company_status='ACTIVE'";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, slug);
			try (ResultSet result = statement.executeQuery()) {
				if (!result.next()) {
					return null;
				}
				return readRow(result);
			}
		}
	}

	public List<Map<String, Object>> listProducts(int companyId, boolean activeOnly) throws SQLException {
		String sql = "SELECT id, pname, description, CAST(price AS DECIMAL(12,2)) AS price, "
				+ "stock_quantity, stock_unit, low_stock_threshold, status "
				+ "FROM r_product WHERE company_id=? "
				+ (activeOnly ? "AND status='Active' AND stock_quantity > 0 " : "")
				+ "ORDER BY pname";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, companyId);
			try (ResultSet result = statement.executeQuery()) {
				return readRows(result);
			}
		}
	}

	public Map<String, Object> companySummary(int companyId) throws SQLException {
		String sql = "SELECT c.id, c.cname, c.slug, c.country, c.currency, "
				+ "(SELECT COUNT(*) FROM r_product p WHERE p.company_id=c.id) AS product_count, "
				+ "(SELECT COUNT(*) FROM r_product p WHERE p.company_id=c.id "
				+ "AND p.stock_quantity <= p.low_stock_threshold) AS low_stock_count, "
				+ "(SELECT COUNT(*) FROM r_user u WHERE u.company_id=c.id AND u.roleid=3) AS staff_count, "
				+ "(SELECT COUNT(*) FROM r_customer_order o WHERE o.company_id=c.id "
				+ "AND o.order_status NOT IN ('COMPLETED','CANCELLED')) AS active_order_count "
				+ "FROM r_company c WHERE c.id=?";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, companyId);
			try (ResultSet result = statement.executeQuery()) {
				return result.next() ? readRow(result) : null;
			}
		}
	}

	public void createCompany(String name, String slug, String ownerUsername, String ownerEmail,
			String ownerPassword) throws SQLException {
		String salt = PasswordHash.newSalt();
		String passwordHash = PasswordHash.hash(ownerPassword, salt);
		String companySql = "INSERT INTO r_company "
				+ "(cname, chargeamount, vatcharge, country, currency, slug, company_status) "
				+ "VALUES (?, '0', '15', 'South Africa', 'ZAR', ?, 'ACTIVE')";
		String userSql = "INSERT INTO r_user "
				+ "(username, email, fname, lname, password, roleid, company_id, password_salt, password_hash) "
				+ "VALUES (?, ?, ?, '', NULL, 2, ?, ?, ?)";

		try (Connection connection = DBConnection.getConn()) {
			connection.setAutoCommit(false);
			try {
				int companyId;
				try (PreparedStatement company = connection.prepareStatement(companySql, Statement.RETURN_GENERATED_KEYS)) {
					company.setString(1, name);
					company.setString(2, slug);
					company.executeUpdate();
					try (ResultSet keys = company.getGeneratedKeys()) {
						if (!keys.next()) {
							throw new SQLException("The restaurant record was not created.");
						}
						companyId = keys.getInt(1);
					}
				}

				try (PreparedStatement user = connection.prepareStatement(userSql)) {
					user.setString(1, ownerUsername);
					user.setString(2, ownerEmail);
					user.setString(3, ownerUsername);
					user.setInt(4, companyId);
					user.setString(5, salt);
					user.setString(6, passwordHash);
					user.executeUpdate();
				}

				try (PreparedStatement category = connection.prepareStatement(
						"INSERT INTO r_category (categoryname, categorystatus, company_id) VALUES ('General', 'Active', ?)")) {
					category.setInt(1, companyId);
					category.executeUpdate();
				}
				try (PreparedStatement store = connection.prepareStatement(
						"INSERT INTO r_store (sname, status, company_id) VALUES ('Main kitchen', 'Active', ?)")) {
					store.setInt(1, companyId);
					store.executeUpdate();
				}
				connection.commit();
			} catch (SQLException | RuntimeException e) {
				connection.rollback();
				throw e;
			} finally {
				connection.setAutoCommit(true);
			}
		}
	}

	public void addProduct(int companyId, String name, String description, BigDecimal price,
			int stockQuantity, String stockUnit, int lowStockThreshold) throws SQLException {
		String sql = "INSERT INTO r_product "
				+ "(pname, price, description, categoryid, storenameid, status, company_id, stock_quantity, stock_unit, low_stock_threshold) "
				+ "VALUES (?, ?, ?, "
				+ "(SELECT id FROM r_category WHERE company_id=? AND categorystatus='Active' ORDER BY id LIMIT 1), "
				+ "(SELECT id FROM r_store WHERE company_id=? AND status='Active' ORDER BY id LIMIT 1), "
				+ "'Active', ?, ?, ?, ?)";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, name);
			statement.setBigDecimal(2, price);
			statement.setString(3, description);
			statement.setInt(4, companyId);
			statement.setInt(5, companyId);
			statement.setInt(6, companyId);
			statement.setInt(7, stockQuantity);
			statement.setString(8, stockUnit);
			statement.setInt(9, lowStockThreshold);
			statement.executeUpdate();
		}
	}

	public void updateProduct(int companyId, int productId, BigDecimal price, int stockQuantity,
			int lowStockThreshold, String status) throws SQLException {
		String sql = "UPDATE r_product SET price=?, stock_quantity=?, low_stock_threshold=?, status=? "
				+ "WHERE id=? AND company_id=?";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setBigDecimal(1, price);
			statement.setInt(2, stockQuantity);
			statement.setInt(3, lowStockThreshold);
			statement.setString(4, status);
			statement.setInt(5, productId);
			statement.setInt(6, companyId);
			if (statement.executeUpdate() != 1) {
				throw new IllegalArgumentException("That inventory item is no longer available. Refresh and try again.");
			}
		}
	}

	public List<Map<String, Object>> listStaff(int companyId) throws SQLException {
		String sql = "SELECT id, username, email, fname, lname, phone "
				+ "FROM r_user WHERE company_id=? AND roleid=3 ORDER BY fname, lname";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, companyId);
			try (ResultSet result = statement.executeQuery()) {
				return readRows(result);
			}
		}
	}

	public void addStaff(int companyId, String username, String email, String name, String password)
			throws SQLException {
		String salt = PasswordHash.newSalt();
		String passwordHash = PasswordHash.hash(password, salt);
		String sql = "INSERT INTO r_user "
				+ "(username, email, fname, lname, password, roleid, company_id, groupname, password_salt, password_hash) "
				+ "VALUES (?, ?, ?, '', NULL, 3, ?, 'staff', ?, ?)";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, username);
			statement.setString(2, email);
			statement.setString(3, name);
			statement.setInt(4, companyId);
			statement.setString(5, salt);
			statement.setString(6, passwordHash);
			statement.executeUpdate();
		}
	}

	public int registerCustomer(int companyId, String username, String email, String name, String password)
			throws SQLException {
		String salt = PasswordHash.newSalt();
		String passwordHash = PasswordHash.hash(password, salt);
		String sql = "INSERT INTO r_user "
				+ "(username, email, fname, lname, password, roleid, company_id, groupname, password_salt, password_hash) "
				+ "VALUES (?, ?, ?, '', NULL, 4, ?, 'customer', ?, ?)";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			statement.setString(1, username);
			statement.setString(2, email);
			statement.setString(3, name);
			statement.setInt(4, companyId);
			statement.setString(5, salt);
			statement.setString(6, passwordHash);
			statement.executeUpdate();
			try (ResultSet keys = statement.getGeneratedKeys()) {
				if (!keys.next()) {
					throw new SQLException("The customer account was not created.");
				}
				return keys.getInt(1);
			}
		}
	}

	public List<Map<String, Object>> listOrders(int companyId, Integer customerId) throws SQLException {
		String sql = "SELECT o.id, o.order_number, o.subtotal, o.vat_amount, o.total_amount, "
				+ "o.order_status, o.payment_method, o.created_at, u.fname AS customer_name, "
				+ "(SELECT GROUP_CONCAT(CONCAT(i.quantity, ' x ', i.product_name) ORDER BY i.id SEPARATOR ', ') "
				+ "FROM r_customer_order_item i WHERE i.order_id=o.id) AS items "
				+ "FROM r_customer_order o JOIN r_user u ON u.id=o.customer_id "
				+ "WHERE o.company_id=? " + (customerId == null ? "" : "AND o.customer_id=? ")
				+ "ORDER BY o.created_at DESC LIMIT 50";
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, companyId);
			if (customerId != null) {
				statement.setInt(2, customerId);
			}
			try (ResultSet result = statement.executeQuery()) {
				return readRows(result);
			}
		}
	}

	public String checkout(int companyId, int customerId, Map<Integer, Integer> quantities) throws SQLException {
		try (Connection connection = DBConnection.getConn()) {
			connection.setAutoCommit(false);
			try {
				List<Map<String, Object>> items = new ArrayList<>();
				BigDecimal subtotal = BigDecimal.ZERO;
				for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
					int productId = entry.getKey();
					int quantity = entry.getValue();
					if (productId <= 0 || quantity <= 0 || quantity > 50) {
						throw new IllegalArgumentException("Choose a quantity between 1 and 50 for each item.");
					}
					try (PreparedStatement product = connection.prepareStatement(
							"SELECT id, pname, CAST(price AS DECIMAL(12,2)) AS price, stock_quantity "
									+ "FROM r_product WHERE id=? AND company_id=? AND status='Active' FOR UPDATE")) {
						product.setInt(1, productId);
						product.setInt(2, companyId);
						try (ResultSet result = product.executeQuery()) {
							if (!result.next()) {
								throw new IllegalArgumentException("One of the selected menu items is unavailable.");
							}
							int available = result.getInt("stock_quantity");
							if (available < quantity) {
								throw new IllegalArgumentException("There is not enough stock for "
										+ result.getString("pname") + ". Available: " + available + ".");
							}
							BigDecimal price = result.getBigDecimal("price");
							BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(quantity));
							subtotal = subtotal.add(lineTotal);
							Map<String, Object> item = new LinkedHashMap<>();
							item.put("id", productId);
							item.put("name", result.getString("pname"));
							item.put("quantity", quantity);
							item.put("price", price);
							item.put("lineTotal", lineTotal);
							items.add(item);
						}
					}
				}
				if (items.isEmpty()) {
					throw new IllegalArgumentException("Add at least one menu item before checkout.");
				}

				BigDecimal vatPercent;
				try (PreparedStatement company = connection.prepareStatement(
						"SELECT CAST(vatcharge AS DECIMAL(5,2)) FROM r_company WHERE id=? AND company_status='ACTIVE'")) {
					company.setInt(1, companyId);
					try (ResultSet result = company.executeQuery()) {
						if (!result.next()) {
							throw new IllegalArgumentException("This restaurant is not currently taking orders.");
						}
						vatPercent = result.getBigDecimal(1);
					}
				}
				if (vatPercent == null || vatPercent.signum() < 0 || vatPercent.compareTo(new BigDecimal("100")) > 0) {
					throw new SQLException("The restaurant VAT setting is invalid.");
				}
				BigDecimal vat = subtotal.multiply(vatPercent).divide(new BigDecimal("100"), 2,
						java.math.RoundingMode.HALF_UP);
				BigDecimal total = subtotal.add(vat);
				String orderNumber = "IKH-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12)
						.toUpperCase(java.util.Locale.ROOT);
				long orderId;
				try (PreparedStatement order = connection.prepareStatement(
						"INSERT INTO r_customer_order "
								+ "(company_id, customer_id, order_number, subtotal, vat_amount, total_amount, order_status, payment_method) "
								+ "VALUES (?, ?, ?, ?, ?, ?, 'PAID_TEST', 'TEST')",
						Statement.RETURN_GENERATED_KEYS)) {
					order.setInt(1, companyId);
					order.setInt(2, customerId);
					order.setString(3, orderNumber);
					order.setBigDecimal(4, subtotal);
					order.setBigDecimal(5, vat);
					order.setBigDecimal(6, total);
					order.executeUpdate();
					try (ResultSet keys = order.getGeneratedKeys()) {
						if (!keys.next()) {
							throw new SQLException("The order was not created.");
						}
						orderId = keys.getLong(1);
					}
				}

				try (PreparedStatement itemInsert = connection.prepareStatement(
						"INSERT INTO r_customer_order_item "
								+ "(order_id, product_id, product_name, quantity, unit_price, line_total) "
								+ "VALUES (?, ?, ?, ?, ?, ?)");
						PreparedStatement stockUpdate = connection.prepareStatement(
								"UPDATE r_product SET stock_quantity=stock_quantity-? "
										+ "WHERE id=? AND company_id=? AND stock_quantity>=?")) {
					for (Map<String, Object> item : items) {
						int quantity = (Integer) item.get("quantity");
						int productId = (Integer) item.get("id");
						itemInsert.setLong(1, orderId);
						itemInsert.setInt(2, productId);
						itemInsert.setString(3, (String) item.get("name"));
						itemInsert.setInt(4, quantity);
						itemInsert.setBigDecimal(5, (BigDecimal) item.get("price"));
						itemInsert.setBigDecimal(6, (BigDecimal) item.get("lineTotal"));
						itemInsert.executeUpdate();

						stockUpdate.setInt(1, quantity);
						stockUpdate.setInt(2, productId);
						stockUpdate.setInt(3, companyId);
						stockUpdate.setInt(4, quantity);
						if (stockUpdate.executeUpdate() != 1) {
							throw new IllegalArgumentException("Stock changed while you were checking out. Please try again.");
						}
					}
				}
				connection.commit();
				return orderNumber;
			} catch (SQLException | RuntimeException e) {
				connection.rollback();
				throw e;
			} finally {
				connection.setAutoCommit(true);
			}
		}
	}

	public void advanceOrder(int companyId, long orderId, String nextStatus) throws SQLException {
		String previousStatus;
		if ("PREPARING".equals(nextStatus)) {
			previousStatus = "PAID_TEST";
		} else if ("READY".equals(nextStatus)) {
			previousStatus = "PREPARING";
		} else if ("COMPLETED".equals(nextStatus)) {
			previousStatus = "READY";
		} else {
			throw new IllegalArgumentException("That order status is not available.");
		}
		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(
						"UPDATE r_customer_order SET order_status=? WHERE id=? AND company_id=? AND order_status=?")) {
			statement.setString(1, nextStatus);
			statement.setLong(2, orderId);
			statement.setInt(3, companyId);
			statement.setString(4, previousStatus);
			if (statement.executeUpdate() != 1) {
				throw new IllegalArgumentException("That order has already changed. Refresh and try again.");
			}
		}
	}

	private List<Map<String, Object>> readRows(ResultSet result) throws SQLException {
		List<Map<String, Object>> rows = new ArrayList<>();
		while (result.next()) {
			rows.add(readRow(result));
		}
		return rows;
	}

	private Map<String, Object> readRow(ResultSet result) throws SQLException {
		Map<String, Object> row = new LinkedHashMap<>();
		for (int index = 1; index <= result.getMetaData().getColumnCount(); index++) {
			row.put(result.getMetaData().getColumnLabel(index), result.getObject(index));
		}
		return row;
	}
}
