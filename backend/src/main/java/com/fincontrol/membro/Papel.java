package com.fincontrol.membro;

public enum Papel {
    ADMIN(3),       // tudo, inclusive gerenciar membros
    FINANCEIRO(2),  // lança e edita dados financeiros
    LEITOR(1);      // somente consulta e relatórios

    private final int nivel;

    Papel(int nivel) {
        this.nivel = nivel;
    }

    /** Hierarquia: ADMIN pode tudo que FINANCEIRO pode, que pode tudo que LEITOR pode. */
    public boolean temAoMenos(Papel minimo) {
        return this.nivel >= minimo.nivel;
    }
}
