package practice.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import practice.mapper.RequestAndResponseMapper;
import practice.models.OperationType;
import practice.models.Wallet;
import practice.models.dto.RequestDto;
import practice.models.dto.ResponseDto;
import practice.models.error.NotEnoughMoneyException;
import practice.models.error.NotFoundException;
import practice.repository.BankRepository;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServiceImpl implements practice.service.Service {
    RequestAndResponseMapper mapper;
    BankRepository repository;

    @Override
    @Transactional
    public ResponseDto addOrSubtractCash(RequestDto requestDto) {
        log.debug("Получен запрос в сервис на добавление/снятие средств");
        Wallet wallet = mapper.toModel(requestDto);

        if (requestDto.getType() == OperationType.DEPOSIT) {
            int updated = repository.deposit(wallet.getWalletId(), wallet.getAmount());
            if (updated == 0) {
                repository.save(wallet);
            }
            log.debug("Средства добавлены/кошелек был создан");
        } else {
            int updated = repository.withdraw(wallet.getWalletId(), wallet.getAmount());
            if (updated == 0) {
                boolean exists = repository.existsById(wallet.getWalletId());
                if (!exists) {
                    throw new NotFoundException("Кошелек не найден");
                } else {
                    throw new NotEnoughMoneyException("Недостаточно средств");
                }
            }
            log.debug("Средства были вычтены с кошелька");
        }

        wallet = checkWalletExists(wallet.getWalletId());
        log.debug("Возврат ответа в контроллер");
        return mapper.toDto(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getCashAmount(UUID walletId) {
        log.debug("Получен запрос чтобы узнать количество денег на счету");
        return mapper.toDto(checkWalletExists(walletId));
    }

    private Wallet checkWalletExists(UUID walletId) {
        log.debug("Проверка существования кошелька");
        return repository.findById(walletId)
                .orElseThrow(() -> new NotFoundException("Кошелек не найден"));
    }
}
