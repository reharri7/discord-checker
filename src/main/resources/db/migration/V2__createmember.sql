CREATE TABLE guild_member (
                              id BIGSERIAL PRIMARY KEY,
                              guild_id BIGINT NOT NULL,
                              discord_user_id BIGINT NOT NULL,
                              username VARCHAR(100),           -- legacy username (may be null if using global name)
                              global_name VARCHAR(100),        -- new global display name
                              display_name VARCHAR(100),       -- server-specific nickname
                              discriminator VARCHAR(10),       -- legacy discriminator, often "0000" on new accounts
                              avatar_url TEXT,
                              joined_at TIMESTAMP WITH TIME ZONE,
                              bot BOOLEAN NOT NULL DEFAULT FALSE,
                              pending BOOLEAN,
                              communication_disabled_until TIMESTAMP WITH TIME ZONE,
                              role_ids TEXT,                   -- comma-separated list of role IDs, or move to join table if needed
                              created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                              updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                              UNIQUE(guild_id, discord_user_id)
);

CREATE INDEX idx_guild_member_guild ON guild_member (guild_id);
CREATE INDEX idx_guild_member_user ON guild_member (discord_user_id);