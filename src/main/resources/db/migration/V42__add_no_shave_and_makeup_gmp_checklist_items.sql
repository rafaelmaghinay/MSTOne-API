-- ============================================================
-- V42: ADD NO SHAVE & MAKE UP GMP CHECKLIST FLAGS
-- ============================================================

INSERT INTO gmp_checklist_items (code, label, description, display_order, is_active)
VALUES
    ('NO_SHAVE', 'No Shave', 'Unshaven facial hair or beard not properly groomed/covered', 8, TRUE),
    ('MAKE_UP', 'Make Up', 'Wearing makeup, cosmetics, or eyelashes/cosmetic accessories', 9, TRUE)
ON CONFLICT (code) DO UPDATE
SET
    label = EXCLUDED.label,
    description = EXCLUDED.description,
    display_order = EXCLUDED.display_order,
    is_active = TRUE,
    updated_at = now();
