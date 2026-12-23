package com.example.labequipmentbookingsystem.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AnnouncementQuery extends PageQuery {
    private Integer status;
}
