package br.com.qualyvet.ged.notification;

import br.com.qualyvet.ged.infra.util.PaginationFilter;
import lombok.Getter;
import lombok.ToString;

@ToString
@Getter
public class NotificationFilter extends PaginationFilter {

    private Long userId;

    public NotificationFilter() {
    }

    public NotificationFilter(Long userId) {
        this.userId = userId;
    }
}
