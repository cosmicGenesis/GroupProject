package entities.data.supplier.services.venue;

import entities.data.supplier.services.ServiceType;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name="sites")
public class Site implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum VenueType {
        HALL,
        GARDEN,
    }

    //fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="seat_count",nullable = false)
    private int seats;

    @Column(name="has_dj_stand",nullable = false)
    private boolean hasDjStand;

    //decorations
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name="sites_decors",
            joinColumns = @JoinColumn(name="site_id")
    )
    private Set<String> decorations = new HashSet<>();

    @Column(name="dimensions",nullable = false)
    private String dimensions;

    @Column(name="table_count")
    private int tables;

    @Column(name="site_location")
    private String location;

    @Enumerated(value = EnumType.STRING)
    @Column(name="venue_type")
    private VenueType venueType;

    //site diagrams
    @OneToMany(mappedBy = "site",cascade = CascadeType.ALL,orphanRemoval = true)
    private Set<SiteDiagram> siteDiagrams = new HashSet<>();

    //connection to site
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id",nullable = false)
    private VenueService venueService;

    //ctors
    public Site() {
    }

    public Site(int seats, boolean hasDjStand, Set<String> decorations,
                String dimensions, int tables, String location,
                VenueType venueType, Set<SiteDiagram> siteDiagrams, VenueService venueService) {
        this.seats = seats;
        this.hasDjStand = hasDjStand;
        this.decorations = decorations;
        this.dimensions = dimensions;
        this.tables = tables;
        this.location = location;
        this.venueType = venueType;
        setSiteDiagrams(siteDiagrams);
        this.venueService = venueService;
    }

    //getters/setters
    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public boolean isHasDjStand() {
        return hasDjStand;
    }

    public void setHasDjStand(boolean hasDjStand) {
        this.hasDjStand = hasDjStand;
    }

    public Set<String> getDecorations() {
        return decorations;
    }

    public void setDecorations(Set<String> decorations) {
        this.decorations = decorations;
    }

    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    public int getTables() {
        return tables;
    }

    public void setTables(int tables) {
        this.tables = tables;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public VenueType getVenueType() {
        return venueType;
    }

    public void setVenueType(VenueType venueType) {
        this.venueType = venueType;
    }

    public Set<SiteDiagram> getSiteDiagrams() {
        return siteDiagrams;
    }

    public void setSiteDiagrams(Set<SiteDiagram> siteDiagrams) {
        if (this.siteDiagrams == siteDiagrams) {
            return; // prevents wiping the set if someone passes site.getSiteDiagrams() back in
        }

        // Clear existing diagrams and break their back-reference safely
        for (SiteDiagram old : new ArrayList<>(this.siteDiagrams)) {
            removeDiagram(old);
        }

        // Add incoming diagrams while syncing the owning site reference
        if (siteDiagrams != null) {
            for (SiteDiagram diag : siteDiagrams) {
                addDiagram(diag);
            }
        }
    }

    public VenueService getVenueService() {
        return venueService;
    }

    public void setVenueService(VenueService venueService) {
        this.venueService = venueService;
    }

    public int getId() {
        return id;
    }

    //adders/removers
    public void addDiagram(SiteDiagram diag) {
        diag.setSite(this);
        this.siteDiagrams.add(diag);
    }

    public void removeDiagram(SiteDiagram diag){
        if(this.siteDiagrams.remove(diag)) {
            diag.setSite(null);
        }
    }

    //funcs

    @Override
    public boolean equals(Object o) {
        if(this == o) { return true; }
        if (!(o instanceof Site)) return false;
        Site site = (Site) o;
        return id != 0 && id == site.id;
    }

    @Override
    public int hashCode() {
        return Site.class.hashCode();
    }
}
