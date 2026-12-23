package entities.data.supplier.services.venue;

import entities.data.supplier.services.ServiceType;
import entities.data.users.Supplier;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="venue_services")
@PrimaryKeyJoinColumn(name="service_id")
public class VenueService extends ServiceType {
    private static final long serialVersionUID = 1L;

    //fields
    @Column(name="venue_count",nullable = false)
    private int venueCount;

    //venues connection
    @OneToMany(mappedBy = "venueService",cascade = CascadeType.ALL,orphanRemoval = true)
    private Set<Site> sites = new HashSet<>();

    //ctors
    public VenueService() {
    }

    public VenueService(String name, int venueCount, Set<Site> sites,
                        Supplier supplier) {
        super(ServiceCategory.VENUE, name,supplier);
        this.venueCount = venueCount;
        setSites(sites);
    }

    //getters/setters
    public int getVenueCount() {
        return venueCount;
    }

    public void setVenueCount(int venueCount) {
        this.venueCount = venueCount;
    }

    public Set<Site> getSites() {
        return sites;
    }

    public void setSites(Set<Site> sites) {
        if (this.sites == sites) {
            return; // prevents wiping the set if someone passes this.getSites() back in
        }

        // Clear existing sites and break their back-reference safely
        for (Site old : new ArrayList<>(this.sites)) {
            removeSite(old);
        }

        // Add incoming sites while syncing the owning site reference
        if (sites != null) {
            for (Site site : sites) {
                addSite(site);
            }
        }
    }

    //adders/removers
    public void addSite(Site site){
        site.setVenueService(this);
        this.sites.add(site);
    }

    public void removeSite(Site site){
        if(this.sites.remove(site)){
            site.setVenueService(null);
        }
    }
}
