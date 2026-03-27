package practice.mapper;

import org.springframework.stereotype.Component;
import practice.models.Wallet;
import practice.models.dto.RequestDto;
import practice.models.dto.ResponseDto;

@Component
public class RequestAndResponseMapper {
    public Wallet toModel(RequestDto requestDto){
        return Wallet.builder()
                .walletId(requestDto.getWalletId())
                .amount(requestDto.getAmount())
                .build();
    }

    public ResponseDto toDto (Wallet wallet) {
        return ResponseDto.builder()
                .walletId(wallet.getWalletId())
                .message("Текущий баланс равен: ")
                .amount(wallet.getAmount())
                .build();
    }
}
