package pt.ulo.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="activity_history", indexes=@Index(columnList="subjectKind,subjectId,id"))
public class Activity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String subjectKind;
    private long subjectId;
    private String action;
    private LocalDateTime occurredAt;
    private String details;
    public Activity() {}
    public Activity(String kind, long id, String action, LocalDateTime date, String details) {
        this.subjectKind = kind;
        this.subjectId = id;
        this.action = action;
        this.occurredAt = date;
        this.details = details;
    }
    public Long getId() { return id; }
    public String getAction() { return action; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public String getDetails() { return details; }
}
