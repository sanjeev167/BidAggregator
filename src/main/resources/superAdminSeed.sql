-- ===================================================================
-- Seed Data Script: Super User Setup
-- Author: Sanjeev Kumar
-- Date: 2025-12-13
-- Description: Creates initial super user with admin role and group
-- ===================================================================

-- ========================================
-- Step 1: Create SUPER ADMIN USER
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
    '11111111-1111-1111-1111-111111111111',
    'superadmin',
    '$2a$10$7n9q2Jr7jQzWZK7j5tVd4O0pRz2F2Q1EwYlV8jz8Qk5nX7mZpF8a6', -- SuperAdmin@123
    'Super Administrator',
    'admin@system.local',
    '+91-9999999999',
    true,
    NULL,
    now(),
    'Y'
);

-- ========================================
-- Step 2: Create SUPER ADMIN GROUP
-- ========================================

INSERT INTO public.app_groups (
    id,
    group_name,
    created_by,
    created_at,
    active_c
) VALUES (
    '22222222-2222-2222-2222-222222222222',
    'SUPER_ADMIN_GROUP',
    '11111111-1111-1111-1111-111111111111',
    now(),
    'Y'
);

-- ========================================
-- Step 3: Create SUPER ADMIN ROLE
-- ========================================

INSERT INTO public.app_roles (
    id,
    role_name,
    created_by,
    created_at,
    active_c
) VALUES (
    '33333333-3333-3333-3333-333333333333',
    'ROLE_SUPER_ADMIN',
    '11111111-1111-1111-1111-111111111111',
    now(),
    'Y'
);

-- ========================================
-- Step 4: Assign ROLE to GROUP
-- ========================================

INSERT INTO public.app_group_roles (
    id,
    app_group_id,
    app_role_id,
    created_by,
    created_at,
    active_c
) VALUES (
    '44444444-4444-4444-4444-444444444444',
    '22222222-2222-2222-2222-222222222222',
    '33333333-3333-3333-3333-333333333333',
    '11111111-1111-1111-1111-111111111111',
    now(),
    'Y'
);

-- ========================================
-- Step 5: Assign USER to GROUP
-- ========================================

INSERT INTO public.app_user_groups (
    id,
    app_user_id,
    app_group_id,
    created_by,
    created_at,
    active_c
) VALUES (
    '55555555-5555-5555-5555-555555555555',
    '11111111-1111-1111-1111-111111111111',
    '22222222-2222-2222-2222-222222222222',
    '11111111-1111-1111-1111-111111111111',
    now(),
    'Y'
);

-- ========================================
-- Verification Queries
-- ========================================

-- Verify user
SELECT * FROM public.app_users WHERE username = 'superadmin';

-- Verify group membership
SELECT 
    u.username,
    g.group_name
FROM app_users u
JOIN app_user_groups ug ON ug.app_user_id = u.id
JOIN app_groups g ON g.id = ug.app_group_id
WHERE u.username = 'superadmin';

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
WHERE u.username = 'superadmin';
