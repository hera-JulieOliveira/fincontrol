CREATE TABLE empresas (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    razao_social  VARCHAR(150) NOT NULL,
    nome_fantasia VARCHAR(150),
    cnpj          VARCHAR(14)  NOT NULL,
    ativa         BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_empresas_cnpj UNIQUE (cnpj),
    CONSTRAINT ck_empresas_cnpj CHECK (cnpj ~ '^[0-9]{14}$')
);

CREATE TABLE usuarios (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome       VARCHAR(120) NOT NULL,
    email      VARCHAR(160) NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,
    ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uk_usuarios_email ON usuarios (lower(email));

CREATE TABLE membros (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id UUID        NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    empresa_id UUID        NOT NULL REFERENCES empresas (id) ON DELETE CASCADE,
    papel      VARCHAR(20) NOT NULL,
    criado_em  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_membros_usuario_empresa UNIQUE (usuario_id, empresa_id),
    CONSTRAINT ck_membros_papel CHECK (papel IN ('ADMIN', 'FINANCEIRO', 'LEITOR'))
);

CREATE INDEX idx_membros_empresa ON membros (empresa_id);

CREATE TABLE categorias (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    empresa_id UUID        NOT NULL REFERENCES empresas (id) ON DELETE CASCADE,
    nome       VARCHAR(80) NOT NULL,
    tipo       VARCHAR(10) NOT NULL,
    cor        VARCHAR(7),
    ativa      BOOLEAN     NOT NULL DEFAULT TRUE,
    criado_em  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_categorias_empresa_nome_tipo UNIQUE (empresa_id, nome, tipo),
    CONSTRAINT ck_categorias_tipo CHECK (tipo IN ('RECEITA', 'DESPESA')),
    CONSTRAINT ck_categorias_cor CHECK (cor IS NULL OR cor ~ '^#[0-9A-Fa-f]{6}$')
);

CREATE INDEX idx_categorias_empresa ON categorias (empresa_id);
