package practice.service;

import practice.models.dto.RequestDto;
import practice.models.dto.ResponseDto;


import java.util.UUID;

public interface Service {
    ResponseDto addOrSubtractCash (RequestDto responseDto);

    ResponseDto getCashAmount (UUID walletId);
}
