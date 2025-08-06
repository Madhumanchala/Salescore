package com.comunus.salesCore.config;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import lombok.extern.log4j.Log4j2;

@Configuration
@EnableTransactionManagement
@Log4j2
public class DBConnection {


	@Autowired
	private JdbcTemplate jdbcTemplate;

	public Connection getConnection() throws ClassNotFoundException, SQLException, Exception {

		Connection connection = null;
		try {
			connection = jdbcTemplate.getDataSource().getConnection();

		} catch (Exception e) {
			e.printStackTrace();
			// TODO: handle exception
		}
		return connection;
	}

	public static void closeConnections(Connection con, PreparedStatement ps, CallableStatement cls, ResultSet rs)
			throws SQLException {
		try {
			closeConnection(con);
			closeprepareStatement(ps);
			closeCallableStatement(cls);
			closeResultSet(rs);
		} catch (Exception e) {
			log.error(e);
		}
	};

	public static void closeConnection(Connection con) {
		try {
			if (con != null) {
				con.close();
			} else {
				con = null;
			}
		} catch (SQLException sql) {
			log.error(sql);
		} catch (Exception e) {
			log.error(e);
		}
	}

	public static void closeprepareStatement(PreparedStatement ps) {
		try {
			if (ps != null) {
				ps.close();
			} else {
				ps = null;
			}
		} catch (SQLException sql) {
			log.error(sql);
		} catch (Exception e) {
			log.error(e);
		}
	}

	public static void closeCallableStatement(CallableStatement cls) {
		try {
			if (cls != null) {
				cls.close();
			} else {
				cls = null;
			}
		} catch (SQLException sql) {
			log.error(sql);
		} catch (Exception e) {
			log.error(e);
		}
	}

	public static void closeResultSet(ResultSet rs) {
		try {
			if (rs != null) {
				rs.close();
			} else {
				rs = null;
			}
		} catch (SQLException sql) {
			log.error(sql);
		} catch (Exception e) {
			log.error(e);
		}
	}

}
