package com.example.parking_lot_reservation_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true) // allows fluent setters: dto.setX().setY()
public class SlotRequestDto {

    @NotBlank(message = "Slot number is mandatory")
    private String slotNumber;

    @NotNull(message = "Floor ID is mandatory")
    private Long floorId;

    @NotNull(message = "Vehicle type ID is mandatory")
    private Long vehicleTypeId;

}
