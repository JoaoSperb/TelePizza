package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

import java.time.LocalDateTime;

public record MudancaStatus(Pedido.Status status, LocalDateTime dataHora) {}
