-- ===================================================================
-- Seed Data Script: SYSTEM User Setup
-- Author: Sanjeev Kumar
-- Date: 2025-12-15
-- Description:
-- Creates SYSTEM user with ROLE_SYSTEM for testing
-- /api/system/** SecurityFilterChain (HTTP Basic)
-- ===================================================================


-- ========================================
-- Step 1: Create SYSTEM USER
-- ========================================

INSERT INTO public.app_users (
    id,
    username,
    password_hash,
    display_name,
    email,
    contact_phone,
    enabled,
    created_by,
    created_at,
    active_c
) VALUES (
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'system',
    '$2a$10$7n9q2Jr7jQzWZK7j5tVd4O0pRz2F2Q1EwYlV8jz8Qk5nX7mZpF8a6', -- System@123
    'System User',
    'system@internal.local',
    '+91-9000000000',
    true,
    NULL,
    now(),
    'Y'
);


-- ========================================
-- Step 2: Create SYSTEM GROUP
-- ========================================

INSERT INTO public.app_groups (
    id,
    group_name,
    created_by,
    created_at,
    active_c
) VALUES (
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'SYSTEM_GROUP',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    now(),
    'Y'
);


-- ========================================
-- Step 3: Create ROLE_SYSTEM
-- ========================================

INSERT INTO public.app_roles (
    id,
    role_name,
    created_by,
    created_at,
    active_c
) VALUES (
    'cccccccc-cccc-cccc-cccc-cccccccccccc',
    'ROLE_SYSTEM',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    now(),
    'Y'
);


-- ========================================
-- Step 4: Assign ROLE_SYSTEM to SYSTEM_GROUP
-- ========================================

INSERT INTO public.app_group_roles (
    id,
    app_group_id,
    app_role_id,
    created_by,
    created_at,
    active_c
) VALUES (
    'dddddddd-dddd-dddd-dddd-dddddddddddd',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'cccccccc-cccc-cccc-cccc-cccccccccccc',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    now(),
    'Y'
);


-- ========================================
-- Step 5: Assign SYSTEM USER to SYSTEM_GROUP
-- ========================================

INSERT INTO public.app_user_groups (
    id,
    app_user_id,
    app_group_id,
    created_by,
    created_at,
    active_c
) VALUES (
    'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    now(),
    'Y'
);


-- ========================================
-- Verification Queries
-- ========================================

-- Verify SYSTEM user
SELECT * FROM public.app_users WHERE username = 'system';

-- Verify group membership
SELECT
    u.username,
    g.group_name
FROM app_users u
JOIN app_user_groups ug ON ug.app_user_id = u.id
JOIN app_groups g ON g.id = ug.app_group_id
WHERE u.username = 'system';

-- Verify role resolution
SELECT
    u.username,
    g.group_name,
    r.role_name
FROM app_users u
JOIN app_user_groups ug ON ug.app_user_id = u.id
JOIN app_groups g ON g.id = ug.app_group_id
JOIN app_group_roles gr ON gr.app_group_id = g.id
JOIN app_roles r ON r.id = gr.app_role_id
WHERE u.username = 'system';
