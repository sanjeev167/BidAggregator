-- ===================================================================
-- PostgreSQL Schema for JWT-Based Authentication and Role Management
-- Author: Sanjeev Kumar
-- Date: 2025-12-13
-- ===================================================================

-- ========================================
-- DROP TABLES (Dependency Order)
-- ========================================

DROP TABLE IF EXISTS public.user_tokens CASCADE;
DROP TABLE IF EXISTS public.app_user_groups CASCADE;
DROP TABLE IF EXISTS public.app_group_roles CASCADE;
DROP TABLE IF EXISTS public.app_roles CASCADE;
DROP TABLE IF EXISTS public.app_groups CASCADE;
DROP TABLE IF EXISTS public.app_users CASCADE;

-- ========================================
-- Table: public.app_users
-- Description: Application users (system operators and service accounts)
-- ========================================

CREATE TABLE public.app_users
(
    id uuid NOT NULL,
    username varchar(255) NOT NULL,
    password_hash varchar(255) NOT NULL,
    display_name varchar(255),
    email varchar(255),
    contact_phone varchar(50),
    enabled boolean NOT NULL DEFAULT true,
    created_by uuid,
    created_at timestamptz,
    updated_by uuid,
    updated_at timestamptz,
    active_c char(1) DEFAULT 'Y',

    CONSTRAINT app_users_pkey PRIMARY KEY (id),
    CONSTRAINT app_users_username_key UNIQUE (username),
    CONSTRAINT app_users_email_key UNIQUE (email),
    CONSTRAINT app_users_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.app_users(id),
    CONSTRAINT app_users_updated_by_fkey FOREIGN KEY (updated_by) REFERENCES public.app_users(id)
);

COMMENT ON TABLE public.app_users IS 'Application users (system operators and service accounts)';

-- ========================================
-- Table: public.app_groups
-- Description: Groups of users for role assignment
-- ========================================

CREATE TABLE public.app_groups
(
    id uuid NOT NULL,
    group_name varchar(50) NOT NULL,
    created_by uuid,
    created_at timestamptz,
    updated_by uuid,
    updated_at timestamptz,
    active_c char(1) NOT NULL DEFAULT 'Y',

    CONSTRAINT app_groups_pkey PRIMARY KEY (id),
    CONSTRAINT app_groups_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.app_users(id),
    CONSTRAINT app_groups_updated_by_fkey FOREIGN KEY (updated_by) REFERENCES public.app_users(id)
);

COMMENT ON TABLE public.app_groups IS 'Groups of users for role assignment';

-- ========================================
-- Table: public.app_roles
-- Description: Roles/permissions assignable to groups
-- ========================================

CREATE TABLE public.app_roles
(
    id uuid NOT NULL,
    role_name varchar(50) NOT NULL,
    created_by uuid,
    created_at timestamptz,
    updated_by uuid,
    updated_at timestamptz,
    active_c char(1) NOT NULL DEFAULT 'Y',

    CONSTRAINT app_roles_pkey PRIMARY KEY (id),
    CONSTRAINT app_roles_role_name_key UNIQUE (role_name),
    CONSTRAINT app_roles_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.app_users(id),
    CONSTRAINT app_roles_updated_by_fkey FOREIGN KEY (updated_by) REFERENCES public.app_users(id)
);

COMMENT ON TABLE public.app_roles IS 'Roles/permissions assignable to groups';

-- ========================================
-- Table: public.app_group_roles
-- Description: Mapping table for roles assigned to groups
-- ========================================

CREATE TABLE public.app_group_roles
(
    id uuid NOT NULL,
    app_group_id uuid NOT NULL,
    app_role_id uuid NOT NULL,
    created_by uuid,
    created_at timestamptz,
    updated_by uuid,
    updated_at timestamptz,
    active_c char(1) NOT NULL DEFAULT 'Y',

    CONSTRAINT app_group_roles_pkey PRIMARY KEY (id),
    CONSTRAINT app_group_roles_unique UNIQUE (app_group_id, app_role_id),

    CONSTRAINT app_group_roles_group_fkey
        FOREIGN KEY (app_group_id) REFERENCES public.app_groups(id) ON DELETE CASCADE,

    CONSTRAINT app_group_roles_role_fkey
        FOREIGN KEY (app_role_id) REFERENCES public.app_roles(id) ON DELETE CASCADE,

    CONSTRAINT app_group_roles_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.app_users(id),
    CONSTRAINT app_group_roles_updated_by_fkey FOREIGN KEY (updated_by) REFERENCES public.app_users(id)
);

COMMENT ON TABLE public.app_group_roles IS 'Mapping table for roles assigned to groups';

-- ========================================
-- Table: public.app_user_groups
-- Description: Mapping table for users assigned to groups
-- ========================================

CREATE TABLE public.app_user_groups
(
    id uuid NOT NULL,
    app_user_id uuid NOT NULL,
    app_group_id uuid NOT NULL,
    created_by uuid,
    created_at timestamptz,
    updated_by uuid,
    updated_at timestamptz,
    active_c char(1) NOT NULL DEFAULT 'Y',

    CONSTRAINT app_user_groups_pkey PRIMARY KEY (id),
    CONSTRAINT app_user_groups_unique UNIQUE (app_user_id, app_group_id),

    CONSTRAINT app_user_groups_user_fkey
        FOREIGN KEY (app_user_id) REFERENCES public.app_users(id) ON DELETE CASCADE,

    CONSTRAINT app_user_groups_group_fkey
        FOREIGN KEY (app_group_id) REFERENCES public.app_groups(id) ON DELETE CASCADE,

    CONSTRAINT app_user_groups_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.app_users(id),
    CONSTRAINT app_user_groups_updated_by_fkey FOREIGN KEY (updated_by) REFERENCES public.app_users(id)
);

COMMENT ON TABLE public.app_user_groups IS 'Mapping table for assigning users to groups';

-- ========================================
-- Table: public.user_tokens
-- Description: Stores refresh tokens for JWT authentication
-- ========================================

CREATE TABLE public.user_tokens
(
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL,
    access_token text,
    refresh_token text NOT NULL,
    issued_at timestamptz NOT NULL DEFAULT now(),
    expires_at timestamptz NOT NULL,
    revoked boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),

    CONSTRAINT user_tokens_pkey PRIMARY KEY (id),
    CONSTRAINT user_tokens_user_fkey
        FOREIGN KEY (user_id) REFERENCES public.app_users(id) ON DELETE CASCADE
);

COMMENT ON TABLE public.user_tokens IS 'Stores refresh tokens for JWT authentication';

-- ========================================
-- Indexes for performance
-- ========================================

CREATE INDEX idx_user_tokens_user_id
    ON public.user_tokens(user_id);

CREATE INDEX idx_user_tokens_revoked_expires
    ON public.user_tokens(revoked, expires_at);

-- ========================================
-- Trigger: Auto-update updated_at column for user_tokens
-- ========================================

CREATE OR REPLACE FUNCTION public.update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
   NEW.updated_at = now();
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_update_user_tokens_updated_at
BEFORE UPDATE ON public.user_tokens
FOR EACH ROW
EXECUTE FUNCTION public.update_updated_at_column();
