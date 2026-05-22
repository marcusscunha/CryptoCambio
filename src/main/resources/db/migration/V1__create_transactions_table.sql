CREATE TABLE exchange_transactions (
    id                UUID PRIMARY KEY,
    type              VARCHAR(10)  NOT NULL,
    crypto_id         VARCHAR(60)  NOT NULL,
    crypto_symbol     VARCHAR(20)  NOT NULL,
    crypto_amount     NUMERIC(38, 18) NOT NULL,
    fiat_currency     VARCHAR(3)   NOT NULL,
    fiat_amount       NUMERIC(19, 4)  NOT NULL,
    unit_price        NUMERIC(19, 8)  NOT NULL,
    transaction_date  TIMESTAMP WITH TIME ZONE NOT NULL,
    notes             VARCHAR(500),
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_transaction_type CHECK (type IN ('BUY', 'SELL')),
    CONSTRAINT ck_crypto_amount_positive CHECK (crypto_amount > 0),
    CONSTRAINT ck_fiat_amount_positive CHECK (fiat_amount > 0),
    CONSTRAINT ck_unit_price_positive CHECK (unit_price > 0)
);

CREATE INDEX idx_tx_date ON exchange_transactions (transaction_date DESC);
CREATE INDEX idx_tx_crypto ON exchange_transactions (crypto_id);
