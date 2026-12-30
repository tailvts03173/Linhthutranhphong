CREATE TABLE players (
    discord_id    BIGINT      PRIMARY KEY,
    sect_code     TEXT        NOT NULL,
    realm         INTEGER     NOT NULL DEFAULT 1 CHECK (realm >= 1),
    exp           BIGINT      NOT NULL DEFAULT 0 CHECK (exp >= 0),
    spirit_stones BIGINT      NOT NULL DEFAULT 0 CHECK (spirit_stones >= 0),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
