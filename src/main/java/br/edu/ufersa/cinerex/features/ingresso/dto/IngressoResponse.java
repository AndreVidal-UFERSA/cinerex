package br.edu.ufersa.cinerex.features.ingresso.dto;

import java.math.BigDecimal;

// Mesmo formato usado pela IngressoPage.jsx
public record IngressoResponse(
        Long codigo,
        String sessao,
        String filme,
        String data,      // dd/MM/yyyy
        String horario,   // HH:mm
        String sala,
        String tipo,      // "Inteira" | "Meia"
        BigDecimal valor,
        String status) {} // "Disponível" | "Cancelado" | "Utilizado"
