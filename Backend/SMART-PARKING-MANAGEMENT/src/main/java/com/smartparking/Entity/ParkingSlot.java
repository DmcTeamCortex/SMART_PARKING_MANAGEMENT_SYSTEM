package com.smartparking.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "parking_slots")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSlot {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "slot_id")
    private Long slotId;

    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    private ParkingLocation location;

    @Column(name = "slot_number", length = 20, nullable = false)
    private String slotNumber;

    @Column(name = "vehicle_type", length = 30, nullable = false)
    private String vehicleType;

    @Column(name = "status", length = 20)
    private String status = "ACTIVE";

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
}
