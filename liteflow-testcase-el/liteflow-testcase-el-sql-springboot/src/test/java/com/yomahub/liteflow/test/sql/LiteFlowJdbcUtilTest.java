package com.yomahub.liteflow.test.sql;

import com.yomahub.liteflow.parser.sql.exception.ELSQLException;
import com.yomahub.liteflow.parser.sql.util.LiteFlowJdbcUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LiteFlowJdbcUtilTest {

	@Test
	void closesAllResourcesWhenResultSetCloseFails() throws SQLException {
		Connection connection = mock(Connection.class);
		PreparedStatement statement = mock(PreparedStatement.class);
		ResultSet result = mock(ResultSet.class);
		SQLException first = new SQLException("result");
		SQLException second = new SQLException("statement");
		doThrow(first).when(result).close();
		doThrow(second).when(statement).close();

		ELSQLException error = Assertions.assertThrows(ELSQLException.class,
				() -> LiteFlowJdbcUtil.close(connection, statement, result));

		InOrder order = inOrder(result, statement, connection);
		order.verify(result).close();
		order.verify(statement).close();
		order.verify(connection).close();
		Assertions.assertSame(first, error.getCause());
		Assertions.assertArrayEquals(new Throwable[] { second }, first.getSuppressed());
	}

	@Test
	void closesConnectionWhenStatementCloseFails() throws SQLException {
		Connection connection = mock(Connection.class);
		Statement statement = mock(Statement.class);
		doThrow(new SQLException("statement")).when(statement).close();

		Assertions.assertThrows(ELSQLException.class, () -> LiteFlowJdbcUtil.close(connection, statement));
		verify(connection).close();
	}

	@Test
	void closesConnectionAfterPartialInitialization() throws SQLException {
		Connection connection = mock(Connection.class);
		LiteFlowJdbcUtil.close(connection, null, null);
		verify(connection).close();
	}
}
