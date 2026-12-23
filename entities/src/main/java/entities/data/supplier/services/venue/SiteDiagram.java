package entities.data.supplier.services.venue;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name="site_diagrams")
public class SiteDiagram implements Serializable {
    private static final long serialVersionUID = 1L;

    //TODO: Finish this

    //fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="site_id",nullable = false)
    private Site site;

    //add other future fields

    //ctors
    public SiteDiagram() {
    }

    //getters/setters

    public Site getSite() {
        return site;
    }

    public void setSite(Site site) {
        this.site = site;
    }

    public int getId() {
        return id;
    }
}
