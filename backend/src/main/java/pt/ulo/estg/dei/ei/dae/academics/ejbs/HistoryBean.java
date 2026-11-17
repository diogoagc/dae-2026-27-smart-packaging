package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.entities.Activity;
import pt.ulo.estg.dei.ei.dae.academics.dtos.OrderViews;

@Stateless
public class HistoryBean {
    @PersistenceContext private EntityManager em;
    public static LocalDateTime now() { return LocalDateTime.now(ZoneOffset.UTC); }
    public static String date(LocalDateTime value) {
        return value == null ? null : DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(value);
    }
    public void record(String kind, long id, String action, LocalDateTime at, String details) {
        em.persist(new Activity(kind, id, action, at, details));
    }
    public List<OrderViews.History> list(String kind, long id) {
        return em.createQuery("select a from Activity a where a.subjectKind=:kind and a.subjectId=:id order by a.occurredAt,a.id", Activity.class)
                .setParameter("kind", kind).setParameter("id", id).getResultList().stream()
                .map(a -> new OrderViews.History(a.getId(), a.getAction(), date(a.getOccurredAt()), a.getDetails())).toList();
    }
}
