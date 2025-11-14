-- Create table to track member role checks
CREATE TABLE member_role_check (
                                   id SERIAL PRIMARY KEY,
                                   discord_id BIGINT NOT NULL,
                                   guild_id BIGINT NOT NULL,
                                   role_id BIGINT NOT NULL,
                                   joined_at TIMESTAMP NOT NULL,
                                   has_role BOOLEAN NOT NULL DEFAULT FALSE,
                                   checked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Optional index for faster lookups by guild
CREATE INDEX idx_member_role_guild ON member_role_check (guild_id, discord_id);
