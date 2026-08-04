package com.corebank.controller;

import com.corebank.dto.*;
import com.corebank.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<CardDto>> applyCard(
            @Valid @RequestBody ApplyCardRequest request,
            Authentication authentication
    ) {
        CardDto card = cardService.applyCard(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Card application submitted successfully", card));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CardDto>>> getMyCards(Authentication authentication) {
        List<CardDto> cards = cardService.getMyCards(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("User cards retrieved successfully", cards));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<CardDto>>> getAllCards() {
        List<CardDto> cards = cardService.getAllCards();
        return ResponseEntity.ok(ApiResponse.success("All cards retrieved successfully", cards));
    }

    @PostMapping("/{id}/block")
    public ResponseEntity<ApiResponse<CardDto>> blockCard(@PathVariable Long id, Authentication authentication) {
        CardDto card = cardService.blockCard(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Card blocked successfully", card));
    }

    @PostMapping("/{id}/unblock")
    public ResponseEntity<ApiResponse<CardDto>> unblockCard(@PathVariable Long id, Authentication authentication) {
        CardDto card = cardService.unblockCard(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Card unblocked successfully", card));
    }

    @PutMapping("/{id}/limit")
    public ResponseEntity<ApiResponse<CardDto>> setDailyLimit(
            @PathVariable Long id,
            @Valid @RequestBody CardLimitRequest request,
            Authentication authentication
    ) {
        CardDto card = cardService.setDailyLimit(id, request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Daily limit updated successfully", card));
    }

    @PutMapping("/{id}/pin")
    public ResponseEntity<ApiResponse<Void>> changePin(
            @PathVariable Long id,
            @Valid @RequestBody ChangePinRequest request,
            Authentication authentication
    ) {
        cardService.changePin(id, request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("PIN updated successfully"));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<CardDto>> approveCard(@PathVariable Long id) {
        CardDto card = cardService.approveCard(id);
        return ResponseEntity.ok(ApiResponse.success("Card approved successfully", card));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<CardDto>> rejectCard(@PathVariable Long id) {
        CardDto card = cardService.rejectCard(id);
        return ResponseEntity.ok(ApiResponse.success("Card rejected successfully", card));
    }
}
