ALTER TABLE grupo_membro
    ADD CONSTRAINT uk_grupo_membro_grupo_user UNIQUE (grupo_id, user_id);