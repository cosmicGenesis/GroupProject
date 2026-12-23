package entities.data.supplier.services;

import entities.data.users.Supplier;

import javax.persistence.*;

@Entity
@Table(name="videography_services")
@PrimaryKeyJoinColumn(name="service_id")
public class VideographyService extends ServiceType{
    private static final long serialVersionUID = 1L;

    public enum MediaType {
        //physical
        DISC,
        TAPE,
        USB,
        MEMORY_CARD,
        HARD_DRIVE,

        //digital
        CLOUD,
        STREAMING,
        EMAIL,
        OTHER
    }

    //fields
    @Column(name="camera_count",nullable = false)
    private int cameras;

    @Enumerated(value = EnumType.STRING)
    @Column(name="media_type",nullable = false)
    private MediaType mediaType;

    //ctors
    public VideographyService() {
    }

    public VideographyService(String name, int cameras, MediaType mediaType,
                              Supplier supplier) {
        super(ServiceCategory.VIDEO, name,supplier);
        this.cameras = cameras;
        this.mediaType = mediaType;
    }

    //getters/setters
    public int getCameras() {
        return cameras;
    }

    public void setCameras(int cameras) {
        this.cameras = cameras;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }
}
