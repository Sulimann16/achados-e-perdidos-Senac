package br.com.senac.achadosperdidos.dto;

public record ReturnRequestInput(
        String requesterName,
        String requesterContact,
        String message) {
}