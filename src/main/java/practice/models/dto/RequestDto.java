package practice.models.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import practice.models.OperationType;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RequestDto {

    @NotNull(message = "Номер кошелька не может быть пустым")
    @JsonProperty("valletId")
    UUID walletId;

    @NotNull(message = "Тип операции не может быть пустым")
    @JsonProperty("operationType")
    OperationType type;

    @Positive(message = "Некорректное число для операции")
    @NotNull(message = "Вводимое число для операции не может быть пустым")
    @JsonProperty("amount")
    Long amount;
}
