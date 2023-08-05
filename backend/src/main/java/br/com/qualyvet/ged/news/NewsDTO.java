package br.com.qualyvet.ged.news;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class NewsDTO {

    public Long id;
    private String title;
    private String description;
    private String image;

    private List<Long> clients = new ArrayList<>();
    private List<Long> subjects = new ArrayList<>();

    private String createdBy;
    private LocalDateTime createdAt;
    private String updatedBy;
    private LocalDateTime updatedAt;

    private String backgroundColor;

    public NewsDTO(News news) {
        this.id = news.getId();
        this.title = news.getTitle();
        this.description = news.getDescription();
        this.image = news.getImage();

        if (news.getClients() != null) {
            this.clients = news.getClients()
                .stream().map(c -> c.getClient().getId()).collect(Collectors.toList());
        }
        if (news.getSubjects() != null) {
            this.subjects = news.getSubjects()
                .stream().map(c -> c.getSubject().getId()).collect(Collectors.toList());
        }

        if (news.getCreatedBy() != null) {
            this.createdBy = news.getCreatedBy().getName();
        }
        this.createdAt = news.getCreatedAt();

        if (news.getUpdatedBy() != null) {
            this.updatedBy = news.getUpdatedBy().getName();
        }

        this.updatedAt = news.getUpdatedAt();
        this.backgroundColor = news.getBackgroundColor();

    }

    public static NewsDTO ofEntity(News news) {
        return new NewsDTO(news);
    }

    public static List<NewsDTO> ofEntities(List<News> newss) {
        return newss.stream().map(NewsDTO::new).collect(Collectors.toList());
    }

}
