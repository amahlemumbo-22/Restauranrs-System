package com.restaurant.Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.restaurant.Bean.ManageProductsOrders;
import com.restaurant.Bean.ProductBean;
import com.restaurant.DBConnect.DBConnection;

public class ManageProductDAO {

	public ManageProductsOrders CalculateTotalAmount(ManageProductsOrders o) {
		// TODO Auto-generated method stub
		Connection con=DBConnection.getConn();
		
		
		
		return null;
	}
	
	public static int getOrderCount() throws SQLException {
		ManageProductsOrders bean = null;
		Connection con = DBConnection.getConn();
		String sql = "SELECT COUNT(OID) FROM R_ORDER WHERE OSTATUS='PAID'";
		PreparedStatement preparedStatement = con.prepareStatement(sql);
		// preparedStatement.setInt(1, id);
		ResultSet rs = preparedStatement.executeQuery();
		int orderCount = 0;
		while (rs.next()) {
			orderCount = rs.getInt(1);

		}
		return orderCount;

	}

	
}
