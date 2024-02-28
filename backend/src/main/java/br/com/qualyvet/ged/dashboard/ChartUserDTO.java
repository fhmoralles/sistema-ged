package br.com.qualyvet.ged.dashboard;

import lombok.Getter;

@Getter
public class ChartUserDTO implements Comparable<ChartUserDTO> {

    private Integer id;
    private String name;
    private Integer total;
    
    public ChartUserDTO(Integer id, String name, Integer total) {
        this.id = id;
        this.name = name;
        this.total = total;
    }

    @Override
    public int compareTo(ChartUserDTO o) {
        return this.total.compareTo(o.getTotal());
    }
    
}

