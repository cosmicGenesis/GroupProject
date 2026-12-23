package entities.data.supplier.subentities;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
public class AvailabilityWindow implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name="start_time",nullable = false)
    private LocalDateTime start;
    @Column(name="end_time",nullable = false)
    private LocalDateTime end;

    //ctors
    public AvailabilityWindow() {
    }

    public AvailabilityWindow(LocalDateTime start, LocalDateTime end) {
        this.start = start;
        this.end = end;
    }

    //getters/setters

    public LocalDateTime getStart() {
        return start;
    }

    public void setStart(LocalDateTime start) {
        this.start = start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public void setEnd(LocalDateTime end) {
        this.end = end;
    }

    // funcs
    @Override
    public boolean equals(Object o) {
        if (this==o) {return true;}
        if (!(o instanceof  AvailabilityWindow)) { return false;}
        AvailabilityWindow that = (AvailabilityWindow) o;
        return Objects.equals(this.start,that.start) && Objects.equals(this.end,that.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.start,this.end);
    }
}
