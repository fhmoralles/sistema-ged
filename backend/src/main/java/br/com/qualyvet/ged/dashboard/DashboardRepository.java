package br.com.qualyvet.ged.dashboard;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.sql.DataSource;
import javax.transaction.Transactional;
import javax.validation.ValidationException;
import org.apache.commons.lang3.StringUtils;

@ApplicationScoped
@Transactional
public class DashboardRepository {

    private static final String MSG_ERROR_GERAR_DADOS = "Não foi possível gerar dados!"; 
    
    //private static final String LABEL_TOTAL = "total";
    
    @Inject
    DataSource dataSource;

    public List<ChartFilterDTO> getDataChatFilters() {

        List<ChartFilterDTO> rows = new ArrayList<ChartFilterDTO>();
        Connection connection = null;
        ResultSet rs = null;
        Statement stmt = null;
        try {
            connection = dataSource.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(
                "select EXTRACT(month FROM ua.access_at) mes," +
                "EXTRACT(year FROM ua.access_at) ano " +
                "from public.user_access ua " + 
                "group by EXTRACT(month FROM ua.access_at), EXTRACT(year FROM ua.access_at)"
            );
            
            while (rs.next()) {
                Integer mes = rs.getInt("mes");
                Integer ano = rs.getInt("ano");
                ChartFilterDTO chartNcFilterDTO = new ChartFilterDTO(mes, ano);
                rows.add(chartNcFilterDTO);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ValidationException(MSG_ERROR_GERAR_DADOS);
        } finally {
            try {
                rs.close();
                stmt.close();
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        Collections.sort(rows);
        return rows;
        
    }
    
    public List<ChartUserDTO> getDataChatUser(Integer month, Integer year) {

        List<ChartUserDTO> rows = new ArrayList<ChartUserDTO>();
        Connection connection = null;
        ResultSet rs = null;
        Statement stmt = null;
        try {
            connection = dataSource.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(
                "select EXTRACT(month FROM ua.access_at) mes, " +
                "EXTRACT(year FROM ua.access_at) ano, " +
                "ua.user_id, " +
                "u.name, " +
                "count(ua.user_id) as total " +
                "from public.user_access ua inner join \"user\" u " +
                "   on ua.user_id = u.id " +
                "where " +
                "ua.user_id is not null and " + 
                ((month >= 0) ? "EXTRACT(month FROM ua.access_at) = " + month + " and " : StringUtils.EMPTY) + 
                "EXTRACT(year FROM ua.access_at) = " + year + " " + 
                "group by EXTRACT(month FROM ua.access_at), EXTRACT(year FROM ua.access_at), ua.user_id, u.name"
            );
            
            while (rs.next()) {
                //Integer mes = rs.getInt("mes");
                //Integer ano = rs.getInt("ano");
                ChartUserDTO chartNcFilterDTO = new ChartUserDTO(
                    rs.getInt("user_id"), 
                    rs.getString("name"),
                    rs.getInt("total"));
                rows.add(chartNcFilterDTO);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ValidationException(MSG_ERROR_GERAR_DADOS);
        } finally {
            try {
                rs.close();
                stmt.close();
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        Collections.sort(rows);
        return rows;
        
    }

    public List<ChartUserDTO> getDataChatClient(Integer month, Integer year) {

        List<ChartUserDTO> rows = new ArrayList<ChartUserDTO>();
        Connection connection = null;
        ResultSet rs = null;
        Statement stmt = null;
        try {
            connection = dataSource.getConnection();
            stmt = connection.createStatement();
            rs = stmt.executeQuery(
                "select EXTRACT(month FROM ua.access_at) mes, " +
                "EXTRACT(year FROM ua.access_at) ano, " +
                "ua.client_id, " +
                "c.trade_name, " +
                "count(ua.client_id) as total " +
                "from public.user_access ua inner join \"client\" c " +
                "   on ua.client_id = c.id " +
                "where " +
                "ua.client_id is not null and " + 
                ((month >= 0) ? "EXTRACT(month FROM ua.access_at) = " + month + " and " : StringUtils.EMPTY) + 
                "EXTRACT(year FROM ua.access_at) = " + year + " " + 
                "group by EXTRACT(month FROM ua.access_at), EXTRACT(year FROM ua.access_at), ua.client_id, c.trade_name"
            );
            
            while (rs.next()) {
                //Integer mes = rs.getInt("mes");
                //Integer ano = rs.getInt("ano");
                ChartUserDTO chartNcFilterDTO = new ChartUserDTO(
                    rs.getInt("client_id"), 
                    rs.getString("trade_name"),
                    rs.getInt("total"));
                rows.add(chartNcFilterDTO);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ValidationException(MSG_ERROR_GERAR_DADOS);
        } finally {
            try {
                rs.close();
                stmt.close();
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        Collections.sort(rows);
        return rows;
        
    }
    
}
