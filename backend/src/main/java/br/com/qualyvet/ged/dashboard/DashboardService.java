package br.com.qualyvet.ged.dashboard;

import br.com.qualyvet.ged.client.ClientService;
import java.util.Collections;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class DashboardService {

    private static Integer NUMBER_DEFAULT = -1;
    
    @Inject
    DashboardRepository dashboardRepository;
    
    @Inject
    ClientService clientService;

    public List<ChartFilterDTO> getDataChatFilters() {
        List<ChartFilterDTO> dtos = dashboardRepository.getDataChatFilters();
        
        ChartFilterDTO dtoAll = new ChartFilterDTO(NUMBER_DEFAULT, NUMBER_DEFAULT);
        dtos.add(dtoAll);
        Collections.sort(dtos);
        return dtos;
    }
    
    public List<ChartUserDTO> getDataChatUser(Integer month, Integer year) {
        List<ChartUserDTO> dtos = dashboardRepository.getDataChatUser(month, year);
        Collections.sort(dtos);
        return dtos;
    }

    public List<ChartUserDTO> getDataChatClient(Integer month, Integer year) {
        List<ChartUserDTO> dtos = dashboardRepository.getDataChatClient(month, year);
        Collections.sort(dtos);
        return dtos;
    }
    
}
