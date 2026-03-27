package practice.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import practice.models.dto.RequestDto;
import practice.models.dto.ResponseDto;
import practice.service.Service;

import java.util.UUID;

@RestController
@RequestMapping("api/v1")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j

public class Controller {
    Service service;

    @PostMapping("/wallet")
    public ResponseEntity<ResponseDto> addOrSubtractCash(@Valid @RequestBody RequestDto requestDto) {
        log.info("Получен запрос на добавление/снятие денег");
        ResponseDto response = service.addOrSubtractCash(requestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/wallets/{WALLET_UUID}")
    public ResponseEntity<ResponseDto> checkCash (@PathVariable("WALLET_UUID") UUID walletUuid) {
        log.info("Получен запрос на проверку счета");
        ResponseDto response = service.getCashAmount(walletUuid);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
