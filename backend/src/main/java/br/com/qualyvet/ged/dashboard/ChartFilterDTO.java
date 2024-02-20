package br.com.qualyvet.ged.dashboard;

import lombok.Getter;

@Getter
public class ChartFilterDTO implements Comparable<ChartFilterDTO> {

    private Integer month;
    private Integer year;
    
    public ChartFilterDTO(Integer month, Integer year) {
        this.month = month;
        this.year = year;
    }

    @Override
    public int compareTo(ChartFilterDTO o) {
        if (this.year.equals(o.getYear())) {
            return o.getMonth().compareTo(this.month);
        } else {
            return o.getYear().compareTo(this.year);
        }
    }
    
}
