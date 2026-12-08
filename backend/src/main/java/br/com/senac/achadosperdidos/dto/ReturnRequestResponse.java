package br.com.senac.achadosperdidos.dto;

public record ReturnRequestResponse(
        Long id,
        Long itemId,
        String status,
        String createdAt) {
}