CREATE TABLE pagamento (
    id                 VARCHAR(50)    NOT NULL,
    cartao             VARCHAR(19)    NOT NULL,
    valor              NUMERIC(15, 2) NOT NULL,
    data_hora          TIMESTAMP      NOT NULL,
    estabelecimento    VARCHAR(255)   NOT NULL,
    tipo_pagamento     VARCHAR(20)    NOT NULL,
    parcelas           INTEGER        NOT NULL,
    nsu                VARCHAR(20)    NOT NULL,
    codigo_autorizacao VARCHAR(20),
    status             VARCHAR(20)    NOT NULL,
    versao             BIGINT         NOT NULL,

    CONSTRAINT pk_pagamento PRIMARY KEY (id),
    CONSTRAINT ck_pagamento_valor CHECK (valor > 0),
    CONSTRAINT ck_pagamento_parcelas CHECK (parcelas >= 1),
    CONSTRAINT ck_pagamento_tipo CHECK (tipo_pagamento IN ('AVISTA', 'PARCELADO_LOJA', 'PARCELADO_EMISSOR')),
    CONSTRAINT ck_pagamento_status CHECK (status IN ('AUTORIZADO', 'NEGADO', 'CANCELADO'))
);

CREATE INDEX ix_pagamento_data_hora ON pagamento (data_hora DESC);
