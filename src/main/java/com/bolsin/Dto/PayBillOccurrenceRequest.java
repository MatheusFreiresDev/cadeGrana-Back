package com.bolsin.Dto;

import com.bolsin.entidades.enums.MetodoPagamentoEnum;

public record PayBillOccurrenceRequest(MetodoPagamentoEnum paymentMethod) {}