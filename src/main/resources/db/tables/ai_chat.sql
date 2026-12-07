-- atlas:import users.sql

CREATE TABLE ai_chat (
  id bigserial PRIMARY KEY,
  conversation_id uuid NOT NULL,
  title text NOT NULL,
  user_id integer NOT NULL,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),

  CONSTRAINT fk_chat_user_id__id FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
CREATE UNIQUE INDEX idx_ai_chat_conversation_id_unique ON ai_chat (conversation_id);
CREATE INDEX ai_chat_user_id_updated_at_idx ON ai_chat (user_id, updated_at);
