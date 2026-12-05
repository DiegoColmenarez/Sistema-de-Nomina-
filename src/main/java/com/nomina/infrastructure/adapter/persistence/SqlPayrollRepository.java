package com.nomina.infrastructure.adapter.persistence;

import com.nomina.application.dto.PayrollResult;
import com.nomina.application.ports.out.LoadPayrollPort;
import com.nomina.application.ports.out.SavePayrollPort;
import com.nomina.domain.exceptions.PayrollAlreadyGeneratedException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

/** Adaptador SQL (JDBC puro): implementa el lado de escritura y el de lectura de las nóminas. */
public final class SqlPayrollRepository implements SavePayrollPort, LoadPayrollPort {

    private static final String UNIQUE_VIOLATION = "23505";

    private static final String COLUMNS =
            "id, employee_id, employee_name, period, gross, bonuses, benefits, deductions, net";

    private static final String INSERT =
            "INSERT INTO payroll (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String EXISTS =
            "SELECT 1 FROM payroll WHERE employee_id = ? AND period = ?";
    private static final String FIND_ONE =
            "SELECT " + COLUMNS + " FROM payroll WHERE employee_id = ? AND period = ?";
    private static final String FIND_BY_EMPLOYEE =
            "SELECT " + COLUMNS + " FROM payroll WHERE employee_id = ? ORDER BY period DESC";

    private final DataSource dataSource;

    public SqlPayrollRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    @Override
    public void save(PayrollResult result) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {
            PayrollRowMapper.bind(ps, result);
            ps.executeUpdate();
        } catch (SQLException e) {
            // La restricción UNIQUE (employee_id, period) cubre dos peticiones casi simultáneas.
            if (UNIQUE_VIOLATION.equals(e.getSQLState())) {
                throw PayrollAlreadyGeneratedException.forEmployeeAndPeriod(result.employeeId(), result.period());
            }
            throw new PayrollPersistenceException("No se pudo guardar la nómina", e);
        }
    }

    @Override
    public boolean existsByEmployeeAndPeriod(UUID employeeId, YearMonth period) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(EXISTS)) {
            ps.setObject(1, employeeId);
            ps.setString(2, period.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PayrollPersistenceException("No se pudo verificar la nómina", e);
        }
    }

    @Override
    public Optional<PayrollResult> findByEmployeeAndPeriod(UUID employeeId, YearMonth period) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(FIND_ONE)) {
            ps.setObject(1, employeeId);
            ps.setString(2, period.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(PayrollRowMapper.toResult(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PayrollPersistenceException("No se pudo consultar la nómina", e);
        }
    }

    @Override
    public List<PayrollResult> findByEmployee(UUID employeeId) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(FIND_BY_EMPLOYEE)) {
            ps.setObject(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                List<PayrollResult> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(PayrollRowMapper.toResult(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw new PayrollPersistenceException("No se pudieron listar las nóminas", e);
        }
    }
}