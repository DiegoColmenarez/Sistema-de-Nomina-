package com.nomina.infrastructure.adapter.persistence;

import com.nomina.application.dto.PayrollResult;
import com.nomina.domain.vo.Money;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.UUID;

/** Traduce entre una fila de la tabla payroll y un PayrollResult. */
final class PayrollRowMapper {

    private PayrollRowMapper() {}

    /** Orden de los parámetros del INSERT: id, employee_id, employee_name, period, gross, bonuses, benefits, deductions, net. */
    static void bind(PreparedStatement ps, PayrollResult r) throws SQLException {
        ps.setObject(1, r.id());
        ps.setObject(2, r.employeeId());
        ps.setString(3, r.employeeName());
        ps.setString(4, r.period().toString());          // "2026-11"
        ps.setBigDecimal(5, r.gross().amount());
        ps.setBigDecimal(6, r.bonuses().amount());
        ps.setBigDecimal(7, r.benefits().amount());
        ps.setBigDecimal(8, r.deductions().amount());
        ps.setBigDecimal(9, r.net().amount());
    }

    static PayrollResult toResult(ResultSet rs) throws SQLException {
        return new PayrollResult(
                rs.getObject("id", UUID.class),
                rs.getObject("employee_id", UUID.class),
                rs.getString("employee_name"),
                YearMonth.parse(rs.getString("period")),
                new Money(rs.getBigDecimal("gross")),
                new Money(rs.getBigDecimal("bonuses")),
                new Money(rs.getBigDecimal("benefits")),
                new Money(rs.getBigDecimal("deductions")),
                new Money(rs.getBigDecimal("net")));
    }
}