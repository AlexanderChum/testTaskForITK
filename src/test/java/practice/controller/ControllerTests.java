package practice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import practice.models.OperationType;
import practice.models.Wallet;
import practice.models.dto.RequestDto;
import practice.repository.BankRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ControllerTests {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    BankRepository repository;
    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void depositNewWalletShouldCreateAndReturnBalance() throws Exception {
        UUID walletId = UUID.randomUUID();
        RequestDto request = RequestDto.builder()
                .walletId(walletId)
                .type(OperationType.DEPOSIT)
                .amount(100L)
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.walletId").value(walletId.toString()))
                .andExpect(jsonPath("$.amount").value(100L));

        assertThat(repository.existsById(walletId)).isTrue();
    }

    @Test
    void depositExistingWalletShouldIncreaseBalance() throws Exception {
        UUID walletId = UUID.randomUUID();
        repository.save(Wallet.builder()
                .walletId(walletId)
                .amount(50L)
                .build());

        RequestDto request = RequestDto.builder()
                .walletId(walletId)
                .type(OperationType.DEPOSIT)
                .amount(30L)
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(80L));
    }

    @Test
    void withdrawExistingWalletShouldDecreaseBalance() throws Exception {
        UUID walletId = UUID.randomUUID();
        repository.save(Wallet.builder()
                .walletId(walletId)
                .amount(100L)
                .build());

        RequestDto request = RequestDto.builder()
                .walletId(walletId)
                .type(OperationType.WITHDRAW)
                .amount(40L)
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(60L));
    }

    @Test
    void withdrawExistingWalletShouldReturnConflict() throws Exception {
        UUID walletId = UUID.randomUUID();
        repository.save(Wallet.builder()
                .walletId(walletId)
                .amount(50L)
                .build());

        RequestDto request = RequestDto.builder()
                .walletId(walletId)
                .type(OperationType.WITHDRAW)
                .amount(100L)
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Недостаточно средств"));
    }

    @Test
    void withdrawNonExistingWalletShouldReturnNotFound() throws Exception {
        UUID walletId = UUID.randomUUID();
        RequestDto request = RequestDto.builder()
                .walletId(walletId)
                .type(OperationType.WITHDRAW)
                .amount(50L)
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Кошелек не найден"));
    }

    @Test
    void getCashAmountExistingWalletShouldReturnBalance() throws Exception {
        UUID walletId = UUID.randomUUID();
        repository.save(Wallet.builder().walletId(walletId).amount(75L).build());

        mockMvc.perform(get("/api/v1/wallets/{walletId}", walletId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId").value(walletId.toString()))
                .andExpect(jsonPath("$.amount").value(75L));
    }

    @Test
    void getCashAmountNonExistingWalletShouldReturnNotFound() throws Exception {
        UUID walletId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/wallets/{walletId}", walletId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Кошелек не найден"));
    }

    @Test
    void depositInvalidAmountShouldReturnBadRequest() throws Exception {
        UUID walletId = UUID.randomUUID();
        RequestDto request = RequestDto.builder()
                .walletId(walletId)
                .type(OperationType.DEPOSIT)
                .amount(-10L)
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void depositMissingWalletIdShouldReturnBadRequest() throws Exception {
        RequestDto request = RequestDto.builder()
                .type(OperationType.DEPOSIT)
                .amount(100L)
                .build();

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}